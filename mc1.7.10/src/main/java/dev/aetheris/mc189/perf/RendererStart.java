package dev.aetheris.mc189.perf;

import dev.aetheris.core.RendererChoice;
import dev.aetheris.mc189.start.Baked;
import dev.aetheris.shaders.CompileMarker;
import dev.aetheris.shaders.ShaderSettings;
import java.io.IOException;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.LogManager;

public final class RendererStart {
   static final String PACK_NEEDS_D3D11 = "the game started with a shader pack, and those need DirectX 11. Your choice stays and counts again when no pack is on";
   private static final String PROPERTY = "aetheris.renderer";
   private static RendererChoice choice;

   private RendererStart() {
   }

   public static synchronized RendererChoice choice() {
      if (choice == null) {
         String given = System.getProperty("aetheris.renderer", "");
         choice = RendererChoice.atStart(given, System.getProperty("aetheris.renderer.at"), gameDir());
         if (given.trim().isEmpty() && !choice.flag().isEmpty()) {
            System.setProperty("aetheris.renderer", choice.flag());
            LogManager.getLogger("aetheris").info("[renderer] {} chosen in Video Settings", choice.flag());
         }
      }

      return choice;
   }

   static String shaderPack() {
      return shaderPack(System.getProperty("aetheris.shaders.pack"), gameDir());
   }

   static String shaderPack(String given, Path dir) {
      String name = given;
      if (given == null && dir != null) {
         try {
            name = ShaderSettings.read(dir.resolve("optionsshaders.txt")).pack;
            if (name.equals(new CompileMarker(dir.resolve("aetheris").resolve("shader-compiling.txt")).leftover())) {
               name = null;
            }
         } catch (RuntimeException | IOException var4) {
            name = null;
         }
      }

      return name != null && !name.isEmpty() && !name.equals("OFF") && !name.equals("(internal)") ? name : null;
   }

   private static Path gameDir() {
      try {
         return Baked.on() ? Baked.gameDir() : FabricLoader.getInstance().getGameDir();
      } catch (LinkageError | RuntimeException var1) {
         return null;
      }
   }
}
