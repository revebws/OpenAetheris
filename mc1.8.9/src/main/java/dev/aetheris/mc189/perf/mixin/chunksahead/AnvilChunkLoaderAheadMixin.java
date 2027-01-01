package dev.aetheris.mc189.perf.mixin.chunksahead;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.boot.ChunksAhead;
import java.io.DataInputStream;
import java.io.File;
import java.util.Map;
import java.util.Set;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_87593838;
import net.minecraft.unmapped.C_97313606;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_87593838.class})
public abstract class AnvilChunkLoaderAheadMixin implements ChunksAhead.Files {
   @Shadow
   private Map<C_97313606, C_74087615> f_92590718;
   @Shadow
   private Set<C_97313606> f_53200229;
   @Shadow
   @Final
   private File f_35814245;
   @Unique
   private C_74087615 aetheris$ready;

   @Override
   public File aetheris$folder() {
      return this.f_35814245;
   }

   @Override
   public boolean aetheris$allWritten() {
      return this.f_92590718.isEmpty() && this.f_53200229.isEmpty();
   }

   @WrapOperation(
      method = {"loadChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/chunk/storage/RegionFileCache;getChunkInputStream(Ljava/io/File;II)Ljava/io/DataInputStream;"
      )}
   )
   private DataInputStream aetheris$open(File folder, int x, int z, Operation<DataInputStream> original) {
      C_74087615 ready = ChunksAhead.take(this, x, z);
      this.aetheris$ready = ready;
      if (ready != null && ChunksAhead.checks()) {
         ChunksAhead.check(ready, original.call(folder, x, z));
      }

      return ready != null ? ChunksAhead.READY : original.call(folder, x, z);
   }

   @WrapOperation(
      method = {"loadChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/nbt/CompressedStreamTools;read(Ljava/io/DataInputStream;)Lnet/minecraft/nbt/NBTTagCompound;"
      )}
   )
   private C_74087615 aetheris$unpack(DataInputStream in, Operation<C_74087615> original) {
      C_74087615 ready = this.aetheris$ready;
      this.aetheris$ready = null;
      return ready != null && in == ChunksAhead.READY ? ready : original.call(in);
   }
}
