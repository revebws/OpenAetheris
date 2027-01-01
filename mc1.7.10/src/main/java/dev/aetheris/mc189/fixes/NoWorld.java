package dev.aetheris.mc189.fixes;

import dev.aetheris.mc189.mixin.EntityRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_73390696;

public final class NoWorld {
   private NoWorld() {
   }

   public static void follows(Minecraft mc) {
      if (mc.f_48619021 != null) {
         mc.f_48619021.m_96356728(null);
      }

      if (mc.f_49464910 != null) {
         mc.f_49464910.m_86295162(null);
      }

      C_73390696.f_87512249.m_34727906(null);
      C_73390696.f_87512249.f_99707055 = null;
      C_32232284 entities = mc.getRenderManager();
      if (entities != null) {
         entities.f_95552023 = null;
         entities.f_37411277 = null;
      }

      mc.f_30642501 = null;
      mc.f_81460813 = null;
      if (mc.f_19113424 != null) {
         ((EntityRendererAccessor)mc.f_19113424).aetheris$pointedEntity(null);
      }
   }
}
