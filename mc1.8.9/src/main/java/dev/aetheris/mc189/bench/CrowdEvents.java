package dev.aetheris.mc189.bench;

import net.minecraft.unmapped.C_03408293;
import net.minecraft.unmapped.C_11134548;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_15548308;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_37334942;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42699272;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_78776045;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_97598839;
import net.minecraft.unmapped.C_99660737;
import net.minecraft.unmapped.C_48216712.C_26678328;
import net.minecraft.unmapped.C_70759607.C_20916865;

final class CrowdEvents {
   static final boolean ON = Boolean.getBoolean("aetheris.bench.crowdEvents");
   static final int START = 300;
   private static final int VEHICLES = 2100000;
   private static final int MINECART = 10;
   private static final int PIG = 90;
   static final String TEAM = "crowd_friends";

   private CrowdEvents() {
   }

   private static int role(BenchCrowd.Member m) {
      return !m.npc && !m.uses ? m.index % 7 : -1;
   }

   static boolean moves(BenchCrowd.Member m) {
      int r = role(m);
      return r >= 1 && r <= 4;
   }

   static void tick(int tick, BenchCrowd.Member[] members, C_29144146 server, C_99660737 h) {
      if (tick >= 300) {
         if (tick == 300) {
            team(server, h.f_49078788.m_98997855());
         }

         for (BenchCrowd.Member m : members) {
            int t = tick + m.index * 3;
            switch (role(m)) {
               case 0:
                  sneak(t, m, h);
                  break;
               case 1:
                  turn(t, m, h);
                  break;
               case 2:
                  teleport(t, m, h);
                  break;
               case 3:
                  ride(t, m, h);
                  break;
               case 4:
                  die(t, m, h);
                  break;
               case 5:
                  hit(t, m, h);
                  break;
               case 6:
                  burn(t, m, h);
                  friend(t, m, server);
            }
         }

         for (BenchCrowd.Member m : members) {
            if (m.index % 11 == 3 && (tick + m.index) % 37 == 0) {
               spectator((tick + m.index) / 37 % 2 == 0, m, h);
            }
         }

         if (tick % 4 == 0) {
            int k = 0;

            for (C_42232651 e : server.m_54705229(0).f_97717459) {
               if (e instanceof C_32974152 && k++ % 3 == 0) {
                  stand((C_32974152)e, tick);
               }
            }
         }

         if (tick % 13 == 0) {
            CrowdLooks.head(server, tick);
         }

         if (tick % 97 == 0) {
            C_49202226 v = h.f_49078788;
            h.m_40197477(v.f_78826675 + (tick / 97 % 2 == 0 ? 2.5 : -2.5), v.f_31030949, v.f_97691941, v.f_80130373, v.f_03549461);
         }
      }
   }

   private static void sneak(int t, BenchCrowd.Member m, C_99660737 h) {
      if (t % 9 == 0) {
         flags(m, t / 9 % 2 == 0 ? 2 : 0, h);
      }
   }

   private static void turn(int t, BenchCrowd.Member m, C_99660737 h) {
      if (t % 3 == 0) {
         m.yaw += 130.0F;
         byte yaw = BenchCrowd.angle(m.yaw);
         h.m_61088315(new C_26678328(m.entityId, yaw, BenchCrowd.angle(t % 2 == 0 ? 60.0F : -60.0F), true));
         h.m_61088315(BenchCrowd.headLook(m.entityId, BenchCrowd.angle(m.yaw + 40.0F)));
      }
   }

   private static void teleport(int t, BenchCrowd.Member m, C_99660737 h) {
      if (t % 23 == 0) {
         boolean away = t / 23 % 2 == 0;
         move(m.entityId, m.fx + (away ? 288 : 0), m.fy + (away ? 32 : 0), m.fz, BenchCrowd.angle(away ? 170.0F : -170.0F), h);
      }
   }

