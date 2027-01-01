package dev.aetheris.mc189.account;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_87604186;

public final class AccountManager {
   private static final AccountManager INSTANCE = new AccountManager();
   private final Minecraft mc = Minecraft.m_20213497();
   private final LauncherLink link = new LauncherLink();
   private List<AccountManager.Entry> accounts = Collections.emptyList();
   private boolean loaded;
   private boolean loading;
   private String busyId;
   private AccountManager.SignIn signIn;
   private String message = "";
   private boolean messageIsError;
   private int version;

   private AccountManager() {
      this.link.onEvent(e -> this.mc.m_78135006(() -> {
         if (this.signIn != null && "signin".equals(str(e, "event"))) {
            this.signIn.step = str(e, "step");
            if (e.has("url")) {
               this.signIn.url = str(e, "url");
            }

            if (e.has("code")) {
               this.signIn.code = str(e, "code");
            }

            this.changed();
         }
      }));
   }

   public static AccountManager get() {
      return INSTANCE;
   }

   public boolean available() {
      return LauncherLink.available();
   }

   public int version() {
      return this.version;
   }

   public List<AccountManager.Entry> accounts() {
      return this.accounts;
   }

   public boolean isLoaded() {
      return this.loaded;
   }

   public boolean isLoading() {
      return this.loading;
   }

   public AccountManager.SignIn signIn() {
      return this.signIn;
   }

   public boolean isSwitching(AccountManager.Entry e) {
      return e.id.equals(this.busyId);
   }

   public boolean isBusy() {
      return this.busyId != null || this.signIn != null;
   }

   public String message() {
      return this.message;
   }

   public boolean messageIsError() {
      return this.messageIsError;
   }

   public boolean isCurrent(AccountManager.Entry e) {
      C_87604186 s = this.mc.m_69521290();
      return e.name.equalsIgnoreCase(s.m_46001946()) && e.uuid.replace("-", "").equalsIgnoreCase(s.m_27174212().replace("-", ""));
   }

   private void changed() {
      this.version++;
   }

   private void say(String text, boolean error) {
      this.message = text;
      this.messageIsError = error;
      this.changed();
   }

   public void refresh() {
      if (this.available() && !this.loading) {
         this.loading = true;
         this.changed();
         this.request("list", null, r -> {
            this.loading = false;
            this.loaded = true;
            List<AccountManager.Entry> list = new ArrayList<>();

            for (JsonElement el : r.getAsJsonArray("accounts")) {
               list.add(new AccountManager.Entry(el.getAsJsonObject()));
            }

            this.accounts = list;
            this.changed();
         }, () -> {
            this.loading = false;
            this.loaded = true;
         });
      }
   }

   public void use(AccountManager.Entry e) {
      if (this.busyId == null) {
         this.busyId = e.id;
         this.changed();
         JsonObject args = new JsonObject();
         args.addProperty("account", e.id);
         args.addProperty("select", true);
         this.request("session", args, r -> {
            this.busyId = null;
            this.apply(str(r, "name"), str(r, "uuid"), str(r, "token"), str(r, "type"));
            boolean inWorld = this.mc.f_26407825 != null;
            this.say(inWorld ? "Signed in as " + e.name + ". Rejoin to play as " + e.name + "." : "Signed in as " + e.name + ".", false);
         }, () -> this.busyId = null);
      }
   }

   public CompletableFuture<String> renewCurrentToken() {
      C_87604186 s = this.mc.m_69521290();
      CompletableFuture<String> out = new CompletableFuture<>();
      AccountManager.Entry cur = null;

      for (AccountManager.Entry e : this.accounts) {
         if (e.microsoft && this.isCurrent(e)) {
            cur = e;
         }
      }

      if (cur != null && this.available()) {
         JsonObject args = new JsonObject();
         args.addProperty("account", cur.id);
         args.addProperty("select", false);
         this.link.call("session", args).whenComplete((r, t) -> {
            if (t instanceof TimeoutException) {
               out.completeExceptionally(t);
            } else if (t == null && r != null && r.get("ok").getAsBoolean()) {
               String token = str(r, "token");
               this.mc.m_78135006(() -> {
                  if (this.mc.m_69521290().m_46001946().equals(s.m_46001946())) {
                     this.apply(str(r, "name"), str(r, "uuid"), token, str(r, "type"));
                  }
               });
               out.complete(token);
            } else {
               out.complete(null);
            }
         });
         return out;
      } else {
         out.complete(null);
         return out;
      }
   }

   public void startSignIn() {
      if (this.signIn == null) {
         this.signIn = new AccountManager.SignIn();
         this.say("", false);
         this.request("signin", null, r -> {
            this.signIn = null;
            AccountManager.Entry added = new AccountManager.Entry(r.getAsJsonObject("account"));
            this.say("Added " + added.name + ".", false);
            this.refresh();
         }, () -> this.signIn = null);
      }
   }

   public void cancelSignIn() {
      if (this.signIn != null) {
         this.link.call("cancel", null);
      }
   }

   public void addOffline(String name, Consumer<Boolean> done) {
      JsonObject args = new JsonObject();
      args.addProperty("name", name);
      this.request("offline", args, r -> {
         this.say("Added " + name + ".", false);
         this.refresh();
         done.accept(true);
      }, () -> done.accept(false));
   }

   public void remove(AccountManager.Entry e) {
      JsonObject args = new JsonObject();
      args.addProperty("account", e.id);
      this.request("remove", args, r -> {
         this.say("Removed " + e.name + ".", false);
         this.refresh();
      }, () -> {});
   }

   private void request(String op, JsonObject args, Consumer<JsonObject> ok, Runnable failed) {
      this.link.call(op, args).whenComplete((r, t) -> this.mc.m_78135006(() -> {
         if (t != null) {
            failed.run();
            this.say(t instanceof TimeoutException ? "The launcher did not answer. Try again." : "The launcher could not be reached.", true);
            AetherisClient.LOGGER.warn("Account service: {} failed", op, t);
         } else if (!r.get("ok").getAsBoolean()) {
            failed.run();
            String code = str(r, "code");
            this.say("Cancelled".equals(code) ? "Sign-in cancelled." : str(r, "error"), !"Cancelled".equals(code));
         } else {
            ok.accept(r);
         }

         this.changed();
      }));
   }

   private void apply(String name, String uuid, String token, String type) {
      ((MinecraftAccessor)this.mc).aetheris$setSession(new C_87604186(name, uuid, token, type));
      Game.forgetOwnProfile(this.mc);
      this.changed();
   }

   public void shutdown() {
      this.link.stop();
   }

   private static String str(JsonObject o, String key) {
      JsonElement e = o.get(key);
      return e != null && !e.isJsonNull() ? e.getAsString() : "";
   }

   public static final class Entry {
      public final String id;
      public final String name;
      public final String uuid;
      public final boolean microsoft;

      Entry(JsonObject o) {
         this.id = AccountManager.str(o, "id");
         this.name = AccountManager.str(o, "name");
         this.uuid = AccountManager.str(o, "uuid");
         this.microsoft = "msa".equals(AccountManager.str(o, "type"));
      }
   }

   public static final class SignIn {
      public String step = "starting";
      public String url;
      public String code;
   }
}
