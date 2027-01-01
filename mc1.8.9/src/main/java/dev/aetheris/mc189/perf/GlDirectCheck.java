package dev.aetheris.mc189.perf;

import java.util.Arrays;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

final class GlDirectCheck {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final String OVERWRITE = "Lorg/spongepowered/asm/mixin/Overwrite;";
   private static final String MERGED = "Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;";
   private static final String STEPS = "dev/aetheris/mc189/perf/GlMatrixSteps";
   static int replaced;

   private GlDirectCheck() {
   }

   static void run(ClassNode target, String mixinName, ClassNode mixin) {
      for (MethodNode m : mixin.methods) {
         if (has(m.visibleAnnotations, "Lorg/spongepowered/asm/mixin/Overwrite;") || has(m.invisibleAnnotations, "Lorg/spongepowered/asm/mixin/Overwrite;")) {
            MethodInsnNode step = stepCall(m);
            if (step != null) {
               MethodNode t = find(target, m.name, m.desc);
               if (t == null) {
                  LOGGER.error("[gldirect] {}{} is missing from {}", m.name, m.desc, target.name);
               } else {
                  String by = mergedBy(t);
                  if (!mixinName.equals(by)) {
                     replaced++;
                     if ((t.access & 8) != 0 && Arrays.equals((Object[])Type.getArgumentTypes(t.desc), (Object[])Type.getArgumentTypes(step.desc))) {
                        LOGGER.error(
                           "[gldirect] {}{} of {} was overwritten by {}; its arcentity, matrices and d3d11frame steps run at the head of that body",
                           t.name,
                           t.desc,
                           target.name,
                           by
                        );
                        InsnList head = new InsnList();
                        int slot = 0;

                        for (Type a : Type.getArgumentTypes(t.desc)) {
                           head.add(new VarInsnNode(a.getOpcode(21), slot));
                           slot += a.getSize();
                        }

                        head.add(new MethodInsnNode(184, "dev/aetheris/mc189/perf/GlMatrixSteps", step.name, step.desc, false));
                        LabelNode go = new LabelNode();
                        head.add(new JumpInsnNode(153, go));
                        head.add(new InsnNode(177));
                        head.add(go);
                        t.instructions.insert(head);
                     } else {
                        LOGGER.error(
                           "[gldirect] {}{} of {} was overwritten by {}; its arcentity, matrices and d3d11frame steps do not fit that body and are lost",
                           t.name,
                           t.desc,
                           target.name,
                           by
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static MethodInsnNode stepCall(MethodNode m) {
      for (AbstractInsnNode i = m.instructions.getFirst(); i != null; i = i.getNext()) {
         if (i instanceof MethodInsnNode c && c.getOpcode() == 184 && "dev/aetheris/mc189/perf/GlMatrixSteps".equals(c.owner) && c.desc.endsWith(")Z")) {
            return c;
         }
      }

      return null;
   }

   private static MethodNode find(ClassNode c, String name, String desc) {
      for (MethodNode m : c.methods) {
         if (m.name.equals(name) && m.desc.equals(desc)) {
            return m;
         }
      }

      return null;
   }

   private static String mergedBy(MethodNode m) {
      for (List<AnnotationNode> list : Arrays.asList(m.visibleAnnotations, m.invisibleAnnotations)) {
         if (list != null) {
            for (AnnotationNode a : list) {
               if ("Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;".equals(a.desc) && a.values != null) {
                  for (int i = 0; i + 1 < a.values.size(); i += 2) {
                     if ("mixin".equals(a.values.get(i))) {
                        return String.valueOf(a.values.get(i + 1));
                     }
                  }
               }
            }
         }
      }

      return "vanilla";
   }

   private static boolean has(List<AnnotationNode> list, String desc) {
      if (list != null) {
         for (AnnotationNode a : list) {
            if (desc.equals(a.desc)) {
               return true;
            }
         }
      }

      return false;
   }
}
