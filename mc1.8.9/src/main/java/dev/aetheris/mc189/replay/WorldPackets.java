package dev.aetheris.mc189.replay;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.mixin.GuiPlayerTabOverlayAccessor;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_17555991;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_23459903;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_35369014;
import net.minecraft.unmapped.C_35876374;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_47909326;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_49852638;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_61522066;
import net.minecraft.unmapped.C_62858513;
import net.minecraft.unmapped.C_68445866;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_91575016;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_96114107;
import net.minecraft.unmapped.C_96959155;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_98834311;
import net.minecraft.unmapped.C_68445866.C_49428745;
import net.minecraft.unmapped.C_72624737.C_57654234;

final class WorldPackets {
   static final int SCORE_SLOTS = 19;

   private WorldPackets() {
   }

   static byte[] serialize(C_03562565 p) {
      Integer id = C_98834311.f_21760349.m_26121671(C_35369014.f_38007858, p);
      if (id == null) {
         return null;
      } else {
         C_04635774 payload = p instanceof C_96959155 c ? c.m_98195067() : null;
         int unread = payload != null ? payload.readerIndex() : 0;
         C_04635774 buf = new C_04635774(Unpooled.buffer(256));

         Object var6;
         try {
            buf.m_33842999(id);
            p.m_17566769(buf);
            byte[] out = new byte[buf.readableBytes()];
            buf.readBytes(out);
            return out;
         } catch (RuntimeException | IOException var10) {
            AetherisClient.LOGGER.debug("Recording: could not write {}", p.getClass().getSimpleName(), var10);
            var6 = null;
         } finally {
            buf.release();
            if (payload != null) {
               payload.readerIndex(unread);
            }
         }

         return (byte[])var6;
      }
   }

   static C_03562565 packet(int id) throws IllegalAccessException, InstantiationException {
      return C_98834311.f_21760349.m_04439178(C_35369014.f_38007858, id);
   }

