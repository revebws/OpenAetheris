package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.AetherisScreen;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_22967193;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;

final class Situations {
   static final boolean ON = Boolean.getBoolean("aetheris.diag.situations");
   private static final long BEFORE = Long.getLong("aetheris.diag.situations.after", 40L) * 1000000000L;
   private static final long SETTLES = 2000000000L;
   private static final long LASTS = Long.getLong("aetheris.diag.situations.each", 8L) * 1000000000L;
   private static final List<String> ONLY = List.of(System.getProperty("aetheris.diag.situations.only", "").split(","));
   private static final Runnable NOTHING = () -> {};
   private final Minecraft mc = Minecraft.m_20213497();
   private final Random random = new Random(20261228L);
   private final List<Situations.Situation> all = new ArrayList<>();
   private final Deque<C_32594356> placed = new ArrayDeque<>();
   private final List<C_06774341> dropped = new ArrayList<>();
   private BufferedWriter out;
   private long first;
   private long began;
   private int at = -1;
   private int lastTick;
   private int ticks;
   private long firstFrame = -1L;
   private float yaw;
   private float pitch;
   private C_88708284 held;
   private boolean over;

   Situations() {
      this.still();
      this.add("turning", NOTHING, () -> TurnPairs.look(this.mc, System.nanoTime(), false), NOTHING, this::faceFront);
      this.add("walking", NOTHING, () -> TurnPairs.look(this.mc, System.nanoTime(), true), NOTHING, this::stand);
      this.add("spinning", NOTHING, () -> this.face(this.yaw + (float)((System.nanoTime() - this.began) * 3.6E-7), this.pitch), NOTHING, this::faceFront);
      this.add("sky", NOTHING, () -> this.face(this.yaw, -90.0F), NOTHING, this::faceFront);
      this.add("ground", NOTHING, () -> this.face(this.yaw, 90.0F), NOTHING, this::faceFront);
      this.still();
      this.add("tablist", NOTHING, () -> this.press(this.mc.f_58088711.f_34423269, true), NOTHING, () -> this.press(this.mc.f_58088711.f_34423269, false));
      this.add("chat", () -> this.mc.m_52715402(new C_63704535()), NOTHING, NOTHING, this::close);
      this.add("inventory", () -> this.mc.m_52715402(new C_85589673(this.mc.f_28396371)), NOTHING, NOTHING, this::close);
      this.add("chest", () -> this.mc.m_52715402(new C_80147496(this.mc.f_28396371.f_29439708, this.shop())), NOTHING, NOTHING, this::close);
      this.add("pausemenu", () -> this.mc.m_52715402(new C_55401126()), NOTHING, NOTHING, this::close);
      this.add("clientmenu", () -> this.mc.m_52715402(new AetherisScreen(null)), NOTHING, NOTHING, this::close);
      this.still();
      this.add("f3", () -> this.mc.f_58088711.f_63869242 = true, NOTHING, NOTHING, () -> this.mc.f_58088711.f_63869242 = false);
      this.add("hitboxes", () -> this.mc.m_64046137().m_72442377(true), NOTHING, NOTHING, () -> this.mc.m_64046137().m_72442377(false));
      this.add("thirdperson", () -> this.mc.f_58088711.f_33865429 = 1, NOTHING, NOTHING, () -> this.mc.f_58088711.f_33865429 = 0);
      this.add("sword", () -> this.hold(this.glint(C_97448347.f_77207181)), NOTHING, NOTHING, this::holdOld);
      this.add("swinging", () -> this.hold(this.glint(C_97448347.f_77207181)), NOTHING, () -> {
         if (this.ticks % 6 == 0) {
            this.mc.f_28396371.m_68509015();
         }
      }, this::holdOld);
      this.still();
      this.add("building", NOTHING, NOTHING, this::build, this::unbuild);
      this.add("drops", this::drop, NOTHING, NOTHING, this::collect);
      this.add("particles", NOTHING, NOTHING, this::sparks, NOTHING);
      this.add("rain", () -> this.mc.f_26407825.m_04000603(1.0F), () -> this.mc.f_26407825.m_04000603(1.0F), NOTHING, () -> this.mc.f_26407825.m_04000603(0.0F));
      this.still();
      this.add("running", NOTHING, () -> {
         this.press(this.mc.f_58088711.f_15607202, true);
         this.press(this.mc.f_58088711.f_50204069, true);
         this.press(this.mc.f_58088711.f_94470987, true);
      }, NOTHING, this::stand);
      this.still();
      if (!ONLY.get(0).isEmpty()) {
         this.all.removeIf(s -> !ONLY.contains(s.name));
      }
   }

