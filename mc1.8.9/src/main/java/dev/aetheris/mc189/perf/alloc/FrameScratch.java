package dev.aetheris.mc189.perf.alloc;

import net.minecraft.unmapped.C_28786548;

public final class FrameScratch {
   public static final C_28786548[] FACINGS = C_28786548.values();
   private static final StringBuilder BUILDER = new StringBuilder(32);
   private static final String[] STRINGS = new String[64];

   private FrameScratch() {
   }

   public static StringBuilder builder() {
      BUILDER.setLength(0);
      return BUILDER;
   }

   public static String string(StringBuilder sb) {
      int slot = sb.length() & 63;
      String cached = STRINGS[slot];
      if (cached != null && cached.contentEquals(sb)) {
         return cached;
      } else {
         String s = sb.toString();
         STRINGS[slot] = s;
         return s;
      }
   }
}
