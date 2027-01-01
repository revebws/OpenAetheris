package dev.aetheris.mc189.features;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.CpuAb;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.mixin.fixes.PlayerEntryAccessor;
import dev.aetheris.mc189.mixin.fixes.PlayerSkinsAccessor;
import dev.aetheris.mc189.mixin.skins3d.SkinPixelsAccessor;
import dev.aetheris.mc189.skin3d.SolidSkin;
import dev.aetheris.mc189.skin3d.SolidSkins;
import dev.aetheris.module.Skins3DModule;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_63022874;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_88812351;
import net.minecraft.unmapped.C_94760802;
import net.minecraft.unmapped.C_97147141;

public final class Skins3D extends Skins3DModule {
   private static C_06682593 changed;
   private static final C_94760802[] OWN = new C_94760802[6];
   private static final boolean DIAG = Boolean.getBoolean("aetheris.diag.skins3d");
   private static boolean left;
   private final SolidSkins skins = SolidSkins.GAME;
   private int reported;
   private List<C_23527099> drawn = new ArrayList<>();
   private final List<Skins3DModule.Near<C_23527099>> near = new ArrayList<>();

   public static SolidSkin worn(C_23527099 player) {
      SolidSkin skin = left ? null : ((SolidSkin.Wearer)player).aetheris$solid();
      return skin != null && !skin.freed() ? skin : null;
   }

   public static boolean solid(C_82280655 model) {
      return changed == model;
   }

   public static void begin(C_06682593 model, C_23527099 player) {
      if (changed != null) {
         end();
      }

      SolidSkin skin = worn(player);
      if (skin != null) {
         skin.into(model, OWN);
         changed = model;
      }
   }

   public static void beginArm(C_06682593 model, C_23527099 player) {
      if (Features.SKINS_3D.hand.get()) {
         begin(model, player);
      } else if (changed != null) {
         end();
      }
   }

   public static void pair(boolean with) {
      left = !with;
   }

   public static void end() {
      if (changed != null) {
         SolidSkin.put(changed, OWN);
         changed = null;
      }
   }

   public void tick(Minecraft mc) {
      C_42232651 camera = mc.m_67314413();
      if ((this.isEnabled() || CpuAb.SKINS3D) && mc.f_26407825 != null && camera != null) {
         this.skins.tick();
         this.near.clear();
         double range = this.distance.get();

         for (C_40996800 p : mc.f_26407825.f_51003174) {
            if (p instanceof C_23527099 player && !p.m_69151229() && !p.m_13836848() && layered(p)) {
               double away = p.m_22973163(camera);
               if (away <= range) {
                  C_63022874 picture = picture(mc, player);
                  int faces = picture == null ? -2 : this.skins.faces(picture, slim(player));
                  if (faces != -2) {
                     this.near.add(new Skins3DModule.Near<>(player, away, faces, ((SolidSkin.Wearer)p).aetheris$solid() != null));
                  }
               }
            }
         }

         Skins3DModule.Choice<C_23527099> choice = this.choose(this.near, budget());

         for (C_23527099 px : choice.toMake()) {
            this.skins.make(picture(mc, px), slim(px));
         }

         List<C_23527099> now = new ArrayList<>(choice.drawn());

         for (C_23527099 px : now) {
            this.skins.use(picture(mc, px), slim(px));
         }

         for (C_23527099 px : this.drawn) {
            if (!choice.drawn().contains(px)) {
               ((SolidSkin.Wearer)px).aetheris$solid(null);
            }
         }

         for (C_23527099 pxx : now) {
            ((SolidSkin.Wearer)pxx).aetheris$solid(this.skins.get(picture(mc, pxx), slim(pxx), 65536));
         }

         this.drawn = now;
         this.near.clear();
         if (DIAG) {
            this.report();
         }
      } else {
         this.flat();
      }
   }

   private static int budget() {
      return CompatRecorder.full() && !CompatRecorder.deferAvailable() ? 65536 : 16384;
   }

   private void report() {
      int[] sizes = this.skins.sizes();
      if (sizes.length > this.reported) {
         this.reported = sizes.length;
         Arrays.sort(sizes);
         AetherisClient.LOGGER
            .info(
               "[3D skins] {} skins, faces: least {}, median {}, most {}, all {}",
               sizes.length,
               sizes[0],
               sizes[sizes.length / 2],
               sizes[sizes.length - 1],
               Arrays.stream(sizes).sum()
            );
      }
   }

   private void flat() {
      if (!this.drawn.isEmpty()) {
         for (C_23527099 p : this.drawn) {
            ((SolidSkin.Wearer)p).aetheris$solid(null);
         }

         this.drawn = new ArrayList<>();
      }

      this.skins.clear();
   }

   private static boolean layered(C_40996800 player) {
      for (C_88812351 part : C_88812351.values()) {
         if (part != C_88812351.f_22798232 && player.m_05104748(part)) {
            return true;
         }
      }

      return false;
   }

   private static boolean slim(C_23527099 player) {
      return "slim".equals(player.m_63406370());
   }

   private static C_63022874 picture(Minecraft mc, C_23527099 player) {
      C_97147141 entry = ((PlayerEntryAccessor)player).aetheris$entry();
      C_22168528 skin = entry == null ? null : ((PlayerSkinsAccessor)entry).aetheris$skin();
      return (skin == null ? null : mc.m_65924382().m_17123242(skin)) instanceof C_63022874 picture && ((SkinPixelsAccessor)picture).aetheris$pixels() != null
         ? picture
         : null;
   }

   public boolean has(C_23527099 player) {
      return this.drawn.contains(player);
   }

   public int count() {
      return this.drawn.size();
   }
}