   static C_03562565 join(Minecraft mc, C_34399650 world, C_57778754 me, C_88014908 net) {
      return new C_47909326(
         me.m_27036738(),
         mc.f_17639899.m_01999747(),
         world.m_67440400().m_54777902(),
         me.f_11819711,
         world.m_94969461(),
         net.f_62844422,
         world.m_59003592(),
         me.m_27409739()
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
      return List.of(new C_17555991(id, d.f_33758208, d.f_44277316.values(), d.f_92352078, 0, 0, 128, 128));
   }

   static void worldState(List<byte[]> out, C_34399650 world) {
      Snapshot.add(out, new C_91575016(world.m_84569052()));
      boolean cycle = world.m_18124683().m_13095293("doDaylightCycle");
      Snapshot.add(out, new C_23459903(world.m_13949261(), world.m_08839739(), cycle));
      Snapshot.add(out, new C_68445866(world.m_03846112(), C_49428745.f_07391748));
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
      return new C_24866764(me.f_78826675, me.f_31030949, me.f_97691941, me.f_80130373, me.f_03549461, Collections.emptySet());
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
         ? new C_14614014(e.m_27036738(), x, y, z, (byte)(e.f_80130373 * 256.0F / 360.0F), (byte)(e.f_03549461 * 256.0F / 360.0F), e.f_47825615)
         : null;
   }

   static void player(List<byte[]> out, C_40996800 e, C_88014908 net) {
      player(out, e, net == null || net.m_00890679(e.m_37763343().getId()) != null);
   }

   static void player(List<byte[]> out, C_40996800 e, boolean listed) {
      if (!listed) {
         out.add(playerList(Collections.singletonList(new C_97147141(e.m_37763343()))));
      }

      Snapshot.add(out, new C_18608044(e));
      if (!listed) {
         out.add(unlisted(e.m_37763343().getId()));
      }
   }

   static C_03562565 score(C_25287165 s) {
      return new C_61522066(s);
   }

   static byte[] team(C_97595263 t) {
      C_04635774 b = new C_04635774(Unpooled.buffer(256));

      byte[] var11;
      try {
         b.m_33842999(62);
         b.m_67283893(t.m_76154159());
         b.writeByte(0);
         b.m_67283893(orEmpty(t.m_68253775()));
         b.m_67283893(orEmpty(t.m_92719207()));
         b.m_67283893(orEmpty(t.m_59892403()));
         b.writeByte((t.m_87103140() ? 1 : 0) | (t.m_43820849() ? 2 : 0));
         C_57654234 tags = t.m_57369594();
         b.m_67283893((tags != null ? tags : C_57654234.f_06524193).f_25953782);
         C_49122968 color = t.m_88062935();
         b.writeByte(color != null ? color.m_13275291() : -1);
         List<String> members = new ArrayList<>(t.m_97938750());
         b.m_33842999(members.size());

         for (String m : members) {
            b.m_67283893(m);
         }

         byte[] out = new byte[b.readableBytes()];
         b.readBytes(out);
         var11 = out;
      } finally {
         b.release();
      }

      return var11;
   }

   private static String orEmpty(String s) {
      return s != null ? s : "";
   }

   static C_03562565 chatLine(C_95231345 text) {
      return new C_47185453(text, (byte)0);
   }

   static List<byte[]> playerList(C_88014908 net) {
      return List.of(playerList(net.m_14477822()));
   }

   private static byte[] playerList(Collection<C_97147141> infos) {
      C_04635774 b = new C_04635774(Unpooled.buffer(1024));

      byte[] var14;
      try {
         b.m_33842999(56);
         b.m_33842999(0);
         List<C_97147141> list = new ArrayList<>(infos);
         b.m_33842999(list.size());

         for (C_97147141 info : list) {
            GameProfile gp = info.m_15269411();
            b.m_68229041(gp.getId());
            b.m_67283893(gp.getName() == null ? "" : gp.getName());
            b.m_33842999(gp.getProperties().size());

            for (Property p : gp.getProperties().values()) {
               b.m_67283893(p.getName());
               b.m_67283893(p.getValue());
               b.writeBoolean(p.hasSignature());
               if (p.hasSignature()) {
                  b.m_67283893(p.getSignature());
               }
            }

            b.m_33842999(info.m_10134581() == null ? 0 : info.m_10134581().m_96727339());
            b.m_33842999(info.m_77971615());
            C_95231345 name = info.m_93267006();
            b.writeBoolean(name != null);
            if (name != null) {
               b.m_20104341(name);
            }
         }

         byte[] out = new byte[b.readableBytes()];
         b.readBytes(out);
         var14 = out;
      } catch (IOException var11) {
         throw new IllegalStateException(var11);
      } finally {
         b.release();
      }

      return var14;
   }

   private static byte[] unlisted(UUID id) {
      C_04635774 b = new C_04635774(Unpooled.buffer(32));

      byte[] var3;
      try {
         b.m_33842999(56);
         b.m_33842999(4);
         b.m_33842999(1);
         b.m_68229041(id);
         byte[] out = new byte[b.readableBytes()];
         b.readBytes(out);
         var3 = out;
      } finally {
         b.release();
      }

      return var3;
   }

   static byte[] headerFooter(Minecraft mc) {
      GuiPlayerTabOverlayAccessor tab = (GuiPlayerTabOverlayAccessor)mc.f_28235293.m_27426891();
      C_95231345 header = tab.aetheris$header();
      C_95231345 footer = tab.aetheris$footer();
      return header == null && footer == null ? null : headerFooter(header, footer);
   }

   static byte[] headerFooter(C_95231345 header, C_95231345 footer) {
      C_04635774 b = new C_04635774(Unpooled.buffer(256));

      Object var4;
      try {
         b.m_33842999(71);
         b.m_20104341((C_95231345)(header != null ? header : new C_69136080("")));
         b.m_20104341((C_95231345)(footer != null ? footer : new C_69136080("")));
         byte[] out = new byte[b.readableBytes()];
         b.readBytes(out);
         return out;
      } catch (RuntimeException | IOException var8) {
         var4 = null;
      } finally {
         b.release();
      }

      return (byte[])var4;
   }
}
