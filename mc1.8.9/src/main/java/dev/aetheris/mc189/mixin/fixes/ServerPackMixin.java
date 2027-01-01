package dev.aetheris.mc189.mixin.fixes;

import com.google.common.util.concurrent.ListenableFuture;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.fixes.ServerPack;
import java.io.File;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_81137139;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_02398648.class})
public abstract class ServerPackMixin {
   @Shadow
   @Final
   private ReentrantLock f_36777184;
   @Shadow
   @Final
   private File f_75460354;
   @Shadow
   private C_81137139 f_08732984;
   @Unique
   private File aetheris$file;
   @Unique
   private ListenableFuture<Object> aetheris$loading;
   @Unique
   private boolean aetheris$another;
   @Unique
   private boolean aetheris$owed;

   @Inject(
      method = {"setResourcePackInstance"},
      at = {@At("RETURN")}
   )
   private void aetheris$set(File file, CallbackInfoReturnable<ListenableFuture<Object>> cir) {
      this.aetheris$file = file;
      this.aetheris$loading = cir.getReturnValue();
      this.aetheris$owed = false;
   }

   @Inject(
      method = {"downloadResourcePack"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$same(String url, String hash, CallbackInfoReturnable<ListenableFuture<Object>> cir) {
      this.f_36777184.lock();

      try {
         if (this.f_08732984 != null && this.aetheris$loading != null && ServerPack.loaded(this.aetheris$file, this.f_75460354, hash)) {
            cir.setReturnValue(this.aetheris$loading);
            return;
         }
      } finally {
         this.f_36777184.unlock();
      }
   }

   @WrapOperation(
      method = {"downloadResourcePack"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/ResourcePackRepository;clearResourcePack()V"
      )}
   )
   private void aetheris$clear(C_02398648 self, Operation<Void> original) {
      this.aetheris$another = true;

      try {
         original.call(self);
      } finally {
         this.aetheris$another = false;
      }
   }

   @WrapOperation(
      method = {"clearResourcePack"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;scheduleResourcesRefresh()Lcom/google/common/util/concurrent/ListenableFuture;"
      )}
   )
   private ListenableFuture<Object> aetheris$reloadOnce(Minecraft mc, Operation<ListenableFuture<Object>> original) {
      if (this.aetheris$another) {
         this.aetheris$owed = true;
         return null;
      } else {
         return original.call(mc);
      }
   }

   @Inject(
      method = {"deleteOldServerResourcesPacks"},
      at = {@At("HEAD")}
   )
   private void aetheris$owedReload(CallbackInfo ci) {
      if (this.aetheris$owed) {
         this.aetheris$owed = false;
         Minecraft.m_20213497().m_26733536();
      }
   }
}
