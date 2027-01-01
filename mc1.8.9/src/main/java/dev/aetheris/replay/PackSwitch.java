package dev.aetheris.replay;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

public final class PackSwitch {
   private final PackSwitch.Loader loader;
   private final Function<String, File> files;
   private PackSet wanted = PackSet.EMPTY;
   private Set<String> always = Set.of();
   private List<PackSwitch.Ready> asked = List.of();
   private List<String> askedOwn;
   private boolean again;
   private boolean loading;
   private final Map<String, File> known = new HashMap<>();
   private volatile Map<String, File> found;
   private boolean looking;
   private final Set<String> refused = new HashSet<>();

   public PackSwitch(PackSwitch.Loader loader, Function<String, File> files) {
      this.loader = loader;
      this.files = files;
   }

   public void want(PackSet set) {
      this.wanted = set;
   }

   public PackSet wanted() {
      return this.wanted;
   }

   public void choose(Collection<String> whole) {
      this.always = new LinkedHashSet<>(whole);
      this.refused.clear();
      this.again = true;
   }

   public boolean settle() {
      if (this.looking) {
         Map<String, File> f = this.found;
         if (f == null) {
            return false;
         }

         this.known.putAll(f);
         this.found = null;
         this.looking = false;
      }

      if (this.loader.busy()) {
         return false;
      } else {
         if (this.loading) {
            this.loading = false;
            this.noteRefused();
         }

         Set<String> unknown = new HashSet<>();

         for (PackSet.Pack p : this.needed()) {
            if (!this.known.containsKey(p.sha1())) {
               unknown.add(p.sha1());
            }
         }

         if (!unknown.isEmpty()) {
            this.look(unknown);
            return false;
         } else {
            List<PackSwitch.Ready> want = this.ready();
            if (want.equals(this.asked) && Objects.equals(this.wanted.own(), this.askedOwn) && !this.again) {
               return true;
            } else {
               this.again = false;
               this.askedOwn = this.wanted.own();
               this.asked = want;
               this.loading = true;
               this.loader.load(want);
               return false;
            }
         }
      }
   }

   private void look(Set<String> hashes) {
      this.looking = true;
      PackStore.later(() -> {
         Map<String, File> f = new HashMap<>();

         try {
            for (String h : hashes) {
               f.put(h, this.files.apply(h));
            }
         } finally {
            hashes.forEach(hx -> f.putIfAbsent(hx, null));
            this.found = f;
         }
      });
   }

   private List<PackSet.Pack> needed() {
      List<PackSet.Pack> out = new ArrayList<>(this.wanted.packs());

      for (String sha1 : this.always) {
         if (this.wanted.packs().stream().noneMatch(p -> p.sha1().equals(sha1))) {
            out.add(new PackSet.Pack(PackSet.idOf(sha1), sha1, false));
         }
      }

      return out;
   }

   private List<PackSwitch.Ready> ready() {
      List<PackSwitch.Ready> out = new ArrayList<>();

      for (PackSet.Pack p : this.needed()) {
         File f = this.known.get(p.sha1());
         if (f != null && !this.refused.contains(p.sha1())) {
            out.add(new PackSwitch.Ready(p.id(), p.sha1(), f));
         }
      }

      return out;
   }

   private void noteRefused() {
      List<UUID> loaded = this.loader.loaded();
      List<PackSwitch.Ready> left = new ArrayList<>();

      for (PackSwitch.Ready r : this.asked) {
         if (loaded.contains(r.id())) {
            left.add(r);
         } else {
            this.refused.add(r.sha1());
         }
      }

      this.asked = left;
   }

   public int missing() {
      return this.missing(sha1 -> false);
   }

   public int missing(Predicate<String> off) {
      int n = 0;

      for (PackSet.Pack p : this.needed()) {
         if (!off.test(p.sha1()) && (this.known.containsKey(p.sha1()) && this.known.get(p.sha1()) == null || this.refused.contains(p.sha1()))) {
            n++;
         }
      }

      return n;
   }

   public interface Loader {
      void load(List<PackSwitch.Ready> var1);

      boolean busy();

      List<UUID> loaded();
   }

   public record Ready(UUID id, String sha1, File file) {
   }
}
