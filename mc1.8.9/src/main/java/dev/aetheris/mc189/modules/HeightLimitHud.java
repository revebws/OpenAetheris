package dev.aetheris.mc189.modules;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.StoredFile;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.module.HeightLimits;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_97595263;

public final class HeightLimitHud extends PvpHud {
   private static final int ANSWER = 30;
   private static final int EVERY = 20;
   private final EnumSetting<HeightLimitHud.Show> show = this.add(new EnumSetting<>("show", "Show", HeightLimitHud.Show.BOTH));
   private final BooleanSetting showLabel = this.add(new BooleanSetting("showLabel", "Show label", true));
   private final BooleanSetting unknown = this.add(new BooleanSetting("unknown", "Your height when unknown", true))
      .describe("On a map whose limit is not known yet, the height you stand at is shown.");
   private final SliderSetting near = this.add(new SliderSetting("near", "Near from", 15.0, 0.0, 64.0, 1.0).suffix(" blocks"));
   private final ColorSetting nearColor = this.add(new ColorSetting("nearColor", "Near color", -19372, false)).visibleWhen(() -> this.near.getInt() > 0);
   private final SliderSetting close = this.add(new SliderSetting("close", "Very near from", 5.0, 0.0, 64.0, 1.0).suffix(" blocks"));
   private final ColorSetting closeColor = this.add(new ColorSetting("closeColor", "Very near color", -35185, false))
      .visibleWhen(() -> this.close.getInt() > 0);
   private final HeightLimits limits = new HeightLimits();
   private StoredFile file;
   private String map;
   private int here = -1;
   private int ticks;
   private C_32594356 tried;
   private int triedAt;
   private int limit = -1;
   private int left;
   private int height;
   private String label = "";
   private String value = "";
   private int valueColor;

   HeightLimitHud() {
      super(
         "height_limit",
         "Height Limit",
         "Blocks left up to the build limit of the map. It learns the limit when the server refuses a block that is too high. Some servers may not like such displays.",
         Anchor.TOP_LEFT,
         0.01F,
         0.2F
      );
   }

   @Override
   void clearSession() {
      super.clearSession();
      this.map = null;
      this.here = -1;
      this.tried = null;
      this.limit = -1;
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.ticks++;
      if (this.map == null && this.ticks % 20 == 0) {
         this.map = named(mc);
         if (this.map != null) {
            this.read();
            if (this.here >= 0) {
               this.learned(this.limits.refused(server(mc), this.map, this.here));
            }
         }
      }

      if (this.tried != null && this.ticks - this.triedAt > 30) {
         if (mc.f_26407825.m_09893682(this.tried) && !mc.f_26407825.m_64558657(this.tried)) {
            if (this.map != null) {
               this.learned(this.limits.allowed(server(mc), this.map, this.tried.m_62825721()));
            } else if (this.here <= this.tried.m_62825721()) {
               this.here = -1;
            }
         }

         this.tried = null;
      }

      this.limit = this.map == null ? this.here : this.limits.of(server(mc), this.map);
      this.height = C_45510667.m_80489169(player.f_31030949 - Game.overFeet(player) + 0.001);
      this.left = Math.max(0, this.limit - this.height);
   }

   @Override
   boolean hasContent() {
      return this.limit >= 0 || this.unknown.get();
   }

   public void placing(Minecraft mc, C_88708284 held, C_32594356 at, C_28786548 side) {
      if (this.isEnabled() && held != null && held.m_23235460() instanceof C_71827890) {
         this.tried = mc.f_26407825.m_77852500(at).m_41958956().m_46234029(mc.f_26407825, at) ? at : at.m_39481470(side);
         this.triedAt = this.ticks;
      }
   }

   public void line(Minecraft mc, String text) {
      if (this.tried != null && this.ticks - this.triedAt <= 30 && HeightLimits.refuses(text)) {
         int y = this.tried.m_62825721();
         this.tried = null;
         if (this.map == null) {
            this.here = this.here < 0 ? y : Math.min(this.here, y);
         } else {
            this.learned(this.limits.refused(server(mc), this.map, y));
         }
      }
   }

