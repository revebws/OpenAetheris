package dev.aetheris.mc189.perf.mixin.tickscene;

import dev.aetheris.mc189.arc.SceneHolder;
import dev.aetheris.mc189.arc.TickScene;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_42232651.class})
public abstract class EntitySceneMixin implements SceneHolder {
   @Unique
   private TickScene.Slot aetheris$scene;

   @Override
   public TickScene.Slot aetheris$sceneSlot() {
      return this.aetheris$scene;
   }

   @Override
   public void aetheris$setSceneSlot(TickScene.Slot slot) {
      this.aetheris$scene = slot;
   }
}
