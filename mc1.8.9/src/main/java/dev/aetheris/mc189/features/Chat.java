package dev.aetheris.mc189.features;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.core.setting.TextSetting;
import dev.aetheris.mc189.input.ModuleKeys;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplayClock;
import dev.aetheris.module.RepeatCount;
import dev.aetheris.replay.Recording;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_50927867;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_65593626;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_40996800.C_42934102;

public final class Chat extends Module implements C_65593626 {
   private static final long SLIDE_NANOS = 180000000L;
   private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
   static final int HISTORY = 16384;
   public final BooleanSetting unlimited = this.add(new BooleanSetting("unlimited", "Long history", true))
      .describe("Scroll back through the last 16,384 lines. Vanilla keeps the last 100.");
   public final BooleanSetting stack = this.add(new BooleanSetting("stack", "Stack repeated messages", false))
      .describe("A message that repeats the one before it replaces it with a count, like (x3).");
   public final EnumSetting<RepeatCount> countStyle = this.add(new EnumSetting<>("countStyle", "Count", RepeatCount.ROUND_X))
      .describe("How the count looks behind the message.")
      .visibleWhen(this.stack::get);
   public final BooleanSetting timestamps = this.add(new BooleanSetting("timestamps", "Timestamps", false)).describe("Show the time each message arrived.");
   public final BooleanSetting faces = this.add(new BooleanSetting("faces", "Faces", false))
      .describe("Shows the face of whoever wrote a message in front of it.");
   public final BooleanSetting background = this.add(new BooleanSetting("background", "Background", true));
   public final BooleanSetting shadow = this.add(new BooleanSetting("shadow", "Text shadow", true));
   public final KeySetting peek = this.add(new KeySetting("peek", "Peek key", 0))
      .describe("Hold it to see the whole chat while you keep moving. The wheel scrolls it, with Shift line by line.");
   public final BooleanSetting peekToggle = this.add(new BooleanSetting("peekToggle", "Press to peek", false))
      .describe("One press shows the chat, the next one hides it. Off: hold the key.")
      .visibleWhen(() -> this.peek.get() != 0);
   public final BooleanSetting copy = this.add(new BooleanSetting("copy", "Copy with right click", true))
      .describe("A right click on a message in the open chat copies it.");
   public final BooleanSetting keep = this.add(new BooleanSetting("keep", "Keep between servers", false))
      .describe("Messages stay when you leave a server or world. Vanilla clears them on the title screen.");
   public final BooleanSetting smooth = this.add(new BooleanSetting("smooth", "Smooth movement", false))
      .describe("New lines slide in, and the open chat glides when you scroll it.");
   public final BooleanSetting highlight = this.add(new BooleanSetting("highlight", "Highlight your name", false))
      .describe("Marks messages from others that contain your name.");
   public final ColorSetting highlightColor = this.add(new ColorSetting("highlightColor", "Highlight color", -2140373505, true))
      .fixed()
      .visibleWhen(this.highlight::get);
   public final BooleanSetting highlightSound = this.add(new BooleanSetting("highlightSound", "Sound when you are named", false))
      .describe("Only for messages players write, not for the game's own lines.")
      .visibleWhen(this.highlight::get);
   private static final String TABS = "Tabs";
   private static final String HYPIXEL = "Hide on Hypixel";
   private static final int MAX_FILTERS = 50;
   private static final int MAX_FILTER = 64;
   public final BooleanSetting tabs = this.add(new BooleanSetting("tabs", "Chat tabs", false))
      .describe(
         "Buttons in the open chat: everything, players, party, guild or private messages. Ctrl+Tab goes to the next one. A closed chat shows everything."
      )
      .section("Tabs")
      .observe(this::sorted);
   private final BooleanSetting[] presets = new BooleanSetting[]{
      this.preset("hideLobby", "Lobby joins", "Players with a rank entering the lobby."),
      this.preset("hideFriends", "Friends online and offline", "Friend > ... joined. and left."),
      this.preset("hideGuild", "Guild members online and offline", "Guild > ... joined. and left. Guild chat stays."),
      this.preset("hideParty", "Party joins and leaves", "Invites, kicks and party chat stay."),
      this.preset("hideGifts", "Rank gifts", "Somebody gifting a rank to another player."),
      this.preset("hideRewards", "Unclaimed rewards", "The reminder in every lobby."),
      this.preset("hideWatchdog", "Watchdog announcement", "The number of bans in the last 7 days."),
      this.preset("hideDividers", "Divider lines", "Lines of dashes only, and empty lines.")
   };
   private final List<TextSetting> filters = new ArrayList<>();
   private int rules;
   private int laidOut;
   private int shownName;
   private int filteringFor = -1;
   private boolean filtering;
   private int font;
   private float slideLines;
   private long slideStart;
   private boolean peeking;
   private boolean peekPressed;

