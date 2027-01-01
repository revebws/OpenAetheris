package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.Rainbow;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.game.Game;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GL11;

public final class BlockOverlay extends Module {
   private static final int PIECES = 8;
   public final BooleanSetting side = this.add(new BooleanSetting("side", "Only the side you look at", false))
      .describe("Leaves out the other sides of the block.");
   public final BooleanSetting outline = this.add(new BooleanSetting("outline", "Outline", true));
   public final ColorSetting outlineColor = this.add(new ColorSetting("outlineColor", "Outline color", 1711276032, true));
   public final BooleanSetting gradient = this.add(new BooleanSetting("gradient", "Rainbow gradient", false))
      .describe("All colors of the rainbow along the outline. How strong and how opaque they are comes from Outline color.");
   public final SliderSetting gradientSpeed = this.add(new SliderSetting("gradientSpeed", "Gradient speed", 25.0, 0.0, 100.0, 1.0))
      .describe("How fast the colors run along the outline. At 0 they stand still.");
   public final SliderSetting width = this.add(new SliderSetting("width", "Outline width", 2.0, 1.0, 6.0, 0.5).suffix(" px"));
   public final BooleanSetting fill = this.add(new BooleanSetting("fill", "Fill", true));
   public final ColorSetting fillColor = this.add(new ColorSetting("fillColor", "Fill color", 654311423, true));

   public BlockOverlay() {
      super("blockoverlay", "Block Overlay", "Color and width of the outline on the block you look at.", Category.VISUAL, false);
      this.outlineColor.visibleWhen(this.outline::get);
      this.gradient.visibleWhen(this.outline::get);
      this.gradientSpeed.visibleWhen(() -> this.outline.get() && this.gradient.get());
      this.width.visibleWhen(this.outline::get);
      this.fillColor.visibleWhen(this.fill::get);
   }

   public void draw(C_82690114 box) {
      if (!this.isEnabled()) {
         Game.edges(box);
      } else {
         C_24654288 aimed = Minecraft.m_20213497().f_81460813;
         C_28786548 face = this.side.get() && aimed != null ? Game.side(aimed) : null;
         if (this.fill.get()) {
            color(this.fillColor.get());
            if (face == null) {
               fillBox(box);
            } else {
               face(box, face, 7);
            }
         }

         if (this.outline.get()) {
            GL11.glLineWidth(this.width.getFloat());
            color(this.outlineColor.get());
            if (this.gradient.get()) {
               this.gradient(box, face);
            } else if (face == null) {
               Game.edges(box);
            } else {
               face(box, face, 2);
            }
         }

         GL11.glLineWidth(2.0F);
         C_37925375.m_64365553(0.0F, 0.0F, 0.0F, 0.4F);
      }
   }

   public int color(double x, double y, double z) {
      return Rainbow.at(this.outlineColor.get(), Rainbow.round((x + y + z) / 3.0 - Rainbow.turn(this.gradientSpeed.getInt())));
   }

   private void gradient(C_82690114 b, C_28786548 side) {
      byte var10000;
      if (side == null) {
         var10000 = -1;
      } else {
         switch (side) {
            case f_22873477:
               var10000 = 0;
               break;
            case f_13837784:
               var10000 = 1;
               break;
            case f_49145803:
               var10000 = 2;
               break;
            case f_59813843:
               var10000 = 3;
               break;
            case f_85894169:
               var10000 = 4;
               break;
            case f_69435489:
               var10000 = 5;
               break;
            default:
               throw new MatchException(null, null);
         }
      }

      int only = var10000;
      double[] at = new double[3];
      C_96603444 t = C_96603444.m_23865043();
      C_93396801 w = t.m_74061400();
      C_37925375.m_10475227(7425);
      w.m_90389466(1, C_90362304.f_58409821);

      for (int axis = 0; axis < 3; axis++) {
         int second = (axis + 1) % 3;
         int third = (axis + 2) % 3;

         for (int edge = 0; edge < 4; edge++) {
            if (only < 0 || only == second * 2 + (edge & 1) || only == third * 2 + (edge >> 1)) {
               at[second] = edge & 1;
               at[third] = edge >> 1;

               for (int i = 0; i < 16; i++) {
                  at[axis] = (i + 1) / 2 / 8.0;
                  int c = this.color(at[0], at[1], at[2]);
                  w.m_07150154(
                        b.f_87518512 + (b.f_89130367 - b.f_87518512) * at[0],
                        b.f_80314167 + (b.f_98553650 - b.f_80314167) * at[1],
                        b.f_85940458 + (b.f_24562106 - b.f_85940458) * at[2]
                     )
                     .m_78017585(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, c >>> 24)
                     .m_27858740();
               }
            }
         }
      }

      t.m_70070273();
      C_37925375.m_10475227(7424);
      C_37925375.m_46595713();
   }

