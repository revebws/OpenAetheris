package dev.aetheris.mc189.perf.text;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.font.FontGate;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.unmapped.C_02041937;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_22460678;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_76333330;
import net.minecraft.unmapped.C_95231345;
import org.lwjgl.opengl.GL11;

public final class SignTextCache {
   private static final int MAX_LISTS = 512;
   private static final double PROPERTY_DISTANCE_SQ = PerfConfig.distanceSq("aetheris.signcache.textDistance", 0.0);
   private static volatile double textDistanceSq = PROPERTY_DISTANCE_SQ;
   private static final Map<String, SignTextCache.ListEntry> LISTS = new LinkedHashMap<String, SignTextCache.ListEntry>(64, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<String, SignTextCache.ListEntry> eldest) {
         if (this.size() > 512) {
            SignTextCache.free(eldest.getValue());
            return true;
         } else {
            return false;
         }
      }
   };
   private static int generation;
   private static int nick;

   public static double textDistanceSq() {
      return textDistanceSq;
   }

   public static void setTextDistance(int blocks) {
      double sq = blocks > 0 && blocks < 64 ? (double)blocks * blocks : Double.POSITIVE_INFINITY;
      textDistanceSq = Math.min(PROPERTY_DISTANCE_SQ, sq);
   }

   private SignTextCache() {
   }

   public static void invalidateAll() {
      generation++;
      Iterator<SignTextCache.ListEntry> it = LISTS.values().iterator();

      while (it.hasNext()) {
         free(it.next());
         it.remove();
      }
   }

   private static void free(SignTextCache.ListEntry e) {
      if (e.valid) {
         e.valid = false;
         GL11.glDeleteLists(e.id, 1);
      }
   }

   public static void draw(C_22460678 te, C_23014920 font, C_22168528 fontTexture) {
      double limit = textDistanceSq;
      if (limit != Double.POSITIVE_INFINITY) {
         C_73390696 d = C_73390696.f_87512249;
         if (te.m_88525252(d.f_72137092, d.f_57748606, d.f_48255563) > limit) {
            return;
         }
      }

      SignTextCache.Holder holder = (SignTextCache.Holder)te;
      SignTextCache.Cache c = (SignTextCache.Cache)holder.aetheris$getSignCache();
      if (c == null) {
         c = new SignTextCache.Cache();
         holder.aetheris$setSignCache(c);
      }

      if (FontGate.OPEN && te.f_23440166 < 0) {
         int shownName = Features.NICK_HIDER.state();
         if (shownName != nick) {
            nick = shownName;
            invalidateAll();
         }

         C_95231345[] text = te.f_27758266;
         if (!isCurrent(c, text)) {
            rebuild(c, text, font);
         }

         if (c.allEmpty) {
            C_37925375.m_65692258();
         } else {
            SignTextCache.ListEntry entry = c.list;
            if (entry != null && !entry.valid) {
               entry = null;
               c.list = null;
               c.generation = -1;
            }

            if (entry != null) {
               C_37925375.m_65692258();
               C_73390696.f_87512249.f_34833512.m_69671809(fontTexture);
               C_37925375.m_64365553(0.0F, 0.0F, 0.0F, 1.0F);
               GL11.glCallList(entry.id);
            } else {
               if (c.compilable && c.generation == generation) {
                  compileAndDraw(c, font, fontTexture);
               } else {
                  drawLines(c, font);
               }
            }
         }
      } else {
         drawUncached(te, font);
      }
   }

   private static boolean isCurrent(SignTextCache.Cache c, C_95231345[] text) {
      if (c.generation == generation && c.editLine == -1) {
         for (int k = 0; k < 4; k++) {
            if (c.refs[k] != (k < text.length ? text[k] : null)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static void rebuild(SignTextCache.Cache c, C_95231345[] text, C_23014920 font) {
      boolean empty = true;

      for (int k = 0; k < 4; k++) {
         C_95231345 comp = k < text.length ? text[k] : null;
         c.refs[k] = comp;
         c.lines[k] = null;
         if (comp != null) {
            List<C_95231345> split = C_76333330.m_07783905(comp, 90, font, false, true);
            String s = split != null && split.size() > 0 ? split.get(0).m_42269114() : "";
            c.lines[k] = s;
            c.x[k] = -font.m_09235706(s) / 2;
            if (!s.isEmpty()) {
               empty = false;
            }
         }
      }

      c.allEmpty = empty;
      c.compilable = canCompile(c, font);
      c.editLine = -1;
      c.generation = generation;
      c.list = null;
   }

   private static boolean canCompile(SignTextCache.Cache c, C_23014920 font) {
      if (!font.m_04045367() && !font.m_47211777()) {
         for (int k = 0; k < 4; k++) {
            String s = c.lines[k];
            if (s != null) {
               for (int i = 0; i < s.length(); i++) {
                  char ch = s.charAt(i);
                  if (ch < ' ' || ch > '~') {
                     return false;
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static void drawLines(SignTextCache.Cache c, C_23014920 font) {
      for (int k = 0; k < 4; k++) {
         if (c.lines[k] != null) {
            font.m_72964882(c.lines[k], c.x[k], k * 10 - 20, 0);
         }
      }
   }

   private static void compileAndDraw(SignTextCache.Cache c, C_23014920 font, C_22168528 fontTexture) {
      StringBuilder key = new StringBuilder();

      for (int k = 0; k < 4; k++) {
         key.append((char)(c.lines[k] == null ? '\u0001' : '\u0002')).append(c.lines[k] == null ? "" : c.lines[k]).append('\n');
      }

      String k = key.toString();
      SignTextCache.ListEntry entry = LISTS.get(k);
      if (entry != null && entry.valid) {
         c.list = entry;
         C_37925375.m_65692258();
         C_73390696.f_87512249.f_34833512.m_69671809(fontTexture);
         C_37925375.m_64365553(0.0F, 0.0F, 0.0F, 1.0F);
         GL11.glCallList(entry.id);
      } else {
         C_73390696.f_87512249.f_34833512.m_69671809(fontTexture);
         entry = new SignTextCache.ListEntry();
         entry.id = C_02041937.m_20884853(1);
         GL11.glNewList(entry.id, 4865);

         try {
            drawLines(c, font);
         } finally {
            GL11.glEndList();
         }

         LISTS.put(k, entry);
         c.list = entry;
      }
   }

   private static void drawUncached(C_22460678 te, C_23014920 font) {
      C_95231345[] text = te.f_27758266;

      for (int k = 0; k < text.length; k++) {
         if (text[k] != null) {
            List<C_95231345> split = C_76333330.m_07783905(text[k], 90, font, false, true);
            String s = split != null && split.size() > 0 ? split.get(0).m_42269114() : "";
            if (k == te.f_23440166) {
               s = "> " + s + " <";
            }

            font.m_72964882(s, -font.m_09235706(s) / 2, k * 10 - text.length * 5, 0);
         }
      }
   }

   public static final class Cache {
      final C_95231345[] refs = new C_95231345[4];
      final String[] lines = new String[4];
      final int[] x = new int[4];
      int editLine = Integer.MIN_VALUE;
      int generation = -1;
      boolean allEmpty;
      boolean compilable;
      SignTextCache.ListEntry list;
   }

   public interface Holder {
      Object aetheris$getSignCache();

      void aetheris$setSignCache(Object var1);
   }

   private static final class ListEntry {
      int id;
      boolean valid = true;
   }
}
