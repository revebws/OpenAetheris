package dev.aetheris.mc189.uitest;

import com.google.gson.JsonPrimitive;
import com.mojang.authlib.GameProfile;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.HitSignal;
import dev.aetheris.mc189.features.KillEffect;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.modules.HeightLimitHud;
import dev.aetheris.mc189.modules.PvpModules;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_66561723;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_88708284;

final class KillAndHeightChecks {
   private static final int OTHER = -7331;
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private C_54810664 other;
   private int before;
   private C_30593188 sidebar;

   KillAndHeightChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.kills();
      this.height();
   }

   private void step(UiTestController.Step r) {
      this.t.steps.add(r);
   }

   private void line(String text) {
      this.mc.f_28396371.f_92520382.m_21987675(new C_47185453(new C_69136080(text)));
   }

   private void kills() {
      KillEffect module = Features.KILL_EFFECT;
      this.step(() -> {
         this.mc.m_52715402(null);
         module.resetSettings();
         module.volume.set(0.0);
         this.mc.f_28396371.f_80130373 = this.mc.f_28396371.f_74900774 = 0.0F;
         this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = 5.0F;
         this.t.waitTicks(5);
      });
      this.step(() -> {
         this.come();
         module.setEnabled(false);
         this.hit();
         this.line("Somebody was killed by " + this.mc.f_28396371.m_98997855() + ".");
         this.t.check("Kill Effect: nothing while it is off", module.shown() == this.before, module.shown() - this.before + "");
         module.setEnabled(true);
         this.line("Somebody was killed by " + this.mc.f_28396371.m_98997855() + ".");
         this.t.check("Kill Effect: nothing for somebody the player has not hit", module.shown() == this.before, module.shown() - this.before + "");
         this.hit();
         this.line("Somebody: " + this.mc.f_28396371.m_98997855());
         this.line("Somebody was killed by Third.");
         this.t.check("Kill Effect: nothing when another player did it", module.shown() == this.before, module.shown() - this.before + "");
      });

      for (KillEffect.Effect e : KillEffect.Effect.values()) {
         this.step(() -> {
            this.come();
            module.effect.set(e);
            this.hit();
            this.line("§cSomebody §7was thrown off a cliff by §a" + this.mc.f_28396371.m_98997855() + "§7. §bFINAL KILL!");
            this.t.check("Kill Effect: " + e + ", with the server's line", module.shown() == this.before + 1, module.shown() - this.before + "");
            this.line("Somebody was killed by " + this.mc.f_28396371.m_98997855() + ".");
            this.t.check("Kill Effect: once for one kill", module.shown() == this.before + 1, module.shown() - this.before + "");
            this.t.waitTicks(2);
         });
         this.step(() -> this.t.shot("uitest-126-kill-" + e.name().toLowerCase(Locale.ROOT) + ".png"));
         this.step(() -> this.t.waitTicks(25));
      }

      this.step(() -> {
         this.come();
         this.hit();
         this.other.m_40441167(0.0F);
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Kill Effect: also with the end of the health", module.shown() == this.before + 1, module.shown() - this.before + "");
         this.mc.f_26407825.m_89704395(-7331);
         module.resetSettings();
         module.setEnabled(false);
      });
   }

   private void come() {
      if (this.other != null) {
         this.mc.f_26407825.m_89704395(-7331);
      }

      this.other = new C_54810664(this.mc.f_26407825, new GameProfile(new UUID(5L, 6L), "Somebody"));
      this.other.m_03000503(this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941 + 4.0, 180.0F, 0.0F);
      this.mc.f_26407825.m_34714727(-7331, this.other);
      this.before = Features.KILL_EFFECT.shown();
   }

   private void hit() {
      HitSignal.attacked(this.other);
   }

   private void shows(HeightLimitHud hud, String format, Supplier<String> text) {
      this.step(() -> {
         hud.getSettings().stream().filter(s -> s.getId().equals("show")).forEach(s -> s.load(new JsonPrimitive(format)));
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Height Limit: " + format, hud.shown().equals(text.get()), hud.shown());
         this.t.shotAfter("uitest-127-" + format.toLowerCase(Locale.ROOT) + ".png", 3);
      });
   }

   private void height() {
      HeightLimitHud hud = PvpModules.heightLimit();
      C_32594356[] at = new C_32594356[1];
      this.step(() -> {
         Servers.testHypixel = true;

         try {
            Files.deleteIfExists(AetherisCore.get().config.getFile().toAbsolutePath().getParent().resolve("height-limits.json"));
         } catch (IOException var3) {
            this.t.check("the file of the run before can be deleted", false, var3.toString());
         }

         hud.getSettings().forEach(Setting::reset);
         hud.setEnabled(true);
         this.t.waitTicks(5);
      });
      this.step(
         () -> {
            this.t
               .check(
                  "Height Limit: not known at first, the player's own height instead",
                  hud.limit() < 0 && hud.shown().equals("Height " + new C_32594356(this.mc.f_28396371).m_62825721()),
                  hud.limit() + ", " + hud.shown()
               );
            at[0] = new C_32594356(this.mc.f_28396371).m_78204897(2, 11, 0);
            this.line("Build height limit reached!");
            this.t.check("Height Limit: the line alone says nothing", hud.limit() < 0, hud.limit() + "");
            hud.placing(this.mc, new C_88708284(C_53524147.f_06064716), at[0].m_23145905(), C_28786548.f_59813843);
            this.line("Somebody: height limit?");
            hud.placing(this.mc, new C_88708284(C_53524147.f_06064716), at[0], C_28786548.f_59813843);
            this.line("§cBuild height limit reached!");
            this.t.waitTicks(3);
         }
      );
      this.step(() -> {
         this.t.check("Height Limit: learned from the block the server refuses", hud.limit() == at[0].m_62825721(), hud.limit() + " for " + at[0].m_62825721());
         this.t.check("Height Limit: the limit and the blocks left", hud.shown().equals("Height limit " + at[0].m_62825721() + " (11 left)"), hud.shown());
         this.t.shotAfter("uitest-127-height-limit.png", 3);
      });
      this.shows(hud, "HEIGHT_LEFT", () -> "Height " + new C_32594356(this.mc.f_28396371).m_62825721() + " (11 left)");
      this.shows(hud, "HEIGHT", () -> "Height " + new C_32594356(this.mc.f_28396371).m_62825721() + " / " + at[0].m_62825721());
      this.step(() -> hud.getSettings().forEach(Setting::reset));
      this.step(() -> {
         C_73166169 board = this.mc.f_26407825.m_63054104();
         this.sidebar = board.m_33408372("uitest_map", C_66561723.f_36934639);
         this.sidebar.m_54775007("BED WARS");
         board.m_82461954("Map: §aUitest", this.sidebar).m_75787907(1);
         board.m_17466462(1, this.sidebar);
         this.t.waitTicks(25);
      });
      this.step(() -> {
         this.t.check("Height Limit: kept for the map the sidebar names", hud.limit() == at[0].m_62825721(), hud.limit() + "");
         hud.setEnabled(false);
         hud.setEnabled(true);
         this.t.waitTicks(25);
      });
      this.step(() -> {
         this.t.check("Height Limit: known from the start the next time", hud.limit() == at[0].m_62825721(), hud.limit() + "");
         C_32594356 ground = new C_32594356(this.mc.f_28396371).m_23145905();
         hud.placing(this.mc, new C_88708284(C_53524147.f_06064716), ground, C_28786548.f_59813843);
         this.line("Build height limit reached!");
         this.t.waitTicks(3);
      });
      this.step(() -> {
         this.t.check("Height Limit: the lower one counts", hud.limit() == new C_32594356(this.mc.f_28396371).m_62825721(), hud.limit() + "");
         this.t.shotAfter("uitest-127b-height-limit-reached.png", 3);
      });
      this.step(() -> {
         this.mc.f_26407825.m_63054104().m_17466462(1, null);
         this.mc.f_26407825.m_63054104().m_03546530(this.sidebar);
         hud.getSettings().forEach(Setting::reset);
         hud.setEnabled(false);
         Servers.testHypixel = false;
      });
   }
}
