package dev.aetheris.mc189.fixes;

import com.mojang.authlib.GameProfile;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.UnaryOperator;
import org.apache.logging.log4j.LogManager;

public final class HeadNames {
   private static final int MOST = 1000;
   private static final Map<String, CompletableFuture<GameProfile>> ASKED = new ConcurrentHashMap<>();
   private static final ExecutorService ASKING = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Aetheris head names");
      t.setDaemon(true);
      return t;
   });

   private HeadNames() {
   }

   public static boolean answered(String name, UnaryOperator<GameProfile> ask) {
      if (name.isEmpty()) {
         return true;
      } else {
         CompletableFuture<GameProfile> answer = ASKED.get(name);
         if (answer == null) {
            if (ASKED.size() >= 1000) {
               ASKED.clear();
            }

            CompletableFuture<GameProfile> question = new CompletableFuture<>();
            if (ASKED.putIfAbsent(name, question) == null) {
               ASKING.execute(() -> question.complete(profile(name, ask)));
            }

            return false;
         } else {
            return answer.isDone();
         }
      }
   }

   public static GameProfile answer(GameProfile named) {
      CompletableFuture<GameProfile> answer = ASKED.get(named.getName());
      if (answer != null && answer.isDone()) {
         GameProfile owner = answer.join();
         if (owner.getId() == null) {
            ASKED.remove(named.getName(), answer);
         }

         return owner;
      } else {
         return null;
      }
   }

   private static GameProfile profile(String name, UnaryOperator<GameProfile> ask) {
      GameProfile named = new GameProfile(null, name);

      try {
         return ask.apply(named);
      } catch (Error | RuntimeException var4) {
         LogManager.getLogger("aetheris").warn("Could not look up the owner of a head", var4);
         return named;
      }
   }
}
