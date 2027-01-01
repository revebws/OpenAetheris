package dev.aetheris.mc189.perf.text;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.features.ChatFace;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.font.LabelGlyphs;
import dev.aetheris.mc189.perf.gui.HudKeep;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_51094326;

public final class TextJoin {
   public static final boolean ON = Opt.enabled("textjoin");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.textJoinCheck");
   private static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.mixin.ChatMixin",
      "dev.aetheris.mc189.mixin.ChatPlaceMixin",
      "dev.aetheris.mc189.mixin.GuiNewChatAccessor",
      "dev.aetheris.mc189.mixin.ReplayChatMixin",
      "dev.aetheris.mc189.perf.mixin.chatmemo.GuiNewChatChatMemoMixin",
      "dev.aetheris.mc189.perf.mixin.hudkeep.GuiNewChatHudKeepMixin",
      "dev.aetheris.mc189.perf.mixin.textjoin.GuiNewChatTextJoinMixin",
      "dev.aetheris.benchpilot.mixin.GuiNewChatMixin",
      "dev.aetheris.mc189.perf.mixin.guibatch.GuiTexturedRectMixin"
   );
   private static final int WAIT = 3;
   private static final int SEEN = 26;
   private static final boolean ASKED = Boolean.getBoolean("aetheris.opt.textjoin");
   private static boolean on = true;
   private static boolean decided;
   private static boolean possible;
   private static boolean tested;
   private static long checks;
   private static long mismatches;
   private static long joined;
   private static final TextJoin.Texts CHAT = new TextJoin.Texts("chat");
   private static final TextJoin.Texts FADING = new TextJoin.Texts(null);
   private static int bright;
   private static String chatOff;
   private static boolean open;
   private static C_23014920 chatFont;
   private static int left;
   private static int top;
   private static int right;
   private static int bottom;
   private static int color;

   private TextJoin() {
   }

   public static boolean on() {
      return ON && on && (decided ? possible || tested : decide());
   }

   static boolean pays(boolean d3d, boolean integrated) {
      return d3d && !integrated;
   }

   private static boolean decide() {
      decided = true;
      possible = ASKED || pays(CompatRecorder.full() && !"vulkan".equals(ArcFrame.rendererName()), CompatRecorder.deferAvailable());
      AetherisClient.LOGGER
         .info("[textjoin] {}", possible ? "on" : "off: only with Direct3D on a graphics card of its own (-Daetheris.opt.textjoin=true turns it on)");
      return possible || tested;
   }

   public static void test(boolean use) {
      tested = use;
   }

   public static void pair(boolean want) {
      on = want;
   }

   public static long joined() {
      return joined;
   }

   static int state(C_23014920 font) {
      return font.getClass() == C_23014920.class && font instanceof LabelGlyphs.Font f ? f.aetheris$textState() : -1;
   }

   public static void chat(C_23014920 font, boolean chatOpen) {
      open = false;
      color = 0;
      if (!chatOpen && on() && !ChatFace.used() && chatKept() && state(font) >= 0) {
         chatFont = font;
         CHAT.start();
         FADING.start();
         open = true;
      }
   }

   private static boolean chatKept() {
      String why = chatOff;
      if (why == null) {
         String var1 = MixinTargets.unknown(KNOWN, C_51094326.class, C_29058632.class);
         chatOff = why = var1 == null ? "" : var1;
         if (!why.isEmpty()) {
            AetherisClient.LOGGER.info("[textjoin] the chat is drawn string by string: {}", why);
         }
      }

      return why.isEmpty();
   }

   public static boolean chatRect(int x0, int y0, int x1, int y1, int argb) {
      if (!open) {
         return false;
      } else {
         boolean keeps = argb >>> 24 >= 26 && x0 < x1 && y0 < y1;
         if (keeps && color == argb && left == x0 && right == x1 && top == y1) {
            top = y0;
            return true;
         } else {
            rect();
            if (!keeps) {
               return false;
            } else {
               left = x0;
               top = y0;
               right = x1;
               bottom = y1;
               color = argb;
               return true;
            }
         }
      }
   }

   private static void rect() {
      if (color != 0) {
         C_29058632.m_57734177(left, top, right, bottom, color);
         color = 0;
      }
   }

   public static boolean takes(C_23014920 font, String text, float x, float y, int argb, boolean shadow) {
      if (!open) {
         return false;
      } else if (font == chatFont && text != null && x == (int)x && y == (int)y) {
         if (CHAT.isEmpty()) {
            bright = argb;
         }

         (argb == bright && FADING.isEmpty() ? CHAT : FADING).add(text, (int)x, (int)y, argb, shadow);
         return true;
      } else {
         rect();
         return false;
      }
   }

   public static void chatEnd() {
      if (open) {
         open = false;
         rect();
         if (!CHAT.isEmpty()) {
            C_37925375.m_94088189();
            int state = state(chatFont);
            CHAT.draw(chatFont, state);
            if (!FADING.isEmpty()) {
               C_37925375.m_34926523();
               FADING.draw(chatFont, state);
            }

            C_37925375.m_34926523();
            C_37925375.m_72824863();
         }
      }
   }

   static {
      WorldEnd.onLeave(CHAT::drop);
   }

   static final class Texts {
      private final String name;
      private String[] text = new String[16];
      private int[] x = new int[16];
      private int[] y = new int[16];
      private int[] color = new int[16];
      private boolean[] shadow = new boolean[16];
      private int n;
      private int at;
      private boolean same;
      private C_23014920 font;
      private int state = -1;
      private int frames;
      private boolean refused;
      private boolean said;
      private LabelGlyphs.Run run;

      Texts(String name) {
         this.name = name;
      }

      void start() {
         this.at = 0;
         this.same = true;
      }

      void add(String s, int sx, int sy, int c, boolean dropShadow) {
         int i = this.at++;
         if (i == this.text.length) {
            this.text = Arrays.copyOf(this.text, i * 2);
            this.x = Arrays.copyOf(this.x, i * 2);
            this.y = Arrays.copyOf(this.y, i * 2);
            this.color = Arrays.copyOf(this.color, i * 2);
            this.shadow = Arrays.copyOf(this.shadow, i * 2);
         }

         if (i >= this.n || !this.same || this.x[i] != sx || this.y[i] != sy || this.color[i] != c || this.shadow[i] != dropShadow || !s.equals(this.text[i])) {
            this.same = false;
            this.text[i] = s;
            this.x[i] = sx;
            this.y[i] = sy;
            this.color[i] = c;
            this.shadow[i] = dropShadow;
         }
      }

      boolean isEmpty() {
         return this.at == 0;
      }

      void draw(C_23014920 f, int now) {
         if (!this.same || this.at != this.n || f != this.font || now != this.state) {
            this.drop();
            this.n = this.at;
            this.font = f;
            this.state = now;
            this.same = true;
         }

         LabelGlyphs.Font kept = (LabelGlyphs.Font)f;
         if (this.run == null && (now < 0 || this.name == null || this.refused || this.frames++ < (HudKeep.ON ? 0 : 3) || !this.record(kept))) {
            for (int i = 0; i < this.n; i++) {
               kept.aetheris$drawShown(this.text[i], this.x[i], this.y[i], this.color[i], this.shadow[i]);
            }
         } else {
            if (TextJoin.CHECK) {
               this.check(kept);
            }

            TextJoin.joined++;
            kept.aetheris$drawJoined(this.run);
         }
      }

      private boolean record(LabelGlyphs.Font f) {
         this.run = f.aetheris$joinTexts(this.text, this.x, this.y, this.color, this.shadow, this.n);
         this.refused = this.run == null;
         if (this.run != null && !this.said) {
            this.said = true;
            AetherisClient.LOGGER.info("[textjoin] {}: {} texts in {} draws", this.name, this.n, this.run.draws());
         }

         return this.run != null;
      }

      private void check(LabelGlyphs.Font f) {
         LabelGlyphs.Run fresh = f.aetheris$joinTexts(this.text, this.x, this.y, this.color, this.shadow, this.n);
         boolean equal = fresh != null && this.run.matches(fresh) && this.run.sameEnd(fresh);
         TextJoin.checks++;
         if (!equal) {
            TextJoin.mismatches++;
         }

         if (!equal && TextJoin.mismatches <= 5L || TextJoin.checks % 20000L == 0L) {
            AetherisClient.LOGGER.info("[textjoin] {} groups compared, {} different ({})", TextJoin.checks, TextJoin.mismatches, this.name);
         }
      }

      void drop() {
         if (this.run != null) {
            this.run.release();
            this.run = null;
         }

         this.frames = 0;
         this.refused = false;
      }
   }
}
