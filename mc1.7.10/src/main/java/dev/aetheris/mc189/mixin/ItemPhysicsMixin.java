package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_03670941;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_84615110.class})
public abstract class ItemPhysicsMixin {
   private static final String ITEM = "renderF(Lnet/minecraft/entity/item/EntityItem;DDDFF)V";
   private static final String FLAT = "renderF(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/client/render/texture/Sprite;IFFFF)V";
   private static final String TRANSLATE = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V";
   private static final String ROTATE = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V";

   @Unique
   private static boolean aetheris$lies() {
      return Features.ITEM_PHYSICS.isEnabled() && !C_84615110.f_49526749;
   }

   @Unique
   private static Float aetheris$blockHalf(C_88708284 stack) {
      if (stack.m_57694235() == 0 && stack.m_23235460() instanceof C_71827890) {
         int type = C_81592558.m_39854697(stack.m_23235460()).m_43136364();
         return !C_03670941.m_23090332(type) ? null : type != 1 && type != 19 && type != 12 && type != 2 ? 0.125F : 0.25F;
      } else {
         return null;
      }
   }

   @Unique
   private static float aetheris$tumbled(C_06774341 item, float partialTicks) {
      return item.f_47825615 ? 0.0F : (item.f_48081161 + partialTicks) * 18.0F * Features.ITEM_PHYSICS.tumble.getFloat() / 100.0F;
   }

   @WrapOperation(
      method = {"renderF(Lnet/minecraft/entity/item/EntityItem;DDDFF)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V",
         remap = false
      )}
   )
   private void aetheris$place(
      float x, float y, float z, Operation<Void> original, @Local(argsOnly = true) C_06774341 item, @Local(argsOnly = true,ordinal = 1) double height
   ) {
      if (!aetheris$lies()) {
         original.call(x, y, z);
      } else {
         C_88708284 stack = item.m_93160078();
         Float block = aetheris$blockHalf(stack);
         int size = stack.f_60602012;
         int layers = size < 2 ? 1 : (size < 16 ? 2 : (size < 32 ? 3 : 4));
         original.call(x, (float)height + (block != null ? block : 0.021F * layers), z);
      }
   }

   @WrapOperation(
      method = {"renderF(Lnet/minecraft/entity/item/EntityItem;DDDFF)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V",
         remap = false
      )}
   )
   private void aetheris$block(
      float angle,
      float x,
      float y,
      float z,
      Operation<Void> original,
      @Local(argsOnly = true) C_06774341 item,
      @Local(argsOnly = true,ordinal = 1) float partialTicks
   ) {
      if (!aetheris$lies()) {
         original.call(angle, x, y, z);
      } else {
         original.call(item.f_66400805 * (float) (180.0 / Math.PI), x, y, z);
         float tumbled = aetheris$tumbled(item, partialTicks);
         if (tumbled != 0.0F) {
            GL11.glRotatef(tumbled, 1.0F, 0.0F, 1.0F);
         }
      }
   }

   @WrapOperation(
      method = {"renderF(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/client/render/texture/Sprite;IFFFF)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V",
         remap = false
      ), @At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V",
         remap = false
      )},
      expect = 2
   )
   private void aetheris$flat(
      float angle,
      float x,
      float y,
      float z,
      Operation<Void> original,
      @Local(argsOnly = true) C_06774341 item,
      @Local(argsOnly = true,ordinal = 0) float partialTicks
   ) {
      if (!aetheris$lies()) {
         original.call(angle, x, y, z);
      } else {
         original.call(item.f_66400805 * (float) (180.0 / Math.PI), x, y, z);
         GL11.glRotatef(-90.0F + aetheris$tumbled(item, partialTicks), 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, -0.25F, 0.0F);
      }
   }
}
