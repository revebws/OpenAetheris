package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.arc.ScenePackets;
import dev.aetheris.mc189.arc.TickScene;
import dev.aetheris.mc189.perf.entity.IdleStands;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_11134548;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_15548308;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_37334942;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42699272;
import net.minecraft.unmapped.C_72583221;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class SceneStandChecks {
   private static final int ID = -7700002;
   private static final int CART = -7700003;
   private static final int TRIES = 12;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private C_32974152 stand;
   private long[] before;
   private long asleep;
   private long awake;
   private boolean drawn;
   private float yaw;
   private float pitch;
   private boolean noticed;
   private int tried;

   SceneStandChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      if (TickScene.ON && TickScene.CHECK) {
         this.t.steps.add(() -> {
            this.mc.m_52715402(null);
            this.yaw = this.mc.f_28396371.f_80130373;
            this.pitch = this.mc.f_28396371.f_03549461;
            this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
            this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 10.0F;
            this.t.waitTicks(4);
         });
         this.change("synced values", true, true, e -> {
            C_32974152 o = new C_32974152(this.mc.f_26407825);
            o.m_82885919().m_52395024(10, (byte)5);
            o.m_82885919().m_52395024(11, new C_15548308(30.0F, 20.0F, 10.0F));
            return new C_42699272(-7700002, o.m_82885919(), true);
         });
         this.change("equipment", false, true, e -> new C_21829382(-7700002, 4, new C_88708284(C_97448347.f_21812242)));
         this.change("a mount", true, false, e -> {
            C_34399650 w = this.mc.f_26407825;
            C_72583221 cart = new C_72583221(w, e.f_78826675, e.f_31030949, e.f_97691941);
            w.m_34714727(-7700003, cart);
            return new C_37334942(0, e, cart);
         });
         this.change(
            "a teleport",
            true,
            false,
            e -> new C_14614014(-7700002, coordinate(e.f_78826675 + 1.0), coordinate(e.f_31030949 + 0.5), coordinate(e.f_97691941), (byte)64, (byte)0, false)
         );
         this.change("the hurt status", true, true, e -> new C_11134548(e, (byte)2));
         this.untold();
         this.t.steps.add(() -> {
            this.clear();
            this.mc.f_28396371.f_80130373 = this.yaw;
            this.mc.f_28396371.f_03549461 = this.pitch;
         });
      }
   }

   private static int coordinate(double v) {
      return (int)Math.floor(v * 32.0);
   }

   private void change(String name, boolean wakes, boolean leaves, Function<C_32974152, C_03562565<?>> packet) {
      this.sleeping();
      this.t.steps.add(() -> {
         this.remember();
         C_03562565<?> p = packet.apply(this.stand);
         this.apply(p);
         ScenePackets.applied(p);
      });
      long[] next = new long[2];
      boolean[] today = new boolean[1];
      boolean[] ticked = new boolean[1];
      this.t.steps.add(() -> {
         long[] c = TickScene.testCounts();
         next[0] = c[0] - this.before[0];
         next[1] = c[1] - this.before[1];
         today[0] = !TickScene.testDraws(this.stand);
         ticked[0] = c[2] > this.before[2];
         this.t.waitTicks(6);
      });
      this.t
         .steps
         .add(
            () -> {
               long[] c = TickScene.testCounts();
               long full = IdleStands.testCounts()[1] - this.awake;
               this.t
                  .check(
                     "Scene: a sleeping stand is changed by " + name,
                     this.drawn
                        && this.asleep >= 3L
                        && today[0] == (leaves && !ticked[0])
                        && next[0] > 0L == !today[0]
                        && next[1] == 0L
                        && c[0] - this.before[0] > next[0]
                        && c[1] == this.before[1]
                        && full > 0L == wakes,
                     (this.drawn ? "drawn by the scene" : "NOT in the scene")
                        + ", "
                        + this.asleep
                        + " ticks left out before, "
                        + full
                        + " full after; next frame "
                        + (ticked[0] ? "after a tick, " : "")
                        + (today[0] ? "today's path draws it, " : "")
                        + next[0]
                        + " compared, "
                        + next[1]
                        + " different; with six ticks "
                        + (c[0] - this.before[0])
                        + " compared, "
                        + (c[1] - this.before[1])
                        + " different"
                  );
            }
         );
   }

   private void untold() {
      for (int i = 0; i < 12; i++) {
         this.sleeping();
         this.t.steps.add(() -> {
            this.remember();
            this.apply(new C_21829382(-7700002, 4, new C_88708284(C_97448347.f_21812242)));
         });
         this.t.steps.add(() -> {
            long[] c = TickScene.testCounts();
            if (this.drawn && c[2] == this.before[2] && c[0] > this.before[0]) {
               this.tried++;
               this.noticed = this.noticed | c[1] > this.before[1];
            }
         });
      }

      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Scene: a change nobody tells it is noticed by check mode", this.tried > 0 && this.noticed, this.tried + " frames without a tick after it"
               )
         );
   }

   private void apply(C_03562565<?> p) {
      send(p, this.mc.m_55181026());
   }

   private static <T extends C_10918870> void send(C_03562565<T> p, C_10918870 handler) {
      p.m_04853589((T)handler);
   }

   private void remember() {
      long[] c = IdleStands.testCounts();
      this.asleep = c[0];
      this.awake = c[1];
      this.drawn = TickScene.testDraws(this.stand) && this.awake == 0L;
      this.before = TickScene.testCounts();
   }

   private void sleeping() {
      this.t.steps.add(() -> {
         this.clear();
         C_34399650 w = this.mc.f_26407825;
         this.stand = new C_32974152(w);
         this.stand.m_12877971(this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949 + 0.5, this.mc.f_28396371.f_97691941 + 4.0, 180.0F, 0.0F);
         this.stand.f_50412996 = this.stand.f_28781883 = 180.0F;
         w.m_34714727(-7700002, this.stand);
         this.t.waitTicks(8);
      });
      this.t.steps.add(() -> {
         IdleStands.test(false, 0);
         this.t.waitTicks(5);
      });
   }

   private void clear() {
      C_42232651 cart = this.mc.f_26407825.m_99124674(-7700003);
      if (this.stand != null) {
         this.stand.m_41678293(null);
      }

      this.mc.f_26407825.m_89704395(-7700002);
      if (cart != null) {
         this.mc.f_26407825.m_89704395(-7700003);
      }
   }
}
