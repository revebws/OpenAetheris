package dev.aetheris.mc189.replay;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;

public final class ReplayCamera {
   private final Minecraft mc;
   private UUID wanted;
   private String name = "";
   private C_23527099 now;
   private WatchedHand hand;
   private C_42232651 recorded;

   ReplayCamera(Minecraft mc) {
      this.mc = mc;
   }

   public void watch(ReplayCamera.Choice who) {
      this.wanted = who == null ? null : who.id();
      this.name = who == null ? "" : who.name();
      this.place();
   }

   public UUID wanted() {
      return this.wanted;
   }

   public String name() {
      return this.name;
   }

   C_23527099 now() {
      return this.now;
   }

   void place() {
      C_23527099 found = this.mc.f_26407825 != null && this.wanted != null ? this.find() : null;
      C_42232651 eyes = this.mc.getRenderViewEntity();
      if (found == null) {
         if (this.now != null && eyes == this.now) {
            this.look((C_42232651)(this.recorded != null && this.recorded.f_94306729 == this.mc.f_26407825 ? this.recorded : this.mc.f_28396371));
         }

         this.now = null;
         this.hand = null;
         this.recorded = null;
      } else {
         if (eyes != found) {
            if (this.now == null || eyes != this.now) {
               this.recorded = eyes;
            }

            this.look(found);
         }

         boolean other = found != this.now || this.hand == null || this.hand.f_94306729 != this.mc.f_26407825;
         this.now = found;
         if (other) {
            this.hand = new WatchedHand(this.mc, found);
         }

         this.hand.follow();
         if (other) {
            for (int i = 0; i < 6; i++) {
               this.mc.getItemRenderer().m_99321066();
            }
         }
      }
   }

   private void look(C_42232651 eyes) {
      if (eyes != null && eyes != this.mc.getRenderViewEntity()) {
         this.mc.setRenderViewEntity(eyes);
         this.mc.f_48619021.setDisplayListEntitiesDirty();
      }
   }

   private C_23527099 find() {
      if (this.now != null
         && !this.now.f_42219270
         && this.now.f_94306729 == this.mc.f_26407825
         && this.now.m_90846921().equals(this.wanted)
         && this.inWorld(this.now)) {
         return this.now;
      } else {
         C_40996800 p = this.mc.f_26407825.getPlayerEntityByUUID(this.wanted);
         return p instanceof C_23527099 && p != this.mc.f_28396371 ? (C_23527099)p : null;
      }
   }

   private boolean inWorld(C_42232651 e) {
      return this.mc.f_26407825.m_99124674(e.m_27036738()) == e;
   }

   C_57778754 hand() {
      return this.now == null ? null : this.hand;
   }

   void handTick() {
      if (this.hand != null && this.now != null) {
         this.hand.follow();
         this.hand.sway();
      }
   }

   public List<ReplayCamera.Choice> others() {
      List<ReplayCamera.Choice> out = new ArrayList<>();
      if (this.mc.f_26407825 != null) {
         for (C_40996800 p : (Iterable<C_40996800>)this.mc.f_26407825.f_51003174) {
            if (p != this.mc.f_28396371 && p.m_90846921() != null && p.m_90846921().version() != 2 && named(p.m_98997855())) {
               out.add(new ReplayCamera.Choice(p.m_90846921(), p.m_98997855()));
            }
         }
      }

      out.sort((a, b) -> String.CASE_INSENSITIVE_ORDER.compare(a.name(), b.name()));
      return out;
   }

   static boolean named(String name) {
      return name != null
         && !name.isEmpty()
         && name.length() <= 16
         && name.chars().allMatch(c -> c >= 97 && c <= 122 || c >= 65 && c <= 90 || c >= 48 && c <= 57 || c == 95);
   }

   void release() {
      this.wanted = null;
      this.place();
   }

   public record Choice(UUID id, String name) {
   }
}
