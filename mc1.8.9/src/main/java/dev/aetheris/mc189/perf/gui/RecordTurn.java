package dev.aetheris.mc189.perf.gui;

final class RecordTurn {
   static final int WORTH = 10;
   private final boolean[] waiting;
   private final long[] recorded;
   private long overlay;
   private int epoch;
   private int turn = -1;
   private int overlays;
   private int changes;
   private boolean worth = true;

   RecordTurn(int parts) {
      this.waiting = new boolean[parts];
      this.recorded = new long[parts];
   }

   void tick() {
      if (this.overlays > 0) {
         this.worth = this.overlays >= 10 * Math.max(1, this.changes);
      }

      this.overlays = this.changes = 0;
   }

   void start(int epoch, boolean always) {
      this.overlay++;
      this.overlays++;
      this.turn = -1;
      boolean quiet = epoch == this.epoch;
      if (!quiet) {
         this.changes++;
      }

      quiet &= this.worth || always;
      this.epoch = epoch;

      for (int i = 0; i < this.waiting.length; i++) {
         if (quiet && this.waiting[i] && (this.turn < 0 || this.recorded[i] < this.recorded[this.turn])) {
            this.turn = i;
         }

         this.waiting[i] = false;
      }
   }

   boolean records(int part) {
      if (part != this.turn) {
         this.waiting[part] = true;
         return false;
      } else {
         this.turn = -1;
         this.recorded[part] = this.overlay;
         return true;
      }
   }
}
