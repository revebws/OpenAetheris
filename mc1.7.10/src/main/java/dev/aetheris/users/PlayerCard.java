package dev.aetheris.users;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import java.util.Base64.Encoder;

public final class PlayerCard {
   public static final String ADDRESS = "https://api.minecraftservices.com/player/certificates";
   public final UUID account;
   public final long until;
   private final byte[] publicKey;
   private final byte[] mark;
   private final PrivateKey secret;

   public PlayerCard(UUID account, long until, byte[] publicKey, byte[] mark, PrivateKey secret) {
      this.account = account;
      this.until = until;
      this.publicKey = publicKey;
      this.mark = mark;
      this.secret = secret;
   }

   public static PlayerCard read(UUID account, String answer) throws GeneralSecurityException {
      try {
         JsonObject o = new JsonParser().parse(answer).getAsJsonObject();
         JsonObject pair = o.getAsJsonObject("keyPair");
         PrivateKey secret = KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(pem(pair.get("privateKey").getAsString())));
         return new PlayerCard(
            account,
            Instant.parse(o.get("expiresAt").getAsString()).toEpochMilli(),
            pem(pair.get("publicKey").getAsString()),
            Base64.getDecoder().decode(o.get("publicKeySignatureV2").getAsString()),
            secret
         );
      } catch (GeneralSecurityException | RuntimeException var5) {
         throw new GeneralSecurityException("not a card");
      }
   }

   private static byte[] pem(String text) {
      return Base64.getMimeDecoder().decode(text.replaceAll("-----[A-Z ]+-----", ""));
   }

   String hello(String nonce, boolean shown) throws GeneralSecurityException {
      String id = plain(this.account);
      Signature s = Signature.getInstance("SHA256withRSA");
      s.initSign(this.secret);
      s.update(("aetheris users 1\n" + nonce + "\n" + id).getBytes(StandardCharsets.UTF_8));
      Encoder b = Base64.getEncoder();
      JsonObject o = new JsonObject();
      o.addProperty("type", "me");
      o.addProperty("uuid", id);
      o.addProperty("until", this.until);
      o.addProperty("key", b.encodeToString(this.publicKey));
      o.addProperty("mark", b.encodeToString(this.mark));
      o.addProperty("proof", b.encodeToString(s.sign()));
      o.addProperty("shown", shown);
      return o.toString();
   }

   static String plain(UUID id) {
      return id.toString().replace("-", "");
   }
}
