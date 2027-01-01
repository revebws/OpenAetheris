package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.mixin.arcentity.ModelBoxAccessor;
import dev.aetheris.mc189.perf.mixin.arcentity.RendererLivingEntityLayersAccessor;
import dev.aetheris.mc189.perf.mixin.parallel.TileEntitySkullRendererParallelAccessor;
import dev.aetheris.mc189.perf.mixin.parallel.TileEntitySpecialRendererParallelAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_19880201;
import net.minecraft.unmapped.C_27290461;
import net.minecraft.unmapped.C_29751036;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_67186370;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_86833787;
import net.minecraft.unmapped.C_92437228;
import net.minecraft.unmapped.C_94760802;

final class StandCopies {
   private static C_27290461 renderer;
   private static C_29751036 skull;
   private static C_94760802[] origins = new C_94760802[0];
   private static C_94760802[] copies = new C_94760802[0];
   private static int synced = -1;

   private StandCopies() {
   }

   static C_53593123<C_42232651> renderer() {
      return (C_53593123<C_42232651>)(C_53593123<?>)renderer;
   }

   static C_29751036 skull() {
      return skull;
   }

   static boolean build(C_32232284 rm) {
      C_53593123<C_32974152> real = rm.m_50518716(C_32974152.class);
      C_29751036 realSkull = C_29751036.f_94471882;
      String why = null;
      if (real == null || real.getClass() != C_27290461.class) {
         why = "the armour stand renderer is " + (real == null ? "missing" : real.getClass().getName());
      } else if (realSkull == null || realSkull.getClass() != C_29751036.class) {
         why = "the skull renderer is " + (realSkull == null ? "missing" : realSkull.getClass().getName());
      }

      C_27290461 copy = null;
      C_29751036 skullCopy = null;
      List<C_94760802> o = new ArrayList<>();
      List<C_94760802> c = new ArrayList<>();
      if (why == null) {
         copy = new C_27290461(rm);
         skullCopy = new C_29751036();
         ((TileEntitySpecialRendererParallelAccessor)skullCopy).aetheris$parSetDispatcher(C_73390696.f_87512249);
         why = pairModels(((C_71252617)real).m_90068197(), copy.m_98103645(), o, c);
         List<? extends C_19880201<?>> rl = ((RendererLivingEntityLayersAccessor)real).aetheris$arcLayers();
         List<? extends C_19880201<?>> cl = ((RendererLivingEntityLayersAccessor)copy).aetheris$arcLayers();
         if (why == null && rl.size() != cl.size()) {
            why = "layers differ";
         }

         for (int i = 0; why == null && i < rl.size(); i++) {
            C_19880201<?> a = (C_19880201<?>)rl.get(i);
            C_19880201<?> b = (C_19880201<?>)cl.get(i);
            if (a.getClass() != b.getClass()) {
               why = "layer " + i + " is " + a.getClass().getName();
            } else if (a instanceof C_02954055<?> aa) {
               C_02954055<?> ba = (C_02954055<?>)b;
               why = pairModels(aa.m_06296989(2), ba.m_06296989(2), o, c);
               if (why == null) {
                  why = pairModels(aa.m_06296989(1), ba.m_06296989(1), o, c);
               }
            }
         }

         if (why == null) {
            TileEntitySkullRendererParallelAccessor rs = (TileEntitySkullRendererParallelAccessor)realSkull;
            TileEntitySkullRendererParallelAccessor cs = (TileEntitySkullRendererParallelAccessor)skullCopy;
            why = pairModels(rs.aetheris$parSkeleton(), cs.aetheris$parSkeleton(), o, c);
            if (why == null) {
               why = pairModels(rs.aetheris$parHumanoid(), cs.aetheris$parHumanoid(), o, c);
            }
         }
      }

      if (why != null) {
         AetherisClient.LOGGER.warn("[arc] parallel: off ({})", why);
         return false;
      } else {
         renderer = copy;
         skull = skullCopy;
         origins = o.toArray(new C_94760802[0]);
         copies = c.toArray(new C_94760802[0]);
         synced = -1;
         ParallelEntities.stand = real;
         AetherisClient.LOGGER.info("[arc] parallel: armour stand and skull renderer copies, {} model parts", origins.length);
         return true;
      }
   }

