package dev.aetheris.mc189.replay;

import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_76792751;

final class OwnOptions {
   private final C_76792751 gs;
   private final C_57526564 difficulty;
   private final boolean inventoryHint;
   private boolean vsync;
   private boolean exporting;
   private C_57526564 usedDifficulty;
   private boolean usedInventoryHint;
   private boolean usedVsync;

   OwnOptions(C_76792751 gs) {
      this.gs = gs;
      this.difficulty = gs.f_01615796;
      this.inventoryHint = gs.f_84819374;
   }

   void exportStarts() {
      this.vsync = this.gs.f_70387569;
      this.gs.f_70387569 = false;
      this.exporting = true;
   }

   void exportEnds() {
      if (this.exporting) {
         this.exporting = false;
         this.gs.f_70387569 = this.vsync;
      }
   }

   void beforeSave() {
      this.usedDifficulty = this.gs.f_01615796;
      this.usedInventoryHint = this.gs.f_84819374;
      this.usedVsync = this.gs.f_70387569;
      this.gs.f_01615796 = this.difficulty;
      this.gs.f_84819374 = this.inventoryHint;
      if (this.exporting) {
         this.gs.f_70387569 = this.vsync;
      }
   }

   void afterSave() {
      this.gs.f_01615796 = this.usedDifficulty;
      this.gs.f_84819374 = this.usedInventoryHint;
      this.gs.f_70387569 = this.usedVsync;
   }

   void restore() {
      this.exportEnds();
      this.gs.f_01615796 = this.difficulty;
      this.gs.f_84819374 = this.inventoryHint;
   }
}
