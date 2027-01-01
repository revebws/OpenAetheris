package dev.aetheris.mc189.perf.alloc;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

public final class SectionFaces<E extends Enum<E>> {
   private final char[] snapshot = new char[4096];
   private final EnumSet<E> faces;
   private int cell = -1;

   public SectionFaces(Class<E> type) {
      this.faces = EnumSet.noneOf(type);
   }

   public EnumSet<E> get(char[] data, int start) {
      return this.cell >= 0 && start == this.cell && Arrays.equals(data, this.snapshot) ? this.faces.clone() : null;
   }

   public void remember(char[] data, int start, Set<E> result) {
      if (data != null && data.length == this.snapshot.length) {
         System.arraycopy(data, 0, this.snapshot, 0, this.snapshot.length);
         this.faces.clear();
         this.faces.addAll(result);
         this.cell = start;
      }
   }
}
