import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Applies a classTweaker file (access changes, injected interfaces) to a jar, for compiling only. */
public class TweakJar {
   public static void main(String[] a) throws Exception {
      Map<String, List<String[]>> rules = new HashMap<>();
      for (String line : Files.readAllLines(Path.of(a[2]))) {
         String[] p = line.trim().split("\\s+");
         if (p.length == 3 && p[0].equals("inject-interface")) rules.computeIfAbsent(p[1], k -> new ArrayList<>()).add(p);
         if (p.length == 5 && p[1].matches("field|method")) rules.computeIfAbsent(p[2], k -> new ArrayList<>()).add(p);
         if (p.length == 3 && p[1].equals("class")) rules.computeIfAbsent(p[2], k -> new ArrayList<>()).add(p);
      }
      try (ZipFile in = new ZipFile(a[0]); ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(Path.of(a[1])))) {
         for (ZipEntry e : Collections.list(in.entries())) {
            byte[] b = in.getInputStream(e).readAllBytes();
            String n = e.getName();
            List<String[]> r = n.endsWith(".class") ? rules.get(n.substring(0, n.length() - 6)) : null;
            if (r != null) b = tweak(b, r);
            out.putNextEntry(new ZipEntry(n));
            out.write(b);
         }
      }
   }

   static int open(int access) {
      return access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED) | Opcodes.ACC_PUBLIC;
   }

   static byte[] tweak(byte[] b, List<String[]> rules) {
      ClassNode c = new ClassNode();
      new ClassReader(b).accept(c, 0);
      for (String[] r : rules) {
         if (r[0].equals("inject-interface")) {
            c.interfaces.add(r[2]);
            if (c.signature != null) c.signature += "L" + r[2] + ";";
         } else if (r[1].equals("class")) {
            c.access = open(c.access);
         } else if (r[1].equals("field")) {
            for (FieldNode f : c.fields) if (f.name.equals(r[3]) && f.desc.equals(r[4])) f.access = r[0].equals("mutable") ? f.access & ~Opcodes.ACC_FINAL : open(f.access);
         } else {
            for (MethodNode m : c.methods) if (m.name.equals(r[3]) && m.desc.equals(r[4])) m.access = open(m.access);
         }
      }
      ClassWriter w = new ClassWriter(0);
      c.accept(w);
      return w.toByteArray();
   }
}
