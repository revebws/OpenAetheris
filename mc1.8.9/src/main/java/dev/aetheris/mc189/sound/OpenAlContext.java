package dev.aetheris.mc189.sound;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.sound.OpenAlLibrary;
import org.lwjgl.LWJGLException;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.OpenALException;

public final class OpenAlContext {
   private static final boolean LWJGL_CALL = "lwjgl".equalsIgnoreCase(System.getProperty("aetheris.openal.attributes"));
   private static volatile boolean logged;

   private OpenAlContext() {
   }

   public static void create() throws LWJGLException {
      OpenAlLibrary.loadAhead(AetherisClient.LOGGER::info);
      if (LWJGL_CALL) {
         AL.create();
      } else {
         try {
            AL.create(null, -1, 60, false);
         } catch (OpenALException var1) {
            AL.destroy();
            throw new LWJGLException("The sound device gave no OpenAL context", var1);
         }

         if (!logged) {
            logged = true;
            AetherisClient.LOGGER.info("[sound] OpenAL context created with the device's defaults (no attribute list)");
         }
      }
   }
}
