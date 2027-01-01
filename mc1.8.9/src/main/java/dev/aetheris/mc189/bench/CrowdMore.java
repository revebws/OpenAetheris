package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.SceneRounds;
import dev.aetheris.mc189.perf.mixin.arcentity.RendererLivingEntityLayersAccessor;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19880201;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_29515286;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37072611;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_72377497;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_75957563;
import net.minecraft.unmapped.C_83334639;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_99660737;
import net.minecraft.unmapped.C_75957563.C_68309369;

final class CrowdMore {
   static final boolean ON = Boolean.getBoolean("aetheris.bench.crowdMore");
   private static final C_98888256[][] ARMOUR = new C_98888256[][]{
      {C_97448347.f_93923235, C_97448347.f_50087219, C_97448347.f_50102960, C_97448347.f_10961976},
      {C_97448347.f_01813703, C_97448347.f_38604565, C_97448347.f_58688586, C_97448347.f_03425956},
      {C_97448347.f_26066323, C_97448347.f_96083412, C_97448347.f_28179182, C_97448347.f_79843933},
      {C_97448347.f_66461850, C_97448347.f_03865408, C_97448347.f_94137654, C_97448347.f_21812242}
   };
   private static final int ELSEWHERE = Boolean.getBoolean("aetheris.bench.crowdEnd") ? 1 : -1;
   private static final int ROUND = 420;
   private static final C_19880201<C_74425583> LAYER = new C_19880201<C_74425583>() {
      @Override
      public void m_90564419(C_74425583 e, float swing, float amount, float partialTicks, float age, float yaw, float pitch, float scale) {
      }

      @Override
      public boolean m_88635831() {
         return false;
      }
   };
   private static int ticks;
   private static final Set<BenchCrowd.Member> asleep = new HashSet<>();
   private static double x;
   private static double y;
   private static double z;
   private static float yaw;
   private static float pitch;

   private CrowdMore() {
   }

   static void tick(int tick, BenchCrowd.Member[] members, C_29144146 server, C_99660737 h) {
      for (BenchCrowd.Member m : members) {
         if (!m.npc && !m.uses) {
            int t = tick + m.index * 7;
            if (t % 11 == 0) {
               wear(t / 11, m, h);
            }

            if (m.index % 14 == 5) {
               sleep(t % 100, m, server, h);
            }
         }
      }

      CrowdTags.tick(tick, members, server, h);
   }

   private static void wear(int n, BenchCrowd.Member m, C_99660737 h) {
      int slot = n % 5;
      C_88708284 st = null;
      if (slot == 0) {
         st = new C_88708284(C_97448347.f_77207181);
         if (n / 5 % 2 == 0) {
            st.m_46809080(C_24720596.f_73649798, 1);
         }
      } else if (n / 5 % 3 != 0) {
         C_98888256[] set = ARMOUR[(n / 5 + m.index) % ARMOUR.length];
         st = new C_88708284(set[slot - 1]);
         if (set == ARMOUR[0]) {
            ((C_97645581)st.m_23235460()).m_65019691(st, n * 7919 & 16777215);
         }

         if (n / 5 % 2 == 0) {
            st.m_46809080(C_24720596.f_88357557, 1);
         }
      }

      m.equipment[slot] = st;
      h.m_61088315(new C_21829382(m.entityId, slot, st));
   }

   private static void sleep(int at, BenchCrowd.Member m, C_29144146 server, C_99660737 h) {
      C_32594356 foot = new C_32594356(m.fx >> 5, m.fy >> 5, m.fz >> 5);
      C_32594356 head = foot.m_39481470(C_28786548.f_85894169);
      if (at == 5) {
         C_15815210 bed = C_53524147.f_43394770.m_52891069().m_58033855(C_37072611.f_68133861, C_28786548.f_85894169);
         server.m_54705229(0).m_38188749(foot, bed.m_58033855(C_75957563.f_65057992, C_68309369.f_03685706), 2);
         server.m_54705229(0).m_38188749(head, bed.m_58033855(C_75957563.f_65057992, C_68309369.f_16643053), 2);
      } else if (at == 20 && h.f_49078788.f_11819711 == 0 && server.m_54705229(0).m_77852500(head).m_41958956() == C_53524147.f_43394770) {
         h.m_61088315(BenchCrowd.read(new C_29515286(), b -> {
            b.m_33842999(m.entityId);
            b.m_43718714(head);
         }));
         asleep.add(m);
      } else if (at == 70 && asleep.remove(m)) {
         h.m_61088315(BenchCrowd.read(new C_44929569(), b -> {
            b.m_33842999(m.entityId);
            b.writeByte(2);
         }));
      }
   }

