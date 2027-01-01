package dev.aetheris.mc189.fixes;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class PausedSounds {
   private final Set<String> paused = new HashSet<>();

   public void pausing(String source, boolean playing, boolean young) {
      if (playing || young) {
         this.paused.add(source);
      }
   }

   public Set<String> resume(Set<String> known) {
      if (this.paused.isEmpty()) {
         return Collections.emptySet();
      } else {
         Set<String> out = new HashSet<>(this.paused);
         out.retainAll(known);
         this.paused.clear();
         return out;
      }
   }

   public void clear() {
      this.paused.clear();
   }
}
