package dev.aetheris.mc189.gui;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import net.minecraft.unmapped.C_08565163;
import net.minecraft.unmapped.C_74087615;

final class WorldVersion {
   private WorldVersion() {
   }

   static String newer(File world) {
      for (String name : new String[]{"level.dat", "level.dat_old"}) {
         try {
            String var6;
            try (InputStream in = Files.newInputStream(world.toPath().resolve(name))) {
               var6 = newer(C_08565163.m_38706312(in));
            }

            return var6;
         } catch (RuntimeException | IOException var10) {
         }
      }

      return null;
   }

   static String newer(C_74087615 file) {
      C_74087615 data = file.m_81819352("Data");
      if (data.m_35587574("DataVersion") <= 0) {
         return null;
      } else {
         String name = data.m_81819352("Version").m_47517355("Name").trim();
         return !name.isEmpty() && name.length() <= 32 ? name : "a newer version";
      }
   }
}
