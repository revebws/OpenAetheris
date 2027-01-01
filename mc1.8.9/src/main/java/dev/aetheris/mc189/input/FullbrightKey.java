package dev.aetheris.mc189.input;

import net.minecraft.unmapped.C_23708450;

public final class FullbrightKey extends C_23708450 {
   public static final String DESCRIPTION = "Toggle Fullbright";
   private static FullbrightKey instance;

   private FullbrightKey() {
      super("Toggle Fullbright", 0, "Aetheris");
   }

   public static FullbrightKey create() {
      if (instance == null) {
         instance = new FullbrightKey();
      }

      return instance;
   }

   public static FullbrightKey get() {
      return instance;
   }
}
