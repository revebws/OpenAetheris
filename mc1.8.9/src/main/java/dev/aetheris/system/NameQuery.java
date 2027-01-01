package dev.aetheris.system;

public interface NameQuery {
   String FACTORY_CLASS = "dev.aetheris.arc.NameQueryFactory";

   String serverRecord(String var1);

   static NameQuery open() {
      if (Runtime.version().feature() >= 22 && System.getProperty("os.name", "").startsWith("Windows")) {
         try {
            return (NameQuery)Class.forName("dev.aetheris.arc.NameQueryFactory", true, NameQuery.class.getClassLoader()).getMethod("open").invoke(null);
         } catch (LinkageError | ReflectiveOperationException var1) {
            return null;
         }
      } else {
         return null;
      }
   }
}
