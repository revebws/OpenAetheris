package dev.aetheris.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;

public final class ConfigStore {
   public static final int VERSION = 1;
   private static final long DEBOUNCE_NANOS = 500000000L;
   private static final long RETRY_NANOS = 5000000000L;
   private static final int TRIES = 3;
   private final StoredFile file;
   private final ModuleManager manager;
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private volatile boolean dirty;
   private volatile long lastChangeNanos;
   private JsonObject stored;
   private String shared;
   private JsonObject given;
   private String givenShared;
   private boolean waiting;
   private long waitUntilNanos;
   private String lastProblem = "";
   private JsonObject unread;
   private boolean damaged;
   private JsonObject foreign;
   private boolean hotbarTaken;
   private static final String OWN_PROFILES_KNOWN = "ownProfilesKnown";
   private JsonPrimitive ownProfilesWereKnown;
   private static final Set<String> OWN_KEYS = Set.of("ownProfilesKnown", "setupFrom");
   private BooleanSupplier ownProfilesKnown;

   public ConfigStore(Path file, ModuleManager manager) {
      this(new StoredFile(file), manager);
   }

   ConfigStore(StoredFile file, ModuleManager manager) {
      this.file = file;
      this.manager = manager;
   }

   public Path getFile() {
      return this.file.path();
   }

   public void markDirty() {
      this.lastChangeNanos = System.nanoTime();
      this.dirty = true;
   }

   public boolean isDirty() {
      return this.dirty;
   }

   public boolean unsaved() {
      return this.dirty || this.file.pending() != null;
   }

   public void tick() {
      Exception failure = this.file.takeFailure();
      if (failure != null) {
         this.failed(failure);
      }

      if (this.dirty || this.unread != null) {
         long now = System.nanoTime();
         if (!this.waiting || now - this.waitUntilNanos >= 0L) {
            this.waiting = false;
            if (this.unread != null && !this.dirty) {
               this.recover();
            } else if (now - this.lastChangeNanos >= 500000000L) {
               this.save(false, false);
            }
         }
      }
   }

   public void load() {
      JsonObject root = this.file.readJson(5);
      this.stored = null;
      this.shared = null;
      this.given = null;
      if (root != null) {
         try {
            this.apply(root);
         } catch (RuntimeException var3) {
            this.file.damaged();
         }
      }

      if (this.file.state() == StoredFile.State.DAMAGED) {
         this.damaged = true;
         this.keepBad();
      } else if (this.file.state() == StoredFile.State.UNREADABLE) {
         this.unread = this.settings(null);
         this.retryLater();
         System.err.println("[aetheris] could not read " + this.getFile() + "; trying again while the game runs");
         return;
      }

      this.stored = this.asRead(root);
      this.foreign = root != null && !this.damaged ? unknown(root, this.stored) : null;
      this.writeTaken();
   }

   private void writeTaken() {
      if (this.hotbarTaken) {
         this.hotbarTaken = false;
         this.stored = null;
         this.markDirty();
      }
   }

   private JsonObject asRead(JsonObject root) {
      JsonElement known = root == null ? null : root.get("ownProfilesKnown");
      this.ownProfilesWereKnown = known != null && known.isJsonPrimitive() ? known.getAsJsonPrimitive() : null;
      return this.settings(this.ownProfilesWereKnown);
   }

   boolean ownProfilesWereKnown() {
      return this.ownProfilesWereKnown != null && this.ownProfilesWereKnown.getAsBoolean();
   }

   void setOwnProfilesKnown(BooleanSupplier known) {
      this.ownProfilesKnown = known;
   }

   public String damage() {
      Path bad = this.file.bad();
      String name = this.getFile().getFileName().toString();
      return !this.damaged
         ? null
         : name + " was damaged, so settings are back at their defaults." + (bad == null ? "" : " The old file is kept as " + bad.getFileName() + ".");
   }

   public void damageSeen() {
      this.damaged = false;
   }

   private void keepBad() {
      try {
         this.file.keepBad();
         System.err.println("[aetheris] " + this.getFile() + " was damaged; kept as .bad");
      } catch (IOException var2) {
      }
   }

   private boolean recover() {
      JsonObject root = this.readFile(1);
      if (this.file.state() == StoredFile.State.UNREADABLE) {
         this.retryLater();
         return false;
      } else {
         this.damaged = this.file.state() == StoredFile.State.DAMAGED;
         JsonObject before = this.unread;
         this.unread = null;
         if (root != null) {
            JsonObject now = this.settings(null);
            overlay(root, before, now);
            this.adopt(root);
            JsonObject read = this.asRead(root);
            this.foreign = unknown(root, read);
            this.stored = now.equals(before) ? read : null;
            this.writeTaken();
            System.err.println("[aetheris] read " + this.getFile() + " after all");
         }

         return true;
      }
   }

