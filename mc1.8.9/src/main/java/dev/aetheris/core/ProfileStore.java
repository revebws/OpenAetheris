package dev.aetheris.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aetheris.module.GuiScaleModule;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Pattern;

public final class ProfileStore {
   public static final int MAX_NAME = 32;
   static final String KEY_BINDS = "keybinds";
   private final Path dir;
   private final ModuleManager manager;
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private final EarlierSetups earlier;
   private final WrittenProfiles written;
   private ProfileStore.KeyBinds keyBinds;
   private static final Pattern DEVICE = Pattern.compile("(con|prn|aux|nul|com[0-9]|lpt[0-9]) *(\\..*)?", 2);

   public ProfileStore(Path dir, ModuleManager manager) {
      this.dir = dir;
      this.manager = manager;
      this.earlier = new EarlierSetups(dir.resolveSibling("earlier-setups"), dir.resolveSibling("setup-before-switch.json"));
      this.written = new WrittenProfiles(dir.resolveSibling("profiles-written.json"), () -> StoredFile.jsonIn(dir));
   }

   public void setKeyBinds(ProfileStore.KeyBinds binds) {
      this.keyBinds = binds;
   }

   void begin(boolean usedBefore, boolean wasComplete) {
      this.written.begin(usedBefore, wasComplete);
   }

   boolean ownAreKnown() {
      return this.written.complete();
   }

   public Path getDirectory() {
      return this.dir;
   }

   public static String clean(String name) {
      StringBuilder b = new StringBuilder();

      for (int i = 0; i < name.length() && b.length() < 32; i++) {
         char c = name.charAt(i);
         if (Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '_' || c == '.' || c == '(' || c == ')') {
            b.append(c);
         }
      }

      String s = b.toString().trim();

      while (s.endsWith(".")) {
         s = s.substring(0, s.length() - 1).trim();
      }

      return DEVICE.matcher(s).matches() ? "_" + s : s;
   }

   public List<ProfileStore.Entry> list() {
      List<ProfileStore.Entry> out = new ArrayList<>();

      for (StoredFile f : StoredFile.jsonIn(this.dir)) {
         String name = f.path().getFileName().toString();
         name = name.substring(0, name.length() - ".json".length());
         long millis = f.pendingSince();

         try {
            millis = millis != 0L ? millis : Files.getLastModifiedTime(f.path()).toMillis();
         } catch (IOException var8) {
            continue;
         }

         if (!name.isEmpty()) {
            out.add(new ProfileStore.Entry(name, millis));
         }
      }

      out.sort((a, b) -> Long.compare(b.modifiedMillis, a.modifiedMillis));
      return out;
   }

   private Path file(String name) {
      try {
         Path f = this.dir.resolve(name + ".json");
         return !name.trim().isEmpty() && name.indexOf(58) < 0 && this.dir.equals(f.getParent()) ? f : null;
      } catch (InvalidPathException var3) {
         return null;
      }
   }

   public boolean exists(String name) {
      Path f = this.file(name);
      return f != null && there(f);
   }

   private static boolean there(Path file) {
      return StoredFile.of(file).pending() != null || Files.isRegularFile(file);
   }

   public JsonObject snapshot() {
      JsonObject root = new JsonObject();
      root.addProperty("version", 1);
      JsonObject mods = new JsonObject();

      for (Module m : this.manager.getModules()) {
         JsonObject o = new JsonObject();
         m.save(o);
         mods.add(m.getId(), o);
      }

      root.add("modules", mods);
      root.add("overlay", this.manager.overlay.save());
      return root;
   }

   public void save(String name) {
      Path f = this.file(name);
      if (f == null) {
         throw new IllegalArgumentException("not a profile name");
      } else {
         String text = this.gson.toJson((JsonElement)(this.hasKeyBinds(name) ? this.withKeyBinds(this.snapshot()) : this.snapshot()));
         this.written.add(text);
         StoredFile.of(f).replaceLater(text);
         this.manager.serverProfiles.loaded(null);
      }
   }

   private JsonObject withKeyBinds(JsonObject setup) {
      setup.add("keybinds", this.keyBinds.read());
      return setup;
   }