   private void still() {
      this.add("still", NOTHING, NOTHING, NOTHING, NOTHING);
   }

   private void add(String name, Runnable begin, Runnable frame, Runnable tick, Runnable end) {
      this.all.add(new Situations.Situation(name, begin, frame, tick, end));
   }

   void frame(long now, long frames) {
      C_57778754 p = this.mc.f_28396371;
      if (!this.over && p != null && this.mc.f_26407825 != null && TurnPairs.loopback(this.mc)) {
         if (this.first == 0L) {
            this.first = now;
         }

         if (this.at < 0) {
            if (now - this.first >= BEFORE && this.mc.f_70816363 == null) {
               this.yaw = p.f_80130373;
               this.pitch = p.f_03549461;
               this.next(now);
            }
         } else {
            Situations.Situation s = this.all.get(this.at);
            if (this.firstFrame < 0L && now - this.began >= 2000000000L) {
               this.firstFrame = frames;
            }

            if (now - this.began >= 2000000000L + LASTS) {
               this.write(
                  s.name + "," + this.firstFrame + "," + frames + "," + (System.currentTimeMillis() - LASTS / 1000000L) + "," + System.currentTimeMillis()
               );
               s.end.run();
               this.next(now);
            } else {
               s.frame.run();
               if (p.f_41909716 != this.lastTick) {
                  this.lastTick = p.f_41909716;
                  this.ticks++;
                  s.tick.run();
               }
            }
         }
      }
   }

   private void next(long now) {
      this.began = now;
      this.firstFrame = -1L;
      if (++this.at >= this.all.size()) {
         this.over = true;
         this.write("end,0,0,0,0");
         AetherisClient.LOGGER.info("[situations] done");
      } else {
         this.all.get(this.at).begin.run();
      }
   }

   private void write(String line) {
      try {
         if (this.out == null) {
            this.out = Files.newBufferedWriter(Paths.get(System.getProperty("aetheris.fpslog").trim() + ".situations.csv"), StandardCharsets.UTF_8);
            this.out.write("name,first_frame,last_frame,from_ms,to_ms\n");
         }

         this.out.write(line + "\n");
         this.out.flush();
      } catch (IOException var3) {
         this.over = true;
         AetherisClient.LOGGER.error("[situations] cannot write", var3);
      }
   }

   private void face(float yaw, float pitch) {
      C_57778754 p = this.mc.f_28396371;
      p.f_74900774 = p.f_80130373 = yaw;
      p.f_45219594 = p.f_03549461 = pitch;
   }

   private void faceFront() {
      this.face(this.yaw, this.pitch);
   }

   private void stand() {
      for (C_23708450 k : new C_23708450[]{
         this.mc.f_58088711.f_20678369,
         this.mc.f_58088711.f_25268871,
         this.mc.f_58088711.f_15607202,
         this.mc.f_58088711.f_50204069,
         this.mc.f_58088711.f_94470987
      }) {
         this.press(k, false);
      }

      this.mc.f_28396371.m_48388745(false);
      this.faceFront();
   }

   private void press(C_23708450 key, boolean down) {
      C_23708450.m_57566831(key.m_31350030(), down);
   }

   private void close() {
      this.mc.m_52715402(null);
   }

   private C_88708284 glint(C_98888256 item) {
      C_88708284 stack = new C_88708284(item);
      stack.m_46809080(C_24720596.f_73649798, 1);
      return stack;
   }

   private void hold(C_88708284 stack) {
      this.held = this.mc.f_28396371.f_29439708.m_27760697();
      this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = stack;
   }

