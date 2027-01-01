package dev.aetheris.mc189.perf;

import dev.aetheris.mc189.start.Baked;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public final class ForeignHooks {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final String MERGED = "Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;";
   private static final String REDIRECT = "Lorg/spongepowered/asm/mixin/injection/Redirect;";
   private static final String EXTRAS = "Lcom/llamalad7/mixinextras/";
   private static final String OURS = "dev.aetheris.mc189.";
   public static volatile boolean sidebar;
   public static volatile boolean entityLoop;
   private static final Set<String> SOURCES = Set.of(
      "getCombinedLight",
      "getLightFromNeighborsFor",
      "getLightFor",
      "getLightFromNeighbors",
      "getLight",
      "getLightBrightness",
      "getLightSubtracted",
      "getExtSkylightValue",
      "getExtBlocklightValue",
      "get",
      "getFromIndex",
      "getBrightnessForRender",
      "getMaxRenderDistanceSquared"
   );
   private static final String SHADOW = "Lorg/spongepowered/asm/mixin/Shadow;";
   private static final Map<String, ForeignHooks.Watched> WATCHED = new ConcurrentHashMap<>();

   private ForeignHooks() {
   }

   static void watch(String mixin, ClassNode cls, ClassNode marker) {
      Set<String> methods = ConcurrentHashMap.newKeySet();
      String missing = null;

      for (MethodNode s : marker.methods) {
         if (annotated(s, "Lorg/spongepowered/asm/mixin/Shadow;")) {
            methods.add(s.name + s.desc);
            if (cls.methods.stream().noneMatch(mx -> mx.name.equals(s.name) && mx.desc.equals(s.desc))) {
               missing = s.name;
            }
         }
      }

      WATCHED.put(mixin.substring(mixin.lastIndexOf(46) + 1), new ForeignHooks.Watched(methods, foreignMethods(cls, methods), missing));
      if (mixin.endsWith(".TileEntityRangeHooksMixin")) {
         for (MethodNode m : cls.methods) {
            String by = methods.contains(m.name + m.desc) ? other(null, mixin(m)) : null;
            if (by != null) {
               LOGGER.info("[perf] block entity distance: the setting has no effect, {} decides the distance", by);
            }
         }
      }
   }

   static Map<String, String> foreignMethods(ClassNode cls, Set<String> watched) {
      Map<String, String> merged = new HashMap<>();

      for (MethodNode m : cls.methods) {
         String mixin = other(null, mixin(m));
         if (mixin != null) {
            merged.put(m.name + m.desc, mixin);
         }
      }

      Map<String, String> found = new LinkedHashMap<>();
      if (merged.isEmpty()) {
         return found;
      } else {
         for (MethodNode mx : cls.methods) {
            String by = merged.get(mx.name + mx.desc);

            for (AbstractInsnNode n = mx.instructions.getFirst(); n != null && by == null; n = n.getNext()) {
               if (n instanceof MethodInsnNode c && c.owner.equals(cls.name) && c.name.indexOf(36) >= 0) {
                  by = merged.get(c.name + c.desc);
               }
            }

            if (by != null) {
               found.put(mx.name + mx.desc, by);
            }
         }

         for (MethodNode h : cls.methods) {
            String by = merged.get(h.name + h.desc);

            for (String name : by == null ? List.<String>of() : wrapped(h)) {
               for (String w : watched) {
                  if (name.equals(w.substring(0, w.indexOf(40))) || SOURCES.contains(name)) {
                     found.putIfAbsent(w, by);
                  }
               }
            }
         }

         return found;
      }
   }

   public static String in(String owner, String... mixins) {
      if (Baked.on()) {
         return null;
      } else {
         ForeignHooks.Watched names = WATCHED.get(owner);

         for (String mixin : mixins) {
            ForeignHooks.Watched w = WATCHED.get(mixin);
            if (w == null || names == null || w.missing != null) {
               return mixin + (w != null && names != null ? " found no method " + w.missing : " was not applied");
            }

            Set<String> methods = w.methods.isEmpty() ? names.methods : w.methods;

            for (Entry<String, String> e : w.foreign.entrySet()) {
               if (methods.contains(e.getKey())) {
                  return e.getValue() + " in " + mixin.substring(0, mixin.indexOf("Hooks")) + "." + e.getKey();
               }
            }
         }

         return null;
      }
   }

   private static boolean annotated(MethodNode m, String desc) {
      for (List<AnnotationNode> list : Arrays.asList(m.visibleAnnotations, m.invisibleAnnotations)) {
         if (list != null && list.stream().anyMatch(a -> a.desc.equals(desc))) {
            return true;
         }
      }

      return false;
   }

   static void checkSidebar(ClassNode guiIngame) {
      String by = foreign(guiIngame, "aetheris$keptSidebar", "renderScoreboard");
      if (by != null) {
         sidebar = true;
         LOGGER.info("[perf] sidebarmemo: off, {} changes the sidebar too", by);
      }
   }

   static void checkEntityLoop(ClassNode renderGlobal) {
      String by = foreign(renderGlobal, "aetheris$sceneEnter", "renderEntities");
      if (by != null) {
         entityLoop = true;
         LOGGER.info("[perf] tickscene: off, {} has code in the entity loop", by);
      }
   }

   static void checkSteppedBack(ClassNode cls, String mixin, ClassNode ours) {
      for (MethodNode h : ours.methods) {
         if (steppedBack(cls, h)) {
            LOGGER.info("[perf] {}: off, another mod changes the same place ({})", Opt.nameOf(mixin), h.name);
         }
      }
   }

   static boolean steppedBack(ClassNode cls, MethodNode handler) {
      boolean optional = false;

      for (AnnotationNode a : handler.visibleAnnotations == null ? List.<AnnotationNode>of() : handler.visibleAnnotations) {
         optional |= a.desc.equals("Lorg/spongepowered/asm/mixin/injection/Redirect;") && Integer.valueOf(0).equals(value(a, "require"));
      }

      for (MethodNode m : optional ? cls.methods : List.<MethodNode>of()) {
         for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n instanceof MethodInsnNode c && c.owner.equals(cls.name) && c.name.endsWith(handler.name)) {
               return false;
            }
         }
      }

      return optional;
   }

   static String foreign(ClassNode cls, String handler, String named) {
      Map<String, String> merged = new HashMap<>();

      for (MethodNode m : cls.methods) {
         String mixin = mixin(m);
         if (mixin != null) {
            merged.put(m.name + m.desc, mixin);
         }
      }

      for (MethodNode mx : cls.methods) {
         String found = null;
         boolean target = false;

         for (AbstractInsnNode n = mx.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n instanceof MethodInsnNode c && c.owner.equals(cls.name)) {
               target |= c.name.contains(handler);
               found = other(found, merged.get(c.name + c.desc));
            }
         }

         if (target) {
            found = other(found, mixin(mx));

            for (MethodNode h : cls.methods) {
               if (wraps(h, mx, named)) {
                  found = other(found, mixin(h));
               }
            }

            return found;
         }
      }

      return null;
   }

   private static String other(String found, String mixin) {
      return found == null && mixin != null && !mixin.startsWith("dev.aetheris.mc189.") ? mixin : found;
   }

   private static boolean wraps(MethodNode h, MethodNode m, String named) {
      for (String name : wrapped(h)) {
         if (name.equals(m.name) || name.toLowerCase(Locale.ROOT).contains(named.toLowerCase(Locale.ROOT))) {
            return true;
         }
      }

      return false;
   }

   private static List<String> wrapped(MethodNode h) {
      List<String> names = new ArrayList<>();

      for (List<AnnotationNode> list : Arrays.asList(h.visibleAnnotations, h.invisibleAnnotations)) {
         if (list != null) {
            for (AnnotationNode a : list) {
               Object methods = a.desc.startsWith("Lcom/llamalad7/mixinextras/") ? value(a, "method") : null;

               List<?> targets = methods instanceof List<?> l ? l : (methods == null ? List.of() : List.of(methods));
               for (Object o : targets) {
                  String s = String.valueOf(o);
                  String name = s.contains("(") ? s.substring(0, s.indexOf(40)) : s;
                  names.add(name.substring(Math.max(name.lastIndexOf(59), name.lastIndexOf(46)) + 1));
               }
            }
         }
      }

      return names;
   }

   private static String mixin(MethodNode m) {
      for (List<AnnotationNode> list : Arrays.asList(m.visibleAnnotations, m.invisibleAnnotations)) {
         if (list != null) {
            for (AnnotationNode a : list) {
               if ("Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;".equals(a.desc)) {
                  Object mixin = value(a, "mixin");
                  return mixin == null ? null : mixin.toString();
               }
            }
         }
      }

      return null;
   }

   private static Object value(AnnotationNode a, String key) {
      for (int i = 0; a.values != null && i + 1 < a.values.size(); i += 2) {
         if (key.equals(a.values.get(i))) {
            return a.values.get(i + 1);
         }
      }

      return null;
   }

   private record Watched(Set<String> methods, Map<String, String> foreign, String missing) {
   }
}
