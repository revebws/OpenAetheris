package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.QuickCommands;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.mixin.KeyEntryAccessor;
import dev.aetheris.module.KeyUses;
import dev.aetheris.ui.KeyBindsSearch;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_36550219;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_67645866;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_36550219.C_66337664;
import org.lwjgl.input.Keyboard;

public final class ControlsSearch {
   public static final int CONFLICTS = 7301;
   private static final int WIDTH = 150;
   private static final int HEIGHT = 20;
   private static final int BUTTON = 54;
   private static final int NORMAL = 14737632;
   private static final int NOTHING = 16739179;
   private static final int HINT = -7697782;
   private static final long TICK_NANOS = 50000000L;
   private static final long KEPT_NANOS = 250000000L;
   private static final Map<C_23708450, List<String>> USES = new HashMap<>();
   private static long usesMade;
   private C_16178213 field;
   private C_85125467 button;
   private C_23014920 font;
   private String query = "";
   private boolean conflicts;
   private long keys;
   private long tick;

   public void create(C_23014920 font, int width, C_36550219 list, List<C_85125467> buttons) {
      boolean focused = this.field != null && this.field.m_88884748();
      this.font = font;
      int x = width / 2 + 5;
      int y = 42;
      this.field = Game.textField(font, x + 1, y + 1, 92, 18);
      this.field.m_59977312(40);
      this.field.m_31911570(this.query);
      this.focus(focused);
      this.button = new C_85125467(7301, x + 150 - 54, y, 54, 20, this.label());
      buttons.add(this.button);
      USES.clear();
      if (this.conflicts || !this.query.isEmpty()) {
         this.show(list);
      }
   }

   private String label() {
      return this.conflicts ? "All keys" : "Conflicts";
   }

   public void toggle(C_36550219 list) {
      this.conflicts = !this.conflicts;
      this.button.f_35112386 = this.label();
      this.show(list);
      list.m_65760331(-list.m_27489340());
   }

   private void show(C_36550219 list) {
      this.keys = keys();
      boolean any = ((ControlsSearch.Rows)list)
         .aetheris$show(
            b -> (!this.conflicts || !others(b).isEmpty())
               && KeyBindsSearch.matches(
                  this.query, C_38554624.m_54126296(b.m_82538581()), C_38554624.m_54126296(b.m_15552056()), C_76792751.m_24794391(b.m_31350030())
               )
         );
      this.field.m_79863681(any ? 14737632 : 16739179);
   }

   private static long keys() {
      long sum = 0L;

      for (C_23708450 b : Minecraft.m_20213497().f_58088711.f_41636781) {
         sum = sum * 31L + b.m_31350030();
      }

      return sum;
   }

   private static List<String> others(C_23708450 binding) {
      List<String> names = new ArrayList<>();
      if (binding.m_31350030() != 0) {
         for (C_23708450 b : Minecraft.m_20213497().f_58088711.f_41636781) {
            if (b != binding && b.m_31350030() == binding.m_31350030()) {
               names.add(C_38554624.m_54126296(b.m_82538581()));
            }
         }

         names.addAll(uses(binding));
      }

      return names;
   }

   private static List<String> uses(C_23708450 binding) {
      long now = System.nanoTime();
      if (now - usesMade > 250000000L) {
         usesMade = now;
         USES.clear();
      }

      return USES.computeIfAbsent(binding, b -> {
         AetherisCore core = AetherisCore.get();
         int code = b.m_31350030();
         if (core != null && code != 0) {
            List<String> commands = new ArrayList<>();
            if (Features.QUICK_COMMANDS.isEnabled()) {
               for (QuickCommands.Command c : Features.QUICK_COMMANDS.commands()) {
                  if (c.key.get() == code) {
                     commands.add(c.text.get());
                  }
               }
            }

            return KeyUses.of(code, code == b.m_34830082(), core.modules.getModules(), commands, core.modules.profileKeys.with(code));
         } else {
            return List.of();
         }
      });
   }

   public static boolean marks(C_23708450 binding) {
      return !(Minecraft.m_20213497().f_70816363 instanceof C_67645866 screen && screen.f_46607866 == binding) && !uses(binding).isEmpty();
   }

   private void focus(boolean on) {
      if (on != this.field.m_88884748()) {
         this.field.m_15958311(on);
         Keyboard.enableRepeatEvents(on);
      }
   }

   public void closed() {
      if (this.field != null) {
         this.focus(false);
      }
   }

   public String draw(C_36550219 list, int mouseX, int mouseY) {
      if ((this.conflicts || !this.query.isEmpty()) && this.keys != keys()) {
         USES.clear();
         this.show(list);
      }

      long now = System.nanoTime() / 50000000L;
      if (now != this.tick) {
         this.tick = now;
         this.field.m_85307449();
      }

      this.field.m_30049367();
      if (this.query.isEmpty() && !this.field.m_88884748()) {
         this.font.m_27673420("Search", this.field.f_62122459 + 4, this.field.f_90267608 + 5, -7697782);
         if (this.over(mouseX, mouseY)) {
            return "Search by name or key";
         }
      }

      int row = list.m_71837473(mouseY) ? list.m_34161034(mouseX, mouseY) : -1;
      if (row >= 0 && list.m_35436980(row) instanceof C_66337664) {
         KeyEntryAccessor entry = (KeyEntryAccessor)list.m_35436980(row);
         List<String> others = entry.aetheris$changeButton().m_26949167() ? others(entry.aetheris$keyBinding()) : List.of();
         return others.isEmpty() ? null : KeyBindsSearch.others(others);
      } else {
         return null;
      }
   }

   private boolean over(int x, int y) {
      return x >= this.field.f_62122459 - 1 && x < this.field.f_62122459 + 150 - 54 - 3 && y >= this.field.f_90267608 - 1 && y < this.field.f_90267608 - 1 + 20;
   }

   public boolean key(C_36550219 list, char typed, int key) {
      if (ChatTools.searchKey(key)) {
         this.focus(true);
         this.field.m_20525393();
         this.field.m_58527884(0);
         return true;
      } else if (this.field.m_88884748() && key != 1) {
         if (key == 28 || key == 156 || key == 15) {
            this.focus(false);
         } else if (this.field.m_47314154(typed, key) && !this.field.m_79292215().equals(this.query)) {
            this.query = this.field.m_79292215();
            this.show(list);
            list.m_65760331(-list.m_27489340());
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean click(int x, int y, int button) {
      boolean ours = this.over(x, y);
      this.focus(ours);
      if (ours) {
         this.field.m_27301372(x, y, button);
      }

      return ours;
   }

   public C_16178213 field() {
      return this.field;
   }

   public C_85125467 button() {
      return this.button;
   }

   public interface Rows {
      boolean aetheris$show(Predicate<C_23708450> var1);
   }

   public interface Searched {
      ControlsSearch aetheris$search();
   }
}
