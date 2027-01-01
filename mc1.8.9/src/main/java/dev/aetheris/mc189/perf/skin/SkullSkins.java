package dev.aetheris.mc189.perf.skin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_30227151;

public final class SkullSkins {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.skullSkinAB");
   private static final MinecraftProfileTexture KNOWN = new MinecraftProfileTexture("aetheris:known-skin", null);
   private static final Map<Type, MinecraftProfileTexture> KNOWN_MAP = Collections.singletonMap(Type.SKIN, KNOWN);
   private static final Map<Type, MinecraftProfileTexture> NO_SKIN = Collections.emptyMap();
   private static final C_22168528 NONE = new C_22168528("aetheris", "no-skin");
   private static final long IDLE_MS = 14000L;
   private static final long SWEEP_MS = 5000L;
   private static final Map<GameProfile, SkullSkins.Entry> SKINS = new HashMap<>();
   private static long nextSweep;
   private static GameProfile current;
   private static C_22168528 found;
   private static int row;
   private static boolean rowOn = !AB;
   public static long hits;
   public static long misses;

   private SkullSkins() {
   }

   public static Map<Type, MinecraftProfileTexture> textures(C_30227151 skins, GameProfile profile) {
      current = null;
      found = null;
      if (!rowOn) {
         return ask(skins::m_22524589, profile);
      } else {
         long now = Minecraft.m_55160953();
         if (now >= nextSweep) {
            sweep(now);
         }

         SkullSkins.Entry e = SKINS.get(profile);
         if (e != null && now - e.used < 14000L) {
            if (e.skin == NONE) {
               e.used = now;
               hits++;
               return NO_SKIN;
            }

            if (Minecraft.m_20213497().m_65924382().m_17123242(e.skin) != null) {
               e.used = now;
               found = e.skin;
               hits++;
               return KNOWN_MAP;
            }
         }

         if (e != null) {
            SKINS.remove(profile);
         }

         misses++;
         Map<Type, MinecraftProfileTexture> textures = ask(skins::m_22524589, profile);
         if (textures.containsKey(Type.SKIN)) {
            current = profile;
         } else {
            remember(profile, NONE, now);
         }

         return textures;
      }
   }

   static Map<Type, MinecraftProfileTexture> ask(Function<GameProfile, Map<Type, MinecraftProfileTexture>> skins, GameProfile profile) {
      try {
         return skins.apply(profile);
      } catch (RuntimeException var3) {
         return NO_SKIN;
      }
   }

   public static C_22168528 skin(C_30227151 skins, MinecraftProfileTexture texture, Type type) {
      if (texture == KNOWN) {
         return found;
      } else {
         C_22168528 skin = skins.m_65195975(texture, type);
         if (current != null && skin != null && Minecraft.m_20213497().m_65924382().m_17123242(skin) != null) {
            remember(current, skin, Minecraft.m_55160953());
         }

         current = null;
         return skin;
      }
   }

   public static void inUse(Consumer<C_22168528> used) {
      for (SkullSkins.Entry e : SKINS.values()) {
         used.accept(e.skin);
      }
   }

   private static void remember(GameProfile profile, C_22168528 skin, long now) {
      SkullSkins.Entry e = new SkullSkins.Entry();
      e.skin = skin;
      e.used = now;
      SKINS.put(profile, e);
   }

   private static void sweep(long now) {
      nextSweep = now + 5000L;
      Iterator<SkullSkins.Entry> it = SKINS.values().iterator();

      while (it.hasNext()) {
         if (now - it.next().used >= 14000L) {
            it.remove();
         }
      }
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + hits + "," + misses;
      misses = 0L;
      hits = 0L;
      row = row + 1 & 7;
      rowOn = (150 & 1 << row) != 0;
      return fields;
   }

   private static final class Entry {
      C_22168528 skin;
      long used;
   }
}
