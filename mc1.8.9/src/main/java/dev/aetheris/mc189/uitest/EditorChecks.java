package dev.aetheris.mc189.uitest;

import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudFaults;
import dev.aetheris.hud.HudItem;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.gui.HudEditorScreen;
import dev.aetheris.mc189.gui.TitleScreen;
import dev.aetheris.mc189.gui.Widgets;
import dev.aetheris.mc189.hud.Overlay;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

final class EditorChecks {
   private static final int RESET_ALL = 1;
   private static final int LIST = 3;
   private static final int LOCK = 4;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private HudEditorScreen editor;
   private HudModule fps;
   private HudModule cps;
   private HudModule clock;
   private int guiScale;
   private final float[] was = new float[6];

   EditorChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.prepare();
      this.list();
      this.severalAtOnce();
      this.heldArrow();
      this.gapsAndSizes();
      this.together();
      this.locked();
      this.closed();
      this.inTheMenu();
      this.resetArrows();
      this.search();
      this.heldBackspace();
      this.restore();
      this.onTheTitle();
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   private void prepare() {
      this.step(() -> {
         this.fps = (HudModule)this.t.core.modules.get("fps");
         this.cps = (HudModule)this.t.core.modules.get("cps");
         this.clock = (HudModule)this.t.core.modules.get("clock");
         this.guiScale = this.mc.f_58088711.f_16434998;
         this.mc.f_58088711.f_16434998 = 2;
         this.t.core.modules.overlay.reset();

         for (HudModule m : this.t.core.modules.getHudModules()) {
            m.resetSettings();
            m.setEnabled(m == this.fps);
         }

         this.t.core.modules.client.hudSnapping.set(true);
         this.editor = new HudEditorScreen(null);
         this.mc.m_52715402(this.editor);
         this.t.waitTicks(4);
      });
      this.step(() -> this.t.check("HUD editor: held keys repeat while it is open", Keyboard.areRepeatEventsEnabled(), ""));
   }

   private float left(HudItem m) {
      return m.getElement().left(this.editor.getHudWidth());
   }

   private float top(HudItem m) {
      return m.getElement().top(this.editor.getHudHeight());
   }

   private void put(HudModule m, float left, float top) {
      m.getElement().placeAt(left, top, this.editor.getHudWidth(), this.editor.getHudHeight());
      m.layoutChanged();
   }

   private void remember(HudItem a, HudItem b, HudItem c) {
      HudItem[] all = new HudItem[]{a, b, c};

      for (int i = 0; i < all.length; i++) {
         this.was[i * 2] = this.left(all[i]);
         this.was[i * 2 + 1] = this.top(all[i]);
      }
   }

   private boolean moved(int i, HudItem m, float dx, float dy) {
      float near = dx == 0.0F && dy == 0.0F ? 0.02F : 0.3F;
      return Math.abs(this.left(m) - this.was[i * 2] - dx) < near && Math.abs(this.top(m) - this.was[i * 2 + 1] - dy) < near;
   }

   private String places() {
      StringBuilder s = new StringBuilder();

      for (HudModule m : new HudModule[]{this.fps, this.cps, this.clock}) {
         s.append(String.format(Locale.ROOT, "%s %.2f, %.2f x%.3f; ", m.getId(), this.left(m), this.top(m), m.getElement().getScale()));
      }

      return s.toString();
   }

