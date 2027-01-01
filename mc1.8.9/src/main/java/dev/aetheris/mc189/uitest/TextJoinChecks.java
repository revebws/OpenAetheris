package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.mc189.perf.gui.HudKeep;
import dev.aetheris.mc189.perf.text.TextJoin;
import java.nio.IntBuffer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_28707399;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_66561723;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_82837181;
import net.minecraft.unmapped.C_97595263;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

final class TextJoinChecks {
   private static final int SQUARE = 32;
   private static final int COUNTED = 8;
   private static final int TRIES = 4;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final HudKeepChecks packs;
   private final int[][] pictures = new int[4][];
   private final int[] size = new int[2];
   private IntBuffer buffer;
   private C_73166169 board;
   private C_30593188 objective;
   private TextJoinChecks.Before before;
   private long joined;
   private String place = "";
   private double drawn;
   private int tries;

   TextJoinChecks(UiTestController t) {
      this.t = t;
      this.packs = new HudKeepChecks(t);
   }

   void build() {
      if (!TextJoin.ON) {
         this.t.steps.add(() -> this.t.check("Joined texts: switched off", TextJoin.joined() == 0L, ""));
      } else {
         this.t.withoutMobs();
         this.t
            .steps
            .add(
               () -> {
                  this.mc.m_52715402(null);
                  HudKeep.pair(false);
                  TextJoin.test(true);
                  this.board = this.mc.f_26407825.m_63054104();
                  this.before = new TextJoinChecks.Before(
                     this.mc.f_28396371.f_03549461,
                     this.mc.f_58088711.f_33865429,
                     this.mc.f_58088711.f_16434998,
                     this.mc.f_58088711.f_50023693,
                     this.mc.f_58088711.f_32255308,
                     this.mc.f_21497584.m_04045367(),
                     this.board.m_63794212(1),
                     this.timer().f_18308006,
                     AetherisClient.core().fpsCounter.isEnabled(),
                     AetherisClient.core().pingCounter.isEnabled(),
                     this.daylight("false")
                  );
                  AetherisClient.core().fpsCounter.setEnabled(false);
                  AetherisClient.core().pingCounter.setEnabled(false);
                  this.mc.f_58088711.f_33865429 = 0;
                  this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = -90.0F;
                  this.mc.f_28235293.m_20387035().m_41669221();
                  this.fill();
                  this.t.waitTicks(40);
               }
            );
         this.t.steps.add(() -> this.timer().f_18308006 = 0.0F);
         this.compare("the game as it is", 2, () -> {});
         this.compare("another score", 2, () -> this.board.m_82461954("line 4", this.objective).m_75787907(1234));
         this.compare("another line", 2, () -> this.board.m_82461954("one more", this.objective).m_75787907(-3));
         this.compare("a line less", 2, () -> this.board.m_50820234("one more", this.objective));
         this.compare("a team's colours", 2, () -> this.board.m_65173612("uijoin1").m_09256228("§d§lNew "));
         this.compare("another title", 2, () -> this.objective.m_54775007("§b§nAnother title"));
         this.compare("more chat", 2, () -> {
            this.say("§aA green line that is so long that the chat has to break it and goes on in a second line of the same colour");
            this.say("§7grey §lbold §oslanted§r §mstruck§r §nunderlined");
         });
         this.compare("lines that fade", 2, this::fade);
         this.compare("a chat that has faded away", 1, () -> this.age(line -> 400));
         this.compare("chat again", 2, () -> {
            this.age(line -> 0);
            this.say("Here again");
         });
         this.compare("a chat full of bold letters", 2, () -> {
            for (int i = 0; i < 10; i++) {
               this.say("§l" + (char)(48 + i) + " il|.,:;'!".repeat(8));
            }
         });
         this.compare("the ten lines without bold letters", 2, () -> {
            for (int i = 0; i < 10; i++) {
               this.say((char)(48 + i) + " il|.,:;'!".repeat(9));
            }
         });
         this.compare("chat without its background", 2, () -> {
            Features.CHAT.setEnabled(true);
            Features.CHAT.background.set(false);
         });
         this.compare("chat without the shadow", 2, () -> Features.CHAT.shadow.set(false));
         this.compare("your name highlighted", 2, () -> {
            Features.CHAT.background.set(true);
            Features.CHAT.highlight.set(true);
            this.say("Hello " + this.mc.f_28396371.m_98997855());
            this.say("The line after it");
         });
         this.compare("Nick Hider", 2, () -> Features.NICK_HIDER.setEnabled(true));
         this.compare("another nick", 2, () -> Features.NICK_HIDER.nick.set("Somebody else"));
         this.compare("no nick", 2, () -> Features.NICK_HIDER.setEnabled(false));
         this.compare("sidebar with a shadow", 2, () -> {
            Features.SCOREBOARD.setEnabled(true);
            Features.SCOREBOARD.hideNumbers.set(false);
            Features.SCOREBOARD.shadow.set(true);
         });
         this.compare("sidebar without numbers", 2, () -> Features.SCOREBOARD.hideNumbers.set(true));
         this.compare("sidebar's background twice as dark", 2, () -> Features.SCOREBOARD.opacity.set(200.0));
         this.compare("sidebar without its background", 2, () -> Features.SCOREBOARD.background.set(false));
         this.compare("sidebar hidden", 1, () -> Features.SCOREBOARD.hide.set(true));
         this.compare("the modules off", 2, () -> {
            Features.SCOREBOARD.setEnabled(false);
            Features.CHAT.setEnabled(false);
         });

         for (int scale = 1; scale <= 3; scale++) {
            int s = scale;
            this.compare("GUI scale " + s, 2, () -> this.mc.f_58088711.f_16434998 = s);
         }

         this.compare("a small, narrow chat", 2, () -> {
            this.mc.f_58088711.f_16434998 = this.before.scale;
            this.mc.f_58088711.f_50023693 = 0.63F;
            this.mc.f_58088711.f_32255308 = 0.4F;
            this.mc.f_28235293.m_20387035().m_27568887();
         });
         this.compare("a larger sidebar", 2, () -> {
            Overlay.SCOREBOARD.getElement().setScale(1.5F);
            Overlay.SCOREBOARD.layoutChanged();
         });
         this.compare("letters that change all the time", 1, () -> {
            Overlay.SCOREBOARD.resetLayout();
            this.board.m_65173612("uijoin2").m_09256228("§k#");
         });
         this.compare("without them again", 2, () -> this.board.m_65173612("uijoin2").m_09256228("§e"));
         this.compare("the unicode font", 0, () -> this.mc.f_21497584.m_00844622(true));
         this.compare("the usual font", 2, () -> this.mc.f_21497584.m_00844622(this.before.unicode));
         this.compare("a resource pack with another font", 2, this.packs::addPack);
         this.compare("the resource pack taken out", 2, this.packs::removePack);
         this.t.steps.add(() -> {
            TextJoin.pair(true);
            TextJoin.test(false);
            HudKeep.pair(true);
            AetherisClient.core().fpsCounter.setEnabled(this.before.fps);
            AetherisClient.core().pingCounter.setEnabled(this.before.ping);
            this.timer().f_18308006 = this.before.speed;
            this.daylight(this.before.daylight);
            this.board.m_17466462(1, this.before.shown);
            this.board.m_03546530(this.objective);

            for (int i = 1; i <= 3; i++) {
               this.board.m_18544454(this.board.m_65173612("uijoin" + i));
            }

            Features.CHAT.resetSettings();
            Features.SCOREBOARD.resetSettings();
            Features.NICK_HIDER.resetSettings();
            this.mc.f_58088711.f_16434998 = this.before.scale;
            this.mc.f_58088711.f_50023693 = this.before.chatScale;
            this.mc.f_58088711.f_32255308 = this.before.chatWidth;
            this.mc.f_28235293.m_20387035().m_27568887();
            this.mc.f_28235293.m_20387035().m_41669221();
            this.mc.f_58088711.f_33865429 = this.before.view;
            this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = this.before.pitch;
            this.pictures[0] = this.pictures[1] = this.pictures[2] = this.pictures[3] = null;
            this.board = null;
            this.objective = null;
            this.before = null;
            this.t.waitTicks(10);
         });
         this.t.mobsAgain();
      }
   }