   private void read() {
      if (this.file == null) {
         this.file = new StoredFile(AetherisCore.get().config.getFile().toAbsolutePath().getParent().resolve("height-limits.json"));
         JsonObject kept = this.file.readJson(1);
         if (kept != null) {
            this.limits.load(kept);
         }
      }
   }

   private void learned(boolean news) {
      if (news) {
         this.file.writeLater(new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)this.limits.toJson()));
      }
   }

   private static String server(Minecraft mc) {
      C_91543234 s = mc.m_73689431();
      return Servers.testHypixel
         ? "test"
         : (s != null && s.f_01631523 != null ? (Servers.onHypixel(mc) ? Servers.key("hypixel.net") : Servers.key(s.f_01631523)) : "local");
   }

   private static String named(Minecraft mc) {
      C_30593188 sidebar = mc.f_26407825.m_63054104().m_63794212(1);
      if (sidebar != null) {
         for (C_25287165 s : sidebar.m_41012787().m_58722273(sidebar)) {
            if (s.m_94164059() != null) {
               String name = HeightLimits.map(C_97595263.m_12027240(sidebar.m_41012787().m_42132668(s.m_94164059()), s.m_94164059()));
               if (name != null) {
                  return name;
               }
            }
         }
      }

      return null;
   }

   public String shown() {
      return (this.label + " " + this.value).trim();
   }

   public int limit() {
      return this.limit;
   }

   @Override
   public void update(HudCanvas canvas) {
      boolean example = !this.ready || !this.hasContent();
      if (!example || isEditorPreview()) {
         int limit = example ? 100 : this.limit;
         int left = example ? 33 : this.left;
         int height = example ? 67 : this.height;
         boolean own = limit < 0 || this.show.get() == HeightLimitHud.Show.HEIGHT_LEFT || this.show.get() == HeightLimitHud.Show.HEIGHT;
         this.label = !this.showLabel.get() ? "" : (own ? "Height" : "Height limit");
         String var10001;
         if (limit < 0) {
            var10001 = Integer.toString(height);
         } else {
            switch ((HeightLimitHud.Show)this.show.get()) {
               case LEFT:
                  var10001 = left + " left";
                  break;
               case LIMIT:
                  var10001 = Integer.toString(limit);
                  break;
               case BOTH:
                  var10001 = limit + " (" + left + " left)";
                  break;
               case HEIGHT_LEFT:
                  var10001 = height + " (" + left + " left)";
                  break;
               case HEIGHT:
                  var10001 = height + " / " + limit;
                  break;
               default:
                  throw new MatchException(null, null);
            }
         }

         this.value = var10001;
         this.valueColor = limit < 0
            ? this.textColor.get()
            : (
               this.close.getInt() > 0 && left <= this.close.getInt()
                  ? this.closeColor.get()
                  : (this.near.getInt() > 0 && left <= this.near.getInt() ? this.nearColor.get() : this.textColor.get())
            );
         int gap = this.label.isEmpty() ? 0 : canvas.textWidth(this.label) + 6;
         this.getElement().setSize(gap + canvas.textWidth(this.value) + 8, canvas.fontHeight() + 8);
      }
   }

   @Override
   void drawContent(HudCanvas canvas) {
      float x = 4.0F;
      if (!this.label.isEmpty()) {
         this.text(canvas, this.label, x, 4.0F, this.textColor.get());
         x += canvas.textWidth(this.label) + 6;
      }

      this.text(canvas, this.value, x, 4.0F, this.valueColor);
   }

   private static enum Show {
      LEFT("Blocks left"),
      LIMIT("Limit"),
      BOTH("Limit and blocks left"),
      HEIGHT_LEFT("Your height and blocks left"),
      HEIGHT("Your height and limit");

      private final String label;

      private Show(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