   private boolean free(HudModule m) {
      HudElement e = m.getElement();
      float l = this.left(m);
      float top = this.top(m);
      if (!(l < 0.0F) && !(top < 0.0F) && !(l + e.scaledWidth() > this.editor.getHudWidth()) && !(top + e.scaledHeight() > this.editor.getHudHeight())) {
         List<HudItem> others = new ArrayList<>(Overlay.PARTS);
         others.addAll(this.t.core.modules.getHudModules());

         for (HudItem o : others) {
            HudElement b = o.getElement();
            if (o != m
               && o.isHudEnabled()
               && l < this.left(o) + b.scaledWidth()
               && this.left(o) < l + e.scaledWidth()
               && top < this.top(o) + b.scaledHeight()
               && this.top(o) < top + e.scaledHeight()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private float[] middle(HudItem m) {
      return new float[]{this.left(m) + m.getElement().scaledWidth() / 2.0F, this.top(m) + m.getElement().scaledHeight() / 2.0F};
   }

   private void click(HudItem m, int button) {
      float[] p = this.middle(m);
      this.editor.injectMouseDown(this.editor.physXOfHud(p[0]), this.editor.physYOfHud(p[1]), button);
      this.editor.injectMouseUp(this.editor.physXOfHud(p[0]), this.editor.physYOfHud(p[1]), button);
   }

   private void drag(HudItem m, float dx, float dy) {
      float[] p = this.middle(m);
      this.t.dragHud(this.editor, p[0], p[1], p[0] + dx, p[1] + dy);
   }

   private void holding(int key, Runnable what) {
      if (key == 42) {
         this.step(() -> KeyInjector.holding(key, what));
      } else {
         this.step(() -> {
            KeyInjector.down(key);
            this.t.waitTicks(2);
         });
         this.step(() -> {
            what.run();
            KeyInjector.up(key);
            this.t.waitTicks(2);
         });
      }
   }

   private void list() {
      this.step(() -> {
         this.t.clickUi(this.editor.toolbarPoint(3), 0);
         this.t.shotAfter("uitest-98-editor-list.png", 3);
      });
      this.step(() -> {
         this.t.clickUi(this.editor.listPoint(this.clock), 0);
         this.t.waitTicks(2);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "HUD editor: the list switches an element on, in a free place and selected",
                  this.clock.isEnabled() && this.free(this.clock) && this.editor.getSelected() == this.clock,
                  this.places()
               );
            this.t.clickUi(this.editor.listPoint(this.clock), 0);
            boolean off = !this.clock.isEnabled() && this.editor.getSelected() == null;
            this.t.clickUi(this.editor.listPoint(this.clock), 0);
            this.editor.injectKey('\u0000', 1);
            this.t
               .check(
                  "HUD editor: the list switches it off again, and Esc closes only the list",
                  off && this.clock.isEnabled() && this.editor.listPoint(this.clock) == null && this.mc.f_70816363 == this.editor,
                  String.valueOf(this.mc.f_70816363)
               );
            this.editor.injectKey('\u0000', 211);
            this.t.check("HUD editor: Delete takes the selected element off the HUD", !this.clock.isEnabled() && this.fps.isEnabled(), "");
         }
      );
      this.holding(29, () -> {
         float l = this.left(this.clock);
         this.editor.injectKey('\u0000', 44);
         this.t.check("HUD editor: Ctrl+Z brings it back to its place", this.clock.isEnabled() && this.left(this.clock) == l, this.places());
      });
   }

   private void severalAtOnce() {
      this.step(() -> {
         this.cps.setEnabled(true);
         this.t.waitTicks(2);
      });
      this.step(() -> {
         this.t.core.modules.client.hudSnapping.set(false);
         this.put(this.fps, 200.0F, 120.0F);
         this.put(this.cps, 215.0F, 150.0F);
         this.put(this.clock, 400.0F, 200.0F);
         this.remember(this.fps, this.cps, this.clock);
         this.click(this.fps, 0);
      });
      this.holding(
         42,
         () -> {
            this.click(this.cps, 0);
            this.t
               .check(
                  "HUD editor: Shift+click selects a second element",
                  this.editor.getChosen().equals(List.of(this.fps, this.cps)),
                  this.editor.getChosen().size() + " selected"
               );
         }
      );
      this.step(
         () -> {
            this.drag(this.cps, 40.0F, 25.0F);
            this.t
               .check(
                  "HUD editor: the selected elements are dragged together, the others stay",
                  this.moved(0, this.fps, 40.0F, 25.0F) && this.moved(1, this.cps, 40.0F, 25.0F) && this.moved(2, this.clock, 0.0F, 0.0F),
                  this.places()
               );
            this.t.shotAfter("uitest-98b-editor-several.png", 3);
         }
      );
      this.holding(
         29,
         () -> {
            this.editor.injectKey('\u0000', 44);
            this.t
               .check(
                  "HUD editor: one Ctrl+Z takes the whole move back", this.moved(0, this.fps, 0.0F, 0.0F) && this.moved(1, this.cps, 0.0F, 0.0F), this.places()
               );
         }
      );
      this.step(
         () -> {
            this.drag(this.cps, -230.0F, 0.0F);
            this.t
               .check(
                  "HUD editor: at the edge of the screen the group stops as one",
                  this.left(this.fps) == 0.0F && Math.abs(this.left(this.cps) - 15.0F) < 0.02F,
                  this.places()
               );
            this.click(this.cps, 0);
            this.t.check("HUD editor: a click on one of them selects it alone", this.editor.getSelected() == this.cps, "");
            this.click(this.clock, 0);
            this.put(this.fps, 200.0F, 120.0F);
            this.put(this.cps, 215.0F, 150.0F);
            this.t.dragHud(this.editor, 190.0F, 110.0F, 212.0F + this.cps.getElement().scaledWidth() + this.fps.getElement().scaledWidth(), 190.0F);
            List<HudItem> chosen = this.editor.getChosen();
            this.t
               .check(
                  "HUD editor: a frame selects what lies in it",
                  chosen.size() == 2 && chosen.contains(this.fps) && chosen.contains(this.cps),
                  chosen.size() + " selected; " + this.places()
               );
         }
      );
   }

   private void heldArrow() {
      this.step(() -> {
         this.remember(this.fps, this.cps, this.clock);
         KeyInjector.down(205);

         for (int i = 0; i < 9; i++) {
            KeyInjector.repeat(205);
         }

         KeyInjector.up(205);
         this.t.waitTicks(3);
      });
      this.step(
         () -> this.t
            .check(
               "HUD editor: a held arrow key goes on moving the selected elements",
               this.moved(0, this.fps, 10.0F, 0.0F) && this.moved(1, this.cps, 10.0F, 0.0F) && this.moved(2, this.clock, 0.0F, 0.0F),
               this.places()
            )
      );
      this.holding(
         29,
         () -> {
            this.editor.injectKey('\u0000', 44);
            this.t
               .check(
                  "HUD editor: and one Ctrl+Z takes all of it back", this.moved(0, this.fps, 0.0F, 0.0F) && this.moved(1, this.cps, 0.0F, 0.0F), this.places()
               );
         }
      );
   }

   private void gapsAndSizes() {
      this.step(
         () -> {
            this.t.core.modules.client.hudSnapping.set(true);
            float h = this.fps.getElement().scaledHeight();
            this.put(this.fps, 200.0F, 60.0F);
            this.put(this.cps, 200.0F, 60.0F + h + 7.0F);
            float below = 60.0F + h + 7.0F + this.cps.getElement().scaledHeight() + 7.0F;
            this.put(this.clock, 210.0F, below + 60.0F);
            float[] p = this.middle(this.clock);
            int x = this.editor.physXOfHud(p[0]);
            this.editor.injectMouseDown(x, this.editor.physYOfHud(p[1]), 0);
            this.editor.injectMouseMove(x, this.editor.physYOfHud(p[1] - 58.5F), 0);
            this.t
               .check(
                  "HUD editor: a dragged element stops at the gap of the two above it",
                  Math.abs(this.top(this.clock) - below) < 0.02F,
                  "top " + this.top(this.clock) + ", wanted " + below
               );
            this.t.shotAfter("uitest-98c-editor-gap.png", 3);
         }
      );
      this.step(() -> {
         float[] p = this.middle(this.clock);
         this.editor.injectMouseUp(this.editor.physXOfHud(p[0]), this.editor.physYOfHud(p[1]), 0);
         this.cps.getElement().setScale(1.35F);
         this.cps.layoutChanged();
         this.put(this.clock, 400.0F, 200.0F);
         HudElement e = this.clock.getElement();
         float right = this.left(this.clock) + e.scaledWidth();
         float bottom = this.top(this.clock) + e.scaledHeight();
         this.t.dragHud(this.editor, right, bottom, this.left(this.clock) + e.getWidth() * 1.37F, this.top(this.clock) + e.getHeight() * 1.3F);
         this.t.check("HUD editor: a dragged corner stops at the size of another element", e.getScale() == 1.35F, this.places());
         this.t.waitTicks(1);
      });
   }

   private void together() {
      this.step(() -> this.click(this.fps, 0));
      this.holding(42, () -> this.click(this.cps, 0));
      this.step(
         () -> {
            this.click(this.cps, 1);
            this.t
               .check(
                  "HUD editor: a right click resets all that are selected",
                  this.cps.getElement().getScale() == 1.0F && this.left(this.fps) < 10.0F && this.clock.getElement().getScale() == 1.35F,
                  this.places()
               );
            this.editor.injectKey('\u0000', 211);
            this.t.check("HUD editor: Delete takes all of them off", !this.fps.isEnabled() && !this.cps.isEnabled() && this.clock.isEnabled(), "");
         }
      );
      this.holding(29, () -> {
         this.editor.injectKey('\u0000', 44);
         this.t.check("HUD editor: one Ctrl+Z puts both back on", this.fps.isEnabled() && this.cps.isEnabled(), "");
      });
   }

   private void closed() {
      this.step(
         () -> {
            this.t.clickUi(this.editor.toolbarPoint(1), 0);
            this.t.clickUi(this.editor.toolbarPoint(1), 0);
            this.editor.injectKey('\u0000', 1);
            this.t
               .check(
                  "HUD editor: Esc leaves it, and held keys no longer repeat",
                  this.mc.f_70816363 == null && !Keyboard.areRepeatEventsEnabled(),
                  String.valueOf(this.mc.f_70816363)
               );
            this.t.waitTicks(2);
         }
      );
   }

   private static Setting<?> setting(Module m, String id) {
      return m.getSettings().stream().filter(s -> s.getId().equals(id)).findFirst().orElseThrow();
   }

   private void open(Module m) {
      AetherisScreen menu = new AetherisScreen(null);
      this.mc.m_52715402(menu);
      if (m != null) {
         menu.openModule(m);
      }
   }

   private void type(String text) {
      for (char c : text.toCharArray()) {
         this.t.menu().injectKey(c, 0);
      }
   }

   private void click(Widgets.Widget row) {
      this.t.clickUi(new int[]{row.x + row.w - 40, row.y + row.height() / 2}, 0);
   }

   private void resetArrows() {
      this.step(() -> {
         this.fps.resetSettings();
         ((ColorSetting)setting(this.fps, "textColor")).set(-43691);
         ((BooleanSetting)setting(this.fps, "shadow")).set(false);
         this.fps.getElement().setScale(1.5F);
         this.fps.layoutChanged();
         this.open(this.fps);
         this.t.waitMillis(300L);
      });
      this.step(() -> this.t.shotAfter("uitest-98d-reset-arrows.png", 3));
      this.step(
         () -> {
            AetherisScreen m = this.t.menu();
            boolean marked = m.findRow("Text color").resetPoint() != null
               && m.findRow("Text shadow").resetPoint() != null
               && m.findRow("Scale").resetPoint() != null
               && m.findRow("Background").resetPoint() == null;
            this.t.check("Menu: changed settings have a reset arrow, the others none", marked, "");
            this.t.clickUi(m.findRow("Text color").resetPoint(), 0);
            this.t
               .check(
                  "Menu: a click on it resets that setting alone",
                  setting(this.fps, "textColor").isDefault()
                     && !setting(this.fps, "shadow").isDefault()
                     && this.fps.getElement().getScale() == 1.5F
                     && m.findRow("Text color").resetPoint() == null,
                  ""
               );
            Widgets.Widget reset = m.findRow("Reset settings");
            this.click(reset);
            this.click(reset);
            this.t
               .check(
                  "Menu: Reset settings keeps the size and the place",
                  setting(this.fps, "shadow").isDefault() && this.fps.getElement().getScale() == 1.5F && this.fps.isEnabled(),
                  "x " + this.fps.getElement().getScale()
               );
            this.t.waitMillis(200L);
         }
      );
      this.step(() -> this.t.shotAfter("uitest-98e-reset-buttons.png", 3));
   }

   private void search() {
      this.step(() -> {
         this.fps.resetSettings();
         this.open(null);
         this.type("fps color");
         this.t.waitMillis(300L);
      });
      this.step(() -> this.t.shotAfter("uitest-98f-search-modules.png", 3));
      this.step(() -> {
         AetherisScreen m = this.t.menu();
         boolean only = m.findRow("FPS") instanceof Widgets.ModuleCard card && card.found() == setting(this.fps, "textColor") && m.findRow("CPS") == null;
         this.t.check("Menu: Modules finds a module by its name and a setting's", only, "");
         m.injectKey('\r', 28);
         this.t.check("Menu: and its page opens there", m.getOpenModule() == this.fps, String.valueOf(m.getOpenModule()));
         this.t.waitMillis(300L);
      });
      this.step(() -> this.t.shotAfter("uitest-98g-search-opened.png", 3));
      this.step(
         () -> {
            this.open(null);
            this.t.clickUi(this.t.menu().tabPoint("Settings"), 0);
            this.t.menu().injectKey('/', 53);
            this.type("color fps");
            AetherisScreen m = this.t.menu();
            this.t
               .check(
                  "Menu: the search in Settings takes several words",
                  m.findRow("Text color") != null && m.findRow("Text shadow") == null && m.findRow("Raw Mouse Input") == null,
                  m.searchText()
               );
            this.t.waitMillis(200L);
         }
      );
   }

   private void inTheMenu() {
      this.step(() -> {
         this.t.core.modules.client.hudInMenu.set(true);
         this.open(null);
         this.fps.setEnabled(true);
         this.put(this.fps, 4.0F, 30.0F);
         this.t.waitMillis(400L);
      });
      this.step(() -> {
         AetherisScreen m = this.t.menu();
         this.t.cursorAt(m, 4.0F + this.fps.getElement().scaledWidth() / 2.0F, 30.0F + this.fps.getElement().scaledHeight() / 2.0F);
         this.t.shotAfter("uitest-98j-menu-hud.png", 3);
      });
      this.step(
         () -> {
            float[] p = this.middle(this.fps);
            this.t.dragHud(this.t.menu(), p[0], p[1], p[0] + 21.0F, p[1] + 57.0F);
            this.t
               .check(
                  "Menu: what shows beside the window is moved there",
                  Math.abs(this.left(this.fps) - 25.0F) < 1.0F
                     && Math.abs(this.top(this.fps) - 87.0F) < 1.0F
                     && this.mc.f_70816363 == this.t.menu()
                     && this.t.menu().getOpenModule() == null,
                  this.places()
               );
            float l = this.left(this.fps);
            this.t.core.modules.client.hudInMenu.set(false);
            p = this.middle(this.fps);
            this.t.dragHud(this.t.menu(), p[0], p[1], p[0] + 30.0F, p[1]);
            this.t.check("Menu: and not with the setting off", this.left(this.fps) == l, this.places());
            this.t.core.modules.client.hudInMenu.set(true);
         }
      );
      this.holding(29, () -> {
         this.t.menu().injectKey('\u0000', 44);
         this.t.check("Menu: Ctrl+Z brings it back", Math.abs(this.left(this.fps) - 4.0F) < 0.1F && Math.abs(this.top(this.fps) - 30.0F) < 0.1F, this.places());
      });
   }

   private void heldBackspace() {
      this.step(() -> {
         KeyInjector.down(14);

         for (int i = 0; i < 5; i++) {
            KeyInjector.repeat(14);
         }

         KeyInjector.up(14);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Menu: a held Backspace goes on deleting in the search", "col".equals(this.t.menu().searchText()), "\"" + this.t.menu().searchText() + "\""
               );
            this.mc.m_52715402(null);
            this.t.check("Menu: held keys no longer repeat once it is closed", !Keyboard.areRepeatEventsEnabled(), "");
         }
      );
   }

   private void restore() {
      this.step(() -> {
         for (HudModule m : new HudModule[]{this.fps, this.cps, this.clock}) {
            m.resetSettings();
         }

         this.t.core.pingCounter.setEnabled(false);
         this.mc.f_58088711.f_16434998 = this.guiScale;
         this.t.waitTicks(2);
      });
   }

   private void locked() {
      this.step(
         () -> {
            this.put(this.fps, 200.0F, 120.0F);
            this.t.clickUi(this.editor.toolbarPoint(4), 0);
            this.remember(this.fps, this.cps, this.clock);
            this.drag(this.fps, 50.0F, 40.0F);
            float[] at = this.middle(this.fps);
            this.click(this.fps, 1);
            this.t.clickUi(this.editor.toolbarPoint(1), 0);
            this.t.clickUi(this.editor.toolbarPoint(1), 0);
            this.t
               .check(
                  "HUD editor: with the lock nothing moves or is reset",
                  this.t.core.modules.client.hudLocked.get()
                     && this.moved(0, this.fps, 0.0F, 0.0F)
                     && this.moved(1, this.cps, 0.0F, 0.0F)
                     && this.moved(2, this.clock, 0.0F, 0.0F),
                  this.places()
               );
            this.t.cursorAt(this.editor, at[0], at[1]);
            this.t.shotAfter("uitest-98d-editor-locked.png", 3);
         }
      );
      this.step(
         () -> {
            this.t.clickUi(this.editor.toolbarPoint(4), 0);
            this.drag(this.fps, 50.0F, 40.0F);
            this.t
               .check(
                  "HUD editor: without it they move again", !this.t.core.modules.client.hudLocked.get() && this.moved(0, this.fps, 50.0F, 40.0F), this.places()
               );
         }
      );
   }

   private void onTheTitle() {
      this.step(() -> {
         this.mc.f_26407825.m_99760164();
         this.mc.m_85741928(null);
         this.mc.m_52715402(new TitleScreen());
         this.t.waitMillis(1000L);
      });
      this.step(() -> {
         HudFaults.clear();

         for (HudModule m : this.t.core.modules.getHudModules()) {
            m.resetSettings();
            m.setEnabled(m.isHudListed());
         }

         AetherisScreen menu = new AetherisScreen(this.mc.f_70816363);
         this.mc.m_52715402(menu);
         this.editor = new HudEditorScreen(menu);
         this.mc.m_52715402(this.editor);
         this.t.waitMillis(600L);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "HUD editor on the title screen: every element is drawn there",
                  HudFaults.names().isEmpty() && this.mc.f_70816363 == this.editor,
                  "with an error: " + HudFaults.names()
               );
            StringBuilder without = new StringBuilder();

            for (HudModule m : this.t.core.modules.getHudModules()) {
               if (m.isHudEnabled() && !m.isPlaced()) {
                  without.append(m.getId()).append(' ');
               }
            }

            this.t.check("HUD editor on the title screen: each has a place", without.isEmpty(), "without one: " + without);
            this.t.shotAfter("uitest-editor-title-all.png", 3);
         }
      );
      this.step(() -> {
         for (HudModule m : this.t.core.modules.getHudModules()) {
            m.setEnabled(m == this.fps || m == this.clock);
         }

         this.t.waitMillis(200L);
      });
      this.step(() -> {
         float[] from = this.middle(this.fps);
         this.remember(this.fps, this.cps, this.clock);
         this.t.dragHud(this.editor, from[0], from[1], from[0] + 60.0F, from[1] + 90.0F);
         this.t.waitMillis(200L);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "HUD editor on the title screen: an element can be moved",
                  this.left(this.fps) > this.was[0] + 40.0F && this.top(this.fps) > this.was[1] + 60.0F,
                  this.places()
               );
            this.t.shotAfter("uitest-editor-title.png", 3);
         }
      );
      this.step(() -> {
         this.editor.injectKey('\u0000', 1);
         this.t.waitMillis(200L);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "HUD editor on the title screen: Escape goes back to the menu",
                  this.mc.f_70816363 instanceof AetherisScreen,
                  String.valueOf(this.mc.f_70816363)
               );

            for (HudModule m : this.t.core.modules.getHudModules()) {
               m.resetSettings();
            }

            this.mc.m_52715402(new TitleScreen());
         }
      );
   }
}
