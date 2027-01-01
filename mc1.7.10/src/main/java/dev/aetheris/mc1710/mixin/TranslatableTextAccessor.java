package dev.aetheris.mc1710.mixin;

import java.util.List;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({C_52592795.class})
public interface TranslatableTextAccessor {
   @Accessor("children")
   List<C_95231345> aetheris$parts();

   @Invoker("ensureInitialized")
   void aetheris$translate();
}
