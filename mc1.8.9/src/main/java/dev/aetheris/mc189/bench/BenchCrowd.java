package dev.aetheris.mc189.bench;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.mixin.NetworkPlayerInfoAccessor;
import io.netty.buffer.Unpooled;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_10010951;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24605386;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_42699272;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_63022874;
import net.minecraft.unmapped.C_68075090;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_99660737;
import net.minecraft.unmapped.C_48216712.C_26678328;
import net.minecraft.unmapped.C_48216712.C_86577839;
import net.minecraft.unmapped.C_70759607.C_20916865;
import net.minecraft.unmapped.C_72624737.C_57654234;

final class BenchCrowd {
   private static final boolean VARIETY = Boolean.getBoolean("aetheris.bench.crowdVariety");
   private static final boolean NEAR = !"false".equals(System.getProperty("aetheris.bench.near"));
   private static final boolean STILL = Boolean.getBoolean("aetheris.bench.crowdStill");
   private static final int ENTITY_ID_BASE = 2000000;
   private static final int NPC_TAB_TICKS = 100;
   private static final String[][] RANKS = new String[][]{
      {"r0", "§7", ""},
      {"r1", "§a[VIP] ", ""},
      {"r2", "§a[VIP§6+§a] ", ""},
      {"r3", "§b[MVP] ", ""},
      {"r4", "§b[MVP§c+§b] ", ""},
      {"r5", "§6[MVP§c++§6] ", ""},
      {"r6", "§b[MVP§e+§b] ", " §7[GUILD]"},
      {"r7", "§a[VIP] ", " §3[TEAM]"}
   };
   private static final String NPC_TEAM = "npc";
   private final BenchCrowd.Member[] members;
   private final int skins;
   private final int capes;
   private final long seed;
   private final double y;
   private final C_53395757[] particleTypes;
   private final int[][] particleArgs;
   private final int[] particleCalls;
   private final int[] particleCounts;
   private final Random serverRandom;
   private volatile boolean started;
   private int tick;
   private int skinned;
   private boolean skinsReady;
   private C_22168528[] skinLocations;
   private C_22168528[] capeLocations;
   private static final C_98888256[] HELD = new C_98888256[]{
      C_97448347.f_32542592,
      C_97448347.f_23360342,
      C_97448347.f_12347672,
      C_97448347.f_05713967,
      C_97448347.f_77207181,
      C_97448347.f_09748618,
      C_97448347.f_14704983,
      C_97448347.f_75193511,
      C_97448347.f_77023302,
      C_97448347.f_62555155,
      C_97448347.f_53685217,
      null,
      null
   };
   private volatile boolean cameAgain;
   private int npcsOffIn;

