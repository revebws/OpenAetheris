package dev.aetheris.mc189.gui;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.SettingsGroup;
import dev.aetheris.core.StoredFile;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudFaults;
import dev.aetheris.hud.HudModule;
import dev.aetheris.hud.SharedLook;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.OwnSounds;
import dev.aetheris.mc189.features.VoidSound;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.hud.HudRenderer;
import dev.aetheris.mc189.hud.McHudCanvas;
import dev.aetheris.mc189.hud.Overlay;
import dev.aetheris.mc189.input.LoneKey;
import dev.aetheris.mc189.input.MenuKey;
import dev.aetheris.mc189.input.ModuleKeys;
import dev.aetheris.mc189.modules.PvpModules;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.StartRequest;
import dev.aetheris.ui.SearchTerms;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.input.Keyboard;

public final class AetherisScreen extends ScaledScreen {
   private static final String[] TAB_LABELS = new String[]{"Modules", "Settings", "Profiles", "Recordings"};
   private static final int TAB_W = 100;
   private static final int HEADER = 56;
   private static final int GAP = 8;
   private static final long OPEN_NS = 240000000L;
   private static final long EXIT_NS = 150000000L;
   private static final long PAGE_NS = 220000000L;
   private static final long KEEP_NS = 180000000000L;
   public static boolean remembers = true;
   private static AetherisScreen.Left left;
   private static AetherisScreen exiting;
   private static long exitStart;
   private final C_85740840 parent;
   private final AetherisCore core = AetherisClient.core();
   private final Paint paint = Paint.get();
   private final Widgets.Ctx ctx = new Widgets.Ctx();
   private final List<AetherisScreen.Nav> moduleNav = new ArrayList<>();
   private final List<AetherisScreen.Nav> settingsNav = new ArrayList<>();
   private final List<AetherisScreen.Nav> profilesNav = new ArrayList<>();
   private final List<AetherisScreen.Nav> recordingsNav = new ArrayList<>();
   private int recordingsIndex;
   private AetherisScreen.Tab tab = AetherisScreen.Tab.MODULES;
   private int moduleIndex;
   private int settingsIndex;
   private Module openModule;
   private List<Widgets.Widget> rows = new ArrayList<>();
   private final ProfilesPage profilesPage = new ProfilesPage(this.core, this::rebuildKeepScroll, this::reveal);
   private final QuickCommandsPage quickCommandsPage = new QuickCommandsPage(Features.QUICK_COMMANDS, this::rebuildKeepScroll, this::reveal);
   private final ChatFiltersPage chatFiltersPage = new ChatFiltersPage(Features.CHAT, this::rebuildKeepScroll, this::reveal);
   private final RecordingsPage recordingsPage = new RecordingsPage(this, this::rebuildKeepScroll);
   private final ScreenshotsPage screenshotsPage = new ScreenshotsPage(this.core, this::screenshotsChanged, () -> this.cw);
   private float damageShown;
   private float scroll;
   private float scrollTarget;
   private float savedScroll;
   private float toScroll = -1.0F;
   private Widgets.Widget active;
   private Widgets.Widget focus;
   private String query = "";
   private final TextBox search = new TextBox(42, cx -> cx >= 32 && cx < 127);
   private boolean searching;
   private final LoneKey loneKey = new LoneKey();
   private final KeyRepeat repeat = new KeyRepeat();
   private final MenuHud hud = new MenuHud(this.core, this::openModule);
   private Widgets.Popover popover;
   private Widgets.Dropdown popoverOwner;
   private long lastNanos = System.nanoTime();
   private long opened = System.nanoTime();
   private long pageStart = System.nanoTime();
   private int pageDir = 1;
   private float tabPos = -1.0F;
   private float railPos = -1.0F;
   private float closeHover;
   private float editorHover;
   private float backHover;
   private float previewsHover;
   private float searchFocus;
   private float scrollbar;
   private long lastScroll;
   private float exitT;
   private int px;
   private int py;
   private int pw;
   private int ph;
   private int railW;
   private int cx;
   private int cw;
   private int top;
   private int cy;
   private int ch;

   public AetherisScreen(C_85740840 parent) {
      this(parent, AetherisScreen.Page.MODULES);
   }

   public AetherisScreen(C_85740840 parent, AetherisScreen.Page page) {
      this.parent = parent;
      Widgets.Key.conflicts = ModuleKeys::conflicts;
      this.moduleNav.add(new AetherisScreen.Nav("All", Icons.forCategory(null), null, AetherisScreen.Page.MODULES));

      for (Category c : Category.values()) {
         if (!this.core.modules.inCategory(c).isEmpty()) {
            this.moduleNav.add(new AetherisScreen.Nav(c.getLabel(), Icons.forCategory(c), c, AetherisScreen.Page.MODULES));
         }
      }

      this.settingsNav.add(new AetherisScreen.Nav("General", "settings-2", null, AetherisScreen.Page.CLIENT));
      this.settingsNav.add(new AetherisScreen.Nav("HUD look", "palette", null, AetherisScreen.Page.HUD_LOOK));
      this.settingsNav.add(new AetherisScreen.Nav("Performance", "gauge", null, AetherisScreen.Page.PERFORMANCE));
      this.settingsNav.add(new AetherisScreen.Nav("Controls", "keyboard", null, AetherisScreen.Page.CONTROLS));
      this.settingsNav.add(new AetherisScreen.Nav("Screenshots", "images", null, AetherisScreen.Page.SCREENSHOTS));
      this.profilesNav.add(new AetherisScreen.Nav("Profiles", "folder", null, AetherisScreen.Page.PROFILES));
      this.recordingsNav.add(new AetherisScreen.Nav("Library", "film", null, AetherisScreen.Page.RECORDINGS));
      this.recordingsNav.add(new AetherisScreen.Nav("Recording", "circle-dot", null, AetherisScreen.Page.CAPTURE));
      this.recordingsNav.add(new AetherisScreen.Nav("Export", "video", null, AetherisScreen.Page.EXPORT));
      if (page == AetherisScreen.Page.PROFILES) {
         this.tab = AetherisScreen.Tab.PROFILES;
      } else if (page != AetherisScreen.Page.RECORDINGS && page != AetherisScreen.Page.CAPTURE && page != AetherisScreen.Page.EXPORT) {
         if (page != AetherisScreen.Page.MODULES) {
            this.tab = AetherisScreen.Tab.SETTINGS;

            for (int i = 0; i < this.settingsNav.size(); i++) {
               if (this.settingsNav.get(i).page == page) {
                  this.settingsIndex = i;
               }
            }
         }
      } else {
         this.tab = AetherisScreen.Tab.RECORDINGS;

         for (int ix = 0; ix < this.recordingsNav.size(); ix++) {
            if (this.recordingsNav.get(ix).page == page) {
               this.recordingsIndex = ix;
            }
         }
      }

      this.rebuild();
      this.searching = this.searchable();
   }

   public static AetherisScreen reopen(C_85740840 parent) {
      AetherisScreen menu = new AetherisScreen(parent);
      if (remembers && left != null && System.nanoTime() - left.at < 180000000000L) {
         menu.back(left);
      }

      return menu;
   }

   private void back(AetherisScreen.Left l) {
      this.tab = l.tab;
      this.moduleIndex = l.module;
      this.settingsIndex = l.settings;
      this.openModule = l.open;
      this.setQuery(l.query);
      this.search.edit.selectAll();
      this.rebuild();
      this.searching = this.searchable();
      this.toScroll = l.scroll;
      this.savedScroll = l.behind;
   }

   private List<AetherisScreen.Nav> nav() {
      return this.tab == AetherisScreen.Tab.MODULES
         ? this.moduleNav
         : (this.tab == AetherisScreen.Tab.SETTINGS ? this.settingsNav : (this.tab == AetherisScreen.Tab.RECORDINGS ? this.recordingsNav : this.profilesNav));
   }

   private int navIndex() {
      return this.tab == AetherisScreen.Tab.MODULES
         ? this.moduleIndex
         : (this.tab == AetherisScreen.Tab.SETTINGS ? this.settingsIndex : (this.tab == AetherisScreen.Tab.RECORDINGS ? this.recordingsIndex : 0));
   }

   private void rebuildKeepScroll() {
      float keep = this.scrollTarget;
      this.rebuild();
      this.scroll = this.scrollTarget = this.clampScroll(keep);
      this.layoutRows(Math.round(this.scroll));
      this.quickCommandsPage.afterBuild(this.rows);
      this.chatFiltersPage.afterBuild(this.rows);
      this.profilesPage.afterBuild();
   }

