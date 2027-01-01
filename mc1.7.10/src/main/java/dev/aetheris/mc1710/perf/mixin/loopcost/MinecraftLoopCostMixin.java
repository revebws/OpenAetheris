package dev.aetheris.mc1710.perf.mixin.loopcost;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_68458370;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({Minecraft.class})
public abstract class MinecraftLoopCostMixin {
   private static final boolean AETHERIS_KEEP_YIELD = Runtime.getRuntime().availableProcessors() < 4;

   @Redirect(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Thread;yield()V"
      )}
   )
   private void aetheris$yield() {
      if (AETHERIS_KEEP_YIELD) {
         Thread.yield();
      }
   }

   @Redirect(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;renderStreamIndicator(F)V"
      )}
   )
   private void aetheris$streamOverlay(C_03140863 renderer, float partialTicks) {
      C_68458370 stream = ((Minecraft)(Object)this).m_28764353();
      if (stream != null && stream.m_30667337()) {
         renderer.m_63180947(partialTicks);
      }
   }
}
