package dev.aetheris.mc189.perf.mixin.chatmemo;

import dev.aetheris.mc189.perf.text.ChatMemo;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_51094326.class})
public abstract class GuiNewChatChatMemoMixin {
   @Redirect(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/IChatComponent;getFormattedText()Ljava/lang/String;"
      )}
   )
   private String aetheris$keptText(C_95231345 line) {
      if (ChatMemo.on() && line instanceof ChatMemo.Holder holder) {
         String kept = holder.aetheris$formatted();
         if (kept != null) {
            ChatMemo.kept();
            if (ChatMemo.CHECK) {
               ChatMemo.checked(kept.equals(line.m_42269114()));
            }

            return kept;
         } else {
            String text = line.m_42269114();
            ChatMemo.built();
            if (aetheris$plain(line)) {
               holder.aetheris$formatted(text);
            }

            return text;
         }
      } else {
         return line.m_42269114();
      }
   }

   @Unique
   private static boolean aetheris$plain(C_95231345 c) {
      if (c.getClass() != C_69136080.class) {
         return false;
      } else {
         for (C_95231345 sibling : c.m_45452323()) {
            if (!aetheris$plain(sibling)) {
               return false;
            }
         }

         return true;
      }
   }
}