   private static void color(int argb) {
      C_37925375.m_64365553((argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F, (argb >>> 24) / 255.0F);
   }

   private static void face(C_82690114 b, C_28786548 side, int mode) {
      C_96603444 t = C_96603444.m_23865043();
      C_93396801 w = t.m_74061400();
      w.m_90389466(mode, C_90362304.f_63729920);
      switch (side) {
         case f_22873477:
            corners(
               w,
               b.f_87518512,
               b.f_80314167,
               b.f_85940458,
               b.f_87518512,
               b.f_80314167,
               b.f_24562106,
               b.f_87518512,
               b.f_98553650,
               b.f_24562106,
               b.f_87518512,
               b.f_98553650,
               b.f_85940458
            );
            break;
         case f_13837784:
            corners(
               w,
               b.f_89130367,
               b.f_80314167,
               b.f_85940458,
               b.f_89130367,
               b.f_98553650,
               b.f_85940458,
               b.f_89130367,
               b.f_98553650,
               b.f_24562106,
               b.f_89130367,
               b.f_80314167,
               b.f_24562106
            );
            break;
         case f_49145803:
            corners(
               w,
               b.f_87518512,
               b.f_80314167,
               b.f_85940458,
               b.f_89130367,
               b.f_80314167,
               b.f_85940458,
               b.f_89130367,
               b.f_80314167,
               b.f_24562106,
               b.f_87518512,
               b.f_80314167,
               b.f_24562106
            );
            break;
         case f_59813843:
            corners(
               w,
               b.f_87518512,
               b.f_98553650,
               b.f_85940458,
               b.f_87518512,
               b.f_98553650,
               b.f_24562106,
               b.f_89130367,
               b.f_98553650,
               b.f_24562106,
               b.f_89130367,
               b.f_98553650,
               b.f_85940458
            );
            break;
         case f_85894169:
            corners(
               w,
               b.f_87518512,
               b.f_80314167,
               b.f_85940458,
               b.f_87518512,
               b.f_98553650,
               b.f_85940458,
               b.f_89130367,
               b.f_98553650,
               b.f_85940458,
               b.f_89130367,
               b.f_80314167,
               b.f_85940458
            );
            break;
         case f_69435489:
            corners(
               w,
               b.f_87518512,
               b.f_80314167,
               b.f_24562106,
               b.f_89130367,
               b.f_80314167,
               b.f_24562106,
               b.f_89130367,
               b.f_98553650,
               b.f_24562106,
               b.f_87518512,
               b.f_98553650,
               b.f_24562106
            );
      }

      t.m_70070273();
   }

   private static void corners(C_93396801 w, double... p) {
      for (int i = 0; i < p.length; i += 3) {
         w.m_07150154(p[i], p[i + 1], p[i + 2]).m_27858740();
      }
   }

   private static void fillBox(C_82690114 b) {
      C_96603444 t = C_96603444.m_23865043();
      C_93396801 w = t.m_74061400();
      w.m_90389466(7, C_90362304.f_63729920);
      w.m_07150154(b.f_87518512, b.f_80314167, b.f_85940458).m_27858740();
      w.m_07150154(b.f_89130367, b.f_80314167, b.f_85940458).m_27858740();
      w.m_07150154(b.f_89130367, b.f_80314167, b.f_24562106).m_27858740();
      w.m_07150154(b.f_87518512, b.f_80314167, b.f_24562106).m_27858740();
      w.m_07150154(b.f_87518512, b.f_98553650, b.f_85940458).m_27858740();
      w.m_07150154(b.f_87518512, b.f_98553650, b.f_24562106).m_27858740();
      w.m_07150154(b.f_89130367, b.f_98553650, b.f_24562106).m_27858740();
      w.m_07150154(b.f_89130367, b.f_98553650, b.f_85940458).m_27858740();
      w.m_07150154(b.f_87518512, b.f_80314167, b.f_85940458).m_27858740();
      w.m_07150154(b.f_87518512, b.f_98553650, b.f_85940458).m_27858740();
      w.m_07150154(b.f_89130367, b.f_98553650, b.f_85940458).m_27858740();
      w.m_07150154(b.f_89130367, b.f_80314167, b.f_85940458).m_27858740();
      w.m_07150154(b.f_87518512, b.f_80314167, b.f_24562106).m_27858740();
      w.m_07150154(b.f_89130367, b.f_80314167, b.f_24562106).m_27858740();
      w.m_07150154(b.f_89130367, b.f_98553650, b.f_24562106).m_27858740();
      w.m_07150154(b.f_87518512, b.f_98553650, b.f_24562106).m_27858740();
      w.m_07150154(b.f_87518512, b.f_80314167, b.f_85940458).m_27858740();
      w.m_07150154(b.f_87518512, b.f_80314167, b.f_24562106).m_27858740();
      w.m_07150154(b.f_87518512, b.f_98553650, b.f_24562106).m_27858740();
      w.m_07150154(b.f_87518512, b.f_98553650, b.f_85940458).m_27858740();
      w.m_07150154(b.f_89130367, b.f_80314167, b.f_85940458).m_27858740();
      w.m_07150154(b.f_89130367, b.f_98553650, b.f_85940458).m_27858740();
      w.m_07150154(b.f_89130367, b.f_98553650, b.f_24562106).m_27858740();
      w.m_07150154(b.f_89130367, b.f_80314167, b.f_24562106).m_27858740();
      t.m_70070273();
   }
}