   private BenchCrowd(JsonObject o) {
      this.seed = o.has("seed") ? o.get("seed").getAsLong() : 1L;
      int players = o.has("players") ? o.get("players").getAsInt() : 70;
      JsonArray center = o.getAsJsonArray("center");
      double cx = center.get(0).getAsDouble();
      this.y = center.get(1).getAsDouble();
      double cz = center.get(2).getAsDouble();
      double spread = o.has("spread") ? o.get("spread").getAsDouble() : 10.0;
      double walkers = o.has("walkers") ? o.get("walkers").getAsDouble() : 0.6;
      this.skins = Math.max(1, o.has("skins") ? o.get("skins").getAsInt() : 48);
      this.capes = o.has("capes") ? o.get("capes").getAsInt() : 8;
      List<double[]> npcAt = new ArrayList<>();
      if (o.has("npcs")) {
         for (JsonElement e : o.getAsJsonArray("npcs")) {
            JsonArray a = e.getAsJsonArray();
            npcAt.add(new double[]{a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble()});
         }
      }

      List<double[]> nearAt = new ArrayList<>();
      if (NEAR && o.has("near")) {
         for (JsonElement e : o.getAsJsonArray("near")) {
            JsonArray a = e.getAsJsonArray();
            nearAt.add(new double[]{a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble(), a.get(3).getAsDouble()});
         }
      }

      List<String> names = new ArrayList<>();
      List<Integer> calls = new ArrayList<>();
      List<Integer> counts = new ArrayList<>();
      if (o.has("particles")) {
         for (JsonElement e : o.getAsJsonArray("particles")) {
            JsonArray a = e.getAsJsonArray();
            names.add(a.get(0).getAsString());
            calls.add(a.get(1).getAsInt());
            counts.add(a.get(2).getAsInt());
         }
      }

      this.particleTypes = new C_53395757[names.size()];
      this.particleArgs = new int[names.size()][];

      for (int k = 0; k < names.size(); k++) {
         String name = names.get(k);
         this.particleArgs[k] = new int[0];

         for (C_53395757 t : C_53395757.values()) {
            String n = t.m_55922205();
            if (n.equals(name)) {
               this.particleTypes[k] = t;
               break;
            }

            if (n.endsWith("_") && name.startsWith(n)) {
               this.particleTypes[k] = t;
               this.particleArgs[k] = new int[]{Integer.parseInt(name.substring(n.length()))};
               break;
            }
         }

         if (this.particleTypes[k] == null) {
            throw new IllegalArgumentException("unknown particle: " + name);
         }
      }

      this.particleCalls = calls.stream().mapToInt(Integer::intValue).toArray();
      this.particleCounts = counts.stream().mapToInt(Integer::intValue).toArray();
      this.serverRandom = new Random(this.seed ^ 25214903917L);
      Random r = new Random(this.seed);
      this.members = new BenchCrowd.Member[players + npcAt.size() + nearAt.size()];

      for (int i = 0; i < this.members.length; i++) {
         BenchCrowd.Member m = new BenchCrowd.Member();
         m.index = i;
         m.entityId = 2000000 + i;
         m.id = new UUID(r.nextLong() & -61441L | 16384L, r.nextLong() & 4611686018427387903L | Long.MIN_VALUE);
         m.npc = i >= players && i < players + npcAt.size();
         double[] near = i >= players + npcAt.size() ? nearAt.get(i - players - npcAt.size()) : null;
         if (near != null) {
            m.homeX = near[0];
            m.homeZ = near[1];
            m.yaw = (float)near[2];
            m.outfit = (int)near[3];
            m.name = playerName(r);
            m.team = RANKS[r.nextInt(RANKS.length)][0];
         } else if (m.npc) {
            double[] at = npcAt.get(i - players);
            m.homeX = at[0];
            m.homeZ = at[1];
            m.yaw = (float)at[2];
            m.name = npcName(r, i - players);
            m.team = "npc";
         } else {
            double a = r.nextDouble() * Math.PI * 2.0;
            double d = Math.sqrt(r.nextDouble()) * spread;
            m.homeX = cx + Math.cos(a) * d;
            m.homeZ = cz + Math.sin(a) * d;
            m.yaw = r.nextFloat() * 360.0F;
            m.name = playerName(r);
            m.team = RANKS[r.nextInt(RANKS.length)][0];
            m.walker = r.nextDouble() < walkers && !STILL;
            m.radius = 1.0 + r.nextDouble() * 3.0;
            double speed = 0.08 + r.nextDouble() * 0.14;
            m.step = (r.nextBoolean() ? 1 : -1) * speed / m.radius;
            m.phase = r.nextDouble() * Math.PI * 2.0;
         }

         m.swingIn = 10 + r.nextInt(120);
         m.uses = VARIETY && m.entityId % 13 == 2;
         m.skin = r.nextInt(this.skins);
         m.slim = r.nextInt(4) == 0;
         m.cape = this.capes > 0 && r.nextInt(8) == 0 ? r.nextInt(this.capes) : -1;
         equip(m, r);
         if (m.uses) {
            m.equipment[0] = new C_88708284((C_98888256)(m.entityId % 2 == 0 ? C_97448347.f_14704983 : C_97448347.f_09748618));
         }

         double[] p = this.position(m);
         m.fx = C_45510667.m_80489169(p[0] * 32.0);
         m.fy = C_45510667.m_80489169(this.y * 32.0);
         m.fz = C_45510667.m_80489169(p[1] * 32.0);
         this.members[i] = m;
      }
   }

