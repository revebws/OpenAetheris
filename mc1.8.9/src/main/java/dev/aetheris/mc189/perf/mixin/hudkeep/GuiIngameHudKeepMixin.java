package dev.aetheris.mc189.perf.mixin.hudkeep;

import dev.aetheris.mc189.fixes.BossBarTime;
import dev.aetheris.mc189.input.HotbarKeys;
import dev.aetheris.mc189.perf.gui.HudKeep;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_93010634;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class GuiIngameHudKeepMixin {
   @Shadow
   @Final
   private Minecraft f_18124716;
   @Shadow
   @Final
   private C_84615110 f_65716071;
   @Shadow
   private int f_18761244;
   @Shadow
   private int f_17305341;
   @Shadow
   private int f_68173287;
   @Shadow
   private long f_54909530;
   @Shadow
   private long f_41745112;
   @Unique
   private int aetheris$frameAt;
   @Unique
   private int aetheris$health;
   @Unique
   private int aetheris$lastHealth;
   @Unique
   private long aetheris$healthTime;
   @Unique
   private long aetheris$blinkUntil;

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("HEAD")}
   )
   private void aetheris$overlayStart(float partialTicks, CallbackInfo ci) {
      HudKeep.overlayStart(this.f_18124716, (C_97866173)(Object)this, this.f_65716071);
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("RETURN")}
   )
   private void aetheris$overlayEnd(float partialTicks, CallbackInfo ci) {
      HudKeep.overlayEnd();
   }

   @Inject(
      method = {"renderTooltip"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$hotbar(C_43718703 sr, float partialTicks, CallbackInfo ci) {
      if (this.f_18124716.m_67314413() instanceof C_40996800 player) {
         this.aetheris$frameAt = player.f_29439708.f_13682807 + HotbarKeys.ahead(this.f_18124716);
         long var9 = (long)player.m_27036738() << 32 | this.aetheris$frameAt & 4294967295L;
         if (HudKeep.begin(0, null, var9)) {
            ci.cancel();
         } else if (HudKeep.recording(0)) {
            for (int i = 0; i < 9; i++) {
               C_88708284 stack = player.f_29439708.f_35249023[i];
               if (stack != null && stack.f_40714509 > 0) {
                  HudKeep.moving("picked up item");
               }
            }
         }
      }
   }

   @Inject(
      method = {"renderTooltip"},
      at = {@At("RETURN")}
   )
   private void aetheris$hotbarEnd(C_43718703 sr, float partialTicks, CallbackInfo ci) {
      boolean recorded = HudKeep.recording(0);
      HudKeep.end(0);
      if (recorded && HotbarKeys.drawn != this.aetheris$frameAt) {
         HudKeep.recordAgain(0);
      }
   }

   @Inject(
      method = {"renderBossHealth"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$boss(CallbackInfo ci) {
      if (C_93010634.f_04281774 != null && C_93010634.f_91711528 > 0 && HudKeep.begin(1, C_93010634.f_04281774, Float.floatToRawIntBits(C_93010634.f_54671275))
         )
       {
         C_93010634.f_91711528 = C_93010634.f_91711528 - BossBarTime.passed();
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderBossHealth"},
      at = {@At("RETURN")}
   )
   private void aetheris$bossEnd(CallbackInfo ci) {
      HudKeep.end(1);
   }

   @Inject(
      method = {"renderPlayerStats"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$stats(C_43718703 sr, CallbackInfo ci) {
      if (Minecraft.m_55160953() - this.f_54909530 > 1000L) {
         HudKeep.recordAgain(2);
      }

      if (HudKeep.begin(2, null, 0L)) {
         ci.cancel();
      } else {
         this.aetheris$health = this.f_17305341;
         this.aetheris$lastHealth = this.f_68173287;
         this.aetheris$healthTime = this.f_54909530;
         this.aetheris$blinkUntil = this.f_41745112;
      }
   }

   @Inject(
      method = {"renderPlayerStats"},
      at = {@At("RETURN")}
   )
   private void aetheris$statsEnd(C_43718703 sr, CallbackInfo ci) {
      boolean recorded = HudKeep.recording(2);
      HudKeep.end(2);
      if (recorded
         && (
            this.aetheris$health != this.f_17305341
               || this.aetheris$lastHealth != this.f_68173287
               || this.aetheris$healthTime != this.f_54909530
               || this.aetheris$blinkUntil != this.f_41745112
         )) {
         HudKeep.recordAgain(2);
      }
   }

   @Inject(
      method = {"renderHorseJumpBar"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$jump(C_43718703 sr, int x, CallbackInfo ci) {
      if (HudKeep.begin(3, null, x)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderHorseJumpBar"},
      at = {@At("RETURN")}
   )
   private void aetheris$jumpEnd(C_43718703 sr, int x, CallbackInfo ci) {
      HudKeep.end(3);
   }

   @Inject(
      method = {"renderExpBar"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$experience(C_43718703 sr, int x, CallbackInfo ci) {
      if (HudKeep.begin(4, null, x)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderExpBar"},
      at = {@At("RETURN")}
   )
   private void aetheris$experienceEnd(C_43718703 sr, int x, CallbackInfo ci) {
      HudKeep.end(4);
   }

   @Inject(
      method = {"renderSelectedItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$itemName(C_43718703 sr, CallbackInfo ci) {
      if (this.f_18761244 > 0 && HudKeep.begin(5, null, 0L)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderSelectedItem"},
      at = {@At("RETURN")}
   )
   private void aetheris$itemNameEnd(C_43718703 sr, CallbackInfo ci) {
      HudKeep.end(5);
   }
}
