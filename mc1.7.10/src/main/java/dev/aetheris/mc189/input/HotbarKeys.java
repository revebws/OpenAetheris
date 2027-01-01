package dev.aetheris.mc189.input;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.mixin.KeyBindingAccessor;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import org.lwjgl.input.Keyboard;

public final class HotbarKeys {
   private static final int[] CODES = new int[9];
   private static final HotbarKeys.Plan PLAN = new HotbarKeys.Plan();
   private static boolean planned;
   private static int clicksWith = -1;
   private static int after;
   public static int drawn;
   public static int clicked = -1;

   private HotbarKeys() {
   }

   private static boolean plan(Minecraft mc) {
      if (mc.f_70816363 == null && mc.f_28396371 != null && !mc.f_28396371.isSpectator()) {
         ByteBuffer mouse = WaitingInput.mouse();
         ByteBuffer keys = WaitingInput.keys();
         if (mouse != null && keys != null && (mouse.hasRemaining() || keys.hasRemaining())) {
            for (int i = 0; i < CODES.length; i++) {
               CODES[i] = code(mc.f_58088711.f_81621289[i]);
            }

            boolean wheel = Minecraft.m_55160953() - ((MinecraftAccessor)mc).aetheris$lastTickTime() <= 200L
               && !Features.ZOOM.takesWheel()
               && !Features.CHAT.takesWheel();
            read(
               PLAN,
               mc.f_28396371.f_29439708.f_13682807,
               mouse,
               keys,
               WaitingInput.mouseFrame,
               WaitingInput.keyFrame,
               CODES,
               code(mc.f_58088711.f_16700522),
               code(mc.f_58088711.f_49149367),
               code(mc.f_58088711.f_77334082),
               wheel,
               Keyboard.areRepeatEventsEnabled()
            );
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static int code(C_23708450 b) {
      return KeyBindingAccessor.aetheris$byCode().m_27254692(b.m_31350030()) == b ? b.m_31350030() : 0;
   }

   static void read(
      HotbarKeys.Plan p,
      int slot,
      ByteBuffer mouse,
      ByteBuffer keys,
      int[] mouseFrame,
      int[] keyFrame,
      int[] codes,
      int attack,
      int use,
      int pick,
      boolean wheel,
      boolean repeats
   ) {
      int m = 0;
      int k = 0;
      int mice = mouse.remaining() / 22;
      int strokes = keys.remaining() / 18;
      int wheeled = slot;
      int highest = -1;
      int pressed = 0;
      int attacked = -1;
      int used = -1;
      boolean picked = false;
      p.twice = false;

      while (m < mice || k < strokes) {
         int mouseAt = mouse.position() + m * 22;
         int keyAt = keys.position() + k * 18;
         boolean key = m == mice;
         if (!key && k < strokes) {
            long later = mouse.getLong(mouseAt + 14) - keys.getLong(keyAt + 9);
            key = keyFrame[k] != mouseFrame[m] ? keyFrame[k] < mouseFrame[m] : later > 0L || later == 0L && mouse.get(mouseAt + 1) != 0;
         }

         int code = 0;
         if (key) {
            k++;
            if (keys.get(keyAt + 4) != 0 && (repeats || keys.get(keyAt + 17) != 1)) {
               code = keys.getInt(keyAt) & 0xFF;
               code = code == 0 ? keys.getInt(keyAt + 5) + 256 : code;
            }
         } else {
            m++;
            if (mouse.get(mouseAt + 1) != 0) {
               code = mouse.get(mouseAt) - 100;
            }

            int notches = mouse.getInt(mouseAt + 10);
            if (wheel && notches != 0) {
               slot = Math.floorMod(slot - Integer.signum(notches), 9);
               wheeled = Math.floorMod(wheeled - Integer.signum(notches), 9);
            }
         }

         if (code != 0) {
            attacked = code == attack ? slot : attacked;
            used = code == use ? slot : used;
            picked |= code == pick;

            for (int i = 0; i < codes.length; i++) {
               if (codes[i] == code) {
                  p.twice |= (pressed & 1 << i) != 0;
                  pressed |= 1 << i;
                  highest = Math.max(highest, i);
                  slot = i;
               }
            }
         }
      }

      p.last = slot;
      p.atClick = picked ? -1 : (used >= 0 ? used : attacked);
      p.vanilla = highest >= 0 ? highest : wheeled;
   }

   public static void beforeEvents(Minecraft mc) {
      planned = plan(mc);
      clicksWith = -1;
   }

   public static void afterKeys(Minecraft mc) {
      if (planned) {
         planned = false;
         if (mc.f_70816363 == null && mc.f_28396371 != null && mc.f_28396371.f_29439708.f_13682807 == PLAN.vanilla) {
            if (PLAN.twice) {
               for (C_23708450 b : mc.f_58088711.f_81621289) {
                  while (b.m_37810647()) {
                  }
               }
            }

            after = PLAN.last;
            clicksWith = PLAN.atClick >= 0 && !mc.f_28396371.m_14571956() ? PLAN.atClick : after;
            clicked = PLAN.atClick >= 0 ? clicksWith : clicked;
            mc.f_28396371.f_29439708.f_13682807 = clicksWith;
         }
      }
   }

   public static void afterClicks(Minecraft mc) {
      if (clicksWith >= 0 && mc.f_70816363 == null && mc.f_28396371 != null && mc.f_28396371.f_29439708.f_13682807 == clicksWith) {
         mc.f_28396371.f_29439708.f_13682807 = after;
      }

      clicksWith = -1;
   }

   public static int ahead(Minecraft mc) {
      int current = mc.f_28396371 == null ? 0 : mc.f_28396371.f_29439708.f_13682807;
      drawn = mc.getRenderViewEntity() == mc.f_28396371 && plan(mc) ? PLAN.last : current;
      return drawn - current;
   }

   static final class Plan {
      int last;
      int vanilla;
      int atClick;
      boolean twice;
   }
}
