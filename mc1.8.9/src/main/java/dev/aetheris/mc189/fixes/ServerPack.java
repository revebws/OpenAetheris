package dev.aetheris.mc189.fixes;

import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.Uninterruptibles;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_50927867;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_71803183;

public final class ServerPack {
   public static final String NOT_THERE = "The server's resource pack could not be downloaded.";

   private ServerPack() {
   }

   public static boolean loaded(File active, File packs, String hash) {
      if (active != null && hash.matches("[a-f0-9]{40}") && active.equals(new File(packs, hash))) {
         try {
            return Hashing.sha1().hashBytes(Files.toByteArray(active)).toString().equals(hash);
         } catch (IOException var4) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static <T> ListenableFuture<T> whenOver(ListenableFuture<T> download, File file, C_71803183 screen, Runnable missing) {
      download.addListener(() -> {
         if (screen != null) {
            screen.m_86381376();
         }

         boolean came;
         try {
            Uninterruptibles.getUninterruptibly(download);
            came = file.isFile();
         } catch (ExecutionException var6) {
            came = false;
         } catch (CancellationException var7) {
            return;
         }

         if (!came) {
            missing.run();
         }
      }, Runnable::run);
      return download;
   }

   public static void tell() {
      Minecraft mc = Minecraft.m_20213497();
      mc.m_78135006(
         () -> {
            if (mc.f_26407825 != null && mc.f_28235293 != null) {
               mc.f_28235293
                  .m_20387035()
                  .m_01836522(
                     new C_69136080("The server's resource pack could not be downloaded.").m_37197707(new C_50927867().m_28212849(C_49122968.f_63112394))
                  );
            }
         }
      );
   }
}
