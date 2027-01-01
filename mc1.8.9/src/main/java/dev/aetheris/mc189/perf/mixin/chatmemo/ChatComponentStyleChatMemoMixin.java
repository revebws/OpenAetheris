package dev.aetheris.mc189.perf.mixin.chatmemo;

import dev.aetheris.mc189.perf.text.ChatMemo;
import net.minecraft.unmapped.C_34533977;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_34533977.class})
public abstract class ChatComponentStyleChatMemoMixin implements ChatMemo.Holder {
   @Unique
   private String aetheris$formatted;

   @Override
   public String aetheris$formatted() {
      return this.aetheris$formatted;
   }

   @Override
   public void aetheris$formatted(String text) {
      this.aetheris$formatted = text;
   }
}