   static BenchCrowd fromJson(JsonObject o) {
      return o == null ? null : new BenchCrowd(o);
   }

   int size() {
      return this.members.length;
   }

   private static String playerName(Random r) {
      String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_";
      int n = 4 + r.nextInt(12);
      StringBuilder b = new StringBuilder(n);

      for (int i = 0; i < n; i++) {
         b.append(chars.charAt(r.nextInt(chars.length())));
      }

      return b.toString();
   }

   private static String npcName(Random r, int i) {
      return String.format(Locale.ROOT, "§%cNPC%04d", "0123456789abcdef".charAt(r.nextInt(16)), i);
   }

   private static void equip(BenchCrowd.Member m, Random r) {
      m.equipment[0] = held(r);
      int kind = m.outfit >= 0 ? m.outfit : (m.npc ? 8 + r.nextInt(2) : r.nextInt(10));
      if (kind != 7 && kind != 8) {
         if (kind == 9) {
            C_98888256[][] sets = new C_98888256[][]{
               {C_97448347.f_26066323, C_97448347.f_96083412, C_97448347.f_28179182, C_97448347.f_79843933},
               {C_97448347.f_01813703, C_97448347.f_38604565, C_97448347.f_58688586, C_97448347.f_03425956},
               {C_97448347.f_74353995, C_97448347.f_14253115, C_97448347.f_31327985, C_97448347.f_79466229},
               {C_97448347.f_66461850, C_97448347.f_03865408, C_97448347.f_94137654, C_97448347.f_21812242}
            };
            C_98888256[] set = sets[r.nextInt(sets.length)];

            for (int s = 0; s < 4; s++) {
               C_88708284 st = new C_88708284(set[s]);
               if (r.nextInt(4) == 0) {
                  st.m_46809080(C_24720596.f_88357557, 1);
               }

               m.equipment[s + 1] = st;
            }
         }
      } else {
         C_97645581[] leather = new C_97645581[]{C_97448347.f_93923235, C_97448347.f_50087219, C_97448347.f_50102960, C_97448347.f_10961976};
         int colour = r.nextInt(16777216);

         for (int s = 0; s < 4; s++) {
            if (r.nextInt(5) != 0) {
               C_88708284 st = new C_88708284(leather[s]);
               leather[s].m_65019691(st, colour);
               m.equipment[s + 1] = st;
            }
         }
      }
   }

   private static C_88708284 held(Random r) {
      C_98888256 item = HELD[r.nextInt(HELD.length)];
      if (item == null) {
         return r.nextBoolean() ? null : new C_88708284(C_98888256.m_11873116(C_53524147.f_06064716), 1, r.nextInt(16));
      } else {
         C_88708284 st = item == C_97448347.f_53685217 ? new C_88708284(item, 1, 3) : new C_88708284(item);
         if (item == C_97448347.f_77207181 && r.nextBoolean()) {
            st.m_46809080(C_24720596.f_73649798, 1);
         }

         return st;
      }
   }

   private double[] position(BenchCrowd.Member m) {
      return !m.walker ? new double[]{m.homeX, m.homeZ} : new double[]{m.homeX + Math.cos(m.phase) * m.radius, m.homeZ + Math.sin(m.phase) * m.radius};
   }

   static byte angle(float degrees) {
      return (byte)C_45510667.m_44742066(degrees * 256.0F / 360.0F);
   }

   static <P extends C_03562565<?>> P read(P packet, BenchCrowd.Writer w) {
      C_04635774 b = new C_04635774(Unpooled.buffer());

      try {
         w.write(b);
         packet.m_13296744(b);
      } catch (IOException var7) {
         throw new IllegalStateException(var7);
      } finally {
         b.release();
      }

      return packet;
   }

   private static C_99660737 handler(C_29144146 server) {
      List<C_49202226> players = server.m_49852985().m_90939046();
      return players.isEmpty() ? null : players.get(0).f_70275341;
   }

