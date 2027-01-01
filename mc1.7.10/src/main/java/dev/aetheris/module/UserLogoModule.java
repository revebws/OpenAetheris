package dev.aetheris.module;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.users.PlayerCard;
import dev.aetheris.users.UserLink;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public abstract class UserLogoModule extends Module {
   public final BooleanSetting nametags = this.add(new BooleanSetting("nametags", "Name tags", true)).describe("The logo in front of the name above a player.");
   public final BooleanSetting tabList = this.add(new BooleanSetting("tablist", "Tab list", true))
      .describe("The logo in front of the name in the list of players.");
   public final BooleanSetting shown = this.add(new BooleanSetting("shown", "Show my logo to others", true))
      .describe(
         "While you are on a server, our site knows that your account plays with Aetheris, and other players with Aetheris see the logo beside your name. It keeps no list of it."
      );
   private final UserLink link = new UserLink(
      System.getProperty("aetheris.users.address", "wss://aetheris.aurorq3.com/api/users"), "Aetheris (+https://aetheris.aurorq3.com)", this::card, this::log
   );
   private UUID me;
   private Set<UUID> pretended;
   private int pretends;

   protected UserLogoModule() {
      super("userlogo", "Aetheris Logo", "Our logo beside the names of players who use Aetheris.", Category.VISUAL, true);
   }

   protected abstract CompletableFuture<PlayerCard> card();

   protected abstract void log(String var1);

   protected final void second(UUID account, UUID me, Collection<UUID> around) {
      this.me = me;
      boolean on = this.isEnabled() && (this.nametags.get() || this.tabList.get() || this.shown.get());
      if (on && account != null && around != null) {
         this.link.play(account, this.shown.get(), around);
      } else {
         this.link.rest(!on);
      }
   }

   public final boolean inTag(UUID player) {
      return this.isEnabled() && this.nametags.get() && this.uses(player);
   }

   public final boolean inTab(UUID player) {
      return this.isEnabled() && this.tabList.get() && this.uses(player);
   }

   private boolean uses(UUID player) {
      return player != null && (player.equals(this.me) || (this.pretended == null ? this.link.has(player) : this.pretended.contains(player)));
   }

   public final int tagState() {
      return this.isEnabled() && this.nametags.get() ? this.link.state() + this.pretends + 1 : 0;
   }

   public final void pretend(Set<UUID> players) {
      this.pretended = players;
      this.pretends++;
   }
}