   private JsonObject readFile(int attempts) {
      JsonObject root = this.file.readJson(attempts);
      if (root != null) {
         this.hotbarTaken = this.hotbarTaken | ConfigMigration.hotbar(root, this.manager);
      }

      JsonElement mods = root == null ? null : root.get("modules");
      if (mods != null && mods.isJsonObject()) {
         ConfigMigration.modules(mods.getAsJsonObject());
      }

      return root;
   }

   private static JsonObject unknown(JsonObject read, JsonObject own) {
      JsonObject out = beyond(read, own);
      if (out != null) {
         OWN_KEYS.forEach(out::remove);
      }

      return out;
   }

   private static JsonObject beyond(JsonObject read, JsonObject own) {
      JsonObject out = new JsonObject();

      for (Entry<String, JsonElement> e : read.entrySet()) {
         JsonElement mine = own.get(e.getKey());
         JsonElement rest = (JsonElement)(mine == null
            ? e.getValue()
            : (mine.isJsonObject() && e.getValue().isJsonObject() ? beyond(e.getValue().getAsJsonObject(), mine.getAsJsonObject()) : null));
         if (rest != null) {
            out.add(e.getKey(), rest);
         }
      }

      return out.entrySet().isEmpty() ? null : out;
   }

   private static void fill(JsonObject target, JsonObject from) {
      for (Entry<String, JsonElement> e : from.entrySet()) {
         JsonElement to = target.get(e.getKey());
         if (to == null) {
            target.add(e.getKey(), e.getValue());
         } else if (to.isJsonObject() && e.getValue().isJsonObject()) {
            fill(to.getAsJsonObject(), e.getValue().getAsJsonObject());
         }
      }
   }

   private String text(JsonObject now) {
      String text = this.gson.toJson((JsonElement)now);
      if (this.foreign == null) {
         return text;
      } else {
         JsonObject all = StoredFile.parse(text);
         fill(all, this.foreign);
         return this.gson.toJson((JsonElement)all);
      }
   }

   static void overlay(JsonObject target, JsonObject before, JsonObject after) {
      for (Entry<String, JsonElement> e : after.entrySet()) {
         JsonElement was = before.get(e.getKey());
         JsonElement is = e.getValue();
         if (!is.equals(was)) {
            JsonElement to = target.get(e.getKey());
            if (is.isJsonObject() && was != null && was.isJsonObject() && to != null && to.isJsonObject()) {
               overlay(to.getAsJsonObject(), was.getAsJsonObject(), is.getAsJsonObject());
            } else {
               target.add(e.getKey(), is);
            }
         }
      }

      for (Entry<String, JsonElement> ex : new ArrayList<>(before.entrySet())) {
         if (!after.has(ex.getKey())) {
            target.remove(ex.getKey());
         }
      }
   }

   private void adopt(JsonObject root) {
      adoptGroup(this.manager.client, root.get("client"));
      adoptGroup(this.manager.video, root.get("video"));
      adoptGroup(this.manager.recording, root.get("recording"));
      JsonElement mods = root.get("modules");
      if (mods != null && mods.isJsonObject()) {
         for (Module m : this.manager.getModules()) {
            adoptGroup(m, mods.getAsJsonObject().get(m.getId()));
         }
      }

      this.apply(root);
   }

   private static void adoptGroup(SettingsGroup group, JsonElement element) {
      if (element != null && element.isJsonObject()) {
         group.apply(element.getAsJsonObject());
      }
   }

   public void apply(JsonObject root) {
      this.hotbarTaken = this.hotbarTaken | ConfigMigration.hotbar(root, this.manager);
      loadGroup(this.manager.client, root.get("client"));
      loadGroup(this.manager.video, root.get("video"));
      loadGroup(this.manager.recording, root.get("recording"));
      this.manager.overlay.load(root.get("overlay"));
      this.manager.serverProfiles.load(root.get("serverProfiles"));
      this.manager.profileKeys.load(root.get("profileKeys"));
      JsonElement loaded = root.get("setupFrom");
      this.manager.serverProfiles.loaded(loaded != null && loaded.isJsonPrimitive() ? loaded.getAsString() : null);
      JsonElement mods = root.get("modules");
      if (mods != null && mods.isJsonObject()) {
         ConfigMigration.placeWhileMining(mods.getAsJsonObject());
         ConfigMigration.modules(mods.getAsJsonObject());

         for (Module m : this.manager.getModules()) {
            JsonElement saved = mods.getAsJsonObject().get(m.getId());
            loadGroup(m, saved);
            if (saved != null && saved.isJsonObject()) {
               m.loadState(saved.getAsJsonObject());
            }
         }
      }
   }

