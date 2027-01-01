package dev.aetheris.mc1710.perf.mixin.noalloc;

import java.util.regex.Pattern;
import net.minecraft.unmapped.C_49122968;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({C_49122968.class})
public abstract class FormattingNoAllocMixin {
   @Shadow
   @Final
   private static Pattern f_34058282;

   @Overwrite
   public static String m_43649046(String text) {
      if (text == null) {
         return null;
      } else {
         return text.indexOf(167) < 0 ? text : f_34058282.matcher(text).replaceAll("");
      }
   }
}
