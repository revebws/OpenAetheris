package dev.aetheris.mc189.features;

import dev.aetheris.arc.api.ArcTerrain;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import dev.aetheris.mc189.arc.CpuAb;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.shaders.Shaders;
import dev.aetheris.module.MovingLights;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_34253829;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;

public final class DynamicLights extends Module {
   public final BooleanSetting hand = this.add(new BooleanSetting("hand", "Your hand", true));
   public final BooleanSetting others = this.add(new BooleanSetting("others", "Other players and mobs", true)).describe("Only while you see them.");
   public final BooleanSetting dropped = this.add(new BooleanSetting("dropped", "Dropped items", true)).describe("Only while you see them.");
   public final BooleanSetting burning = this.add(new BooleanSetting("burning", "Fire", true)).describe("Burning players and mobs, and fireballs.");
   private static final MovingLights LIGHTS = new MovingLights();
   private static boolean on;
   private static boolean left;
   private final Map<C_42232651, DynamicLights.Source> sources = new LinkedHashMap<>();
   private final float[] sent = new float[64];

   public DynamicLights() {
      super(
         "dynamiclights",
         "Dynamic Lights",
         "Torches light up the world in your hand and on the ground, and so does fire. Some servers may not like it.",
         Category.VISUAL,
         false
      );
   }

   @Override
   protected void onDisable() {
      this.sources.clear();
      LIGHTS.clear();
      on = false;
   }

   public static void pair(boolean with) {
      left = !with;
   }

   void tick(Minecraft mc) {
      if ((this.isEnabled() || CpuAb.LIGHTS) && mc.f_26407825 != null && mc.f_28396371 != null) {
         if (!left) {
            for (DynamicLights.Source s : this.sources.values()) {
               s.wanted = 0.0F;
            }

            for (C_42232651 e : mc.f_26407825.f_97717459) {
               int level = this.level(mc, e);
               if (level > 0 && (e == mc.f_28396371 || mc.f_28396371.m_52308176(e))) {
                  this.sources.computeIfAbsent(e, k -> new DynamicLights.Source()).wanted = level;
               }
            }

            Iterator<Entry<C_42232651, DynamicLights.Source>> i = this.sources.entrySet().iterator();

            while (i.hasNext()) {
               Entry<C_42232651, DynamicLights.Source> s = i.next();
               s.getValue().level = MovingLights.towards(s.getValue().level, s.getValue().wanted);
               if (s.getValue().level <= 0.0F || s.getKey().f_94306729 != mc.f_26407825 || s.getKey().f_42219270) {
                  i.remove();
               }
            }
         }
      } else {
         this.sources.clear();
      }
   }

   private int level(Minecraft mc, C_42232651 e) {
      if (!this.burning.get() || !e.m_52552341() && !(e instanceof C_34253829)) {
         if (e instanceof C_06774341) {
            return this.dropped.get() ? of(((C_06774341)e).m_93160078()) : 0;
         } else if (e == mc.f_28396371 ? this.hand.get() : this.others.get() && !e.m_69151229()) {
            return e instanceof C_40996800 ? of(((C_40996800)e).m_68650840()) : (e instanceof C_74425583 ? of(((C_74425583)e).m_68650840()) : 0);
         } else {
            return 0;
         }
      } else {
         return 14;
      }
   }

   static int of(C_88708284 stack) {
      C_98888256 item = stack == null ? null : stack.m_23235460();
      if (item == null) {
         return 0;
      } else if (item == C_97448347.f_22154089) {
         return 15;
      } else if (item == C_97448347.f_57116402 || item == C_97448347.f_46810376) {
         return 10;
      } else if (item != C_97448347.f_49517164 && item != C_97448347.f_80948150 && item != C_97448347.f_05713967) {
         C_81592558 block = C_81592558.m_39854697(item);
         return block == null ? 0 : block.m_27425159();
      } else {
         return 8;
      }
   }

   public void frame(C_42232651 camera, double partialTicks) {
      LIGHTS.clear();
      if (!left && !this.sources.isEmpty() && !Shaders.active() && ArcTerrainBridge.active()) {
         for (Entry<C_42232651, DynamicLights.Source> s : this.sources.entrySet()) {
            C_42232651 e = s.getKey();
            double x = e.f_09368719 + (e.f_78826675 - e.f_09368719) * partialTicks;
            double y = e.f_93723721 + (e.f_31030949 - e.f_93723721) * partialTicks + middle(e);
            double z = e.f_84066837 + (e.f_97691941 - e.f_84066837) * partialTicks;
            LIGHTS.add(x, y, z, s.getValue().level, camera.m_84092620(x, y, z));
         }
      }

      on = LIGHTS.count() > 0;
   }

   public void send(ArcTerrain terrain, double x, double y, double z) {
      if (on) {
         LIGHTS.relative(x, y, z, this.sent);
         terrain.lights(this.sent, LIGHTS.count());
      }
   }

   public static boolean lit() {
      return on;
   }

   public static boolean reach(C_42232651 e) {
      return on && LIGHTS.reach(e.f_78826675, e.f_31030949 + middle(e), e.f_97691941);
   }

   private static double middle(C_42232651 e) {
      return e.f_80245663 * 0.6 - Game.overFeet(e);
   }

   public static int light(int light, C_42232651 e) {
      return on ? LIGHTS.raise(light, e.f_78826675, e.f_31030949 + middle(e), e.f_97691941) : light;
   }

   public static int light(int light, double x, double y, double z) {
      return on ? LIGHTS.raise(light, x, y, z) : light;
   }

   private static final class Source {
      float level;
      float wanted;
   }
}