   void tick(C_29144146 server) {
      if (server != null) {
         server.m_78135006(new Runnable() {
            @Override
            public void run() {
               C_99660737 h = BenchCrowd.handler(server);
               if (h != null) {
                  if (!BenchCrowd.this.started) {
                     BenchCrowd.this.start(server, h);
                     BenchCrowd.this.started = true;
                  } else {
                     BenchCrowd.this.serverTick(server, h);
                  }
               }
            }
         });
      }
   }

   private void start(C_29144146 server, C_99660737 h) {
      C_73166169 sb = server.m_54705229(0).m_63054104();

      for (String[] rank : RANKS) {
         C_97595263 t = sb.m_65173612(rank[0]) != null ? sb.m_65173612(rank[0]) : sb.m_58841967(rank[0]);
         t.m_09256228(rank[1]);
         t.m_49148094(rank[2]);
      }

      C_97595263 npcTeam = sb.m_65173612("npc") != null ? sb.m_65173612("npc") : sb.m_58841967("npc");
      npcTeam.m_09256228("§8[NPC] ");
      npcTeam.m_09939469(C_57654234.f_95438097);

      for (BenchCrowd.Member m : this.members) {
         sb.m_25588812(m.name, m.team);
      }

      this.list(h, this.members);

      for (BenchCrowd.Member m : this.members) {
         spawn(m, h);
      }

      AetherisClient.LOGGER.info("[bench] crowd sent: {} players ({} NPCs), {} skins, {} capes", this.members.length, this.countNpcs(), this.skins, this.capes);
   }

   private void list(C_99660737 h, BenchCrowd.Member[] who) {
      h.m_61088315(read(new C_70759607(), b -> {
         b.m_54378485(C_20916865.f_17390376);
         b.m_33842999(who.length);

         for (BenchCrowd.Member m : who) {
            b.m_68229041(m.id);
            b.m_67283893(m.name);
            b.m_33842999(0);
            b.m_33842999(m.npc ? 1 : 2);
            b.m_33842999(m.npc ? 0 : 20 + this.serverRandom.nextInt(180));
            b.writeBoolean(false);
         }
      }));
   }

   private BenchCrowd.Member[] npcs() {
      return Arrays.stream(this.members).filter(m -> m.npc).toArray(BenchCrowd.Member[]::new);
   }

   private void unlist(C_99660737 h, BenchCrowd.Member[] who) {
      if (who.length > 0) {
         h.m_61088315(read(new C_70759607(), b -> {
            b.m_54378485(C_20916865.f_38385708);
            b.m_33842999(who.length);

            for (BenchCrowd.Member m : who) {
               b.m_68229041(m.id);
            }
         }));
      }
   }

   void again(C_99660737 h) {
      this.cameAgain = true;
      this.list(h, this.npcs());
      this.npcsOffIn = 100;

      for (BenchCrowd.Member m : this.members) {
         m.sentPitch = 0;
         spawn(m, h);
      }
   }

   static void spawn(BenchCrowd.Member m, C_99660737 h) {
      h.m_61088315(read(new C_18608044(), b -> {
         b.m_33842999(m.entityId);
         b.m_68229041(m.id);
         b.writeInt(m.fx);
         b.writeInt(m.fy);
         b.writeInt(m.fz);
         b.writeByte(angle(m.yaw));
         b.writeByte(0);
         C_88708284 hand = m.equipment[0];
         b.writeShort(hand == null ? 0 : C_98888256.m_18004261(hand.m_23235460()));
         b.writeByte(0);
         b.writeByte(VARIETY && m.entityId % 5 == 1 ? 2 : 0);
         b.writeByte(102);
         b.writeFloat(20.0F);
         b.writeByte(10);
         b.writeByte(!VARIETY ? 127 : (m.entityId % 7 == 3 ? 63 : (m.entityId % 11 == 4 ? 125 : 127)));
         b.writeByte(127);
      }));

      for (int s = 0; s < 5; s++) {
         if (m.equipment[s] != null) {
            h.m_61088315(new C_21829382(m.entityId, s, m.equipment[s]));
         }
      }

      m.sentYaw = angle(m.yaw);
      m.sentHead = m.sentYaw;
      h.m_61088315(headLook(m.entityId, (byte)m.sentHead));
   }

