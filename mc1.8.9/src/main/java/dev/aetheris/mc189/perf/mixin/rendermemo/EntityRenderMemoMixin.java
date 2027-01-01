package dev.aetheris.mc189.perf.mixin.rendermemo;

import dev.aetheris.mc189.perf.render.RenderMemo;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_42232651.class})
public abstract class EntityRenderMemoMixin implements RenderMemo.Holder {
   @Unique
   private Object aetheris$renderOwner;
   @Unique
   private Object aetheris$renderKey;
   @Unique
   private Object aetheris$render;

   @Override
   public Object aetheris$renderOwner() {
      return this.aetheris$renderOwner;
   }

   @Override
   public Object aetheris$renderKey() {
      return this.aetheris$renderKey;
   }

   @Override
   public Object aetheris$render() {
      return this.aetheris$render;
   }

   @Override
   public void aetheris$keepRender(Object owner, Object key, Object render) {
      this.aetheris$renderOwner = owner;
      this.aetheris$renderKey = key;
      this.aetheris$render = render;
   }
}
