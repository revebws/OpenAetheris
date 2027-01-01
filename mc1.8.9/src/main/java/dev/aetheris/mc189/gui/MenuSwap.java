package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.ClientSettings;
import dev.aetheris.mc189.mixin.GuiMultiplayerParentAccessor;
import dev.aetheris.mc189.mixin.GuiOptionsParentAccessor;
import dev.aetheris.mc189.mixin.GuiResourcePacksParentAccessor;
import dev.aetheris.mc189.mixin.GuiSelectWorldParentAccessor;
import dev.aetheris.replay.StartRequest;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_43588014;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_80955943;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88528069;
import net.minecraft.unmapped.C_95462098;

public final class MenuSwap {
   private MenuSwap() {
   }

   public static boolean title() {
      AetherisCore core = AetherisCore.get();
      return core != null && core.modules.client.shows(core.modules.client.clientTitle);
   }

   public static C_85740840 swap(Minecraft mc, C_85740840 screen) {
      AetherisCore core = AetherisCore.get();
      if (core != null && core.modules.client.clientMenus.get()) {
         ClientSettings on = core.modules.client;
         if (screen != null) {
            Class<?> c = screen.getClass();
            if (c == C_95462098.class && title() && !Panorama.isHidden(screen)) {
               return new TitleScreen();
            } else if (c == C_84978437.class && on.shows(on.clientServers)) {
               return new ServersScreen(((GuiMultiplayerParentAccessor)screen).aetheris$getParent());
            } else if (c == C_43588014.class && on.shows(on.clientWorlds)) {
               return new WorldsScreen(((GuiSelectWorldParentAccessor)screen).aetheris$getParent());
            } else if (c == C_80955943.class && on.shows(on.clientPacks)) {
               return new PacksScreen(((GuiResourcePacksParentAccessor)screen).aetheris$getParent());
            } else if (c == C_88528069.class && on.shows(on.clientOptions)) {
               return new OptionsScreen(((GuiOptionsParentAccessor)screen).aetheris$getParent());
            } else {
               return (C_85740840)(c == C_55401126.class && on.shows(on.clientPause) ? new PauseScreen() : screen);
            }
         } else {
            return mc.f_26407825 == null && title() ? new TitleScreen() : null;
         }
      } else {
         return screen;
      }
   }

   public static void afterStart(Minecraft mc) {
      if (title() && mc.f_70816363 != null && mc.f_70816363.getClass() == C_95462098.class) {
         mc.m_52715402(new TitleScreen());
      }

      StartRequest asked = StartRequest.once();
      if (asked != null) {
         AetherisScreen.startWith(mc, asked);
      }
   }
}
