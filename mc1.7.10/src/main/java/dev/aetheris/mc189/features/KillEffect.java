package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.replay.ReplayClock;
import dev.aetheris.module.KillLines;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_74216765;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.util.EnumParticleTypes;

public final class KillEffect extends Module {
   private static final long DEATH = 3000L;
   private static final long LINE = 10000L;
   public final EnumSetting<KillEffect.Effect> effect = this.add(new EnumSetting<>("effect", "Effect", KillEffect.Effect.LIGHTNING));
   public final SliderSetting volume = this.add(new SliderSetting("volume", "Volume", 40.0, 0.0, 100.0, 5.0).suffix("%")).describe("0% is without a sound.");
   public final BooleanSetting playersOnly = this.add(new BooleanSetting("playersOnly", "Only players", true));
   private final Map<Integer, KillEffect.Target> targets = new LinkedHashMap<>();
   private final Random random = new Random();
   private int shown;

   public KillEffect() {
      super("killeffect", "Kill Effect", "Lightning, flames and more where a player dies whom you have hit. Only you see it.", Category.VISUAL, false);
   }

   @Override
   protected void onDisable() {
      this.targets.clear();
   }

   void attacked(C_42232651 entity) {
      if (this.isEnabled() && entity instanceof C_74425583 && (!this.playersOnly.get() || entity instanceof C_40996800)) {
         KillEffect.Target t = this.targets.get(entity.m_27036738());
         if (t == null || t.entity != entity) {
            t = new KillEffect.Target(entity);
            this.targets.put(entity.m_27036738(), t);
         }

         t.hit = ReplayClock.millis();
         t.see();
      }
   }

   void tick(Minecraft mc) {
      if (!this.targets.isEmpty()) {
         long now = ReplayClock.millis();

         for (KillEffect.Target t : this.targets.values().toArray(new KillEffect.Target[0])) {
            if (now < t.hit || now - t.hit > 10000L || t.entity.f_94306729 != mc.f_26407825) {
               this.targets.remove(t.entity.m_27036738());
            } else if (!t.entity.f_42219270) {
               t.see();
               if (((C_74425583)t.entity).m_09697920() <= 0.0F) {
                  this.targets.remove(t.entity.m_27036738());
                  if (now - t.hit <= 3000L) {
                     this.play(mc, t.x, t.y, t.z);
                  }
               }
            }
         }
      }
   }

   public void line(Minecraft mc, String text) {
      if (!this.targets.isEmpty() && mc.f_28396371 != null) {
         for (KillEffect.Target t : this.targets.values()) {
            if (KillLines.tells(text, t.name, mc.f_28396371.m_98997855())) {
               this.targets.remove(t.entity.m_27036738());
               this.play(mc, t.x, t.y, t.z);
               return;
            }
         }
      }
   }

   public void play(Minecraft mc, double x, double y, double z) {
      C_34399650 w = mc.f_26407825;
      if (w != null) {
         this.shown++;
         switch ((KillEffect.Effect)this.effect.get()) {
            case LIGHTNING:
               w.m_06673757(new KillEffect.Bolt(w, x, y, z));
               break;
            case FLAMES:
               this.burst(w, EnumParticleTypes.FLAME, 40, 0.08, x, y, z);
               break;
            case HEARTS:
               this.burst(w, EnumParticleTypes.HEART, 14, 0.02, x, y, z);
               break;
            case BLOOD:
               this.burst(w, EnumParticleTypes.BLOCK_CRACK, 60, 0.12, x, y, z, Game.stateId(C_53524147.f_50460163.getDefaultState()));
               break;
            case EXPLOSION:
               w.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, x, y + 1.0, z, 1.0, 0.0, 0.0, new int[0]);
               break;
            case FIREWORK:
               this.burst(w, EnumParticleTypes.FIREWORKS_SPARK, 50, 0.18, x, y, z);
         }

         if (this.volume.getInt() > 0) {
            w.m_70598418(x, y, z, this.effect.get().sound, this.volume.getFloat() / 100.0F, 0.9F + this.random.nextFloat() * 0.2F, false);
         }
      }
   }

   private void burst(C_34399650 w, EnumParticleTypes type, int count, double speed, double x, double y, double z, int... with) {
      for (int i = 0; i < count; i++) {
         w.spawnParticle(
            type,
            x + (this.random.nextDouble() - 0.5) * 0.8,
            y + this.random.nextDouble() * 1.8,
            z + (this.random.nextDouble() - 0.5) * 0.8,
            this.random.nextGaussian() * speed,
            this.random.nextGaussian() * speed + speed / 2.0,
            this.random.nextGaussian() * speed,
            with
         );
      }
   }

   public int shown() {
      return this.shown;
   }

   private static final class Bolt extends C_74216765 {
      private int age;

      Bolt(C_64041439 world, double x, double y, double z) {
         super(world, x, y, z);
      }

      @Override
      public void m_24884718() {
         if (++this.age > 8) {
            this.m_96197347();
         } else if (this.age % 3 == 0) {
            this.f_56366655 = this.f_08409563.nextLong();
         }
      }
   }

   public static enum Effect {
      LIGHTNING("Lightning", "ambient.weather.thunder"),
      FLAMES("Flames", "mob.ghast.fireball"),
      HEARTS("Hearts", "random.orb"),
      BLOOD("Blood", "dig.stone"),
      EXPLOSION("Explosion", "random.explode"),
      FIREWORK("Firework", "fireworks.blast");

      private final String label;
      final String sound;

      private Effect(String label, String sound) {
         this.label = label;
         this.sound = sound;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static final class Target {
      final C_42232651 entity;
      final String name;
      long hit;
      double x;
      double y;
      double z;

      Target(C_42232651 entity) {
         this.entity = entity;
         this.name = entity instanceof C_40996800 ? entity.m_98997855() : "";
      }

      void see() {
         this.x = this.entity.f_78826675;
         this.y = this.entity.f_31030949;
         this.z = this.entity.f_97691941;
      }
   }
}