   private void screenshotsChanged() {
      if (this.tab == AetherisScreen.Tab.SETTINGS && this.query.isEmpty() && this.settingsNav.get(this.settingsIndex).page == AetherisScreen.Page.SCREENSHOTS) {
         this.rebuildKeepScroll();
      }
   }

   public int screenshotsShown() {
      return this.screenshotsPage.shown();
   }

   public int[] screenshotPoint(String file, int button) {
      this.layoutRows(Math.round(this.scroll));

      for (Widgets.Widget r : this.rows) {
         if (ScreenshotsPage.point(r, file, button) != null) {
            this.reveal(r);
            return ScreenshotsPage.point(r, file, button);
         }
      }

      return null;
   }

   private void rebuild() {
      Features.SOUNDS.stopPreview();
      this.rows = new ArrayList<>();
      this.focus = null;
      this.active = null;
      this.closePopover();
      this.scroll = 0.0F;
      this.scrollTarget = 0.0F;
      if (this.tab == AetherisScreen.Tab.MODULES) {
         if (this.openModule != null) {
            this.buildModuleSettings(this.openModule);
         } else {
            this.buildModuleGrid(true);
         }
      } else if (this.tab == AetherisScreen.Tab.PROFILES) {
         this.profilesPage.build(this.rows);
      } else if (this.tab == AetherisScreen.Tab.RECORDINGS) {
         this.recordingsPage.build(this.rows, this.recordingsNav.get(this.recordingsIndex).page);
      } else if (!this.query.isEmpty()) {
         this.buildSettingsSearch();
      } else {
         AetherisScreen.Page page = this.settingsNav.get(this.settingsIndex).page;
         if (page == AetherisScreen.Page.PERFORMANCE) {
            this.addSection(this.core.modules.client, "Performance");
         } else if (page == AetherisScreen.Page.HUD_LOOK) {
            new HudLookPage(this.core.modules.look).build(this.rows);
         } else if (page == AetherisScreen.Page.SCREENSHOTS) {
            this.screenshotsPage.build(this.rows);
         } else if (page == AetherisScreen.Page.CONTROLS) {
            this.addSection(this.core.modules.client, "Controls");
            this.rows.add(new Widgets.Header("Module keys"));

            for (Module m : this.sorted("")) {
               this.rows.add(new Widgets.Key(m.toggleKey, m.getName(), "").resettable(m.toggleKey));
            }
         } else {
            this.addSection(this.core.modules.client, "");
            this.rows.add(new Widgets.Header("HUD"));
            this.rows
               .add(new Widgets.Button("Open HUD Editor", "Move and resize the HUD elements on screen.", "Open editor", "move", true, this::openHudEditor));
            this.rows
               .add(
                  new Widgets.Button("Reset HUD layout", "Puts every HUD element back where it started.", "Reset", "rotate-ccw", false, this::resetHudLayout)
                     .confirm()
               );
         }
      }

      this.layoutBounds();
   }

   private List<Module> sorted(String q) {
      List<Module> out = new ArrayList<>(this.core.modules.getModules());
      out.sort(
         Comparator.<Module, Boolean>comparing(m -> !q.isEmpty() && !m.getName().toLowerCase(Locale.ROOT).startsWith(q))
            .thenComparing(m -> !m.isFavorite())
            .thenComparing(SettingsGroup::getName, String.CASE_INSENSITIVE_ORDER)
      );
      return out;
   }

   private void favoritesChanged() {
      float keep = this.scrollTarget;
      this.rows = new ArrayList<>();
      this.buildModuleGrid(false);
      this.scroll = this.scrollTarget = this.clampScroll(keep);
      this.layoutRows(Math.round(this.scroll));
   }

   private void buildModuleGrid(boolean stagger) {
      Category category = this.moduleNav.get(this.moduleIndex).category;
      String q = this.query.toLowerCase(Locale.ROOT).trim();
      if (!q.isEmpty()) {
         for (SearchTerms.Found f : SearchTerms.find(this.sorted(q), SearchTerms.words(q))) {
            this.addCard(f.module(), f.setting(), stagger);
         }
      } else {
         for (Module m : this.sorted(q)) {
            if (category == null || m.getCategory() == category) {
               this.addCard(m, null, stagger);
            }
         }
      }
   }

   private void addCard(Module m, Setting<?> found, boolean stagger) {
      long now = System.nanoTime();
      Widgets.ModuleCard card = new Widgets.ModuleCard(
         m, found, this.core.modules.client.modulePreviews.get(), () -> this.openModule(m, found), this::favoritesChanged
      );
      card.appear = stagger ? now + Math.min(this.rows.size(), 14) * 16000000L : now - 220000000L;
      this.rows.add(card);
   }

   public void openModule(Module m) {
      this.savedScroll = this.scroll;
      this.searching = false;
      this.tab = AetherisScreen.Tab.MODULES;
      this.openModule = m;
      this.pageDir = 1;
      this.pageStart = System.nanoTime();
      this.rebuild();
   }

   private void openModule(Module m, Setting<?> at) {
      this.openModule(m);
      if (at != null) {
         Widgets.Widget row = null;

         for (Widgets.Widget w : this.rows) {
            if (w.isVisible() && !(w instanceof Widgets.Header)) {
               row = w;
            }

            if (w.isFor(at)) {
               break;
            }
         }

         if (row != null) {
            this.focus = row;
            this.layoutRows(0);
            this.reveal(row);
         }
      }
   }

   private void buildModuleSettings(Module m) {
      this.rows.add(new Widgets.Toggle("Enabled", "", m::isEnabled, m::setEnabled));
      this.rows.add(Widgets.resettable(m.toggleKey));
      if (m instanceof HudModule hud) {
         SliderSetting size = new SliderSetting("previewScale", "Scale", 100.0, 40.0, 400.0, 5.0).suffix("%");
         size.set(hud.getElement().getScale() * 100.0F);
         size.observe(() -> {
            hud.getElement().setScale(size.getFloat() * 0.01F);
            hud.layoutChanged();
         });
         this.rows.add(Widgets.resettable(size));

         for (Setting<?> option : m.getSettings()) {
            if (!appearance(option)) {
               this.rows.add(Widgets.resettable(option));
            }
         }

         boolean any = false;

         for (String id : SharedLook.IDS) {
            for (Setting<?> optionx : m.getSettings()) {
               if (optionx.getId().equals(id)) {
                  if (!any) {
                     this.rows.add(new Widgets.Header("Appearance"));
                     any = true;
                  }

                  this.rows.add(Widgets.resettable(optionx));
               }
            }
         }

         if (any) {
            this.rows.add(new Widgets.Toggle("Keep its own look", "Settings > HUD look then leaves this element as it is.", hud::hasOwnLook, hud::setOwnLook));
         }
      } else {
         String section = "";

         for (Setting<?> s : m.getSettings()) {
            if (!s.getSection().equals(section)) {
               section = s.getSection();
               if (!section.isEmpty()) {
                  this.rows.add(new Widgets.Header(section));
               }
            }

            this.rows.add(Widgets.resettable(s));
         }
      }

      if (m == Features.WAYPOINTS) {
         new WaypointsPage(Features.WAYPOINTS, this::rebuildKeepScroll).build(this.rows);
      } else if (m == Features.SOUNDS) {
         new SoundsPage(Features.SOUNDS).build(this.rows);
      } else if (m == Features.HIT_SOUND) {
         this.rows.add(new Widgets.Button("Listen", "", "Play", "play", false, Features.HIT_SOUND::play));
      } else if (m == Features.VOID_SOUND) {
         VoidSound sound = Features.VOID_SOUND;
         Widgets.Widget folder = new Widgets.Button(
            "Sound folder", "For files of your own.", "Open", "folder-open", false, () -> MenuKit.openFolder(OwnSounds.folder())
         );
         Widgets.Widget found = new Widgets.Note(sound::found);
         folder.visible = found.visible = () -> sound.sound.get() == VoidSound.Sound.OWN;
         this.rows.add(folder);
         this.rows.add(found);
         this.rows.add(new Widgets.Button("Listen", "", "Play", "play", false, sound::play));
      } else if (m == Features.QUICK_COMMANDS) {
         this.quickCommandsPage.build(this.rows);
      } else if (m == Features.CHAT) {
         this.chatFiltersPage.build(this.rows);
      }

      this.rows.add(new Widgets.Header(""));
      String rest = m instanceof HudModule
         ? "place, size and key"
         : (m != Features.CHAT && m != Features.QUICK_COMMANDS && m != Features.SOUNDS ? "key" : "list and key");
      if (!m.getSettings().isEmpty()) {
         this.rows.add(new Widgets.Button("Reset settings", "Keeps the " + rest + ".", "Reset", "rotate-ccw", false, () -> {
            m.resetValues();
            this.rebuildKeepScroll();
         }).confirm());
      }

      this.rows
         .add(
            new Widgets.Button(
                  "Reset to defaults",
                  "Also resets the " + rest + ", and turns it " + (m.isDefaultEnabled() ? "on." : "off."),
                  "Reset",
                  "rotate-ccw",
                  false,
                  () -> {
                     m.resetSettings();
                     this.rebuild();
                  }
               )
               .confirm()
         );
   }

