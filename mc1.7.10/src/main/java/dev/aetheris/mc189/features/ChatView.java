package dev.aetheris.mc189.features;

import java.util.List;
import net.minecraft.unmapped.C_46155730;

public interface ChatView {
   int aetheris$filter(String var1);

   void aetheris$show(ChatTab var1);

   ChatTab aetheris$tab();

   void aetheris$relayout();

   List<C_46155730> aetheris$linesOf(C_46155730 var1);

   void aetheris$layOutMore();

   ChatEntry aetheris$messageAt(int var1, int var2);

   int[] aetheris$counts();

   int aetheris$waiting();

   void aetheris$layOutAll(boolean var1);

   float aetheris$gliding();

   void aetheris$holdGlide(float var1);

   public interface Line {
      void aetheris$entry(ChatEntry var1);

      ChatEntry aetheris$entry();
   }
}
