package dev.aetheris.mc189.perf.mixin.arcterrain;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import dev.aetheris.mc189.arc.SectionMeshes;
import net.minecraft.unmapped.C_25517371;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkArcMixin implements SectionMeshes {
   @Shadow
   public boolean[] f_73431419;
   @Shadow
   private C_25517371 f_87548778;
   @Shadow
   private int f_38185064;
   @Unique
   private final int[] aetheris$meshes = new int[3];

   @Override
   public int[] aetheris$meshes() {
      return this.aetheris$meshes;
   }

   @Inject(
      method = {"preRenderBlocks"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$beginMesh(int pass, CallbackInfo ci) {
      if (ArcTerrainBridge.active()) {
         ArcTerrainBridge.begin((C_68333747)(Object)this);
         ci.cancel();
      }
   }

   @Inject(
      method = {"endLayer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$endMesh(int pass, C_74425583 camera, CallbackInfo ci) {
      if (ArcTerrainBridge.building()) {
         C_96603444 t = C_96603444.f_99414865;
         if (pass == 1 && !this.f_73431419[1]) {
            this.f_87548778 = t.m_38946755((float)camera.f_78826675, (float)camera.f_31030949, (float)camera.f_97691941);
         }

         this.f_38185064 = this.f_38185064 + t.m_70070273();
         ArcTerrainBridge.end((C_68333747)(Object)this, pass);
         ci.cancel();
      }
   }

   @Inject(
      method = {"rebuildChunk"},
      at = {@At("RETURN")}
   )
   private void aetheris$built(C_74425583 camera, CallbackInfo ci) {
      ArcTerrainBridge.built((C_68333747)(Object)this);
   }

   @Inject(
      method = {"stopCompileTask"},
      at = {@At("RETURN")}
   )
   private void aetheris$released(CallbackInfo ci) {
      ArcTerrainBridge.release((C_68333747)(Object)this);
   }

   @WrapWithCondition(
      method = {"setPosition"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glNewList(II)V",
         remap = false
      )}
   )
   private boolean aetheris$noList(int list, int mode) {
      return false;
   }

   @WrapWithCondition(
      method = {"setPosition"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/RenderItem;renderShapeFlat(Lnet/minecraft/util/AxisAlignedBB;)V"
      )}
   )
   private boolean aetheris$noBox(C_82690114 box) {
      return false;
   }

   @WrapWithCondition(
      method = {"setPosition"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glEndList()V",
         remap = false
      )}
   )
   private boolean aetheris$noListEnd() {
      return false;
   }
}
