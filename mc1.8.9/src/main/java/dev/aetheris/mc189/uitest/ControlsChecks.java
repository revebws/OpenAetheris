package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.Reconnect;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.ControlsSearch;
import dev.aetheris.mc189.gui.CornerMark;
import dev.aetheris.mc189.input.InputMethod;
import dev.aetheris.mc189.mixin.GuiControlsAccessor;
import dev.aetheris.mc189.mixin.GuiKeyBindingListAccessor;
import dev.aetheris.mc189.mixin.GuiScreenAccessor;
import dev.aetheris.mc189.mixin.KeyEntryAccessor;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import net.minecraft.unmapped.C_19869088;
import net.minecraft.unmapped.C_22481487;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_67645866;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_36550219.C_66337664;
import net.minecraft.unmapped.C_90932323.C_14718929;
import org.lwjgl.input.Keyboard;

final class ControlsChecks extends PartChecks {
   private static final String REMOVED = "aetheris-self-test.png";
   private final List<Integer> keys = new ArrayList<>();
   private C_23708450[] before;

   ControlsChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_41548459);
      this.controls();
      this.manyKeys();
      this.reconnect();
      this.screenshots();
      this.restore();
   }

   private void controls() {
      this.step(() -> {
         for (C_23708450 b : this.mc.f_58088711.f_41636781) {
            this.keys.add(b.m_31350030());
            b.m_05281935(b.m_34830082());
         }

         this.mc.f_58088711.f_94470987.m_05281935(36);
         this.mc.f_58088711.f_53542110.m_05281935(36);
         Features.ZOOM.setEnabled(true);
         Features.ZOOM.key.set(this.mc.f_58088711.f_09184409.m_31350030());
         C_23708450.m_95396469();
         this.mc.m_52715402(new C_67645866(null, this.mc.f_58088711));
         this.t.waitTicks(3);
      });
      this.step(() -> this.t.shotAfter("uitest-115-controls-search.png", 3));
      this.step(() -> {
         this.click(this.search().field().f_62122459 + 10, this.search().field().f_90267608 + 8);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Controls: a click gives the search the keys", this.search().field().m_88884748() && Keyboard.areRepeatEventsEnabled(), "");
         this.type("jump");
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Controls: the search leaves one row and its heading",
                  this.rows().equals(List.of(this.mc.f_58088711.f_94470987)) && this.entries().length == 2,
                  this.rows().size() + " keys in " + this.entries().length + " rows"
               );
            this.t
               .check("Controls: the input method is there for the search", InputMethod.isOn() || !this.t.core.modules.client.inputMethodForTyping.get(), "");
            this.ctrlA();
         }
      );
      this.step(() -> {
         KeyInjector.tap(14);
         this.t.waitTicks(3);
      });
      this.press(() -> this.search().button());
      this.step(
         () -> {
            this.t
               .check(
                  "Controls: Conflicts shows the keys of the game and of the client that are used twice",
                  this.rows().size() == 3
                     && this.rows().containsAll(List.of(this.mc.f_58088711.f_94470987, this.mc.f_58088711.f_53542110, this.mc.f_58088711.f_09184409)),
                  this.names()
               );
            this.t.shotAfter("uitest-115b-controls-conflicts.png", 3);
         }
      );
      this.press(() -> this.button(201));
      this.step(
         () -> {
            this.t
               .check(
                  "Controls: a question comes before every key is reset",
                  this.mc.f_70816363 instanceof C_22481487 && this.mc.f_58088711.f_94470987.m_31350030() == 36,
                  String.valueOf(this.mc.f_70816363)
               );
            this.t.shotAfter("uitest-115c-controls-question.png", 3);
         }
      );
      this.press(() -> this.button(1));
      this.step(
         () -> this.t
            .check(
               "Controls: Cancel changes nothing, and the filter is as it was",
               this.mc.f_70816363 instanceof C_67645866 && this.mc.f_58088711.f_94470987.m_31350030() == 36 && this.rows().size() == 3,
               String.valueOf(this.mc.f_70816363)
            )
      );
      this.press(() -> this.button(201));
      this.press(() -> this.button(0));
      this.step(
         () -> {
            this.t
               .check(
                  "Controls: yes resets them",
                  this.mc.f_70816363 instanceof C_67645866 && this.mc.f_58088711.f_94470987.m_31350030() == 57,
                  String.valueOf(this.mc.f_58088711.f_94470987.m_31350030())
               );
            this.mc.m_52715402(null);
            this.t.check("Controls: a closed screen leaves no repeating keys", !Keyboard.areRepeatEventsEnabled(), "");

            for (int i = 0; i < this.keys.size(); i++) {
               this.mc.f_58088711.f_41636781[i].m_05281935(this.keys.get(i));
            }

            C_23708450.m_95396469();
            this.mc.f_58088711.m_18664673();
         }
      );
   }

   private void manyKeys() {
      this.step(() -> {
         this.before = this.mc.f_58088711.f_41636781;
         C_23708450[] all = Arrays.copyOf(this.before, this.before.length + 120);

         for (int i = this.before.length; i < all.length; i++) {
            all[i] = new C_23708450("Open the menu of mod " + (i - this.before.length + 1), 0, "key.categories.misc");
            all[i].m_05281935(36);
         }

         this.mc.f_58088711.f_41636781 = all;
      });
      this.looks(
         "Controls",
         () -> this.mc.m_52715402(new C_67645866(null, this.mc.f_58088711)),
         look -> {
            this.search().toggle(((GuiControlsAccessor)this.mc.f_70816363).aetheris$keyBindingList());
            C_14718929[] shown = this.entries();
            this.point(new int[]{this.mc.f_70816363.f_05230747 / 2 + 30, 97});
            return shown.length > 120
               && this.search().button().f_99054304 + this.search().button().m_28570376() <= this.mc.f_70816363.f_05230747
               && this.clear(this.mc.f_70816363.f_05230747 / 2 - 126, 63, 252, this.mc.f_70816363.f_07021018 - 32 - 63);
         }
      );
      this.step(() -> {
         for (int i = this.before.length; i < this.mc.f_58088711.f_41636781.length; i++) {
            this.mc.f_58088711.f_41636781[i].m_05281935(0);
         }

         this.mc.f_58088711.f_41636781 = this.before;
      });
   }

   private void reconnect() {
      this.step(() -> {
         Reconnect.connecting(new C_91543234("test", "localhost:1", false));
         this.mc.m_52715402(new C_19869088(new C_95462098(), "disconnect.lost", new C_69136080("Self-test")));
         C_85125467 again = this.button(7302);
         this.t.check("Reconnect: a button below the game's own", again != null && again.f_24716782 == this.button(0).f_24716782 + 24, "");
         this.t.shotAfter("uitest-116-reconnect.png", 2);
      });
      this.looks(
         "Reconnect",
         () -> {
            Reconnect.connecting(new C_91543234("test", "localhost:1", false));
            this.mc
               .m_52715402(
                  new C_19869088(
                     new C_95462098(),
                     "disconnect.lost",
                     new C_69136080(
                        "You are banned from this server!\n\nReason: a long one, which goes on for more than one line of the screen so that the game has to cut it\n\nFind out more: https://example.com/appeal\nSharing your number may affect others."
                     )
                  )
               );
         },
         look -> {
            C_85125467 again = this.button(7302);
            return again != null
               && again.f_24716782 + 20 <= this.mc.f_70816363.f_07021018
               && this.clear(
                  this.mc.f_70816363.f_05230747 / 2 - 90,
                  this.mc.f_70816363.f_07021018 / 2 - 20,
                  180,
                  this.button(0).f_24716782 - this.mc.f_70816363.f_07021018 / 2 + 20
               );
         }
      );
      this.step(() -> this.t.waitTicks(3));
      this.step(() -> {
         this.mc.m_52715402(new C_19869088(new C_95462098(), "disconnect.lost", new C_69136080("Self-test")));
         this.t.check("Reconnect: no button after a world of your own", this.button(7302) == null, "");
         this.mc.m_52715402(null);
      });
   }

   private boolean clear(int x, int y, int w, int h) {
      int f = new C_43718703(this.mc).m_51467571();
      return !CornerMark.over(x * f, y * f, w * f, h * f);
   }

   private File removed() {
      return new File(new File(this.mc.f_25803373, "screenshots"), "aetheris-self-test.png");
   }

   private boolean press(String file, int button) {
      int[] p = this.t.menu().screenshotPoint(file, button);
      if (p != null) {
         this.t.clickUi(p, 0);
      }

      return p != null;
   }

   private void screenshots() {
      this.step(() -> {
         BufferedImage image = new BufferedImage(160, 90, 1);
         Arrays.fill(((DataBufferInt)image.getRaster().getDataBuffer()).getData(), 4094556);

         try {
            this.removed().getParentFile().mkdirs();
            ImageIO.write(image, "png", this.removed());
         } catch (IOException var3) {
            throw new IllegalStateException(var3);
         }
      });
      this.step(() -> this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.SCREENSHOTS)));
      this.until(
         "Screenshots: the page shows the pictures of the folder",
         () -> this.t.menu().screenshotsShown() > 0,
         () -> this.t.menu().screenshotsShown() + " pictures"
      );
      this.step(() -> this.t.shotAfter("uitest-117-screenshots.png", 20));
      this.looks(
         "Screenshots", () -> this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.SCREENSHOTS)), look -> this.press("aetheris-self-test.png", 3)
      );
      this.step(() -> this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.SCREENSHOTS)));
      this.until("Screenshots: the page is open again", () -> this.t.menu().screenshotsShown() > 0, () -> "");
      this.step(() -> this.press("aetheris-self-test.png", 3));
      this.step(() -> this.t.waitTicks(3));
      this.step(() -> this.press("aetheris-self-test.png", 5));
      this.step(() -> this.t.waitTicks(3));
      this.step(
         () -> {
            this.t
               .check("Screenshots: Keep leaves the picture", this.removed().isFile() && this.t.menu().screenshotPoint("aetheris-self-test.png", 0) != null, "");
            this.press("aetheris-self-test.png", 3);
            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         this.t.check("Screenshots: Delete asks first", this.removed().isFile(), "");
         this.press("aetheris-self-test.png", 4);
      });
      this.until(
         "Screenshots: then the picture is gone from the folder and from the page",
         () -> !this.removed().exists() && this.t.menu().screenshotPoint("aetheris-self-test.png", 0) == null,
         () -> this.removed().exists() ? "still there" : "still on the page"
      );
      this.step(() -> this.t.shotAfter("uitest-117b-screenshot-deleted.png", 5));
      this.step(() -> {
         this.mc.m_52715402(null);
         this.t.waitTicks(15);
      });
   }

   private ControlsSearch search() {
      return ((ControlsSearch.Searched)this.mc.f_70816363).aetheris$search();
   }

   private C_14718929[] entries() {
      return ((GuiKeyBindingListAccessor)((GuiControlsAccessor)this.mc.f_70816363).aetheris$keyBindingList()).aetheris$entries();
   }

   private List<C_23708450> rows() {
      List<C_23708450> out = new ArrayList<>();

      for (C_14718929 e : this.entries()) {
         if (e instanceof C_66337664) {
            out.add(((KeyEntryAccessor)e).aetheris$keyBinding());
         }
      }

      return out;
   }

   private String names() {
      return this.rows().stream().map(C_23708450::m_82538581).collect(Collectors.joining(", "));
   }

   private void ctrlA() {
      this.search().field().m_20525393();
      this.search().field().m_58527884(0);
   }

   private C_85125467 button(int id) {
      for (C_85125467 b : ((GuiScreenAccessor)this.mc.f_70816363).aetheris$getButtonList()) {
         if (b.f_92999450 == id) {
            return b;
         }
      }

      return null;
   }

   private void press(Supplier<C_85125467> which) {
      this.step(() -> {
         C_85125467 b = which.get();
         if (b == null) {
            this.t.check("Controls: a button is there", false, String.valueOf(this.mc.f_70816363));
         } else {
            this.click(b.f_99054304 + b.m_28570376() / 2, b.f_24716782 + 10);
            this.t.waitTicks(4);
         }
      });
   }

   private void click(int x, int y) {
      this.point(new int[]{x, y});
      KeyInjector.leftClick();
   }
}
