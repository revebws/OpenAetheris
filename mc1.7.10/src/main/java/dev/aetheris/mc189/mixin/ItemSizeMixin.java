package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_75615713;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90901456;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_35412243.class})
public abstract class ItemSizeMixin {
   private static final String PUSH = "Lorg/lwjgl/opengl/GL11;glPushMatrix()V";
   private static final String ITEM = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;I)V";
   @Shadow
   private Minecraft f_80252110;
   @Shadow
   private C_88708284 f_85016326;
   @Shadow
   private int f_76702004;
   @Shadow
   private float f_47136511;
   @Shadow
   private float f_46631024;
   @Unique
   private boolean aetheris$mirrored;

   @Inject(
      method = {"renderHandF"},
      expect = 3,
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lorg/lwjgl/opengl/GL11;glPushMatrix()V",
         shift = Shift.AFTER,
         remap = false
      ), @At(
         value = "INVOKE",
         ordinal = 3,
         target = "Lorg/lwjgl/opengl/GL11;glPushMatrix()V",
         shift = Shift.AFTER,
         remap = false
      ), @At(
         value = "INVOKE",
         ordinal = 4,
         target = "Lorg/lwjgl/opengl/GL11;glPushMatrix()V",
         shift = Shift.AFTER,
         remap = false
      )}
   )
   private void aetheris$place(float partial, CallbackInfo ci) {
      this.aetheris$mirrored = Features.ITEM_SIZE.leftHanded(this.f_85016326 != null && this.f_85016326.m_23235460() instanceof C_75615713);
      if (this.aetheris$mirrored) {
         GL11.glScalef(-1.0F, 1.0F, 1.0F);
         GL11.glCullFace(1028);
      }

      if (this.f_85016326 != null) {
         Features.ITEM_SIZE.place();
      }
   }

   @Inject(
      method = {"renderHandF"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderHelper;disableStandardItemLighting()V"
      )}
   )
   private void aetheris$unmirror(float partial, CallbackInfo ci) {
      if (this.aetheris$mirrored) {
         GL11.glCullFace(1029);
         this.aetheris$mirrored = false;
      }
   }

   @Inject(
      method = {"renderHandF"},
      expect = 2,
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;I)V"
      ), @At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;I)V"
      )}
   )
   private void aetheris$scale(float partial, CallbackInfo ci) {
      Features.ITEM_SIZE.scale();
   }

   @Inject(
      method = {"resetEquippedProgress", "resetEquippedProgress2"},
      at = {@At("TAIL")}
   )
   private void aetheris$steadyBucket(CallbackInfo ci) {
      if (Features.ITEM_SIZE.isEnabled() && Features.ITEM_SIZE.bucket.get() && this.f_80252110.f_28396371 != null) {
         C_88708284 stack = this.f_80252110.f_28396371.f_29439708.m_27760697();
         if (stack != null && stack.m_23235460() instanceof C_90901456) {
            this.f_76702004 = this.f_80252110.f_28396371.f_29439708.f_13682807;
            this.f_85016326 = stack;
            this.f_46631024 = this.f_47136511 = 1.0F;
         }
      }
   }
}
