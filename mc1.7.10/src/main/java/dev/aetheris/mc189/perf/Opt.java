package dev.aetheris.mc189.perf;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

public final class Opt {
   private static final String MIXIN_PACKAGE = "dev.aetheris.mc189.perf.mixin.";
   private static final Set<String> APPLIED = ConcurrentHashMap.newKeySet();
   private static final Set<String> RENDERER = Set.of("arc", "compat", "d3d11frame", "texmirror", "arcterrain", "tessellate", "wholequads");

   private Opt() {
   }

   public static boolean enabled(String name) {
      return PerfMixinPlugin.perfEnabled() && !"false".equalsIgnoreCase(System.getProperty("aetheris.opt." + name));
   }

   static boolean inert(String name) {
      return RENDERER.contains(name) && !arcFullRequested();
   }

   private static boolean asked(String renderer) {
      return renderer.equalsIgnoreCase(System.getProperty("aetheris.renderer", "").trim());
   }

   public static boolean arcFullAsked() {
      return asked("d3d11") || autoAsked() || d3d12Asked() || vulkanFullAsked();
   }

   public static boolean autoAsked() {
      return asked("auto");
   }

   public static boolean d3d12Asked() {
      return asked("d3d12");
   }

   public static boolean vulkanFullAsked() {
      return asked("vulkan");
   }

   public static boolean arcFullRequested() {
      return arcFullAsked() && RendererCheck.arcUnavailable() == null;
   }

   public static boolean arcFrameRequested() {
      return arcFullRequested();
   }

   public static boolean vkFrameRequested() {
      return vulkanFullAsked() && arcFullRequested();
   }

   public static boolean compatRequested() {
      return arcFullRequested();
   }

   public static boolean texMirrorRequested() {
      return arcFullRequested();
   }

   public static boolean arcFrameTerrainRequested() {
      return arcFullRequested();
   }

   public static boolean arcRequested() {
      return false;
   }

   public static boolean arcFrameEntityRequested() {
      return false;
   }

   public static boolean tebakeRequested() {
      return false;
   }

   public static boolean tickSceneRequested() {
      return false;
   }

   public static boolean parallelRequested() {
      return false;
   }

   public static boolean hudKeepRequested() {
      return false;
   }

   public static boolean hudKeepPossible() {
      return false;
   }

   public static boolean hudKeepAsked() {
      return false;
   }

   public static boolean batchAsked(String name) {
      return false;
   }

   static String nameOf(String mixin) {
      if (!mixin.startsWith("dev.aetheris.mc189.perf.mixin.")) {
         return null;
      } else {
         String rest = mixin.substring("dev.aetheris.mc189.perf.mixin.".length());
         int dot = rest.indexOf(46);
         return dot > 0 ? rest.substring(0, dot) : null;
      }
   }

   static void markApplied(String name) {
      APPLIED.add(name);
   }

   public static void markUsed(String name) {
      APPLIED.add(name);
   }

   public static boolean isApplied(String name) {
      return APPLIED.contains(name);
   }

   public static List<String> applied() {
      return List.copyOf(new TreeSet<>(APPLIED));
   }

   static {
      RendererStart.choice();
   }
}
