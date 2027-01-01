package dev.aetheris.mc189.perf.mixin.assetsahead;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.boot.AssetsAhead;
import java.io.Reader;
import java.util.Iterator;
import java.util.List;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_34530577;
import net.minecraft.unmapped.C_39151940;
import net.minecraft.unmapped.C_41814532;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_68226429;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_41814532.class})
public abstract class ModelBakeryAheadMixin {
   @Unique
   private Iterator<C_39151940> aetheris$states;
   @Unique
   private C_68226429 aetheris$model;

   @WrapOperation(
      method = {"getModelBlockDefinition"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/IResourceManager;getAllResources(Lnet/minecraft/util/ResourceLocation;)Ljava/util/List;"
      )}
   )
   private List<C_34530577> aetheris$openStates(C_52500310 manager, C_22168528 file, Operation<List<C_34530577>> original) {
      AssetsAhead.States ready = AssetsAhead.take(manager, AssetsAhead.Kind.STATES, file, AssetsAhead.States.class);
      this.aetheris$states = ready == null ? null : ready.definitions().iterator();
      return ready == null ? original.call(manager, file) : ready.resources();
   }

   @WrapOperation(
      method = {"getModelBlockDefinition"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/block/model/ModelBlockDefinition;parseFromReader(Ljava/io/Reader;)Lnet/minecraft/client/renderer/block/model/ModelBlockDefinition;"
      )}
   )
   private C_39151940 aetheris$parseStates(Reader in, Operation<C_39151940> original) {
      return this.aetheris$states != null && this.aetheris$states.hasNext() ? this.aetheris$states.next() : original.call(in);
   }

   @WrapOperation(
      method = {"loadModel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/IResourceManager;getResource(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/client/resources/IResource;"
      )}
   )
   private C_34530577 aetheris$openModel(C_52500310 manager, C_22168528 file, Operation<C_34530577> original) {
      AssetsAhead.Model ready = AssetsAhead.take(manager, AssetsAhead.Kind.MODEL, file, AssetsAhead.Model.class);
      this.aetheris$model = ready == null ? null : ready.model();
      return ready == null ? original.call(manager, file) : ready.resource();
   }

   @WrapOperation(
      method = {"loadModel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/block/model/ModelBlock;deserialize(Ljava/io/Reader;)Lnet/minecraft/client/renderer/block/model/ModelBlock;"
      )}
   )
   private C_68226429 aetheris$parseModel(Reader in, Operation<C_68226429> original) {
      C_68226429 ready = this.aetheris$model;
      this.aetheris$model = null;
      return ready != null ? ready : original.call(in);
   }

   @Inject(
      method = {"setupModelRegistry"},
      at = {@At("RETURN")}
   )
   private void aetheris$done(CallbackInfoReturnable<?> cir) {
      AssetsAhead.done();
   }
}