   private static String pairModels(C_36076665 a, C_36076665 b, List<C_94760802> o, List<C_94760802> c) {
      if (a != null && b != null && a.getClass() == b.getClass()) {
         List<C_94760802> pa = a.f_00516604;
         List<C_94760802> pb = b.f_00516604;
         if (pa.size() != pb.size()) {
            return a.getClass().getSimpleName() + ": part count";
         } else {
            for (int i = 0; i < pa.size(); i++) {
               C_94760802 x = pa.get(i);
               C_94760802 y = pb.get(i);
               if (!sameBoxes(x, y)) {
                  return a.getClass().getSimpleName() + ": part " + i + " boxes";
               }

               List<C_94760802> kx = x.f_81293605;
               List<C_94760802> ky = y.f_81293605;
               int nx = kx == null ? 0 : kx.size();
               int ny = ky == null ? 0 : ky.size();
               if (nx != ny) {
                  return a.getClass().getSimpleName() + ": part " + i + " children";
               }

               for (int k = 0; k < nx; k++) {
                  if (pa.indexOf(kx.get(k)) != pb.indexOf(ky.get(k)) || pa.indexOf(kx.get(k)) < 0) {
                     return a.getClass().getSimpleName() + ": part " + i + " child " + k;
                  }
               }

               o.add(x);
               c.add(y);
            }

            return null;
         }
      } else {
         return "model " + (a == null ? null : a.getClass().getName()) + " and its copy differ";
      }
   }

   private static boolean sameBoxes(C_94760802 x, C_94760802 y) {
      List<C_67186370> bx = x.f_14203554;
      List<C_67186370> by = y.f_14203554;
      if (bx.size() != by.size()) {
         return false;
      } else {
         for (int i = 0; i < bx.size(); i++) {
            C_92437228[] qx = ((ModelBoxAccessor)bx.get(i)).aetheris$quads();
            C_92437228[] qy = ((ModelBoxAccessor)by.get(i)).aetheris$quads();
            if (qx.length != qy.length) {
               return false;
            }

            for (int q = 0; q < qx.length; q++) {
               C_86833787[] vx = qx[q].f_80781794;
               C_86833787[] vy = qy[q].f_80781794;
               if (vx.length != vy.length) {
                  return false;
               }

               for (int v = 0; v < vx.length; v++) {
                  if (Double.doubleToRawLongBits(vx[v].f_43016045.f_96140729) != Double.doubleToRawLongBits(vy[v].f_43016045.f_96140729)
                     || Double.doubleToRawLongBits(vx[v].f_43016045.f_95060918) != Double.doubleToRawLongBits(vy[v].f_43016045.f_95060918)
                     || Double.doubleToRawLongBits(vx[v].f_43016045.f_88390642) != Double.doubleToRawLongBits(vy[v].f_43016045.f_88390642)
                     || Float.floatToRawIntBits(vx[v].f_28906906) != Float.floatToRawIntBits(vy[v].f_28906906)
                     || Float.floatToRawIntBits(vx[v].f_73934170) != Float.floatToRawIntBits(vy[v].f_73934170)) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   static void sync() {
      int changes = ModelBake.changes();
      if (changes != synced) {
         synced = changes;
         int gen = ModelBake.generation();
         C_94760802[] o = origins;
         C_94760802[] c = copies;

         for (int i = 0; i < o.length; i++) {
            ArcModelPart a = (ArcModelPart)o[i];
            ArcModelPart b = (ArcModelPart)c[i];
            if (a.aetheris$arcGen() == gen) {
               b.aetheris$setArcModel(a.aetheris$arcModel(), gen);
            } else {
               b.aetheris$setArcModel(0, 0);
            }
         }
      }
   }
}
