package dev.aetheris.system;

public interface InputWatch {
   String FACTORY_CLASS = "dev.aetheris.arc.InputWatchFactory";

   int tick();

   int lastInput();

   long front();

   void key(int var1, int var2, boolean var3);

   int[] inputMethod(long var1);

   boolean inputMethod(long var1, int[] var3);

   boolean composing(long var1);

   static InputWatch open() {
      if (Runtime.version().feature() >= 22 && System.getProperty("os.name", "").startsWith("Windows")) {
         try {
            return (InputWatch)Class.forName("dev.aetheris.arc.InputWatchFactory", true, InputWatch.class.getClassLoader()).getMethod("open").invoke(null);
         } catch (LinkageError | ReflectiveOperationException var1) {
            return null;
         }
      } else {
         return null;
      }
   }
}
