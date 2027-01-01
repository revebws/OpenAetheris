package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin({C_97866173.class})
public abstract class HudAnimationsMixin {
   @Shadow
   @Final
   private Minecraft f_18124716;
   @Shadow
   private int f_86797423;
   @Shadow
   private int f_17305341;

   @ModifyExpressionValue(
      method = {"renderPlayerStats"},
      slice = {@Slice(
         id = "second",
         from = @At(
            value = "FIELD",
            opcode = 180,
            ordinal = 0,
            target = "Lnet/minecraft/client/gui/GuiIngame;updateCounter:I"
         )
      )},
      at = {@At(
         value = "FIELD",
         opcode = 180,
         ordinal = 0,
         target = "Lnet/minecraft/client/gui/GuiIngame;healthUpdateCounter:J"
      ), @At(
         value = "FIELD",
         opcode = 180,
         ordinal = 0,
         slice = "second",
         target = "Lnet/minecraft/client/gui/GuiIngame;healthUpdateCounter:J"
      )}
   )
   private long aetheris$blink(long deadline) {
      AnimationsModule a = AnimationsModule.active();
      if (a != null && a.hearts.get()) {
         C_40996800 player = (C_40996800)(this.f_18124716.m_67314413() instanceof C_40996800 p ? p : this.f_18124716.f_28396371);
         int immune = player == null ? 0 : player.f_02385719;
         return immune >= 10 && immune / 3 % 2 == 1 ? this.f_86797423 + 3L : Long.MIN_VALUE;
      } else {
         return deadline;
      }
   }

   @ModifyExpressionValue(
      method = {"renderPlayerStats"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/gui/GuiIngame;lastPlayerHealth:I",
         opcode = 180
      )}
   )
   private int aetheris$noFadedHearts(int faded) {
      AnimationsModule a = AnimationsModule.active();
      return a != null && a.hearts.get() ? this.f_17305341 : faded;
   }
}
