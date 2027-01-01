package dev.aetheris.mc189.uitest;

import com.mojang.authlib.GameProfile;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.HitParticles;
import dev.aetheris.module.ParticlesModule;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_66564777;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class OwnParticleChecks {
   private static final int POTION_COLOR = 7;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final HitParticles module = Features.HIT_PARTICLES;
   private int particles;
   private int spells;

   OwnParticleChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.t.steps.add(() -> {
         this.mc.m_52715402(null);
         this.particles = this.mc.f_58088711.f_02308280;
         this.mc.f_58088711.f_02308280 = 0;
         this.module.resetSettings();
         this.t.waitTicks(20);
      });
      this.t.steps.add(this::kinds);
      this.potion("off", () -> this.module.setEnabled(false));
      this.t.steps.add(() -> this.t.check("Own particles: a potion's are there at first", this.spells > 0, this.spells + " around the player"));
      this.potion("on", () -> {
         this.module.setEnabled(true);
         this.module.hideOwn.set(true);
      });
      this.t.steps.add(() -> {
         this.t.check("Own particles: and none of them when they are hidden", this.spells == 0, this.spells + " around the player");
         this.module.resetSettings();
         this.module.setEnabled(false);
         this.mc.f_58088711.f_02308280 = this.particles;
         this.t.waitTicks(5);
      });
   }

   private void kinds() {
      C_40996800 self = this.mc.f_28396371;
      C_40996800 other = new C_54810664(this.mc.f_26407825, new GameProfile(new UUID(3L, 4L), "Somebody"));
      other.m_70517412(self.f_78826675, self.f_31030949, self.f_97691941);
      this.module.setEnabled(false);
      Map<ParticlesModule.Own, Integer> game = this.thrown(self);
      this.t.check("Own particles: all of them without the module", game.values().stream().allMatch(n -> n > 0), game.toString());
      this.module.setEnabled(true);
      this.module.critical.set(5.0);
      Map<ParticlesModule.Own, Integer> more = this.thrown(self);
      this.t
         .check(
            "Own particles: the module alone hides none",
            more.values().stream().allMatch(n -> n > 0) && more.get(ParticlesModule.Own.HITS) > game.get(ParticlesModule.Own.HITS),
            more.toString()
         );
      this.module.hideOwn.set(true);
      Map<ParticlesModule.Own, Integer> own = this.thrown(self);
      this.t.check("Own particles: none, also of the added ones", own.values().stream().allMatch(n -> n == 0), own.toString());
      Map<ParticlesModule.Own, Integer> others = this.thrown(other);
      this.t.check("Own particles: another player in the same place keeps all", others.values().stream().allMatch(n -> n > 0), others.toString());
      int hearts = this.count(() -> this.mc.f_49464910.m_71848545(self, C_53395757.f_36377144));
      this.t.check("Own particles: other emitters stay", hearts > 0, hearts + " hearts");
      Map<ParticlesModule.Own, BooleanSetting> switches = Map.of(
         ParticlesModule.Own.POTIONS,
         this.module.ownPotions,
         ParticlesModule.Own.HITS,
         this.module.ownHits,
         ParticlesModule.Own.MOVEMENT,
         this.module.ownMovement,
         ParticlesModule.Own.EATING,
         this.module.ownEating
      );
      switches.forEach(
         (what, s) -> {
            s.set(false);
            Map<ParticlesModule.Own, Integer> now = this.thrown(self);
            this.t
               .check(
                  "Own particles: the switch \"" + s.getName() + "\"",
                  now.entrySet().stream().allMatch(e -> e.getValue() > 0 == (e.getKey() == what)),
                  now.toString()
               );
            s.set(true);
         }
      );
      this.module.ownFirstPerson.set(true);
      Map<ParticlesModule.Own, Integer> first = this.thrown(self);
      this.mc.f_58088711.f_33865429 = 1;
      Map<ParticlesModule.Own, Integer> third = this.thrown(self);
      this.mc.f_58088711.f_33865429 = 0;
      this.t
         .check(
            "Own particles: only in first person",
            first.values().stream().allMatch(n -> n == 0) && third.values().stream().allMatch(n -> n > 0),
            first + ", from behind " + third
         );
      this.module.resetSettings();
      this.module.setEnabled(false);
      this.mc.f_49464910.m_86295162(this.mc.f_26407825);
   }

   private Map<ParticlesModule.Own, Integer> thrown(C_40996800 p) {
      C_88708284 apple = new C_88708284(C_97448347.f_39154986);
      Map<ParticlesModule.Own, Integer> out = new EnumMap<>(ParticlesModule.Own.class);
      out.put(ParticlesModule.Own.POTIONS, this.count(() -> {
         p.m_82885919().m_52395024(7, 8171462);

         for (int i = 0; i < 60; i++) {
            call(C_74425583.class, p, "updatePotionEffects");
         }

         p.m_82885919().m_52395024(7, 0);
      }));
      out.put(ParticlesModule.Own.HITS, this.count(() -> {
         this.mc.f_49464910.m_71848545(p, C_53395757.f_80134774);
         this.mc.f_49464910.m_71848545(p, C_53395757.f_15037322);
      }));
      int splash = this.count(() -> call(C_42232651.class, p, "resetHeight"));
      int dust = this.count(() -> call(C_42232651.class, p, "createRunningParticles"));
      out.put(ParticlesModule.Own.MOVEMENT, together(splash, dust, this.bubbles(p)));
      int meal = this.count(() -> call(C_40996800.class, p, "updateItemUse", apple, 5));
      int broken = this.count(() -> p.m_27827391(apple));
      out.put(ParticlesModule.Own.EATING, together(meal, broken));
      return out;
   }

   private int bubbles(C_40996800 p) {
      C_32594356 head = new C_32594356(p.f_78826675, p.f_31030949 + p.m_75246573(), p.f_97691941);
      C_15815210 before = this.mc.f_26407825.m_77852500(head);
      boolean safe = p.f_77844715.f_26706858;
      int air = p.m_57296419();

      int var6;
      try {
         this.mc.f_26407825.m_38188749(head, C_53524147.f_21368115.m_52891069(), 0);
         p.f_77844715.f_26706858 = false;
         p.m_13230383();
         p.m_69485795(-19);
         var6 = this.count(p::m_13230383);
      } finally {
         p.m_69485795(air);
         p.f_77844715.f_26706858 = safe;
         this.mc.f_26407825.m_38188749(head, before, 0);
      }

      return var6;
   }

   private static int together(int... places) {
      int with = (int)Arrays.stream(places).filter(n -> n > 0).count();
      return with != 0 && with != places.length ? -1 : Arrays.stream(places).sum();
   }

   private int count(Runnable what) {
      int before = this.alive(fx -> true);
      what.run();
      return this.alive(fx -> true) - before;
   }

   private int alive(Predicate<C_47540058> which) {
      try {
         Field f = C_16190149.class.getDeclaredField("fxLayers");
         f.setAccessible(true);
         int n = 0;

         for (List<C_47540058>[] layer : (List[][])f.get(this.mc.f_49464910)) {
            for (List<C_47540058> list : layer) {
               n += (int)list.stream().filter(which).count();
            }
         }

         return n;
      } catch (ReflectiveOperationException var12) {
         throw new IllegalStateException(var12);
      }
   }

   private static void call(Class<?> owner, Object on, String name, Object... arguments) {
      try {
         for (Method m : owner.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == arguments.length) {
               m.setAccessible(true);
               m.invoke(on, arguments);
               return;
            }
         }

         throw new IllegalStateException(name);
      } catch (ReflectiveOperationException var8) {
         throw new IllegalStateException(var8);
      }
   }

   private void potion(String name, Runnable set) {
      this.t.steps.add(() -> {
         set.run();
         this.mc.f_49464910.m_86295162(this.mc.f_26407825);
         UUID id = this.mc.f_28396371.m_90846921();
         C_29144146 server = this.mc.m_37046522();
         server.m_78135006(() -> server.m_49852985().m_26937057(id).m_63240372(new C_30281404(8, 600, 0)));
         this.t.waitTicks(40);
      });
      this.t.steps.add(() -> {
         this.spells = this.alive(fx -> fx instanceof C_66564777);
         this.t.shotAfter("uitest-121-own-particles-" + name + ".png", 1);
      });
      this.t.steps.add(() -> {
         UUID id = this.mc.f_28396371.m_90846921();
         C_29144146 server = this.mc.m_37046522();
         server.m_78135006(() -> server.m_49852985().m_26937057(id).m_01917582());
         this.t.waitTicks(10);
      });
   }
}
