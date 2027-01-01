package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.GameStats;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.stats.PlayerStats;
import dev.aetheris.stats.StatsBook;
import dev.aetheris.stats.StatsText;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_66561723;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_97147141;

final class GameStatsChecks {
   private static final int PLAYERS = 12;
   private static final int HIDDEN = 5;
   private static final int UNKNOWN = 6;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final GameStats stats = Features.GAME_STATS;
   private final List<UUID> asked = new ArrayList<>();
   private final List<StatsBook.Source> sources = new ArrayList<>();
   private C_30593188 sidebar;
   private int said;

   GameStatsChecks(UiTestController t) {
      this.t = t;
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   private static UUID id(int player) {
      return new UUID(16384L, player + 1L);
   }

   private CompletableFuture<StatsBook.Reply> answer(StatsBook.Source source, UUID id, String key) {
      this.asked.add(id);
      this.sources.add(source);
      int i = (int)id.getLeastSignificantBits() - 1;
      if (i == 6) {
         return CompletableFuture.completedFuture(new StatsBook.Reply(404, null, 0L));
      } else {
         PlayerStats s = new PlayerStats(
            "Player" + i,
            i % 3 == 0 ? "§b[MVP§c+§b]" : (i % 3 == 1 ? "§a[VIP]" : ""),
            20 + i,
            new PlayerStats.BedWars(40 + i * 110, 100 + i * 100, 100L, 50L, 100L, 200 + i, 100L, i),
            new PlayerStats.SkyWars(5 + i * 9, "", 100 + i * 40, 100L, 30L, 90L)
         );
         return CompletableFuture.completedFuture(new StatsBook.Reply(200, s, 0L));
      }
   }

   private C_97147141 info(int player) {
      return this.mc.f_28396371.f_92520382.m_00890679(id(player));
   }

   private String row(int player) {
      return StatsText.plain(this.mc.f_28235293.m_27426891().m_63541474(this.info(player)));
   }

   private List<C_46155730> lines() {
      return ((GuiNewChatAccessor)this.mc.f_28235293.m_20387035()).aetheris$lines();
   }

   private List<String> saidSince() {
      List<String> all = new ArrayList<>();

      for (int i = this.lines().size() - this.said - 1; i >= 0; i--) {
         all.add(this.lines().get(i).m_15183391().m_30058393().replaceAll("§.", ""));
      }

      return all;
   }

   private void sidebar(String title, String... lines) {
      C_73166169 board = this.mc.f_26407825.m_63054104();
      if (this.sidebar != null) {
         board.m_03546530(this.sidebar);
      }

      this.sidebar = null;
      if (title != null) {
         this.sidebar = board.m_33408372("uitest_stats", C_66561723.f_36934639);
         this.sidebar.m_54775007(title);

         for (int i = 0; i < lines.length; i++) {
            board.m_82461954(lines[i], this.sidebar).m_75787907(lines.length - i);
         }

         board.m_17466462(1, this.sidebar);
      }
   }

   void build() {
      this.step(() -> {
         Servers.testHypixel = true;
         GameStats.testWeb = this::answer;
         this.stats.resetSettings();
         this.stats.forgetForTest();
         this.stats.setEnabled(true);
         new ModuleChecks(this.t).listed(12, true);

         for (int i = 0; i < 12; i++) {
            String name = this.info(i).m_15269411().getName();
            this.info(i).m_59775820(new C_69136080(i == 5 ? "§k" + name : (i % 2 == 0 ? "§c§lR §c" : "§9§lB §9") + name));
         }

         this.t.waitTicks(15);
      });
      this.step(() -> {
         this.t.check("Game Stats: nobody is asked for outside of the two games", this.asked.isEmpty(), this.asked.size() + " asked, " + this.stats.state());
         this.sidebar("§e§lBED WARS", "Map: §aUitest", "Players: §a12/16", "Starting in §a5s");
         this.t.waitTicks(20);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Game Stats: everybody with a name is asked for once",
                  this.asked.size() == this.asked.stream().distinct().count() + 1L && this.asked.contains(id(0)) && !this.asked.contains(id(5)),
                  this.asked + ", " + this.stats.state()
               );
            this.t
               .check(
                  "Game Stats: the public services, and the next one where one knows nobody",
                  this.sources.contains(StatsBook.Source.BORDIC)
                     && this.sources.stream().filter(s -> s == StatsBook.Source.ABYSS).count() == 1L
                     && !this.sources.contains(StatsBook.Source.HYPIXEL),
                  this.sources.toString()
               );
            this.t
               .check(
                  "Game Stats: level, rank, the server's row and the final kills per death",
                  this.row(0).equals("[40✫] [MVP+] R Archer0 : 1.00") && this.row(2).equals("[260✫] R Builder2 : 3.00"),
                  this.row(0) + " | " + this.row(2)
               );
            this.t.check("Game Stats: a hidden name stays as it is", !this.row(5).contains("["), this.row(5));
            this.t.check("Game Stats: a player whom nobody knows keeps the row", this.row(6).equals("R Archer6"), this.row(6));
            this.said = this.lines().size();
            KeyInjector.down(15);
            this.t.shotAfter("uitest-154-game-stats.png", 5);
         }
      );
      this.step(() -> {
         KeyInjector.up(15);
         this.sidebar("§e§lBED WARS", "Diamond II in §a5:32", "§cR§f Red: §a4", "§9B§f Blue: §a4");
         this.t.waitTicks(90);
      });
      this.step(
         () -> {
            List<String> all = this.saidSince();
            this.t
               .check(
                  "Game Stats: the strong ones are named in the chat, the strongest first",
                  all.size() == 8 && all.get(0).equals("Builder11 [1250✫] 12.00 FKDR") && all.get(7).equals("Builder2 [260✫] 3.00 FKDR"),
                  all.toString()
               );
            this.t.shotAfter("uitest-155-game-stats-chat.png", 3);
            this.said = this.lines().size();
            this.mc.f_28396371.f_92520382.m_21987675(new C_47185453(new C_69136080("Protect your bed and destroy the enemy beds.")));
            this.t.waitTicks(90);
         }
      );
      this.step(() -> {
         this.t.check("Game Stats: once in a game", this.saidSince().size() == 1, this.saidSince().toString());
         this.sidebar("§e§lSKYWARS", "Players left: §a12", "Kills: §a0");
         this.t.waitTicks(10);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Game Stats: SkyWars has its own level and ratio",
                  this.row(0).equals("[5✯] [MVP+] R Archer0 : 1.00") && this.row(2).equals("[23✯] R Builder2 : 1.80"),
                  this.row(0) + " | " + this.row(2)
               );
            int n = this.asked.size();
            this.stats.skyWarsFormat.set("%NAME% &7%WINS%");
            this.t.check("Game Stats: an own format", this.row(0).equals("Archer0 30"), this.row(0));
            this.stats.tab.set(false);
            this.t.check("Game Stats: off in the tab list", this.row(0).equals("R Archer0"), this.row(0));
            this.t.check("Game Stats: what is known is not asked for again", this.asked.size() == n && n <= 14, n + " to " + this.asked.size());
            this.stats.resetSettings();
            this.stats.setEnabled(true);
            this.t.core.modules.client.hypixelKey.set("0123-made-up");
            this.stats.from.set(GameStats.From.KEY);
            this.sources.clear();
            this.stats.forgetForTest();
            this.t.waitTicks(15);
         }
      );
      this.step(
         () -> {
            this.t
               .check(
                  "Game Stats: with the own key only Hypixel is asked",
                  !this.sources.isEmpty() && this.sources.stream().allMatch(s -> s == StatsBook.Source.HYPIXEL),
                  this.sources.toString()
               );
            this.stats.setEnabled(false);
            this.stats.resetSettings();
            this.sidebar(null);
            new ModuleChecks(this.t).listed(12, false);
            GameStats.testWeb = null;
            this.stats.forgetForTest();
            Servers.testHypixel = false;
            AetherisScreen m = new AetherisScreen(null);
            this.mc.m_52715402(m);
            m.openModule(this.stats);
            this.t.waitMillis(400L);
         }
      );
      this.step(() -> {
         this.t.shotAfter("uitest-156-game-stats-settings.png", 3);
         this.t.waitTicks(5);
      });
      this.step(() -> {
         this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.CLIENT));
         this.t.waitMillis(400L);
      });
      this.step(() -> {
         this.t.menu().scrollToEnd();
         this.t.waitTicks(5);
      });
      this.step(() -> {
         this.t.shotAfter("uitest-157-hypixel-key.png", 3);
         this.t.waitTicks(5);
      });
      this.step(() -> {
         this.t.core.modules.client.hypixelKey.reset();
         this.mc.m_52715402(null);
         this.t.waitTicks(3);
      });
   }
}
