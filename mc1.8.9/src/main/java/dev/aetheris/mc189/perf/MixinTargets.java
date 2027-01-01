package dev.aetheris.mc189.perf;

import dev.aetheris.mc189.start.Baked;
import java.io.IOException;
import java.io.InputStream;
import java.lang.StackWalker.StackFrame;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.ClassInfo;

public final class MixinTargets {
   private static final Field MIXINS = field("mixins");
   private static volatile Map<String, List<IMixinInfo>> kept;
   private static final boolean SAY = Boolean.getBoolean("aetheris.diag.gates");
   private static final int HEADS = 7;
   private static final String MIXIN = "Lorg/spongepowered/asm/mixin/";
   private static final String EXTRAS = "Lcom/llamalad7/mixinextras/injector/";
   private static final List<String> PLAIN = List.of(
      "Lorg/spongepowered/asm/mixin/Unique;",
      "Lorg/spongepowered/asm/mixin/Debug;",
      "Lorg/spongepowered/asm/mixin/Dynamic;",
      "Lorg/spongepowered/asm/mixin/Overwrite;",
      "Lorg/spongepowered/asm/mixin/Intrinsic;",
      "Lorg/spongepowered/asm/mixin/SoftOverride;",
      "Lcom/llamalad7/mixinextras/expression/",
      "Lnet/fabricmc/api/Environment;",
      "Lorg/jetbrains/annotations/",
      "Ljava/lang/"
   );

   private MixinTargets() {
   }

   private static Field field(String name) {
      try {
         Field f = ClassInfo.class.getDeclaredField(name);
         f.setAccessible(true);
         return f;
      } catch (RuntimeException | ReflectiveOperationException var2) {
         return null;
      }
   }

   static void remember() {
      if (kept == null) {
         Map<String, List<IMixinInfo>> all = new HashMap<>();
         Field cache = field("cache");
         if (MIXINS != null && cache != null) {
            try {
               for (Object info : ((Map)cache.get(null)).values()) {
                  if (info != null && !((Set)MIXINS.get(info)).isEmpty()) {
                     all.put(((ClassInfo)info).getName(), now((ClassInfo)info));
                  }
               }
            } catch (RuntimeException | ReflectiveOperationException var4) {
               all.clear();
            }
         }

         kept = all;
      }
   }

   public static List<IMixinInfo> on(Class<?> c) throws ReflectiveOperationException {
      if (Baked.on()) {
         return List.of();
      } else {
         ClassInfo info = ClassInfo.forName(c.getName().replace('.', '/'));
         if (info == null) {
            throw new ClassNotFoundException("no mixin class info for " + c.getName());
         } else {
            List<IMixinInfo> list = now(info);
            Map<String, List<IMixinInfo>> before = kept;
            if (before != null) {
               if (before.isEmpty()) {
                  throw new NoSuchFieldException("ClassInfo.cache");
               }

               for (IMixinInfo m : before.getOrDefault(info.getName(), List.of())) {
                  if (!list.contains(m)) {
                     list.add(m);
                  }
               }
            }

            if (SAY) {
               String gate = StackWalker.getInstance()
                  .walk(s -> s.map(StackFrame::getClassName).filter(n -> !n.equals(MixinTargets.class.getName())).findFirst().orElse("?"));
               LogManager.getLogger("aetheris")
                  .info(
                     "[gates] {} asks about {}: {} in Mixin's records, {} with the kept ones, of other mods: {}",
                     gate.substring(gate.lastIndexOf(46) + 1),
                     info.getName(),
                     now(info).size(),
                     list.size(),
                     list.stream().map(mx -> mx.getClassName().replace('/', '.')).filter(n -> !n.startsWith("dev.aetheris.")).toList()
                  );
            }

            return list;
         }
      }
   }

   private static List<IMixinInfo> now(ClassInfo info) throws ReflectiveOperationException {
      if (MIXINS == null) {
         throw new NoSuchFieldException("ClassInfo.mixins");
      } else {
         Set<?> set = (Set<?>)MIXINS.get(info);
         List<IMixinInfo> list = new ArrayList<>(set.size());

         for (Object m : set.toArray()) {
            list.add((IMixinInfo)m);
         }

         return list;
      }
   }

