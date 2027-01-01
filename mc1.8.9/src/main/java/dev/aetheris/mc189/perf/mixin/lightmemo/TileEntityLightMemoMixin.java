package dev.aetheris.mc189.perf.mixin.lightmemo;

import dev.aetheris.mc189.perf.light.LightMemo;
import dev.aetheris.mc189.perf.light.TileLight;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_40735137.class})
public abstract class TileEntityLightMemoMixin implements TileLight {
   @Unique
   private C_64041439 aetheris$lightWorld;
   @Unique
   private int aetheris$lightX;
   @Unique
   private int aetheris$lightY;
   @Unique
   private int aetheris$lightZ;
   @Unique
   private int aetheris$lightValue;
   @Unique
   private int aetheris$lightEpoch;
   @Unique
   private int aetheris$light;

   @Override
   public int aetheris$combinedLight(C_64041439 world, C_32594356 pos, int lightValue) {
      if (!LightMemo.tileOn()) {
         this.aetheris$lightWorld = null;
         return world.m_72193523(pos, lightValue);
      } else {
         int x = pos.m_32364273();
         int y = pos.m_62825721();
         int z = pos.m_23514936();
         int epoch = LightMemo.epoch;
         if (world == this.aetheris$lightWorld
            && epoch == this.aetheris$lightEpoch
            && x == this.aetheris$lightX
            && y == this.aetheris$lightY
            && z == this.aetheris$lightZ
            && lightValue == this.aetheris$lightValue) {
            if (LightMemo.COUNT) {
               LightMemo.hit();
               if (LightMemo.CHECK) {
                  LightMemo.check(this.aetheris$light, world.m_72193523(pos, lightValue));
               }
            }

            return this.aetheris$light;
         } else {
            if (LightMemo.COUNT) {
               LightMemo.miss();
            }

            this.aetheris$lightWorld = null;
            int light = world.m_72193523(pos, lightValue);
            this.aetheris$lightX = x;
            this.aetheris$lightY = y;
            this.aetheris$lightZ = z;
            this.aetheris$lightValue = lightValue;
            this.aetheris$lightEpoch = epoch;
            this.aetheris$light = light;
            this.aetheris$lightWorld = world;
            return light;
         }
      }
   }
}
