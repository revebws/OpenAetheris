package dev.aetheris.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.Category;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.core.setting.TextSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudModule;
import dev.aetheris.hud.HudPanel;

public abstract class HeldKeyModule extends HudModule {
   private static final String TOGGLED = "toggled";
   private static final int TEXT_LENGTH = 40;
   protected final BooleanSetting always;
   public final EnumSetting<HeldKeyModule.Start> atStart;
   public final BooleanSetting showHud;
   public final TextSetting toggledText;
   public final TextSetting alwaysText;
   public final BooleanSetting showSneak;
   public final TextSetting sneakText;
   public final BooleanSetting showFly;
   public final TextSetting flyText;
   public final BooleanSetting shadow;
   public final BooleanSetting background;
   public final ColorSetting textColor;
   public final ColorSetting backgroundColor;
   public final SliderSetting padding;
   public final BooleanSetting border;
   public final ColorSetting borderColor;
   public final SliderSetting radius;
   private boolean toggled;
   private boolean sneaking;
   private boolean flying;
   private Boolean recorded;
   private boolean drewText;
   private boolean drewShadow;
   private boolean drewBackground;
   private long drawCount;

   protected HeldKeyModule(
      String id,
      String name,
      String description,
      float offsetY,
      BooleanSetting always,
      EnumSetting<HeldKeyModule.Start> atStart,
      BooleanSetting showHud,
      String toggledText,
      String alwaysText,
      String sneakText,
      String flyText
   ) {
      super(id, name, description, Category.GAMEPLAY, false, Anchor.TOP_LEFT, 0.006F, offsetY);
      this.always = always == null ? null : this.add(always);
      this.atStart = atStart == null ? null : this.add(atStart);
      if (atStart != null) {
         atStart.visibleWhen(() -> !this.isAlways());
      }

      this.showHud = this.add(showHud);
      this.toggledText = this.add(new TextSetting("text", "Text", toggledText, 40));
      this.toggledText.visibleWhen(() -> showHud.get() && !this.isAlways());
      if (always == null) {
         this.alwaysText = null;
      } else {
         this.alwaysText = this.add(new TextSetting("alwaysText", "Text", alwaysText, 40));
         this.alwaysText.visibleWhen(() -> showHud.get() && this.isAlways());
      }

      if (sneakText == null) {
         this.showSneak = null;
         this.sneakText = null;
      } else {
         this.showSneak = this.add(new BooleanSetting("showSneak", "Show sneaking", true))
            .describe("The line says so while you hold the sneak key, also when you do not sprint.");
         this.showSneak.visibleWhen(showHud::get);
         this.sneakText = this.add(new TextSetting("sneakText", "Sneaking text", sneakText, 40));
         this.sneakText.visibleWhen(() -> showHud.get() && this.showSneak.get());
      }

      if (flyText == null) {
         this.showFly = null;
         this.flyText = null;
      } else {
         this.showFly = this.add(new BooleanSetting("showFly", "Show flying", true))
            .describe("The line says so while you fly in Creative Mode or where the server lets you.");
         this.showFly.visibleWhen(showHud::get);
         this.flyText = this.add(new TextSetting("flyText", "Flying text", flyText, 40));
         this.flyText.visibleWhen(() -> showHud.get() && this.showFly.get());
      }

      this.shadow = this.add(new BooleanSetting("shadow", "Text shadow", true)).describe("Draw a drop shadow behind the text.");
      this.background = this.add(new BooleanSetting("background", "Background", true)).describe("Draw a translucent box behind the text.");
      this.textColor = this.add(new ColorSetting("textColor", "Text color", -1, false));
      this.backgroundColor = this.add(new ColorSetting("backgroundColor", "Background color", -1879048192, true)).visibleWhen(this.background::get);
      this.padding = this.add(new SliderSetting("padding", "Padding", 3.0, 0.0, 10.0, 1.0).suffix(" px")).visibleWhen(this.background::get);
      this.border = this.add(new BooleanSetting("border", "Border", false)).visibleWhen(this.background::get);
      this.borderColor = this.add(new ColorSetting("borderColor", "Border color", -1711276033, true));
      this.borderColor.visibleWhen(() -> this.background.get() && this.border.get());
      this.radius = this.add(new SliderSetting("radius", "Corner radius", 0.0, 0.0, 6.0, 1.0).suffix(" px")).visibleWhen(this.background::get);
   }