   private boolean hasKeyBinds(JsonObject setup) {
      return this.keyBinds != null && setup != null && setup.has("keybinds") && setup.get("keybinds").isJsonObject();
   }

   public boolean hasKeyBinds(String name) {
      Path f = this.file(name);
      String text = this.keyBinds != null && f != null && there(f) ? StoredFile.of(f).newestText(5) : null;
      return text != null && this.hasKeyBinds(StoredFile.parse(text));
   }

   public boolean keepKeyBinds(String name, boolean keep) throws IOException {
      ProfileStore.Document d = read(this.file(name));
      if (d != null && this.keyBinds != null) {
         boolean own = this.written.has(d.text);
         if (keep) {
            this.withKeyBinds(d.setup);
         } else {
            d.setup.remove("keybinds");
         }

         String text = this.gson.toJson((JsonElement)d.setup);
         if (own) {
            this.written.add(text);
         }

         StoredFile.of(this.file(name)).replaceLater(text);
         return true;
      } else {
         return false;
      }
   }

   public boolean failing(String name) {
      Path f = this.file(name);
      return f != null && StoredFile.of(f).failing();
   }

   public boolean load(String name) throws IOException {
      ProfileStore.Document d = read(this.file(name));
      return d != null && this.apply(d.setup);
   }

   private static ProfileStore.Document read(Path f) throws IOException {
      if (f != null && there(f)) {
         StoredFile stored = StoredFile.of(f);
         String text = stored.newestText(5);
         if (text == null && stored.state() == StoredFile.State.UNREADABLE) {
            throw new IOException(f.getFileName() + " could not be read");
         } else {
            JsonObject setup = text == null ? null : StoredFile.parse(text);
            return setup == null ? null : new ProfileStore.Document(text, setup);
         }
      } else {
         return null;
      }
   }

   private boolean apply(JsonObject root) {
      JsonElement mods = root.get("modules");
      if (mods != null && mods.isJsonObject()) {
         ConfigMigration.modules(mods.getAsJsonObject());
         ConfigMigration.hotbar(root, this.manager);
         if (ConfigMigration.beforeGuiScale(root, this.manager)) {
            ((GuiScaleModule)this.manager.get("guiscale")).resetHotbar();
         }

         for (Module m : this.manager.getModules()) {
            JsonElement o = mods.getAsJsonObject().get(m.getId());
            if (o != null && o.isJsonObject()) {
               m.apply(o.getAsJsonObject());
            }
         }

         this.manager.overlay.load(root.getAsJsonObject().get("overlay"));
         this.manager.overlay.changed();
         if (this.hasKeyBinds(root)) {
            this.keyBinds.take(root.getAsJsonObject("keybinds"));
         }

         return true;
      } else {
         return false;
      }
   }

   public ProfileStore.Change switchTo(String name) throws IOException {
      ProfileStore.Document d = read(this.file(name));
      List<String> sent = this.strange(d);
      if (!sent.isEmpty()) {
         this.keepSent(d.setup, this.plain(this.snapshot()));
      }

      ProfileStore.Change change = this.replace(d == null ? null : d.setup, name, null, sent);
      if (change.what == ProfileStore.Switch.LOADED) {
         this.manager.serverProfiles.loaded(name);
      }

      return change;
   }

   public ProfileStore.Change choose(String name) throws IOException {
      ProfileStore.Document d = read(this.file(name));
      List<String> sent = this.strange(d);
      if (sent.isEmpty()) {
         return this.choose(name, true);
      } else {
         this.written.other(d.text);
         return new ProfileStore.Change(ProfileStore.Switch.ASKS, false, List.of(), sent);
      }
   }

   public ProfileStore.Change choose(String name, boolean withSent) throws IOException {
      ProfileStore.Document d = read(this.file(name));
      List<String> left = withSent ? List.of() : this.strange(d);
      if (!left.isEmpty()) {
         this.keepSent(d.setup, this.plain(this.snapshot()));
      }

      ProfileStore.Change change = this.replace(d == null ? null : d.setup, name, null, left);
      if (change.what != ProfileStore.Switch.MISSING) {
         this.manager.serverProfiles.loaded(null);
         if (withSent && !this.written.has(d.text)) {
            this.written.add(d.text);
         }
      }

      return change;
   }

