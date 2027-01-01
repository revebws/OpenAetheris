package dev.aetheris.mc189.features;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.core.setting.TextSetting;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.stats.Game;
import dev.aetheris.stats.PlayerStats;
import dev.aetheris.stats.StatsBook;
import dev.aetheris.stats.StatsText;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_25287165;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;

public final class GameStats extends Module {
   private static final String BED_WARS = "Bed Wars";
   private static final String SKYWARS = "SkyWars";
   private static final String CHAT = "Chat";
   public final EnumSetting<GameStats.From> from = this.add(new EnumSetting<>("from", "Stats from", GameStats.From.PUBLIC))
      .describe(
         "Public services (api.bordic.xyz, api.abyssoverlay.com) are asked by player ID and need no key. A key of your own goes to Hypixel only; enter it in Settings > General."
      );
   public final BooleanSetting tab = this.add(new BooleanSetting("tab", "In the tab list", true));
   public final BooleanSetting ranks = this.add(new BooleanSetting("ranks", "Show ranks", true))
      .visibleWhen(this.tab::get)
      .describe("Where the server does not show them itself.");
   public final BooleanSetting lobbies = this.add(new BooleanSetting("lobbies", "In lobbies too", true))
      .visibleWhen(this.tab::get)
      .describe("Off asks only for the players of the game you are in.");
   public final BooleanSetting bedWars = this.add(new BooleanSetting("bedWars", "Stats in Bed Wars", true)).section("Bed Wars");
   public final EnumSetting<GameStats.BedWarsValue> bedWarsValue = this.add(new EnumSetting<>("bedWarsValue", "After the name", GameStats.BedWarsValue.FKDR))
      .section("Bed Wars")
      .describe("FKDR: final kills per final death. WLR: wins per loss. KDR: kills per death.");
   public final TextSetting bedWarsFormat = this.add(new TextSetting("bedWarsFormat", "Own format", "", 120))
      .section("Bed Wars")
      .describe("Empty for the usual one. %STAR% %RANK% %NAME% %ROW% %FKDR% %KDR% %WLR% %WINS% %KILLS% %STREAK% %LEVEL%, and & with a color code.");
   public final BooleanSetting skyWars = this.add(new BooleanSetting("skyWars", "Stats in SkyWars", true)).section("SkyWars");
   public final EnumSetting<GameStats.SkyWarsValue> skyWarsValue = this.add(new EnumSetting<>("skyWarsValue", "After the name", GameStats.SkyWarsValue.KDR))
      .section("SkyWars")
      .describe("KDR: kills per death. WLR: wins per loss.");
   public final TextSetting skyWarsFormat = this.add(new TextSetting("skyWarsFormat", "Own format", "", 120))
      .section("SkyWars")
      .describe("Empty for the usual one. %STAR% %RANK% %NAME% %ROW% %KDR% %WLR% %WINS% %KILLS% %LEVEL%, and & with a color code.");
   public final BooleanSetting chat = this.add(new BooleanSetting("chat", "Strong players in the chat", true))
      .section("Chat")
      .describe("When a game begins, names the players who reach one of these. Only you see it.");
   public final SliderSetting stars = this.add(limit("stars", "Bed Wars level", 200.0, 1000.0, 25.0));
   public final SliderSetting fkdr = this.add(limit("fkdr", "Bed Wars FKDR", 2.5, 20.0, 0.5));
   public final SliderSetting level = this.add(limit("level", "SkyWars level", 50.0, 300.0, 5.0));
   public final SliderSetting kdr = this.add(limit("kdr", "SkyWars KDR", 2.5, 20.0, 0.5));
   public final BooleanSetting nicks = this.add(new BooleanSetting("nicks", "Players with a nick", true)).section("Chat").visibleWhen(this.chat::get);
   private static final int EVERY = 5;
   private static final int MOST = 160;
   private static final int NAMES_TICKS = 60;
   private static final int LATEST_TICKS = 260;
   private static final int LINES = 12;
   private StatsBook book;
   public static StatsBook.Web testWeb;
   private final Map<UUID, GameStats.Row> rows = new HashMap<>();
   private WeakReference<C_34399650> world = new WeakReference<>(null);
   private Game game;
   private Game.Stage stage = Game.Stage.LOBBY;
   private int ticks;
   private int settings;
   private int playing = -1;
   private boolean named;
   private boolean keySaid;
   private boolean keyMissing;
   private StatsWeb web;