   private static void loadGroup(SettingsGroup group, JsonElement element) {
      if (element != null && element.isJsonObject()) {
         group.load(element.getAsJsonObject());
      }
   }

   public JsonObject snapshot() {
      return this.settings(this.ownProfilesKnown == null ? this.ownProfilesWereKnown : new JsonPrimitive(this.ownProfilesKnown.getAsBoolean()));
   }

   private JsonObject settings(JsonPrimitive ownProfiles) {
      JsonObject root = new JsonObject();
      if (ownProfiles != null) {
         root.add("ownProfilesKnown", ownProfiles);
      }

      root.addProperty("version", 1);
      JsonObject client = new JsonObject();
      this.manager.client.save(client);
      root.add("client", client);
      JsonObject video = new JsonObject();
      this.manager.video.save(video);
      root.add("video", video);
      JsonObject recording = new JsonObject();
      this.manager.recording.save(recording);
      root.add("recording", recording);
      JsonObject mods = new JsonObject();

      for (Module m : this.manager.getModules()) {
         JsonObject o = new JsonObject();
         m.save(o);
         m.saveState(o);
         mods.add(m.getId(), o);
      }

      root.add("modules", mods);
      root.add("overlay", this.manager.overlay.save());
      root.add("serverProfiles", this.manager.serverProfiles.save());
      root.add("profileKeys", this.manager.profileKeys.save());
      if (this.manager.serverProfiles.loaded() != null) {
         root.addProperty("setupFrom", this.manager.serverProfiles.loaded());
      }

      return root;
   }

   public synchronized void saveNow() {
      for (int i = 1; i < 3; i++) {
         if (this.save(true, false)) {
            return;
         }
      }

      this.save(true, true);
   }

   private synchronized boolean save(boolean wait, boolean over) {
      this.dirty = false;
      boolean writing = this.file.writing();
      if (this.file.takeFailure() != null) {
         this.given = null;
      } else if (!writing) {
         this.written();
      }

      try {
         if (this.unread != null && !this.recover()) {
            throw new IOException(this.getFile() + " cannot be read yet");
         }

         JsonObject now = this.snapshot();
         boolean same = this.given != null ? now.equals(this.given) : this.file.pending() == null && now.equals(this.stored);
         if (same && (this.file.writing() || Files.isRegularFile(this.getFile()))) {
            if (wait) {
               this.file.flush();
               this.written();
            }

            return true;
         }

         if (this.stored != null && !this.file.writing() && this.file.changedOnDisk()) {
            JsonObject other = this.readFile(wait ? 5 : 1);
            if (this.file.state() == StoredFile.State.UNREADABLE) {
               throw new IOException(this.getFile() + " was changed by another program and cannot be read yet");
            }

            this.shared = other == null ? null : this.gson.toJson((JsonElement)other);
         }

         String text;
         if (this.stored != null && this.shared != null) {
            JsonObject both = StoredFile.parse(this.shared);
            overlay(both, this.stored, now);
            text = this.givenShared = this.gson.toJson((JsonElement)both);
         } else {
            text = this.text(now);
            this.givenShared = null;
         }

         this.given = now;
         if (!wait) {
            this.file.writeLaterIfUnchanged(text);
         } else {
            if (!over && this.stored != null) {
               this.file.writeIfUnchanged(text);
            } else {
               this.file.write(text);
            }

            this.written();
         }
      } catch (StoredFile.ChangedException var8) {
         if (wait && !over) {
            return false;
         }

         this.failed(var8);
      } catch (RuntimeException | IOException var9) {
         this.failed(var9);
      }

      return true;
   }

   private void written() {
      if (this.given != null) {
         this.stored = this.given;
         this.shared = this.givenShared;
         this.given = null;
      }
   }

   private void failed(Exception e) {
      this.given = null;
      this.dirty = true;
      this.retryLater();
      String problem = String.valueOf(e);
      if (!problem.equals(this.lastProblem)) {
         this.lastProblem = problem;
         System.err.println("[aetheris] failed to save config: " + problem);
      }
   }

   private void retryLater() {
      this.waiting = true;
      this.waitUntilNanos = System.nanoTime() + 5000000000L;
   }
}
