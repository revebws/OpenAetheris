package dev.aetheris.mc189.replay;

import com.google.common.collect.BiMap;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_05062620;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_17555991;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_23459903;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_31065883;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_35876374;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_47909326;
import net.minecraft.unmapped.C_49852638;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_61522066;
import net.minecraft.unmapped.C_62858513;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_91575016;
import net.minecraft.unmapped.C_93816630;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_96114107;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_98834311;

final class WorldPackets {
   static final int SCORE_SLOTS = 3;
   private static final int MAP_SIDE = 128;

   private WorldPackets() {
   }

   private static BiMap<Integer, Class<? extends C_03562565>> kinds() {
      return C_98834311.f_21760349.m_69060390();
   }

   static byte[] serialize(C_03562565 p) {
      Integer id = kinds().inverse().get(p.getClass());
      if (id == null) {
         return null;
      } else {
         C_04635774 buf = new C_04635774(Unpooled.buffer(256));

         Object var4;
         try {
            buf.m_33842999(id);
            p.m_17566769(buf);
            byte[] out = new byte[buf.readableBytes()];
            buf.readBytes(out);
            return out;
         } catch (RuntimeException var8) {
            AetherisClient.LOGGER.debug("Recording: could not write {}", p.getClass().getSimpleName(), var8);
            var4 = null;
         } finally {
            buf.release();
         }

         return (byte[])var4;
      }
   }

   static C_03562565 packet(int id) {
      return C_03562565.m_80296734(kinds(), id);
   }

   static C_03562565 join(Minecraft mc, C_34399650 world, C_57778754 me, C_88014908 net) {
      return new C_47909326(
         me.m_27036738(),
         mc.f_17639899.getCurrentGameType(),
         world.m_67440400().m_54777902(),
         me.f_11819711,
         world.getDifficulty(),
         net.f_62844422,
         world.m_67440400().m_80583926()
      );
   }

   static C_03562565 chunk(C_14917579 c) {
      return (C_03562565)(hasBlocks(c) ? new C_62858513(c, true, 65535) : new C_96114107(Collections.singletonList(c)));
   }

   static boolean hasBlocks(C_14917579 c) {
      for (C_56057114 s : c.m_38475086()) {
         if (s != null && !s.m_34742482()) {
            return true;
         }
      }

      return false;
   }

   static List<C_03562565> map(int id, C_88220120 d) {
      List<C_03562565> out = new ArrayList<>(130);

      for (int x = 0; x < 128; x++) {
         byte[] column = new byte[131];
         column[1] = (byte)x;
         boolean seen = false;

         for (int y = 0; y < 128; y++) {
            byte colour = d.f_92352078[y * 128 + x];
            column[3 + y] = colour;
            seen |= colour != 0;
         }

         if (seen) {
            out.add(new C_17555991(id, column));
         }
      }

      List<C_31065883> marks = new ArrayList<>(d.f_44277316.values());
      byte[] all = new byte[1 + 3 * marks.size()];
      all[0] = 1;

      for (int i = 0; i < marks.size(); i++) {
         C_31065883 m = marks.get(i);
         all[3 * i + 1] = (byte)(m.f_92712536 << 4 | m.f_94290978 & 15);
         all[3 * i + 2] = m.f_54078924;
         all[3 * i + 3] = m.f_05511063;
      }

      out.add(new C_17555991(id, all));
      out.add(new C_17555991(id, new byte[]{2, d.f_33758208}));
      return out;
   }

   static void worldState(List<byte[]> out, C_34399650 world) {
      C_93816630 spawn = world.m_84569052();
      Snapshot.add(out, new C_91575016(spawn.f_39781383, spawn.f_62514677, spawn.f_38078371));
      boolean cycle = world.m_18124683().m_13095293("doDaylightCycle");
      Snapshot.add(out, new C_23459903(world.m_13949261(), world.m_08839739(), cycle));
      Features.AMBIENCE.pause();

      try {
         if (world.m_68511828()) {
            Snapshot.add(out, new C_35876374(1, 0.0F));
            Snapshot.add(out, new C_35876374(7, world.m_77661568(1.0F)));
            Snapshot.add(out, new C_35876374(8, world.m_10970845(1.0F)));
         }
      } finally {
         Features.AMBIENCE.resume();
      }
   }

   static C_03562565 position(C_57778754 me) {
      return new C_24866764(me.f_78826675, me.f_00583773.f_80314167 + me.f_85480687, me.f_97691941, me.f_80130373, me.f_03549461, me.f_47825615);
   }

   static C_03562565 target(C_42232651 e) {
      int x = e.f_16319839;
      int y = e.f_59722398;
      int z = e.f_79826809;
      return !(e instanceof C_49852638)
            && (x != 0 || y != 0 || z != 0)
            && (
               x != C_45510667.m_80489169(e.f_78826675 * 32.0)
                  || y != C_45510667.m_80489169(e.f_31030949 * 32.0)
                  || z != C_45510667.m_80489169(e.f_97691941 * 32.0)
            )
         ? new C_14614014(e.m_27036738(), x, y, z, (byte)(e.f_80130373 * 256.0F / 360.0F), (byte)(e.f_03549461 * 256.0F / 360.0F))
         : null;
   }

   static void player(List<byte[]> out, C_40996800 e, C_88014908 net) {
      Snapshot.add(out, new C_18608044(e));
   }

   static C_03562565 score(C_25287165 s) {
      return new C_61522066(s, 0);
   }

   static byte[] team(C_97595263 t) {
      byte[] b = serialize(new C_05062620(t, 0));
      if (b == null) {
         throw new IllegalStateException("the team cannot be written");
      } else {
         return b;
      }
   }

   static C_03562565 chatLine(C_95231345 text) {
      return new C_47185453(text);
   }

   static List<byte[]> playerList(C_88014908 net) {
      List<byte[]> out = new ArrayList<>();

      for (Object row : net.f_24920504) {
         C_97147141 p = (C_97147141)row;
         Snapshot.add(out, new C_70759607(p.f_06327086, true, p.f_27079839));
      }

      return out;
   }

   static byte[] headerFooter(Minecraft mc) {
      return null;
   }

   static byte[] headerFooter(C_95231345 header, C_95231345 footer) {
      return null;
   }
}