   private static SliderSetting limit(String id, String name, double value, double most, double step) {
      return new SliderSetting(id, name, value, 0.0, most, step)
         .section("Chat")
         .valueText(v -> v <= 0.0 ? "Off" : "from " + (v == Math.rint(v) ? Long.toString(Math.round(v)) : Double.toString(v)));
   }

   public GameStats() {
      super("gamestats", "Game Stats", "Levels and ratios of the players in Bed Wars and SkyWars.", Category.GAMEPLAY, false);

      for (SliderSetting s : List.of(this.stars, this.fkdr, this.level, this.kdr)) {
         s.visibleWhen(this.chat::get);
      }

      for (Setting<?> s : this.getSettings()) {
         s.observe(() -> this.settings++);
      }
   }

   public void tick(Minecraft mc) {
      if (this.isEnabled() && mc.f_26407825 != null && mc.f_28396371 != null && !Replay.active() && Servers.onHypixel(mc)) {
         if (this.world.get() != mc.f_26407825) {
            this.world = new WeakReference<>(mc.f_26407825);
            this.leave();
            this.named = false;
            if (this.book != null) {
               this.book.nextRound();
            }
         }

         long now = System.nanoTime() / 1000000L;
         if (this.ticks++ % 5 == 0) {
            this.look(mc, now);
         }

         if (this.book != null) {
            this.book.tick(now);
            if ((this.book.keyRefused() || this.keyMissing) && !this.keySaid) {
               this.keySaid = true;
               say(
                  mc,
                  this.keyMissing
                     ? "§7Game Stats needs your Hypixel API key. Enter it in Settings > General."
                     : "§7Hypixel does not know your API key. Enter another one in Settings > General."
               );
            }
         }

         if (this.playing >= 0) {
            this.playing++;
            if (this.playing >= 60 && (this.playing >= 260 || !this.waiting(mc))) {
               this.playing = -1;
               this.name(mc);
            }
         }
      } else {
         if (this.game != null || this.book != null && !this.rows.isEmpty()) {
            this.leave();
         }
      }
   }

   private void leave() {
      this.game = null;
      this.stage = Game.Stage.LOBBY;
      this.playing = -1;
      this.rows.clear();
      if (this.book != null) {
         this.book.stop();
      }
   }

   public void onChat(String line) {
      if (this.isEnabled() && this.game != null && this.game.begins(StatsText.plain(line))) {
         this.began();
      }
   }

   private void began() {
      if (!this.named) {
         this.named = true;
         this.playing = 0;
      }
   }

   private void look(Minecraft mc, long now) {
      C_30593188 sidebar = mc.f_26407825.m_63054104().m_63794212(1);
      Game is = sidebar == null ? null : Game.of(sidebar.m_42112106());
      if (is != null && (is == Game.BED_WARS ? this.bedWars : this.skyWars).get()) {
         this.game = is;
         Game.Stage at = is.stage(lines(sidebar));
         if (at == Game.Stage.PLAYING && this.stage == Game.Stage.WAITING) {
            this.began();
         }

         this.stage = at;
         boolean needed = this.stage == Game.Stage.LOBBY && this.playing < 0 ? this.tab.get() && this.lobbies.get() : this.tab.get() || this.chat.get();
         if (needed) {
            if (this.book == null) {
               this.book = new StatsBook((source, id, keyx) -> ((StatsBook.Web)(testWeb != null ? testWeb : this.web())).ask(source, id, keyx));
            }

            String key = AetherisCore.get().modules.client.hypixelKey.get().trim();
            boolean open = this.from.get() != GameStats.From.KEY;
            if (this.from.get() == GameStats.From.PUBLIC) {
               key = "";
            }

            this.book.sources(key, open);
            this.keyMissing = !open && key.isEmpty();
            this.keySaid = this.keySaid & (this.book.keyRefused() || this.keyMissing);

            for (C_97147141 info : listed(mc)) {
               if (account(info)) {
                  this.book.want(info.m_15269411().getId(), now);
               }
            }
         }
      } else {
         if (this.game != null) {
            this.leave();
         }
      }
   }