   private int countNpcs() {
      int n = 0;

      for (BenchCrowd.Member m : this.members) {
         if (m.npc) {
            n++;
         }
      }

      return n;
   }

   static C_10010951 headLook(int id, byte yaw) {
      return read(new C_10010951(), b -> {
         b.m_33842999(id);
         b.writeByte(yaw);
      });
   }

   private void serverTick(C_29144146 server, C_99660737 h) {
      this.tick++;
      C_49202226 viewer = h.f_49078788;
      boolean moveTick = (this.tick & 1) == 0;
      if (CrowdEvents.ON) {
         CrowdEvents.tick(this.tick, this.members, server, h);
         if (CrowdMore.ON && this.tick >= 300) {
            CrowdMore.tick(this.tick, this.members, server, h);
         }
      }

      if (CrowdOver.ON) {
         CrowdOver.tick(this.tick, this.members, server, h);
      }

      for (BenchCrowd.Member m : this.members) {
         if ((!CrowdEvents.ON || !CrowdEvents.moves(m)) && !CrowdOver.moves(m)) {
            if (m.walker) {
               m.phase = m.phase + m.step;
               if (moveTick) {
                  double[] p = this.position(m);
                  int nx = C_45510667.m_80489169(p[0] * 32.0);
                  int nz = C_45510667.m_80489169(p[1] * 32.0);
                  double vx = -Math.sin(m.phase) * m.step;
                  double vz = Math.cos(m.phase) * m.step;
                  float yaw = (float)Math.toDegrees(Math.atan2(-vx, vz));
                  int dx = Math.max(-127, Math.min(127, nx - m.fx));
                  int dz = Math.max(-127, Math.min(127, nz - m.fz));
                  m.fx += dx;
                  m.fz += dz;
                  m.sentYaw = angle(yaw);
                  h.m_61088315(new C_86577839(m.entityId, (byte)dx, (byte)0, (byte)dz, (byte)m.sentYaw, (byte)0, true));
                  int head = angle(yaw + 25.0F * C_45510667.m_61414107(this.tick * 0.05F + m.index));
                  if (head != m.sentHead) {
                     m.sentHead = head;
                     h.m_61088315(headLook(m.entityId, (byte)head));
                  }
               }
            } else if (moveTick) {
               float pitch = 0.0F;
               float yaw;
               if (m.npc && viewer != null) {
                  double dx = viewer.f_78826675 - m.fx / 32.0;
                  double dz = viewer.f_97691941 - m.fz / 32.0;
                  double dy = viewer.f_31030949 + viewer.m_75246573() - (m.fy / 32.0 + 1.62);
                  yaw = (float)Math.toDegrees(Math.atan2(-dx, dz));
                  pitch = (float)(-Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))));
               } else {
                  yaw = m.yaw + 40.0F * C_45510667.m_61414107(this.tick * 0.03F + m.index * 0.7F);
               }

               int body = angle(yaw);
               int pitchByte = angle(pitch);
               if (body != m.sentYaw || pitchByte != m.sentPitch) {
                  m.sentYaw = body;
                  m.sentPitch = pitchByte;
                  h.m_61088315(new C_26678328(m.entityId, (byte)body, (byte)pitchByte, true));
               }

               if (body != m.sentHead) {
                  m.sentHead = body;
                  h.m_61088315(headLook(m.entityId, (byte)body));
               }
            }

            if (--m.swingIn <= 0) {
               m.swingIn = 20 + this.serverRandom.nextInt(100);
               int id = m.entityId;
               h.m_61088315(read(new C_44929569(), b -> {
                  b.m_33842999(id);
                  b.writeByte(0);
               }));
            }

            if (m.uses && (this.tick % 60 == 10 || this.tick % 60 == 50)) {
               int flags = (m.entityId % 5 == 1 ? 2 : 0) | (this.tick % 60 == 10 ? 16 : 0);
               int user = m.entityId;
               h.m_61088315(read(new C_42699272(), b -> {
                  b.m_33842999(user);
                  b.writeByte(0);
                  b.writeByte(flags);
                  b.writeByte(127);
               }));
            }

