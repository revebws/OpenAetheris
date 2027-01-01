package dev.aetheris.core;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.core.setting.TextSetting;

public final class ClientSettings extends SettingsGroup {
   public static final int KEY_RSHIFT = 54;
   public static final String PERFORMANCE = "Performance";
   public static final String CONTROLS = "Controls";
   public static final int MENU_OPACITY_DESIGNED = 75;
   public static final int MENU_OPACITY_DEFAULT = 60;
   public final KeySetting openGuiKey = this.add(new KeySetting("openGuiKey", "Open GUI key", 54))
      .describe("Opens the Aetheris client menu. Also listed in Options > Controls (category Aetheris).")
      .section("Controls");
   public final BooleanSetting hudSnapping = this.add(new BooleanSetting("hudSnapping", "HUD editor snapping", true))
      .describe("Snap to screen edges, the center and other elements while dragging. Hold Ctrl for the opposite.");
   public final BooleanSetting hudInMenu = this.add(new BooleanSetting("hudInMenu", "Move the HUD in the menu", true))
      .describe("Drag what shows beside this window, without opening the HUD Editor.");
   public final BooleanSetting hudLocked = this.add(new BooleanSetting("hudLocked", "Lock the HUD", false))
      .describe("Every element keeps its place and size, in the HUD Editor and beside this window.");
   public final BooleanSetting modernKeybinds = this.add(new BooleanSetting("modernKeybinds", "Modern keybind handling", true))
      .describe("Keys held while a menu closes take effect at once, as in newer versions.")
      .section("Controls");
   public final BooleanSetting centredInventory = this.add(new BooleanSetting("centredInventory", "Keep inventory centered", true))
      .describe("The inventory stays in the middle of the screen while potion effects are active.");
   public final BooleanSetting screenshotActions = this.add(new BooleanSetting("screenshotActions", "Screenshot buttons", true))
      .describe("Adds Copy, Open, Folder and Delete to the chat message of a new screenshot.");
   public final BooleanSetting screenshotCopy = this.add(new BooleanSetting("screenshotCopy", "Copy new screenshots", false))
      .describe("A new screenshot is on the clipboard at once, besides its file.");
   public final BooleanSetting screenshotPreview = this.add(new BooleanSetting("screenshotPreview", "Preview new screenshots", false))
      .describe("Shows a new screenshot small in the corner for four seconds. Other screenshots do not contain it.");
   public final EnumSetting<ClientSettings.MenuSize> menuSize = this.add(new EnumSetting<>("menuSize", "Menu size", ClientSettings.MenuSize.NORMAL))
      .describe("Smaller shows more at once.");
   public final BooleanSetting modulePreviews = this.add(new BooleanSetting("modulePreviews", "Module previews", false))
      .describe("The cards of the module list show what a module draws. The picture button beside the search does the same.");
   public final BooleanSetting clientMenus = this.add(new BooleanSetting("clientMenus", "Client menus", true))
      .describe("Aetheris versions of the title screen, server and world lists, resource packs, options and pause menu. Off shows vanilla's.");
   public final BooleanSetting chooseMenus = this.add(new BooleanSetting("chooseMenus", "Choose each menu", false))
      .describe("Lists the client menus one by one, so that some of them can be Minecraft's own.")
      .visibleWhen(this.clientMenus::get);
   public final BooleanSetting clientTitle = this.menu("clientTitle", "Client title screen");
   public final BooleanSetting clientServers = this.menu("clientServers", "Client server list");
   public final BooleanSetting clientWorlds = this.menu("clientWorlds", "Client world list");
   public final BooleanSetting clientPacks = this.menu("clientPacks", "Client resource packs");
   public final BooleanSetting clientOptions = this.menu("clientOptions", "Client options");
   public final BooleanSetting clientPause = this.menu("clientPause", "Client pause menu");
   public final BooleanSetting hideNewerWorlds = this.add(new BooleanSetting("hideNewerWorlds", "Hide worlds of newer versions", false))
      .describe("Leaves out worlds in the client's world list that a newer version of Minecraft saved last. The eye above the list does the same.");
   public final BooleanSetting askToLeave = this.add(new BooleanSetting("askToLeave", "Ask before disconnecting", false))
      .describe("The first press of Disconnect asks, a second one leaves the server. A world of your own is left at once.");
   public final BooleanSetting menuPanorama = this.add(new BooleanSetting("menuPanorama", "Menu panorama", true))
      .describe("The slowly turning world behind the client menus. Off shows a plain dark background.");
   public final EnumSetting<ClientSettings.MenuView> menuView = this.add(new EnumSetting<>("menuView", "Panorama view", ClientSettings.MenuView.TIME))
      .describe(
         "Time of day follows your clock: the same place before sunrise, in the morning, at noon and in the evening. If your resource pack has a panorama, it shows that."
      );
   public final BooleanSetting menuBlur = this.add(new BooleanSetting("menuBlur", "Menu background blur", false))
      .describe("Blurs the world behind menus and inventories. Chat and the HUD editor stay sharp.");
   public final SliderSetting menuBlurStrength = this.add(new SliderSetting("menuBlurStrength", "Menu blur strength", 5.0, 1.0, 8.0, 1.0))
      .describe("How strong the menu background blur is.");
   public final SliderSetting menuOpacity = this.add(new SliderSetting("menuOpacity", "Menu background opacity", 60.0, 0.0, 100.0, 5.0))
      .suffix("%")
      .describe("The shade behind menus and inventories. 0% shows the world as it is, 75% is vanilla's.");
   public final BooleanSetting muteUnfocused = this.add(new BooleanSetting("muteUnfocused", "Mute when unfocused", false))
      .describe("Silences the game while another window has the focus.");
   public final BooleanSetting pauseUnfocused = this.add(new BooleanSetting("pauseUnfocused", "Pause when unfocused", true))
      .describe("Opens the pause menu when you switch to another window, as vanilla does. Off lets the game go on. F3+P switches it too.");
   public final BooleanSetting followSoundDevice = this.add(new BooleanSetting("followSoundDevice", "Follow the sound device", true))
      .describe("The sound moves along when Windows switches to another device, such as a headset. Off stays on the device in use.");
   public final TextSetting hypixelAddresses = this.add(new TextSetting("hypixelAddresses", "Other Hypixel addresses", "", 300))
      .describe("Addresses that lead to Hypixel, such as a proxy of yours, with commas between them. What works only on Hypixel also works there.");
   public final TextSetting hypixelKey = this.add(new TextSetting("hypixelKey", "Hypixel API key", "", 64))
      .secret()
      .describe("For Game Stats, if you have one from developer.hypixel.net. It goes to Hypixel only and is not part of a profile.");
   public final BooleanSetting unfocusedLimit = this.add(new BooleanSetting("unfocusedLimit", "Limit FPS when unfocused", false))
      .describe("Caps the frame rate while another window has the focus, to save power and heat.")
      .section("Performance");
   public final SliderSetting unfocusedFps = this.add(new SliderSetting("unfocusedFps", "Unfocused FPS", 30.0, 5.0, 120.0, 5.0))
      .suffix(" FPS")
      .describe("The frame rate cap while unfocused.")
      .section("Performance");
   public final SliderSetting entityDistance = this.add(new SliderSetting("entityDistance", "Entity distance", 128.0, 8.0, 128.0, 4.0))
      .valueText(v -> v >= 128.0 ? "Default" : Math.round(v) + " blocks")
      .describe("Mobs, players and dropped items farther away are not drawn. Default keeps vanilla's range.")
      .section("Performance");
   public final SliderSetting blockEntityDistance = this.add(new SliderSetting("blockEntityDistance", "Block entity distance", 64.0, 8.0, 64.0, 4.0))
      .valueText(v -> v >= 64.0 ? "Default" : Math.round(v) + " blocks")
      .describe("Chests, signs, heads, banners and beacons farther away are not drawn.")
      .section("Performance");
   public final SliderSetting frameDistance = this.add(new SliderSetting("frameDistance", "Item frame and armor stand distance", 128.0, 8.0, 128.0, 4.0))
      .valueText(v -> v >= 128.0 ? "Default" : Math.round(v) + " blocks")
      .describe("Item frames and armor stands farther away are not drawn.")
      .section("Performance");
   public final BooleanSetting rawInput = this.add(new BooleanSetting("rawInput", "Raw Mouse Input", true))
      .describe("Use unscaled mouse movement for camera control.")
      .section("Controls");
   public final BooleanSetting inputMethodForTyping = this.add(new BooleanSetting("inputMethodForTyping", "Input method only for typing", true))
      .describe("Japanese, Chinese or Korean input works in chat and text fields and is off while you play, so that the movement keys always work.")
      .section("Controls");