   private static boolean appearance(Setting<?> option) {
      return SharedLook.IDS.contains(option.getId());
   }

   private void openSettings(AetherisScreen.Page page) {
      for (int i = 0; i < this.settingsNav.size(); i++) {
         if (this.settingsNav.get(i).page == page) {
            this.selectNav(i);
         }
      }
   }

   private void addSection(SettingsGroup group, String name) {
      for (Setting<?> s : group.getSettings()) {
         if (s.getSection().equals(name)) {
            this.rows.add(Widgets.resettable(s));
         }
      }
   }

   private void buildSettingsSearch() {
      String q = this.query.toLowerCase(Locale.ROOT).trim();
      String[] words = SearchTerms.words(q);
      this.searchGroup("General", this.core.modules.client, "", words);
      this.searchGroup("Performance", this.core.modules.client, "Performance", words);
      this.searchGroup("Controls", this.core.modules.client, "Controls", words);
      String look = "hud look style appearance theme";
      if (q.length() > 2
         && (SearchTerms.matches(look, words) || this.core.modules.look.controls().stream().anyMatch(sx -> SearchTerms.matches(sx, look, words)))) {
         this.rows.add(new Widgets.Header("HUD look"));
         this.rows
            .add(
               new Widgets.Button(
                  "One look for all HUD elements",
                  "Colors, background and corners of every element at once.",
                  "Open",
                  "palette",
                  false,
                  () -> this.openSettings(AetherisScreen.Page.HUD_LOOK)
               )
            );
      }

      if (q.length() > 2 && SearchTerms.matches("recordings replay export video packs and shaders resource pack server pack look", words)) {
         this.rows.add(new Widgets.Header("Recordings"));
         this.rows
            .add(
               new Widgets.Button(
                  "Packs and shaders of a recording",
                  "Watch a recording and choose Packs and shaders: other resource packs and shaders for it and its videos. Those for playing stay as they are.",
                  "Recordings",
                  "film",
                  false,
                  () -> {
                     this.selectTab(AetherisScreen.Tab.RECORDINGS);
                     this.selectNav(0);
                  }
               )
            );
      }

      if (q.length() > 2 && SearchTerms.matches("screenshots pictures images folder copy delete", words)) {
         this.rows.add(new Widgets.Header("Screenshots"));
         this.rows
            .add(
               new Widgets.Button(
                  "Your screenshots",
                  "Look at them, copy, open or delete them.",
                  "Open",
                  "images",
                  false,
                  () -> this.openSettings(AetherisScreen.Page.SCREENSHOTS)
               )
            );
      }

      boolean keys = false;

      for (Module m : this.sorted(q)) {
         if (SearchTerms.matches(m, words) || q.length() > 2 && SearchTerms.matches(SearchTerms.about(m) + "\ntoggle key", words)) {
            if (!keys) {
               this.rows.add(new Widgets.Header("Module keys"));
               keys = true;
            }

            this.rows.add(new Widgets.Key(m.toggleKey, m.getName(), "").resettable(m.toggleKey));
         }
      }

      for (Module mx : this.core.modules.getModules()) {
         String about = SearchTerms.about(mx);
         boolean header = false;

         for (Setting<?> s : mx.getSettings()) {
            if (SearchTerms.matches(s, about, words)) {
               if (!header) {
                  this.rows.add(new Widgets.Header(mx.getName()));
                  header = true;
               }

               this.rows.add(Widgets.resettable(s));
            }
         }
      }
   }

   private void searchGroup(String title, SettingsGroup group, String sec, String[] words) {
      String about = title.toLowerCase(Locale.ROOT);
      boolean header = false;

      for (Setting<?> s : group.getSettings()) {
         if (s.getSection().equals(sec) && SearchTerms.matches(s, about, words)) {
            if (!header) {
               this.rows.add(new Widgets.Header(title));
               header = true;
            }

            this.rows.add(Widgets.resettable(s));
         }
      }
   }

   private void resetHudLayout() {
      for (int i = 0; i < this.core.modules.getHudModules().size(); i++) {
         this.core.modules.getHudModules().get(i).resetLayout();
      }

      Overlay.HOTBAR.resetLayout();
      this.core.modules.overlay.reset();
   }

   private void openHudEditor() {
      this.f_78495264.m_52715402(new HudEditorScreen(this));
   }

   private void close() {
      if (this.parent == null) {
         exiting = this;
         exitStart = System.nanoTime();
      }

      this.f_78495264.m_52715402(this.parent);
   }

   private void selectTab(AetherisScreen.Tab t) {
      if (this.tab != t || this.openModule != null) {
         this.pageDir = t.ordinal() > this.tab.ordinal() ? 1 : -1;
         this.tab = t;
         this.openModule = null;
         this.setQuery("");
         this.searching = false;
         this.pageStart = System.nanoTime();
         this.railPos = -1.0F;
         this.rebuild();
      }
   }

   private void selectNav(int i) {
      this.pageDir = i >= this.navIndex() ? 1 : -1;
      if (this.tab == AetherisScreen.Tab.MODULES) {
         this.moduleIndex = i;
      } else if (this.tab == AetherisScreen.Tab.SETTINGS) {
         this.settingsIndex = i;
      } else if (this.tab == AetherisScreen.Tab.RECORDINGS) {
         this.recordingsIndex = i;
      }

      this.openModule = null;
      this.setQuery("");
      this.searching = false;
      this.pageStart = System.nanoTime();
      this.rebuild();
   }

   private void back() {
      this.openModule = null;
      this.pageDir = -1;
      this.pageStart = System.nanoTime();
      this.rebuild();
      this.scroll = this.scrollTarget = this.savedScroll;

      for (Widgets.Widget r : this.rows) {
         if (r instanceof Widgets.ModuleCard card) {
            card.appear = 0L;
         }
      }
   }

   public AetherisScreen.Page getPage() {
      return this.tab == AetherisScreen.Tab.MODULES
         ? AetherisScreen.Page.MODULES
         : (
            this.tab == AetherisScreen.Tab.PROFILES
               ? AetherisScreen.Page.PROFILES
               : (this.tab == AetherisScreen.Tab.RECORDINGS ? this.recordingsNav.get(this.recordingsIndex).page : this.settingsNav.get(this.settingsIndex).page)
         );
   }

   public String searchText() {
      return this.query;
   }

   public boolean isSearchFocused() {
      return this.searching;
   }

   public Module getOpenModule() {
      return this.openModule;
   }

   public int[] navPoint(String label) {
      List<AetherisScreen.Nav> nav = this.nav();

      for (int i = 0; i < nav.size(); i++) {
         if (nav.get(i).label.equals(label)) {
            return new int[]{this.px + this.railW / 2, this.navY(i) + 17};
         }
      }

      return null;
   }

   public int[] tabPoint(String label) {
      int i = Arrays.asList(TAB_LABELS).indexOf(label);
      return new int[]{this.tabsX() + 3 + Math.max(0, i) * 100 + 50, this.py + 28};
   }

   public int[] profileLoadPoint(String name) {
      this.layoutRows(Math.round(this.scroll));

      for (Widgets.Widget r : this.rows) {
         if (r instanceof ProfilesPage.ProfileRow row && name.equals(row.label())) {
            this.reveal(r);
            return row.loadPoint();
         }
      }

      return null;
   }

   public int[] profileAnswerPoint(boolean use) {
      this.layoutRows(Math.round(this.scroll));

      for (Widgets.Widget r : this.rows) {
         if (r instanceof ProfilesPage.AnswerRow row) {
            this.reveal(r);
            return row.point(use);
         }
      }

      return null;
   }

   public int[] profileSavePoint(String name) {
      this.layoutRows(Math.round(this.scroll));

      for (Widgets.Widget r : this.rows) {
         if (r instanceof ProfilesPage.ProfileRow row && name.equals(row.label())) {
            this.reveal(r);
            return row.savePoint();
         }
      }

      return null;
   }

   public int[] profileMorePoint(String name) {
      this.layoutRows(Math.round(this.scroll));

      for (Widgets.Widget r : this.rows) {
         if (r instanceof ProfilesPage.ProfileRow row && name.equals(row.label())) {
            this.reveal(r);
            return row.morePoint();
         }
      }

      return null;
   }

