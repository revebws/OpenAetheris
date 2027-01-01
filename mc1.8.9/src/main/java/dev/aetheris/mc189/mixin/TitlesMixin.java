package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.hud.Overlay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin({C_97866173.class})
public abstract class TitlesMixin {
   @Shadow
   @Final
   private Minecraft f_18124716;
   @Shadow
   private String f_53236833;
   @Shadow
   private String f_62781793;

   @WrapOperation(
      method = {"renderGameOverlay"},
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=titleAndSubtitle"}
         )
      )},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/renderer/GlStateManager;translate(FFF)V"
      )}
   )
   private void aetheris$titlePlace(float x, float y, float z, Operation<Void> original) {
      C_43718703 screen = new C_43718703(this.f_18124716);
      if (Overlay.TITLE.isMoved()) {
         Overlay.TITLE.place(Features.TITLES.x(x, screen.m_39119333()), Features.TITLES.y(y, screen.m_16103615()));
      } else {
         original.call(Features.TITLES.x(x, screen.m_39119333()), Features.TITLES.y(y, screen.m_16103615()), z);
      }
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;scale(FFF)V",
         ordinal = 0
      )}
   )
   private void aetheris$titleScale(float x, float y, float z, Operation<Void> original) {
      this.aetheris$scale(this.f_53236833, x, y, z, original);
   }

   @WrapOperation(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;scale(FFF)V",
         ordinal = 1
      )}
   )
   private void aetheris$subtitleScale(float x, float y, float z, Operation<Void> original) {
      this.aetheris$scale(this.f_62781793, x, y, z, original);
   }

   @Unique
   private void aetheris$scale(String line, float x, float y, float z, Operation<Void> original) {
      if (!Features.TITLES.isEnabled()) {
         original.call(x, y, z);
      } else {
         float scale = Features.TITLES.scale(x, this.f_18124716.f_21497584.m_09235706(line), new C_43718703(this.f_18124716).m_39119333()) / x;
         original.call(x * scale, y * scale, z * scale);
      }
   }

   @WrapWithCondition(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;FFIZ)I",
         ordinal = 0
      )}
   )
   private boolean aetheris$title(C_23014920 font, String text, float x, float y, int color, boolean shadow) {
      return Features.TITLES.title();
   }

   @WrapWithCondition(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;FFIZ)I",
         ordinal = 1
      )}
   )
   private boolean aetheris$subtitle(C_23014920 font, String text, float x, float y, int color, boolean shadow) {
      return Features.TITLES.subtitle();
   }
}
