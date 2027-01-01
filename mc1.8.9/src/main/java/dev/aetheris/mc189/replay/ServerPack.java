package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.mixin.AbstractResourcePackAccessor;
import dev.aetheris.replay.PackSet;
import dev.aetheris.replay.PackStore;
import dev.aetheris.replay.RecBuf;
import dev.aetheris.replay.RecIn;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingStore;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.unmapped.C_81137139;
import net.minecraft.unmapped.C_86148239;

final class ServerPack {
   private static final String CHANNEL = "AE|Packs";
   private static final int PLUGIN_MESSAGE = 63;
   private static final String LEGACY = "legacy";
   private static C_81137139 loaded;
   private static ServerPack now;
   private static List<String> own;
   private final File file;
   private String sha1;

   ServerPack(File file) {
      this.file = file;
   }

   static void loaded(C_81137139 pack, List<String> names) {
      boolean other = pack != loaded;
      if (other || !names.equals(own)) {
         boolean first = own == null;
         own = List.copyOf(names);
         if (!first || other) {
            if (other) {
               loaded = pack;
               now = pack instanceof C_86148239 ? new ServerPack(((AbstractResourcePackAccessor)pack).aetheris$file()) : null;
            }

            Recorder.packs(now, other);
         }
      }
   }

   static ServerPack now() {
      return now;
   }

   static List<String> own() {
      return own == null ? List.of() : own;
   }

   boolean passing() {
      return this.file.getName().equals("legacy");
   }

   synchronized String sha1() {
      if (this.sha1 == null) {
         try {
            this.sha1 = PackStore.sha1(this.file.toPath());
         } catch (IOException var2) {
            AetherisClient.LOGGER.warn("The server's resource pack cannot be read for the recording", var2);
            this.sha1 = "";
         }
      }

      return this.sha1;
   }

   static byte[] record(int type, ServerPack pack, List<String> own) {
      PackSet set = new PackSet(List.of(), own);
      if (pack != null) {
         String sha1 = pack.sha1();
         set = new PackSet(List.of(new PackSet.Pack(PackSet.idOf(sha1), sha1, false)), own);
      }

      RecBuf message = new RecBuf(96).var(63).str("AE|Packs");
      set.write(message);
      return new RecBuf(128).u8(type).blob(message.copy()).copy();
   }

   static PackSet read(byte[] packet) throws IOException {
      RecIn in = new RecIn(new ByteArrayInputStream(packet));
      return in.var() == 63 && in.str().equals("AE|Packs") ? PackSet.read(in) : null;
   }

   void keep(Recording rec, long limit, Consumer<PackStore.Kept> left) {
      PackStore.later(() -> {
         String sha1 = this.sha1();
         if (sha1.isEmpty()) {
            left.accept(PackStore.Kept.MISSING);
         } else if (RecordingStore.needsPack(rec, sha1)) {
            PackStore.Kept kept = this.keep(limit);
            if (kept != PackStore.Kept.YES) {
               left.accept(kept);
            }
         }
      });
   }

   PackStore.Kept keep(long limit) {
      File root = RecordingStore.root();
      return PackStore.beside(root)
         .keep(this.sha1(), this.file.toPath(), PackSet.isSha1(this.file.getName()), size -> RecordingStore.roomForPack(root, limit, size));
   }
}
