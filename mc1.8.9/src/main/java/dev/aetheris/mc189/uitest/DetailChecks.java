package dev.aetheris.mc189.uitest;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.features.ChatEntry;
import dev.aetheris.mc189.features.ChatView;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.CornerMark;
import dev.aetheris.mc189.mixin.GuiContainerAccessor;
import dev.aetheris.module.EnchantmentTexts;
import io.netty.buffer.Unpooled;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_12641355;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_70759607.C_20916865;

final class DetailChecks extends PartChecks {
   private static final int MAP = 31999;
   private static final String WIDE = "W".repeat(16);
   private String me;
   private int[] plain;
   private int maps;
   private float height;

   DetailChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_41548459);
      this.chat();
      this.longNames();
      this.tooltips();
      this.manyEnchantments();
      this.coordinates();
      this.restore();
   }

   private void chat() {
      this.step(() -> {
         this.me = this.mc.f_28396371.m_98997855();
         this.mc.f_28235293.m_20387035().m_41669221();
         Features.CHAT.setEnabled(true);
         Features.CHAT.timestamps.set(false);
         Features.CHAT.stack.set(false);
         this.say("<" + this.me + "> hello");
         this.mc.m_52715402(new C_63704535());
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Chat: no faces at first", this.entry() != null && this.entry().face == null, "");
         this.t.postShotNamed("uitest-112-chat.png");
      });
      this.step(
         () -> {
            this.plain = this.left(this.t.postShotOrRetry());
            Features.CHAT.faces.set(true);
            this.say("<Nobody_Here> hello");
            this.t.check("Chat: no face for a name that is not in the player list", this.entry() != null && this.entry().face == null, "");
            this.say("<" + this.me + "> hello");
            this.t
               .check(
                  "Chat: a face for a player, and the text without its gap",
                  this.entry().face != null && this.entry().text().equals("<" + this.me + "> hello"),
                  this.entry().text().length() + " characters"
               );
            this.t.waitTicks(3);
         }
      );
      this.step(() -> this.t.postShotNamed("uitest-112b-chat-face.png"));
      this.step(() -> {
         int[] with = this.left(this.t.postShotOrRetry());
         if (this.plain != null && with != null) {
            int n = 0;

            for (int i = 0; i < with.length; i++) {
               n += with[i] != this.plain[i] ? 1 : 0;
            }

            this.t.check("Chat: the face stands where the message begins", n > with.length / 2, n + " of " + with.length + " pixels");
            this.mc.f_28235293.m_20387035().m_41669221();
            this.mc.m_52715402(null);
         }
      });
   }

   private void longNames() {
      this.step(() -> {
         C_04635774 b = new C_04635774(Unpooled.buffer());
         b.m_54378485(C_20916865.f_17390376);
         b.m_33842999(1);
         b.m_68229041(new UUID(1L, 2L));
         b.m_67283893(WIDE);
         b.m_33842999(0);
         b.m_33842999(0);
         b.m_33842999(50);
         b.writeBoolean(false);
         C_70759607 packet = new C_70759607();

         try {
            packet.m_13296744(b);
         } catch (IOException var4) {
            throw new IllegalStateException(var4);
         }

         this.mc.m_55181026().m_67550445(packet);
         Features.CHAT.timestamps.set(true);
         Features.CHAT.stack.set(true);
      });
      this.looks("Chat faces", () -> {
         this.mc.f_28235293.m_20387035().m_41669221();
         this.say("<" + WIDE + "> a message that goes on for so long that it needs a second line at least, and with a small window a third one");
         this.say("[MVP+] " + WIDE + " [TAG]: twice");
         this.say("[MVP+] " + WIDE + " [TAG]: twice");
         this.say("A line of the game without a face");
         this.say("<" + this.me + "> hello");
         this.mc.m_52715402(new C_63704535());
      }, look -> this.entry() != null && this.entry().face != null);
      this.step(() -> {
         Features.CHAT.timestamps.set(false);
         Features.CHAT.stack.set(false);
         this.mc.f_28235293.m_20387035().m_41669221();
      });
   }

   private void manyEnchantments() {
      C_88708284 all = new C_88708284(C_97448347.f_77207181);

      for (C_24720596 e : C_24720596.f_07355587) {
         all.m_46809080(e, 10);
      }

      C_88708284 usual = new C_88708284(C_97448347.f_28179182);

      for (C_24720596 e : new C_24720596[]{C_24720596.f_88792096, C_24720596.f_40568055, C_24720596.f_56779549, C_24720596.f_37266794}) {
         usual.m_46809080(e, 4);
      }

      for (C_88708284 stack : new C_88708284[]{usual, all}) {
         this.looks(stack == all ? "Tooltip all" : "Tooltip", () -> this.hover(stack), look -> {
            if (this.mc.f_70816363 instanceof C_85589673) {
               this.point(this.slot());
            }
         }, look -> this.mc.f_70816363 instanceof C_85589673
            && (stack != all || CornerMark.shown() != Set.of("3", "4", "start", "least").contains(look.name())));
      }
   }

   private void tooltips() {
      C_88708284 book = C_97448347.f_26943714.m_94488112(new C_12641355(C_24720596.f_73649798, 5));
      C_88708284 sword = new C_88708284(C_97448347.f_77207181);
      sword.m_46809080(C_24720596.f_92040376, 2);
      C_88708284 map = new C_88708284(C_97448347.f_14930216, 1, 31999);
      this.step(
         () -> {
            Features.TOOLTIPS.setEnabled(true);
            boolean off = !this.has(book, "More damage to everything.");
            Features.TOOLTIPS.enchantments.set(EnchantmentTexts.Where.BOOKS);
            boolean books = this.has(book, "More damage to everything.") && !this.has(sword, "Sets the target on fire.");
            Features.TOOLTIPS.enchantments.set(EnchantmentTexts.Where.ALL);
            this.t
               .check(
                  "Tooltips: enchantments explained on books, or on every item",
                  off && books && this.has(sword, "Sets the target on fire."),
                  String.valueOf(sword.m_01428935(this.mc.f_28396371, false))
               );
            this.hover(sword);
         }
      );
      this.step(() -> {
         this.point(this.slot());
         this.t.shotAfter("uitest-113-tooltip-enchantments.png", 4);
      });
      this.step(
         () -> {
            Features.TOOLTIPS.maps.set(true);
            this.t
               .check(
                  "Tooltips: no room for a map that the server has not sent",
                  map.m_01428935(this.mc.f_28396371, false).size() == 1,
                  map.m_01428935(this.mc.f_28396371, false).size() + " lines"
               );
            C_88220120 data = new C_88220120("map_31999");
            Arrays.fill(data.f_92352078, (byte)114);
            this.mc.f_26407825.m_94437989(data.f_10749986, data);
            this.mc.f_19113424.m_95341307().m_20318840(data);
            this.maps = Features.TOOLTIPS.mapsDrawn();
            this.hover(map);
         }
      );
      this.step(() -> {
         this.point(this.slot());
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Tooltips: the picture of a map is drawn", Features.TOOLTIPS.mapsDrawn() > this.maps, "");
         this.t.postShotNamed("uitest-113b-tooltip-map.png");
      });
      this.step(() -> {
         BufferedImage image = this.t.postShotOrRetry();
         if (image != null) {
            int red = 0;

            for (int y = 0; y < image.getHeight(); y += 2) {
               for (int x = 0; x < image.getWidth(); x += 2) {
                  int c = image.getRGB(x, y);
                  red += (c >> 16 & 0xFF) > 140 && (c >> 8 & 0xFF) < 60 && (c & 0xFF) < 60 ? 1 : 0;
               }
            }

            this.t.check("Tooltips: and it is 128 pixels wide and high", red > 14745 && red < 18022, red + " of 16384 pixels");
         }

         this.mc.m_52715402(null);
         this.mc.f_28396371.f_29439708.f_35249023[0] = null;
      });
   }

   private void coordinates() {
      this.step(() -> {
         HudModule at = (HudModule)this.t.core.modules.get("coordinates");
         at.resetSettings();
         at.setEnabled(true);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         HudModule at = (HudModule)this.t.core.modules.get("coordinates");
         this.height = at.getElement().getHeight();
         this.<BooleanSetting>setting(at, "otherWorld").set(true);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         float now = ((HudModule)this.t.core.modules.get("coordinates")).getElement().getHeight();
         this.t.check("Coordinates: a line for the other side of a portal", now > this.height, this.height + " to " + now);
         this.t.shotAfter("uitest-114-coordinates-nether.png", 3);
      });
      this.looks("Coordinates", () -> {}, look -> true);
   }

   private void say(String text) {
      this.mc.f_28235293.m_20387035().m_01836522(new C_69136080(text));
   }

   private ChatEntry entry() {
      int f = new C_43718703(this.mc).m_51467571();
      return ((ChatView)this.mc.f_28235293.m_20387035()).aetheris$messageAt(20 * f, 35 * f);
   }

   private int[] left(BufferedImage image) {
      int f = new C_43718703(this.mc).m_51467571();
      return image == null ? null : image.getRGB(2 * f, image.getHeight() - 36 * f, 8 * f, 8 * f, null, 0, 8 * f);
   }

   private boolean has(C_88708284 stack, String text) {
      List<String> lines = stack.m_01428935(this.mc.f_28396371, false);
      return lines.stream().anyMatch(s -> s.endsWith(" " + text));
   }

   private void hover(C_88708284 stack) {
      this.mc.f_28396371.f_29439708.f_13682807 = 0;
      this.mc.f_28396371.f_29439708.f_35249023[0] = stack;
      this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
      this.t.waitTicks(3);
   }

   private int[] slot() {
      C_87711245 screen = (C_87711245)this.mc.f_70816363;
      GuiContainerAccessor at = (GuiContainerAccessor)screen;

      for (C_12356698 s : screen.f_76651046.f_84566804) {
         if (s.m_80837470(this.mc.f_28396371.f_29439708, 0)) {
            return new int[]{at.aetheris$guiLeft() + s.f_95205544 + 8, at.aetheris$guiTop() + s.f_40293340 + 8};
         }
      }

      throw new IllegalStateException("no slot");
   }
}
