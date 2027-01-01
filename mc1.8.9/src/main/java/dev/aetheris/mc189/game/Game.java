package dev.aetheris.mc189.game;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import dev.aetheris.mc189.mixin.ChunkProbeDispatcherAccessor;
import dev.aetheris.mc189.mixin.ChunkProbeRenderGlobalAccessor;
import dev.aetheris.mc189.mixin.GuiIngameTitleAccessor;
import dev.aetheris.mc189.mixin.GuiPlayerTabOverlayAccessor;
import dev.aetheris.mc189.mixin.RenderGlobalAccessor;
import dev.aetheris.mc189.perf.mixin.diagprof.RenderGlobalDiagAccessor;
import dev.aetheris.mc189.perf.mixin.texmirror.TextureAtlasSpriteTexMirrorAccessor;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.realms.RealmsBridge;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_08507682;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_19265696;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_26894433;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_32936111;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_34530577;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88095733;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_93577926;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_97595263;

public final class Game {
   public static final boolean RECORDINGS = true;
   public static final boolean TITLES = true;

   private Game() {
   }

   public static C_16178213 textField(C_23014920 font, int x, int y, int width, int height) {
      return new C_16178213(0, font, x, y, width, height);
   }

   public static boolean altDown() {
      return C_85740840.m_15599694();
   }

   public static C_24720596 enchantment(int id) {
      return C_24720596.m_66456092(id);
   }

   public static C_24720596 enchantment(String name) {
      return C_24720596.m_91382491(name);
   }

   public static C_28786548 side(C_24654288 aimed) {
      return aimed.f_72698539;
   }

   public static boolean canPlace(Minecraft mc, C_71827890 block, C_24654288 at, C_88708284 held) {
      return block.m_65420170(mc.f_26407825, at.m_76126067(), at.f_72698539, mc.f_28396371, held);
   }

   public static boolean solidTop(C_64041439 world, C_32594356 at) {
      return C_64041439.m_20835865(world, at);
   }

   public static int snowLayers(C_15815210 snow) {
      return snow.m_55588988(C_19265696.f_50237665);
   }

   public static void edges(C_82690114 box) {
      C_24384787.m_15065293(box);
   }

   public static C_94584382 camera() {
      return C_93577926.m_78685382();
   }

   public static BufferedImage image(InputStream in) throws IOException {
      return C_88095733.m_44042584(in);
   }

   public static C_88014908 net(C_57778754 player) {
      return player.f_92520382;
   }

   public static C_85740840 skinScreen(C_85740840 parent) {
      return new C_32936111(parent);
   }

   public static boolean canLockDifficulty() {
      return true;
   }

   public static void toRealms() {
      new RealmsBridge().m_60884284(new C_95462098());
   }

   public static List<String> incompatiblePacks(Minecraft mc) {
      return mc.f_58088711.f_66893237;
   }

   public static boolean fromPack(Minecraft mc, C_22168528 file, C_34530577 found) {
      return !"Default".equals(found.m_92063502());
   }

   public static void outline(C_82690114 box, int r, int g, int b, int a) {
      C_24384787.m_23609953(box, r, g, b, a);
   }

   public static boolean barrier(C_81592558 block) {
      return block == C_53524147.f_81688932;
   }

   public static int stateId(C_15815210 state) {
      return C_81592558.m_27505127(state);
   }

   public static void emit(Minecraft mc, C_42232651 from, C_53395757 what) {
      mc.f_49464910.m_71848545(from, what);
   }

   public static void setDifficulty(Minecraft mc, C_57526564 to) {
      mc.f_26407825.m_67440400().m_19917180(to);
   }

   public static boolean lagometer(C_76792751 settings) {
      return settings.f_50213987;
   }

   public static void setLagometer(C_76792751 settings, boolean on) {
      settings.f_50213987 = on;
   }

   public static double overFeet(C_42232651 e) {
      return 0.0;
   }

   public static double eyes(C_42232651 e) {
      return e.m_75246573();
   }

   public static boolean outlines(C_24384787 world) {
      return ((RenderGlobalAccessor)world).aetheris$isRenderEntityOutlines();
   }

   public static boolean stands(C_42232651 e) {
      return e instanceof C_26894433 || e instanceof C_32974152;
   }

   public static List<C_25287165> sidebarRows(Collection<C_25287165> all) {
      List<C_25287165> scores = new ArrayList<>();

      for (C_25287165 s : all) {
         if (s.m_94164059() != null && !s.m_94164059().startsWith("#")) {
            scores.add(s);
         }
      }

      return scores.size() > 15 ? scores.subList(Math.min(scores.size(), all.size() - 15), scores.size()) : scores;
   }