   public int[] rowPoint(String label, int n) {
      this.layoutRows(Math.round(this.scroll));

      for (Widgets.Widget r : this.rows) {
         if (label.equals(r.label()) && n-- == 0) {
            this.reveal(r);
            return new int[]{r.x + r.w / 3, r.y + r.height() / 2};
         }
      }

      return null;
   }

   public int[] editorButtonPoint() {
      return new int[]{this.px + this.railW / 2, this.py + this.ph - 34};
   }

   public int[] searchPoint(int along) {
      return new int[]{this.searchX() + 32 + along, this.searchY() + 17};
   }

   public int[] closeButtonPoint() {
      return new int[]{this.px + this.pw - 32, this.py + 28};
   }

   static void startWith(Minecraft mc, StartRequest asked) {
      AetherisScreen library = new AetherisScreen(mc.f_70816363, AetherisScreen.Page.RECORDINGS);
      mc.m_52715402(library);
      library.recordingsPage.watch(asked);
   }

   public void testWatch(Recording r) {
      this.recordingsPage.watch(r);
   }

   public boolean testOpening() {
      return this.recordingsPage.opening();
   }

   public void scrollToEnd() {
      this.scroll = this.scrollTarget = this.clampScroll(Float.MAX_VALUE);
   }

   public void scrollToTop() {
      this.scroll = this.scrollTarget = 0.0F;
   }

   public int[] popoverPoint(int i) {
      return this.popover == null
         ? null
         : new int[]{
            Math.round(this.popover.x + this.popover.w / 2.0F), Math.round(this.popover.y + 4.0F + (i - this.popover.first + 0.5F) * this.popover.itemHeight())
         };
   }

   public Widgets.Widget findRow(String label) {
      this.layoutRows(Math.round(this.scroll));

      for (Widgets.Widget r : this.rows) {
         if (r.isVisible() && label.equals(r.label())) {
            this.reveal(r);
            return r;
         }
      }

      return null;
   }

   private void reveal(Widgets.Widget r) {
      if (r.y < this.cy || r.y + r.height() > this.cy + this.ch) {
         this.scrollTarget = this.clampScroll(this.scroll + r.y - this.cy - (this.ch - r.height()) / 2.0F);
         this.scroll = this.scrollTarget;
         this.layoutRows(Math.round(this.scroll));
      }
   }

   public float getScrollTarget() {
      return this.scrollTarget;
   }

   public int getContentHeight() {
      return this.contentHeight();
   }

   public int getViewportHeight() {
      return this.ch;
   }

   @Override
   public void m_41805697() {
      this.repeat.start();
      float size = this.sizeFactor();
      this.pw = Math.min(this.f_05230747 - 16, Math.max(Math.min(600, this.f_05230747 - 16), Math.min(Math.round(940.0F / size), this.f_05230747 - 48)));
      this.ph = Math.min(this.f_07021018 - 16, Math.max(Math.min(380, this.f_07021018 - 16), Math.min(Math.round(600.0F / size), this.f_07021018 - 48)));
      this.px = (this.f_05230747 - this.pw) / 2;
      this.py = (this.f_07021018 - this.ph) / 2;
      this.hud.layout(this.hudW, this.hudH, this.hudFactor / this.uiScale);
      this.railW = this.pw >= 760 ? 196 : (this.pw >= 620 ? 172 : 148);
      this.cx = this.px + this.railW + 24;
      this.cw = this.pw - this.railW - 48;
      this.top = this.py + 56;
      if (this.screenshotsPage.outdated()) {
         this.screenshotsChanged();
      }

      this.layoutBounds();
      if (this.toScroll >= 0.0F) {
         this.scroll = this.scrollTarget = this.clampScroll(this.toScroll);
         this.toScroll = -1.0F;
      }

      this.layoutRows(0);
   }

   private boolean inWindow(int x, int y) {
      return x >= this.px && x < this.px + this.pw && y >= this.py && y < this.py + this.ph;
   }

   private boolean grid() {
      return this.tab == AetherisScreen.Tab.MODULES && this.openModule == null;
   }

   private int previewHeight() {
      return this.ph >= 340 && hasPreview(this.openModule) ? Math.min(104, this.ph / 5) : 0;
   }

   static boolean hasPreview(Module m) {
      return m instanceof HudModule || m == PvpModules.CROSSHAIR || LookPreview.has(m);
   }

   private int previewsX() {
      return this.searchX() - 42;
   }

   private boolean onPreviews(int x, int y) {
      return this.grid() && x >= this.previewsX() && x < this.previewsX() + 34 && y >= this.searchY() && y < this.searchY() + 34;
   }

   private void switchPreviews() {
      BooleanSetting previews = this.core.modules.client.modulePreviews;
      float line = this.rows.isEmpty() ? 0.0F : (float)Math.floor(this.scrollTarget / (this.rows.get(0).height() + 12));
      previews.toggle();
      this.rows = new ArrayList<>();
      this.buildModuleGrid(false);
      this.scroll = this.scrollTarget = this.clampScroll(this.rows.isEmpty() ? 0.0F : line * (this.rows.get(0).height() + 12));
      this.layoutRows(Math.round(this.scroll));
   }

   public int[] previewsPoint() {
      return new int[]{this.previewsX() + 17, this.searchY() + 17};
   }

   private boolean subpage() {
      return this.openModule != null;
   }

   private void layoutBounds() {
      int header = this.subpage() ? 56 : 52;
      this.cy = this.top + 20 + header + (this.openModule != null && this.previewHeight() > 0 ? this.previewHeight() + 12 : 0);
      this.ch = Math.max(40, this.py + this.ph - 14 - this.cy);
   }

   private int columns() {
      return Math.max(1, (this.cw + 12) / 248);
   }

   private void layoutRows(int scrollPx) {
      int y = this.cy - scrollPx;
      if (this.grid()) {
         int cols = this.columns();
         int w = (this.cw - 12 * (cols - 1)) / cols;
         int i = 0;

         for (Widgets.Widget r : this.rows) {
            int col = i % cols;
            r.place(this.cx + col * (w + 12), y, w);
            if (col == cols - 1) {
               y += r.height() + 12;
            }

            i++;
         }
      } else {
         Widgets.Widget prev = null;

         for (Widgets.Widget r : this.rows) {
            if (r.isVisible()) {
               if (prev != null && r.grouped != prev.grouped) {
                  y += r.grouped ? 2 : 8;
               }

               r.place(this.cx, y, this.cw);
               y += r.height();
               prev = r;
            }
         }
      }
   }

   private int contentHeight() {
      if (this.grid()) {
         int cols = this.columns();
         int n = (this.rows.size() + cols - 1) / cols;
         return n == 0 ? 0 : n * (this.rows.get(0).height() + 12) - 12;
      } else {
         int h = 0;
         Widgets.Widget prev = null;

         for (Widgets.Widget r : this.rows) {
            if (r.isVisible()) {
               if (prev != null && r.grouped != prev.grouped) {
                  h += r.grouped ? 2 : 8;
               }

               h += r.height();
               prev = r;
            }
         }

         return h + 8;
      }
   }

   private float clampScroll(float v) {
      return Math.max(0.0F, Math.min((float)Math.max(0, this.contentHeight() - this.ch), v));
   }

   private int navY(int index) {
      return this.top + 16 + index * 38;
   }

   private int tabsWidth() {
      return TAB_LABELS.length * 100 + 6;
   }

   private int tabsX() {
      return this.px + this.pw / 2 - this.tabsWidth() / 2;
   }

   private int searchWidth() {
      return Math.min(240, Math.max(120, this.cw / 2 - 20));
   }

   private int searchX() {
      return this.cx + this.cw - this.searchWidth();
   }

   private int searchY() {
      return this.top + 20;
   }

   private boolean hudLook() {
      return this.tab == AetherisScreen.Tab.SETTINGS && this.query.isEmpty() && this.settingsNav.get(this.settingsIndex).page == AetherisScreen.Page.HUD_LOOK;
   }

   private boolean searchable() {
      return this.grid() || this.tab == AetherisScreen.Tab.SETTINGS;
   }

   private void setQuery(String text) {
      this.query = text;
      this.search.set(text);
   }

   private boolean inSearch(int x, int y) {
      return this.searchable() && x >= this.searchX() && x < this.searchX() + this.searchWidth() && y >= this.searchY() && y < this.searchY() + 34;
   }

   @Override
   public boolean m_94022149() {
      return false;
   }

