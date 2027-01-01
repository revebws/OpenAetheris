package dev.aetheris.mc189.game;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import dev.aetheris.mc1710.NamedHandler;
import dev.aetheris.mc189.mixin.RenderGlobalWaitingAccessor;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_08507682;
import net.minecraft.unmapped.C_16178213;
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
import net.minecraft.unmapped.C_34530577;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53553981;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_60676429;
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
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_97929192;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import org.lwjgl.input.Keyboard;

public final class Game {
   public static final boolean RECORDINGS = true;
   public static final boolean TITLES = false;
   private static final Set<String> LAND = Set.of(
      "grass_top",
      "grass_side",
      "grass_side_snowed",
      "dirt",
      "stone",
      "cobblestone",
      "sand",
      "sandstone_normal",
      "sandstone_top",
      "gravel",
      "snow",
      "log_oak",
      "log_spruce",
      "log_birch",
      "planks_oak",
      "stonebrick",
      "netherrack",
      "end_stone"
   );

   private Game() {
   }

   public static C_16178213 textField(C_23014920 font, int x, int y, int width, int height) {
      return new C_16178213(font, x, y, width, height);
   }

   public static boolean altDown() {
      return Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184);
   }

   public static C_24720596 enchantment(int id) {
      return id >= 0 && id < C_24720596.f_30056481.length ? C_24720596.f_30056481[id] : null;
   }

   public static C_24720596 enchantment(String name) {
      String var1 = name.startsWith("minecraft:") ? name.substring(10) : name;

      return enchantment(switch (var1) {
         case "protection" -> 0;
         case "fire_protection" -> 1;
         case "feather_falling" -> 2;
         case "blast_protection" -> 3;
         case "projectile_protection" -> 4;
         case "respiration" -> 5;
         case "aqua_affinity" -> 6;
         case "thorns" -> 7;
         case "sharpness" -> 16;
         case "smite" -> 17;
         case "bane_of_arthropods" -> 18;
         case "knockback" -> 19;
         case "fire_aspect" -> 20;
         case "looting" -> 21;
         case "efficiency" -> 32;
         case "silk_touch" -> 33;
         case "unbreaking" -> 34;
         case "fortune" -> 35;
         case "power" -> 48;
         case "punch" -> 49;
         case "flame" -> 50;
         case "infinity" -> 51;
         case "luck_of_the_sea" -> 61;
         case "lure" -> 62;
         default -> -1;
      });
   }

   public static C_28786548 side(C_24654288 aimed) {
      return aimed.f_72698539 < 0 ? null : C_28786548.m_56354335(aimed.f_72698539);
   }

   public static boolean canPlace(Minecraft mc, C_71827890 block, C_24654288 at, C_88708284 held) {
      return block.m_65420170(mc.f_26407825, at.f_79497105, at.f_09533029, at.f_04223298, at.f_72698539, mc.f_28396371, held);
   }

   public static boolean solidTop(C_64041439 world, BlockPos at) {
      return C_64041439.m_20835865(world, at.getX(), at.getY(), at.getZ());
   }

   public static int snowLayers(IBlockState snow) {
      return (snow.getMeta() & 7) + 1;
   }

   public static void edges(C_82690114 box) {
      C_24384787.m_23609953(box, -1);
   }

   public static C_94584382 camera() {
      return new C_94584382((double)C_93577926.f_14820533, (double)C_93577926.f_79596197, (double)C_93577926.f_50356219);
   }

   public static BufferedImage image(InputStream in) throws IOException {
      InputStream var1 = in;

      BufferedImage var2;
      try {
         var2 = ImageIO.read(in);
      } catch (Throwable var5) {
         if (in != null) {
            try {
               var1.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }
         }

         throw var5;
      }

      if (in != null) {
         in.close();
      }

      return var2;
   }

   public static C_88014908 net(C_57778754 player) {
      return ((C_97929192)player).f_64157656;
   }

   public static C_85740840 skinScreen(C_85740840 parent) {
      return null;
   }

   public static boolean canLockDifficulty() {
      return false;
   }

   public static void toRealms() {
   }

   public static List<String> incompatiblePacks(Minecraft mc) {
      return new ArrayList<>();
   }

   public static boolean fromPack(Minecraft mc, C_22168528 file, C_34530577 found) {
      for (C_53553981 e : (Iterable<C_53553981>)mc.m_21067396().m_23972443()) {
         if (e.m_76480089().m_07271527(file)) {
            return true;
         }
      }

      return false;
   }

   public static void outline(C_82690114 box, int r, int g, int b, int a) {
      WorldRenderer w = Tessellator.getInstance().getWorldRenderer();
      w.begin(1, DefaultVertexFormats.POSITION_COLOR);

      for (int i = 0; i < 4; i++) {
         double u = (i & 1) == 0 ? 0.0 : 1.0;
         double v = i < 2 ? 0.0 : 1.0;

         for (int end = 0; end < 2; end++) {
            corner(w, box, end, u, v).color(r, g, b, a).endVertex();
         }

         for (int end = 0; end < 2; end++) {
            corner(w, box, u, end, v).color(r, g, b, a).endVertex();
         }

         for (int end = 0; end < 2; end++) {
            corner(w, box, u, v, end).color(r, g, b, a).endVertex();
         }
      }

      Tessellator.getInstance().draw();
   }

   private static WorldRenderer corner(WorldRenderer w, C_82690114 box, double x, double y, double z) {
      return w.pos(x == 0.0 ? box.f_87518512 : box.f_89130367, y == 0.0 ? box.f_80314167 : box.f_98553650, z == 0.0 ? box.f_85940458 : box.f_24562106);
   }

   public static boolean barrier(C_81592558 block) {
      return false;
   }

   public static int stateId(IBlockState state) {
      return C_81592558.m_63461719(state.getBlock()) | state.getMeta() << 12;
   }

   public static void emit(Minecraft mc, C_42232651 from, EnumParticleTypes what) {
      mc.f_49464910.m_20116138(new C_60676429(mc.f_26407825, from, what.name(new int[0])));
   }

   public static void setDifficulty(Minecraft mc, C_57526564 to) {
      mc.f_58088711.f_01615796 = to;
      mc.f_26407825.f_91285239 = to;
      mc.f_58088711.m_18664673();
   }

   public static boolean lagometer(C_76792751 settings) {
      return false;
   }

   public static void setLagometer(C_76792751 settings, boolean on) {
   }

   public static double overFeet(C_42232651 e) {
      return e.f_85480687;
   }

   public static double eyes(C_42232651 e) {
      return e instanceof C_40996800 ? 1.62 - e.f_85480687 : e.m_00612634();
   }

   public static boolean outlines(C_24384787 world) {
      return false;
   }

   public static boolean stands(C_42232651 e) {
      return e instanceof C_26894433;
   }

   public static List<C_25287165> sidebarRows(Collection<C_25287165> all) {
      return (List<C_25287165>)(all.size() > 15 ? List.of() : new ArrayList<>(all));
   }

   public static C_30593188 sidebar(C_73166169 board, C_97595263 team) {
      return null;
   }

   public static boolean reducedDebug(C_76792751 settings) {
      return false;
   }

   public static GameProfile ownProfile(Minecraft mc, GameProfile who) {
      return null;
   }

   public static void forgetOwnProfile(Minecraft mc) {
   }

   public static void loadSkin(Minecraft mc, GameProfile full, Game.SkinLoaded then) {
      mc.m_00917909().m_11994256(full, (type, location) -> {
         if (type == Type.SKIN) {
            then.at(location, false);
         }
      }, false);
   }

   public static void loadSkin(Minecraft mc, String url, Consumer<C_22168528> then) {
      mc.m_00917909().m_25872947(new MinecraftProfileTexture(url, null), Type.SKIN, (type, location) -> then.accept(location));
   }

   public static void allocateTexture(int texture, int smaller, int width, int height) {
      C_88095733.m_61203225(texture, smaller, width, height, 1.0F);
   }

   public static String title(Minecraft mc) {
      return null;
   }

   public static String subtitle(Minecraft mc) {
      return null;
   }

   public static int titleTicks(Minecraft mc) {
      return 0;
   }

   public static int[][] blended(C_74688326 s, C_08507682 m, int counter) {
      return null;
   }

   public static int waitingSections(Minecraft mc) {
      return mc.f_48619021 == null ? 0 : ((RenderGlobalWaitingAccessor)mc.f_48619021).aetheris$waiting().size();
   }

   public static int drawnSections(Minecraft mc) {
      return -1;
   }

   public static boolean mostOfLand(String picture) {
      String name = picture.substring(picture.indexOf(58) + 1);
      return LAND.contains(name) || name.startsWith("leaves_");
   }

   public static C_95231345[] tabTexts(Minecraft mc) {
      return null;
   }

   public static GameProfile profile(C_88014908 net) {
      return net instanceof NamedHandler named ? named.who : Minecraft.m_20213497().m_69521290().m_57854410();
   }

   public static C_88014908 handler(Minecraft mc, C_05587068 net, GameProfile who) {
      return new NamedHandler(mc, net, who);
   }

   public static void clearTitles(Minecraft mc) {
   }

   public static IBlockState state(int id) {
      return IBlockState.of(C_81592558.m_64320102(id & 4095), id >> 12 & 15);
   }

   public static void hitEffects(Minecraft mc, BlockPos at, C_28786548 side) {
      for (int i = 0; i < 6; i++) {
         if (C_28786548.m_56354335(i) == side) {
            mc.f_49464910.m_96196664(at.getX(), at.getY(), at.getZ(), i);
         }
      }
   }

   public static void keepsRow(C_23527099 player) {
   }

   public static void sink(C_57778754 p, boolean sneaking) {
      p.f_94591779 = sneaking ? 0.08F : 0.0F;
   }

   public static C_28786548 side(int number) {
      return C_28786548.m_56354335(number);
   }

   public interface SkinLoaded {
      void at(C_22168528 var1, boolean var2);
   }
}
