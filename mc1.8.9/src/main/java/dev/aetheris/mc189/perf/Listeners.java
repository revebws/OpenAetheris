package dev.aetheris.mc189.perf;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public final class Listeners {
   private static final String API = "org/polyfrost/oneconfig/api/event/v1/";
   private static final String MANAGER = "org/polyfrost/oneconfig/api/event/v1/EventManager";
   private static final String INJECT = "Lorg/spongepowered/asm/mixin/injection/Inject;";
   private final MethodHandle[] asks;

   private Listeners(MethodHandle[] asks) {
      this.asks = asks;
   }

   public static Listeners of(Collection<String> events) throws ReflectiveOperationException {
      ClassLoader loader = Listeners.class.getClassLoader();
      Class<?> manager = Class.forName("org/polyfrost/oneconfig/api/event/v1/EventManager".replace('/', '.'), true, loader);
      MethodHandle ask = MethodHandles.publicLookup()
         .findVirtual(manager, "hasListeners", MethodType.methodType(boolean.class, Class.class))
         .bindTo(manager.getField("INSTANCE").get(null));
      List<MethodHandle> asks = new ArrayList<>();

      for (String event : events) {
         asks.add(MethodHandles.insertArguments(ask, 0, Class.forName(event.replace('/', '.'), false, loader)));
      }

      return new Listeners(asks.toArray(new MethodHandle[0]));
   }

   public boolean any() throws Throwable {
      for (MethodHandle ask : this.asks) {
         if ((boolean)ask.invokeExact()) {
            return true;
         }
      }

      return false;
   }

   static String event(MethodNode handler) {
      if (onlyInjects(handler) && handler.desc.endsWith(")V")) {
         AbstractInsnNode n = next(handler.instructions.getFirst());
         if (n instanceof FieldInsnNode one
            && n.getOpcode() == 178
            && one.owner.equals("org/polyfrost/oneconfig/api/event/v1/EventManager")
            && one.name.equals("INSTANCE")
            && one.desc.equals("Lorg/polyfrost/oneconfig/api/event/v1/EventManager;")) {
            n = next(n.getNext());
            if (n instanceof LdcInsnNode l
               && l.cst instanceof Type event
               && event.getSort() == 10
               && event.getInternalName().startsWith("org/polyfrost/oneconfig/api/event/v1/events/")) {
               n = next(n.getNext());
               if (n instanceof MethodInsnNode ask
                  && n.getOpcode() == 182
                  && ask.owner.equals("org/polyfrost/oneconfig/api/event/v1/EventManager")
                  && ask.name.equals("hasListeners")
                  && ask.desc.equals("(Ljava/lang/Class;)Z")) {
                  n = next(n.getNext());
                  if (n instanceof JumpInsnNode somebody && n.getOpcode() == 154) {
                     n = next(n.getNext());
                     if (n != null && n.getOpcode() == 177) {
                        for (AbstractInsnNode var11 = n.getNext(); var11 != null && var11.getOpcode() < 0; var11 = var11.getNext()) {
                           if (var11 instanceof LabelNode && var11 == somebody.label) {
                              return event.getInternalName();
                           }
                        }

                        return null;
                     } else {
                        return null;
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
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static AbstractInsnNode next(AbstractInsnNode n) {
      while (n != null && n.getOpcode() < 0) {
         n = n.getNext();
      }

      return n;
   }

   private static boolean onlyInjects(MethodNode m) {
      boolean injects = false;

      for (AnnotationNode a : MixinTargets.annotations(m)) {
         if (a.desc.equals("Lorg/spongepowered/asm/mixin/injection/Inject;")) {
            injects = true;
         } else if (!MixinTargets.plain(a)) {
            return false;
         }
      }

      return injects;
   }
}
