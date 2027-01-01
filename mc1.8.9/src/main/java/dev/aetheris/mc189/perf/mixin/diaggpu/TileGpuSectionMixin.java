package dev.aetheris.mc189.perf.mixin.diaggpu;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_13509111;
import net.minecraft.unmapped.C_19955580;
import net.minecraft.unmapped.C_22460678;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_44755940;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_57383223;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_82846635;
import net.minecraft.unmapped.C_85546361;
import net.minecraft.unmapped.C_92307791;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_73390696.class})
public abstract class TileGpuSectionMixin {
   @Unique
   private static final boolean aetheris$ON = Boolean.getBoolean("aetheris.diag.gpu.tiles");

   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$tileStart(C_40735137 te, double x, double y, double z, float t, int stage, CallbackInfo ci) {
      if (aetheris$ON) {
         Minecraft.m_20213497().f_40149437.m_31706472(aetheris$kind(te));
      }
   }

   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$tileEnd(C_40735137 te, double x, double y, double z, float t, int stage, CallbackInfo ci) {
      if (aetheris$ON) {
         Minecraft.m_20213497().f_40149437.m_05582507();
      }
   }

   @Unique
   private static String aetheris$kind(C_40735137 te) {
      if (te instanceof C_22460678) {
         return "sign";
      } else if (te instanceof C_44755940) {
         return "skull";
      } else if (te instanceof C_51369719) {
         return "chest";
      } else if (te instanceof C_85546361) {
         return "enderchest";
      } else if (te instanceof C_13509111) {
         return "banner";
      } else if (te instanceof C_92307791) {
         return "beacon";
      } else if (te instanceof C_82846635) {
         return "spawner";
      } else if (te instanceof C_19955580) {
         return "endportal";
      } else {
         return te instanceof C_57383223 ? "enchanting" : "other";
      }
   }
}
