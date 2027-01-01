package dev.aetheris.mc189.mixin;

import java.util.List;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_51094326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({C_51094326.class})
public interface GuiNewChatAccessor {
   @Accessor("chatLines")
   List<C_46155730> aetheris$lines();

   @Accessor("drawnChatLines")
   List<C_46155730> aetheris$drawn();

   @Accessor("scrollPos")
   int aetheris$scrollPos();

   @Accessor("scrollPos")
   void aetheris$scrollPos(int var1);
}
