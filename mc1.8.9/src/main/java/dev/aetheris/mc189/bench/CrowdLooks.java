package dev.aetheris.mc189.bench;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import dev.aetheris.mc189.AetherisClient;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24605386;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_63022874;
import net.minecraft.unmapped.C_68075090;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_30227151.C_70826231;

public final class CrowdLooks {
   private static final Map<C_97147141, C_70826231> CALLBACKS = new ConcurrentHashMap<>();
   private static final Map<Integer, CrowdLooks.Head> HEADS = new ConcurrentHashMap<>();
   private static final int MAX_HEADS = 200;
   private static volatile boolean running;
   static volatile boolean hold;
   private static int heads;
   private static int arrived;

   private CrowdLooks() {
   }

   public static void callback(C_97147141 info, C_70826231 callback) {
      CALLBACKS.put(info, callback);
   }

   static void start(BenchCrowd.Member[] members, C_22168528[] skins, C_22168528[] capes) {
      if (!running) {
         running = true;
         Thread t = new Thread(() -> run(members, skins, capes), "aetheris-crowd-looks");
         t.setDaemon(true);
         t.start();
      }
   }

   private static void run(BenchCrowd.Member[] members, C_22168528[] skins, C_22168528[] capes) {
      Random r = new Random(99L);
      int[] counts = new int[4];

      try {
         while (Minecraft.m_20213497().f_26407825 != null) {
            Thread.sleep(5 + r.nextInt(40));
            if (!hold) {
               int i = r.nextInt(members.length);
               C_70826231 callback = CALLBACKS.get(members[i].info);
               if (callback == null) {
                  counts[3]++;
               } else {
                  boolean direct = r.nextBoolean();
                  if (capes.length > 0 && r.nextInt(3) == 0) {
                     C_22168528 cape = r.nextInt(3) == 0 ? null : capes[r.nextInt(capes.length)];
                     give(callback, Type.CAPE, cape, false, direct);
                     counts[1]++;
                  } else {
                     boolean slim = r.nextBoolean();
                     boolean plain = r.nextInt(4) == 0;
                     C_22168528 skin = plain ? C_24605386.m_30771077() : skins[r.nextInt(skins.length)];
                     give(callback, Type.SKIN, skin, slim, direct);
                     counts[0]++;
                  }
               }

               if (r.nextInt(8) == 0 && headArrives(r)) {
                  counts[2]++;
               }

               if ((counts[0] & 511) == 511) {
                  AetherisClient.LOGGER
                     .info("[bench] crowd looks: {} skins, {} capes, {} heads arrived; {} players not drawn yet", ++counts[0], counts[1], counts[2], counts[3]);
               }
            }
         }
      } catch (InterruptedException var11) {
         Thread.currentThread().interrupt();
      }

      running = false;
   }

   private static void give(C_70826231 callback, Type type, C_22168528 what, boolean slim, boolean direct) {
      MinecraftProfileTexture texture = new MinecraftProfileTexture("", slim ? Collections.singletonMap("model", "slim") : null);
      if (direct) {
         callback.m_56425081(type, what, texture);
      } else {
         Minecraft.m_20213497().m_78135006(() -> {
            if (!hold) {
               callback.m_56425081(type, what, texture);
            }
         });
      }
   }

   private static boolean headArrives(Random r) {
      CrowdLooks.Head h = HEADS.remove(arrived);
      if (h == null) {
         return false;
      } else {
         arrived++;
         BufferedImage image = new BufferedImage(64, 64, 2);
         int rgb = 0xFF000000 | r.nextInt(16777216);

         for (int i = 0; i < 4096; i++) {
            image.setRGB(i & 63, i >> 6, rgb ^ i * 37 & 2039583);
         }

         h.m_78919778(image);
         return true;
      }
   }

   static void head(C_29144146 server, int tick) {
      if (running && heads < 200) {
         int k = 0;
         C_32974152 chosen = null;
         int wanted = heads * 3 % 61;

         for (C_42232651 e : server.m_54705229(0).f_97717459) {
            if (e instanceof C_32974152 && k++ <= wanted) {
               chosen = (C_32974152)e;
            }
         }

         if (chosen != null) {
            int number = heads++;
            String hash = String.format(Locale.ROOT, "aetherisbenchhead%08x", number);
            C_22168528 at = new C_22168528("skins/" + hash);
            C_32974152 stand = chosen;
            Minecraft mc = Minecraft.m_20213497();
            mc.m_78135006(() -> {
               CrowdLooks.Head h = new CrowdLooks.Head();
               mc.m_65924382().m_33729172(at, h);
               HEADS.put(number, h);
               server.m_78135006(() -> stand.m_37260269(4, item(hash, number)));
            });
         }
      }
   }

   private static C_88708284 item(String hash, int number) {
      String json = "{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/" + hash + "\"}}}";
      C_74087615 value = new C_74087615();
      value.m_91017064("Value", Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8)));
      C_79370641 list = new C_79370641();
      list.m_43125067(value);
      C_74087615 properties = new C_74087615();
      properties.m_21770494("textures", list);
      C_74087615 owner = new C_74087615();
      owner.m_91017064("Id", String.format(Locale.ROOT, "00000000-0000-4000-8000-%012x", number + 1));
      owner.m_21770494("Properties", properties);
      C_74087615 tag = new C_74087615();
      tag.m_21770494("SkullOwner", owner);
      C_88708284 head = new C_88708284(C_97448347.f_53685217, 1, 3);
      head.m_71422766(tag);
      return head;
   }

   private static final class Head extends C_63022874 {
      Head() {
         super(null, "", C_24605386.m_30771077(), new C_68075090());
      }

      @Override
      protected void m_23881427() {
      }
   }
}
