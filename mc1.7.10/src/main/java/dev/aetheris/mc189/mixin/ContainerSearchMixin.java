package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.SearchBar;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_87711245.class})
public abstract class ContainerSearchMixin extends C_85740840 implements SearchBar.Searched {
   @Shadow
   public C_46053237 f_76651046;
   @Shadow
   protected int f_99871233;
   @Shadow
   protected int f_86721753;
   @Shadow
   protected int f_86953664;
   @Unique
   private SearchBar aetheris$search;

   @Override
   public SearchBar aetheris$search() {
      return this.aetheris$search;
   }

   @Inject(
      method = {"initGui"},
      at = {@At("TAIL")}
   )
   private void aetheris$add(CallbackInfo ci) {
      if (this.aetheris$search == null && Features.CONTAINER_SEARCH.searches(this)) {
         this.aetheris$search = new SearchBar(this.f_76651046);
      }

      if (this.aetheris$search != null) {
         this.aetheris$search.create(this.f_11884601);
      }
   }

   @Inject(
      method = {"drawScreen"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerForegroundLayer(II)V"
      )}
   )
   private void aetheris$marks(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
      if (this.aetheris$search != null) {
         this.aetheris$search.drawMarks();
      }
   }

   @Inject(
      method = {"drawScreen"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerForegroundLayer(II)V"
      )}
   )
   private void aetheris$field(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
      if (this.aetheris$search != null) {
         this.aetheris$search.drawField(this.f_86721753, this.f_86953664, this.f_99871233);
      }
   }

   @Inject(
      method = {"keyTyped"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$key(char typed, int key, CallbackInfo ci) {
      if (this.aetheris$search != null && this.aetheris$search.key(typed, key)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"mouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$click(int mouseX, int mouseY, int button, CallbackInfo ci) {
      if (this.aetheris$search != null && this.aetheris$search.click(mouseX, mouseY, button)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"mouseClickMove"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$drag(int mouseX, int mouseY, int button, long since, CallbackInfo ci) {
      if (this.aetheris$search != null && this.aetheris$search.drag()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"mouseReleased"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$release(int mouseX, int mouseY, int button, CallbackInfo ci) {
      if (this.aetheris$search != null && this.aetheris$search.release()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"onGuiClosed"},
      at = {@At("HEAD")}
   )
   private void aetheris$closed(CallbackInfo ci) {
      if (this.aetheris$search != null) {
         this.aetheris$search.closed();
      }
   }
}
