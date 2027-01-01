package dev.aetheris.mc189.mixin.fixes;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_87711245.class})
public abstract class ContainerMouseKeysMixin {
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
   private void aetheris$mouseKeys(int mouseX, int mouseY, int button, CallbackInfo ci) {
      Minecraft mc = Minecraft.m_20213497();
      int key = button - 100;
      if (button > 1 && mc.f_28396371 != null && key != mc.f_58088711.f_77334082.m_31350030()) {
         if (key == mc.f_58088711.f_09184409.m_31350030()) {
            mc.f_28396371.m_13107648();
            ci.cancel();
         } else if (key == mc.f_58088711.f_53542110.m_31350030()) {
            C_12356698 slot = this.m_06972709(mouseX, mouseY);
            if (slot != null && slot.m_66326040()) {
               this.m_70125770(slot, slot.f_00184299, C_85740840.m_74343108() ? 1 : 0, 4);
               ci.cancel();
            }
         }
      }
   }
}
