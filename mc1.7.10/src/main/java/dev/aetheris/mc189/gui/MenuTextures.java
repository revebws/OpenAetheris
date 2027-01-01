package dev.aetheris.mc189.gui;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_82920792;

public final class MenuTextures {
   private final List<C_66554568> owned = new ArrayList<>();

   public static int glTex(C_22168528 loc) {
      if (loc == null) {
         return 0;
      } else {
         C_82920792 tm = Minecraft.m_20213497().m_65924382();
         C_65241354 t = tm.m_17123242(loc);
         if (t == null) {
            tm.m_69671809(loc);
            t = tm.m_17123242(loc);
         }

         return t == null ? 0 : t.m_94041999();
      }
   }

   public static int glTex(C_66554568 t) {
      return t == null ? 0 : t.m_94041999();
   }

   public C_66554568 upload(BufferedImage image) {
      C_66554568 t = new C_66554568(image);
      this.owned.add(t);
      return t;
   }

   public void free(C_66554568 t) {
      if (t != null && this.owned.remove(t)) {
         t.m_39685013();
      }
   }

   public void free() {
      for (C_66554568 t : this.owned) {
         t.m_39685013();
      }

      this.owned.clear();
   }
}
