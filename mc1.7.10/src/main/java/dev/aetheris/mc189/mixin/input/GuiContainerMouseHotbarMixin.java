package dev.aetheris.mc189.mixin.input;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_87711245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_87711245.class})
public abstract class GuiContainerMouseHotbarMixin {
   @Shadow
   private C_12356698 m_06972709(int x, int y) {
      throw new AssertionError();
   }

   @Shadow
   protected abstract void m_70125770(C_12356698 var1, int var2, int var3, int var4);

   @Inject(
      method = {"mouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$mouseHotbar(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
      if (mouseButton > 1) {
         Minecraft mc = Minecraft.m_20213497();
         if (mc.f_28396371 != null && mc.f_28396371.f_29439708.m_54140007() == null) {
            C_12356698 slot = this.m_06972709(mouseX, mouseY);
            if (slot != null) {
               for (int i = 0; i < 9; i++) {
                  if (mouseButton - 100 == mc.f_58088711.f_81621289[i].m_31350030()) {
                     this.m_70125770(slot, slot.f_00184299, i, 2);
                     ci.cancel();
                     return;
                  }
               }
            }
         }
      }
   }
}