   private List<String> strange(ProfileStore.Document d) {
      if (d != null && !this.written.has(d.text)) {
         List<String> out = new ArrayList<>();
         this.each(d.setup, this.plain(this.snapshot()), (m, theirs, own) -> {
            List<String> more = new ArrayList<>(m.sent(theirs));
            more.removeAll(m.sent(own));
            out.addAll(more);
         });
         return out;
      } else {
         return List.of();
      }
   }

   private void keepSent(JsonObject profile, JsonObject setup) {
      this.each(profile, setup, Module::keepSent);
   }

   private void each(JsonObject a, JsonObject b, ProfileStore.States with) {
      JsonElement x = a.get("modules");
      JsonElement y = b.get("modules");
      if (x != null && x.isJsonObject() && y != null && y.isJsonObject()) {
         for (Module m : this.manager.getModules()) {
            JsonElement p = x.getAsJsonObject().get(m.getId());
            JsonElement q = y.getAsJsonObject().get(m.getId());
            if (p != null && p.isJsonObject() && q != null && q.isJsonObject()) {
               with.of(m, p.getAsJsonObject(), q.getAsJsonObject());
            }
         }
      }
   }

   public List<EarlierSetups.Entry> earlier() {
      return this.earlier.list();
   }

   public boolean inUse(EarlierSetups.Entry e) {
      return this.matches(this.plain(e.setup), this.plain(this.hasKeyBinds(e.setup) ? this.withKeyBinds(this.snapshot()) : this.snapshot()));
   }

   private boolean matches(JsonObject stored, JsonObject now) {
      if (holds(stored, "modules")) {
         ConfigMigration.modules(stored.getAsJsonObject("modules"));
      }

      ConfigMigration.hotbar(stored, this.manager);
      return same(stored, now) && (!ConfigMigration.beforeGuiScale(stored, this.manager) || !ConfigMigration.guiScaleOn(now));
   }

   public ProfileStore.Change bringBack(EarlierSetups.Entry e) throws IOException {
      ProfileStore.Document d = read(e.file);
      ProfileStore.Change change = this.replace(d == null ? null : d.setup, e.title(), e, List.of());
      if (change.what != ProfileStore.Switch.MISSING) {
         this.manager.serverProfiles.loaded(e.profile);
      }

      return change;
   }

   private ProfileStore.Change replace(JsonObject setup, String name, EarlierSetups.Entry back, List<String> sent) throws IOException {
      boolean keys = this.hasKeyBinds(setup);
      JsonObject before = keys ? this.withKeyBinds(this.snapshot()) : this.snapshot();

      try {
         if (setup == null || !this.apply(setup)) {
            return ProfileStore.Change.MISSING;
         }
      } catch (RuntimeException var8) {
         this.apply(this.plain(before));
         throw new IOException(name + " cannot be used", var8);
      }

      if (before.equals(keys ? this.withKeyBinds(this.snapshot()) : this.snapshot())) {
         return new ProfileStore.Change(ProfileStore.Switch.SAME, false, List.of(), sent);
      } else {
         return this.isSaved(before)
            ? new ProfileStore.Change(ProfileStore.Switch.LOADED, false, List.of(), sent)
            : new ProfileStore.Change(
               ProfileStore.Switch.LOADED, true, this.earlier.keep(this.plain(before), this.manager.serverProfiles.loaded(), back, this::isSaved), sent
            );
      }
   }

   private JsonObject plain(JsonObject setup) {
      return new JsonParser().parse(this.gson.toJson((JsonElement)setup)).getAsJsonObject();
   }

   public boolean isSaved() {
      return this.isSaved(this.snapshot());
   }

   private boolean isSaved(JsonObject setup) {
      JsonObject now = this.plain(setup);

      for (StoredFile f : StoredFile.jsonIn(this.dir)) {
         String text = f.newestText(1);
         JsonObject stored = text == null ? null : StoredFile.parse(text);
         if (stored != null && (!now.has("keybinds") || stored.has("keybinds"))) {
            if (this.matches(stored, now)) {
               return true;
            }

            this.keepSent(stored, now);
            if (this.matches(stored, now) && !this.written.has(text)) {
               return true;
            }
         }
      }

      return false;
   }

