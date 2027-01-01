package dev.aetheris.mc189.perf.mixin.sounddecode;

import dev.aetheris.mc189.perf.frame.SoundDecode;
import java.util.List;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import paulscode.sound.CommandObject;
import paulscode.sound.Library;
import paulscode.sound.SoundSystem;

@Mixin(
   targets = {"net.minecraft.client.audio.SoundManager$SoundSystemStarterThread"}
)
public abstract class SoundSystemStarterDecodeMixin extends SoundSystem implements SoundDecode.Host {
   @Unique
   private volatile SoundDecode aetheris$decode = new SoundDecode(this);

   @Override
   public boolean CommandQueue(CommandObject command) {
      SoundDecode decode = this.aetheris$decode;
      if (command == null && decode != null && Thread.currentThread() == this.commandThread) {
         decode.drain();
         return false;
      } else {
         return super.CommandQueue(command);
      }
   }

   @Override
   public void cleanup() {
      SoundDecode decode = this.aetheris$decode;
      if (decode != null) {
         decode.close();
      }

      super.cleanup();
   }

   @Inject(
      method = {"playing(Ljava/lang/String;)Z"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void aetheris$playing(String source, CallbackInfoReturnable<Boolean> cir) {
      SoundDecode decode = this.aetheris$decode;
      int queued = decode == null ? 0 : decode.queued(source);
      if (queued != 0) {
         cir.setReturnValue(queued > 0);
      }
   }

   @Override
   public SoundDecode soundDecode() {
      return this.aetheris$decode;
   }

   @Override
   public List<CommandObject> soundQueue() {
      return this.commandQueue;
   }

   @Override
   public void drainSoundQueue() {
      super.CommandQueue(null);
   }

   @Override
   public boolean soundLoaded(String file) {
      Library library = this.soundLibrary;
      if (library != null && library.getClass() != Library.class) {
         Map<String, ?> buffers = ((LibraryBuffersAccessor)library).aetheris$buffers();
         return buffers != null && buffers.get(file) != null;
      } else {
         return true;
      }
   }
}
