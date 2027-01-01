package dev.aetheris.mc189.perf.font;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.MixinTargets;
import java.util.Set;
import net.minecraft.unmapped.C_23014920;

public final class FontGate {
   static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.mixin.FontRendererNickMixin",
      "dev.aetheris.mc189.mixin.FontRendererWrapMixin",
      "dev.aetheris.mc189.mixin.fixes.GlyphColumnMixin",
      "dev.aetheris.mc189.perf.mixin.arc.ArcFontRendererAccessor",
      "dev.aetheris.mc189.perf.mixin.fontbatch.FontRendererMixin",
      "dev.aetheris.mc189.perf.mixin.signcache.FontRendererAccessor",
      "dev.aetheris.mc189.perf.mixin.signcache.FontRendererMixin",
      "dev.aetheris.mc189.perf.mixin.tebake.FontRendererTebakeAccessor"
   );
   public static final boolean OPEN = decide();

   private FontGate() {
   }

   private static boolean decide() {
      String asked = System.getProperty("aetheris.diag.fontGate", "");
      String why = MixinTargets.unknown(KNOWN, C_23014920.class);
      boolean open = asked.equals("open") || !asked.equals("closed") && why == null;
      if (open) {
         AetherisClient.LOGGER.info("[font] text is kept: {}", why == null ? "only Aetheris mixins on the font" : "asked for, although " + why);
      } else {
         AetherisClient.LOGGER.info("[font] text is not kept, every frame draws it with the game's own methods: {}", why == null ? "asked for" : why);
      }

      return open;
   }
}