   public static C_30593188 sidebar(C_73166169 board, C_97595263 team) {
      int color = team.m_88062935().m_13275291();
      return color >= 0 ? board.m_63794212(3 + color) : null;
   }

   public static boolean reducedDebug(C_76792751 settings) {
      return settings.f_03906757;
   }

   public static GameProfile ownProfile(Minecraft mc, GameProfile who) {
      GameProfile full = new GameProfile(who.getId(), who.getName());
      full.getProperties().putAll(mc.m_50544331());
      return full;
   }

   public static void forgetOwnProfile(Minecraft mc) {
      mc.m_50544331().clear();
   }

   public static void loadSkin(Minecraft mc, GameProfile full, Game.SkinLoaded then) {
      mc.m_00917909().m_73851268(full, (type, location, texture) -> {
         if (type == Type.SKIN) {
            then.at(location, "slim".equals(texture.getMetadata("model")));
         }
      }, false);
   }

   public static void loadSkin(Minecraft mc, String url, Consumer<C_22168528> then) {
      mc.m_00917909().m_30810890(new MinecraftProfileTexture(url, null), Type.SKIN, (type, location, texture) -> then.accept(location));
   }

   public static void allocateTexture(int texture, int smaller, int width, int height) {
      C_88095733.m_61203225(texture, smaller, width, height);
   }

   public static String title(Minecraft mc) {
      return ((GuiIngameTitleAccessor)mc.f_28235293).aetheris$title();
   }

   public static String subtitle(Minecraft mc) {
      return ((GuiIngameTitleAccessor)mc.f_28235293).aetheris$subtitle();
   }

   public static int titleTicks(Minecraft mc) {
      return ((GuiIngameTitleAccessor)mc.f_28235293).aetheris$titleTicks();
   }

   public static int[][] blended(C_74688326 s, C_08507682 m, int counter) {
      TextureAtlasSpriteTexMirrorAccessor a = (TextureAtlasSpriteTexMirrorAccessor)s;
      if (m.m_14894012() && a.aetheris$texMirrorTickCounter() != 0) {
         int count = m.m_32073012() == 0 ? s.m_81249561() : m.m_32073012();
         int next = m.m_22010378((counter + 1) % count);
         return m.m_22010378(counter) != next && next >= 0 && next < s.m_81249561() ? a.aetheris$texMirrorInterpolated() : null;
      } else {
         return null;
      }
   }

   public static int waitingSections(Minecraft mc) {
      if (mc.f_48619021 == null) {
         return 0;
      } else {
         ChunkProbeRenderGlobalAccessor rg = (ChunkProbeRenderGlobalAccessor)mc.f_48619021;
         C_17334338 d = rg.aetheris$probeDispatcher();
         return rg.aetheris$probeChunksToUpdate().size() + (d == null ? 0 : ((ChunkProbeDispatcherAccessor)d).aetheris$probeCompileQueue().size());
      }
   }

   public static int drawnSections(Minecraft mc) {
      if (!(mc.f_48619021 instanceof RenderGlobalDiagAccessor)) {
         return -1;
      } else {
         List<?> drawn = ((RenderGlobalDiagAccessor)mc.f_48619021).aetheris$diagRenderInfos();
         return drawn != null ? drawn.size() : -1;
      }
   }

   public static boolean mostOfLand(String picture) {
      return picture.endsWith("blocks/grass_top")
         || picture.endsWith("blocks/grass_side")
         || picture.endsWith("blocks/grass_side_snowed")
         || picture.endsWith("blocks/dirt")
         || picture.contains("blocks/leaves_");
   }

   public static C_95231345[] tabTexts(Minecraft mc) {
      GuiPlayerTabOverlayAccessor tab = (GuiPlayerTabOverlayAccessor)mc.f_28235293.m_27426891();
      return new C_95231345[]{tab.aetheris$header(), tab.aetheris$footer()};
   }

   public static GameProfile profile(C_88014908 net) {
      return net.m_44551298();
   }

   public static C_88014908 handler(Minecraft mc, C_05587068 net, GameProfile who) {
      return new C_88014908(mc, null, net, who);
   }

   public static void clearTitles(Minecraft mc) {
      mc.f_28235293.m_80802341(null, null, -1, -1, -1);
      mc.f_28235293.m_78505560();
   }

   public static C_15815210 state(int id) {
      return C_81592558.m_37333993(id);
   }

   public static void hitEffects(Minecraft mc, C_32594356 at, C_28786548 side) {
      mc.f_49464910.m_96196664(at, side);
   }

   public static void sink(C_57778754 p, boolean sneaking) {
   }

   public static void keepsRow(C_23527099 player) {
      player.m_51730379();
   }

   public interface SkinLoaded {
      void at(C_22168528 var1, boolean var2);
   }
}