   private static void ride(int t, BenchCrowd.Member m, C_99660737 h) {
      int id = 2100000 + m.index;
      boolean pig = m.index % 2 == 0;
      if (m.sentPitch != 1) {
         m.sentPitch = 1;
         if (pig) {
            h.m_61088315(BenchCrowd.read(new C_78776045(), b -> {
               b.m_33842999(id);
               b.writeByte(90);
               b.writeInt(m.fx);
               b.writeInt(m.fy);
               b.writeInt(m.fz);
               b.writeByte(0);
               b.writeByte(0);
               b.writeByte(0);
               b.writeShort(0);
               b.writeShort(0);
               b.writeShort(0);
               b.writeByte(0);
               b.writeByte(0);
               b.writeByte(127);
            }));
         } else {
            h.m_61088315(BenchCrowd.read(new C_03408293(), b -> {
               b.m_33842999(id);
               b.writeByte(10);
               b.writeInt(m.fx);
               b.writeInt(m.fy);
               b.writeInt(m.fz);
               b.writeByte(0);
               b.writeByte(0);
               b.writeInt(0);
            }));
         }
      }

      int at = t % 60;
      if (at == 35 && t / 60 % 3 == 2) {
         h.m_61088315(new C_97598839(id));
         m.sentPitch = 0;
      } else {
         if (at == 0 || at == 35) {
            h.m_61088315(BenchCrowd.read(new C_37334942(), b -> {
               b.writeInt(m.entityId);
               b.writeInt(at == 0 ? id : -1);
               b.writeByte(0);
            }));
         }

         if (at % 2 == 0) {
            move(id, m.fx + (int)(96.0 * Math.sin(t * Math.PI / 30.0)), m.fy, m.fz, BenchCrowd.angle(t * 7.0F), h);
         }
      }
   }

   private static void die(int t, BenchCrowd.Member m, C_99660737 h) {
      int at = t % 90;
      if (at == 40) {
         status(m, 3, h);
      } else if (at == 75) {
         h.m_61088315(new C_97598839(m.entityId));
         BenchCrowd.spawn(m, h);
      }
   }

   private static void hit(int t, BenchCrowd.Member m, C_99660737 h) {
      if (t % 12 == 0) {
         status(m, 2, h);
      }

      if (t % 5 == 0) {
         h.m_61088315(BenchCrowd.read(new C_44929569(), b -> {
            b.m_33842999(m.entityId);
            b.writeByte(0);
         }));
      }
   }

   private static void burn(int t, BenchCrowd.Member m, C_99660737 h) {
      if (t % 11 == 0) {
         int k = t / 11 % 4;
         flags(m, k == 0 ? 1 : (k == 2 ? 32 : 0), h);
      }
   }

   static void team(C_29144146 server, String viewer) {
      C_73166169 sb = server.m_54705229(0).m_63054104();
      C_97595263 team = sb.m_65173612("crowd_friends") != null ? sb.m_65173612("crowd_friends") : sb.m_58841967("crowd_friends");
      team.m_66188589(true);
      sb.m_25588812(viewer, "crowd_friends");
   }

   private static void friend(int t, BenchCrowd.Member m, C_29144146 server) {
      if (t % 17 == 0) {
         C_73166169 sb = server.m_54705229(0).m_63054104();
         C_97595263 now = sb.m_42132668(m.name);
         sb.m_25588812(m.name, now != null && "crowd_friends".equals(now.m_76154159()) ? m.team : "crowd_friends");
      }
   }

   static void spectator(boolean on, BenchCrowd.Member m, C_99660737 h) {
      h.m_61088315(BenchCrowd.read(new C_70759607(), b -> {
         b.m_54378485(C_20916865.f_58788028);
         b.m_33842999(1);
         b.m_68229041(m.id);
         b.m_33842999(on ? 3 : 2);
      }));
   }

   private static void stand(C_32974152 a, int tick) {
      a.f_80130373 += 11.0F;
      a.m_43196765(new C_15548308(20.0F * (float)Math.sin(tick * 0.2), tick * 5.0F % 360.0F, 0.0F));
   }

   static void flags(BenchCrowd.Member m, int flags, C_99660737 h) {
      h.m_61088315(BenchCrowd.read(new C_42699272(), b -> {
         b.m_33842999(m.entityId);
         b.writeByte(0);
         b.writeByte(flags);
         b.writeByte(127);
      }));
   }

   static void status(BenchCrowd.Member m, int what, C_99660737 h) {
      h.m_61088315(BenchCrowd.read(new C_11134548(), b -> {
         b.writeInt(m.entityId);
         b.writeByte(what);
      }));
   }

   static void move(int id, int x, int y, int z, byte yaw, C_99660737 h) {
      h.m_61088315(BenchCrowd.read(new C_14614014(), b -> {
         b.m_33842999(id);
         b.writeInt(x);
         b.writeInt(y);
         b.writeInt(z);
         b.writeByte(yaw);
         b.writeByte(0);
         b.writeBoolean(true);
      }));
   }
}
