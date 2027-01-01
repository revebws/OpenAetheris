package dev.aetheris.mc189.mixin;

import java.util.List;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_85740840.class})
public interface GuiScreenAccessor {
   @Accessor("buttonList")
   List<C_85125467> aetheris$getButtonList();

   @Invoker("mouseClicked")
   void aetheris$mouseClicked(int var1, int var2, int var3);

   @Invoker("mouseReleased")
   void aetheris$mouseReleased(int var1, int var2, int var3);
}
