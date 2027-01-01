package dev.aetheris.mc189.features;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.core.setting.TextSetting;
import dev.aetheris.mc189.replay.Replay;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_76792751;

public final class QuickCommands extends Module {
   public static final long PAUSE_MS = 1000L;
   private static final int MAX_LENGTH = 100;
   public static final QuickCommands.Preset[] HYPIXEL = new QuickCommands.Preset[]{
      new QuickCommands.Preset("Lobby", "/lobby"),
      new QuickCommands.Preset("Rejoin the last game", "/rejoin"),
      new QuickCommands.Preset("Bed Wars Solo", "/play bedwars_eight_one"),
      new QuickCommands.Preset("Bed Wars Doubles", "/play bedwars_eight_two"),
      new QuickCommands.Preset("Bed Wars 3v3v3v3", "/play bedwars_four_three"),
      new QuickCommands.Preset("Bed Wars 4v4v4v4", "/play bedwars_four_four"),
      new QuickCommands.Preset("Bed Wars 4v4", "/play bedwars_two_four"),
      new QuickCommands.Preset("SkyWars Solo Normal", "/play solo_normal"),
      new QuickCommands.Preset("SkyWars Solo Insane", "/play solo_insane"),
      new QuickCommands.Preset("SkyWars Doubles Normal", "/play teams_normal"),
      new QuickCommands.Preset("Duels Classic", "/play duels_classic_duel"),
      new QuickCommands.Preset("Duels Sumo", "/play duels_sumo_duel"),
      new QuickCommands.Preset("Duels UHC", "/play duels_uhc_duel"),
      new QuickCommands.Preset("Duels The Bridge", "/play duels_bridge_duel"),
      new QuickCommands.Preset("Murder Mystery Classic", "/play murder_classic"),
      new QuickCommands.Preset("TNT Run", "/play tnt_tntrun")
   };
   private final List<QuickCommands.Command> commands = new ArrayList<>();
   private long lastMillis = -4611686018427387904L;
   public List<String> testSent;

   public QuickCommands() {
      super("quickcommands", "Quick Commands", "Send saved messages or Hypixel's own commands with a key. The list is yours to edit.", Category.GAMEPLAY, false);
   }

   public List<QuickCommands.Command> commands() {
      return this.commands;
   }

   public QuickCommands.Command add(String text, int key) {
      QuickCommands.Command c = this.create(text, key);
      this.commands.add(c);
      this.changed();
      return c;
   }

   private QuickCommands.Command create(String text, int key) {
      QuickCommands.Command c = new QuickCommands.Command();
      c.text.set(text);
      c.key.set(key);
      c.text.setChangeListener(() -> this.changed());
      c.key.setChangeListener(() -> this.changed());
      return c;
   }

   public void remove(QuickCommands.Command c) {
      if (this.commands.remove(c)) {
         this.changed();
      }
   }

   public void pressed(Minecraft mc, int code) {
      if (this.isEnabled() && mc.f_28396371 != null && !Replay.active()) {
         for (int i = 0; i < this.commands.size(); i++) {
            QuickCommands.Command c = this.commands.get(i);
            String text = c.text.get().trim();
            if (c.key.get() == code && !text.isEmpty()) {
               this.send(mc, text, System.currentTimeMillis());
               return;
            }
         }
      }
   }

   private void send(Minecraft mc, String text, long now) {
      if (now - this.lastMillis >= 1000L || now < this.lastMillis) {
         this.lastMillis = now;
         if (this.testSent != null) {
            this.testSent.add(text);
         } else {
            mc.f_28235293.m_20387035().m_23422763(text);
            mc.f_28396371.m_52386447(text);
         }
      }
   }

   @Override
   public void save(JsonObject out) {
      super.save(out);
      JsonArray list = new JsonArray();

      for (QuickCommands.Command c : this.commands) {
         JsonObject o = new JsonObject();
         o.add("key", c.key.toJson());
         o.add("text", c.text.toJson());
         list.add(o);
      }

      out.add("commands", list);
   }

   @Override
   public void load(JsonObject in) {
      super.load(in);
      this.read(in);
   }

   @Override
   public void apply(JsonObject in) {
      super.apply(in);
      if (this.read(in)) {
         this.changed();
      }
   }

   private boolean read(JsonObject in) {
      List<QuickCommands.Command> list = this.list(in);
      if (list == null) {
         return false;
      } else {
         this.commands.clear();
         this.commands.addAll(list);
         return true;
      }
   }

   private List<QuickCommands.Command> list(JsonObject in) {
      JsonElement list = in.get("commands");
      if (list != null && list.isJsonArray()) {
         List<QuickCommands.Command> out = new ArrayList<>();

         for (JsonElement e : list.getAsJsonArray()) {
            if (e.isJsonObject()) {
               QuickCommands.Command c = this.create("", 0);
               c.key.load(e.getAsJsonObject().get("key"));
               c.text.load(e.getAsJsonObject().get("text"));
               out.add(c);
            }
         }

         return out;
      } else {
         return null;
      }
   }

   @Override
   public List<String> sent(JsonObject state) {
      List<String> out = new ArrayList<>();
      List<QuickCommands.Command> list = this.list(state);

      for (QuickCommands.Command c : (Iterable<QuickCommands.Command>)list == null ? List.<QuickCommands.Command>of() : list) {
         String text = c.text.get().trim();
         if (c.key.get() != 0 && !text.isEmpty()) {
            out.add(C_76792751.m_24794391(c.key.get()) + ": " + text);
         }
      }

      return out;
   }

   @Override
   public void keepSent(JsonObject state, JsonObject from) {
      state.add("commands", from.get("commands"));
   }

   @Override
   public void resetSettings() {
      super.resetSettings();
      if (!this.commands.isEmpty()) {
         this.commands.clear();
         this.changed();
      }
   }

   public static final class Command {
      public final KeySetting key = new KeySetting("key", "Key", 0);
      public final TextSetting text = new TextSetting("text", "Message", "", 100).chat();
   }

   public static final class Preset {
      public final String name;
      public final String text;

      Preset(String name, String text) {
         this.name = name;
         this.text = text;
      }
   }
}
