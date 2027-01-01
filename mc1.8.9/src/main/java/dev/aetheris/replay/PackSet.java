package dev.aetheris.replay;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public record PackSet(List<PackSet.Pack> packs, List<String> own) {
   public static final PackSet EMPTY = new PackSet(List.of());
   private static final int MOST = 256;
   static final int MOST_OWN = 1024;
   private static final Pattern SHA1 = Pattern.compile("[0-9a-f]{40}");

   public PackSet(List<PackSet.Pack> packs, List<String> own) {
      packs = List.copyOf(packs);
      own = own == null ? null : List.copyOf(own);
      this.packs = packs;
      this.own = own;
   }

   public PackSet(List<PackSet.Pack> packs) {
      this(packs, null);
   }

   public static UUID idOf(String sha1) {
      return UUID.nameUUIDFromBytes(sha1.getBytes(StandardCharsets.US_ASCII));
   }

   public static boolean isSha1(String s) {
      return SHA1.matcher(s).matches();
   }

   public void write(RecBuf out) {
      out.var(this.packs.size());

      for (PackSet.Pack p : this.packs) {
         out.i64(p.id.getMostSignificantBits()).i64(p.id.getLeastSignificantBits()).str(p.sha1).u8(p.required ? 1 : 0);
      }

      if (this.own != null) {
         List<String> top = this.own.subList(Math.max(0, this.own.size() - 1024), this.own.size());
         out.var(top.size());
         top.forEach(out::str);
      }
   }

   public static PackSet read(RecIn in) throws IOException {
      int n = in.count(256);
      List<PackSet.Pack> packs = new ArrayList<>(n);

      for (int i = 0; i < n; i++) {
         UUID id = new UUID(in.i64(), in.i64());
         String sha1 = in.str();
         if (!sha1.isEmpty() && !isSha1(sha1)) {
            throw new IOException("the hash of a resource pack is damaged");
         }

         packs.add(new PackSet.Pack(id, sha1, in.u8() != 0));
      }

      if (!in.more()) {
         return new PackSet(packs);
      } else {
         int names = in.count(1024);
         List<String> own = new ArrayList<>(names);

         for (int i = 0; i < names; i++) {
            own.add(in.str());
         }

         return new PackSet(packs, own);
      }
   }

   public record Pack(UUID id, String sha1, boolean required) {
      public Pack(UUID id, String sha1, boolean required) {
         if (!sha1.isEmpty() && !PackSet.isSha1(sha1)) {
            throw new IllegalArgumentException("not a hash");
         } else {
            this.id = id;
            this.sha1 = sha1;
            this.required = required;
         }
      }
   }
}
