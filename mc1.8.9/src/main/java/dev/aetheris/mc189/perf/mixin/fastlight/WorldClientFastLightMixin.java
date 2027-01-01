package dev.aetheris.mc189.perf.mixin.fastlight;

import dev.aetheris.mc189.perf.light.FastLight;
import net.minecraft.unmapped.C_08489468;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_27154081;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_64676926;
import net.minecraft.unmapped.C_90532916;
import net.minecraft.unmapped.C_92766678;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(
   value = {C_34399650.class},
   priority = 500
)
public abstract class WorldClientFastLightMixin extends C_64041439 {
   protected WorldClientFastLightMixin(C_08489468 saveHandler, C_64676926 info, C_90532916 provider, C_27154081 profiler, boolean client) {
      super(saveHandler, info, provider, profiler, client);
   }

   @Override
   public int m_72193523(C_32594356 pos, int lightValue) {
      if (!FastLight.on()) {
         return super.m_72193523(pos, lightValue);
      } else {
         int x = pos.m_32364273();
         int y = pos.m_62825721();
         int z = pos.m_23514936();
         if (y < 0) {
            y = 0;
         }

         boolean noSky = this.f_00524883.m_24546655();
         int sky;
         int block;
         if (x >= -30000000 && z >= -30000000 && x < 30000000 && z < 30000000 && y < 256) {
            C_32594356 at = y == pos.m_62825721() ? pos : new C_32594356(x, y, z);
            C_14917579 chunk = this.m_27928573(x >> 4, z >> 4);
            if (chunk.m_92925147(at).m_41958956().m_48533760()) {
               if (FastLight.COUNT) {
                  FastLight.neighbour();
               }

               return super.m_72193523(pos, lightValue);
            }

            sky = noSky ? 0 : chunk.m_47480762(C_92766678.f_02629467, at);
            block = chunk.m_47480762(C_92766678.f_19924308, at);
         } else {
            sky = noSky ? 0 : C_92766678.f_02629467.f_69975077;
            block = C_92766678.f_19924308.f_69975077;
         }

         if (block < lightValue) {
            block = lightValue;
         }

         int light = sky << 20 | block << 4;
         if (FastLight.COUNT) {
            FastLight.fast();
            if (FastLight.CHECK) {
               FastLight.check(light, super.m_72193523(pos, lightValue));
            }
         }

         return light;
      }
   }
}
