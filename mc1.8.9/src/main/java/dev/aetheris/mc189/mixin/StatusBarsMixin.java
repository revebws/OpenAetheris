package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.MountBars;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class StatusBarsMixin {
   @Shadow
   @Final
   private Minecraft f_18124716;
   @Shadow
   private int f_86797423;

   @ModifyArg(
      method = {"renderPlayerStats"},
      index = 1,
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=mountHealth"}
         )
      )},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;drawTexturedModalRect(IIIIII)V"
      )}
   )
   private int aetheris$rowUp(int y) {
      return MountBars.mount(this.f_18124716) instanceof C_74425583 ? y - 10 : y;
   }

   @Inject(
      method = {"renderPlayerStats"},
      at = {@At(
         value = "INVOKE_STRING",
         args = {"ldc=air"},
         target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V"
      )}
   )
   private void aetheris$hunger(C_43718703 sr, CallbackInfo ci) {
      if (MountBars.mount(this.f_18124716) != null) {
         C_40996800 player = (C_40996800)this.f_18124716.m_67314413();
         int right = sr.m_39119333() / 2 + 91;
         int top = sr.m_16103615() - 39;
         int food = player.m_78327552().m_29515665();
         boolean effect = player.m_27258118(C_26934808.f_62712340);
         boolean trembles = player.m_78327552().m_46919241() <= 0.0F && this.f_86797423 % (Math.max(0, food) * 3 + 1) == 0;
         C_29058632 gui = (C_29058632)(Object)this;

         for (int i = 0; i < 10; i++) {
            int x = right - i * 8 - 9;
            int y = trembles ? top + Math.floorMod(this.f_86797423 * 31 + i * i * 7, 3) - 1 : top;
            gui.m_66359748(x, y, effect ? 133 : 16, 27, 9, 9);
            if (i * 2 < food) {
               gui.m_66359748(x, y, (effect ? 88 : 52) + (i * 2 + 1 == food ? 9 : 0), 27, 9, 9);
            }
         }
      }
   }

   @ModifyExpressionValue(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/EntityPlayerSP;isRidingHorse()Z"
      )}
   )
   private boolean aetheris$experience(boolean horse) {
      return horse && !Features.STATUS_BARS.keepsExperience(this.f_18124716.f_17639899.m_65722964(), this.f_18124716.f_28396371.m_84682328() > 0.0F);
   }

   @ModifyArg(
      method = {"renderSelectedItem"},
      index = 2,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;FFI)I"
      )}
   )
   private float aetheris$nameUp(float y) {
      return y - MountBars.textsUp(this.f_18124716);
   }
}