            if (VARIETY && m.entityId % 9 == 0 && this.tick % 15 == 0) {
               int hurt = m.entityId;
               h.m_61088315(read(new C_44929569(), b -> {
                  b.m_33842999(hurt);
                  b.writeByte(1);
               }));
            }
         }
      }

      if (this.tick % 40 == 0 && !STILL && !CrowdOver.ON) {
         BenchCrowd.Member mx = this.members[this.serverRandom.nextInt(this.members.length)];
         if (!mx.npc && !mx.uses) {
            mx.equipment[0] = held(this.serverRandom);
            h.m_61088315(new C_21829382(mx.entityId, 0, mx.equipment[0]));
         }
      }

      if (this.tick == 100 || this.npcsOffIn > 0 && --this.npcsOffIn == 0) {
         this.unlist(h, this.npcs());
      }

      this.particles(server.m_54705229(0));
   }

   private void particles(C_70668269 w) {
      for (int k = 0; k < this.particleTypes.length; k++) {
         C_53395757 type = this.particleTypes[k];
         int[] args = this.particleArgs[k];

         for (int c = 0; c < this.particleCalls[k]; c++) {
            BenchCrowd.Member m = this.members[this.serverRandom.nextInt(this.members.length)];
            double px = m.fx / 32.0;
            double py = m.fy / 32.0 + 0.2 + this.serverRandom.nextDouble() * 1.8;
            double pz = m.fz / 32.0;
            w.m_50885107(type, px, py, pz, this.particleCounts[k], 0.3, 0.3, 0.3, 0.0, args);
         }
      }
   }

   void clientTick(Minecraft mc) {
      if (!this.skinsReady) {
         this.prepareSkins(mc);
         this.skinsReady = true;
      }

      C_88014908 net = mc.m_55181026();
      if (net != null && (this.skinned != this.members.length || this.cameAgain)) {
         for (BenchCrowd.Member m : this.members) {
            C_97147141 info = net.m_00890679(m.id);
            if (info != null && info != m.info) {
               NetworkPlayerInfoAccessor a = (NetworkPlayerInfoAccessor)info;
               a.aetheris$setSkinType(m.slim ? "slim" : "default");
               if (this.skinLocations[m.skin] != null) {
                  a.aetheris$setSkin(this.skinLocations[m.skin]);
               }

               if (m.cape >= 0 && this.capeLocations[m.cape] != null && !CrowdEvents.ON) {
                  a.aetheris$setCape(this.capeLocations[m.cape]);
               }

               a.aetheris$setTexturesLoaded(!CrowdEvents.ON);
               m.info = info;
               if (!m.skinned) {
                  m.skinned = true;
                  this.skinned++;
               }
            }
         }

         if (this.skinned == this.members.length && !this.cameAgain) {
            AetherisClient.LOGGER.info("[bench] crowd skins set for {} players", this.skinned);
            if (CrowdEvents.ON) {
               CrowdLooks.start(this.members, this.skinLocations, this.capeLocations);
            }
         }
      }
   }

   boolean skinned() {
      return this.skinned == this.members.length;
   }

   private void prepareSkins(Minecraft mc) {
      File dir = new File(mc.f_25803373, "aetheris-bench/skins");
      if (!dir.isDirectory() && !dir.mkdirs()) {
         AetherisClient.LOGGER.warn("[bench] crowd: cannot create {}", dir);
      }

      Random r = new Random(this.seed * 31L + 7L);
      this.skinLocations = new C_22168528[this.skins];

      for (int i = 0; i < this.skins; i++) {
         this.skinLocations[i] = load(mc, dir, String.format(Locale.ROOT, "%016x%016x", this.seed, i + 1L), skin(r), true);
      }

      this.capeLocations = new C_22168528[Math.max(0, this.capes)];

      for (int i = 0; i < this.capes; i++) {
         this.capeLocations[i] = load(mc, dir, String.format(Locale.ROOT, "%016x%016xc", this.seed, i + 1L), cape(r), false);
      }
   }

   private static C_22168528 load(Minecraft mc, File dir, String hash, BufferedImage image, boolean skin) {
      File file = new File(dir, hash);

      try {
         if (!file.isFile()) {
            ImageIO.write(image, "png", file);
         }
      } catch (IOException var7) {
         AetherisClient.LOGGER.warn("[bench] crowd: cannot write {}: {}", file, var7.toString());
      }

      if (!file.isFile()) {
         return null;
      } else {
         C_22168528 location = new C_22168528("skins/" + hash);
         mc.m_65924382().m_33729172(location, new C_63022874(file, "", C_24605386.m_30771077(), skin ? new C_68075090() : null));
         return location;
      }
   }

   private static int shade(Random r, int rgb, int spread) {
      int d = r.nextInt(2 * spread + 1) - spread;
      int red = Math.max(0, Math.min(255, (rgb >> 16 & 0xFF) + d));
      int green = Math.max(0, Math.min(255, (rgb >> 8 & 0xFF) + d));
      int blue = Math.max(0, Math.min(255, (rgb & 0xFF) + d));
      return 0xFF000000 | red << 16 | green << 8 | blue;
   }

   private static void fill(BufferedImage img, Random r, int x0, int y0, int x1, int y1, int rgb, double cover) {
      for (int y = y0; y < y1; y++) {
         for (int x = x0; x < x1; x++) {
            img.setRGB(x, y, r.nextDouble() < cover ? shade(r, rgb, 14) : 0);
         }
      }
   }

   private static BufferedImage skin(Random r) {
      int[] tones = new int[]{15780000, 14198904, 11565136, 9067066, 6175784, 16111029};
      int tone = tones[r.nextInt(tones.length)];
      int hair = r.nextInt(16777216) & 8355711;
      int shirt = r.nextInt(16777216);
      int trousers = r.nextInt(16777216) & 10461087;
      int shoes = r.nextInt(16777216) & 6250335;
      BufferedImage img = new BufferedImage(64, 64, 2);
      fill(img, r, 0, 0, 32, 16, tone, 1.0);
      fill(img, r, 8, 0, 24, 8, hair, 1.0);
      fill(img, r, 0, 8, 32, 10, hair, 1.0);
      fill(img, r, 32, 0, 64, 16, hair, 0.35);
      fill(img, r, 0, 16, 16, 32, trousers, 1.0);
      fill(img, r, 0, 28, 16, 32, shoes, 1.0);
      fill(img, r, 16, 16, 40, 32, shirt, 1.0);
      fill(img, r, 40, 16, 56, 32, shirt, 1.0);
      fill(img, r, 40, 26, 56, 32, tone, 1.0);
      fill(img, r, 0, 32, 56, 48, shirt, 0.25);
      fill(img, r, 16, 48, 32, 64, trousers, 1.0);
      fill(img, r, 16, 60, 32, 64, shoes, 1.0);
      fill(img, r, 32, 48, 48, 64, shirt, 1.0);
      fill(img, r, 32, 58, 48, 64, tone, 1.0);
      fill(img, r, 0, 48, 16, 64, trousers, 0.2);
      fill(img, r, 48, 48, 64, 64, shirt, 0.2);
      return img;
   }

   private static BufferedImage cape(Random r) {
      int base = r.nextInt(16777216);
      int stripe = r.nextInt(16777216);
      BufferedImage img = new BufferedImage(64, 32, 2);
      fill(img, r, 0, 0, 22, 17, base, 1.0);
      fill(img, r, 1, 6, 21, 9, stripe, 1.0);
      return img;
   }

   static final class Member {
      int index;
      UUID id;
      String name;
      int entityId;
      boolean npc;
      boolean walker;
      double homeX;
      double homeZ;
      double radius;
      double step;
      double phase;
      float yaw;
      int fx;
      int fy;
      int fz;
      int sentYaw = Integer.MIN_VALUE;
      int sentHead = Integer.MIN_VALUE;
      int sentPitch;
      int swingIn;
      boolean uses;
      String team;
      int outfit = -1;
      final C_88708284[] equipment = new C_88708284[5];
      int skin;
      boolean slim;
      int cape = -1;
      boolean skinned;
      C_97147141 info;
   }

   interface Writer {
      void write(C_04635774 var1) throws IOException;
   }
}
