package dev.aetheris.replay;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class StartRequest {
   static final String WATCH = "--aetherisReplay";
   static final String EXPORT = "--aetherisExport";
   private static StartRequest asked;
   public final String folder;
   public final boolean export;

   StartRequest(String folder, boolean export) {
      this.folder = folder;
      this.export = export;
   }

   public static String[] take(String[] args) {
      List<String> rest = new ArrayList<>(Arrays.asList(args));
      StartRequest found = null;
      int i = 0;

      while (i + 1 < rest.size()) {
         boolean export = "--aetherisExport".equals(rest.get(i));
         if (!export && !"--aetherisReplay".equals(rest.get(i))) {
            i++;
         } else {
            rest.remove(i);
            found = new StartRequest(rest.remove(i), export);
         }
      }

      if (found == null) {
         return args;
      } else {
         asked = found;
         return rest.toArray(new String[0]);
      }
   }

   public static StartRequest once() {
      StartRequest r = asked;
      asked = null;
      return r;
   }

   public Recording find(File root) {
      if (!this.folder.isEmpty() && !this.folder.startsWith(".") && !this.folder.matches(".*[\\\\/:*?\"<>|\\p{Cntrl}].*")) {
         File dir = new File(root, this.folder);
         return dir.isDirectory() ? Recording.load(dir) : null;
      } else {
         return null;
      }
   }
}
