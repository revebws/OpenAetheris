package dev.aetheris.core;

import dev.aetheris.system.NameQuery;
import java.util.Hashtable;
import java.util.ServiceLoader;
import java.util.ServiceLoader.Provider;
import javax.naming.Context;
import javax.naming.NameNotFoundException;
import javax.naming.NamingException;
import javax.naming.NoInitialContextException;
import javax.naming.directory.Attributes;
import javax.naming.directory.BasicAttributes;
import javax.naming.directory.InitialDirContext;
import javax.naming.spi.InitialContextFactory;

public final class NameServerAccess {
   private static final String DNS = "com.sun.jndi.dns.DnsContextFactory";
   public static volatile boolean repaired = true;
   public static volatile NameQuery windows = "false".equals(System.getProperty("aetheris.windowsdns")) ? null : NameQuery.open();

   private NameServerAccess() {
   }

   public static InitialDirContext context(Hashtable<?, ?> how, NameServerAccess.Game game) throws NamingException {
      NameQuery query = repaired ? windows : null;
      if (query != null
         && "com.sun.jndi.dns.DnsContextFactory".equals(how.get("java.naming.factory.initial"))
         && "dns:".equals(how.get("java.naming.provider.url"))) {
         return new NameServerAccess.ByWindows(query);
      } else {
         try {
            return game.ask();
         } catch (NoInitialContextException var5) {
            InitialContextFactory java = repaired && "com.sun.jndi.dns.DnsContextFactory".equals(how.get("java.naming.factory.initial")) ? java() : null;
            if (java == null) {
               throw var5;
            } else {
               return new NameServerAccess.Ready(java.getInitialContext(how));
            }
         }
      }
   }

   private static InitialContextFactory java() {
      return ServiceLoader.load(InitialContextFactory.class, ClassLoader.getPlatformClassLoader())
         .stream()
         .filter(p -> p.type().getName().equals("com.sun.jndi.dns.DnsContextFactory"))
         .findFirst()
         .map(Provider::get)
         .orElse(null);
   }

   private static final class ByWindows extends InitialDirContext {
      private final NameQuery query;

      ByWindows(NameQuery query) throws NamingException {
         super(true);
         this.query = query;
      }

      @Override
      public Attributes getAttributes(String name, String[] types) throws NamingException {
         if (types != null && types.length == 1 && "SRV".equalsIgnoreCase(types[0])) {
            String record = this.query.serverRecord(name);
            if (record == null) {
               throw new NameNotFoundException("no server record");
            } else {
               return new BasicAttributes("SRV", record, true);
            }
         } else {
            return super.getAttributes(name, types);
         }
      }
   }

   public interface Game {
      InitialDirContext ask() throws NamingException;
   }

   private static final class Ready extends InitialDirContext {
      Ready(Context context) throws NamingException {
         super(true);
         this.defaultInitCtx = context;
         this.gotDefault = true;
      }
   }
}
