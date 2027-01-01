package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_87711245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_87711245.class})
public interface GuiContainerAccessor {
   @Accessor("guiLeft")
   int aetheris$guiLeft();

   @Accessor("xSize")
   int aetheris$xSize();

   @Accessor("guiTop")
   int aetheris$guiTop();

   @Accessor("ySize")
   int aetheris$ySize();

   @Accessor("theSlot")
   C_12356698 aetheris$hoveredSlot();

   @Accessor("lastClickSlot")
   C_12356698 aetheris$clickedSlot();
}
