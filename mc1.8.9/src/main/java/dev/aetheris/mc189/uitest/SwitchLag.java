package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.input.HotbarKeys;
import dev.aetheris.mc189.input.WaitingInput;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.lwjgl.opengl.Display;

final class SwitchLag {
   private static final int SETTLE_MS = 230;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final Random random = new Random(7L);
   private final long[] ends = new long[65536];
   private int frames;
   private volatile long sent;
   private volatile boolean received;
   private volatile Runnable next;
   private Thread sender;
   private volatile boolean moving;
   private final AtomicInteger moves = new AtomicInteger();
   private int misses;
   private final List<double[]> open = new ArrayList<>();
   private int kinds;

   SwitchLag(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.t
         .steps
         .add(
            () -> {
               this.mc.f_58088711.f_35709851 = 260;
               this.mc.f_58088711.f_70387569 = false;
               Display.setVSyncEnabled(false);
               C_29144146 server = this.mc.m_37046522();
               server.m_78135006(
                  () -> {
                     C_49202226 p = server.m_49852985().m_26937057(this.mc.f_28396371.m_90846921());
                     p.m_51816941(C_36868821.f_41548459);
                     server.m_92698909(C_57526564.f_55214254);
                     C_88708284[] hotbar = new C_88708284[]{
                        new C_88708284(C_97448347.f_77207181),
                        new C_88708284(C_97448347.f_09748618),
                        new C_88708284(C_53524147.f_06064716, 64, 14),
                        new C_88708284(C_97448347.f_75193511, 8, 1),
                        new C_88708284(C_97448347.f_52156681),
                        new C_88708284(C_97448347.f_31382395, 1, 16421),
                        new C_88708284(C_97448347.f_77023302, 16),
                        new C_88708284(C_97448347.f_05572024),
                        new C_88708284(C_53524147.f_00206270, 3)
                     };
                     System.arraycopy(hotbar, 0, p.f_29439708.f_35249023, 0, 9);
                     p.f_29439708.f_35249023[9] = new C_88708284(C_97448347.f_14704983);
                  }
               );
               this.sender = new Thread(this::send, "switchlag-input");
               this.sender.setDaemon(true);
               this.sender.start();
               this.t.waitMillis(Long.getLong("aetheris.switchlag.settle", 20000L));
            }
         );
      this.measure("number key, first time for each item", 9, ix -> this.slot((ix + 1) % 9));
      this.measure("number key", 45, ix -> this.slot(this.other()));
      this.measure("wheel", 30, ix -> this.wheel(this.random.nextBoolean() ? 1 : -1));
      this.measure("a higher key, then a lower one", 40, ix -> this.quick(false));
      this.measure("a key, another one, the first again", 40, ix -> this.quick(true));
      this.t.steps.add(this::moveQuickly);
      this.measure("wheel while the mouse moves quickly", 30, ix -> this.wheel(this.random.nextBoolean() ? 1 : -1));
      this.t.steps.add(() -> {
         this.moving = false;
         this.t.waitMillis(500L);
      });

      for (int round = 0; round < 2; round++) {
         boolean first = round == 0;
         int n = first ? 1 : 20;
         String when = first ? ", first time" : "";

         for (int i = 0; i < n; i++) {
            String all = i == n - 1 ? when : null;
            this.measure(all == null ? null : "inventory opens" + all, 1, k -> this.key(18, () -> this.mc.f_70816363 instanceof C_85589673));
            this.measure(all == null ? null : "number key over a slot" + all, 1, k -> this.swap());
            this.measure(all == null ? null : "inventory closes" + all, 1, k -> this.key(18, () -> this.mc.f_70816363 == null));
         }
      }

      this.t.steps.add(() -> this.next = () -> this.sender = null);
   }

   private int other() {
      int now = this.mc.f_28396371.f_29439708.f_13682807;
      return (now + 1 + this.random.nextInt(8)) % 9;
   }

   private SwitchLag.Action slot(int slot) {
      return new SwitchLag.Action(() -> KeyInjector.tap(2 + slot), () -> HotbarKeys.drawn == slot);
   }

   private SwitchLag.Action wheel(int notches) {
      int want = Math.floorMod(this.mc.f_28396371.f_29439708.f_13682807 - notches, 9);
      return new SwitchLag.Action(() -> KeyInjector.wheel(notches), () -> HotbarKeys.drawn == want);
   }

   private SwitchLag.Action quick(boolean back) {
      int picked;
      do {
         picked = this.random.nextInt(8);
      } while (picked == this.mc.f_28396371.f_29439708.f_13682807);

      int low = picked;

      int high = low + 1 + this.random.nextInt(8 - low);
      return new SwitchLag.Action(() -> {
         if (back) {
            KeyInjector.tap(2 + low);
            pause(12);
         }

         KeyInjector.tap(2 + high);
         pause(12);
         this.sent = System.nanoTime();
         KeyInjector.tap(2 + low);
      }, () -> HotbarKeys.drawn == low && (WaitingInput.ON || this.mc.f_28396371.f_29439708.f_13682807 == low), 800L);
   }

   private void moveQuickly() {
      this.moving = true;
      int x = Display.getWidth() / 2;
      int y = Display.getHeight() / 2;
      long from = System.nanoTime();

      for (int i = 0; i < 4; i++) {
         int side = i;
         Thread mouse = new Thread(() -> {
            for (int n = side; this.moving; n++) {
               KeyInjector.mouseMove(x + (n & 1) * 3, y);
               this.moves.incrementAndGet();
               pause(1);
            }

            if (side == 0) {
               AetherisClient.LOGGER.info("[switchlag] {} cursor messages per second", Math.round(this.moves.get() * 1.0E9 / (System.nanoTime() - from)));
            }
         }, "switchlag-mouse");
         mouse.setDaemon(true);
         mouse.start();
      }

      this.t.waitMillis(1000L);
   }

