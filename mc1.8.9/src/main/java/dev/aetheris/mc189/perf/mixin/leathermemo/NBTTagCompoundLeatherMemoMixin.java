package dev.aetheris.mc189.perf.mixin.leathermemo;

import dev.aetheris.mc189.perf.armor.LeatherMemo;
import java.util.Map;
import net.minecraft.unmapped.C_74087615;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_74087615.class})
public abstract class NBTTagCompoundLeatherMemoMixin implements LeatherMemo.Versioned {
   @Unique
   private int aetheris$version;

   @Override
   public int aetheris$version() {
      return this.aetheris$version;
   }

   @Redirect(
      method = {"read", "setTag", "setByte", "setShort", "setInteger", "setLong", "setFloat", "setDouble", "setString", "setByteArray", "setIntArray"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
      )}
   )
   private Object aetheris$put(Map map, Object key, Object value) {
      this.aetheris$version++;
      return map.put(key, value);
   }

   @Redirect(
      method = {"removeTag"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Map;remove(Ljava/lang/Object;)Ljava/lang/Object;"
      )}
   )
   private Object aetheris$remove(Map map, Object key) {
      this.aetheris$version++;
      return map.remove(key);
   }

   @Redirect(
      method = {"read"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Map;clear()V"
      )}
   )
   private void aetheris$clear(Map map) {
      this.aetheris$version++;
      map.clear();
   }
}
