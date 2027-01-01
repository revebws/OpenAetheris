package dev.aetheris.mc189.uitest;

import dev.aetheris.core.ServerProfiles;
import dev.aetheris.mc189.discord.DiscordStatus;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.ServerSwitch;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_23730550;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_47909326;
import net.minecraft.unmapped.C_57526564;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_95462098;
import net.minecraft.unmapped.C_06007608.C_36868821;

final class ServerJoinChecks {
   private static final String OWN = "uitest joins own";
   private static final String HERE = "uitest joins here";
   private static final String REST = "uitest joins rest";
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final String server;
   private long deadline;
   private boolean joined;
   private AetherisScreen library;
   private C_88014908 connection;
   private C_34399650 world;

   ServerJoinChecks(UiTestController t, String server) {
      this.t = t;
      this.server = server;
   }

   private int padding() {
      return this.t.core.fpsCounter.padding.getInt();
   }

   private String state() {
      return "padding " + this.padding() + ", address '" + ServerSwitch.currentKey(this.mc) + "'";
   }

   void prepare() {
      this.t.core.profiles.save("uitest joins own");
      this.t.core.fpsCounter.padding.set(6.0);
      this.t.core.profiles.save("uitest joins rest");
      this.t.core.fpsCounter.padding.set(7.0);
      this.t.core.profiles.save("uitest joins here");
      this.t.core.fpsCounter.padding.set(2.0);
      ServerProfiles ties = this.t.core.modules.serverProfiles;
      ties.tie(Servers.key(this.server), "uitest joins here");
      ties.tie("*", "uitest joins rest");
   }

   void loaded(String how) {
      this.t.check("Server profiles: joining the bench server loads its profile (" + how + ")", this.padding() == 7, this.state());
      this.t.core.fpsCounter.padding.set(4.0);
   }

   void hidden() {
      String status = DiscordStatus.where(this.mc, true);
      this.t
         .check(
            "Discord status: a game started with the address of a local server does not show it",
            ServerSwitch.currentKey(this.mc).equals(Servers.key(this.server)) && status.equals("Multiplayer"),
            status + ", " + this.state()
         );
   }

   void watched(String when) {
      this.t
         .check(
            "Server profiles: watching a recording made on that server loads nothing (" + when + ")",
            Replay.active() && Features.SERVER_SWITCH.seen(this.mc) && this.padding() == 4,
            this.state() + ", replay " + Replay.active() + ", connection seen " + Features.SERVER_SWITCH.seen(this.mc)
         );
   }

   void build() {
      this.t.steps.add(() -> {
         List<Recording> there = RecordingStore.list();
         this.t.tickAction = () -> {
            if (!there.isEmpty()) {
               this.library = new AetherisScreen(null, AetherisScreen.Page.RECORDINGS);
               this.mc.m_52715402(this.library);
               this.library.testWatch(there.get(0));
            }

            this.mc.m_52715402(new C_43496149(new C_95462098(), this.mc, new C_91543234("uitest", this.server, false)));
         };
         this.deadline = System.nanoTime() + 60000000000L;
         this.t.waitTicks(20);
      });
      this.t.steps.add(() -> {
         this.joined = this.mc.f_26407825 != null && this.mc.f_28396371 != null && this.mc.f_70816363 == null && !this.mc.m_10057689();
         if (!this.joined && System.nanoTime() < this.deadline) {
            this.t.stepIndex--;
            this.t.waitTicks(10);
         } else {
            this.t.waitTicks(5);
         }
      });
      this.t.steps.add(() -> this.loaded("again, from the server list"));
      this.t
         .steps
         .add(
            () -> this.t
               .check(
                  "Recordings: one that was still being read does not open over a server that is joined",
                  this.library != null && !this.library.testOpening() && !Replay.active() && this.joined,
                  "recording to open " + (this.library != null) + ", replay " + Replay.active() + ", joined " + this.joined
               )
         );
      this.moved("a respawn in another dimension", () -> new C_04694721(-1, C_57526564.f_55214254, C_61837504.f_74160535, C_36868821.f_11202516));
      this.moved("a respawn back", () -> new C_04694721(0, C_57526564.f_55214254, C_61837504.f_74160535, C_36868821.f_11202516));
      this.moved(
         "a second join packet",
         () -> new C_47909326(this.mc.f_28396371.m_27036738(), C_36868821.f_11202516, false, 0, C_57526564.f_55214254, 20, C_61837504.f_74160535, false)
      );
      this.t.steps.add(() -> {
         this.t.tickAction = () -> {
            if (this.mc.f_26407825 != null) {
               this.mc.f_26407825.m_99760164();
               this.mc.m_85741928(null);
            }

            this.mc.m_52715402(new C_95462098());
         };
         this.t.waitTicks(20);
      });
      this.t.steps.add(() -> {
         ServerProfiles ties = this.t.core.modules.serverProfiles;
         ties.tie(Servers.key(this.server), null);
         ties.tie("*", null);
         this.t.core.profiles.load("uitest joins own");
         this.t.core.profiles.delete("uitest joins own");
         this.t.core.profiles.delete("uitest joins here");
         this.t.core.profiles.delete("uitest joins rest");
      });
   }

   private void moved(String how, ServerJoinChecks.Sent sent) {
      this.t.steps.add(() -> {
         if (this.joined) {
            this.connection = this.mc.f_28396371.f_92520382;
            this.world = this.mc.f_26407825;
            this.t.tickAction = () -> {
               try {
                  sent.packet().m_04853589(this.connection);
               } catch (Exception var4) {
                  this.t.check("Server profiles: the packet of " + how, false, var4.toString());
               }
            };
            this.t.waitTicks(20);
         }
      });
      this.t
         .steps
         .add(
            () -> {
               boolean elsewhere = this.joined && this.mc.f_26407825 != null && this.mc.f_26407825 != this.world;
               this.t
                  .check(
                     "Server profiles: a move on the same connection loads nothing (" + how + ")",
                     elsewhere && this.mc.f_28396371.f_92520382 == this.connection && Features.SERVER_SWITCH.seen(this.mc) && this.padding() == 4,
                     this.state() + ", another world " + elsewhere
                  );
            }
         );
   }

   private interface Sent {
      C_03562565<C_23730550> packet();
   }
}
