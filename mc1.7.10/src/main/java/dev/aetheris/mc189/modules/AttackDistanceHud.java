package dev.aetheris.mc189.modules;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplayClock;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_25850426;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;

final class AttackDistanceHud extends PvpHud {
   private final BooleanSetting playersOnly = this.add(new BooleanSetting("playersOnly", "Players only", true));
   private final EnumSetting<AttackDistanceHud.Format> format = this.add(new EnumSetting<>("format", "Format", AttackDistanceHud.Format.BLOCKS));
   private final SliderSetting precision = this.add(new SliderSetting("precision", "Decimal places", 2.0, 1.0, 3.0, 1.0));
   private final BooleanSetting brackets = this.add(new BooleanSetting("brackets", "Show brackets", false));
   private final BooleanSetting showPlayer = this.add(new BooleanSetting("showPlayer", "Show player name", false));
   private final SliderSetting linger = this.add(new SliderSetting("linger", "Display time", 3.0, 0.5, 10.0, 0.5).suffix(" s"));
   private final BooleanSetting timer = this.add(new BooleanSetting("timer", "Time remaining bar", false));
   private final BooleanSetting hideIdle = this.add(new BooleanSetting("hideIdle", "Hide when idle", true));
   private final BooleanSetting showZero = this.add(new BooleanSetting("showZero", "Show zero when idle", false)).visibleWhen(() -> !this.hideIdle.get());
   private final SliderSetting padding = this.add(new SliderSetting("padding", "Padding", 3.0, 0.0, 10.0, 1.0).suffix(" px")).visibleWhen(this.background::get);
   private C_24654288 sampledTarget;
   private double distanceSquared;
   private double distance;
   private long attackedAt;
   private String playerName;
   private float remaining;
   private int shownDigits;
   private int shownValue;
   private AttackDistanceHud.Format shownFormat;
   private boolean shownBrackets;
   private String line;
   private String name;
   private int inset;

   AttackDistanceHud() {
      super("attack_distance", "Reach Display", "Shows the client-side distance to your last attack target.", Anchor.TOP_LEFT, 0.01F, 0.3F);
   }

   @Override
   public void load(JsonObject in) {
      super.load(in);
      JsonElement settings = in.get("settings");
      if (settings != null && settings.isJsonObject()) {
         JsonElement legacy = settings.getAsJsonObject().get("precision");
         if (legacy != null && legacy.isJsonPrimitive() && legacy.getAsJsonPrimitive().isBoolean()) {
            this.precision.load(new JsonPrimitive(legacy.getAsBoolean() ? 2 : 1));
         }
      }
   }

   void observeTarget(Minecraft mc, C_57778754 player, float partialTicks) {
      C_24654288 target = mc.f_81460813;
      if (mc.getRenderViewEntity() == player
         && target != null
         && target.f_92820457 == C_25850426.f_19478796
         && target.f_94083482 != null
         && target.f_38514196 != null) {
         this.sampledTarget = target;
         this.distanceSquared = player.getPositionEyes(partialTicks).m_07468360(target.f_94083482);
      } else {
         this.sampledTarget = null;
      }
   }

   void record(Minecraft mc) {
      if (this.sampledTarget != null && this.sampledTarget == mc.f_81460813) {
         this.show(mc, this.sampledTarget.f_38514196, this.distanceTo(this.sampledTarget.f_38514196));
      }
   }

   double distanceTo(C_42232651 target) {
      return this.sampledTarget != null && this.sampledTarget.f_38514196 == target && Double.isFinite(this.distanceSquared)
         ? Math.sqrt(this.distanceSquared)
         : -1.0;
   }

   void show(Minecraft mc, C_42232651 target, double blocks) {
      if (!(blocks < 0.0) && (!this.playersOnly.get() || target instanceof C_40996800)) {
         this.distance = blocks;
         this.playerName = target instanceof C_40996800 p && !p.m_92789396(mc.f_28396371) ? plain(p.m_98997855()) : null;
         this.attackedAt = ReplayClock.nanos();
         this.remaining = 1.0F;
      }
   }

   @Override
   void clearSession() {
      super.clearSession();
      this.sampledTarget = null;
      this.playerName = null;
      this.remaining = 0.0F;
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.refreshTime();
   }

   private void refreshTime() {
      if (this.remaining > 0.0F) {
         double age = (ReplayClock.nanos() - this.attackedAt) / (this.linger.get() * 1.0E9);
         this.remaining = (float)Math.max(0.0, Math.min(1.0, 1.0 - age));
         if (this.remaining == 0.0F) {
            this.playerName = null;
         }
      }
   }

   @Override
   boolean hasContent() {
      return this.remaining > 0.0F || !this.hideIdle.get() && !Replay.attacksUnknown();
   }

   @Override
   public void update(HudCanvas canvas) {
      this.refreshTime();
      boolean preview = !this.ready || isEditorPreview();
      int digits = this.precision.getInt();
      int unit = digits == 1 ? 10 : (digits == 2 ? 100 : 1000);
      double blocks = preview ? 2.643 : (this.remaining > 0.0F ? this.distance : (this.showZero.get() ? 0.0 : -1.0));
      int value = (int)Math.round(blocks * unit);
      if (value != this.shownValue || digits != this.shownDigits || this.format.get() != this.shownFormat || this.brackets.get() != this.shownBrackets) {
         this.shownValue = value;
         this.shownDigits = digits;
         this.shownFormat = this.format.get();
         this.shownBrackets = this.brackets.get();
         String number = value < 0 ? "--" : value / unit + "." + Integer.toString(unit + value % unit).substring(1);

         this.line = switch (this.shownFormat) {
            case BLOCKS -> number + " blocks";
            case REVERSED -> "Blocks: " + number;
            case REACH -> "Reach: " + number;
            case NUMBER -> number;
         };
         if (this.shownBrackets) {
            this.line = "[" + this.line + "]";
         }
      }

      this.name = this.showPlayer.get() ? (preview ? "Player" : this.playerName) : null;
      this.inset = this.background.get() ? this.padding.getInt() : 0;
      int width = canvas.textWidth(this.line);
      int height = canvas.fontHeight() - 1;
      if (this.name != null) {
         width = Math.max(width, canvas.textWidth(this.name));
         height += canvas.fontHeight() + 1;
      }

      this.getElement().setSize(width + 2 * this.inset, height + 2 * this.inset + (this.timer.get() ? 4 : 0));
   }

   @Override
   void drawContent(HudCanvas canvas) {
      float middle = this.getElement().getWidth() * 0.5F;
      this.centered(canvas, this.line, middle, this.inset, this.textColor.get());
      if (this.name != null) {
         this.centered(canvas, this.name, middle, this.inset + canvas.fontHeight() + 1, -4931887);
      }

      if (this.timer.get()) {
         meter(
            canvas,
            this.inset,
            this.getElement().getHeight() - this.inset - 2.0F,
            this.getElement().getWidth() - 2 * this.inset,
            isEditorPreview() ? 0.66F : this.remaining,
            this.textColor.get()
         );
      }
   }

   private static enum Format {
      BLOCKS("2.64 blocks"),
      REVERSED("Blocks: 2.64"),
      REACH("Reach: 2.64"),
      NUMBER("2.64");

      private final String label;

      private Format(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
