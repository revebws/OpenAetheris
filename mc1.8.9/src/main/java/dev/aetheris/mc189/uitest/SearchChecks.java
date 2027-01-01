package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.SearchBar;
import dev.aetheris.mc189.mixin.GuiContainerAccessor;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_12641355;
import net.minecraft.unmapped.C_22967193;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57925352;
import net.minecraft.unmapped.C_74891195;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.lwjgl.input.Keyboard;

final class SearchChecks extends PartChecks {
   private final C_22967193 chest = new C_22967193("Chest", false, 27);
   private final C_22967193 menu = new C_22967193("A server menu with a long title", true, 54);

   SearchChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_41548459);
      this.step(() -> {
         Features.CONTAINER_SEARCH.setEnabled(true);
         C_88708284 sword = new C_88708284(C_97448347.f_77207181);
         sword.m_46809080(C_24720596.f_73649798, 5);
         C_88708284 hidden = new C_88708284(C_97448347.f_14704983);
         hidden.m_46809080(C_24720596.f_73649798, 4);
         hidden.m_66478138("HideFlags", new C_57925352(1));
         C_88708284 stick = new C_88708284(C_97448347.f_62555155).m_12689347("§6Excal§libur");
         C_79370641 lore = new C_79370641();
         lore.m_43125067(new C_74891195("§7Found in a lake"));
         stick.m_26390291().m_81819352("display").m_21770494("Lore", lore);
         this.chest.m_33431716(0, sword);
         this.chest.m_33431716(1, C_97448347.f_26943714.m_94488112(new C_12641355(C_24720596.f_73649798, 3)));
         this.chest.m_33431716(2, new C_88708284(C_97448347.f_31382395, 1, 8194));
         this.chest.m_33431716(3, stick);
         this.chest.m_33431716(4, hidden);
         this.chest.m_33431716(5, new C_88708284(C_97448347.f_74174800, 3));
         this.server(p -> {
            p.f_29439708.m_33431716(0, new C_88708284(C_97448347.f_74174800, 2));
            p.f_67740326.m_00582195();
         });
         this.t.waitTicks(4);
      });
      this.openChest();
      this.step(
         () -> {
            this.t
               .check(
                  "Container Search: the keys belong to the chest until the field is used",
                  !this.search().field().m_88884748() && !Keyboard.areRepeatEventsEnabled(),
                  ""
               );
            this.clickField();
            this.type("sharpness");
            this.t.waitTicks(2);
         }
      );
      this.finds("an enchantment finds the sword and the book, not the sword whose tooltip hides it", 2);
      this.step(() -> {
         this.type(" 5");
         this.t.waitTicks(2);
      });
      this.finds("with a level only the sword", 1);
      this.step(() -> {
         KeyInjector.tap(18);
         this.t.waitTicks(3);
      });
      this.step(
         () -> this.t
            .check(
               "Container Search: letters go into the field and not to the chest",
               this.mc.f_70816363 instanceof C_80147496 && Keyboard.areRepeatEventsEnabled(),
               String.valueOf(this.mc.f_70816363)
            )
      );
      this.search("diamond", 3, "names, in the chest and in the inventory");
      this.step(() -> this.t.shotAfter("uitest-99-container-search.png", 3));
      this.search("lake excalibur", 1, "a given name and the lore, in any order and without their colors");
      this.search("speed", 1, "the effect of a potion");
      this.search("no such item", 0, "nothing");
      this.carried();
      this.step(() -> KeyInjector.tap(1));
      this.until(
         "Container Search: Escape closes the chest, and held keys no longer repeat",
         () -> this.mc.f_70816363 == null && !Keyboard.areRepeatEventsEnabled(),
         () -> String.valueOf(this.mc.f_70816363)
      );
      this.inventory();
      this.unused();
      this.pictures();
      this.step(() -> Features.CONTAINER_SEARCH.setEnabled(false));
      this.openChest();
      this.step(() -> {
         this.t.check("Container Search: without the module the chest has no field", this.search() == null, "");
         this.mc.f_28396371.m_13107648();
         this.t.waitTicks(3);
      });
      this.restore();
   }

   private void pictures() {
      this.step(() -> {
         for (int i = 0; i < this.menu.m_54518913(); i++) {
            C_88708284 stack = i % 3 == 0 ? new C_88708284(C_97448347.f_28179182) : new C_88708284(C_53524147.f_61414588, i + 1, i % 16);
            this.menu.m_33431716(i, stack);
         }

         for (int i = 0; i < 4; i++) {
            this.menu.m_87969967(i * 12).m_46809080(C_24720596.f_88792096, 4);
         }

         this.server(p -> p.m_63240372(new C_30281404(C_26934808.f_83121517.f_00979005, 2000, 1)));
      });
      this.looks(
         "Container Search",
         () -> this.server(p -> p.m_28772528(this.menu)),
         look -> {
            if (this.mc.f_70816363 instanceof C_80147496) {
               this.clickField();
               this.type("projectile protection");
            }
         },
         look -> this.mc.f_70816363 instanceof C_80147496
            && this.inside()
            && this.search().field().m_88884748()
            && this.search().field().m_79292215().equals("projectile protection")
      );
      this.looks("Container Search inventory", () -> this.mc.m_52715402(new C_85589673(this.mc.f_28396371)), look -> {
         this.clickField();
         this.type("no such item with a very long name");
      }, look -> this.inside() && this.search().field().m_88884748() && this.search().field().m_79292215().equals("no such item with a very long name"));
      this.step(() -> this.server(p -> p.m_01917582()));
   }

   private boolean inside() {
      int[] middle = this.search().fieldPoint();
      int w = 45;
      int h = 7;
      return middle[0] - w >= 0 && middle[1] - h >= 0 && middle[0] + w <= this.mc.f_70816363.f_05230747 && middle[1] + h <= this.mc.f_70816363.f_07021018;
   }

   private void openChest() {
      this.step(() -> this.server(p -> p.m_28772528(this.chest)));
      this.until(
         "Container Search: the chest opens",
         () -> this.mc.f_70816363 instanceof C_80147496 c && c.f_76651046.m_89372629(0).m_66326040(),
         () -> String.valueOf(this.mc.f_70816363)
      );
      this.step(() -> this.t.waitTicks(3));
   }

   private SearchBar search() {
      return ((SearchBar.Searched)this.mc.f_70816363).aetheris$search();
   }

   private void clickField() {
      this.point(this.search().fieldPoint());
      KeyInjector.leftClick();
      this.t.waitTicks(3);
   }

   private void finds(String what, int count) {
      this.until(
         "Container Search: " + what,
         () -> this.search().matches() == count,
         () -> this.search().matches() + " found for \"" + this.search().field().m_79292215() + "\""
      );
   }

   private void search(String text, int count, String what) {
      this.ctrl(33);
      this.step(() -> {
         this.type(text);
         this.t.waitTicks(2);
      });
      this.finds(what + " (" + text + ")", count);
   }

   private void carried() {
      this.step(() -> {
         C_87711245 g = (C_87711245)this.mc.f_70816363;
         C_12356698 slot = g.f_76651046.m_89372629(5);
         GuiContainerAccessor c = (GuiContainerAccessor)g;
         this.point(new int[]{c.aetheris$guiLeft() + slot.f_95205544 + 8, c.aetheris$guiTop() + slot.f_40293340 + 8});
         KeyInjector.leftClick();
      });
      this.until(
         "Container Search: a click beside the field goes to the chest and takes the keys back",
         () -> this.held() == 3 && !this.search().field().m_88884748(),
         () -> this.held() + " at the mouse"
      );
      this.step(this::clickField);
      this.step(
         () -> {
            this.t
               .check(
                  "Container Search: a click on the field does not throw what is at the mouse",
                  this.held() == 3 && this.search().field().m_88884748(),
                  this.held() + " at the mouse"
               );
            this.t.waitTicks(1);
         }
      );
   }

   private int held() {
      C_88708284 stack = this.mc.f_28396371.f_29439708.m_54140007();
      return stack == null ? 0 : stack.f_60602012;
   }

   private void inventory() {
      this.step(() -> {
         this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
         this.t.waitTicks(3);
      });
      this.search("diamond", 1, "Ctrl+F in the inventory");
      this.step(() -> this.t.shotAfter("uitest-99b-container-search-inventory.png", 3));
      this.step(() -> {
         this.mc.m_52715402(null);
         this.t.waitTicks(3);
      });
   }

   private void unused() {
      this.openChest();
      this.step(() -> KeyInjector.tap(this.mc.f_58088711.f_09184409.m_31350030()));
      this.until(
         "Container Search: the inventory key closes a chest whose field is not used",
         () -> this.mc.f_70816363 == null,
         () -> String.valueOf(this.mc.f_70816363)
      );
      this.step(() -> {
         Features.CONTAINER_SEARCH.focus.set(true);
         this.t.waitTicks(2);
      });
      this.openChest();
      this.step(() -> {
         this.t.check("Container Search: Ready to type gives the field the keys at once", this.search().field().m_88884748(), "");
         Features.CONTAINER_SEARCH.focus.set(false);
         this.mc.f_28396371.m_13107648();
         this.t.waitTicks(3);
      });
   }
}
