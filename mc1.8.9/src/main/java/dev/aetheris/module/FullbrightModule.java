package dev.aetheris.module;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;

public final class FullbrightModule extends Module {
   public static final int LIGHTMAP_COLOR = -1;

   public FullbrightModule() {
      super("fullbright", "Fullbright", "Lights up the whole world (caves, night) without changing your gamma.", Category.VISUAL, false);
   }
}
