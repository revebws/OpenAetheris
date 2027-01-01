package dev.aetheris.mc189.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aetheris.users.PlayerCard;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeoutException;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_87604186;

public final class SkinService {
   private static final String PROFILE = "https://api.minecraftservices.com/minecraft/profile";
   private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Aetheris skins");
      t.setDaemon(true);
      return t;
   });

   private SkinService() {
   }

   public static boolean signedIn() {
      String t = Minecraft.m_20213497().m_69521290().m_50076801();
      return t != null && t.length() > 20;
   }

   public static CompletableFuture<SkinService.Profile> profile() {
      return async(who -> parse(send(who, "GET", "https://api.minecraftservices.com/minecraft/profile", null, null)));
   }

   public static CompletableFuture<SkinService.Profile> upload(File png, boolean slim) {
      return async(
         who -> {
            byte[] image = Files.readAllBytes(png.toPath());
            String boundary = "aetheris" + UUID.randomUUID().toString().replace("-", "");
            ByteArrayOutputStream body = new ByteArrayOutputStream(image.length + 512);
            String head = "--"
               + boundary
               + "\r\nContent-Disposition: form-data; name=\"variant\"\r\n\r\n"
               + (slim ? "slim" : "classic")
               + "\r\n--"
               + boundary
               + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"skin.png\"\r\nContent-Type: image/png\r\n\r\n";
            body.write(head.getBytes(StandardCharsets.UTF_8));
            body.write(image);
            body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
            return parse(
               send(who, "POST", "https://api.minecraftservices.com/minecraft/profile/skins", "multipart/form-data; boundary=" + boundary, body.toByteArray())
            );
         }
      );
   }

   public static CompletableFuture<SkinService.Profile> cape(String capeId) {
      return async(
         who -> {
            if (capeId == null) {
               return parse(send(who, "DELETE", "https://api.minecraftservices.com/minecraft/profile/capes/active", null, null));
            } else {
               JsonObject o = new JsonObject();
               o.addProperty("capeId", capeId);
               return parse(
                  send(
                     who,
                     "PUT",
                     "https://api.minecraftservices.com/minecraft/profile/capes/active",
                     "application/json",
                     o.toString().getBytes(StandardCharsets.UTF_8)
                  )
               );
            }
         }
      );
   }

   public static CompletableFuture<File> download(String url, File into) {
      return async(who -> {
         if (!url.startsWith("https://textures.minecraft.net/") && !url.startsWith("http://textures.minecraft.net/")) {
            throw new SkinService.SkinException("That skin is not on textures.minecraft.net.");
         } else {
            HttpURLConnection c = (HttpURLConnection)new URL(url.replace("http://", "https://")).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(15000);
            if (c.getResponseCode() != 200) {
               throw new SkinService.SkinException("The skin could not be downloaded (HTTP " + c.getResponseCode() + ").");
            } else {
               File tmp = new File(into.getPath() + ".part");

               try (InputStream in = c.getInputStream()) {
                  Files.copy(in, tmp.toPath(), StandardCopyOption.REPLACE_EXISTING);
               }

               Files.move(tmp.toPath(), into.toPath(), StandardCopyOption.REPLACE_EXISTING);
               return into;
            }
         }
      });
   }

   public static CompletableFuture<PlayerCard> card() {
      UUID id = Minecraft.m_20213497().m_69521290().m_57854410().getId();
      return signedIn() && id != null && id.version() == 4 ? async(who -> {
         try {
            return PlayerCard.read(id, send(who, "POST", "https://api.minecraftservices.com/player/certificates", "application/json", new byte[0]));
         } catch (GeneralSecurityException var3) {
            throw new IOException(var3.getMessage());
         }
      }) : CompletableFuture.completedFuture(null);
   }

   public static String account() {
      return id(Minecraft.m_20213497().m_69521290());
   }

   private static String id(C_87604186 session) {
      return String.valueOf(session.m_27174212()).replace("-", "").toLowerCase(Locale.ROOT);
   }

   private static <T> CompletableFuture<T> async(SkinService.Call<T> call) {
      CompletableFuture<T> f = new CompletableFuture<>();
      String who = account();
      IO.execute(() -> {
         try {
            f.complete(call.run(who));
         } catch (Throwable var4) {
            f.completeExceptionally(var4);
         }
      });
      return f;
   }

   private static String send(String who, String method, String url, String type, byte[] body) throws IOException {
      C_87604186 session = Minecraft.m_20213497().m_69521290();
      if (!who.equals(id(session))) {
         throw new SkinService.SkinException("Another account is signed in now.");
      } else {
         String token = session.m_50076801();
         if (token != null && token.length() > 20) {
            SkinService.Reply r = once(method, url, type, body, token);
            if (r.status == 401 && who.equals(account())) {
               String renewed = renewed(AccountManager.get().renewCurrentToken());
               if (renewed != null) {
                  r = once(method, url, type, body, renewed);
               }
            }

            if (r.status == 200) {
               return r.body;
            } else if (r.status == 401) {
               throw new SkinService.SkinException("Minecraft services refused the session. Sign in to this account again in the launcher.");
            } else if (r.status == 429) {
               throw new SkinService.SkinException("Too many skin changes. Try again in a minute.");
            } else if (r.status == 400) {
               throw new SkinService.SkinException("Minecraft services did not accept that image. Skins are 64 x 64 or 64 x 32 PNG files.");
            } else {
               throw new SkinService.SkinException("Minecraft services answered HTTP " + r.status + ".");
            }
         } else {
            throw new SkinService.SkinException("Sign in with a Microsoft account to change skins.");
         }
      }
   }

   static String renewed(CompletableFuture<String> asked) throws SkinService.SkinException {
      try {
         return asked.get();
      } catch (ExecutionException var2) {
         if (var2.getCause() instanceof TimeoutException) {
            throw new SkinService.SkinException("The launcher did not answer. Try again.");
         } else {
            return null;
         }
      } catch (InterruptedException var3) {
         return null;
      }
   }

   private static SkinService.Reply once(String method, String url, String type, byte[] body, String token) throws IOException {
      HttpURLConnection c = (HttpURLConnection)new URL(url).openConnection();
      c.setRequestMethod(method);
      c.setConnectTimeout(8000);
      c.setReadTimeout(20000);
      c.setRequestProperty("Authorization", "Bearer " + token);
      c.setRequestProperty("Accept", "application/json");
      if (body != null) {
         c.setDoOutput(true);
         c.setRequestProperty("Content-Type", type);
         c.setFixedLengthStreamingMode(body.length);

         try (OutputStream out = c.getOutputStream()) {
            out.write(body);
         }
      }

      SkinService.Reply r = new SkinService.Reply();
      r.status = c.getResponseCode();
      InputStream in = r.status < 400 ? c.getInputStream() : c.getErrorStream();
      if (in != null) {
         try (InputStream s = in) {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];

            int n;
            while ((n = s.read(buf)) > 0) {
               b.write(buf, 0, n);
            }

            r.body = new String(b.toByteArray(), StandardCharsets.UTF_8);
         }
      }

      return r;
   }

   static SkinService.Profile parse(String json) throws SkinService.SkinException {
      SkinService.Profile p = new SkinService.Profile();

      JsonObject o;
      try {
         o = new JsonParser().parse(json).getAsJsonObject();
      } catch (RuntimeException var9) {
         throw new SkinService.SkinException("Minecraft services sent an unexpected answer.");
      }

      if (o.has("name")) {
         p.name = o.get("name").getAsString();
      }

      for (JsonElement el : o.has("skins") ? o.getAsJsonArray("skins") : new JsonArray()) {
         JsonObject s = el.getAsJsonObject();
         if (s.has("state") && "ACTIVE".equals(s.get("state").getAsString())) {
            p.skinUrl = s.has("url") ? s.get("url").getAsString() : null;
            p.slim = s.has("variant") && "SLIM".equalsIgnoreCase(s.get("variant").getAsString());
         }
      }

      for (JsonElement elx : o.has("capes") ? o.getAsJsonArray("capes") : new JsonArray()) {
         JsonObject s = elx.getAsJsonObject();
         SkinService.Cape c = new SkinService.Cape();
         c.id = s.get("id").getAsString();
         c.alias = s.has("alias") ? s.get("alias").getAsString().replace('_', ' ') : "Cape";
         c.url = s.has("url") ? s.get("url").getAsString() : null;
         c.active = s.has("state") && "ACTIVE".equals(s.get("state").getAsString());
         p.capes.add(c);
      }

      return p;
   }

   private interface Call<T> {
      T run(String var1) throws IOException;
   }

   public static final class Cape {
      public String id;
      public String alias;
      public String url;
      public boolean active;
   }

   public static final class Profile {
      public String name = "";
      public String skinUrl;
      public boolean slim;
      public final List<SkinService.Cape> capes = new ArrayList<>();
   }

   private static final class Reply {
      int status;
      String body = "";
   }

   public static final class SkinException extends IOException {
      SkinException(String message) {
         super(message);
      }
   }
}
