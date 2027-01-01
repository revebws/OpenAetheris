package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.ChatEntry;
import dev.aetheris.mc189.features.ChatView;
import net.minecraft.unmapped.C_46155730;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_46155730.class})
public abstract class ChatLineMixin implements ChatView.Line {
   @Unique
   private ChatEntry aetheris$entry;

   @Override
   public void aetheris$entry(ChatEntry entry) {
      this.aetheris$entry = entry;
   }

   @Override
   public ChatEntry aetheris$entry() {
      return this.aetheris$entry;
   }
}
