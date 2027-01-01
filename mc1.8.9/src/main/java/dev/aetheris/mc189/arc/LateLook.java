package dev.aetheris.mc189.arc;

final class LateLook {
   static final int FAULT = 0;
   static final int RACED = 1;
   static final int AGAIN = 2;
   private int frame = -2;
   private int verdict = 0;
   private boolean own;

   int judge(int now, boolean settled, boolean arrived, boolean lookOnly) {
      if (now != this.frame) {
         boolean next = now == this.frame + 1 && this.verdict != 0;
         boolean second = next && this.verdict == 1 && this.own && arrived;
         this.verdict = !settled && (!next || second) && (now != this.frame + 1 || next) ? (next ? 2 : 1) : 0;
         this.frame = now;
         this.own = false;
      }

      this.own |= arrived;
      return !settled && (this.verdict != 2 || lookOnly) ? this.verdict : (this.verdict = 0);
   }
}
