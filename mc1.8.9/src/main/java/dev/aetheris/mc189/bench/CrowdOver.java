package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.features.CustomGlint;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.HitColor;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_99660737;

final class CrowdOver {
   static final boolean ON = Boolean.getBoolean("aetheris.bench.crowdOver");
   private static final boolean SLIDE = Boolean.getBoolean("aetheris.bench.crowdSlide");
   private static final int GROUP = 5;
   private static final int GLASS = 1;
   private static final int BURNS = 2;
   private static final int HEAD = 3;
   private static final int FRIEND = 4;
   private static boolean sliding;
   private static boolean hitOn;
   private static boolean glintOn;
   private static int hitColour;
   private static int glintColour;

   private CrowdOver() {
   }

   static boolean moves(BenchCrowd.Member m) {
      return ON && !m.npc;
   }

   static void tick(int tick, BenchCrowd.Member[] members, C_29144146 server, C_99660737 h) {
      if (tick >= 300) {
         if (tick == 300) {
            CrowdEvents.team(server, h.f_49078788.m_98997855());
         }

         for (BenchCrowd.Member m : members) {
            if (!m.npc) {
               member(tick, m, members[m.index - m.index % 5], server, h);
            }
         }
      }
   }

   private static void member(int tick, BenchCrowd.Member m, BenchCrowd.Member first, C_29144146 server, C_99660737 h) {
      int role = (m.index + m.index / 5) % 5;
      if (tick == 300) {
         if (role == 1) {
            m.equipment[0] = new C_88708284(C_98888256.m_11873116(C_53524147.f_21511884), 1, m.index % 16);
            h.m_61088315(new C_21829382(m.entityId, 0, m.equipment[0]));
         } else if (role == 2) {
            CrowdEvents.flags(m, 1, h);
         } else if (role == 3) {
            CrowdEvents.spectator(true, m, h);
         } else if (role == 4) {
            CrowdEvents.flags(m, 32, h);
            server.m_54705229(0).m_63054104().m_25588812(m.name, "crowd_friends");
         }
      }

      if ((tick + m.index) % 14 == 0) {
         CrowdEvents.status(m, 2, h);
      }

      if (tick % 2 == 0) {
         double at = tick * 0.04 + m.index * Math.PI * 2.0 / 5.0;
         CrowdEvents.move(
            m.entityId,
            first.fx + (int)(10.0 * Math.cos(at)),
            first.fy,
            first.fz + (int)(10.0 * Math.sin(at)),
            BenchCrowd.angle(tick * 2.0F + m.index * 40.0F),
            h
         );
      }
   }

   static void slide(long now) {
      if (SLIDE && !CrowdLooks.hold) {
         HitColor hit = Features.HIT_COLOR;
         CustomGlint glint = Features.CUSTOM_GLINT;
         if (!sliding) {
            sliding = true;
            hitOn = hit.isEnabled();
            glintOn = glint.isEnabled();
            hitColour = hit.color.get();
            glintColour = glint.color.get();
            hit.setEnabled(true);
            glint.setEnabled(true);
         }

         int k = (int)(now / 4000000L);
         hit.color.set(1610612736 | k * 197895 & 16777215);
         glint.color.set(0xFF000000 | k * 459525 & 16777215);
      }
   }

   static void end() {
      if (sliding) {
         sliding = false;
         Features.HIT_COLOR.color.set(hitColour);
         Features.CUSTOM_GLINT.color.set(glintColour);
         Features.HIT_COLOR.setEnabled(hitOn);
         Features.CUSTOM_GLINT.setEnabled(glintOn);
      }
   }
}