   private void holdOld() {
      this.mc.f_28396371.f_29439708.f_35249023[this.mc.f_28396371.f_29439708.f_13682807] = this.held;
      this.held = null;
   }

   private C_22967193 shop() {
      C_22967193 shop = new C_22967193("Shop", false, 54);
      C_98888256[] items = new C_98888256[]{
         C_97448347.f_77207181,
         C_97448347.f_75193511,
         C_97448347.f_33874951,
         C_97448347.f_77023302,
         C_98888256.m_11873116(C_53524147.f_06064716),
         C_97448347.f_31382395,
         C_97448347.f_58688586,
         C_98888256.m_11873116(C_53524147.f_21795054),
         C_97448347.f_27794265,
         C_98888256.m_11873116(C_53524147.f_17954586),
         C_97448347.f_09748618,
         C_97448347.f_46810376
      };

      for (int i = 0; i < 54; i++) {
         C_98888256 item = items[i % items.length];
         shop.m_33431716(i, item != C_97448347.f_77207181 && item != C_97448347.f_09748618 ? new C_88708284(item, 1 + i % 16) : this.glint(item));
      }

      return shop;
   }

   private C_32594356 ground(double from, double to, double aside) {
      double d = from + this.random.nextDouble() * (to - from);
      double side = (this.random.nextDouble() * 2.0 - 1.0) * aside;
      double a = Math.toRadians(this.yaw);
      C_57778754 p = this.mc.f_28396371;
      return this.mc
         .f_26407825
         .m_45270422(new C_32594356(p.f_78826675 - Math.sin(a) * d + Math.cos(a) * side, 0.0, p.f_97691941 + Math.cos(a) * d + Math.sin(a) * side));
   }

   private void build() {
      C_34399650 world = this.mc.f_26407825;
      C_32594356 pos = this.ground(6.0, 24.0, 8.0);
      if (world.m_64558657(pos)) {
         world.m_19433688(pos, C_53524147.f_06064716.m_28027445(this.random.nextInt(16)));
         this.placed.add(pos);
      }

      if (this.placed.size() > 40) {
         world.m_31139476(this.placed.remove());
      }
   }

   private void unbuild() {
      while (!this.placed.isEmpty()) {
         this.mc.f_26407825.m_31139476(this.placed.remove());
      }
   }

   private void drop() {
      C_98888256[] items = new C_98888256[]{C_97448347.f_80605201, C_97448347.f_38743102, C_97448347.f_74174800, C_97448347.f_23360342};

      for (int i = 0; i < 64; i++) {
         C_32594356 pos = this.ground(4.0, 9.0, 3.0);
         C_06774341 e = new C_06774341(
            this.mc.f_26407825,
            pos.m_32364273() + this.random.nextDouble(),
            pos.m_62825721() + 0.1,
            pos.m_23514936() + this.random.nextDouble(),
            new C_88708284(items[i % 4], 1 + i % 48)
         );
         e.f_24826402 = e.f_35148123 = e.f_21201587 = 0.0;
         this.mc.f_26407825.m_34714727(-200000 - i, e);
         this.dropped.add(e);
      }
   }

   private void collect() {
      for (int i = 0; i < this.dropped.size(); i++) {
         this.mc.f_26407825.m_89704395(-200000 - i);
      }

      this.dropped.clear();
   }

   private void sparks() {
      for (int i = 0; i < 40; i++) {
         C_32594356 pos = this.ground(3.0, 9.0, 4.0);
         C_53395757 type = i % 4 == 0
            ? C_53395757.f_55047580
            : (i % 4 == 1 ? C_53395757.f_80134774 : (i % 4 == 2 ? C_53395757.f_08297449 : C_53395757.f_48004966));
         this.mc
            .f_26407825
            .m_35448615(
               type,
               pos.m_32364273() + this.random.nextDouble(),
               pos.m_62825721() + this.random.nextDouble() * 2.0,
               pos.m_23514936() + this.random.nextDouble(),
               0.0,
               0.05,
               0.0,
               new int[0]
            );
      }
   }

   private record Situation(String name, Runnable begin, Runnable frame, Runnable tick, Runnable end) {
   }
}
