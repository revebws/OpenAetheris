package dev.aetheris.mc189.perf.mixin.capfast;

import dev.aetheris.mc189.arc.CaptureFast;
import dev.aetheris.mc189.arc.KeptFlags;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_61027059;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_42232651.class})
public abstract class EntityCapFastMixin implements KeptFlags {
   @Shadow
   public C_64041439 f_94306729;
   @Unique
   private long aetheris$flagsAt;
   @Unique
   private byte aetheris$flags;
   @Unique
   private long aetheris$byte10At;
   @Unique
   private byte aetheris$byte10;

   @Redirect(
      method = {"getFlag"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/DataWatcher;getWatchableObjectByte(I)B"
      )}
   )
   private byte aetheris$keptFlags(C_61027059 watcher, int id) {
      if (CaptureFast.flagMemo && CaptureFast.reader(Thread.currentThread()) && this.aetheris$clientSide()) {
         long at = CaptureFast.dataWrites;
         if (this.aetheris$flagsAt == at) {
            return this.aetheris$flags;
         } else {
            byte b = watcher.m_26990188(id);
            this.aetheris$flags = b;
            this.aetheris$flagsAt = at;
            return b;
         }
      } else {
         return watcher.m_26990188(id);
      }
   }

   @Unique
   private boolean aetheris$clientSide() {
      C_64041439 w = this.f_94306729;
      return w != null && w.f_50876584;
   }

   @Override
   public byte aetheris$keptByte10(C_61027059 watcher, int id) {
      if (id == 10 && CaptureFast.flagMemo && CaptureFast.reader(Thread.currentThread()) && this.aetheris$clientSide()) {
         long at = CaptureFast.dataWrites;
         if (this.aetheris$byte10At == at) {
            return this.aetheris$byte10;
         } else {
            byte b = watcher.m_26990188(id);
            this.aetheris$byte10 = b;
            this.aetheris$byte10At = at;
            return b;
         }
      } else {
         return watcher.m_26990188(id);
      }
   }
}
