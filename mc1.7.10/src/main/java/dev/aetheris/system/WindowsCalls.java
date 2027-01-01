package dev.aetheris.system;

public interface WindowsCalls {
   String FACTORY_CLASS = "dev.aetheris.arc.WindowsCallsFactory";

   String soundOutput();

   boolean inputMethod(long var1, boolean var3);

   int[] monitorOf(long var1);

   boolean recycle(String var1);

   String saveAs(long var1, String var3, String var4, String var5, String var6);

   SharedMemory share(long var1);

   ShortSleep shortSleep();

   void minimise(long var1, boolean var3);

   static WindowsCalls open() {
      if (Runtime.version().feature() >= 22 && System.getProperty("os.name", "").startsWith("Windows")) {
         try {
            return (WindowsCalls)Class.forName("dev.aetheris.arc.WindowsCallsFactory", true, WindowsCalls.class.getClassLoader())
               .getMethod("open")
               .invoke(null);
         } catch (LinkageError | ReflectiveOperationException var1) {
            return null;
         }
      } else {
         return null;
      }
   }
}
