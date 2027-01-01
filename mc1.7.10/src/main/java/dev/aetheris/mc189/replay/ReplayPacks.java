package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.replay.LookChoice;
import dev.aetheris.replay.PackSet;
import dev.aetheris.replay.PackStore;
import dev.aetheris.replay.PackSwitch;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_14485255;
import net.minecraft.unmapped.C_53553981;
import net.minecraft.unmapped.C_81137139;

public final class ReplayPacks implements PackSwitch.Loader {
   private static ReplayPacks watched;
   private static final long NOTICE_NANOS = 8000000000L;
   private final Minecraft mc;
   private final Runnable refresh;
   private final LookChoice look;
   private final PackSwitch set;
   private final Map<String, C_14485255> servers = new HashMap<>();
   private List<PackSwitch.Ready> asked;
   private List<C_81137139> chosen;
   private List<C_81137139> chosenOwn = List.of();
   private List<UUID> taken = List.of();
   private boolean failed;
   private int ownMissing;
   private boolean settled = true;
   private String notice;
   private long noticeUntil;

   ReplayPacks(Minecraft mc, LookChoice look, PackStore store) {
      this(mc, look, store, mc::m_16950819);
   }

   ReplayPacks(Minecraft mc, LookChoice look, PackStore store, Runnable refresh) {
      this.mc = mc;
      this.refresh = refresh;
      this.look = look;
      this.set = new PackSwitch(this, store::verified);
      if (look.packs() != null) {
         this.choose();
      }
   }

   public static void reload(Consumer<List<C_81137139>> game, List<C_81137139> packs) {
      ReplayPacks r = watched;
      if (r != null && r.chosen != null) {
         r.replaced(game, packs);
      } else {
         try {
            game.accept(packs);
         } catch (RuntimeException var4) {
            ServerPack.loaded(null, List.of());
            throw var4;
         }

         C_81137139 server = Minecraft.m_20213497().m_21067396().m_62006757();
         ServerPack.loaded(packs.contains(server) ? server : null, names());
      }
   }

   private void replaced(Consumer<List<C_81137139>> game, List<C_81137139> packs) {
      List<C_81137139> own = this.selected();

      for (List<C_81137139> tried : new LinkedHashSet<List<C_81137139>>(List.of(this.chosen, this.chosenOwn, own, List.<C_81137139>of()))) {
         List<C_81137139> list = with(packs, own, tried);

         try {
            game.accept(list);
            packs.clear();
            packs.addAll(list);
            this.chosen = tried;
            return;
         } catch (OutOfMemoryError | RuntimeException var8) {
            this.failed = true;
            AetherisClient.LOGGER.warn("Replay: the resource packs could not be loaded", var8);
         }
      }
   }

   static List<C_81137139> with(List<C_81137139> all, List<C_81137139> own, List<C_81137139> chosen) {
      List<C_81137139> out = new ArrayList<>();
      int at = -1;

      for (C_81137139 p : all) {
         if (own.contains(p)) {
            at = at < 0 ? out.size() : at;
         } else {
            out.add(p);
         }
      }

      out.addAll(at < 0 ? out.size() : at, chosen);
      return out;
   }

   private List<C_81137139> selected() {
      C_02398648 repo = this.mc.m_21067396();
      List<C_81137139> out = new ArrayList<>();

      for (C_53553981 e : (Iterable<C_53553981>)repo.m_23972443()) {
         out.add(e.m_76480089());
      }

      if (repo.m_62006757() != null) {
         out.add(repo.m_62006757());
      }

      return out;
   }

   void watch() {
      watched = this;
   }

   void want(PackSet recorded) {
      this.set.want(recorded);
   }

   void choose() {
      this.set.choose(this.look.whole());
   }

   boolean settle() {
      if (this.asked != null) {
         List<PackSwitch.Ready> ready = this.asked;
         this.asked = null;
         this.load(this.look.loaded(names(this.mc), this.set.wanted()), ready);
      }

      boolean ready = this.set.settle();
      if (ready && !this.settled) {
         this.tell(this.set.missing(this.look::off));
      }

      this.settled = ready;
      return ready;
   }

   String notice() {
      return this.notice != null && System.nanoTime() - this.noticeUntil <= 0L ? this.notice : null;
   }

