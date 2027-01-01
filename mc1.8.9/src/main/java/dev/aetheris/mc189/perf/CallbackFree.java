package dev.aetheris.mc189.perf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class CallbackFree {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final String CI = "org/spongepowered/asm/mixin/injection/callback/CallbackInfo";
   private static final String CI_DESC = "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;";
   private static final String CIR = "org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable";
   private static final String CIR_DESC = "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;";
   private static final String FEATURE_MIXINS = "dev.aetheris.mc189.mixin.";
   private static final String MERGED = "Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;";
   private static final String PERF_MIXINS = "dev.aetheris.mc189.perf.mixin.";
   private static final String SELF = "dev/aetheris/mc189/perf/CallbackFree";
   public static final boolean ON = Opt.enabled("cbfree");
   public static final boolean AB = ON
      && (listed("aetheris.abshot.opt") || listed("aetheris.diag.cpuAB") || PerfConfig.bool("aetheris.diag.cbfreeOrder", false));
   public static boolean abOld;
   private static final boolean CHECK = ON && PerfConfig.bool("aetheris.diag.cbfreeCheck", false);
   private static final Map<String, long[]> CHECKED = new TreeMap<>();
   private static final boolean RETURNABLE = CHECK || PerfConfig.bool("aetheris.cbfree.returnable", false);
   private static final Set<String> OPTS = new HashSet<>(
      Arrays.asList(
         System.getProperty("aetheris.cbfree.opts", "arcentity,d3d11frame,parallel" + (RETURNABLE ? ",entcull,feature" : ""))
            .toLowerCase(Locale.ROOT)
            .split(",")
      )
   );
   private static final Set<String> DONE = ConcurrentHashMap.newKeySet();

   private CallbackFree() {
   }

   private static boolean listed(String property) {
      for (String s : System.getProperty(property, "").split(",")) {
         if ("cbfree".equalsIgnoreCase(s.trim())) {
            return true;
         }
      }

      return false;
   }

   static void postApply(String targetClassName, ClassNode cls) {
      if (ON && DONE.add(targetClassName)) {
         try {
            rewrite(cls);
         } catch (RuntimeException var3) {
            LOGGER.error("[perf] cbfree: {} left as it was", targetClassName, var3);
         }
      }
   }

   private static void rewrite(ClassNode cls) {
      Map<String, MethodNode> fast = new HashMap<>();
      Map<String, Integer> skipped = new TreeMap<>();

      for (MethodNode h : cls.methods) {
         String opt = opt(h);
         boolean returnable = RETURNABLE && h.desc.endsWith("Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;)V");
         if (h.name.startsWith("handler$")
            && (returnable || h.desc.endsWith("Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;)V"))
            && !opt.isEmpty()
            && (OPTS.contains(opt) || OPTS.contains("all"))) {
            MethodNode f = returnable ? fastCopyZ(h) : fastCopy(h);
            if (f == null) {
               skipped.merge("handler uses its CallbackInfo otherwise", 1, Integer::sum);
            } else {
               fast.put(h.name + h.desc, f);
            }
         }
      }

      if (!fast.isEmpty()) {
         List<CallbackFree.Site> sites = new ArrayList<>();

         for (MethodNode m : cls.methods) {
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
               if (n instanceof MethodInsnNode c && c.owner.equals(cls.name) && fast.containsKey(c.name + c.desc)) {
                  CallbackFree.Site s = site(m, c);
                  if (s == null) {
                     skipped.merge("other callback form (not cancellable, ...)", 1, Integer::sum);
                  } else {
                     sites.add(s);
                  }
               }
            }
         }

         Set<MethodNode> used = new HashSet<>();

         for (CallbackFree.Site s : sites) {
            used.add(fast.get(s.call.name + s.call.desc));
         }

         cls.methods.addAll(used);

         for (CallbackFree.Site s : sites) {
            apply(s, fast.get(s.call.name + s.call.desc));
         }

         if (!sites.isEmpty()) {
            Opt.markApplied("cbfree");
         }

         LOGGER.info(
            "[perf] cbfree: {}: {} callbacks of {} handlers without a CallbackInfo{}{}{}",
            cls.name,
            sites.size(),
            used.size(),
            skipped.isEmpty() ? "" : ", left: " + skipped,
            AB ? " (A/B: both forms)" : "",
            CHECK ? " (check: returnable callbacks compared: " + checkedNames(sites) + ")" : ""
         );
      }
   }

   private static String opt(MethodNode m) {
      for (List<AnnotationNode> list : Arrays.asList(m.visibleAnnotations, m.invisibleAnnotations)) {
         if (list != null) {
            for (AnnotationNode a : list) {
               if ("Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;".equals(a.desc) && a.values != null) {
                  for (int i = 0; i + 1 < a.values.size(); i += 2) {
                     if ("mixin".equals(a.values.get(i))) {
                        String mixin = String.valueOf(a.values.get(i + 1));
                        if (mixin.startsWith("dev.aetheris.mc189.mixin.") && mixin.indexOf(46, "dev.aetheris.mc189.mixin.".length()) < 0) {
                           return "feature";
                        }

                        if (!mixin.startsWith("dev.aetheris.mc189.perf.mixin.")) {
                           return "";
                        }

                        String rest = mixin.substring("dev.aetheris.mc189.perf.mixin.".length());
                        int dot = rest.indexOf(46);
                        return dot < 0 ? "" : rest.substring(0, dot);
                     }
                  }
               }
            }
         }
      }

      return "";
   }

   private static MethodNode fastCopy(MethodNode h) {
      Type[] args = Type.getArgumentTypes(h.desc);
      int slot = (h.access & 8) != 0 ? 0 : 1;

      for (int i = 0; i < args.length - 1; i++) {
         slot += args[i].getSize();
      }

      for (AbstractInsnNode n = h.instructions.getFirst(); n != null; n = n.getNext()) {
         if (n instanceof VarInsnNode v && v.var == slot) {
            if (v.getOpcode() != 25 || !isCall(next(v), 182, "org/spongepowered/asm/mixin/injection/callback/CallbackInfo", "cancel", "()V")) {
               return null;
            }
         } else {
            if (n instanceof IincInsnNode i && i.var == slot) {
               return null;
            }

            if (n.getOpcode() >= 172 && n.getOpcode() < 177) {
               return null;
            }
         }
      }

      String desc = Type.getMethodDescriptor(Type.BOOLEAN_TYPE, Arrays.copyOf(args, args.length - 1));
      MethodNode f = copy(h, desc, slot);
      int ci = slot;
      InsnList code = f.instructions;
      AbstractInsnNode nx = code.getFirst();

      while (nx != null) {
         AbstractInsnNode after = nx.getNext();
         if (nx instanceof VarInsnNode vx && vx.var == ci) {
            AbstractInsnNode cancel = next(vx);
            after = cancel.getNext();
            code.set(vx, new InsnNode(4));
            code.set(cancel, new VarInsnNode(54, ci));
         } else if (nx.getOpcode() == 177) {
            InsnList r = new InsnList();
            r.add(new VarInsnNode(21, ci));
            r.add(new InsnNode(172));
            code.insert(nx, r);
            code.remove(nx);
         }

         nx = after;
      }

      InsnList start = new InsnList();
      start.add(new InsnNode(3));
      start.add(new VarInsnNode(54, ci));
      code.insert(start);
      f.maxLocals = Math.max(h.maxLocals, ci + 1);
      f.maxStack = h.maxStack + 1;
      return f;
   }

   private static MethodNode fastCopyZ(MethodNode h) {
      Type[] args = Type.getArgumentTypes(h.desc);
      int slot = (h.access & 8) != 0 ? 0 : 1;

      for (int i = 0; i < args.length - 1; i++) {
         slot += args[i].getSize();
      }

      for (AbstractInsnNode n = h.instructions.getFirst(); n != null; n = n.getNext()) {
         if (n instanceof VarInsnNode v && v.var == slot) {
            if (v.getOpcode() != 25 || setValue(v) < 0) {
               return null;
            }
         } else {
            if (n instanceof IincInsnNode i && i.var == slot) {
               return null;
            }

            if (n.getOpcode() >= 172 && n.getOpcode() < 177) {
               return null;
            }
         }
      }

      String desc = Type.getMethodDescriptor(Type.INT_TYPE, Arrays.copyOf(args, args.length - 1));
      MethodNode f = copy(h, desc, slot);
      int cir = slot;
      InsnList code = f.instructions;
      AbstractInsnNode nx = code.getFirst();

      while (nx != null) {
         AbstractInsnNode after = nx.getNext();
         if (nx instanceof VarInsnNode vx && vx.var == cir) {
            int value = setValue(vx);
            AbstractInsnNode constant = next(vx);
            AbstractInsnNode box = next(constant);
            AbstractInsnNode set = next(box);
            after = set.getNext();
            code.remove(vx);
            code.set(constant, new InsnNode(value == 0 ? 3 : 4));
            code.remove(box);
            code.set(set, new VarInsnNode(54, cir));
         } else if (nx.getOpcode() == 177) {
            InsnList r = new InsnList();
            r.add(new VarInsnNode(21, cir));
            r.add(new InsnNode(172));
            code.insert(nx, r);
            code.remove(nx);
         }

         nx = after;
      }

      InsnList start = new InsnList();
      start.add(new InsnNode(2));
      start.add(new VarInsnNode(54, cir));
      code.insert(start);
      f.maxLocals = Math.max(h.maxLocals, cir + 1);
      f.maxStack = h.maxStack + 1;
      return f;
   }

   private static int setValue(VarInsnNode load) {
      AbstractInsnNode constant = next(load);
      AbstractInsnNode box = next(constant);
      AbstractInsnNode set = next(box);
      if (constant != null
         && (constant.getOpcode() == 3 || constant.getOpcode() == 4)
         && isCall(box, 184, "java/lang/Boolean", "valueOf", "(Z)Ljava/lang/Boolean;")
         && isCall(set, 182, "org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable", "setReturnValue", "(Ljava/lang/Object;)V")) {
         return constant.getOpcode() == 3 ? 0 : 1;
      } else {
         return -1;
      }
   }

   private static MethodNode copy(MethodNode h, String desc, int slot) {
      MethodNode f = new MethodNode(589824, h.access, h.name + "$cbfree", desc, null, h.exceptions == null ? null : h.exceptions.toArray(new String[0]));
      h.accept(f);
      f.name = h.name + "$cbfree";
      f.desc = desc;
      f.signature = null;
      f.parameters = null;
      f.visibleParameterAnnotations = null;
      f.invisibleParameterAnnotations = null;
      f.visibleAnnotableParameterCount = 0;
      f.invisibleAnnotableParameterCount = 0;
      if (f.localVariables != null) {
         f.localVariables.removeIf(lv -> lv.index == slot);
      }

      return f;
   }

   private static CallbackFree.Site site(MethodNode m, MethodInsnNode call) {
      if (prev(call) instanceof VarInsnNode load && load.getOpcode() == 25) {
         boolean returnable = call.desc.endsWith("Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;)V");
         String type = returnable
            ? "org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable"
            : "org/spongepowered/asm/mixin/injection/callback/CallbackInfo";
         int k = load.var;
         AbstractInsnNode t1 = next(call);
         AbstractInsnNode t2 = next(t1);
         AbstractInsnNode t3 = next(t2);
         AbstractInsnNode t4 = next(t3);
         if (t1 instanceof VarInsnNode v1
            && v1.getOpcode() == 25
            && v1.var == k
            && isCall(t2, 182, type, "isCancelled", "()Z")
            && t3 instanceof JumpInsnNode jump
            && jump.getOpcode() == 153) {
            List<AbstractInsnNode> ret;
            if (!returnable) {
               if (t4 == null || t4.getOpcode() != 177) {
                  return null;
               }

               ret = List.of(t4);
            } else {
               AbstractInsnNode t5 = next(t4);
               AbstractInsnNode t6 = next(t5);
               if (!m.desc.endsWith(")Z")
                  || !(t4 instanceof VarInsnNode v4)
                  || v4.getOpcode() != 25
                  || v4.var != k
                  || !isCall(t5, 182, "org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable", "getReturnValueZ", "()Z")
                  || t6 == null
                  || t6.getOpcode() != 172) {
                  return null;
               }

               ret = List.of(t4, t5, t6);
            }

            List<AbstractInsnNode> args = new ArrayList<>();
            AbstractInsnNode n = prev(load);

            while (n instanceof VarInsnNode) {
               VarInsnNode v = (VarInsnNode)n;
               if (v.getOpcode() < 21 || v.getOpcode() > 25) {
                  break;
               }

               if (v.var == k) {
                  return null;
               }

               args.add(0, v);
               n = prev(v);
            }

            if (n instanceof VarInsnNode store && store.getOpcode() == 58 && store.var == k) {
               Type[] params = Type.getArgumentTypes(call.desc);
               int expected = params.length - 1 + (call.getOpcode() == 184 ? 0 : 1);
               if (args.size() != expected) {
                  return null;
               } else {
                  AbstractInsnNode init = prev(store);
                  AbstractInsnNode flag = prev(init);
                  AbstractInsnNode name = prev(flag);
                  AbstractInsnNode dup = prev(name);
                  AbstractInsnNode alloc = prev(dup);
                  return isCall(init, 183, type, "<init>", "(Ljava/lang/String;Z)V")
                        && flag != null
                        && flag.getOpcode() == 4
                        && name instanceof LdcInsnNode ldc
                        && ldc.cst instanceof String
                        && dup != null
                        && dup.getOpcode() == 89
                        && alloc instanceof TypeInsnNode t
                        && t.getOpcode() == 187
                        && type.equals(t.desc)
                     ? new CallbackFree.Site(
                        m, alloc, List.of(alloc, dup, name, flag, init, store), args, load, call, List.of(t1, t2), (JumpInsnNode)t3, ret, returnable
                     )
                     : null;
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static void apply(CallbackFree.Site s, MethodNode f) {
      if (s.returnable()) {
         applyZ(s, f);
      } else {
         InsnList code = s.in().instructions;
         if (AB) {
            LabelNode old = new LabelNode();
            InsnList b = new InsnList();
            b.add(new FieldInsnNode(178, "dev/aetheris/mc189/perf/CallbackFree", "abOld", "Z"));
            b.add(new JumpInsnNode(154, old));

            for (AbstractInsnNode a : s.args()) {
               VarInsnNode v = (VarInsnNode)a;
               b.add(new VarInsnNode(v.getOpcode(), v.var));
            }

            b.add(new MethodInsnNode(s.call().getOpcode(), s.call().owner, f.name, f.desc, s.call().itf));
            b.add(new JumpInsnNode(153, s.ifNotCancelled().label));
            b.add(new InsnNode(177));
            b.add(old);
            code.insertBefore(s.newInsn(), b);
         } else {
            for (AbstractInsnNode n : s.head()) {
               code.remove(n);
            }

            code.remove(s.ciArg());

            for (AbstractInsnNode n : s.tail()) {
               code.remove(n);
            }

            s.call().name = f.name;
            s.call().desc = f.desc;
         }
      }
   }

   private static String checkedNames(List<CallbackFree.Site> sites) {
      List<String> names = new ArrayList<>();

      for (CallbackFree.Site s : sites) {
         if (s.returnable()) {
            names.add(s.call().name);
         }
      }

      return names.isEmpty() ? "none" : String.join(", ", names);
   }

   public static synchronized void checkZ(int r, Object cir, String handler) {
      CallbackInfoReturnable<?> c = (CallbackInfoReturnable<?>)cir;
      int expected = c.isCancelled() ? (c.getReturnValueZ() ? 1 : 0) : -1;
      long[] n = CHECKED.computeIfAbsent(handler, k -> new long[4]);
      n[0]++;
      if (expected >= 0) {
         n[2 + expected]++;
      }

      if (expected != r && n[1]++ == 0L) {
         LOGGER.warn("[perf] cbfree check: {} differs at call {}: Mixin's form {}, the copy {}", handler, n[0], expected, r);
      }

      if (n[0] == 1000L || n[0] == 10000L || n[0] == 100000L || n[0] == 1000000L || n[0] == 10000000L) {
         LOGGER.info("[perf] cbfree check: {} {} calls ({} returned false, {} true, the rest went on), {} differences", handler, n[0], n[2], n[3], n[1]);
      }
   }

   private static void applyZ(CallbackFree.Site s, MethodNode f) {
      InsnList code = s.in().instructions;
      if (CHECK) {
         InsnList c = new InsnList();

         for (AbstractInsnNode a : s.args()) {
            VarInsnNode v = (VarInsnNode)a;
            c.add(new VarInsnNode(v.getOpcode(), v.var));
         }

         c.add(new MethodInsnNode(s.call().getOpcode(), s.call().owner, f.name, f.desc, s.call().itf));
         c.add(new VarInsnNode(25, s.ciArg().var));
         c.add(new LdcInsnNode(s.call().name));
         c.add(new MethodInsnNode(184, "dev/aetheris/mc189/perf/CallbackFree", "checkZ", "(ILjava/lang/Object;Ljava/lang/String;)V", false));
         code.insert(s.call(), c);
      } else {
         InsnList use = new InsnList();
         LabelNode none = new LabelNode();
         use.add(new InsnNode(89));
         use.add(new JumpInsnNode(155, none));
         use.add(new InsnNode(172));
         use.add(none);
         use.add(new InsnNode(87));
         if (AB) {
            LabelNode old = new LabelNode();
            InsnList b = new InsnList();
            b.add(new FieldInsnNode(178, "dev/aetheris/mc189/perf/CallbackFree", "abOld", "Z"));
            b.add(new JumpInsnNode(154, old));

            for (AbstractInsnNode a : s.args()) {
               VarInsnNode v = (VarInsnNode)a;
               b.add(new VarInsnNode(v.getOpcode(), v.var));
            }

            b.add(new MethodInsnNode(s.call().getOpcode(), s.call().owner, f.name, f.desc, s.call().itf));
            b.add(use);
            b.add(new JumpInsnNode(167, s.ifNotCancelled().label));
            b.add(old);
            code.insertBefore(s.newInsn(), b);
         } else {
            for (AbstractInsnNode n : s.head()) {
               code.remove(n);
            }

            code.remove(s.ciArg());

            for (AbstractInsnNode n : s.tail()) {
               code.remove(n);
            }

            code.remove(s.ifNotCancelled());

            for (AbstractInsnNode n : s.ret()) {
               code.remove(n);
            }

            s.call().name = f.name;
            s.call().desc = f.desc;
            code.insert(s.call(), use);
         }
      }
   }

   private static boolean isCall(AbstractInsnNode n, int opcode, String owner, String name, String desc) {
      return n instanceof MethodInsnNode c && c.getOpcode() == opcode && c.owner.equals(owner) && c.name.equals(name) && c.desc.equals(desc);
   }

   private static AbstractInsnNode next(AbstractInsnNode n) {
      AbstractInsnNode x = n == null ? null : n.getNext();

      while (x != null && x.getOpcode() < 0) {
         x = x.getNext();
      }

      return x;
   }

   private static AbstractInsnNode prev(AbstractInsnNode n) {
      AbstractInsnNode x = n == null ? null : n.getPrevious();

      while (x != null && x.getOpcode() < 0) {
         x = x.getPrevious();
      }

      return x;
   }

   private record Site(
      MethodNode in,
      AbstractInsnNode newInsn,
      List<AbstractInsnNode> head,
      List<AbstractInsnNode> args,
      VarInsnNode ciArg,
      MethodInsnNode call,
      List<AbstractInsnNode> tail,
      JumpInsnNode ifNotCancelled,
      List<AbstractInsnNode> ret,
      boolean returnable
   ) {
   }
}