   public static void drawExit(Minecraft mc) {
      AetherisScreen s = exiting;
      if (s != null) {
         float t = (float)(System.nanoTime() - exitStart) / 1.5E8F;
         if (!(t >= 1.0F) && mc.f_70816363 == null) {
            s.exitT = t;
            float k = s.uiScale / s.hudFactor;
            GlStateManager.pushMatrix();
            GlStateManager.scale(k, k, 1.0F);
            s.render(-10000, -10000, 0.0F);
            GlStateManager.popMatrix();
         } else {
            exiting = null;
         }
      }
   }

   @Override
   protected void render(int mouseX, int mouseY, float partialTicks) {
      long now = System.nanoTime();
      float dt = Math.min(0.1F, (float)(now - this.lastNanos) / 1.0E9F);
      this.lastNanos = now;
      if (this.f_78495264.f_26407825 == null) {
         Panorama.draw(this.f_78495264, mouseX, mouseY, partialTicks, this.f_05230747, this.f_07021018, -1207367154);
      }

      Paint p = this.paint;
      p.begin(this.uiScale);
      this.ctx.p = p;
      this.ctx.dt = dt;
      this.ctx.mouseX = mouseX;
      this.ctx.mouseY = mouseY;
      this.ctx.now = now;
      float openT = Widgets.ease(Math.min(1.0F, (float)(now - this.opened) / 2.4E8F));
      float fade = openT * (1.0F - this.exitT) * this.hud.menu();
      float lift = (1.0F - openT) * 10.0F + this.exitT * 6.0F;
      p.setAlpha(fade);
      p.rect(0.0F, 0.0F, this.f_05230747, this.f_07021018, Backdrop.colour(-1610349305));
      this.hud.draw(p, mouseX, mouseY, this.popover == null && !this.inWindow(mouseX, mouseY), dt);
      p.setOffset(0.0F, lift);
      p.shadow(this.px, this.py, this.pw, this.ph, 16.0F, 36.0F, -1711276032);
      p.round(this.px, this.py, this.pw, this.ph, 16.0F, -99873261);
      p.stroke(this.px, this.py, this.pw, this.ph, 16.0F, 1.0F, 620756991);
      p.pushClip(this.px, this.py + 56, this.railW, this.ph - 56);
      p.round(this.px, this.py, this.railW + 16, this.ph, 16.0F, -15724008);
      p.popClip();
      p.vline(this.px + this.railW, this.py + 56, this.ph - 56, 352321535);
      p.hline(this.px, this.py + 56, this.pw, 352321535);
      this.drawHeader(p, mouseX, mouseY - Math.round(lift));
      this.drawRail(p, mouseX, mouseY - Math.round(lift));
      float pt = Widgets.ease(Math.min(1.0F, (float)(now - this.pageStart) / 2.2E8F));
      p.setAlpha(fade * pt);
      p.setOffset((1.0F - pt) * 18.0F * this.pageDir, lift);
      int my = mouseY - Math.round(lift);
      this.drawContentHeader(p, mouseX, my);
      this.updateScroll(dt);
      this.layoutRows(Math.round(this.scroll));
      p.pushClip(this.px + this.railW + 1, this.cy - 4, this.pw - this.railW - 2, this.ch + 8);
      if (this.rows.isEmpty()) {
         p.icon("search", this.cx + this.cw / 2.0F, this.cy + 60, 22.0F, -9209206);
         p.textCentre(
            this.query.isEmpty()
               ? "Nothing here yet"
               : (this.tab == AetherisScreen.Tab.MODULES ? "No modules match “" : "No settings match “") + this.query + "”",
            this.cx + this.cw / 2.0F,
            this.cy + 92,
            13.0F,
            0,
            -6511694
         );
      }

      this.drawGroups(p);
      boolean overPopover = this.popover != null && this.inPopover(mouseX, my);

      for (Widgets.Widget r : this.rows) {
         if (r.isVisible() && (Widgets.shortened != null || r.y + r.height() >= this.cy - 8 && r.y <= this.cy + this.ch + 8)) {
            boolean hover = !overPopover && my >= this.cy && my < this.cy + this.ch && r.contains(mouseX, my) && (this.active == null || this.active == r);
            r.draw(this.ctx, hover);
            if (this.focus == r) {
               p.stroke(r.x + 2, r.y + 2, r.w - 4, r.height() - 4, 9.0F, 1.0F, Colors.alpha(-9667073, 0.7F));
            }
         }
      }

      p.popClip();
      int fx = this.px + this.railW + 1;
      int fw = this.pw - this.railW - 2;
      if (this.scroll > 1.0F) {
         p.gradient(fx, this.cy - 4, fw, 16.0F, -99873261, -99873261, 790035, 790035);
      }

      if (this.scroll < this.contentHeight() - this.ch - 1) {
         p.gradient(fx, this.cy + this.ch - 12, fw, 16.0F, 790035, 790035, -99873261, -99873261);
      }

      this.drawScrollbar(p, dt, mouseX, my);
      if (this.popover != null) {
         this.drawPopover(p, mouseX, my);
      }

      p.setOffset(0.0F, 0.0F);
      p.setAlpha(1.0F);
      p.flush();
      if (fade > 0.97F && this.previewHeight() > 0) {
         this.drawPreview(Math.round(lift));
      }

      if (fade > 0.97F && pt >= 1.0F && this.grid() && this.core.modules.client.modulePreviews.get()) {
         this.drawCardPreviews(Math.round(lift));
      }

      Draw.endOverlay();
   }

   private void drawHeader(Paint p, int mx, int my) {
      int hy = this.py + 28;
      p.logo(this.px + 20, hy - 13, 26.0F);
      int tx = this.tabsX();
      if (this.px + 56 + p.width("Aetheris", 15.0F, 1) + 8.0F <= tx) {
         p.text("Aetheris", this.px + 56, hy, 15.0F, 1, -1512463);
      }

      int tw = this.tabsWidth();
      p.round(tx, hy - 17, tw, 34.0F, 10.0F, -15789802);
      p.stroke(tx, hy - 17, tw, 34.0F, 10.0F, 1.0F, 352321535);
      float target = this.tab.ordinal();
      this.tabPos = this.tabPos < 0.0F ? target : Anim.approach(this.tabPos, target, this.ctx.dt, 16.0F);
      p.shadow(tx + 3 + this.tabPos * 100.0F, hy - 14, 100.0F, 28.0F, 8.0F, 6.0F, 1073741824);
      p.round(tx + 3 + this.tabPos * 100.0F, hy - 14, 100.0F, 28.0F, 8.0F, -14209994);

      for (int i = 0; i < TAB_LABELS.length; i++) {
         float sel = 1.0F - Math.min(1.0F, Math.abs(this.tabPos - i));
         p.textCentre(TAB_LABELS[i], tx + 3 + i * 100 + 50.0F, hy, 13.0F, 1, Colors.mix(-6511694, -1512463, sel));
      }

      boolean over = Math.abs(mx - (this.px + this.pw - 32)) < 16 && Math.abs(my - hy) < 16;
      this.closeHover = Anim.approach(this.closeHover, over ? 1.0F : 0.0F, this.ctx.dt, 18.0F);
      p.round(this.px + this.pw - 48, hy - 16, 32.0F, 32.0F, 9.0F, Colors.alpha(-14209994, this.closeHover));
      p.icon("x", this.px + this.pw - 32, hy, 16.0F, Colors.mix(-6511694, -1512463, this.closeHover));
   }

