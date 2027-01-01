package dev.aetheris.replay;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LookList {
   private final List<LookChoice.Item> items;
   private final Set<LookChoice.Layer> placed = new HashSet<>();

   public LookList(List<LookChoice.Item> items) {
      this.items = new ArrayList<>(items);

      for (LookChoice.Item i : items) {
         if (i.on()) {
            this.placed.add(key(i));
         }
      }
   }

   private static LookChoice.Layer key(LookChoice.Item i) {
      return new LookChoice.Layer(i.kind(), i.id());
   }

   public List<LookChoice.Item> items() {
      return List.copyOf(this.items);
   }

   public void toggle(LookChoice.Item item) {
      int i = this.items.indexOf(item);
      if (i >= 0) {
         LookChoice.Item now = item.on(!item.on());
         if (now.on() && this.placed.add(key(item))) {
            this.items.remove(i);
            this.items.add(now);
         } else {
            this.items.set(i, now);
         }
      }
   }

   public void own(List<String> names) {
      List<LookChoice.Item> servers = new ArrayList<>();
      List<LookChoice.Item> off = new ArrayList<>();
      List<LookChoice.Item> on = new ArrayList<>();

      for (LookChoice.Item i : this.items) {
         if (i.kind() == LookChoice.Kind.SERVER) {
            servers.add(i);
         } else if (!names.contains(i.id())) {
            off.add(i.on(false));
         }
      }

      for (String name : names) {
         LookChoice.Item ix = new LookChoice.Item(LookChoice.Kind.OWN, name, true);
         on.add(ix);
         this.placed.add(key(ix));
      }

      this.items.clear();
      this.items.addAll(off);
      this.items.addAll(on);
      this.items.addAll(servers);
   }

   public void move(LookChoice.Item item, int by) {
      int i = this.items.indexOf(item);
      if (i >= 0) {
         this.items.remove(i);
         this.items.add(Math.max(0, Math.min(this.items.size(), i + by)), item);
      }
   }

   public void whole(LookChoice.Item item, boolean whole) {
      int i = this.items.indexOf(item);
      if (i >= 0) {
         this.items.set(i, item.whole(whole));
      }
   }
}
