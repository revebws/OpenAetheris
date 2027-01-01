package dev.aetheris.mc189.uitest;

import com.google.gson.JsonObject;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.hud.GuiScales;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.ContainerScale;
import dev.aetheris.module.GuiScaleModule;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_06007608.C_36868821;

abstract class PartChecks {
   static final List<PartChecks.Look> LOOKS = List.of(
      new PartChecks.Look("1", 1280, 960, 1, 0.0),
      new PartChecks.Look("2", 1280, 960, 2, 0.0),
      new PartChecks.Look("3", 1280, 960, 3, 0.0),
      new PartChecks.Look("4", 1280, 960, 4, 0.0),
      new PartChecks.Look("1.5", 1280, 960, 1, 1.5),
      new PartChecks.Look("2.5", 1280, 960, 2, 2.5),
      new PartChecks.Look("start", 854, 480, 0, 0.0),
      new PartChecks.Look("least", 640, 480, 0, 0.0)
   );
   final UiTestController t;
   final Minecraft mc = Minecraft.m_20213497();
   private final Map<Module, JsonObject> modules = new HashMap<>();
   private final C_88708284[] inventory = new C_88708284[40];
   private int guiScale;
   private int width;
   private int height;
   private float yaw;
   private float pitch;
   private long deadline;

   PartChecks(UiTestController t) {
      this.t = t;
   }

   void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   void server(Consumer<C_49202226> what) {
      C_29144146 server = this.mc.m_37046522();
      UUID id = this.mc.f_28396371.m_90846921();
      server.m_78135006(() -> what.accept(server.m_49852985().m_26937057(id)));
   }

   void until(String name, BooleanSupplier holds, Supplier<String> detail) {
      this.step(() -> {
         if (this.deadline == 0L) {
            this.deadline = System.nanoTime() + 3000000000L;
         }

         boolean ok = holds.getAsBoolean();
         if (!ok && System.nanoTime() < this.deadline) {
            this.t.again();
            this.t.waitMillis(50L);
         } else {
            this.deadline = 0L;
            this.t.check(name, ok, ok ? "" : detail.get());
         }
      });
   }

   void prepare(C_36868821 mode) {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.guiScale = this.mc.f_58088711.f_16434998;
         this.width = this.mc.f_31800787;
         this.height = this.mc.f_74192110;
         this.yaw = this.mc.f_28396371.f_80130373;
         this.pitch = this.mc.f_28396371.f_03549461;
         this.mc.f_58088711.f_16434998 = 2;

         for (Module m : this.t.core.modules.getModules()) {
            JsonObject state = new JsonObject();
            m.save(state);
            this.modules.put(m, state);
         }

         for (Module m : this.t.core.modules.getHudModules()) {
            m.setEnabled(false);
         }

         this.server(p -> {
            for (int i = 0; i < this.inventory.length; i++) {
               this.inventory[i] = p.f_29439708.m_87969967(i);
               p.f_29439708.m_33431716(i, null);
            }

            p.f_67740326.m_00582195();
            p.m_51816941(mode);
         });
         this.t.waitTicks(10);
      });
   }

   void restore() {
      this.step(() -> {
         this.mc.m_52715402(null);
         this.server(p -> {
            for (int i = 0; i < this.inventory.length; i++) {
               p.f_29439708.m_33431716(i, this.inventory[i]);
            }

            p.f_67740326.m_00582195();
            p.m_51816941(C_36868821.f_11202516);
         });
         this.modules.forEach(Module::apply);
         this.mc.f_58088711.f_16434998 = this.guiScale;
         this.t.changeResolution(this.width, this.height);
         this.mc.f_58088711.f_33865429 = 0;
         this.mc.f_28396371.f_80130373 = this.yaw;
         this.mc.f_28396371.f_03549461 = this.pitch;
         this.t.waitTicks(10);
      });
   }

   void looks(String name, Runnable open, Predicate<PartChecks.Look> fits) {
      this.looks(name, open, look -> {}, fits);
   }

   void looks(String name, Runnable open, Consumer<PartChecks.Look> use, Predicate<PartChecks.Look> fits) {
      for (PartChecks.Look look : LOOKS) {
         this.step(() -> {
            this.mc.m_52715402(null);
            this.look(look);
            this.t.waitTicks(4);
         });
         this.step(() -> {
            open.run();
            this.t.waitTicks(10);
         });
         this.step(() -> {
            use.accept(look);
            this.t.waitTicks(4);
         });
         this.step(
            () -> {
               this.t
                  .check(
                     name + ": on the screen with look " + look.name,
                     fits.test(look),
                     this.mc.f_31800787 + "x" + this.mc.f_74192110 + ", " + this.mc.f_70816363
                  );
               this.t.shotAfter("uitest-" + name.toLowerCase(Locale.ROOT).replace(' ', '-') + "-look-" + look.name + ".png", 3);
            }
         );
      }

      this.step(() -> {
         this.mc.m_52715402(null);
         this.mc.f_58088711.f_16434998 = 2;
         Features.GUI_SCALE.setEnabled(false);
         this.t.changeResolution(this.width, this.height);
         this.t.waitTicks(4);
      });
   }

   private void look(PartChecks.Look look) {
      this.mc.f_58088711.f_16434998 = look.scale;
      GuiScaleModule scales = Features.GUI_SCALE;
      scales.setEnabled(look.times > 0.0);

      for (GuiScaleModule.Target target : List.of(scales.hotbar, scales.inventory, scales.chest, scales.miscInventory)) {
         target.size.set(look.scale == 1 ? GuiScales.Size.SMALL : GuiScales.Size.MEDIUM);
         target.adjust.setExact(look.times > 0.0 ? Math.log(look.times / look.scale) / Math.log(4.0) : 0.0);
      }

      this.t.changeResolution(look.width, look.height);
   }

   <T extends Setting<?>> T setting(Module m, String id) {
      return (T)m.getSettings().stream().filter(s -> s.getId().equals(id)).findFirst().orElseThrow();
   }

   void point(int[] gui) {
      double f = ContainerScale.pixels(this.mc, this.mc.f_70816363);
      this.t.point((int)((gui[0] + 0.5) * f), (int)((gui[1] + 0.5) * f));
   }

   void type(String text) {
      for (char c : text.toCharArray()) {
         KeyInjector.character(c);
      }
   }

   void ctrl(int key) {
      this.step(() -> {
         KeyInjector.down(29);
         this.t.waitTicks(2);
      });
      this.step(() -> {
         KeyInjector.tap(key);
         this.t.waitTicks(2);
      });
      this.step(() -> {
         KeyInjector.up(29);
         this.t.waitTicks(2);
      });
   }

   record Look(String name, int width, int height, int scale, double times) {
   }
}
