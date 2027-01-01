package dev.aetheris.mc189.perf.gui;

import java.util.List;
import java.util.Set;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_97866173;

final class HudKeepMixins {
   static final List<Class<?>> CLASSES = List.of(C_97866173.class, C_51094326.class, C_29058632.class, C_23014920.class, C_84615110.class);
   static final Set<String> KNOWN = Set.of(
      "dev.aetheris.mc189.mixin.BossBarMixin",
      "dev.aetheris.mc189.mixin.GuiIngameMixin",
      "dev.aetheris.mc189.mixin.HudAnimationsMixin",
      "dev.aetheris.mc189.mixin.ReplayHudMixin",
      "dev.aetheris.mc189.mixin.ScoreboardMixin",
      "dev.aetheris.mc189.mixin.TitlesMixin",
      "dev.aetheris.mc189.mixin.OverlayPartsMixin",
      "dev.aetheris.mc189.mixin.GuiIngameTextAccessor",
      "dev.aetheris.mc189.mixin.GuiIngameTitleAccessor",
      "dev.aetheris.mc189.mixin.fixes.BossBarTimeMixin",
      "dev.aetheris.mc189.mixin.StatusBarsMixin",
      "dev.aetheris.mc189.mixin.HeartCountMixin",
      "dev.aetheris.mc189.mixin.input.GuiIngameHotbarMixin",
      "dev.aetheris.mc189.perf.mixin.compat.GuiIngameCompatMixin",
      "dev.aetheris.mc189.perf.mixin.diagcompat.GuiIngameDiagCompatMixin",
      "dev.aetheris.mc189.perf.mixin.guibatch.GuiIngameBatchMixin",
      "dev.aetheris.mc189.perf.mixin.hudglyphs.GuiIngameHudGlyphsMixin",
      "dev.aetheris.mc189.perf.mixin.hudkeep.GuiIngameHudKeepMixin",
      "dev.aetheris.mc189.perf.mixin.sidebarmemo.GuiIngameSidebarMemoMixin",
      "dev.aetheris.mc189.perf.mixin.vignetteskip.GuiIngameVignetteSkipMixin",
      "dev.aetheris.mc189.mixin.ChatMixin",
      "dev.aetheris.mc189.mixin.ChatPlaceMixin",
      "dev.aetheris.mc189.mixin.GuiNewChatAccessor",
      "dev.aetheris.mc189.mixin.ReplayChatMixin",
      "dev.aetheris.mc189.perf.mixin.chatmemo.GuiNewChatChatMemoMixin",
      "dev.aetheris.mc189.perf.mixin.hudkeep.GuiNewChatHudKeepMixin",
      "dev.aetheris.mc189.perf.mixin.textjoin.GuiNewChatTextJoinMixin",
      "dev.aetheris.benchpilot.mixin.GuiNewChatMixin",
      "dev.aetheris.mc189.perf.mixin.guibatch.GuiTexturedRectMixin",
      "dev.aetheris.mc189.mixin.FontRendererNickMixin",
      "dev.aetheris.mc189.mixin.fixes.GlyphColumnMixin",
      "dev.aetheris.mc189.mixin.FontRendererWrapMixin",
      "dev.aetheris.mc189.perf.mixin.arc.ArcFontRendererAccessor",
      "dev.aetheris.mc189.perf.mixin.fontbatch.FontRendererMixin",
      "dev.aetheris.mc189.perf.mixin.signcache.FontRendererAccessor",
      "dev.aetheris.mc189.perf.mixin.signcache.FontRendererMixin",
      "dev.aetheris.mc189.perf.mixin.tebake.FontRendererTebakeAccessor",
      "dev.aetheris.mc189.mixin.CustomGlintMixin",
      "dev.aetheris.mc189.mixin.GlintAnimationsMixin",
      "dev.aetheris.mc189.mixin.GlintDetailsMixin",
      "dev.aetheris.mc189.mixin.pvp.HudGlintMixin",
      "dev.aetheris.mc189.perf.mixin.arcentity.RenderItemArcEntityInvoker",
      "dev.aetheris.mc189.perf.mixin.arcentity.RenderItemArcEntityMixin",
      "dev.aetheris.mc189.perf.mixin.capfast.RenderItemCapFastMixin",
      "dev.aetheris.mc189.perf.mixin.entlimits.RenderItemGlintMixin",
      "dev.aetheris.mc189.perf.mixin.itemdirect.RenderItemItemDirectAccessor",
      "dev.aetheris.mc189.perf.mixin.itemlists.RenderItemItemListsMixin"
   );

   private HudKeepMixins() {
   }
}
