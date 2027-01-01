package dev.aetheris.replay;

public final class EscAfterExport {
   static final long GRACE_NANOS = 700000000L;
   private boolean guards;
   private boolean gone;
   private long goneAt;
   private boolean held;

   public void ended(boolean down) {
      this.guards = true;
      this.gone = false;
      this.held = down;
   }

   public void frame(long now, boolean panel, boolean down) {
      if (this.guards) {
         if (panel) {
            this.gone = false;
         } else if (!this.gone) {
            this.gone = true;
            this.goneAt = now;
         } else if (now - this.goneAt >= 700000000L && !down) {
            this.guards = false;
            this.held = false;
         }
      }
   }

   public void released() {
      this.held = false;
   }

   public EscAfterExport.Does pressed(long now) {
      if (this.held) {
         return EscAfterExport.Does.NOTHING;
      } else if (this.guards && (!this.gone || now - this.goneAt < 700000000L)) {
         this.held = true;
         return EscAfterExport.Does.CLOSE_PANEL;
      } else {
         return EscAfterExport.Does.CLOSE_REPLAY;
      }
   }

   public static enum Does {
      NOTHING,
      CLOSE_PANEL,
      CLOSE_REPLAY;
   }
}
