package dev.aetheris.mc189.gui;

import dev.aetheris.core.RendererChoice;
import dev.aetheris.mc189.arc.RendererStatus;
import dev.aetheris.mc189.perf.RendererStart;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85125467;
import org.lwjgl.LWJGLUtil;

public final class RendererButton extends C_85125467 {
   public static final int WIDTH = 310;
   private final RendererChoice choice = RendererStart.choice();

   public RendererButton(int id, int x, int y) {
      super(id, x, y, 310, 20, "");
      this.refresh();
   }

   private void refresh() {
      this.f_35112386 = "Renderer: " + this.choice.label(RendererStatus.running());
      this.f_89460239 = !this.choice.fixed();
   }

   @Override
   public boolean m_07260289(Minecraft mc, int mouseX, int mouseY) {
      if (!super.m_07260289(mc, mouseX, mouseY)) {
         return false;
      } else {
         this.choice.choose(this.choice.chosen().next(), System.currentTimeMillis());
         this.refresh();
         return true;
      }
   }

   public List<String> help() {
      List<String> out = new ArrayList<>();
      if (this.choice.fixed()) {
         out.add("The launch option -Daetheris.renderer sets the renderer. Without it you can choose here.");
         return out;
      } else {
         out.add("What draws the game. A change counts from the next start, and the launcher shows it too.");
         boolean unchanged = this.choice.chosen().flag.equalsIgnoreCase(this.choice.flag());
         String why = RendererStatus.whyNot();
         if (unchanged && why != null) {
            out.add(this.choice.chosen().label + " could not be used: " + why);
         }

         if (this.choice.chosen() == RendererChoice.Renderer.AUTO) {
            out.add("Automatic takes DirectX 11, or OpenGL if DirectX 11 cannot run on your PC.");
         } else if (this.choice.chosen() == RendererChoice.Renderer.DX12) {
            out.add("DirectX 12 is new. If something looks wrong, go back to DirectX 11. Shader packs run on DirectX 11.");
         } else if (this.choice.chosen() == RendererChoice.Renderer.DX11 && LWJGLUtil.getPlatform() == 1) {
            out.add(
               "DirectX 11 is experimental on Linux and needs a graphics driver with Vulkan 1.3. If something looks wrong, go back to OpenGL. Shader packs run on DirectX 11."
            );
         } else if (this.choice.chosen() == RendererChoice.Renderer.VULKAN) {
            out.add("Vulkan is experimental. If something looks wrong, go back to OpenGL.");
         }

         return out;
      }
   }
}
