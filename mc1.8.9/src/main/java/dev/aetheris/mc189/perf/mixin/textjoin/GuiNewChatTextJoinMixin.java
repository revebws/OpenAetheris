package dev.aetheris.mc189.perf.mixin.textjoin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.text.TextJoin;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_51094326;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_51094326.class})
public abstract class GuiNewChatTextJoinMixin {
   @Shadow
   @Final
   private Minecraft f_38089671;

   @Shadow
   public abstract boolean m_96530659();

   @Inject(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/renderer/GlStateManager;pushMatrix()V"
      )}
   )
   private void aetheris$lines(int updateCounter, CallbackInfo ci) {
      TextJoin.chat(this.f_38089671.f_21497584, this.m_96530659());
   }

   @WrapOperation(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiNewChat;drawRect(IIIII)V",
         ordinal = 0
      )}
   )
   private void aetheris$background(int left, int top, int right, int bottom, int color, Operation<Void> game) {
      if (!TextJoin.chatRect(left, top, right, bottom, color)) {
         game.call(left, top, right, bottom, color);
      }
   }

   @Inject(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;popMatrix()V"
      )}
   )
   private void aetheris$linesEnd(int updateCounter, CallbackInfo ci) {
      TextJoin.chatEnd();
   }
}
