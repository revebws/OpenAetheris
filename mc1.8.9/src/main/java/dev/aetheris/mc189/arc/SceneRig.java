package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.mixin.arcentity.RendererLivingEntityLayersAccessor;
import dev.aetheris.mc189.perf.mixin.tickscene.LayerArmorBaseSceneAccessor;
import dev.aetheris.mc189.perf.mixin.tickscene.ModelPlayerSceneAccessor;
import dev.aetheris.mc189.skin3d.SolidSkin;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_12714726;
import net.minecraft.unmapped.C_19986834;
import net.minecraft.unmapped.C_27290461;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_42537896;
import net.minecraft.unmapped.C_42875126;
import net.minecraft.unmapped.C_50148095;
import net.minecraft.unmapped.C_52013671;
import net.minecraft.unmapped.C_53169103;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_86719536;
import net.minecraft.unmapped.C_94760802;

final class SceneRig {
   private static final List<SceneRig> RIGS = new ArrayList<>();
   static final int LEFT_OUT = -2;
   private static final byte[] SOLID = new byte[]{13, 2, 4, 3, 6, 5};
   private static final byte[] SOLID_SLIM = new byte[]{13, 2, 8, 7, 6, 5};
   final C_53593123<?> render;
   final boolean ok;
   final boolean player;
   final boolean slim;
   final float scale;
   private final C_94760802[] parts;
   private final byte[] bones;
   private final C_36076665 model;
   private final Object[] layers;
   boolean old;

   static SceneRig of(C_53593123<?> render) {
      for (int i = 0; i < RIGS.size(); i++) {
         SceneRig r = RIGS.get(i);
         if (r.render == render) {
            return r;
         }
      }

      SceneRig r = new SceneRig(render);
      RIGS.add(r);
      return r;
   }

   static void renew() {
      for (int i = 0; i < RIGS.size(); i++) {
         SceneRig r = RIGS.get(i);
         if (r.model != null && !r.asMade()) {
            r.old = true;
            RIGS.set(i, new SceneRig(r.render));
         }
      }
   }

   private boolean asMade() {
      List<?> now = ((RendererLivingEntityLayersAccessor)this.render).aetheris$arcLayers();
      if (((C_71252617)this.render).m_90068197() == this.model && now.size() == this.layers.length) {
         for (int i = 0; i < this.layers.length; i++) {
            if (now.get(i) != this.layers[i]) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private SceneRig(C_53593123<?> render) {
      this.render = render;
      boolean living = render instanceof C_71252617;
      this.model = living ? ((C_71252617)render).m_90068197() : null;
      this.layers = living ? ((RendererLivingEntityLayersAccessor)render).aetheris$arcLayers().toArray() : null;
      this.player = render.getClass() == C_34859172.class;
      this.scale = this.player ? 0.9375F : 1.0F;
      this.slim = this.player
         && render instanceof C_34859172
         && ((C_34859172)render).m_01101980().getClass() == C_06682593.class
         && ((ModelPlayerSceneAccessor)((C_34859172)render).m_01101980()).aetheris$sceneSlim();
      List<C_94760802> p = new ArrayList<>();
      List<Integer> b = new ArrayList<>();
      String why = this.player ? player((C_34859172)render, p, b) : (render.getClass() == C_27290461.class ? stand((C_27290461)render) : "class");
      if (why == null) {
         why = SceneClasses.foreignMixin();
      }

      if (why != null) {
         AetherisClient.LOGGER.info("[tickscene] {}: recorded every frame ({})", render.getClass().getSimpleName(), why);
      }

      this.ok = why == null;
      this.parts = p.toArray(new C_94760802[0]);
      this.bones = new byte[b.size()];

      for (int i = 0; i < this.bones.length; i++) {
         this.bones[i] = (byte)b.get(i).intValue();
      }
   }

   int bone(int model, SolidSkin skin) {
      for (int i = 0; i < this.parts.length; i++) {
         if (ModelBake.baked(this.parts[i]) == model) {
            return this.bones[i];
         }
      }

      if (skin != null) {
         byte[] b = this.slim ? SOLID_SLIM : SOLID;

         for (int ix = 0; ix < b.length; ix++) {
            if (ModelBake.baked(skin.part(ix)) == model) {
               return b[ix];
            }
         }
      }

      return -1;
   }

   private static boolean layers(C_53593123<?> render, Class<?>... classes) {
      List<?> l = ((RendererLivingEntityLayersAccessor)render).aetheris$arcLayers();
      if (l.size() != classes.length) {
         return false;
      } else {
         for (int i = 0; i < classes.length; i++) {
            Class<?> c = l.get(i).getClass();
            if (c != classes[i] && (classes[i] != C_19986834.class || !standArmour(c))) {
               return false;
            }
         }

         return true;
      }
   }

   private static boolean standArmour(Class<?> c) {
      return c.getSuperclass() == C_19986834.class && c.getName().startsWith(C_27290461.class.getName() + "$");
   }

   private static String player(C_34859172 r, List<C_94760802> p, List<Integer> b) {
      C_36076665 main = r.m_01101980();
      if (main.getClass() != C_06682593.class) {
         return "model " + main.getClass().getName();
      } else if (!layers(r, C_19986834.class, C_42537896.class, C_52013671.class, C_12714726.class, C_86719536.class, C_50148095.class)) {
         return "layers";
      } else {
         C_06682593 m = (C_06682593)main;
         boolean slim = ((ModelPlayerSceneAccessor)m).aetheris$sceneSlim();
         biped(m, slim, p, b);
         add(p, b, m.f_08571954, 2);
         add(p, b, m.f_44236273, slim ? 7 : 3);
         add(p, b, m.f_22594474, slim ? 8 : 4);
         add(p, b, m.f_41496863, 5);
         add(p, b, m.f_35872832, 6);
         add(p, b, ((ModelPlayerSceneAccessor)m).aetheris$sceneCape(), 12);
         add(p, b, ((ModelPlayerSceneAccessor)m).aetheris$sceneEars(), -2);
         return armour(r, C_82280655.class, p, b);
      }
   }

   private static String stand(C_27290461 r) {
      if (r.m_98103645().getClass() != C_42875126.class) {
         return "model " + r.m_98103645().getClass().getName();
      } else {
         return !layers(r, C_19986834.class, C_42537896.class, C_50148095.class) ? "layers" : armour(r, C_53169103.class, null, null);
      }
   }

   private static String armour(C_71252617<?> r, Class<?> model, List<C_94760802> p, List<Integer> b) {
      var l = (C_02954055 & LayerArmorBaseSceneAccessor)((RendererLivingEntityLayersAccessor)r).aetheris$arcLayers().get(0);
      C_36076665[] both = new C_36076665[]{l.aetheris$sceneLeggings(), l.aetheris$sceneArmour()};

      for (C_36076665 m : both) {
         if (m.getClass() != model) {
            return "armour model " + m.getClass().getName();
         }

         if (p != null) {
            biped((C_82280655)m, false, p, b);
         }
      }

      return null;
   }

   private static void biped(C_82280655 m, boolean slim, List<C_94760802> p, List<Integer> b) {
      add(p, b, m.f_82157217, 1);
      add(p, b, m.f_30250628, 13);
      add(p, b, m.f_07735729, 2);
      add(p, b, m.f_05228680, slim ? 7 : 3);
      add(p, b, m.f_24290848, slim ? 8 : 4);
      add(p, b, m.f_61082756, 5);
      add(p, b, m.f_06162269, 6);
   }

   private static void add(List<C_94760802> p, List<Integer> b, C_94760802 part, int bone) {
      p.add(part);
      b.add(bone);
   }
}