   static void client(Minecraft mc, BenchCrowd crowd) {
      SceneRounds.tick(mc, ticks / 420, ticks % 420 == 0);
      CrowdTags.client(mc, ticks / 420);
      int at = ticks++ % 420;
      C_29144146 server = mc.m_37046522();
      if (server != null && mc.f_26407825 != null && mc.f_28396371 != null) {
         if (at < 100 && at % 20 == 0) {
            mc.f_58088711.f_33865429 = at / 20 % 3;
         } else if (at == 100) {
            mc.f_58088711.f_33865429 = 0;
         } else if (at == 120) {
            AetherisClient.LOGGER.info("[bench] viewer: reloads the resources");
            new Thread(() -> mc.m_78135006(() -> {
               mc.m_16950819();
               SceneRounds.reloaded();
            }), "aetheris-crowd-reload").start();
         } else if (at == 150 || at == 165) {
            layer(mc, at == 150);
         } else if (at == 180) {
            AetherisClient.LOGGER.info("[bench] viewer: dies");
            onServer(server, p -> {
               x = p.f_78826675;
               y = p.f_31030949;
               z = p.f_97691941;
               yaw = p.f_80130373;
               pitch = p.f_03549461;
               p.m_40469716(C_83334639.f_30131824, 1000.0F);
            });
         } else if (at > 180 && at < 240 && mc.f_70816363 instanceof C_72377497 && at >= 200) {
            mc.f_28396371.m_74340941();
            mc.m_52715402(null);
         } else if (at == 240) {
            onServer(server, p -> back(p, crowd));
         } else if (at == 300) {
            AetherisClient.LOGGER.info("[bench] viewer: to dimension {}, dead: {}", ELSEWHERE, mc.f_28396371.f_42219270);
            onServer(server, ELSEWHERE == 1 ? p -> p.f_69312484.m_49852985().m_97100336(p, 1) : CrowdMore::portal);
         } else if (at == 305 && ELSEWHERE == 1) {
            onServer(server, p -> back(p, crowd));
         } else if (at == 340) {
            AetherisClient.LOGGER.info("[bench] viewer: back, from dimension {}", mc.f_28396371.f_11819711);
            onServer(server, ELSEWHERE == 1 ? p -> p.f_69312484.m_49852985().m_97100336(p, 0) : CrowdMore::portal);
         } else if (at == 360) {
            onServer(server, p -> back(p, crowd));
         }

         if (at > 300 && at < 360) {
            mc.f_62768796.m_82000274();
         }
      }
   }

   private static void layer(Minecraft mc, boolean add) {
      AetherisClient.LOGGER.info("[bench] viewer: another mod's layer {}", add ? "comes" : "goes");
      Set<Object> done = Collections.newSetFromMap(new IdentityHashMap<>());

      for (C_42232651 e : mc.f_26407825.f_97717459) {
         C_53593123<C_42232651> r = e instanceof C_23527099 ? mc.m_64046137().m_12262986(e) : null;
         if (r != null && done.add(r)) {
            List<Object> layers = (List<Object>)(List<?>)((RendererLivingEntityLayersAccessor)r).aetheris$arcLayers();
            if (add) {
               layers.add(LAYER);
            } else {
               layers.remove(LAYER);
            }
         }
      }
   }

   private static void portal(C_49202226 p) {
      p.m_18769871(p.m_07161287());
   }

   private static void back(C_49202226 p, BenchCrowd crowd) {
      p.f_77844715.f_77637162 = true;
      p.f_77844715.f_86452611 = true;
      p.m_11118191();
      p.f_70275341.m_40197477(x, y, z, yaw, pitch);
      asleep.clear();
      crowd.again(p.f_70275341);
   }

   private static void onServer(C_29144146 server, Consumer<C_49202226> what) {
      server.m_78135006(() -> {
         List<C_49202226> players = server.m_49852985().m_90939046();
         if (!players.isEmpty()) {
            what.accept(players.get(0));
         }
      });
   }
}
