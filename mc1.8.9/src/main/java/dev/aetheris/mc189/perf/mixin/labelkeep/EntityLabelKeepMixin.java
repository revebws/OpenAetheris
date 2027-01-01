package dev.aetheris.mc189.perf.mixin.labelkeep;

import dev.aetheris.mc189.perf.font.LabelGlyphs;
import dev.aetheris.mc189.perf.font.LabelKeep;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_42232651.class})
public abstract class EntityLabelKeepMixin implements LabelKeep.Holder {
   @Unique
   private String aetheris$tagText;
   @Unique
   private LabelGlyphs.Run aetheris$tagRun;

   @Override
   public String aetheris$tagText() {
      return this.aetheris$tagText;
   }

   @Override
   public LabelGlyphs.Run aetheris$tagRun() {
      return this.aetheris$tagRun;
   }

   @Override
   public void aetheris$keepTag(String text, LabelGlyphs.Run run) {
      this.aetheris$tagText = text;
      this.aetheris$tagRun = run;
   }
}