   private String daylight(String on) {
      C_28707399 rules = this.mc.m_37046522().f_58488472[0].m_18124683();
      String was = rules.m_05177213("doDaylightCycle");
      rules.m_96008584("doDaylightCycle", on);
      return was;
   }

   private C_82837181 timer() {
      return ((MinecraftAccessor)this.mc).aetheris$timer();
   }

   private void fill() {
      this.objective = this.board.m_33408372("uijoin", C_66561723.f_36934639);
      this.objective.m_54775007("§e§lJOINED TEXTS");
      String[] prefix = new String[]{"§a", "§e", "§c§l"};

      for (int i = 1; i <= 3; i++) {
         C_97595263 team = this.board.m_58841967("uijoin" + i);
         team.m_09256228(prefix[i - 1]);
         team.m_49148094(" §7(" + i + ")");
         this.board.m_25588812("line " + i, "uijoin" + i);
      }

      String[] lines = new String[]{
         "line 1",
         "line 2",
         "line 3",
         "line 4",
         "§eMap: §fSomewhere",
         "§nunderlined",
         "§mstruck through",
         " ",
         "wwwWWW...___|||",
         "§lbold and §oslanted",
         this.mc.f_28396371.m_98997855(),
         "é█▒ ✦ §b⭐"
      };

      for (int i = 0; i < lines.length; i++) {
         this.board.m_82461954(lines[i], this.objective).m_75787907(lines.length - i);
      }

      this.board.m_17466462(1, this.objective);

      for (int i = 0; i < 7; i++) {
         this.say("§" + (i + 1) + "[" + i + "] §r" + this.mc.f_28396371.m_98997855() + ": a line of chat, jgpqy_");
      }
   }

