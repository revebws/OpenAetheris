package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.startup.StartupTimeline;
import java.util.List;
import net.minecraft.unmapped.C_00611943;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_04107818;
import net.minecraft.unmapped.C_16953354;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_54503303;
import net.minecraft.unmapped.C_57103744;
import net.minecraft.unmapped.C_65593626;
import net.minecraft.unmapped.C_79160967;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_95503740;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_79160967.class})
public abstract class ReloadTraceMixin {
   @Unique
   private static long aetheris$regStart;
   @Unique
   private static long aetheris$reloadStart;

   @Inject(
      method = {"registerReloadListener"},
      at = {@At("HEAD")}
   )
   private void aetheris$regHead(C_65593626 listener, CallbackInfo ci) {
      if (StartupTimeline.TRACE) {
         aetheris$regStart = StartupTimeline.nowMicros();
      }
   }

   @Inject(
      method = {"registerReloadListener"},
      at = {@At("RETURN")}
   )
   private void aetheris$regReturn(C_65593626 listener, CallbackInfo ci) {
      if (StartupTimeline.TRACE) {
         long took = StartupTimeline.nowMicros() - aetheris$regStart;
         StartupTimeline.phase("reload." + aetheris$name(listener), took);
      }
   }

   @Inject(
      method = {"reloadResources"},
      at = {@At("HEAD")}
   )
   private void aetheris$reloadHead(List<?> packs, CallbackInfo ci) {
      if (StartupTimeline.TRACE) {
         aetheris$reloadStart = StartupTimeline.nowMicros();
      }
   }

   @Inject(
      method = {"reloadResources"},
      at = {@At("RETURN")}
   )
   private void aetheris$reloadReturn(List<?> packs, CallbackInfo ci) {
      if (StartupTimeline.TRACE) {
         StartupTimeline.phase("reloadResources", StartupTimeline.nowMicros() - aetheris$reloadStart);
      }
   }

   @Unique
   private static String aetheris$name(C_65593626 l) {
      if (l instanceof C_04107818) {
         return "ModelManager";
      } else if (l instanceof C_82920792) {
         return "TextureManager";
      } else if (l instanceof C_95503740) {
         return "SoundHandler";
      } else if (l instanceof C_23014920) {
         return "FontRenderer";
      } else if (l instanceof C_16953354) {
         return "LanguageManager";
      } else if (l instanceof C_84615110) {
         return "RenderItem";
      } else if (l instanceof C_03140863) {
         return "EntityRenderer";
      } else if (l instanceof C_57103744) {
         return "BlockRendererDispatcher";
      } else if (l instanceof C_24384787) {
         return "RenderGlobal";
      } else if (l instanceof C_00611943) {
         return "GrassColor";
      } else {
         return l instanceof C_54503303 ? "FoliageColor" : l.getClass().getName();
      }
   }
}