   private void drawRail(Paint p, int mx, int my) {
      List<AetherisScreen.Nav> nav = this.nav();
      int sel = this.openModule != null ? this.indexOfCategory(this.openModule.getCategory()) : this.navIndex();
      float target = this.navY(sel);
      this.railPos = this.railPos < 0.0F ? target : Anim.approach(this.railPos, target, this.ctx.dt, 18.0F);
      p.round(this.px + 10, this.railPos, this.railW - 20, 34.0F, 9.0F, -14670803);
      p.round(this.px + 10, this.railPos + 9.0F, 3.0F, 16.0F, 1.5F, -9667073);

      for (int i = 0; i < nav.size(); i++) {
         AetherisScreen.Nav n = nav.get(i);
         int y = this.navY(i);
         boolean hover = mx >= this.px + 10 && mx < this.px + this.railW - 10 && my >= y && my < y + 34;
         n.hover = Anim.approach(n.hover, hover && i != sel ? 1.0F : 0.0F, this.ctx.dt, 18.0F);
         if (n.hover > 0.01F) {
            p.round(this.px + 10, y, this.railW - 20, 34.0F, 9.0F, Colors.alpha(-15065819, n.hover));
         }

         boolean on = i == sel;
         p.icon(n.icon, this.px + 32, y + 17, 15.0F, on ? -9667073 : -9209206);
         p.text(p.fit(n.label, this.railW - 90, 13.0F, 0), this.px + 48, y + 17, 13.0F, on ? 1 : 0, on ? -1512463 : Colors.mix(-6511694, -1512463, n.hover));
         if (this.tab == AetherisScreen.Tab.MODULES) {
            String count = Integer.toString(this.count(n.category));
            p.textRight(count, this.px + this.railW - 22, y + 17, 11.5F, 0, -9209206);
         }
      }

      int ey = this.py + this.ph - 52;
      boolean over = mx >= this.px + 10 && mx < this.px + this.railW - 10 && my >= ey && my < ey + 36;
      this.editorHover = Anim.approach(this.editorHover, over ? 1.0F : 0.0F, this.ctx.dt, 18.0F);
      p.round(this.px + 10, ey, this.railW - 20, 36.0F, 10.0F, Colors.mix(644644351, 1080851967, this.editorHover));
      p.stroke(this.px + 10, ey, this.railW - 20, 36.0F, 10.0F, 1.0F, Colors.alpha(-9667073, 0.25F + 0.2F * this.editorHover));
      p.icon("move", this.px + 32, ey + 18, 15.0F, -8285953);
      p.text("HUD Editor", this.px + 48, ey + 18, 13.0F, 1, -8285953);
   }

   private int indexOfCategory(Category c) {
      for (int i = 0; i < this.moduleNav.size(); i++) {
         if (this.moduleNav.get(i).category == c) {
            return i;
         }
      }

      return 0;
   }

   private int count(Category c) {
      int n = 0;

      for (Module m : this.core.modules.getModules()) {
         if (c == null || m.getCategory() == c) {
            n++;
         }
      }

      return n;
   }

   private void drawContentHeader(Paint p, int mx, int my) {
      int y = this.top + 20;
      String problem = StoredFile.problem();
      if (problem == null && this.core.config.damage() != null) {
         problem = this.core.config.damage();
         this.damageShown = this.damageShown + this.ctx.dt;
      }

      int subColour = problem == null ? -9209206 : -1019528;
      if (this.openModule != null) {
         boolean over = mx >= this.cx && mx < this.cx + 34 && my >= y + 6 && my < y + 40;
         this.backHover = Anim.approach(this.backHover, over ? 1.0F : 0.0F, this.ctx.dt, 18.0F);
         p.round(this.cx, y + 6, 34.0F, 34.0F, 10.0F, Colors.mix(-15394785, -14209994, this.backHover));
         p.stroke(this.cx, y + 6, 34.0F, 34.0F, 10.0F, 1.0F, 352321535);
         p.icon("chevron-left", this.cx + 17, y + 23, 17.0F, -1512463);
         float on = this.openModule.isEnabled() ? 1.0F : 0.0F;
         p.round(this.cx + 46, y + 3, 40.0F, 40.0F, 11.0F, Colors.mix(-14670805, Colors.mix(-14670805, -9667073, 0.18F), on));
         p.icon(Icons.forModule(this.openModule.getId()), this.cx + 66, y + 23, 19.0F, Colors.mix(-6511694, -9667073, on));
         String d = problem != null ? problem : (this.openModule.getDescription() == null ? "" : this.openModule.getDescription());
         String[] lines = Widgets.wrap(p, d, this.cw - 110, 12.5F);
         Widgets.gather(d, lines);
         int up = lines.length > 1 ? 7 : 0;
         p.text(p.fit(this.openModule.getName(), this.cw - 110, 18.0F, 1), this.cx + 98, y + 13 - up, 18.0F, 1, -1512463);

         for (int i = 0; i < lines.length; i++) {
            p.text(lines[i], this.cx + 98, y + 34 - up + i * 15, 12.5F, 0, subColour);
         }

         if (this.previewHeight() > 0) {
            int py0 = y + 56;
            p.round(this.cx, py0, this.cw, this.previewHeight(), 12.0F, -16118769);
            p.stroke(this.cx, py0, this.cw, this.previewHeight(), 12.0F, 1.0F, 352321535);
            p.text("Preview", this.cx + 12, py0 + 14, 10.5F, 1, -9209206);
         }
      } else {
         String title;
         String sub;
         if (this.tab == AetherisScreen.Tab.MODULES) {
            AetherisScreen.Nav n = this.moduleNav.get(this.moduleIndex);
            title = this.query.isEmpty() ? (n.category == null ? "All modules" : n.label) : "Search";
            int enabled = 0;

            for (Widgets.Widget r : this.rows) {
               if (r instanceof Widgets.ModuleCard card && card.module().isEnabled()) {
                  enabled++;
               }
            }

            sub = this.rows.size() + (this.rows.size() == 1 ? " module" : " modules") + "  ·  " + enabled + " on";
         } else if (this.tab == AetherisScreen.Tab.PROFILES) {
            title = "Profiles";
            sub = "Save module setups and switch between them.";
         } else if (this.tab == AetherisScreen.Tab.RECORDINGS) {
            title = this.recordingsNav.get(this.recordingsIndex).label;
            sub = this.recordingsPage.subtitle(this.recordingsNav.get(this.recordingsIndex).page);
         } else if (!this.query.isEmpty()) {
            title = "Search";
            int n = 0;

            for (Widgets.Widget rx : this.rows) {
               if (!(rx instanceof Widgets.Header)) {
                  n++;
               }
            }

            sub = n + (n == 1 ? " setting" : " settings");
         } else {
            AetherisScreen.Page page = this.settingsNav.get(this.settingsIndex).page;
            title = this.settingsNav.get(this.settingsIndex).label;
            sub = page == AetherisScreen.Page.PERFORMANCE
               ? "Frame rate limits and how far things are drawn."
               : (
                  page == AetherisScreen.Page.CONTROLS
                     ? "Keys, mouse input and module shortcuts."
                     : (
                        page == AetherisScreen.Page.SCREENSHOTS
                           ? "Look at your screenshots, copy, open or delete them."
                           : (page == AetherisScreen.Page.HUD_LOOK ? "Colors, background and corners of all HUD elements." : "Menu, HUD and interface.")
                     )
               );
         }

         float room = this.searchable() ? (this.grid() ? this.previewsX() : this.searchX()) - this.cx - 16 : this.cw;
         p.text(p.fit(title, room, 18.0F, 1), this.cx, y + 11, 18.0F, 1, -1512463);
         p.text(p.fit(problem != null ? problem : sub, room, 12.5F, 0), this.cx, y + 33, 12.5F, 0, subColour);
         if (this.searchable()) {
            this.drawSearch(p);
         }

         if (this.grid()) {
            boolean on = this.core.modules.client.modulePreviews.get();
            this.previewsHover = Anim.approach(this.previewsHover, this.onPreviews(mx, my) ? 1.0F : 0.0F, this.ctx.dt, 18.0F);
            p.round(this.previewsX(), this.searchY(), 34.0F, 34.0F, 10.0F, Colors.mix(-15394785, -14209994, this.previewsHover));
            p.stroke(this.previewsX(), this.searchY(), 34.0F, 34.0F, 10.0F, 1.0F, 352321535);
            p.icon("image", this.previewsX() + 17, this.searchY() + 17, 15.0F, on ? -9667073 : Colors.mix(-6511694, -1512463, this.previewsHover));
         }
      }
   }

   private void drawSearch(Paint p) {
      int x = this.searchX();
      int y = this.searchY();
      int w = this.searchWidth();
      this.searchFocus = Anim.approach(this.searchFocus, this.searching ? 1.0F : 0.0F, this.ctx.dt, 18.0F);
      p.round(x, y, w, 34.0F, 10.0F, -15789802);
      p.stroke(x, y, w, 34.0F, 10.0F, 1.0F, Colors.mix(620756991, Colors.alpha(-9667073, 0.8F), this.searchFocus));
      p.icon("search", x + 17, y + 17, 14.0F, Colors.mix(-9209206, -9667073, this.searchFocus));
      if (this.query.isEmpty() && !this.searching) {
         p.text(p.fit(this.tab == AetherisScreen.Tab.MODULES ? "Search modules" : "Search settings", w - 60, 13.0F, 0), x + 32, y + 17, 13.0F, 0, -9209206);
      } else {
         this.search.draw(this.ctx, x + 32, y + 17, w - 62, 13.0F, -1512463, this.searching);
      }

      if (!this.query.isEmpty()) {
         p.icon("x", x + w - 16, y + 17, 13.0F, -6511694);
      } else if (!this.searching) {
         p.round(x + w - 28, y + 8, 18.0F, 18.0F, 5.0F, -14670803);
         p.textCentre("/", x + w - 19, y + 17, 11.0F, 1, -9209206);
      }
   }

