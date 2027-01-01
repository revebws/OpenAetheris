package dev.aetheris.mc1710.mixin;

import dev.aetheris.mc1710.PacketWire;
import net.minecraft.unmapped.C_03562565;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_03562565.class})
public abstract class PacketWireMixin implements PacketWire {
   @Unique
   private byte[] aetheris$bytes;

   @Override
   public byte[] aetheris$wire() {
      return this.aetheris$bytes;
   }

   @Override
   public void aetheris$wire(byte[] bytes) {
      this.aetheris$bytes = bytes;
   }
}
