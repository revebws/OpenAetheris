package dev.aetheris.mc189.account;

import java.util.HashMap;
import java.util.Map;

final class FaceLookup {
   static final long AGAIN_NANOS = 60000000000L;
   private final Map<String, FaceLookup.Asked> accounts = new HashMap<>();
   private int numbers;

   int ask(String account, long now) {
      FaceLookup.Asked a = this.accounts.computeIfAbsent(account, k -> new FaceLookup.Asked());
      if (!a.waiting && (a.number == 0 || a.failures != 0 && now - a.failedAt >= 60000000000L)) {
         a.waiting = true;
         return a.number = ++this.numbers;
      } else {
         return 0;
      }
   }

   int failures(String account) {
      FaceLookup.Asked a = this.accounts.get(account);
      return a == null ? 0 : a.failures;
   }

   boolean answered(String account, int number, boolean found, long now) {
      FaceLookup.Asked a = this.accounts.get(account);
      if (a != null && a.number == number) {
         a.waiting = false;
         a.failures = found ? 0 : a.failures + 1;
         a.failedAt = now;
         return found;
      } else {
         return false;
      }
   }

   int known(String account) {
      FaceLookup.Asked a = this.accounts.computeIfAbsent(account, k -> new FaceLookup.Asked());
      a.waiting = false;
      a.failures = 0;
      return a.number = ++this.numbers;
   }

   boolean current(String account, int number) {
      FaceLookup.Asked a = this.accounts.get(account);
      return a != null && a.number == number;
   }

   private static final class Asked {
      int number;
      boolean waiting;
      long failedAt;
      int failures;
   }
}