   private StatsWeb web() {
      return this.web == null ? (this.web = new StatsWeb()) : this.web;
   }

   private static List<String> lines(C_30593188 sidebar) {
      List<String> lines = new ArrayList<>();

      for (C_25287165 s : sidebar.m_41012787().m_58722273(sidebar)) {
         if (s.m_94164059() != null && lines.size() < 32) {
            lines.add(C_97595263.m_12027240(sidebar.m_41012787().m_42132668(s.m_94164059()), s.m_94164059()));
         }
      }

      return lines;
   }

   private static List<C_97147141> listed(Minecraft mc) {
      Collection<C_97147141> all = mc.f_28396371.f_92520382.m_14477822();
      List<C_97147141> some = new ArrayList<>(Math.min(160, all.size()));

      for (C_97147141 info : all) {
         if (some.size() == 160) {
            break;
         }

         if (isName(info.m_15269411().getName()) && info.m_15269411().getId() != null && !StatsText.hidden(row(info))) {
            some.add(info);
         }
      }

      return some;
   }

   private static String row(C_97147141 info) {
      return info.m_93267006() != null ? info.m_93267006().m_42269114() : C_97595263.m_12027240(info.m_04726704(), info.m_15269411().getName());
   }

   private static boolean isName(String name) {
      return name != null && name.matches("[A-Za-z0-9_]{1,16}");
   }

   private static boolean account(C_97147141 info) {
      return info.m_15269411().getId().version() == 4;
   }

   private PlayerStats stats(C_97147141 info) {
      return account(info) ? this.book.of(info.m_15269411().getId()) : (info.m_15269411().getId().version() == 1 ? PlayerStats.NICK : null);
   }

   public String inTab(C_97147141 info, String row) {
      if (this.game != null && this.book != null && row != null && this.isEnabled() && this.tab.get() && (this.stage != Game.Stage.LOBBY || this.lobbies.get())
         )
       {
         UUID id = info.m_15269411().getId();
         PlayerStats stats = id == null ? null : this.stats(info);
         if (stats == null) {
            return row;
         } else {
            GameStats.Row r = this.rows.computeIfAbsent(id, i -> new GameStats.Row());
            if (r.stats != stats || r.settings != this.settings || r.game != this.game || !row.equals(r.from)) {
               r.stats = stats;
               r.settings = this.settings;
               r.game = this.game;
               r.from = row;
               boolean bed = this.game == Game.BED_WARS;
               String name = info.m_15269411().getName();
               r.text = isName(name) && !StatsText.hidden(row)
                  ? StatsText.row(
                     stats,
                     this.game,
                     row,
                     name,
                     this.ranks.get(),
                     bed ? this.bedWarsValue.get().value : this.skyWarsValue.get().value,
                     (bed ? this.bedWarsFormat : this.skyWarsFormat).get()
                  )
                  : row;
            }

            return r.text;
         }
      } else {
         return row;
      }
   }

   private boolean waiting(Minecraft mc) {
      if (this.book != null) {
         for (C_97147141 info : listed(mc)) {
            if (account(info) && this.book.busy(info.m_15269411().getId())) {
               return true;
            }
         }
      }

      return false;
   }

