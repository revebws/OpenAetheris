package dev.aetheris.mc1710.perf;

import dev.aetheris.system.LwjglShape;
import java.io.IOException;
import java.io.InputStream;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

final class LwjglCheck {
   private static boolean done;
   private static String foreign;

   private LwjglCheck() {
   }

   static synchronized String foreign() {
      if (!done) {
         done = true;

         byte[] gl11;
         try (InputStream in = LwjglCheck.class.getClassLoader().getResourceAsStream("org/lwjgl/opengl/GL11.class")) {
            gl11 = in == null ? null : in.readAllBytes();
         } catch (IOException var6) {
            gl11 = null;
         }

         foreign = LwjglShape.reason(modWithGl11(), gl11);
      }

      return foreign;
   }

   private static String modWithGl11() {
      for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
         if (mod.findPath("org/lwjgl/opengl/GL11.class").isPresent()) {
            return LwjglShape.shown(mod.getMetadata().getName(), mod.getMetadata().getId());
         }
      }

      return null;
   }
}
