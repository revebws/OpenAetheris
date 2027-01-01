package dev.aetheris.mc189.sound;

final class SoundWatch {
   static final long LOOK_MS = 5000L;
   static final long RETRY_MS = 30000L;
   private String on;
   private String next;
   private String tried;
   private long triedAt;

   void opened() {
      this.on = null;
      this.next = null;
      this.tried = null;
   }

   boolean moved(String output) {
      if (this.on == null) {
         this.on = output;
      }

      if (!output.isEmpty() && !output.equals(this.on)) {
         boolean settled = output.equals(this.next);
         this.next = output;
         return settled;
      } else {
         this.next = null;
         return false;
      }
   }

   boolean mayTry(long now, String output) {
      if (output.isEmpty()) {
         return false;
      } else if (output.equals(this.tried) && now - this.triedAt < 30000L) {
         return false;
      } else {
         this.tried = output;
         this.triedAt = now;
         return true;
      }
   }
}