   private void say(String text) {
      this.mc.f_28235293.m_20387035().m_01836522(new C_69136080(text));
   }

   private void fade() {
      this.age(line -> line < 2 ? 0 : 178 + 2 * line);
   }

   private void age(TextJoinChecks.Age age) {
      List<C_46155730> lines = ((GuiNewChatAccessor)this.mc.f_28235293.m_20387035()).aetheris$drawn();
      int now = this.mc.f_28235293.m_76131799();

      for (int i = 0; i < lines.size(); i++) {
         C_46155730 line = lines.get(i);
         lines.set(i, new C_46155730(now - age.of(i), line.m_15183391(), line.m_36995598()));
      }
   }

   private void compare(String after, int groups, UiTestController.Step change) {
      int[] start = new int[1];
      this.t.steps.add(() -> {
         this.tries = 0;
         this.request(0);
         change.run();
      });
      this.receive(0);
      this.t.steps.add(() -> this.t.waitFrames(12));
      this.t.steps.add(() -> {
         this.joined = TextJoin.joined();
         start[0] = this.t.stepIndex - 1;
         this.t.waitFrames(8);
      });
      this.t.steps.add(() -> {
         this.drawn = (TextJoin.joined() - this.joined) / 8.0;
         this.request(1);
      });
      this.receive(1);
      this.t.steps.add(() -> {
         TextJoin.pair(false);
         this.t.waitFrames(2);
      });
      this.t.steps.add(() -> this.request(2));
      this.receive(2);
      this.t.steps.add(() -> this.request(3));
      this.receive(3);
      this.t
         .steps
         .add(
            () -> {
               TextJoin.pair(true);
               int moving = this.different(this.pictures[2], this.pictures[3], null);
               if (moving > this.size[0] * this.size[1] / 200 && ++this.tries < 4) {
                  this.t.stepIndex = start[0];
                  this.t.waitFrames(12);
               } else {
                  boolean[] moves = moving == 0 ? null : this.around(this.pictures[2], this.pictures[3]);
                  int next = this.different(this.pictures[0], this.pictures[2], moves);
                  String where = next == 0 ? "" : this.place;
                  int later = this.different(this.pictures[1], this.pictures[2], moves);
                  boolean count = groups == 0 ? this.drawn == 0.0 : this.drawn >= groups && this.drawn <= groups * 10 / 8.0;
                  this.t
                     .check(
                        "Joined texts: " + after,
                        next == 0 && later == 0 && count && moving <= this.size[0] * this.size[1] / 200,
                        "pixels different from string by string: next frame "
                           + next
                           + where
                           + ", later "
                           + later
                           + "; not still "
                           + moving
                           + " of "
                           + this.size[0]
                           + "x"
                           + this.size[1]
                           + "; groups joined in a frame "
                           + this.drawn
                           + " of "
                           + groups
                     );
               }
            }
         );
   }

