package dev.aetheris.mc189.uitest;

import dev.aetheris.core.Module;
import dev.aetheris.mc189.gui.AetherisScreen;
import java.io.IOException;
import java.nio.file.Files;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_06007608.C_36868821;

final class ProfileChecks extends PartChecks {
   private static final String NAME = "uitest keys";
   private static final String OTHER = "uitest Keys";
   private static final String COPY = "uitest Keys 2";
   private static final String LONG = "WWWWWWWWWW WWWWWWWWWW WWWWWWWWWW";
   private int jump;
   private Module shown;

   ProfileChecks(UiTestController t) {
      super(t);
   }

   void build() {
      this.prepare(C_36868821.f_11202516);
      this.step(() -> {
         this.clean();
         this.jump = this.mc.f_58088711.f_94470987.m_31350030();
         this.shown = this.t.core.modules.get("cps");
         this.shown.setEnabled(true);
         this.save("uitest keys");
         this.shown.setEnabled(false);
         this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.PROFILES));
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Profiles: without key binds at first, and nothing open below the row",
                  !this.t.core.profiles.hasKeyBinds("uitest keys") && this.t.menu().findRow("Rename") == null,
                  ""
               );
            this.t.clickUi(this.t.menu().profileMorePoint("uitest keys"), 0);
            this.t.waitFrames(3);
         }
      );
      this.click("Include the key binds");
      this.step(() -> this.t.check("Profiles: the switch puts the key binds in", this.t.core.profiles.hasKeyBinds("uitest keys"), ""));
      this.click("Key to load it");
      this.step(() -> {
         KeyInjector.tap(36);
         this.t.waitTicks(3);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Profiles: the key is set",
                  this.t.core.modules.profileKeys.get("uitest keys") == 36,
                  String.valueOf(this.t.core.modules.profileKeys.get("uitest keys"))
               );
            this.t.shotAfter("uitest-97-profile-keys.png", 5);
         }
      );
      this.click("Duplicate");
      this.step(
         () -> this.t
            .check(
               "Profiles: the copy has the next free name and the key binds, but not the key",
               this.t.core.profiles.hasKeyBinds("uitest keys 2") && this.t.core.modules.profileKeys.get("uitest keys 2") == 0,
               ""
            )
      );
      this.click("Name", 1);
      this.step(() -> {
         for (int i = 0; i < "uitest keys".length(); i++) {
            this.t.menu().injectKey('\u0000', 14);
         }

         for (char c : "uitest Keys".toCharArray()) {
            this.t.menu().injectKey(c, 0);
         }

         this.t.waitTicks(2);
      });
      this.click("Rename");
      this.step(
         () -> {
            this.t
               .check(
                  "Profiles: another name, here only another letter's size; the key goes with it",
                  this.t.menu().profileLoadPoint("uitest Keys") != null
                     && this.t.menu().profileLoadPoint("uitest keys") == null
                     && this.t.core.modules.profileKeys.get("uitest Keys") == 36,
                  String.valueOf(this.t.core.modules.profileKeys.with(36))
               );
            this.mc.m_52715402(null);
            this.bind(37);
            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         KeyInjector.tap(36);
         this.t.waitTicks(3);
      });
      this.until(
         "Profiles: the key loads the profile and its key binds",
         () -> this.shown.isEnabled() && this.mc.f_58088711.f_94470987.m_31350030() == this.jump,
         () -> this.shown.isEnabled() + ", jump " + this.mc.f_58088711.f_94470987.m_31350030()
      );
      this.until("Profiles: the key binds are in options.txt", () -> this.options().contains("key_key.jump:" + this.jump), () -> "");
      this.step(() -> this.t.shotAfter("uitest-97b-profile-loaded-by-key.png", 3));
      this.step(
         () -> {
            this.save("uitest Keys 2");
            this.bind(37);
            this.shown.setEnabled(false);

            try {
               this.t.core.profiles.keepKeyBinds("uitest Keys 2", false);
               this.t.core.profiles.choose("uitest Keys 2");
            } catch (IOException var2) {
               this.t.check("Profiles: the second profile loads", false, var2.toString());
            }

            this.t
               .check(
                  "Profiles: a profile without key binds leaves them alone",
                  this.shown.isEnabled() && this.mc.f_58088711.f_94470987.m_31350030() == 37,
                  String.valueOf(this.mc.f_58088711.f_94470987.m_31350030())
               );
            this.bind(this.jump);
            this.clean();
            this.save("WWWWWWWWWW WWWWWWWWWW WWWWWWWWWW");
            this.t.core.modules.profileKeys.set("WWWWWWWWWW WWWWWWWWWW WWWWWWWWWW", 36);
         }
      );
      this.looks("Profiles", () -> this.mc.m_52715402(new AetherisScreen(null, AetherisScreen.Page.PROFILES)), look -> {
         int[] more = this.t.menu().profileMorePoint("WWWWWWWWWW WWWWWWWWWW WWWWWWWWWW");
         if (more == null) {
            return false;
         } else {
            this.t.clickUi(more, 0);
            return true;
         }
      });
      this.step(this::clean);
      this.restore();
   }

   private void click(String label) {
      this.click(label, 0);
   }

   private void click(String label, int n) {
      this.step(() -> {
         int[] p = this.t.menu().rowPoint(label, n);
         if (p == null) {
            this.t.check("Profiles: there is a row " + label, false, "");
         } else {
            this.t.clickUi(p, 0);
            this.t.waitFrames(3);
         }
      });
   }

   private void save(String name) {
      this.t.core.profiles.save(name);
   }

   private void bind(int key) {
      this.mc.f_58088711.f_94470987.m_05281935(key);
      C_23708450.m_95396469();
      this.mc.f_58088711.m_18664673();
   }

   private String options() {
      try {
         return Files.readString(this.mc.f_25803373.toPath().resolve("options.txt"));
      } catch (IOException var2) {
         return "";
      }
   }

   private void clean() {
      for (String name : new String[]{"uitest keys", "uitest keys 2", "uitest Keys", "uitest Keys 2", "WWWWWWWWWW WWWWWWWWWW WWWWWWWWWW"}) {
         try {
            this.t.core.profiles.delete(name);
         } catch (IOException var6) {
            this.t.check("Profiles: " + name + " is removed", false, var6.toString());
         }

         this.t.core.modules.profileKeys.profileDeleted(name);
      }
   }
}
