package dev.aetheris.mc189.perf.skin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.diag.FrameCost;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.unmapped.C_07353186;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_97075175;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class HeadProfiles {
   public static final boolean ON = Opt.enabled("headprofile");
   private static final boolean CHECK = Boolean.getBoolean("aetheris.diag.headProfileCheck");
   private static final int MAX_PARTS = 12;
   private static long checks;
   private static long differences;
   private static long reads;
   private static int gate;

   private HeadProfiles() {
   }

   private static boolean usable() {
      if (gate == 0) {
         String other = null;

         try {
            for (Class<?> c : new Class[]{C_74087615.class, C_79370641.class}) {
               for (IMixinInfo mixin : MixinTargets.on(c)) {
                  String name = mixin.getClassName().replace('/', '.');
                  if (!name.startsWith("dev.aetheris.mc189.")) {
                     other = "mixin " + name + " is applied to " + c.getName();
                  }
               }
            }
         } catch (LinkageError | Exception var8) {
            other = "the mixins could not be read: " + var8;
         }

         gate = other == null ? 1 : 2;
         AetherisClient.LOGGER.info("[headprofile] {}", other == null ? "on" : "off: " + other);
      }

      return gate == 1;
   }

   public static GameProfile read(C_74087615 tag) {
      if (FrameCost.rowOn && usable()) {
         HeadProfiles.Owner owner = (HeadProfiles.Owner)tag;
         HeadProfiles.Kept k = owner.aetheris$headProfile();
         if (k != null && k.current()) {
            if (CHECK) {
               check(k.profile, C_07353186.m_90160820(tag));
            }

            return k.profile;
         } else {
            GameProfile profile = C_07353186.m_90160820(tag);
            reads++;
            List<HeadProfiles.Counted> parts = new ArrayList<>(4);
            owner.aetheris$keepHeadProfile(
               profile != null && collect(tag, parts) ? new HeadProfiles.Kept(profile, parts.toArray(new HeadProfiles.Counted[0])) : null
            );
            return profile;
         }
      } else {
         return C_07353186.m_90160820(tag);
      }
   }

   private static boolean collect(C_97075175 tag, List<HeadProfiles.Counted> parts) {
      if (parts.size() == 12) {
         return false;
      } else {
         if (tag instanceof C_74087615 c) {
            parts.add((HeadProfiles.Counted)c);

            for (String key : c.m_02596842()) {
               if (!collectBelow(c.m_66736330(key), parts)) {
                  return false;
               }
            }
         } else if (tag instanceof C_79370641 l) {
            parts.add((HeadProfiles.Counted)l);

            for (int i = 0; i < l.m_89439680(); i++) {
               if (!collectBelow(l.m_49349353(i), parts)) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   private static boolean collectBelow(C_97075175 tag, List<HeadProfiles.Counted> parts) {
      return !(tag instanceof C_74087615) && !(tag instanceof C_79370641) || collect(tag, parts);
   }

   private static boolean same(GameProfile a, GameProfile b) {
      Iterator<Entry<String, Property>> i = a.getProperties().entries().iterator();
      Iterator<Entry<String, Property>> j = b.getProperties().entries().iterator();

      while (i.hasNext() && j.hasNext()) {
         Entry<String, Property> p = i.next();
         Entry<String, Property> q = j.next();
         if (!p.getKey().equals(q.getKey())
            || !p.getValue().getName().equals(q.getValue().getName())
            || !p.getValue().getValue().equals(q.getValue().getValue())
            || !Objects.equals(p.getValue().getSignature(), q.getValue().getSignature())) {
            return false;
         }
      }

      return !i.hasNext() && !j.hasNext();
   }

   private static void check(GameProfile kept, GameProfile fresh) {
      checks++;
      boolean same = fresh != null && kept.equals(fresh) && same(kept, fresh);
      if (!same && differences++ == 0L) {
         AetherisClient.LOGGER.warn("[headprofile] check {}: the kept profile differs", checks);
      }

      if (checks == 1L || checks == 1000L || checks % 100000L == 0L) {
         AetherisClient.LOGGER.info("[headprofile] {} checks, {} differences, {} profiles read", checks, differences, reads);
      }
   }

   public interface Counted {
      int aetheris$writes();
   }

   public static final class Kept {
      private final GameProfile profile;
      private final HeadProfiles.Counted[] parts;
      private final int[] writes;

      private Kept(GameProfile profile, HeadProfiles.Counted[] parts) {
         this.profile = profile;
         this.parts = parts;
         this.writes = new int[parts.length];

         for (int i = 0; i < parts.length; i++) {
            this.writes[i] = parts[i].aetheris$writes();
         }
      }

      private boolean current() {
         for (int i = 0; i < this.parts.length; i++) {
            if (this.parts[i].aetheris$writes() != this.writes[i]) {
               return false;
            }
         }

         return true;
      }
   }

   public interface Owner extends HeadProfiles.Counted {
      HeadProfiles.Kept aetheris$headProfile();

      void aetheris$keepHeadProfile(HeadProfiles.Kept var1);
   }
}
