package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.settings.ClientLimits;
import dev.aetheris.mc189.sound.GameSound;
import dev.aetheris.mc189.sound.SoundDevice;
import java.util.Collections;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.unmapped.C_03111506;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_53396390;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_95503740;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulscode.sound.SoundSystem;

@Mixin({C_03111506.class})
public abstract class SoundDeviceMixin implements GameSound.Manager {
   @Shadow
   private boolean f_13691464;
   @Shadow
   @Final
   private C_76792751 f_48976889;
   @Shadow
   private int f_67487871;
   @Shadow
   @Final
   private Map<String, C_53396390> f_29403535;
   @Shadow
   @Final
   private Map<C_53396390, Integer> f_56837824;
   @Unique
   private SoundDevice aetheris$device;
   @Unique
   private Consumer<Runnable> aetheris$cleanup;
   @Unique
   private Map<C_53396390, Integer> aetheris$kept;
   @Unique
   private boolean aetheris$next;

   @Shadow
   private void m_63936878() {
   }

   @Shadow
   public abstract void m_12367059();

   @Shadow
   public abstract void m_38883552(C_53396390 var1);

   @Shadow
   public abstract void m_98713986(C_28706180 var1, float var2);

   @Shadow
   public abstract void m_54409615(C_53396390 var1, int var2);

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void aetheris$watch(C_95503740 handler, C_76792751 settings, CallbackInfo ci) {
      this.aetheris$kept = Collections.emptyMap();
      this.aetheris$device = GameSound.watch(this);
   }

   @Override
   public boolean aetheris$running() {
      return this.f_13691464;
   }

   @Override
   public float aetheris$master() {
      return this.f_48976889.m_19614245(C_28706180.f_07609830);
   }

   @Override
   public void aetheris$load() {
      this.m_63936878();
   }

   @Override
   public void aetheris$unload(Consumer<Runnable> cleanup) {
      Map<C_53396390, Integer> keep = GameSound.toKeep(this.f_29403535.values(), this.f_56837824, this.f_67487871);
      this.aetheris$cleanup = cleanup;

      try {
         this.m_12367059();
      } finally {
         this.aetheris$cleanup = null;
      }

      this.aetheris$kept = keep;
      this.aetheris$next = true;
   }

   @Override
   public void aetheris$close() {
      if (this.aetheris$device != null) {
         this.aetheris$device.close();
      }
   }

   @ModifyArg(
      method = {"loadSoundSystem"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Thread;<init>(Ljava/lang/Runnable;Ljava/lang/String;)V",
         remap = false
      )},
      index = 0
   )
   private Runnable aetheris$loader(Runnable work) {
      return this.aetheris$device == null ? work : this.aetheris$device.loader(work, GameSound::plays);
   }

   @WrapOperation(
      method = {"unloadSoundSystem"},
      at = {@At(
         value = "INVOKE",
         target = "cleanup()V",
         remap = false
      )}
   )
   private void aetheris$shutDown(@Coerce SoundSystem system, Operation<Void> original) {
      if (this.aetheris$cleanup == null) {
         original.call(system);
      } else {
         this.aetheris$cleanup.accept(() -> original.call(system));
      }
   }

   @Inject(
      method = {"updateAllSounds"},
      at = {@At("HEAD")}
   )
   private void aetheris$tick(CallbackInfo ci) {
      if (this.aetheris$device != null) {
         this.aetheris$device.tick();
         if (this.f_13691464 && this.aetheris$next) {
            this.aetheris$next = false;
            Map<C_53396390, Integer> kept = this.aetheris$kept;
            this.aetheris$kept = Collections.emptyMap();
            if (ClientLimits.muted()) {
               this.m_98713986(C_28706180.f_07609830, 0.0F);
            }

            kept.forEach((sound, delay) -> {
               if (delay == 0) {
                  this.m_38883552(sound);
               } else {
                  this.m_54409615(sound, delay);
               }
            });
         }
      }
   }

   @Inject(
      method = {"stopAllSounds"},
      at = {@At("HEAD")}
   )
   private void aetheris$forgetAll(CallbackInfo ci) {
      this.aetheris$kept = Collections.emptyMap();
   }

   @Inject(
      method = {"stopSound"},
      at = {@At("HEAD")}
   )
   private void aetheris$forget(C_53396390 sound, CallbackInfo ci) {
      if (!this.aetheris$kept.isEmpty()) {
         this.aetheris$kept.remove(sound);
      }
   }
}
