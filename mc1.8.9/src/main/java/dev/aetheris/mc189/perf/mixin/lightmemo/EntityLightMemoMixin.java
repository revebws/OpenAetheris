package dev.aetheris.mc189.perf.mixin.lightmemo;

import dev.aetheris.mc189.perf.light.LightMemo;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(
   value = {C_42232651.class},
   priority = 500
)
public abstract class EntityLightMemoMixin {
   @Shadow
   public C_64041439 f_94306729;
   @Shadow
   public double f_78826675;
   @Shadow
   public double f_31030949;
   @Shadow
   public double f_97691941;
   @Unique
   private C_64041439 aetheris$lightWorld;
   @Unique
   private int aetheris$lightX;
   @Unique
   private int aetheris$lightY;
   @Unique
   private int aetheris$lightZ;
   @Unique
   private int aetheris$lightEpoch;
   @Unique
   private int aetheris$light;

   @Shadow
   public abstract float m_75246573();

   @Overwrite
   public int m_81920515(float partialTicks) {
      double eyeY = this.f_31030949 + this.m_75246573();
      C_64041439 world = this.f_94306729;
      if (!LightMemo.on()) {
         this.aetheris$lightWorld = null;
         C_32594356 pos = new C_32594356(this.f_78826675, eyeY, this.f_97691941);
         return world.m_09893682(pos) ? world.m_72193523(pos, 0) : 0;
      } else {
         int x = C_45510667.m_80489169(this.f_78826675);
         int y = C_45510667.m_80489169(eyeY);
         int z = C_45510667.m_80489169(this.f_97691941);
         int epoch = LightMemo.epoch;
         if (world == this.aetheris$lightWorld
            && epoch == this.aetheris$lightEpoch
            && x == this.aetheris$lightX
            && y == this.aetheris$lightY
            && z == this.aetheris$lightZ) {
            if (LightMemo.COUNT) {
               LightMemo.hit();
               if (LightMemo.CHECK) {
                  C_32594356 pos = new C_32594356(x, y, z);
                  LightMemo.check(this.aetheris$light, world.m_09893682(pos) ? world.m_72193523(pos, 0) : 0);
               }
            }

            return this.aetheris$light;
         } else {
            if (LightMemo.COUNT) {
               LightMemo.miss();
            }

            this.aetheris$lightWorld = null;
            C_32594356 pos = new C_32594356(x, y, z);
            int light = world.m_09893682(pos) ? world.m_72193523(pos, 0) : 0;
            this.aetheris$lightX = x;
            this.aetheris$lightY = y;
            this.aetheris$lightZ = z;
            this.aetheris$lightEpoch = epoch;
            this.aetheris$light = light;
            this.aetheris$lightWorld = world;
            return light;
         }
      }
   }
}
