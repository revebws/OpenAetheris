package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.mixin.ChunkProviderClientAccessor;
import dev.aetheris.mc189.mixin.EntityTrackerEntryAccessor;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03515887;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_10010951;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_23223837;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_26792765;
import net.minecraft.unmapped.C_26894433;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_28545193;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_30731159;
import net.minecraft.unmapped.C_34303511;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_37218927;
import net.minecraft.unmapped.C_37334942;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42699272;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_52156807;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_62933986;
import net.minecraft.unmapped.C_65195890;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_75615713;
import net.minecraft.unmapped.C_77505663;
import net.minecraft.unmapped.C_78726810;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97595263;

final class Snapshot {
   private Snapshot() {
   }

   static List<byte[]> build(Minecraft mc) {
      List<byte[]> out = new ArrayList<>();
      C_34399650 world = mc.f_26407825;
      C_57778754 me = mc.f_28396371;
      C_88014908 net = mc.m_55181026();
      if (world != null && me != null && net != null) {
         add(out, WorldPackets.join(mc, world, me, net));
         Snapshot.LeftOut left = new Snapshot.LeftOut();
         left.run("player list", () -> out.addAll(WorldPackets.playerList(net)));
         left.run("tab list header", () -> {
            byte[] tab = WorldPackets.headerFooter(mc);
            if (tab != null) {
               out.add(tab);
            }
         });
         left.run("world state", () -> WorldPackets.worldState(out, world));
         C_30731159 chunks = (C_30731159)world.m_42764957();

         for (C_14917579 c : new ArrayList<>(((ChunkProviderClientAccessor)chunks).aetheris$chunks())) {
            if (c.isLoaded()) {
               left.run("chunk", () -> add(out, WorldPackets.chunk(c)));
            }
         }

         for (C_40735137 te : new ArrayList<C_40735137>(world.f_26916838)) {
            left.run("block entity", () -> {
               C_03562565 p = te.m_62241873();
               if (p != null) {
                  add(out, p);
               }
            });
         }

         for (int id : maps(world, me)) {
            left.run("map", () -> map(out, world, id));
         }

         playerState(out, me, left);
         List<C_42232651> riders = new ArrayList<>();

         for (C_42232651 e : new ArrayList<C_42232651>(world.f_97717459)) {
            if (e != me && !e.f_42219270) {
               left.run("entity", () -> entity(out, e, riders, net));
            }
         }

         if (me.f_03824457 != null) {
            riders.add(me);
         }

         for (C_42232651 ex : riders) {
            left.run("rider", () -> add(out, new C_37334942(0, ex, ex.f_03824457)));
         }

         scoreboard(out, world.m_63054104(), left);
         left.run("chat", () -> chat(out, mc));
         left.log();
         return out;
      } else {
         return out;
      }
   }

   private static Set<Integer> maps(C_34399650 world, C_57778754 me) {
      Set<Integer> ids = new LinkedHashSet<>();
      if (me != null) {
         for (C_88708284 s : me.f_29439708.f_35249023) {
            addMap(ids, s);
         }
      }

      for (C_42232651 e : (Iterable<C_42232651>)world.f_97717459) {
         if (e instanceof C_26894433) {
            addMap(ids, ((C_26894433)e).m_69644049());
         }
      }

      return ids;
   }

   private static void addMap(Set<Integer> ids, C_88708284 s) {
      if (s != null && s.m_23235460() instanceof C_75615713) {
         ids.add(s.m_21098843());
      }
   }

   private static void map(List<byte[]> out, C_34399650 world, int id) {
      C_03515887 d = world.m_49388823(C_88220120.class, "map_" + id);
      if (d instanceof C_88220120) {
         for (C_03562565 p : WorldPackets.map(id, (C_88220120)d)) {
            add(out, p);
         }
      }
   }

