import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Compares original and rebuilt bytecode, method by method: CompareClasses original.jar classesDir [-v] */
public class CompareClasses {
   static Map<String, ClassNode> load(byte[] b, Map<String, ClassNode> m) {
      ClassNode c = new ClassNode();
      new ClassReader(b).accept(c, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
      m.put(c.name, c);
      return m;
   }

   static String handle(ClassNode c, Object o, boolean exact, Set<String> seen) {
      if (o instanceof Handle h && h.getOwner().equals(c.name) && h.getName().startsWith("lambda$")) {
         for (MethodNode m : c.methods)
            if (m.name.equals(h.getName()) && m.desc.equals(h.getDesc()) && seen.add(m.name + m.desc)) return "{" + m.desc + text(c, m, exact, seen) + "}";
         return "{rec}";
      }
      return String.valueOf(o);
   }

   static String text(ClassNode c, MethodNode m, boolean exact, Set<String> seen) {
      Map<Object, Integer> slots = new HashMap<>(), labels = new HashMap<>();
      List<String> out = new ArrayList<>();
      for (AbstractInsnNode i : m.instructions) {
         String s = null;
         int op = i.getOpcode();
         if (i instanceof MethodInsnNode x) s = "call " + x.owner + "." + x.name + x.desc;
         else if (i instanceof FieldInsnNode x) s = op + " " + x.owner + "." + x.name;
         else if (i instanceof LdcInsnNode x) s = "const " + x.cst;
         else if (i instanceof InvokeDynamicInsnNode x) {
            StringBuilder b = new StringBuilder("indy " + x.name + x.desc);
            for (Object o : x.bsmArgs) b.append(' ').append(handle(c, o, exact, seen));
            s = b.toString();
         } else if (exact) {
            if (i instanceof VarInsnNode x) s = op + " v" + slots.computeIfAbsent(x.var, k -> slots.size());
            else if (i instanceof IincInsnNode x) s = "inc v" + slots.computeIfAbsent(x.var, k -> slots.size()) + x.incr;
            else if (i instanceof JumpInsnNode x) s = op + " L" + labels.computeIfAbsent(x.label, k -> labels.size());
            else if (i instanceof TypeInsnNode x) s = op + x.desc;
            else if (i instanceof IntInsnNode x) s = op + " " + x.operand;
            else if (op >= 0) s = "" + op;
         } else if (i instanceof IntInsnNode x) s = "const " + x.operand;
         else if (i instanceof TypeInsnNode x && op != Opcodes.CHECKCAST) s = op + x.desc;
         if (s != null && !exact) {
            s = s.replaceAll("\\$SwitchMap\\$[\\w$]+", "SwitchMap").replaceAll("call [\\w/$]+\\.iterator\\(\\)", "call iterator()");
            if (s.contains("requireNonNull(Ljava/lang/Object;)")) continue;
         }
         if (s != null) out.add(s);
      }
      if (!exact) return String.join("\n", new TreeSet<>(out));
      return String.join("\n", out);
   }

   /** For every lambda in a method: what was last stored in each local variable that it captures. */
   static List<String> captures(MethodNode m) {
      List<String> all = new ArrayList<>();
      Map<Integer, String> stored = new HashMap<>();
      int slot = (m.access & Opcodes.ACC_STATIC) != 0 ? 0 : 1, arg = 0;
      for (Type t : Type.getArgumentTypes(m.desc)) { stored.put(slot, "arg" + arg++); slot += t.getSize(); }
      AbstractInsnNode last = null;
      for (AbstractInsnNode i : m.instructions) {
         if (i.getOpcode() < 0) continue;
         if (i instanceof VarInsnNode x && x.getOpcode() >= Opcodes.ISTORE) stored.put(x.var, origin(last, stored));
         if (i instanceof InvokeDynamicInsnNode x && !x.name.startsWith("makeConcat")) {
            List<String> got = new ArrayList<>();
            AbstractInsnNode b = i.getPrevious();
            for (int n = Type.getArgumentTypes(x.desc).length; n > 0 && b != null; b = b.getPrevious()) {
               if (b.getOpcode() < 0) continue;
               if (!(b instanceof VarInsnNode v) || v.getOpcode() >= Opcodes.ISTORE) break;
               got.add(stored.getOrDefault(v.var, "this"));
               n--;
            }
            Collections.sort(got);
            all.add(x.name + got);
         }
         last = i;
      }
      Collections.sort(all);
      return all;
   }

   static String origin(AbstractInsnNode i, Map<Integer, String> stored) {
      while (i != null && (i.getOpcode() < 0 || i.getOpcode() == Opcodes.CHECKCAST)) i = i.getPrevious();
      if (i instanceof MethodInsnNode x) return x.name + x.desc;
      if (i instanceof FieldInsnNode x) return x.name;
      if (i instanceof VarInsnNode x) return stored.getOrDefault(x.var, "this");
      return i == null ? "?" : "op" + i.getOpcode();
   }

   public static void main(String[] a) throws Exception {
      Map<String, ClassNode> was = new TreeMap<>(), now = new TreeMap<>();
      try (ZipFile z = new ZipFile(a[0])) {
         for (ZipEntry e : Collections.list(z.entries())) if (e.getName().endsWith(".class")) load(z.getInputStream(e).readAllBytes(), was);
      }
      try (var s = Files.walk(Path.of(a[1]))) {
         for (Path p : (Iterable<Path>) s::iterator) if (p.toString().endsWith(".class")) load(Files.readAllBytes(p), now);
      }
      int same = 0, effects = 0;
      List<String> diff = new ArrayList<>();
      for (ClassNode c : was.values()) {
         ClassNode d = now.get(c.name);
         if (d == null) { diff.add("MISSING CLASS " + c.name); continue; }
         for (MethodNode m : c.methods) {
            if (m.name.startsWith("lambda$") || (m.access & Opcodes.ACC_SYNTHETIC) != 0) continue;
            MethodNode n = d.methods.stream().filter(x -> x.name.equals(m.name) && x.desc.equals(m.desc)).findFirst().orElse(null);
            String id = c.name + "." + m.name + m.desc;
            if (n == null) { diff.add("MISSING " + id); continue; }
            if (text(c, m, true, new HashSet<>()).equals(text(d, n, true, new HashSet<>()))) { same++; continue; }
            Set<String> x = new TreeSet<>(List.of(text(c, m, false, new HashSet<>()).split("\n"))), y = new TreeSet<>(List.of(text(d, n, false, new HashSet<>()).split("\n")));
            if (!captures(m).equals(captures(n))) System.out.println("CAPTURE " + id + "\n   - " + captures(m) + "\n   + " + captures(n));
            if (x.equals(y)) { effects++; continue; }
            Set<String> l = new TreeSet<>(x), r = new TreeSet<>(y); l.removeAll(y); r.removeAll(x);
            diff.add("DIFF " + id + (a.length > 2 ? "\n   - " + String.join("\n   - ", l) + "\n   + " + String.join("\n   + ", r) : ""));
         }
      }
      for (String n : now.keySet()) if (!was.containsKey(n)) diff.add("EXTRA CLASS " + n);
      diff.forEach(System.out::println);
      System.out.println("identical=" + same + " same-operations=" + effects + " different=" + diff.size());
   }
}