   private static ClassNode code(IMixinInfo mixin, int flags) throws IOException {
      try {
         return mixin.getClassNode(flags);
      } catch (RuntimeException var9) {
         String file = mixin.getClassName().replace('.', '/') + ".class";

         ClassNode var6;
         try (InputStream in = MixinTargets.class.getClassLoader().getResourceAsStream(file)) {
            if (in == null) {
               throw new IOException("no class file " + file);
            }

            ClassNode node = new ClassNode();
            new ClassReader(in).accept(node, flags);
            var6 = node;
         }

         return var6;
      }
   }

   public static String unknown(Set<String> known, Class<?>... classes) {
      return first(known, false, classes);
   }

   public static String changing(Set<String> known, Class<?>... classes) {
      return first(known, true, classes);
   }

   private static String first(Set<String> known, boolean changing, Class<?>... classes) {
      try {
         for (Class<?> c : classes) {
            for (IMixinInfo mixin : on(c)) {
               String name = mixin.getClassName().replace('/', '.');
               if (!known.contains(name) && (!changing || !onlySits(mixin, c))) {
                  return "mixin " + name + " is applied to " + c.getName();
               }
            }
         }

         return null;
      } catch (Throwable var10) {
         return "mixin class info not readable (" + var10 + ")";
      }
   }

   public static boolean codeIn(IMixinInfo mixin, Class<?> target) {
      try {
         for (MethodNode m : code(mixin, 7).methods) {
            if (runsIn(m, target)) {
               return true;
            }
         }

         return false;
      } catch (Throwable var4) {
         return true;
      }
   }

   public static boolean codeIn(IMixinInfo mixin, Class<?> target, Set<String> methods, Map<String, String> refmap, Set<String> events) {
      try {
         Set<String> asked = new HashSet<>();

         for (MethodNode m : mixin.getClassNode(7).methods) {
            if (runsIn(m, target) && (refmap == null || isIn(m, target, methods, refmap))) {
               String event = null;

               for (MethodNode code : mixin.getClassNode(6).methods) {
                  if (code.name.equals(m.name) && code.desc.equals(m.desc)) {
                     event = Listeners.event(code);
                  }
               }

               if (event == null) {
                  return true;
               }

               asked.add(event);
            }
         }

         events.addAll(asked);
         return false;
      } catch (Throwable var11) {
         return true;
      }
   }

   private static boolean isIn(MethodNode m, Class<?> target, Set<String> methods, Map<String, String> refmap) throws IOException {
      boolean injector = false;

      for (AnnotationNode a : annotations(m)) {
         if (!plain(a)) {
            if (!a.desc.startsWith("Lorg/spongepowered/asm/mixin/injection/") && !a.desc.startsWith("Lcom/llamalad7/mixinextras/injector/")
               || !(value(a, "method") instanceof List<?> in && !in.isEmpty())) {
               return true;
            }

            for (Object o : in) {
               String name = ForeignCalls.member(refmap.getOrDefault(o.toString(), o.toString()));
               boolean once = name.startsWith("<");
               if (once ? !a.desc.equals("Lorg/spongepowered/asm/mixin/injection/Inject;") : methods.contains(name) || !has(target, name)) {
                  return true;
               }
            }

            injector = true;
         }
      }

      return !injector && (methods.contains(m.name) || methods.contains(m.name.substring(m.name.lastIndexOf(36) + 1)));
   }

   static boolean plain(AnnotationNode a) {
      return PLAIN.stream().anyMatch(a.desc::startsWith);
   }

   static List<AnnotationNode> annotations(MethodNode m) {
      List<AnnotationNode> all = new ArrayList<>();
      if (m.visibleAnnotations != null) {
         all.addAll(m.visibleAnnotations);
      }

      if (m.invisibleAnnotations != null) {
         all.addAll(m.invisibleAnnotations);
      }

      return all;
   }

