package dev.aetheris.hud;

public final class EditorToolbar {
   public static final int MENU = 0;
   public static final int ELEMENTS = 1;
   public static final int LOCK = 2;
   public static final int RESET = 3;
   public static final int DONE = 4;
   private static final String[] LABELS = new String[]{"Client menu", "Elements", "", "Reset all", "Done"};
   private static final String[] ICONS = new String[]{"sliders-horizontal", "layout-dashboard", "lock-open", "rotate-ccw", "check"};
   public static final String HINT = "Drag to move, corners or wheel to resize, Shift+click or a frame for several, double click for settings, right click to reset, Delete to remove, Ctrl+Z to undo";
   private static final String HINT_LOCK = "Lock the HUD: every element keeps its place and size";
   private static final String HINT_LOCKED = "The HUD is locked. Click the lock to move and resize elements again";
   public static final int Y = 16;
   public static final int HEIGHT = 46;
   public static final int BUTTON_HEIGHT = 34;
   public static final int GAP = 6;
   public static final int BELOW = 70;
   private static final long HINT_NANOS = 5000000000L;
   private static final long CONFIRM_NANOS = 3000000000L;
   private final long opened;
   private int x;
   private int button = 1;
   private boolean hintSeen;
   private long armedUntil;

   public EditorToolbar(long now) {
      this.opened = now;
   }

   public static int count() {
      return LABELS.length;
   }

   public void layout(int screenWidth) {
      int named = LABELS.length - 1;
      this.button = Math.min(124, (screenWidth - 16 - (LABELS.length + 1) * 6 - 34) / named);
      this.x = (screenWidth - this.width()) / 2;
   }

   public int x() {
      return this.x;
   }

   public int width() {
      return this.buttonX(LABELS.length) - this.x;
   }

   public int buttonWidth(int i) {
      return i == 2 ? 34 : this.button;
   }

   public int buttonX(int i) {
      return this.x + 6 + i * (this.button + 6) + (i > 2 ? 34 - this.button : 0);
   }

   public String icon(int i, boolean locked) {
      return i == 2 && locked ? "lock" : ICONS[i];
   }

   public String hint(int mx, int my, boolean locked) {
      return locked
         ? "The HUD is locked. Click the lock to move and resize elements again"
         : (
            this.at(mx, my) == 2
               ? "Lock the HUD: every element keeps its place and size"
               : "Drag to move, corners or wheel to resize, Shift+click or a frame for several, double click for settings, right click to reset, Delete to remove, Ctrl+Z to undo"
         );
   }

   public boolean isArmed(int i, long now) {
      return i == 3 && this.armedUntil != 0L && now < this.armedUntil;
   }

   public String label(int i, long now) {
      return this.isArmed(i, now) ? "Click again" : LABELS[i];
   }

   public boolean contains(int mx, int my) {
      return my >= 16 && my < 62 && mx >= this.x && mx < this.x + this.width();
   }

   public int at(int mx, int my) {
      for (int i = 0; this.contains(mx, my) && i < LABELS.length; i++) {
         if (mx >= this.buttonX(i) && mx < this.buttonX(i) + this.buttonWidth(i)) {
            return i;
         }
      }

      return -1;
   }

   public boolean confirms(long now) {
      boolean again = this.isArmed(3, now);
      this.armedUntil = again ? 0L : now + 3000000000L;
      return again;
   }

   public void edited() {
      this.hintSeen = true;
   }

   public boolean showsHint(int mx, int my, long now) {
      return this.contains(mx, my) || !this.hintSeen && now - this.opened < 5000000000L;
   }

   public int[] point(int i) {
      return new int[]{this.buttonX(i) + this.buttonWidth(i) / 2, 39};
   }
}
