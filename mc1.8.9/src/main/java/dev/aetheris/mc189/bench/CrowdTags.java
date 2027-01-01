package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.arc.SceneTagRounds;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.Nametags;
import dev.aetheris.mc189.features.NickHider;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_66561723;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_99660737;
import net.minecraft.unmapped.C_72624737.C_57654234;

public final class CrowdTags {
   private static final String LINE = "crowd_line";
   private static final int BELOW_NAME = 2;
   private static final int EVENTS = 4;
   private static final String[] COLOURS = new String[]{"§a", "§b", "§c", "§d§l", "§e[A] ", "§6[B] ", "§9", "§f"};
   private static final Random SERVER = new Random(20261224L);
   private static final Random CLIENT = new Random(1224L);
   private static boolean saved;
   private static boolean nickOn;
   private static boolean tagsOn;
   private static boolean shadow;
   private static boolean background;
   private static boolean gui;
   private static String nick;
   private static double opacity;

   private CrowdTags() {
   }

   static void tick(int tick, BenchCrowd.Member[] members, C_29144146 server, C_99660737 h) {
      if (members.length != 0) {
         C_73166169 sb = server.m_54705229(0).m_63054104();

         for (int i = 0; i < 4; i++) {
            one(sb, members, server, h);
         }
      }
   }

   private static void one(C_73166169 sb, BenchCrowd.Member[] members, C_29144146 server, C_99660737 h) {
      BenchCrowd.Member m = members[SERVER.nextInt(members.length)];
      switch (SERVER.nextInt(6)) {
         case 0:
            colour(sb, m);
            break;
         case 1:
            visibility(sb, m);
            break;
         case 2:
            change(sb, m);
            break;
         case 3:
            line(sb, members);
            break;
         case 4:
            stand(server, h.f_49078788.m_98997855());
      }
   }

   private static void colour(C_73166169 sb, BenchCrowd.Member m) {
      C_97595263 t = sb.m_65173612(m.team);
      if (t != null) {
         t.m_09256228(COLOURS[SERVER.nextInt(COLOURS.length)]);
      }
   }

   private static void visibility(C_73166169 sb, BenchCrowd.Member m) {
      C_97595263 t = sb.m_65173612(m.team);
      if (t != null && !m.npc) {
         C_57654234[] all = C_57654234.values();
         t.m_09939469(SERVER.nextInt(3) == 0 ? all[SERVER.nextInt(all.length)] : C_57654234.f_06524193);
      }
   }

   private static void change(C_73166169 sb, BenchCrowd.Member m) {
      C_97595263 now = sb.m_42132668(m.name);
      if (now == null) {
         sb.m_25588812(m.name, m.team);
      } else if (!m.npc && !"crowd_friends".equals(now.m_76154159())) {
         sb.m_33489863(m.name, now);
      }
   }

   private static void line(C_73166169 sb, BenchCrowd.Member[] members) {
      C_30593188 o = sb.m_51070338("crowd_line");
      if (o == null) {
         o = sb.m_33408372("crowd_line", C_66561723.f_36934639);
         o.m_54775007("§cHP");
      }

      switch (SERVER.nextInt(6)) {
         case 0:
            sb.m_17466462(2, sb.m_63794212(2) == null ? o : null);
            break;
         case 1:
            o.m_54775007(SERVER.nextBoolean() ? "§cHP" : "§eKills");
            break;
         default:
            for (int i = 0; i < 4; i++) {
               sb.m_82461954(members[SERVER.nextInt(members.length)].name, o).m_75787907(SERVER.nextInt(21));
            }
      }
   }

   private static void stand(C_29144146 server, String viewer) {
      int named = 0;
      C_32974152 one = null;

      for (C_42232651 e : server.m_54705229(0).f_97717459) {
         if (e instanceof C_32974152 && e.m_48744697()) {
            if (SERVER.nextInt(++named) == 0) {
               one = (C_32974152)e;
            }
         }
      }

      if (one != null) {
         int n = SERVER.nextInt(1000);
         one.m_19867908(n % 3 == 0 ? "§aHello " + viewer : "§e" + n + " players");
         one.m_52786997(n % 7 != 0);
      }
   }

   static void client(Minecraft mc, int round) {
      SceneTagRounds.tick(round);
      int what = CLIENT.nextInt(24);
      int value = CLIENT.nextInt(20);
      if (what < 6) {
         new Thread(() -> mc.m_78135006(() -> set(mc, what, value)), "aetheris-crowd-tags").start();
      }
   }

   private static void set(Minecraft mc, int what, int value) {
      save(mc);
      NickHider n = Features.NICK_HIDER;
      Nametags t = Features.NAMETAGS;
      switch (what) {
         case 0:
            n.setEnabled(!n.isEnabled());
            break;
         case 1:
            n.nick.set("Nobody" + value);
            break;
         case 2:
            mc.f_58088711.f_06955029 = !mc.f_58088711.f_06955029;
            break;
         case 3:
            t.setEnabled(true);
            t.opacity.set(5.0 * (1 + value));
            break;
         case 4:
            t.setEnabled(true);
            t.background.set(value % 2 == 0);
            break;
         default:
            t.setEnabled(true);
            t.textShadow.set(value % 4 == 0);
      }
   }

   private static void save(Minecraft mc) {
      if (!saved) {
         saved = true;
         nickOn = Features.NICK_HIDER.isEnabled();
         nick = Features.NICK_HIDER.nick.get();
         Nametags t = Features.NAMETAGS;
         tagsOn = t.isEnabled();
         shadow = t.textShadow.get();
         background = t.background.get();
         opacity = t.opacity.get();
         gui = mc.f_58088711.f_06955029;
      }
   }

   public static void restore(Minecraft mc) {
      if (saved) {
         saved = false;
         Features.NICK_HIDER.nick.set(nick);
         Features.NICK_HIDER.setEnabled(nickOn);
         Nametags t = Features.NAMETAGS;
         t.textShadow.set(shadow);
         t.background.set(background);
         t.opacity.set(opacity);
         t.setEnabled(tagsOn);
         mc.f_58088711.f_06955029 = gui;
      }
   }
}
