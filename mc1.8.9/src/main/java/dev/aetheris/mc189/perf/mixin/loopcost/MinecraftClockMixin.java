package dev.aetheris.mc189.perf.mixin.loopcost;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(
   value = {Minecraft.class},
   priority = 500
)
public abstract class MinecraftClockMixin {
   @Overwrite
   public static long m_55160953() {
      return System.nanoTime() / 1000000L;
   }
}