   private SwitchLag.Action key(int key, BooleanSupplier shown) {
      return new SwitchLag.Action(() -> KeyInjector.tap(key), shown);
   }

   private SwitchLag.Action swap() {
      C_98888256 before = this.item(9);
      C_12356698 s = this.mc.f_28396371.f_67740326.m_89372629(9);
      C_43718703 gui = new C_43718703(this.mc);
      int f = gui.m_51467571();
      int x = ((gui.m_39119333() - 176) / 2 + s.f_95205544 + 8) * f;
      int y = ((gui.m_16103615() - 166) / 2 + s.f_40293340 + 8) * f;
      int k = this.random.nextInt(9);
      return new SwitchLag.Action(() -> {
         KeyInjector.mouseMove(x, y);
         pause(60);
         this.sent = System.nanoTime();
         KeyInjector.tap(2 + k);
      }, () -> this.item(9) != before);
   }

   private C_98888256 item(int slot) {
      C_88708284 s = this.mc.f_28396371.f_29439708.f_35249023[slot];
      return s == null ? null : s.m_23235460();
   }

   private void send() {
      while (this.sender != null) {
         Runnable r = this.next;
         if (r == null) {
            pause(1);
         } else {
            this.next = null;
            pause(20 + this.random.nextInt(100));
            this.sent = System.nanoTime();
            r.run();
            this.received = true;
         }
      }
   }

   private static void pause(int ms) {
      try {
         Thread.sleep(ms);
      } catch (InterruptedException var2) {
         Thread.currentThread().interrupt();
      }
   }

   private void measure(String name, int n, SwitchLag.Actions actions) {
      int kind = this.kinds++ % 3;

      for (int i = 0; i < n; i++) {
         int index = i;
         SwitchLag.Action[] a = new SwitchLag.Action[1];
         long[] at = new long[2];
         int[] first = new int[1];
         this.t.steps.add(() -> {
            a[0] = actions.at(index);
            this.received = false;
            this.sent = 0L;
            first[0] = this.frames;
            at[1] = System.nanoTime();
            this.next = a[0].send;
         });
         this.t.steps.add(() -> {
            long now = System.nanoTime();
            this.ends[this.frames++ & this.ends.length - 1] = now;
            if (this.sent != 0L) {
               at[0] = !a[0].shown.getAsBoolean() ? 0L : (at[0] == 0L ? now : at[0]);
            }

            boolean late = now - at[1] > a[0].limitMs * 1000000L;
            if (late || at[0] != 0L && this.received && now - at[0] >= 230000000L) {
               if (late) {
                  this.misses++;
               } else {
                  double most = 0.0;
                  double[] dts = new double[Math.min(this.frames - first[0], this.ends.length) - 1];

                  for (int k = 0; k < dts.length; k++) {
                     int f = this.frames - dts.length + k;
                     dts[k] = (this.ends[f & this.ends.length - 1] - this.ends[f - 1 & this.ends.length - 1]) / 1000000.0;
                     if (this.ends[f & this.ends.length - 1] >= this.sent) {
                        most = Math.max(most, dts[k]);
                     }
                  }

                  Arrays.sort(dts);
                  this.open.add(new double[]{kind, Math.max(0L, at[0] - this.sent) / 1000000.0, most, dts[dts.length / 2]});
               }
            } else {
               this.t.again();
            }
         });
      }

      if (name != null) {
         boolean three = name.startsWith("inventory") || name.contains("over a slot");
         this.t.steps.add(() -> this.report(name, three ? kind : -1));
      }
   }

   private void report(String name, int kind) {
      List<double[]> mine = new ArrayList<>();

      for (double[] v : this.open) {
         if (kind < 0 || v[0] == kind) {
            mine.add(v);
         }
      }

      this.open.removeAll(mine);
      this.t
         .check("switchlag: " + name + " was seen", !mine.isEmpty() && this.misses == 0 || !WaitingInput.ON, mine.size() + " seen, " + this.misses + " missed");
      AetherisClient.LOGGER.info("[switchlag] {}: {} done, {} not done", name, mine.size(), this.misses);
      this.misses = 0;
      if (!mine.isEmpty()) {
         AetherisClient.LOGGER
            .info(
               String.format(
                  Locale.ROOT,
                  "[switchlag] %-40s n %2d | shown after ms: mean %5.1f median %5.1f p90 %5.1f max %5.1f | longest frame ms: median %5.2f p90 %5.2f max %5.2f | usual frame %.2f",
                  name,
                  mine.size(),
                  mean(mine, 1),
                  rank(mine, 1, 0.5),
                  rank(mine, 1, 0.9),
                  rank(mine, 1, 1.0),
                  rank(mine, 2, 0.5),
                  rank(mine, 2, 0.9),
                  rank(mine, 2, 1.0),
                  rank(mine, 3, 0.5)
               )
            );
      }
   }

   private static double mean(List<double[]> v, int i) {
      return v.stream().mapToDouble(d -> d[i]).average().orElse(0.0);
   }

   private static double rank(List<double[]> v, int i, double q) {
      double[] s = v.stream().mapToDouble(d -> d[i]).sorted().toArray();
      return s[(int)Math.min((double)(s.length - 1), Math.floor(q * s.length))];
   }

   private record Action(Runnable send, BooleanSupplier shown, long limitMs) {
      Action(Runnable send, BooleanSupplier shown) {
         this(send, shown, 3000L);
      }
   }

   private interface Actions {
      SwitchLag.Action at(int var1);
   }
}
