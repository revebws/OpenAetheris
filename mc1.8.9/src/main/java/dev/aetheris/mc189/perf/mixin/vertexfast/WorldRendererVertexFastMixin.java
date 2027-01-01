package dev.aetheris.mc189.perf.mixin.vertexfast;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.perf.vertex.VertexFast;
import dev.aetheris.mc189.perf.vertex.VertexPlan;
import java.nio.ByteBuffer;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_28271920;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_93396801.class})
public abstract class WorldRendererVertexFastMixin {
   @Shadow
   private ByteBuffer f_70189976;
   @Shadow
   private int f_98982606;
   @Shadow
   private C_28271920 f_01127491;
   @Shadow
   private int f_15363365;
   @Shadow
   private boolean f_19464101;
   @Shadow
   private double f_64816697;
   @Shadow
   private double f_73645810;
   @Shadow
   private double f_83028655;
   @Shadow
   private C_26773790 f_47856750;

   @WrapMethod(
      method = {"pos"}
   )
   private C_93396801 aetheris$pos(double x, double y, double z, Operation<C_93396801> game) {
      VertexPlan p = this.aetheris$planned((byte)1);
      if (p == null) {
         return game.call(x, y, z);
      } else {
         int i = this.f_15363365;
         int at = this.f_98982606 * p.stride + p.offset[i];
         VertexFast.floats(this.f_70189976, at, (float)(x + this.f_64816697), (float)(y + this.f_73645810), (float)(z + this.f_83028655));
         if (VertexFast.CHECK) {
            byte[] ours = VertexFast.taken(this.f_70189976, at, 12);
            game.call(x, y, z);
            VertexFast.compare(ours, this.f_70189976, at, this.aetheris$isAt(p, p.next[i]));
         } else {
            this.f_15363365 = p.next[i];
            this.f_01127491 = p.element[p.next[i]];
         }

         return (C_93396801)(Object)this;
      }
   }

   @WrapMethod(
      method = {"tex"}
   )
   private C_93396801 aetheris$tex(double u, double v, Operation<C_93396801> game) {
      VertexPlan p = this.aetheris$planned((byte)1);
      if (p == null) {
         return game.call(u, v);
      } else {
         int i = this.f_15363365;
         int at = this.f_98982606 * p.stride + p.offset[i];
         VertexFast.floats(this.f_70189976, at, (float)u, (float)v);
         if (VertexFast.CHECK) {
            byte[] ours = VertexFast.taken(this.f_70189976, at, 8);
            game.call(u, v);
            VertexFast.compare(ours, this.f_70189976, at, this.aetheris$isAt(p, p.next[i]));
         } else {
            this.f_15363365 = p.next[i];
            this.f_01127491 = p.element[p.next[i]];
         }

         return (C_93396801)(Object)this;
      }
   }

   @WrapMethod(
      method = {"color(IIII)Lnet/minecraft/client/renderer/WorldRenderer;"}
   )
   private C_93396801 aetheris$color(int red, int green, int blue, int alpha, Operation<C_93396801> game) {
      VertexPlan p = !this.f_19464101 && VertexFast.words(this.f_70189976) ? this.aetheris$planned((byte)2) : null;
      if (p == null) {
         return game.call(red, green, blue, alpha);
      } else {
         int i = this.f_15363365;
         int at = this.f_98982606 * p.stride + p.offset[i];
         this.f_70189976.putInt(at, VertexFast.word(red, green, blue, alpha));
         if (VertexFast.CHECK) {
            byte[] ours = VertexFast.taken(this.f_70189976, at, 4);
            game.call(red, green, blue, alpha);
            VertexFast.compare(ours, this.f_70189976, at, this.aetheris$isAt(p, p.next[i]));
         } else {
            this.f_15363365 = p.next[i];
            this.f_01127491 = p.element[p.next[i]];
         }

         return (C_93396801)(Object)this;
      }
   }

   @Unique
   private VertexPlan aetheris$planned(byte kind) {
      C_28271920 e = this.f_01127491;
      if (e != null && !VertexFast.off()) {
         VertexPlan p = ((VertexPlan.Holder)this.f_47856750).aetheris$plan();
         int i = this.f_15363365;
         return i < p.kind.length && p.kind[i] == kind && p.element[i] == e ? p : null;
      } else {
         return null;
      }
   }

   @Unique
   private boolean aetheris$isAt(VertexPlan p, int next) {
      return this.f_15363365 == next && this.f_01127491 == p.element[next];
   }
}
