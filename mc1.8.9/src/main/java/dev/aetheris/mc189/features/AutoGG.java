package dev.aetheris.mc189.features;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.core.setting.TextSetting;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.replay.Replay;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class AutoGG extends Module {
   private static final String[] SUMMARY = new String[]{
      "1st killer - ",
      "1st place - ",
      "winner: ",
      "winners: ",
      "winning team: ",
      "winning team - ",
      " - damage dealt - ",
      "1st - ",
      "winner #1 (",
      "top survivors",
      "your overall winstreak"
   };
   private static final long QUIET_MS = 20000L;
   public final TextSetting message = this.add(newMessage()).describe("Sent to everyone in the game (Hypixel's /ac).");
   public final SliderSetting delay = this.add(new SliderSetting("delay", "Delay", 1.0, 0.0, 5.0, 0.5).suffix(" s"))
      .describe("How long after the game ends to send it. Not sent once you have left that game.");
   private long sendAt = -1L;
   private long quietUntil;
   private String lastSent;
   public static boolean testAnyServer;

   public AutoGG() {
      super("autogg", "Auto GG", "Says gg when a Hypixel game ends.", Category.GAMEPLAY, false);
      WorldEnd.onLeave(() -> this.sendAt = -1L);
   }

   public void onChat(Minecraft mc, String unformatted) {
      if (this.isEnabled() && unformatted != null && !Replay.active() && onHypixel(mc)) {
         long now = System.currentTimeMillis();
         if (this.sendAt < 0L && now >= this.quietUntil && isSummary(unformatted)) {
            this.sendAt = now + Math.round(this.delay.get() * 1000.0);
         }
      }
   }

   public void tick(Minecraft mc) {
      if (this.sendAt >= 0L) {
         if (this.isEnabled() && mc.f_28396371 != null && !Replay.active()) {
            long now = System.currentTimeMillis();
            if (now >= this.sendAt) {
               this.sendAt = -1L;
               this.quietUntil = now + 20000L;
               String text = this.message.get().trim();
               if (!text.isEmpty()) {
                  this.lastSent = text;
                  if (!testAnyServer) {
                     mc.f_28396371.m_83442988("/ac " + text);
                  }
               }
            }
         } else {
            this.sendAt = -1L;
         }
      }
   }

   @Override
   public List<String> sent(JsonObject state) {
      String text = message(state);
      return !text.isEmpty() && !text.equals("gg") ? List.of("After a game: /ac " + text) : List.of();
   }

   private static TextSetting newMessage() {
      return new TextSetting("message", "Message", "gg", 32).chat();
   }

   private static String message(JsonObject state) {
      TextSetting read = newMessage();
      JsonElement settings = state.get("settings");
      read.load(settings != null && settings.isJsonObject() ? settings.getAsJsonObject().get("message") : null);
      return read.get().trim();
   }

   @Override
   public void keepSent(JsonObject state, JsonObject from) {
      JsonElement settings = state.get("settings");
      JsonElement own = from.get("settings");
      if (settings != null && settings.isJsonObject() && own != null && own.isJsonObject()) {
         settings.getAsJsonObject().add("message", own.getAsJsonObject().get("message"));
      }
   }

   public boolean waits() {
      return this.sendAt >= 0L;
   }

   public String lastSent() {
      return this.lastSent;
   }

   public void clearForTest() {
      this.sendAt = -1L;
      this.quietUntil = 0L;
      this.lastSent = null;
   }

   public static boolean isSummary(String line) {
      if (!line.isEmpty() && line.charAt(0) == ' ') {
         String s = line.trim().toLowerCase(Locale.ROOT);

         for (String part : SUMMARY) {
            if (s.contains(part)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean onHypixel(Minecraft mc) {
      return testAnyServer || Servers.onHypixel(mc);
   }
}
