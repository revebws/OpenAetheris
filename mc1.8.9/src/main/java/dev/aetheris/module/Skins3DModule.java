package dev.aetheris.module;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.SliderSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Skins3DModule extends Module {
   public static final int FACES = 65536;
   public static final int FACES_INTEGRATED = 16384;
   public static final int NEW_PER_TICK = 2;
   static final double KEEP = 1.0;
   public final SliderSetting distance = this.add(new SliderSetting("distance", "Distance", 16.0, 4.0, 32.0, 4.0).valueText(v -> (int)v + " blocks"))
      .describe("Players farther away keep the flat layer. In a crowd the nearest players come first.");
   public final BooleanSetting hand = this.add(new BooleanSetting("hand", "Your own hand", true)).describe("Also the sleeve in first person.");

   public Skins3DModule() {
      super("skins3d", "3D Skins", "Hats, jackets and sleeves of players' skins stand out instead of lying flat.", Category.VISUAL, false);
   }

   public <P> Skins3DModule.Choice<P> choose(List<Skins3DModule.Near<P>> players, int budget) {
      List<Skins3DModule.Near<P>> near = new ArrayList<>();

      for (Skins3DModule.Near<P> p : players) {
         if (p.rank() <= this.distance.get() - 1.0) {
            near.add(p);
         }
      }

      near.sort(Comparator.comparingDouble(Skins3DModule.Near::rank));
      Set<P> drawn = new HashSet<>();
      List<P> toMake = new ArrayList<>();
      int left = budget;

      for (Skins3DModule.Near<P> px : near) {
         if (px.faces < 0) {
            if (toMake.size() < 2) {
               toMake.add(px.player);
            }
         } else {
            if (px.faces > left) {
               break;
            }

            left -= px.faces;
            drawn.add(px.player);
         }
      }

      return new Skins3DModule.Choice<>(drawn, toMake);
   }

   public record Choice<P>(Set<P> drawn, List<P> toMake) {
   }

   public record Near<P>(P player, double distance, int faces, boolean had) {
      private double rank() {
         return this.had ? this.distance - 1.0 : this.distance;
      }
   }
}