   public ClientSettings() {
      super("client", "Client", "General client options.");
      this.unfocusedFps.visibleWhen(this.unfocusedLimit::get);
      this.menuBlurStrength.visibleWhen(this.menuBlur::get);
      this.menuPanorama.visibleWhen(this.clientMenus::get);
      this.menuView.visibleWhen(() -> this.clientMenus.get() && this.menuPanorama.get());
   }

   private BooleanSetting menu(String id, String name) {
      return this.add(new BooleanSetting(id, name, true)).visibleWhen(() -> this.clientMenus.get() && this.chooseMenus.get());
   }

   public boolean shows(BooleanSetting menu) {
      return this.clientMenus.get() && (!this.chooseMenus.get() || menu.get());
   }

   public static enum MenuSize {
      COMPACT("Compact", 0.7F),
      SMALL("Small", 0.85F),
      NORMAL("Normal", 1.0F),
      LARGE("Large", 1.2F);

      public final float factor;
      private final String label;

      private MenuSize(String label, float factor) {
         this.label = label;
         this.factor = factor;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum MenuView {
      TIME("Time of day"),
      NIGHT("Before sunrise"),
      MORNING("Morning"),
      DAY("Noon"),
      EVENING("Evening"),
      GAME("Minecraft's");

      private final String label;

      private MenuView(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