   private void drawGroups(Paint p) {
      Widgets.Widget first = null;
      Widgets.Widget last = null;

      for (Widgets.Widget r : this.rows) {
         if (r.isVisible()) {
            if (r.grouped) {
               if (first == null) {
                  first = r;
               } else {
                  p.hline(r.x + 16, r.y, r.w - 32, 352321535);
               }

               last = r;
            } else if (first != null) {
               group(p, first, last);
               first = null;
            }
         }
      }

      if (first != null) {
         group(p, first, last);
      }
   }

   private static void group(Paint p, Widgets.Widget first, Widgets.Widget last) {
      int h = last.y + last.height() - first.y;
      p.round(first.x, first.y, first.w, h, 12.0F, -15394785);
      p.stroke(first.x, first.y, first.w, h, 12.0F, 1.0F, 352321535);
   }

   private void drawScrollbar(Paint p, float dt, int mx, int my) {
      int total = this.contentHeight();
      boolean need = total > this.ch;
      boolean active = need
         && (System.nanoTime() - this.lastScroll < 900000000L || mx >= this.cx && mx < this.px + this.pw && my >= this.cy && my < this.cy + this.ch);
      this.scrollbar = Anim.approach(this.scrollbar, active ? 1.0F : 0.0F, dt, 10.0F);
      if (need && !(this.scrollbar < 0.02F)) {
         float bar = Math.max(28.0F, (float)this.ch * this.ch / total);
         float y = this.cy + this.scroll * (this.ch - bar) / (total - this.ch);
         p.round(this.px + this.pw - 10, y, 4.0F, bar, 2.0F, Colors.alpha(1627389951, this.scrollbar));
      }
   }

   private void updateScroll(float dt) {
      this.scrollTarget = this.clampScroll(this.scrollTarget);
      this.scroll = Anim.approach(this.scroll, this.scrollTarget, dt, 20.0F);
   }

   private void drawPopover(Paint p, int mx, int my) {
      Widgets.Popover pop = this.popover;
      float t = Widgets.ease(Math.min(1.0F, (float)(this.ctx.now - pop.opened) / 1.4E8F));
      float a = p.getAlpha();
      p.setAlpha(a * t);
      float y = pop.y - (1.0F - t) * 6.0F;
      float h = pop.height();
      p.shadow(pop.x, y, pop.w, h, 10.0F, 16.0F, Integer.MIN_VALUE);
      p.round(pop.x, y, pop.w, h, 10.0F, -14670803);
      p.stroke(pop.x, y, pop.w, h, 10.0F, 1.0F, 620756991);

      for (int i = pop.first; i < pop.first + pop.shown; i++) {
         float iy = y + 4.0F + (i - pop.first) * pop.itemHeight();
         boolean over = mx >= pop.x && mx < pop.x + pop.w && my >= iy && my < iy + pop.itemHeight();
         if (over) {
            p.round(pop.x + 4.0F, iy, pop.w - 8.0F, pop.itemHeight(), 7.0F, -14209994);
         }

         p.text(p.fit(pop.items[i], pop.w - 44.0F, 12.5F, 0), pop.x + 14.0F, iy + pop.itemHeight() / 2.0F, 12.5F, 0, i == pop.selected ? -1512463 : -6511694);
         if (i == pop.selected) {
            p.icon("check", pop.x + pop.w - 18.0F, iy + pop.itemHeight() / 2.0F, 13.0F, -9667073);
         }
      }

      p.setAlpha(a);
   }

   private boolean inPopover(int mx, int my) {
      Widgets.Popover pop = this.popover;
      return mx >= pop.x && mx < pop.x + pop.w && my >= pop.y && my < pop.y + pop.height();
   }

   private void closePopover() {
      if (this.popoverOwner != null) {
         this.popoverOwner.open = false;
      }

      this.popover = null;
      this.popoverOwner = null;
   }

   private void drawPreview(int lift) {
      int h = this.previewHeight() - 8;
      if (h > 0 && this.openModule != null) {
         this.drawPreview(this.openModule, this.cx + this.cw * 0.5F, this.top + 20 + 56 + this.previewHeight() * 0.5F + lift, this.cw - 24, h - 12);
      }
   }

   private void drawCardPreviews(int lift) {
      this.beginScissor(this.px + this.railW + 1, this.cy + lift, this.pw - this.railW - 2, this.ch);

      try {
         for (Widgets.Widget r : this.rows) {
            if (r instanceof Widgets.ModuleCard card && r.y + r.height() > this.cy && r.y < this.cy + this.ch && hasPreview(card.module())) {
               float[] room = card.previewRoom(this.ctx.now);
               if (room != null) {
                  this.drawPreview(card.module(), room[0] + room[2] / 2.0F, room[1] + room[3] / 2.0F + lift, room[2], room[3]);
               }
            }
         }
      } finally {
         this.endScissor();
      }
   }

   private void drawPreview(Module m, float x, float y, float roomW, float roomH) {
      GlStateManager.pushMatrix();

      try {
         GlStateManager.translate(x, y, 0.0F);
         if (m == PvpModules.CROSSHAIR) {
            GlStateManager.scale(2.0F, 2.0F, 1.0F);
            PvpModules.CROSSHAIR.preview(0.0F, 0.0F);
         } else if (LookPreview.has(m)) {
            LookPreview.draw(m, roomH, 1.0F / this.uiScale);
         } else if (m instanceof HudModule hud && !HudFaults.isOut(hud)) {
            McHudCanvas canvas = AetherisClient.hud().canvas(this.f_78495264);
            HudModule.setEditorPreview(true);
            hud.update(canvas);
            HudElement e = hud.getElement();
            float scale = Math.min(e.getScale() * this.hudFactor / this.uiScale, Math.min(roomW / e.getWidth(), roomH / e.getHeight()));
            GlStateManager.scale(scale, scale, 1.0F);
            GlStateManager.translate(-e.getWidth() / 2.0F, -e.getHeight() / 2.0F, 0.0F);
            hud.draw(canvas);
         }
      } catch (LinkageError | RuntimeException var13) {
         if (!(m instanceof HudModule hud)) {
            throw var13;
         }

         HudRenderer.failed(hud, var13);
         McHudCanvas.restore();
      } finally {
         HudModule.setEditorPreview(false);
         GlStateManager.popMatrix();
         Draw.endOverlay();
      }
   }

   @Override
   protected void onWheel(int mouseX, int mouseY, int delta) {
      if (this.popover != null) {
         this.popover.scroll(-Integer.signum(delta));
      } else {
         this.scrollTarget = this.clampScroll(this.scrollTarget - Integer.signum(delta) * 56);
         this.lastScroll = System.nanoTime();
      }
   }

