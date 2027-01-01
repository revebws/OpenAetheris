package dev.aetheris.mc189.perf;

public final class GlDirect {
   public static final boolean ARC = applied("arcentity");
   public static final boolean ON = applied("gldirect");
   public static final boolean MATRICES = applied("matrices");
   public static final boolean FRAME = applied("d3d11frame");
   public static final boolean COMPAT = applied("compat") && !applied("diagglsync");
   public static final boolean AB = abRequested();
   public static boolean abOld;

   private GlDirect() {
   }

   public static boolean oldIdle() {
      return AB && !abOld;
   }

   public static boolean directIdle() {
      return AB && abOld;
   }

   private static boolean abRequested() {
      for (String s : System.getProperty("aetheris.abshot.opt", "").split(",")) {
         if ("gldirect".equals(s.trim())) {
            return true;
         }
      }

      return false;
   }

   private static boolean applied(String opt) {
      return Opt.enabled(opt) && !Opt.inert(opt);
   }
}
