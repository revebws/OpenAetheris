package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.OldItemPose;
import dev.aetheris.mc189.VisualSwing;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_51467731;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_83604618.C_68196853;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_35412243.class})
public abstract class HandAnimationsMixin {
   @Shadow
   @Final
   private Minecraft f_80252110;
   @Shadow
   private C_88708284 f_85016326;
   @Shadow
   private int f_76702004;
   @Unique
   private float aetheris$swing;

   @ModifyExpressionValue(
      method = {"renderItemInFirstPerson"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/AbstractClientPlayer;getSwingProgress(F)F"
      )}
   )
   private float aetheris$progress(float actual, float partial) {
      return this.aetheris$swing = VisualSwing.progress(this.f_80252110.f_28396371, actual, partial);
   }

   @ModifyArg(
      method = {"renderItemInFirstPerson"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemRenderer;transformFirstPersonItem(FF)V"
      )},
      index = 1
   )
   private float aetheris$useSwing(float original) {
      AnimationsModule a = AnimationsModule.active();
      if (a != null && this.f_85016326 != null && this.f_80252110.f_28396371.m_91163182() > 0) {
         boolean block = this.f_85016326.m_34822152() == C_51467731.f_88008583;
         return (block ? !a.block.get() : !a.eat.get()) ? original : this.aetheris$swing;
      } else {
         return original;
      }
   }

   @WrapOperation(
      method = {"doBowTransformations"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;scale(FFF)V"
      )}
   )
   private void aetheris$bowStretch(float x, float y, float z, Operation<Void> original) {
      AnimationsModule a = AnimationsModule.active();
      boolean old = a != null && a.bow.get();
      if (old) {
         C_37925375.m_51248307(-335.0F, 0.0F, 0.0F, 1.0F);
         C_37925375.m_51248307(-50.0F, 0.0F, 1.0F, 0.0F);
         C_37925375.m_36201038(0.0F, 0.5F, 0.0F);
      }

      original.call(x, y, z);
      if (old) {
         C_37925375.m_36201038(0.0F, -0.5F, 0.0F);
         C_37925375.m_51248307(50.0F, 0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(335.0F, 0.0F, 0.0F, 1.0F);
      }
   }

   @WrapWithCondition(
      method = {"renderItemInFirstPerson"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/renderer/block/model/ItemCameraTransforms$TransformType;)V"
      )}
   )
   private boolean aetheris$place(C_35412243 self, C_74425583 entity, C_88708284 stack, C_68196853 transform) {
      AnimationsModule a = AnimationsModule.active();
      return a == null || !OldItemPose.firstPerson(self, entity, stack, a);
   }

   @WrapOperation(
      method = {"updateEquippedItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/item/ItemStack;getIsItemStackEqual(Lnet/minecraft/item/ItemStack;)Z"
      )}
   )
   private boolean aetheris$keepPose(C_88708284 previous, C_88708284 current, Operation<Boolean> original) {
      AnimationsModule a = AnimationsModule.active();
      if (a == null || !a.equip.get()) {
         return original.call(previous, current);
      } else if (previous == current) {
         return this.f_76702004 == this.f_80252110.f_28396371.f_29439708.f_13682807;
      } else if (previous.m_23235460() == current.m_23235460() && (current.m_47232453() || previous.m_21098843() == current.m_21098843())) {
         this.f_85016326 = current;
         this.f_76702004 = this.f_80252110.f_28396371.f_29439708.f_13682807;
         return true;
      } else {
         return false;
      }
   }
}