   private BooleanSetting preset(String id, String name, String description) {
      return this.add(new BooleanSetting(id, name, false)).describe(description).section("Hide on Hypixel").observe(this::sorted);
   }

   public Chat() {
      super("chat", "Chat", "Longer history, search with Ctrl+F, tabs, filters, copying and highlights.", Category.VISUAL, true);
   }

   public void pressed(int code) {
      this.peekPressed = this.peekPressed ^ (this.isEnabled() && code == this.peek.get());
   }

   public void frame(Minecraft mc) {
      boolean ready = this.isEnabled()
         && this.peek.get() != 0
         && mc.f_70816363 == null
         && mc.f_26407825 != null
         && !mc.f_58088711.f_06955029
         && mc.f_58088711.f_29432737 != C_42934102.f_03841634
         && Replay.recording() == null;
      boolean now = ready && (this.peekToggle.get() ? this.peeking != this.peekPressed : ModuleKeys.down(this.peek.get()));
      this.peekPressed = false;
      if (this.peeking && !now && !(mc.f_70816363 instanceof C_63704535)) {
         mc.f_28235293.m_20387035().m_72776213();
      }

      this.peeking = now;
   }

   public boolean peeking() {
      return this.peeking;
   }

   public boolean takesWheel() {
      return this.peeking && !Features.ZOOM.takesWheel();
   }

   public boolean scrolled(int direction) {
      if (this.takesWheel() && direction != 0) {
         int lines = C_85740840.m_31868779() ? 1 : 7;
         Minecraft.m_20213497().f_28235293.m_20387035().m_43105399(direction > 0 ? lines : -lines);
         return true;
      } else {
         return false;
      }
   }

   public static boolean online(String name) {
      C_88014908 net = Minecraft.m_20213497().m_55181026();
      return net != null && net.m_86503790(name) != null;
   }

   public static String playerName() {
      Recording rec = Replay.recording();
      return rec != null ? rec.player : Minecraft.m_20213497().m_69521290().m_46001946();
   }

   public List<TextSetting> filters() {
      return this.filters;
   }

   public TextSetting addFilter(String text) {
      if (this.filters.size() >= 50) {
         return null;
      } else {
         TextSetting f = this.filter(text);
         this.filters.add(f);
         this.filtersChanged();
         return f;
      }
   }

   private TextSetting filter(String text) {
      TextSetting f = new TextSetting("filter", "Filter", "", 64);
      f.set(text);
      f.setChangeListener(this::filtersChanged);
      return f;
   }

   public void removeFilter(TextSetting f) {
      if (this.filters.remove(f)) {
         this.filtersChanged();
      }
   }

   private void filtersChanged() {
      this.sorted();
      this.changed();
   }

   private void sorted() {
      this.rules++;
   }

   @Override
   protected void onEnable() {
      this.sorted();
   }

   @Override
   protected void onDisable() {
      this.sorted();
   }

   public void tick(Minecraft mc) {
      if (mc.f_28235293 != null) {
         ChatView view = (ChatView)mc.f_28235293.m_20387035();
         int name = Features.NICK_HIDER.state();
         if (this.laidOut == this.rules && this.shownName == name) {
            view.aetheris$layOutMore();
         } else {
            this.laidOut = this.rules;
            this.shownName = name;
            view.aetheris$relayout();
         }
      }
   }

   @Override
   public void m_94505059(C_52500310 resources) {
      this.font++;
   }

   public int font() {
      return this.font;
   }

   int rules() {
      return this.rules;
   }

   public boolean filtering() {
      if (this.filteringFor != this.rules) {
         this.filteringFor = this.rules;
         this.filtering = false;

         for (BooleanSetting p : this.presets) {
            this.filtering = this.filtering | p.get();
         }

         for (TextSetting f : this.filters) {
            this.filtering = this.filtering | !f.get().trim().isEmpty();
         }
      }

      return this.filtering && this.isEnabled();
   }

   public boolean tabbed() {
      return this.isEnabled() && this.tabs.get();
   }

   public boolean sorts() {
      return this.tabbed() || this.filtering();
   }

   public boolean hides(ChatEntry entry) {
      return this.filtering() && entry.hidden(this, playerName(), Chat::online);
   }

   boolean hides(String text, boolean hypixel, String player) {
      String lower = text.toLowerCase(Locale.ROOT);
      if (!player.isEmpty() && ChatSorter.hasWord(lower, player.toLowerCase(Locale.ROOT), 0)) {
         return false;
      } else {
         if (hypixel) {
            for (int i = 0; i < this.presets.length; i++) {
               if (this.presets[i].get() && ChatSorter.Preset.values()[i].matches(text)) {
                  return true;
               }
            }
         }

         for (TextSetting f : this.filters) {
            String word = f.get().trim().toLowerCase(Locale.ROOT);
            if (!word.isEmpty() && ChatSorter.hasWord(lower, word, 0)) {
               return true;
            }
         }

         return false;
      }
   }