   private void request(int at) {
      this.pictures[at] = null;
      if (ArcFrame.full()) {
         ArcFrame.requestCapture();
      }
   }

   private void receive(int at) {
      long[] until = new long[1];
      this.t.steps.add(() -> {
         until[0] = until[0] == 0L ? System.nanoTime() + 5000000000L : until[0];
         this.pictures[at] = ArcFrame.full() ? ArcFrame.takeCapture(this.size) : this.read();
         if (this.pictures[at] == null && System.nanoTime() < until[0]) {
            this.t.again();
         } else {
            until[0] = 0L;
         }
      });
   }

   private int[] read() {
      C_06196994 fb = this.mc.m_17688331();
      boolean fbo = C_16155876.m_16091954();
      this.size[0] = fbo ? fb.f_30707394 : this.mc.f_31800787;
      this.size[1] = fbo ? fb.f_78498832 : this.mc.f_74192110;
      int n = this.size[0] * this.size[1];
      if (this.buffer == null || this.buffer.capacity() < n) {
         this.buffer = BufferUtils.createIntBuffer(n);
      }

      this.buffer.clear();
      GL11.glPixelStorei(3333, 1);
      if (fbo) {
         C_37925375.m_20466433(fb.f_20238287);
         GL11.glGetTexImage(3553, 0, 32993, 33639, this.buffer);
      } else {
         GL11.glReadPixels(0, 0, this.size[0], this.size[1], 32993, 33639, this.buffer);
      }

      int[] px = new int[n];
      this.buffer.get(px);
      return px;
   }

   private int different(int[] a, int[] b, boolean[] moves) {
      if (a != null && b != null && a.length == b.length && (moves == null || moves.length == this.squares(a.length))) {
         int n = 0;
         int first = -1;
         int w = this.size[0];
         int x0 = w;
         int x1 = 0;
         int last = 0;

         for (int i = 0; i < a.length; i++) {
            if (((a[i] ^ b[i]) & 16777215) != 0 && (moves == null || !moves[this.square(i)])) {
               first = first < 0 ? i : first;
               last = i;
               x0 = Math.min(x0, i % w);
               x1 = Math.max(x1, i % w);
               n++;
            }
         }

         this.place = n == 0
            ? ""
            : String.format(" (%d,%d to %d,%d, the first %06x instead of %06x)", x0, first / w, x1, last / w, a[first] & 16777215, b[first] & 16777215);
         return n;
      } else {
         return -1;
      }
   }

   private boolean[] around(int[] a, int[] b) {
      int across = this.size[0] / 32 + 1;
      int down = this.squares(a.length) / across;
      boolean[] out = new boolean[across * down];

      for (int i = 0; i < a.length; i++) {
         if (((a[i] ^ b[i]) & 16777215) != 0) {
            int s = this.square(i);

            for (int y = Math.max(0, s / across - 1); y <= Math.min(down - 1, s / across + 1); y++) {
               for (int x = Math.max(0, s % across - 1); x <= Math.min(across - 1, s % across + 1); x++) {
                  out[y * across + x] = true;
               }
            }
         }
      }

      return out;
   }

   private int square(int pixel) {
      return pixel / this.size[0] / 32 * (this.size[0] / 32 + 1) + pixel % this.size[0] / 32;
   }

   private int squares(int pixels) {
      return (this.size[0] / 32 + 1) * (pixels / this.size[0] / 32 + 1);
   }

   private interface Age {
      int of(int var1);
   }

   private record Before(
      float pitch,
      int view,
      int scale,
      float chatScale,
      float chatWidth,
      boolean unicode,
      C_30593188 shown,
      float speed,
      boolean fps,
      boolean ping,
      String daylight
   ) {
   }
}
