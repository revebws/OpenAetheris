package dev.aetheris.mc189.uitest;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

final class Groups {
   static final String ONLY = "aetheris.uitest.only";
   static final String NOT_IN_FRONT = "the game's window was not in front";
   private final List<Groups.Group> list = new ArrayList<>();
   private int now;

   Groups(String only) {
      for (String name : only.split(",")) {
         if (!name.isBlank()) {
            this.list.add(new Groups.Group(name.trim()));
         }
      }

      if (this.list.isEmpty()) {
         this.list.add(new Groups.Group(""));
      }
   }

   boolean several() {
      return this.list.size() > 1;
   }

   String name() {
      return this.list.get(this.now).name;
   }

   void begin() {
      System.setProperty("aetheris.uitest.only", this.name());
      this.list.get(this.now).begun = true;
   }

   void close(long seconds) {
      Groups.Group g = this.list.get(this.now);
      if (g.begun && !g.ended) {
         g.ended = true;
         g.seconds = seconds;
      }
   }

   boolean next() {
      if (this.now + 1 >= this.list.size()) {
         return false;
      } else {
         this.now++;
         return true;
      }
   }

   void checked(boolean ok) {
      if (ok) {
         this.list.get(this.now).passed++;
      } else {
         this.list.get(this.now).failed++;
      }
   }

   void leftAlone() {
      this.list.get(this.now).alone++;
   }

   void skipped(String name, String why) {
      JsonObject o = new JsonObject();
      o.addProperty("name", name);
      o.addProperty("detail", why);
      this.list.get(this.now).skipped.add(o);
      Groups.Group var10000 = this.list.get(this.now);
      var10000.notInFront = var10000.notInFront + (why.equals("the game's window was not in front") ? 1 : 0);
   }

   private static String skipped(int all, int notInFront) {
      return all + " skipped" + (notInFront == 0 ? "" : " (" + notInFront + " OPEN: the game's window was not in front)");
   }

   String skipped() {
      int all = this.list.stream().mapToInt(g -> g.skipped.size()).sum();
      return all == 0 ? "" : ", " + skipped(all, this.list.stream().mapToInt(g -> g.notInFront).sum());
   }

   private static String line(Groups.Group g) {
      String what = g.name.isEmpty() ? "whole self-test" : g.name;
      return !g.begun
         ? what + ": NOT RUN"
         : what
            + ": "
            + g.passed
            + " passed, "
            + g.failed
            + " failed, "
            + skipped(g.skipped.size(), g.notInFront)
            + ", "
            + g.alone
            + " alone (not judged), "
            + (g.ended ? g.seconds + " s" : "NOT FINISHED");
   }

   String line() {
      return line(this.list.get(this.now));
   }

   List<String> lines() {
      return this.list.stream().map(Groups::line).toList();
   }

   JsonArray report() {
      JsonArray out = new JsonArray();

      for (Groups.Group g : this.list) {
         JsonObject o = new JsonObject();
         o.addProperty("name", g.name);
         o.addProperty("state", g.ended ? "ended" : (g.begun ? "running" : "not run"));
         o.addProperty("passed", g.passed);
         o.addProperty("failed", g.failed);
         o.addProperty("alone", g.alone);
         o.addProperty("seconds", g.seconds);
         o.add("skipped", g.skipped);
         out.add(o);
      }

      return out;
   }

   private static final class Group {
      final String name;
      final JsonArray skipped = new JsonArray();
      int passed;
      int failed;
      int alone;
      int notInFront;
      boolean begun;
      boolean ended;
      long seconds;

      Group(String name) {
         this.name = name;
      }
   }
}
