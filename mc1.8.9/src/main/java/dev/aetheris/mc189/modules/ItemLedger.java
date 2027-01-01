package dev.aetheris.mc189.modules;

import java.util.ArrayList;
import java.util.List;

final class ItemLedger<S> {
   private final List<ItemLedger.Entry<S>> entries = new ArrayList<>();

   void add(Object item, int meta, S sample, int amount) {
      int i = 0;

      for (int n = this.entries.size(); i < n; i++) {
         ItemLedger.Entry<S> e = this.entries.get(i);
         if (e.item == item && e.meta == meta) {
            e.sample = sample;
            e.now += amount;
            return;
         }
      }

      ItemLedger.Entry<S> e = new ItemLedger.Entry<>();
      e.item = item;
      e.meta = meta;
      e.sample = sample;
      e.now = amount;
      this.entries.add(e);
   }

   void close(ItemLedger.Change<S> change) {
      for (int i = this.entries.size() - 1; i >= 0; i--) {
         ItemLedger.Entry<S> e = this.entries.get(i);
         if (e.now != e.before && change != null) {
            change.changed(e.sample, e.now - e.before);
         }

         e.before = e.now;
         e.now = 0;
         if (e.before == 0) {
            this.entries.remove(i);
         }
      }
   }

   interface Change<S> {
      void changed(S var1, int var2);
   }

   private static final class Entry<S> {
      Object item;
      int meta;
      S sample;
      int before;
      int now;
   }
}