   private void name(Minecraft mc) {
      if (this.chat.get() && this.game != null && this.book != null) {
         Game g = this.game;
         List<C_97147141> strong = new ArrayList<>();

         for (C_97147141 info : listed(mc)) {
            PlayerStats s = this.stats(info);
            if (s != null && !info.m_15269411().getId().equals(mc.f_28396371.m_90846921()) && (s.isNick() ? this.nicks.get() : this.reaches(s, g))) {
               strong.add(info);
            }
         }

         strong.sort(Comparator.comparingDouble(i -> -strength(this.stats(i), g)));

         for (int i = 0; i < Math.min(12, strong.size()); i++) {
            C_97147141 infox = strong.get(i);
            PlayerStats s = this.stats(infox);
            String name = StatsText.colorBefore(row(infox), infox.m_15269411().getName()) + infox.m_15269411().getName();
            say(
               mc,
               s.isNick()
                  ? name + " §7has a nick"
                  : name
                     + " "
                     + StatsText.level(s, g)
                     + " "
                     + StatsText.value(s, g, g == Game.BED_WARS ? StatsText.Value.FKDR : StatsText.Value.KDR)
                     + (g == Game.BED_WARS ? " §7FKDR" : " §7KDR")
            );
         }

         if (strong.size() > 12) {
            say(mc, "§7and " + (strong.size() - 12) + " more");
         }
      }
   }

   private boolean reaches(PlayerStats s, Game g) {
      return g == Game.BED_WARS
         ? over(this.stars, s.bedWars().stars()) || over(this.fkdr, StatsText.fkdr(s))
         : over(this.level, s.skyWars().level()) || over(this.kdr, StatsText.kdr(s, g));
   }

   private static boolean over(SliderSetting limit, double v) {
      return limit.get() > 0.0 && v >= limit.get();
   }

   private static double strength(PlayerStats s, Game g) {
      double v = s.isNick() ? Double.NaN : (g == Game.BED_WARS ? StatsText.fkdr(s) : StatsText.kdr(s, g));
      return Double.isNaN(v) ? 0.0 : v;
   }

   private static void say(Minecraft mc, String text) {
      mc.f_28235293.m_20387035().m_01836522(new C_69136080(text));
   }

   public boolean settled(Minecraft mc) {
      return this.game != null && this.book != null && !this.waiting(mc);
   }

   public String state() {
      return this.game + ", " + this.stage + ", began " + this.playing;
   }

   public void forgetForTest() {
      this.leave();
      this.book = null;
      this.named = false;
      this.ticks = 0;
   }

   public static enum BedWarsValue {
      FKDR(StatsText.Value.FKDR),
      WLR(StatsText.Value.WLR),
      WINS(StatsText.Value.WINS),
      FINAL_KILLS(StatsText.Value.KILLS),
      STREAK(StatsText.Value.STREAK),
      KDR(StatsText.Value.KDR),
      LEVEL(StatsText.Value.LEVEL);

      final StatsText.Value value;

      private BedWarsValue(StatsText.Value value) {
         this.value = value;
      }

      @Override
      public String toString() {
         return this == FINAL_KILLS ? "Final kills" : this.value.toString();
      }
   }

   public static enum From {
      PUBLIC("Public services"),
      KEY("My API key"),
      BOTH("My API key, then public");

      private final String label;

      private From(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static final class Row {
      String from;
      PlayerStats stats;
      int settings;
      Game game;
      String text;
   }

   public static enum SkyWarsValue {
      KDR(StatsText.Value.KDR),
      WLR(StatsText.Value.WLR),
      WINS(StatsText.Value.WINS),
      KILLS(StatsText.Value.KILLS),
      LEVEL(StatsText.Value.LEVEL);

      final StatsText.Value value;

      private SkyWarsValue(StatsText.Value value) {
         this.value = value;
      }

      @Override
      public String toString() {
         return this.value.toString();
      }
   }
}
