package dev.aetheris.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Arrays;

public final class CellsSetting extends Setting<CellsSetting> {
   private final int columns;
   private final int[] defaults;
   private final int[] rows;
   private int version;

   public CellsSetting(String id, String name, String... picture) {
      super(id, name);
      this.columns = picture[0].length();
      this.defaults = new int[picture.length];

      for (int y = 0; y < this.defaults.length; y++) {
         for (int x = 0; x < this.columns; x++) {
            if (picture[y].charAt(x) == '#') {
               this.defaults[y] = this.defaults[y] | 1 << x;
            }
         }
      }

      this.rows = (int[])this.defaults.clone();
   }

   public int columns() {
      return this.columns;
   }

   public int rows() {
      return this.rows.length;
   }

   public int row(int y) {
      return this.rows[y];
   }

   public boolean get(int x, int y) {
      return x >= 0 && x < this.columns && y >= 0 && y < this.rows.length && (this.rows[y] >> x & 1) != 0;
   }

   public void set(int x, int y, boolean on) {
      if (x >= 0 && x < this.columns && y >= 0 && y < this.rows.length && this.get(x, y) != on) {
         this.rows[y] = this.rows[y] ^ 1 << x;
         this.version++;
         this.fireChanged();
      }
   }

   public boolean isEmpty() {
      for (int row : this.rows) {
         if (row != 0) {
            return false;
         }
      }

      return true;
   }

   public void clear() {
      this.replace(new int[this.rows.length]);
   }

   public int version() {
      return this.version;
   }

   private void replace(int[] next) {
      if (!Arrays.equals(next, this.rows)) {
         System.arraycopy(next, 0, this.rows, 0, this.rows.length);
         this.version++;
         this.fireChanged();
      }
   }

   @Override
   public JsonElement toJson() {
      StringBuilder out = new StringBuilder();

      for (int row : this.rows) {
         out.append(out.length() == 0 ? "" : ",").append(Integer.toHexString(row));
      }

      return new JsonPrimitive(out.toString());
   }

   @Override
   public void load(JsonElement e) {
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
         String[] parts = e.getAsString().split(",");
         if (parts.length == this.rows.length) {
            int[] read = new int[this.rows.length];

            try {
               for (int y = 0; y < read.length; y++) {
                  read[y] = Integer.parseInt(parts[y].trim(), 16) & (1 << this.columns) - 1;
               }
            } catch (NumberFormatException var5) {
               return;
            }

            System.arraycopy(read, 0, this.rows, 0, read.length);
            this.version++;
         }
      }
   }

   @Override
   public void reset() {
      this.replace(this.defaults);
   }

   @Override
   public boolean isDefault() {
      return Arrays.equals(this.rows, this.defaults);
   }
}
