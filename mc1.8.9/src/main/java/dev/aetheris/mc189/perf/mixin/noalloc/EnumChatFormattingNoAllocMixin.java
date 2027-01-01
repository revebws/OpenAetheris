package dev.aetheris.mc189.perf.mixin.noalloc;

import dev.aetheris.mc189.perf.text.StripMemo;
import java.util.regex.Pattern;
import net.minecraft.unmapped.C_49122968;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(
   value = {C_49122968.class},
   priority = 500
)
public abstract class EnumChatFormattingNoAllocMixin {
   @Shadow
   @Final
   private static Pattern f_34058282;

   @Overwrite
   public static String m_43649046(String text) {
      if (text == null) {
         return null;
      } else {
         return text.indexOf(167) < 0 ? text : StripMemo.strip(text, f_34058282);
      }
   }
}
