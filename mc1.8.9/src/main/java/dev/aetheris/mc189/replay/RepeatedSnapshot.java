package dev.aetheris.mc189.replay;

import java.util.List;
import net.minecraft.unmapped.C_03408293;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05062620;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_34303511;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_35509806;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_62858513;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_75007057;
import net.minecraft.unmapped.C_78776045;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_70759607.C_20916865;

final class RepeatedSnapshot {
   private RepeatedSnapshot() {
   }

   static boolean known(C_03562565 p, C_34399650 world, C_88014908 net, List<C_46155730> chat) {
      if (p instanceof C_24866764) {
         return true;
      } else if (p instanceof C_62858513) {
         return known((C_62858513)p, world);
      } else if (p instanceof C_18608044) {
         return there(world, ((C_18608044)p).m_29878225());
      } else if (p instanceof C_03408293) {
         return there(world, ((C_03408293)p).m_65361835());
      } else if (p instanceof C_78776045) {
         return there(world, ((C_78776045)p).m_70417740());
      } else if (p instanceof C_35509806) {
         return there(world, ((C_35509806)p).m_11458560());
      } else if (p instanceof C_75007057) {
         return there(world, ((C_75007057)p).m_13529390());
      } else if (p instanceof C_34303511 o) {
         return o.m_79068709() == 0 && world.m_63054104().m_51070338(o.m_38625501()) != null;
      } else if (p instanceof C_05062620 t) {
         return t.m_10596665() == 0 && world.m_63054104().m_65173612(t.m_00635025()) != null;
      } else if (!(p instanceof C_70759607 l)) {
         if (p instanceof C_47185453 && chat != null) {
            String text = ((C_47185453)p).m_02570234().m_42269114();
            return chat.stream().anyMatch(line -> line.m_15183391().m_42269114().equals(text));
         } else {
            return false;
         }
      } else {
         return l.m_57710028() == C_20916865.f_17390376 && l.m_38996671().stream().allMatch(e -> net.m_00890679(e.m_76633095().getId()) != null);
      }
   }

   private static boolean known(C_62858513 p, C_34399650 world) {
      C_14917579 now = world.m_27928573(p.m_57439980(), p.m_99922600());
      return p.m_66605964() && !now.m_44951106() && sameBlocks(p.m_60153920(), p.m_24958206(), now);
   }

   private static boolean sameBlocks(int sections, byte[] data, C_14917579 now) {
      C_56057114[] has = now.m_38475086();
      int at = 0;

      for (int i = 0; i < has.length; i++) {
         boolean blocks = has[i] != null && !has[i].m_34742482();
         if (blocks != ((sections >> i & 1) != 0)) {
            return false;
         }

         if (blocks) {
            for (char state : has[i].m_62107772()) {
               if (data[at++] != (byte)state || data[at++] != (byte)(state >> '\b')) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   static boolean loadWithoutBlocks(C_62858513 p, C_34399650 world) {
      if (world != null && p.m_66605964() && p.m_60153920() == 0 && world.m_27928573(p.m_57439980(), p.m_99922600()).m_44951106()) {
         world.m_66086785(p.m_57439980(), p.m_99922600(), true);
         world.m_27928573(p.m_57439980(), p.m_99922600()).m_75107034(p.m_24958206(), 0, true);
         return true;
      } else {
         return false;
      }
   }

   private static boolean there(C_34399650 world, int id) {
      return world.m_99124674(id) != null;
   }
}
