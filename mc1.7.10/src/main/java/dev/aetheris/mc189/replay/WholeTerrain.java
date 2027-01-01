package dev.aetheris.mc189.replay;

import dev.aetheris.mc1710.mixin.SectionsAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_93187338;

final class WholeTerrain {
   private static final int MOST_ROUNDS = 64;

   private WholeTerrain() {
   }

   static boolean await(Minecraft mc, C_93187338 camera, double partialTicks, boolean queued, long nanos) {
      C_24384787 rg = mc.f_48619021;
      SectionsAccessor all = (SectionsAccessor)rg;
      C_74425583 eyes = mc.f_63700667;
      long end = System.nanoTime() + nanos;
      if (moved(all, eyes)) {
         all.aetheris$put(C_45510667.m_80489169(eyes.f_78826675), C_45510667.m_80489169(eyes.f_31030949), C_45510667.m_80489169(eyes.f_97691941));
      }

      for (int round = 0; round < 64; round++) {
         walk(mc, camera, partialTicks);
         boolean built = false;

         for (C_68333747 c : all.aetheris$sections()) {
            if (c.f_51933456 && (c.f_09460685 || queued)) {
               if (System.nanoTime() > end) {
                  return false;
               }

               c.m_09308913(eyes);
               c.f_51933456 = false;
               built = true;
            }
         }

         if (!built) {
            all.aetheris$listed().removeIf(cx -> cx == null || !cx.f_51933456);
            return true;
         }
      }

      return true;
   }

   private static boolean moved(SectionsAccessor all, C_74425583 eyes) {
      double x = eyes.f_78826675 - all.aetheris$putX();
      double y = eyes.f_31030949 - all.aetheris$putY();
      double z = eyes.f_97691941 - all.aetheris$putZ();
      return eyes.f_04365121 != all.aetheris$putChunkX()
         || eyes.f_41825647 != all.aetheris$putChunkY()
         || eyes.f_49167582 != all.aetheris$putChunkZ()
         || x * x + y * y + z * z > 16.0;
   }

   static void walk(Minecraft mc, C_93187338 camera, double partialTicks) {
      mc.f_48619021.m_82525246(camera, (float)partialTicks);

      for (C_68333747 c : ((SectionsAccessor)mc.f_48619021).aetheris$sections()) {
         if (c.f_51933456 || !c.m_09380555()) {
            c.m_57353452(camera);
         }
      }
   }
}
