package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_04419417;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_87711245;

public final class ShopClicks extends Module {
   private static final Set<String> ITEMS = Set.of("Quick Buy", "Blocks", "Melee", "Armor", "Tools", "Ranged", "Potions", "Utility", "Rotating Items");
   private static final Set<String> UPGRADES = Set.of("Upgrades & Traps", "Queue a trap");
   public final BooleanSetting items = this.add(new BooleanSetting("items", "Item shop", true));
   public final BooleanSetting upgrades = this.add(new BooleanSetting("upgrades", "Upgrades and traps", true));
   public final BooleanSetting others = this.add(new BooleanSetting("others", "Other servers", false))
      .describe("Also in shops of other servers that have the same titles. Whether such a shop sells by middle click is up to the server.");

   public ShopClicks() {
      super(
         "shopclicks",
         "Shop Clicks",
         "Left clicks in Hypixel's Bed Wars shops count as middle clicks, so that nothing sticks to the cursor.",
         Category.GAMEPLAY,
         false
      );
   }

   boolean isShop(String title) {
      return this.items.get() && ITEMS.contains(title) || this.upgrades.get() && UPGRADES.contains(title);
   }

   public boolean takes(C_87711245 screen, C_12356698 slot) {
      if (this.isEnabled()
         && slot != null
         && screen instanceof C_80147496
         && screen.f_76651046 instanceof C_04419417 chest
         && slot.f_76989145 == chest.m_95200425()) {
         Minecraft mc = Minecraft.m_20213497();
         return mc.f_28396371 != null
            && mc.f_28396371.f_29439708.m_54140007() == null
            && this.isShop(chest.m_95200425().m_33641726().m_30058393().trim())
            && (this.others.get() || Servers.onHypixel(mc));
      } else {
         return false;
      }
   }
}
