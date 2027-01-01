package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.mixin.skins3d.ModelRendererListAccessor;
import net.minecraft.unmapped.C_02041937;
import net.minecraft.unmapped.C_94760802;

public final class PartModels {
   private PartModels() {
   }

   public static void free(C_94760802 part) {
      ModelBake.free(part);
      TickScene.dirtyAll();
      TileKeep.changed();
      ModelRendererListAccessor list = (ModelRendererListAccessor)part;
      if (list.aetheris$compiled()) {
         C_02041937.m_85760970(list.aetheris$list(), 1);
         list.aetheris$compiled(false);
      }
   }

   public static int alive() {
      return ModelBake.alive();
   }
}