   @Override
   protected void m_23755539(int x, int y, int button) {
      this.loneKey.other();
      this.repeat.clicked();

      for (Widgets.Widget r : this.rows) {
         if (r.captureMouse(button)) {
            return;
         }
      }

      if (MenuKey.matchesMouse(button)) {
         this.close();
      } else if (this.popover != null) {
         Widgets.Popover pop = this.popover;
         if (this.inPopover(x, y) && button == 0) {
            int i = pop.first + (int)((y - pop.y - 4.0F) / pop.itemHeight());
            this.closePopover();
            if (i >= 0 && i < pop.items.length) {
               pop.pick.accept(i);
            }
         } else {
            this.closePopover();
         }
      } else if (button != 0 || this.inWindow(x, y) || !this.hud.press(x, y)) {
         int hy = this.py + 28;
         if (button == 0 && Math.abs(x - (this.px + this.pw - 32)) < 16 && Math.abs(y - hy) < 16) {
            this.close();
         } else {
            this.focus = null;

            for (Widgets.Widget rx : this.rows) {
               if (!rx.contains(x, y)) {
                  rx.blur();
               }
            }

            boolean wasSearching = this.searching;
            this.searching = this.inSearch(x, y);
            if (this.searching) {
               if (x >= this.searchX() + this.searchWidth() - 28 && !this.query.isEmpty()) {
                  this.setQuery("");
                  this.rebuild();
                  this.searching = true;
               } else if (button == 0) {
                  this.search.press(x);
               }
            } else {
               if (wasSearching && this.query.isEmpty()) {
                  this.searching = false;
               }

               if (button == 0 && this.onPreviews(x, y)) {
                  this.switchPreviews();
               } else {
                  int tx = this.tabsX();
                  if (button == 0 && y >= hy - 17 && y < hy + 17 && x >= tx && x < tx + this.tabsWidth()) {
                     int i = Math.max(0, Math.min(TAB_LABELS.length - 1, (x - tx - 3) / 100));
                     this.selectTab(AetherisScreen.Tab.values()[i]);
                  } else if (x >= this.px + 10 && x < this.px + this.railW - 10 && y >= this.top && button == 0) {
                     List<AetherisScreen.Nav> nav = this.nav();

                     for (int i = 0; i < nav.size(); i++) {
                        if (y >= this.navY(i) && y < this.navY(i) + 34) {
                           this.selectNav(i);
                           return;
                        }
                     }

                     if (y >= this.py + this.ph - 52 && y < this.py + this.ph - 16) {
                        this.openHudEditor();
                     }
                  } else if (this.subpage() && x >= this.cx && x < this.cx + 34 && y >= this.top + 26 && y < this.top + 60) {
                     this.back();
                  } else {
                     if (x >= this.cx && x < this.cx + this.cw && y >= this.cy && y < this.cy + this.ch) {
                        this.layoutRows(Math.round(this.scroll));

                        for (Widgets.Widget rxx : this.rows) {
                           if (rxx.isVisible() && rxx.contains(x, y)) {
                              if (button == 0 && rxx.clickReset(x, y)) {
                                 return;
                              }

                              if (rxx.mouseDown(x, y, button)) {
                                 this.active = rxx;
                              }

                              if (rxx instanceof Widgets.Dropdown list && list.open) {
                                 this.popoverOwner = list;
                                 this.popover = list.popover();
                                 this.popover.fit(this.top + 8, this.py + this.ph - 8);
                                 this.popover.opened = System.nanoTime();
                                 this.active = null;
                              }

                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   protected void m_52921597(int mouseX, int mouseY, int button, long timeSinceLastClick) {
      if (this.hud.isDragging()) {
         this.hud.drag(mouseX, mouseY, this.core.modules.client.hudSnapping.get() != m_74343108());
      } else if (this.active != null) {
         this.active.mouseDrag(mouseX, mouseY);
      }
   }

   @Override
   protected void m_47537840(int mouseX, int mouseY, int state) {
      this.hud.release();
      if (this.active != null) {
         this.active.mouseUp();
         this.active = null;
         this.core.modules.look.settle();
      }
   }

   @Override
   public void m_81260096() {
      if (!Keyboard.getEventKeyState() && MenuKey.matchesKey(Keyboard.getEventKey()) && this.loneKey.released() && this.searching) {
         this.close();
      }

      super.m_81260096();
   }

   @Override
   protected void m_29116903(char typedChar, int keyCode) {
      if (!this.repeat.ignores(typedChar, keyCode, this.searching || this.rows.stream().anyMatch(Widgets.Widget::isCapturingKeys))) {
         if (!MenuKey.matchesKey(keyCode)) {
            this.loneKey.other();
         }

         for (Widgets.Widget r : this.rows) {
            if (r.isCapturingKeys()) {
               r.keyTyped(typedChar, keyCode);
               return;
            }
         }

         if (this.popover != null) {
            if (keyCode == 1) {
               this.closePopover();
            }
         } else if (!this.hudLook() || !m_74343108() || keyCode != 44 && keyCode != 21) {
            if (!this.query.isEmpty() || !m_74343108() || keyCode != 44 && keyCode != 21 || !this.hud.undo(keyCode == 21 || m_31868779())) {
               if (this.searching && (keyCode == 15 || keyCode == 208 || keyCode == 200)) {
                  this.searching = false;
               }

               if (this.searching) {
                  if (keyCode == 1) {
                     if (this.query.isEmpty()) {
                        this.close();
                        return;
                     }

                     this.setQuery("");
                     this.searching = false;
                  } else {
                     if (MenuKey.matchesKey(keyCode) && LoneKey.isModifier(keyCode)) {
                        this.loneKey.pressed();
                        return;
                     }

                     if (this.query.isEmpty() && (keyCode == 53 || m_74343108() && keyCode == 33)) {
                        return;
                     }

                     if (this.query.isEmpty() && MenuKey.matchesKey(keyCode)) {
                        this.close();
                        return;
                     }

                     if (keyCode == 28) {
                        this.searching = false;
                        if (!this.rows.isEmpty() && this.rows.get(0) instanceof Widgets.ModuleCard card) {
                           this.openModule(card.module(), card.found());
                        }

                        return;
                     }

                     if (MenuKey.matchesKey(keyCode) && keyCode != 14 && (typedChar < ' ' || typedChar >= 127)) {
                        this.close();
                        return;
                     }

                     if (this.search.key(typedChar, keyCode) != 2) {
                        return;
                     }

                     this.query = this.search.edit.text();
                  }

                  if (this.tab == AetherisScreen.Tab.MODULES) {
                     this.rows = new ArrayList<>();
                     this.buildModuleGrid(false);
                  } else {
                     this.rebuild();
                     this.searching = true;
                  }

                  this.scroll = this.scrollTarget = 0.0F;
               } else {
                  if (keyCode == 1) {
                     if (this.subpage()) {
                        this.back();
                     } else if (!this.query.isEmpty()) {
                        this.setQuery("");
                        this.rebuild();
                     } else {
                        this.close();
                     }
                  } else if (MenuKey.matchesKey(keyCode)) {
                     this.close();
                  } else if (!this.searchable() || keyCode != 53 && (!m_74343108() || keyCode != 33)) {
                     if (this.subpage() && this.focus == null && typedChar > ' ' && typedChar < 127 && !m_74343108()) {
                        this.back();
                        this.setQuery("");
                        this.searching = true;
                        this.m_29116903(typedChar, keyCode);
                     } else if (keyCode != 15 && keyCode != 208 && keyCode != 200) {
                        if (this.focus != null && this.focus.isVisible()) {
                           if (keyCode == 28 || keyCode == 57) {
                              this.focus.activate();
                           } else if (keyCode == 203 || keyCode == 205) {
                              this.focus.adjust(keyCode == 203 ? -1 : 1);
                           }
                        }
                     } else {
                        int delta = keyCode != 200 && (keyCode != 15 || !m_31868779()) ? 1 : -1;
                        int index = this.focus == null && delta < 0 ? 0 : this.rows.indexOf(this.focus);
                        this.layoutRows(Math.round(this.scroll));

                        for (int i = 0; i < this.rows.size(); i++) {
                           index = Math.floorMod(index + delta, this.rows.size());
                           Widgets.Widget candidate = this.rows.get(index);
                           if (candidate.isVisible() && !(candidate instanceof Widgets.Header)) {
                              this.focus = candidate;
                              this.reveal(candidate);
                              break;
                           }
                        }
                     }
                  } else {
                     this.searching = true;
                  }
               }
            }
         } else {
            this.core.modules.look.undo(keyCode == 21 || m_31868779());
         }
      }
   }

   @Override
   public void m_53520780() {
      if (this.f_78495264.f_26407825 == null) {
         Panorama.tick();
      }

      this.recordingsPage.tick();
   }

   @Override
   public void m_47002234() {
      left = this.tab != AetherisScreen.Tab.MODULES && this.tab != AetherisScreen.Tab.SETTINGS
         ? null
         : new AetherisScreen.Left(
            System.nanoTime(), this.tab, this.moduleIndex, this.settingsIndex, this.openModule, this.query, this.scroll, this.savedScroll
         );
      this.repeat.stop();

      for (Widgets.Widget r : this.rows) {
         r.blur();
      }

      if (this.damageShown > 2.0F) {
         this.core.config.damageSeen();
      }

      Features.SOUNDS.stopPreview();
      this.screenshotsPage.closed();
      this.core.config.markDirty();
   }

   @Override
   protected void markObstacles(List<float[]> out) {
      out.add(new float[]{this.px, this.py, this.pw, this.ph});
   }

   private record Left(long at, AetherisScreen.Tab tab, int module, int settings, Module open, String query, float scroll, float behind) {
   }

   private static final class Nav {
      final String label;
      final String icon;
      final Category category;
      final AetherisScreen.Page page;
      float hover;

      Nav(String label, String icon, Category category, AetherisScreen.Page page) {
         this.label = label;
         this.icon = icon;
         this.category = category;
         this.page = page;
      }
   }

   public static enum Page {
      MODULES,
      CLIENT,
      PERFORMANCE,
      CONTROLS,
      SCREENSHOTS,
      HUD_LOOK,
      PROFILES,
      RECORDINGS,
      CAPTURE,
      EXPORT;
   }

   private static enum Tab {
      MODULES,
      SETTINGS,
      PROFILES,
      RECORDINGS;
   }
}