   private static void playerState(List<byte[]> out, C_57778754 me, Snapshot.LeftOut left) {
      add(out, WorldPackets.position(me));
      left.run("attributes", () -> attributes(out, me));
      left.run("player state", () -> {
         add(out, new C_52156807(me.f_77844715));
         add(out, new C_62933986(me.f_29439708.f_13682807));
         add(out, new C_78726810(0, me.f_67740326.m_11496191()));
         add(out, new C_65195890(me.m_09697920(), me.m_78327552().m_29515665(), me.m_78327552().m_46919241()));
         add(out, new C_23223837(me.f_61630801, me.f_53417378, me.f_48390255));
         add(out, new C_42699272(me.m_27036738(), me.m_82885919(), true));
      });

      for (C_30281404 e : (Iterable<C_30281404>)me.m_90679760()) {
         left.run("potion effect", () -> add(out, new C_26792765(me.m_27036738(), e)));
      }
   }

   private static void entity(List<byte[]> out, C_42232651 e, List<C_42232651> riders, C_88014908 net) {
      if (e instanceof C_40996800) {
         WorldPackets.player(out, (C_40996800)e, net);
      } else {
         C_03562565 spawn = spawnPacket(e);
         if (spawn == null) {
            return;
         }

         add(out, spawn);
         add(out, new C_42699272(e.m_27036738(), e.m_82885919(), true));
      }

      C_03562565 target = WorldPackets.target(e);
      if (target != null) {
         add(out, target);
      }

      add(out, new C_27971442(e));
      if (e instanceof C_74425583 l) {
         attributes(out, l);
         add(out, new C_10010951(e, (byte)Math.floor(l.m_11917745() * 256.0F / 360.0F)));

         for (int slot = 0; slot < 5; slot++) {
            C_88708284 s = l.m_92665564(slot);
            if (s != null) {
               add(out, new C_21829382(e.m_27036738(), slot, s));
            }
         }
      }

      if (e.f_03824457 != null) {
         riders.add(e);
      }
   }

   private static void attributes(List<byte[]> out, C_74425583 e) {
      add(out, new C_28545193(e.m_27036738(), e.m_30084882().m_09585830()));
   }

   private static C_03562565 spawnPacket(C_42232651 e) {
      try {
         return ((EntityTrackerEntryAccessor)(new C_77505663(e, 64, 1, false))).aetheris$spawnPacket();
      } catch (RuntimeException var2) {
         return null;
      }
   }

   private static void scoreboard(List<byte[]> out, C_73166169 board, Snapshot.LeftOut left) {
      for (C_30593188 o : new ArrayList<C_30593188>(board.m_93565632())) {
         left.run("scoreboard objective", () -> add(out, new C_34303511(o, 0)));
      }

      for (C_25287165 s : new ArrayList<C_25287165>(board.m_66036315())) {
         if (s.m_92581223() != null) {
            left.run("score", () -> add(out, WorldPackets.score(s)));
         }
      }

      for (int slot = 0; slot < 3; slot++) {
         C_30593188 o = board.m_63794212(slot);
         if (o != null) {
            int at = slot;
            left.run("scoreboard slot", () -> add(out, new C_37218927(at, o)));
         }
      }

      for (C_97595263 t : new ArrayList<C_97595263>(board.m_72794923())) {
         left.run("team", () -> out.add(WorldPackets.team(t)));
      }
   }

   private static void chat(List<byte[]> out, Minecraft mc) {
      List<C_46155730> lines = ((GuiNewChatAccessor)mc.f_28235293.m_20387035()).aetheris$lines();
      int now = mc.f_28235293.m_76131799();

      for (int i = lines.size() - 1; i >= 0; i--) {
         C_46155730 line = lines.get(i);
         int age = now - line.m_65631873();
         if (age < 200) {
            out.add(ChatAge.message(age));
            add(out, WorldPackets.chatLine(line.m_15183391()));
         }
      }
   }

   static void add(List<byte[]> out, C_03562565 p) {
      byte[] b = WorldPackets.serialize(p);
      if (b != null) {
         out.add(b);
      }
   }

   private static final class LeftOut {
      private int count;
      private RuntimeException first;
      private String firstWhat;