   protected final boolean isAlways() {
      return this.always != null && this.always.get();
   }

   public final boolean isToggled() {
      return this.toggled;
   }

   public final boolean isHeld() {
      return this.isEnabled() && (this.toggled || this.isAlways());
   }

   public final void setToggled(boolean on) {
      this.toggled = on && this.isEnabled();
   }

   public final void setRecorded(Boolean held) {
      this.recorded = held;
   }

   public final void setSneaking(boolean now) {
      this.sneaking = now;
   }

   public final void setFlying(boolean now) {
      this.flying = now;
   }

   private boolean showsSneaking() {
      return this.sneaking && this.showSneak != null && this.showSneak.get() && !isEditorPreview();
   }

   private boolean showsFlying() {
      return this.flying && this.showFly != null && this.showFly.get() && !isEditorPreview();
   }

   private boolean shows() {
      return this.showsFlying() || this.showsSneaking() || (this.recorded != null ? this.recorded : this.isHeld());
   }

   public final void flip() {
      this.setToggled(!this.toggled);
   }

   @Override
   protected void onDisable() {
      this.toggled = false;
      this.sneaking = false;
      this.flying = false;
   }

   @Override
   public void saveState(JsonObject out) {
      if (this.atStart != null) {
         out.addProperty("toggled", this.toggled);
      }
   }

   @Override
   public void loadState(JsonObject in) {
      if (this.atStart != null) {
         JsonElement was = in.get("toggled");
         this.setToggled(
            this.atStart.get() == HeldKeyModule.Start.ON
               || this.atStart.get() == HeldKeyModule.Start.LAST && was != null && was.isJsonPrimitive() && was.getAsBoolean()
         );
      }
   }

   @Override
   public boolean isHudEnabled() {
      return this.isEnabled() && this.showHud.get();
   }

   @Override
   public void setHudEnabled(boolean on) {
      this.showHud.set(on);
   }

   @Override
   public boolean isHudListed() {
      return this.isEnabled();
   }

   @Override
   public JsonObject savePlace() {
      JsonObject place = super.savePlace();
      place.add("showHud", this.showHud.toJson());
      return place;
   }

   @Override
   public void restorePlace(JsonObject place) {
      this.showHud.apply(place.get("showHud"));
      super.restorePlace(place);
   }

   private String text() {
      TextSetting s = this.showsFlying() ? this.flyText : (this.showsSneaking() ? this.sneakText : (this.isAlways() ? this.alwaysText : this.toggledText));
      String text = s.get();
      return text.isEmpty() ? s.getDefault() : text;
   }

   @Override
   public void update(HudCanvas canvas) {
      float pad = this.background.get() ? this.padding.getFloat() : 0.0F;
      this.getElement().setSize(canvas.textWidth(this.text()) + pad * 2.0F, canvas.fontHeight() + pad * 2.0F - 1.0F);
   }

   @Override
   public void draw(HudCanvas canvas) {
      this.drawCount++;
      if (this.showHud.get() && (this.shows() || isEditorPreview())) {
         boolean bg = this.background.get();
         float pad = bg ? this.padding.getFloat() : 0.0F;
         if (bg) {
            HudPanel.draw(
               canvas,
               0.0F,
               0.0F,
               this.getElement().getWidth(),
               this.getElement().getHeight(),
               this.backgroundColor.get(),
               this.border.get() ? this.borderColor.get() : 0,
               this.radius.getFloat()
            );
         }

         boolean sh = this.shadow.get();
         canvas.drawText(this.text(), pad, pad, this.textColor.get(), sh);
         this.drewText = true;
         this.drewShadow = sh;
         this.drewBackground = bg;
      } else {
         this.drewText = false;
      }
   }

   public final boolean lastDrawShowedText() {
      return this.drewText;
   }

   public final boolean lastDrawHadShadow() {
      return this.drewShadow;
   }

   public final boolean lastDrawHadBackground() {
      return this.drewBackground;
   }

   public final long getDrawCount() {
      return this.drawCount;
   }

   public static enum Start {
      LAST("As I left it"),
      ON("On"),
      OFF("Off");

      private final String label;

      private Start(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
