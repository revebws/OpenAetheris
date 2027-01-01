package dev.aetheris.arc.api;

public final class StatRows {
   public StatRows.Row before;
   public StatRows.Row own;
   private StatRows.Row waiting;
   private ArcStats last;
   private int lastEnd = -1;
   private int asked = -1;
   private long lastSnapshot = -1L;
   private int row = -1;
   private long lastCycles = -1L;
   private long lastNanos;
   private long lastRingWait = -1L;

   public ArcStats newest() {
      return this.last;
   }

   public void rowEnds(ArcStats s, boolean snapshot, long cycles, long nanos) {
      int n = ++this.row;
      this.before = null;
      this.own = null;
      StatRows.Row now = new StatRows.Row();
      now.cycles = cycles >= 0L && this.lastCycles >= 0L ? cycles - this.lastCycles : -1L;
      now.nanos = nanos - this.lastNanos;
      this.lastCycles = cycles;
      this.lastNanos = nanos;
      now.ringWaitNs = s != null && this.lastRingWait >= 0L ? s.ringWaitNs - this.lastRingWait : -1L;
      this.lastRingWait = s != null ? s.ringWaitNs : -1L;
      int end = -1;
      if (snapshot) {
         if (s != null && s.snapshot != this.lastSnapshot) {
            end = this.asked;
            this.lastSnapshot = s.snapshot;
            this.asked = n;
         } else if (this.asked < 0) {
            this.asked = n;
         }
      } else if (s != null) {
         end = n;
      }

      if (this.waiting != null) {
         this.before = end == n - 1 ? this.complete(this.waiting, s, n - 1) : this.waiting;
         this.waiting = null;
      }

      if (snapshot) {
         this.waiting = now;
      } else {
         this.own = end == n ? this.complete(now, s, n) : now;
      }

      if (end > this.lastEnd) {
         this.last = s;
         this.lastEnd = end;
      }
   }

   private StatRows.Row complete(StatRows.Row r, ArcStats s, int n) {
      if (this.last != null && this.lastEnd == n - 1) {
         r.from = this.last;
         r.to = s;
      }

      return r;
   }

   public static final class Row {
      public ArcStats from;
      public ArcStats to;
      public long cycles = -1L;
      public long nanos;
      public long ringWaitNs = -1L;
   }
}