   public BooleanSetting preset(ChatSorter.Preset p) {
      return this.presets[p.ordinal()];
   }

   @Override
   public void save(JsonObject out) {
      super.save(out);
      JsonArray list = new JsonArray();

      for (TextSetting f : this.filters) {
         list.add(f.toJson());
      }

      out.add("filters", list);
   }

   @Override
   public void load(JsonObject in) {
      super.load(in);
      this.read(in);
      this.sorted();
   }

   @Override
   public void apply(JsonObject in) {
      super.apply(in);
      if (this.read(in)) {
         this.filtersChanged();
      }
   }

   private boolean read(JsonObject in) {
      JsonElement list = in.get("filters");
      if (list != null && list.isJsonArray()) {
         this.filters.clear();

         for (JsonElement e : list.getAsJsonArray()) {
            if (this.filters.size() < 50 && e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
               this.filters.add(this.filter(e.getAsString()));
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void resetSettings() {
      super.resetSettings();
      if (!this.filters.isEmpty()) {
         this.filters.clear();
         this.filtersChanged();
      }
   }

   public boolean keeps() {
      return this.isEnabled() && this.keep.get();
   }

   public boolean moves() {
      return this.isEnabled() && this.smooth.get();
   }

   public void arrived(int lines) {
      if (this.moves()) {
         long now = System.nanoTime();
         this.slideLines = Math.min(6.0F, this.slide(now) + lines);
         this.slideStart = now;
      }
   }

   public float slide() {
      return this.slideLines == 0.0F ? 0.0F : this.slide(System.nanoTime());
   }

   private float slide(long now) {
      float t = (float)(now - this.slideStart) / 1.8E8F;
      if (!(t >= 1.0F) && this.slideLines != 0.0F) {
         return this.slideLines * (1.0F - t) * (1.0F - t) * (1.0F - t);
      } else {
         this.slideLines = 0.0F;
         return 0.0F;
      }
   }

   public boolean highlights() {
      return this.isEnabled() && this.highlight.get();
   }

   public int highlight(int vanilla) {
      int c = this.highlightColor.get();
      int alpha = Math.min(255, Math.round((c >>> 24) * (vanilla >>> 24) / 127.0F));
      return alpha << 24 | c & 16777215;
   }

   public static Chat.Named named(String message, String name) {
      if (name != null && !name.isEmpty()) {
         String text = C_49122968.m_43649046(message).toLowerCase(Locale.ROOT);
         int writer = ChatSorter.writerEnd(text);
         return !ChatSorter.hasWord(text, name.toLowerCase(Locale.ROOT), Math.max(0, writer))
            ? Chat.Named.NO
            : (writer > 0 ? Chat.Named.PLAYER : Chat.Named.GAME);
      } else {
         return Chat.Named.NO;
      }
   }

   public int history(int vanilla) {
      return this.isEnabled() && this.unlimited.get() ? 16384 : vanilla;
   }

   public boolean stacking() {
      return this.isEnabled() && this.stack.get();
   }

   public boolean background() {
      return !this.isEnabled() || this.background.get();
   }

   public boolean shadow() {
      return !this.isEnabled() || this.shadow.get();
   }

   public ChatFace face(C_95231345 message) {
      Minecraft mc = Minecraft.m_20213497();
      C_88014908 net = this.isEnabled() && this.faces.get() ? mc.m_55181026() : null;
      String name = net == null ? null : ChatSorter.writer(ChatEntry.plain(message));
      C_97147141 writer = name != null && !name.isEmpty() ? net.m_86503790(name) : null;
      return writer == null ? null : new ChatFace(writer, this.time(), mc.f_21497584.m_11668766(' '));
   }

   private String time() {
      return this.isEnabled() && this.timestamps.get() && !Replay.oldMessage()
         ? "[" + Instant.ofEpochMilli(ReplayClock.millis()).atZone(ZoneId.systemDefault()).format(TIME) + "] "
         : "";
   }

   public C_95231345 decorate(C_95231345 message, int count, ChatFace face) {
      String time = face == null ? this.time() : face.before();
      if (time.isEmpty() && count <= 1 && face == null) {
         return message;
      } else {
         C_50927867 gray = new C_50927867().m_28212849(C_49122968.f_63112394);
         C_95231345 line = new C_69136080("");
         if (!time.isEmpty()) {
            line.m_17670681(new C_69136080(time).m_37197707(gray));
         }

         if (face != null) {
            line.m_17670681(new C_69136080(face.gap()));
         }

         line.m_17670681(message);
         if (count > 1) {
            line.m_17670681(new C_69136080(" " + this.countStyle.get().of(count)).m_37197707(gray.m_59589448()));
         }

         return line;
      }
   }

   public static enum Named {
      NO,
      GAME,
      PLAYER;
   }
}
