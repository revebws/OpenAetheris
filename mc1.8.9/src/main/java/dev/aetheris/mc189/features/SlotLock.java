package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.CellsSetting;
import dev.aetheris.mc189.mixin.HeldSlotAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_87542771;

public final class SlotLock extends Module {
   public final CellsSetting slots = this.add(new CellsSetting("slots", "Locked slots", "#........"))
      .describe("Hotbar slots whose items the drop key leaves alone.");
   public final BooleanSetting inventory = this.add(new BooleanSetting("inventory", "In inventories too", true))
      .describe("Also for the drop key over these slots while an inventory or a chest is open.");

   public SlotLock() {
      super("slotlock", "Slot Lock", "Keep the drop key from throwing away the items of chosen hotbar slots.", Category.GAMEPLAY, false);
   }

   public boolean keepsHeld(Minecraft mc) {
      return this.isEnabled()
         && (this.slots.get(mc.f_28396371.f_29439708.f_13682807, 0) || this.slots.get(((HeldSlotAccessor)mc.f_17639899).aetheris$toldSlot(), 0));
   }

   public boolean keeps(C_12356698 slot, C_87542771 own) {
      if (this.isEnabled() && this.inventory.get() && slot != null) {
         for (int i = 0; i < this.slots.columns(); i++) {
            if (this.slots.get(i, 0) && slot.m_80837470(own, i)) {
               return true;
            }
         }
      }

      return false;
   }
}
