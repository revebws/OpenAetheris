package dev.aetheris.mc189.arc;

final class LeftBehind {
   private final LeftState state = new LeftState();
   private boolean some;

   boolean some() {
      return this.some;
   }

   void begins(LeftState.Target t) {
      if (!this.some) {
         this.some = true;
         t.read(this.state);
      }
   }

   void shown(LeftState.Body b, LeftState.Target t) {
      this.begins(t);
      this.state.body(b);
   }

   void hidden() {
      this.state.white();
   }

   void beforeToday(LeftState.Target t) {
      this.state.white();
      this.write(t);
   }

   void write(LeftState.Target t) {
      if (this.some) {
         this.some = false;
         this.state.set(t);
      }
   }
}