   static boolean same(JsonObject stored, JsonObject now) {
      if (holds(stored, "modules") && holds(now, "modules") && alike(stored.get("overlay"), now.get("overlay"))) {
         if (stored.has("keybinds") && now.has("keybinds") && !stored.get("keybinds").equals(now.get("keybinds"))) {
            return false;
         } else {
            for (Map.Entry<String, JsonElement> m : now.getAsJsonObject("modules").entrySet()) {
               JsonElement was = stored.getAsJsonObject("modules").get(m.getKey());
               if (was != null && was.isJsonObject()) {
                  if (!m.getValue().isJsonObject()) {
                     return false;
                  }

                  JsonObject a = was.getAsJsonObject();
                  JsonObject b = m.getValue().getAsJsonObject();
                  TreeSet<String> keys = new TreeSet<>();
                  a.entrySet().forEach(e -> keys.add(e.getKey()));
                  b.entrySet().forEach(e -> keys.add(e.getKey()));
                  keys.remove("favorite");
                  if (keys.remove("settings") && holds(a, "settings") && b.has("settings")) {
                     if (!holds(b, "settings")) {
                        return false;
                     }

                     for (Map.Entry<String, JsonElement> s : b.getAsJsonObject("settings").entrySet()) {
                        JsonElement value = a.getAsJsonObject("settings").get(s.getKey());
                        if (value != null && !value.equals(s.getValue())) {
                           return false;
                        }
                     }
                  }

                  for (String key : keys) {
                     if (!alike(a.get(key), b.get(key))) {
                        return false;
                     }
                  }
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static boolean holds(JsonObject o, String object) {
      return o.has(object) && o.get(object).isJsonObject();
   }

   private static boolean alike(JsonElement a, JsonElement b) {
      return empty(a) ? empty(b) : a.equals(b);
   }

   private static boolean empty(JsonElement e) {
      return e == null || e.isJsonArray() && e.getAsJsonArray().size() == 0 || e.isJsonObject() && e.getAsJsonObject().entrySet().isEmpty();
   }

   public boolean delete(String name) throws IOException {
      Path f = this.file(name);
      if (f != null && there(f)) {
         StoredFile stored = StoredFile.of(f);
         boolean waiting = stored.pending() != null;
         stored.cancel();
         return Files.deleteIfExists(f) || waiting;
      } else {
         return false;
      }
   }

   public boolean isFree(String name, String now) {
      return !clean(name).isEmpty() && (!this.exists(clean(name)) || clean(name).equalsIgnoreCase(now));
   }

   public boolean rename(String from, String to) throws IOException {
      if (this.exists(from) && this.isFree(to, from)) {
         Path old = this.file(from);
         Path now = this.file(clean(to));
         StoredFile.of(old).flush();
         if (!now.getFileName().toString().equals(old.getFileName().toString())) {
            Path between = this.dir.resolve(now.getFileName() + ".renamed");
            Files.move(old, between);

            try {
               Files.move(between, now);
            } catch (IOException var7) {
               Files.move(between, old);
               throw var7;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean copy(String from, String to) {
      if (this.exists(from) && this.isFree(to, null)) {
         String text = StoredFile.of(this.file(from)).newestText(5);
         if (text != null && StoredFile.parse(text) != null) {
            StoredFile.of(this.file(clean(to))).replaceLater(text);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public record Change(ProfileStore.Switch what, boolean kept, List<EarlierSetups.Entry> gone, List<String> sent) {
      private static final ProfileStore.Change MISSING = new ProfileStore.Change(ProfileStore.Switch.MISSING, false, List.of(), List.of());
   }

   private record Document(String text, JsonObject setup) {
   }

   public static final class Entry {
      public final String name;
      public final long modifiedMillis;

      Entry(String name, long modifiedMillis) {
         this.name = name;
         this.modifiedMillis = modifiedMillis;
      }
   }

   public interface KeyBinds {
      JsonObject read();

      void take(JsonObject var1);
   }

   private interface States {
      void of(Module var1, JsonObject var2, JsonObject var3);
   }

   public static enum Switch {
      LOADED,
      SAME,
      MISSING,
      ASKS;
   }
}
