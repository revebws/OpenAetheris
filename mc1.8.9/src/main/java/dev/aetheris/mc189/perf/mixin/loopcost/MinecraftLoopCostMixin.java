package dev.aetheris.mc189.perf.mixin.loopcost;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.perf.ForeignCalls;
import dev.aetheris.mc189.perf.RuntimePriority;
import dev.aetheris.mc189.perf.YieldAb;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class MinecraftLoopCostMixin {
   private static final boolean AETHERIS_KEEP_YIELD = aetheris$keepYield();
   private static final boolean AETHERIS_KEEP_INDICATOR = aetheris$changed("aetheris$streamIndicator")
      || ForeignCalls.without(
         "loopcost", "the stream indicator", ForeignCalls.called("dev.aetheris.mc189.perf.mixin.loopcost.MinecraftLoopCostMixin", "aetheris$streamIndicator")
      );

   private static boolean aetheris$keepYield() {
      String v = System.getProperty("aetheris.loop.yield", "");
      int cpus = Runtime.getRuntime().availableProcessors();
      boolean keep = v.isEmpty() ? cpus < 4 && !RuntimePriority.jitBelowNormal() : Boolean.parseBoolean(v);
      if (cpus < 4 || !v.isEmpty()) {
         LogManager.getLogger("aetheris")
            .info(
               "[loop] per-frame yield {} ({} logical processors, jit {})",
               keep ? "on" : "off",
               cpus,
               RuntimePriority.jitBelowNormal() ? "below normal" : "not lowered"
            );
      }

      return keep || aetheris$changed("aetheris$yield");
   }

   private static boolean aetheris$changed(String handler) {
      return ForeignCalls.at("dev.aetheris.mc189.perf.mixin.loopcost.MinecraftLoopCostMixin", handler) != null;
   }

   @WrapWithCondition(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Thread;yield()V"
      )}
   )
   private boolean aetheris$yield() {
      return YieldAb.AB ? YieldAb.yield : AETHERIS_KEEP_YIELD;
   }

   @WrapWithCondition(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;renderStreamIndicator(F)V"
      )}
   )
   private boolean aetheris$streamIndicator(C_03140863 renderer, float partialTicks) {
      return AETHERIS_KEEP_INDICATOR || ((Minecraft)(Object)this).m_28764353().m_30667337();
   }
}
