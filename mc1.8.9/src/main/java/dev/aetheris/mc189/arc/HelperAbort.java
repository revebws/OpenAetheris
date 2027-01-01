package dev.aetheris.mc189.arc;

final class HelperAbort extends Error {
   static final HelperAbort INSTANCE = new HelperAbort();

   private HelperAbort() {
      super("opt parallel: left to the client thread", null, false, false);
   }
}
