package dev.aetheris.mc189.shaders;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.replay.LookChoice;
import net.minecraft.client.Minecraft;

public final class Shaders {
   public static volatile String status = "";
   public static volatile Shaders.Notice notice;

   private Shaders() {
   }

   public static boolean active() {
      return false;
   }

   public static boolean inWorld() {
      return false;
   }

   public static boolean vignette() {
      return true;
   }

   public static String blursMotion() {
      return null;
   }

   public static boolean sun() {
      return true;
   }

   public static boolean moon() {
      return true;
   }

   public static float clipDistance(float vanilla, Minecraft mc) {
      return 0.0F;
   }

   public static void beforeFrame() {
   }

   public static void compatStage(ArcCompat arc, int scope, int caps, int src, int dst) {
   }

   public static void litParticles(boolean lit) {
   }

   public static boolean supported() {
      return false;
   }

   public static String unsupported() {
      return "Shader packs need Minecraft 1.8.9";
   }

   public static String selected() {
      return "";
   }

   public static boolean pending() {
      return false;
   }

   public static String failure() {
      return null;
   }

   public static void watch(LookChoice look, String recording, Runnable changed) {
   }

   public static void lookChanged() {
   }

   public static void leave() {
   }

   public record Notice(String pack, String text) {
   }
}
