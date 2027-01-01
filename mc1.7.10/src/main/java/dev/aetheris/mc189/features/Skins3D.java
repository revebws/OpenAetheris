package dev.aetheris.mc189.features;

import dev.aetheris.mc189.mixin.skins3d.SkinPixelsAccessor;
import dev.aetheris.mc189.skin3d.SolidSkin;
import dev.aetheris.mc189.skin3d.SolidSkins;
import dev.aetheris.module.Skins3DModule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_63022874;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_94760802;

public final class Skins3D extends Skins3DModule {
   private static C_82280655 changed;
   private static C_94760802 own;
   private final SolidSkins skins = SolidSkins.GAME;
   private List<C_23527099> drawn = new ArrayList<>();
   private final List<Skins3DModule.Near<C_23527099>> near = new ArrayList<>();

   public Skins3D() {
      this.hand.visibleWhen(() -> false);
   }

   public static void begin(C_82280655 model, C_23527099 player) {
      end();
      SolidSkin skin = ((SolidSkin.Wearer)player).aetheris$solid();
      if (skin != null && !skin.freed()) {
         own = skin.into(model);
         changed = model;
      }
   }

   public static void end() {
      if (changed != null) {
         changed.f_30250628 = own;
         changed = null;
         own = null;
      }
   }

   public void tick(Minecraft mc) {
      C_42232651 camera = mc.f_63700667;
      if (this.isEnabled() && mc.f_26407825 != null && camera != null) {
         this.skins.tick();
         this.near.clear();
         double range = this.distance.get();

         for (Object p : mc.f_26407825.f_51003174) {
            if (p instanceof C_23527099 player && !player.m_69151229()) {
               double away = player.m_22973163(camera);
               C_63022874 picture = away > range ? null : picture(mc, player);
               int faces = picture == null ? -2 : this.skins.faces(picture, false);
               if (faces != -2) {
                  this.near.add(new Skins3DModule.Near<>(player, away, faces, ((SolidSkin.Wearer)p).aetheris$solid() != null));
               }
            }
         }

         Skins3DModule.Choice<C_23527099> choice = this.choose(this.near, 16384);

         for (C_23527099 px : choice.toMake()) {
            this.skins.make(picture(mc, px), false);
         }

         List<C_23527099> now = new ArrayList<>(choice.drawn());

         for (C_23527099 px : now) {
            this.skins.use(picture(mc, px), false);
         }

         for (C_23527099 px : this.drawn) {
            if (!choice.drawn().contains(px)) {
               ((SolidSkin.Wearer)px).aetheris$solid(null);
            }
         }

         for (C_23527099 pxx : now) {
            ((SolidSkin.Wearer)pxx).aetheris$solid(this.skins.get(picture(mc, pxx), false, 65536));
         }

         this.drawn = now;
         this.near.clear();
      } else {
         this.flat();
      }
   }

   private void flat() {
      for (C_23527099 p : this.drawn) {
         ((SolidSkin.Wearer)p).aetheris$solid(null);
      }

      if (!this.drawn.isEmpty()) {
         this.drawn = new ArrayList<>();
      }

      this.skins.clear();
   }

   private static C_63022874 picture(Minecraft mc, C_23527099 player) {
      return player.m_86683302()
            && mc.m_65924382().m_17123242(player.m_68930603()) instanceof C_63022874 picture
            && ((SkinPixelsAccessor)picture).aetheris$pixels() != null
         ? picture
         : null;
   }

   public int count() {
      return this.drawn.size();
   }
}
