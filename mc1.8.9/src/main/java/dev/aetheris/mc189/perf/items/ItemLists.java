package dev.aetheris.mc189.perf.items;

import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.Opt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import net.minecraft.unmapped.C_02041937;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_25236929;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_85259637;
import net.minecraft.unmapped.C_88708284;
import org.lwjgl.opengl.GL11;

public final class ItemLists {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.itemListsAB");
   public static final boolean COUNT = AB;
   private static final boolean ON = Opt.enabled("itemlists");
   private static final int MAX_LISTS = 1024;
   private static final int MAX_VARIANTS = 4;
   private static final C_28786548[] FACINGS = C_28786548.values();
   private static final IdentityHashMap<C_41102159, ItemLists.Model> MODELS = new IdentityHashMap<>();
   private static final List<Integer> ALL = new ArrayList<>();
   private static boolean building;
   private static boolean failed;
   public static boolean abOff;
   private static boolean rowOn = !AB;
   private static int row;
   private static long calls;
   private static long builds;
   private static long vanilla;

   private ItemLists() {
   }

   public static boolean draw(ItemLists.Compiler compiler, C_41102159 model, int color, C_88708284 stack) {
      if (!ON) {
         return false;
      } else if (rowOn
         && !abOff
         && !building
         && !failed
         && model != null
         && model.getClass() == C_25236929.class
         && !C_03140863.f_07096010
         && !EntityCapture.ctx().capturing
         && !CompatRecorder.listCompiling()) {
         ItemLists.Model m = MODELS.get(model);
         if (m == null) {
            m = new ItemLists.Model(tintIndices(model));
            MODELS.put(model, m);
         }

         int[] tints = null;
         if (color == -1 && stack != null && m.tintIndices.length > 0) {
            tints = m.scratch;

            for (int i = 0; i < tints.length; i++) {
               tints[i] = stack.m_23235460().m_73217034(stack, m.tintIndices[i]) | 0xFF000000;
            }
         }

         for (ItemLists.Variant v : m.variants) {
            if (v != null && v.color == color && Arrays.equals(v.tints, tints)) {
               if (v.generation != CompatRecorder.listGeneration()) {
                  clear();
                  return draw(compiler, model, color, stack);
               }

               call(v.list);
               if (!v.checked) {
                  checked(m, v);
               }

               if (COUNT) {
                  calls++;
               }

               return true;
            }
         }

         if (ALL.size() >= 1024) {
            clear();
            return draw(compiler, model, color, stack);
         } else {
            int list = build(compiler, model, color, stack);
            if (list == 0) {
               if (COUNT) {
                  vanilla++;
               }

               return false;
            } else {
               int slot = m.next;
               m.next = (slot + 1) % 4;
               if (m.variants[slot] != null) {
                  delete(m.variants[slot].list);
               }

               ItemLists.Variant vx = new ItemLists.Variant(color, tints == null ? null : (int[])tints.clone(), list, CompatRecorder.listGeneration());
               m.variants[slot] = vx;
               call(list);
               checked(m, vx);
               if (COUNT) {
                  builds++;
               }

               return true;
            }
         }
      } else {
         if (COUNT && !building) {
            vanilla++;
         }

         return false;
      }
   }

   private static void checked(ItemLists.Model m, ItemLists.Variant v) {
      if (CompatRecorder.listDrawable(v.list, v.generation)) {
         v.checked = true;
      } else {
         for (int i = 0; i < 4; i++) {
            if (m.variants[i] == v) {
               m.variants[i] = null;
            }
         }

         delete(v.list);
      }
   }

   private static int build(ItemLists.Compiler compiler, C_41102159 model, int color, C_88708284 stack) {
      int list;
      try {
         list = CompatRecorder.full() ? CompatRecorder.newModelId() : C_02041937.m_20884853(1);
      } catch (RuntimeException var16) {
         failed = true;
         return 0;
      }

      ALL.add(list);
      int generation = CompatRecorder.listGeneration();
      building = true;
      boolean done = false;

      try {
         GL11.glNewList(list, 4864);

         try {
            compiler.aetheris$compile(model, color, stack);
         } finally {
            GL11.glEndList();
         }

         done = true;
      } finally {
         building = false;
         if (!done) {
            delete(list);
         }
      }

      if (!CompatRecorder.listDrawable(list, generation)) {
         delete(list);
         return 0;
      } else {
         return list;
      }
   }

   private static void call(int list) {
      C_37925375.m_52628043(list);
      C_37925375.m_46595713();
   }

   private static int[] tintIndices(C_41102159 model) {
      int[] found = new int[0];

      for (C_28786548 f : FACINGS) {
         found = addTints(found, model.m_14859469(f));
      }

      return addTints(found, model.m_89748930());
   }

   private static int[] addTints(int[] found, List<C_85259637> quads) {
      int i = 0;

      for (int n = quads.size(); i < n; i++) {
         C_85259637 q = quads.get(i);
         if (q.m_19123181()) {
            int t = q.m_86353134();
            boolean seen = false;

            for (int x : found) {
               seen |= x == t;
            }

            if (!seen) {
               found = Arrays.copyOf(found, found.length + 1);
               found[found.length - 1] = t;
            }
         }
      }

      return found;
   }

   private static void delete(int list) {
      ALL.remove(Integer.valueOf(list));
      C_02041937.m_85760970(list, 1);
   }

   public static void clear() {
      for (int list : ALL) {
         C_02041937.m_85760970(list, 1);
      }

      ALL.clear();
      MODELS.clear();
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + calls + "," + builds + "," + vanilla;
      vanilla = 0L;
      builds = 0L;
      calls = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }

   public interface Compiler {
      void aetheris$compile(C_41102159 var1, int var2, C_88708284 var3);
   }

   private static final class Model {
      final int[] tintIndices;
      final int[] scratch;
      final ItemLists.Variant[] variants = new ItemLists.Variant[4];
      int next;

      Model(int[] tintIndices) {
         this.tintIndices = tintIndices;
         this.scratch = new int[tintIndices.length];
      }
   }

   private static final class Variant {
      final int color;
      final int[] tints;
      final int list;
      final int generation;
      boolean checked;

      Variant(int color, int[] tints, int list, int generation) {
         this.color = color;
         this.tints = tints;
         this.list = list;
         this.generation = generation;
      }
   }
}
