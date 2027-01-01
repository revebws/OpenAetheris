package dev.aetheris.mc1710;

import dev.aetheris.mc1710.mixin.TranslatableTextAccessor;
import dev.aetheris.net.NestedText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.unmapped.C_47749898;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_73968127;
import net.minecraft.unmapped.C_95231345;

public final class ServerText {
   private static final NestedText.Reader<C_95231345> READER = new NestedText.Reader<C_95231345>() {
      public int letters(C_95231345 text) {
         return text instanceof C_69136080 ? ((C_69136080)text).m_75881589().length() : 0;
      }

      public List<C_95231345> parts(C_95231345 text) {
         List<C_95231345> siblings = text.m_45452323();
         if (!(text instanceof C_52592795)) {
            return siblings;
         } else {
            TranslatableTextAccessor translation = (TranslatableTextAccessor)text;

            try {
               translation.aetheris$translate();
            } catch (C_73968127 var5) {
               return siblings;
            }

            List<C_95231345> parts = new ArrayList<>(translation.aetheris$parts());
            parts.addAll(siblings);
            return parts;
         }
      }

      public C_95231345 hover(C_95231345 text) {
         C_47749898 hover = text.m_07293437().m_57419225();
         return hover == null ? null : hover.m_20031545();
      }
   };

   private ServerText() {
   }

   public static C_95231345 fitting(C_95231345 text) {
      return text != null && !NestedText.fits(text, READER) ? tooLarge() : text;
   }

   public static C_95231345 tooLarge() {
      return new C_69136080("This text is too large to show.");
   }
}