      void run(String what, Runnable part) {
         try {
            part.run();
         } catch (RuntimeException var4) {
            if (this.count++ == 0) {
               this.first = var4;
               this.firstWhat = what;
            }
         }
      }

      void log() {
         if (this.count > 0) {
            AetherisClient.LOGGER.warn("Recording: the world snapshot left out {} part(s), the first a {}", this.count, this.firstWhat, this.first);
         }
      }
   }

   static final class Progressive {
      private final C_34399650 world;
      private final ArrayDeque<C_14917579> chunks;
      private ArrayDeque<Integer> maps;
      private final Snapshot.LeftOut left = new Snapshot.LeftOut();
      private boolean done;

      private Progressive(C_34399650 world, ArrayDeque<C_14917579> chunks) {
         this.world = world;
         this.chunks = chunks;
      }

      static Snapshot.Progressive begin(Minecraft mc, List<byte[]> out) {
         C_34399650 world = mc.f_26407825;
         C_57778754 me = mc.f_28396371;
         C_88014908 net = mc.m_55181026();
         if (world != null && me != null && net != null) {
            Snapshot.add(out, WorldPackets.join(mc, world, me, net));
            Snapshot.Progressive p = new Snapshot.Progressive(world, new ArrayDeque<>(((ChunkProviderClientAccessor)world.m_42764957()).aetheris$chunks()));
            Snapshot.LeftOut left = p.left;
            left.run("player list", () -> out.addAll(WorldPackets.playerList(net)));
            left.run("tab list header", () -> {
               byte[] tab = WorldPackets.headerFooter(mc);
               if (tab != null) {
                  out.add(tab);
               }
            });
            left.run("world state", () -> WorldPackets.worldState(out, world));
            Snapshot.playerState(out, me, left);
            Snapshot.scoreboard(out, world.m_63054104(), left);
            left.run("chat", () -> Snapshot.chat(out, mc));
            return p;
         } else {
            return null;
         }
      }

      boolean stale(Minecraft mc) {
         return mc.f_26407825 != this.world || mc.f_28396371 == null;
      }

      boolean step(Minecraft mc, List<byte[]> out, long budgetNanos) {
         if (this.done) {
            return true;
         } else {
            long end = System.nanoTime() + budgetNanos;
            C_30731159 provider = (C_30731159)this.world.m_42764957();

            while (!this.chunks.isEmpty()) {
               C_14917579 c = this.chunks.poll();
               if (c.isLoaded() && provider.m_63148559(c.f_61945954, c.f_46577147) == c) {
                  this.left.run("chunk", () -> Snapshot.add(out, WorldPackets.chunk(c)));

                  for (C_40735137 te : new ArrayList<C_40735137>(c.getTileEntityMap().values())) {
                     this.left.run("block entity", () -> {
                        C_03562565 d = te.m_62241873();
                        if (d != null) {
                           Snapshot.add(out, d);
                        }
                     });
                  }
               }

               if (System.nanoTime() >= end) {
                  return false;
               }
            }

            C_57778754 me = mc.f_28396371;
            if (this.maps == null) {
               this.maps = new ArrayDeque<>(Snapshot.maps(this.world, me));
            }

            while (!this.maps.isEmpty()) {
               int id = this.maps.poll();
               this.left.run("map", () -> Snapshot.map(out, this.world, id));
               if (System.nanoTime() >= end) {
                  return false;
               }
            }

            List<C_42232651> riders = new ArrayList<>();

            for (C_42232651 e : new ArrayList<C_42232651>(this.world.f_97717459)) {
               if (e != me && !e.f_42219270) {
                  this.left.run("entity", () -> Snapshot.entity(out, e, riders, mc.m_55181026()));
               }
            }

            if (me != null && me.f_03824457 != null) {
               riders.add(me);
            }

            for (C_42232651 ex : riders) {
               this.left.run("rider", () -> Snapshot.add(out, new C_37334942(0, ex, ex.f_03824457)));
            }

            this.left.log();
            this.done = true;
            return true;
         }
      }
   }
}