   private void tell(int missing) {
      String now = this.failed
         ? "The game could not load the resource packs."
         : (
            missing > 0
               ? "A resource pack of the server is missing or damaged."
               : (
                  this.ownMissing > 0
                     ? (
                        this.look.packs() == null
                           ? "A resource pack of the recording is not on this PC."
                           : "A resource pack chosen for this recording is missing or damaged."
                     )
                     : null
               )
         );
      if (now != null) {
         this.noticeUntil = System.nanoTime() + 8000000000L;
      }

      this.notice = now;
   }

   @Override
   public void load(List<PackSwitch.Ready> ready) {
      this.asked = List.copyOf(ready);
   }

   @Override
   public boolean busy() {
      return this.asked != null;
   }

   @Override
   public List<UUID> loaded() {
      return this.taken;
   }

   private void load(List<LookChoice.Layer> layers, List<PackSwitch.Ready> ready) {
      List<C_81137139> want = this.packs(layers, ready, true);
      boolean change = !want.equals(this.chosen == null ? this.selected() : this.chosen);
      this.failed = false;
      this.ownMissing = 0;

      for (LookChoice.Layer l : layers) {
         if (l.kind() == LookChoice.Kind.OWN && this.own(l.id()) == null) {
            this.ownMissing++;
         }
      }

      if (change) {
         this.chosen = want;
         this.chosenOwn = this.packs(layers, ready, false);
         this.refresh.run();
      }

      List<UUID> took = new ArrayList<>();

      for (PackSwitch.Ready r : ready) {
         if (this.chosen == want || !change || !layers.contains(new LookChoice.Layer(LookChoice.Kind.SERVER, r.sha1()))) {
            took.add(r.id());
         }
      }

      this.taken = took;
   }

   private List<C_81137139> packs(List<LookChoice.Layer> layers, List<PackSwitch.Ready> ready, boolean withServers) {
      List<C_81137139> out = new ArrayList<>();

      for (LookChoice.Layer l : layers) {
         C_81137139 p = null;
         if (l.kind() == LookChoice.Kind.OWN) {
            p = this.own(l.id());
         } else if (withServers) {
            for (PackSwitch.Ready r : ready) {
               if (r.sha1().equals(l.id())) {
                  p = this.servers.computeIfAbsent(r.sha1(), h -> new C_14485255(r.file()));
               }
            }
         }

         if (p != null) {
            out.add(p);
         }
      }

      return out;
   }

   public List<String> recorded() {
      return LookChoice.base(names(this.mc), this.set.wanted());
   }

   public static List<String> names() {
      return names(Minecraft.m_20213497());
   }

   private static List<String> names(Minecraft mc) {
      List<String> out = new ArrayList<>();

      for (C_53553981 e : (Iterable<C_53553981>)mc.m_21067396().m_23972443()) {
         out.add(e.m_46157105());
      }

      return out;
   }

   private C_81137139 own(String name) {
      C_02398648 repo = this.mc.m_21067396();

      for (List<C_53553981> list : List.of(repo.m_23972443(), repo.m_08797075())) {
         for (C_53553981 e : list) {
            if (e.m_46157105().equals(name)) {
               return e.m_76480089();
            }
         }
      }

      return null;
   }

   public static List<String> shown() {
      ReplayPacks r = watched;
      if (r != null && r.chosen != null) {
         List<String> out = new ArrayList<>();

         for (C_81137139 p : r.chosen) {
            if (!r.servers.containsValue(p)) {
               out.add(p.m_72023005());
            }
         }

         return out;
      } else {
         return null;
      }
   }

   void leave() {
      if (watched == this) {
         watched = null;
         this.asked = null;

         try {
            if (this.chosen != null && !this.chosen.equals(this.selected())) {
               this.refresh.run();
            }
         } finally {
            for (C_14485255 p : this.servers.values()) {
               try {
                  p.close();
               } catch (Exception var11) {
               }
            }

            this.servers.clear();
            List<C_53553981> selected = this.mc.m_21067396().m_23972443();
            Iterator var14 = this.mc.m_21067396().m_08797075().iterator();

            while (true) {
               if (!var14.hasNext()) {
                  ;
               } else {
                  C_53553981 e = (C_53553981)var14.next();
                  if (!selected.contains(e)) {
                     e.m_85146665();
                  }
               }
            }
         }
      }
   }
}
