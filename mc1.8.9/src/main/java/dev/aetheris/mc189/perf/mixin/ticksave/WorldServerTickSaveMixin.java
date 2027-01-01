package dev.aetheris.mc189.perf.mixin.ticksave;

import dev.aetheris.mc189.perf.chunk.TickSave;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_61280729;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_71226614;
import net.minecraft.unmapped.C_81592558;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_70668269.class})
public abstract class WorldServerTickSaveMixin {
   @Shadow
   @Final
   private TreeSet<C_71226614> f_02328743;
   @Shadow
   private List<C_71226614> f_68934896;

   @Inject(
      method = {"getPendingBlockUpdates"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$indexedTicks(C_14917579 chunk, boolean remove, CallbackInfoReturnable<List<C_71226614>> cir) {
      if (remove) {
         TickSave.invalidate(this);
      } else {
         List<C_71226614> r = TickSave.lookup(this, chunk, this.f_02328743, this.f_68934896);
         if (r != TickSave.MISS) {
            if (TickSave.VERIFY) {
               int x = (chunk.f_61945954 << 4) - 2;
               int z = (chunk.f_46577147 << 4) - 2;
               TickSave.verify(chunk, r, this.m_91506780(new C_61280729(x, 0, z, x + 18, 256, z + 18), false));
            }

            cir.setReturnValue(r);
         }
      }
   }

   @Shadow
   public abstract List<C_71226614> m_91506780(C_61280729 var1, boolean var2);

   @Inject(
      method = {"updateBlockTick"},
      at = {@At("HEAD")}
   )
   private void aetheris$ticksScheduled(C_32594356 pos, C_81592558 block, int delay, int priority, CallbackInfo ci) {
      TickSave.invalidate(this);
   }

   @Inject(
      method = {"scheduleBlockUpdate"},
      at = {@At("HEAD")}
   )
   private void aetheris$ticksLoaded(C_32594356 pos, C_81592558 block, int delay, int priority, CallbackInfo ci) {
      TickSave.invalidate(this);
   }

   @Inject(
      method = {"tickUpdates"},
      at = {@At("HEAD")}
   )
   private void aetheris$ticksRun(boolean all, CallbackInfoReturnable<Boolean> cir) {
      TickSave.invalidate(this);
   }

   @Inject(
      method = {"m_91506780"},
      at = {@At("HEAD")}
   )
   private void aetheris$ticksTaken(C_61280729 box, boolean remove, CallbackInfoReturnable<List<C_71226614>> cir) {
      if (remove) {
         TickSave.invalidate(this);
      }
   }
}
