package dev.aetheris.ui;

public final class LeaveQuestion {
   static final long OPEN = 3000L;
   static final long SAME_CLICK = 300L;
   private boolean asked;
   private long since;

   public boolean press(long now) {
      if (this.isOpen(now)) {
         return now - this.since >= 300L;
      } else {
         this.asked = true;
         this.since = now;
         return false;
      }
   }

   public boolean isOpen(long now) {
      if (this.asked && (now - this.since >= 3000L || now < this.since)) {
         this.asked = false;
      }

      return this.asked;
   }
}
