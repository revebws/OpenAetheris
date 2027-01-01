package dev.aetheris.mc189.settings;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.ClientSettings;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.mixin.SoundHandlerAccessor;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_80160488;
import net.minecraft.unmapped.C_76792751.C_92207510;
import org.lwjgl.opengl.Display;

public final class ClientLimits {
   public static double entitySq = Double.POSITIVE_INFINITY;
   public static double frameSq = Double.POSITIVE_INFINITY;
   public static double blockEntitySq = Double.POSITIVE_INFINITY;
   private static boolean muted;
   private static Boolean pauses;
   private static int refreshHz;

   private ClientLimits() {
   }

   private static double sq(double blocks, double max) {
      return blocks >= max ? Double.POSITIVE_INFINITY : blocks * blocks;
   }

   public static void onTickEnd(Minecraft mc, AetherisCore core) {
      ClientSettings c = core.modules.client;
      entitySq = sq(c.entityDistance.get(), c.entityDistance.getMax());
      frameSq = sq(c.frameDistance.get(), c.frameDistance.getMax());
      blockEntitySq = sq(c.blockEntityDistance.get(), c.blockEntityDistance.getMax());
      pauseOption(mc, c);
      boolean mute = c.muteUnfocused.get() && !Display.isActive();
      if (mute != muted) {
         muted = mute;
         float master = mute ? 0.0F : mc.f_58088711.m_19614245(C_28706180.f_07609830);
         ((SoundHandlerAccessor)mc.m_08508000()).aetheris$manager().m_98713986(C_28706180.f_07609830, master);
      }
   }

   private static void pauseOption(Minecraft mc, ClientSettings c) {
      boolean game = mc.f_58088711.f_30564865;
      if (pauses != null && game == pauses) {
         if (c.pauseUnfocused.get() != game) {
            mc.f_58088711.f_30564865 = c.pauseUnfocused.get();
            mc.f_58088711.m_18664673();
         }
      } else if (c.pauseUnfocused.get() != game) {
         c.pauseUnfocused.set(game);
      }

      pauses = mc.f_58088711.f_30564865;
   }

   public static boolean muted() {
      return muted;
   }

   public static boolean tooFar(C_42232651 e, double camX, double camY, double camZ) {
      double limit = Game.stands(e) ? frameSq : entitySq;
      if (limit != Double.POSITIVE_INFINITY && e != Minecraft.m_20213497().m_67314413() && !(e instanceof C_80160488)) {
         double dx = e.f_78826675 - camX;
         double dy = e.f_31030949 - camY;
         double dz = e.f_97691941 - camZ;
         return dx * dx + dy * dy + dz * dz > limit;
      } else {
         return false;
      }
   }

   public static int menuLimit(int userLimit) {
      int max = (int)C_92207510.f_94800606.m_82024153();
      int cap = Math.min(refreshHz(), max - 1);
      return userLimit > 0 && userLimit < max ? Math.min(userLimit, cap) : cap;
   }

   static int usableHz(int reported) {
      return reported >= 20 ? reported : 60;
   }

   public static int refreshHz() {
      int hz = refreshHz;
      if (hz == 0) {
         try {
            hz = Display.getDesktopDisplayMode().getFrequency();
         } catch (RuntimeException var2) {
            hz = 0;
         }

         hz = usableHz(hz);
         refreshHz = hz;
      }

      return hz;
   }

   public static int limit(int base) {
      if (Replay.exporting()) {
         return (int)C_92207510.f_94800606.m_82024153();
      } else {
         AetherisCore core = AetherisCore.get();
         if (core != null && core.modules.client.unfocusedLimit.get() && !Display.isActive()) {
            int cap = core.modules.client.unfocusedFps.getInt();
            return base <= 0 ? cap : Math.min(base, cap);
         } else {
            return base;
         }
      }
   }

   public static boolean unfocusedCapActive() {
      AetherisCore core = AetherisCore.get();
      return core != null && !Replay.exporting() && core.modules.client.unfocusedLimit.get() && !Display.isActive();
   }
}
