package dev.aetheris.mc189.perf.mixin.soundjoin;

import dev.aetheris.mc189.perf.frame.PcmPieces;
import javax.sound.sampled.AudioFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import paulscode.sound.SoundBuffer;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.codecs.CodecJOrbis;

@Mixin(
   value = {CodecJOrbis.class},
   remap = false
)
public abstract class CodecJOrbisJoinMixin {
   @Unique
   private static final int EMPTY_READS = 4096;
   @Unique
   private static final byte[] COLLECTED = new byte[0];
   @Unique
   private final PcmPieces aetheris$pieces = new PcmPieces();
   @Shadow
   private AudioFormat audioFormat;

   @Shadow
   private byte[] readBytes() {
      throw new AssertionError();
   }

   @Shadow
   private boolean endOfStream(boolean set, boolean value) {
      throw new AssertionError();
   }

   @Redirect(
      method = {"readBytes"},
      at = {@At(
         value = "INVOKE",
         target = "Lpaulscode/sound/codecs/CodecJOrbis;appendByteArrays([B[BI)[B"
      )}
   )
   private byte[] aetheris$collect(byte[] output, byte[] piece, int bytes) {
      this.aetheris$pieces.add(piece, bytes);
      return COLLECTED;
   }

   @Inject(
      method = {"readAll"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$readAll(CallbackInfoReturnable<SoundBuffer> cir) {
      cir.setReturnValue(this.aetheris$decode(Integer.MAX_VALUE));
   }

   @Inject(
      method = {"read"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$read(CallbackInfoReturnable<SoundBuffer> cir) {
      cir.setReturnValue(this.aetheris$decode(SoundSystemConfig.getStreamingBufferSize()));
   }

   @Unique
   private SoundBuffer aetheris$decode(int enough) {
      PcmPieces pieces = this.aetheris$pieces;
      pieces.cut(0);
      int empty = 0;

      while (!this.endOfStream(false, false) && pieces.size() < enough) {
         int before = pieces.size();
         if (this.readBytes() != null) {
            empty = 0;
         } else {
            pieces.cut(before);
            if (++empty == 4096) {
               this.endOfStream(true, true);
            }
         }
      }

      return pieces.size() == 0 ? null : new SoundBuffer(pieces.join(), this.audioFormat);
   }
}
