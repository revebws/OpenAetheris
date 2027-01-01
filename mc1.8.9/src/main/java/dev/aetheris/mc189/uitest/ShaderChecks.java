package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.gui.ShaderOptionsScreen;
import dev.aetheris.mc189.gui.ShadersScreen;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.mc189.shaders.Shaders;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_63704535;

final class ShaderChecks {
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private long deadline;
   private int lines;

   ShaderChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      ShaderPackShots pictures = new ShaderPackShots(this.t);
      pictures.overworld();
      pictures.back();
      this.t.steps.add(() -> {
         this.mc.m_52715402(new ShadersScreen(null));
         this.t.waitFrames(6);
      });
      this.t.shaderScreenSteps();
      String[] names = Shaders.supported() ? Shaders.folder().toFile().list((folder, name) -> !name.endsWith(".txt")) : null;
      if (names != null && names.length != 0) {
         Arrays.sort((Object[])names);
         this.options(names[0]);
         this.t.steps.add(() -> this.select(names[0]));
         this.t.steps.add(this::active);
         this.again("F3+R", names[0], () -> {
            KeyInjector.down(61);
            KeyInjector.tap(19);
         }, () -> KeyInjector.up(61));
         this.again("/reloadShaders", names[0], () -> {
            this.mc.m_52715402(new C_63704535());
            this.mc.f_70816363.m_06756082("/reloadShaders");
            this.mc.m_52715402(null);
         }, () -> {});
         this.t.steps.add(() -> {
            this.mc.f_58088711.f_63869242 = false;
            Shaders.select("");
            this.t.waitTicks(5);
         });
         new CullEffectChecks(this.t).build();
         pictures.others();
      } else {
         this.t.steps.add(() -> this.t.check("there is a shader pack to look at", false, String.valueOf(Shaders.folder())));
         pictures.others();
      }
   }

   private void options(String pack) {
      this.t.steps.add(() -> {
         this.mc.m_52715402(new ShaderOptionsScreen(null, pack));
         this.deadline = System.nanoTime() + 20000000000L;
      });
      this.t.steps.add(() -> {
         List<String> entries = this.mc.f_70816363 instanceof ShaderOptionsScreen s ? s.testEntries() : null;
         if (entries == null && System.nanoTime() < this.deadline) {
            this.t.again();
         } else {
            this.t.check("the options of " + pack + " are listed", entries != null && !entries.isEmpty(), String.valueOf(entries));
            this.t.shotAfter("uitest-15e-shader-options.png", 12);
         }
      });
      this.t.steps.add(() -> {
         this.mc.m_52715402(null);
         this.t.waitTicks(3);
      });
   }

   private void select(String pack) {
      Shaders.select(pack);
      this.deadline = System.nanoTime() + 75000000000L;
   }

   private void active() {
      if (!Shaders.active() && System.nanoTime() < this.deadline) {
         this.t.again();
      } else {
         this.t.check("the pack draws", Shaders.active(), Shaders.status);
      }
   }

   private void again(String how, String pack, Runnable act, Runnable after) {
      this.t.steps.add(() -> {
         this.lines = this.chat();
         this.deadline = System.nanoTime() + 75000000000L;
         act.run();
         this.t.waitTicks(5);
      });
      this.t
         .steps
         .add(
            () -> {
               after.run();
               this.t
                  .check(
                     how + " reads the pack again", this.chat() > this.lines, this.chat() - this.lines + " lines in the chat, status '" + Shaders.status + "'"
                  );
               this.t.waitMillis(1000L);
            }
         );
      this.t.steps.add(() -> {
         if (!Shaders.status.isEmpty() && System.nanoTime() < this.deadline) {
            this.t.again();
         } else {
            this.t.check("the pack draws after " + how, Shaders.active() && Shaders.selected().equals(pack), "status '" + Shaders.status + "'");
         }
      });
   }

   private int chat() {
      return ((GuiNewChatAccessor)this.mc.f_28235293.m_20387035()).aetheris$lines().size();
   }
}