   public static boolean onlySits(IMixinInfo mixin, Class<?> target) {
      return !mixin.getClassName().replace('/', '.').startsWith("dev.aetheris.mc189.") && !codeIn(mixin, target) && !writes(mixin);
   }

   public static String theirs(Class<?>... classes) {
      try {
         for (Class<?> c : classes) {
            for (IMixinInfo mixin : on(c)) {
               String name = mixin.getClassName().replace('/', '.');
               if (!name.startsWith("dev.aetheris.mc189.") && codeIn(mixin, c)) {
                  return "mixin " + name + " changes " + c.getName();
               }
            }
         }

         return null;
      } catch (Throwable var8) {
         return "mixin class info not readable (" + var8 + ")";
      }
   }

   public static boolean writes(IMixinInfo mixin) {
      try {
         ClassNode node = code(mixin, 6);

         for (MethodNode m : node.methods) {
            if (m.visibleAnnotations != null
               && !m.desc.startsWith("()")
               && m.visibleAnnotations.stream().anyMatch(a -> a.desc.equals("Lorg/spongepowered/asm/mixin/gen/Accessor;"))) {
               return true;
            }

            for (AbstractInsnNode n : m.instructions) {
               if (!m.name.startsWith("<")
                  && n instanceof FieldInsnNode f
                  && f.owner.equals(node.name)
                  && (f.getOpcode() == 181 || f.getOpcode() == 179)
                  && shadow(node, f.name)) {
                  return true;
               }
            }
         }

         return false;
      } catch (Throwable var7) {
         return true;
      }
   }

   private static boolean shadow(ClassNode node, String field) {
      for (FieldNode f : node.fields) {
         if (f.name.equals(field)) {
            return f.visibleAnnotations != null && f.visibleAnnotations.stream().anyMatch(a -> a.desc.equals("Lorg/spongepowered/asm/mixin/Shadow;"));
         }
      }

      return true;
   }

   private static boolean runsIn(MethodNode m, Class<?> target) throws IOException {
      boolean once = false;

      for (AnnotationNode a : annotations(m)) {
         if (!a.desc.startsWith("Lorg/spongepowered/asm/mixin/gen/") && !a.desc.equals("Lorg/spongepowered/asm/mixin/Shadow;")) {
            if (plain(a)) {
               continue;
            }

            if (a.desc.equals("Lorg/spongepowered/asm/mixin/injection/Inject;") && value(a, "method") instanceof List<?> methods && once(methods)) {
               once = true;
               continue;
            }

            return true;
         }

         return false;
      }

      return !once && (m.access & 4096) == 0 && !m.name.startsWith("<")
         ? has(target, m.name) || has(target, m.name.substring(m.name.lastIndexOf(36) + 1))
         : false;
   }

   private static boolean once(List<?> methods) {
      for (Object o : methods) {
         String s = o.toString();
         int d = s.indexOf(40);
         String name = d < 0 ? s : s.substring(0, d);
         if (s.startsWith("/") || !name.contains("<init>") && !name.contains("<clinit>")) {
            return false;
         }
      }

      return !methods.isEmpty();
   }

   private static Object value(AnnotationNode a, String key) {
      for (int i = 0; a.values != null && i + 1 < a.values.size(); i += 2) {
         if (a.values.get(i).equals(key)) {
            return a.values.get(i + 1);
         }
      }

      return null;
   }

   private static boolean has(Class<?> cls, String method) throws IOException {
      for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
         ClassLoader loader = c.getClassLoader() != null ? c.getClassLoader() : ClassLoader.getSystemClassLoader();

         try (InputStream in = loader.getResourceAsStream(c.getName().replace('.', '/') + ".class")) {
            if (in == null) {
               throw new IOException("no class file of " + c.getName());
            }

            ClassNode node = new ClassNode();
            new ClassReader(in).accept(node, 7);

            for (MethodNode m : node.methods) {
               if (m.name.equals(method)) {
                  return true;
               }
            }
         }
      }

      return false;
   }
}
