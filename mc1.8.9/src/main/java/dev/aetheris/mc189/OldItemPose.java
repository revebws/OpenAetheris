package dev.aetheris.mc189;

import dev.aetheris.mc189.arc.ItemDirect;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_51467731;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_76154632;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_83604618.C_68196853;

public final class OldItemPose {
   private OldItemPose() {
   }

   public static boolean firstPerson(C_35412243 renderer, C_74425583 entity, C_88708284 stack, AnimationsModule a) {
      C_98888256 item = stack.m_23235460();
      boolean flipped = item.m_49298884();
      if (item instanceof C_76154632 ? a.bow.get() : (flipped ? a.rod.get() : a.items.get())) {
         OldItemPose.Kind kind = kind(stack);
         if (kind == OldItemPose.Kind.VANILLA) {
            return false;
         } else {
            if (kind == OldItemPose.Kind.FLAT) {
               if (flipped) {
                  C_37925375.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
               }

               flat();
            } else {
               cube(kind);
            }

            renderer.m_36303312(entity, stack, C_68196853.f_71281597);
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean thirdPerson(C_35412243 renderer, C_74425583 entity, C_88708284 stack, AnimationsModule a, boolean inventory) {
      OldItemPose.Kind kind = kind(stack);
      if (kind == OldItemPose.Kind.VANILLA) {
         return false;
      } else {
         if (entity.m_40164672()) {
            C_37925375.m_36201038(0.0F, -0.203125F, 0.0F);
         }

         C_98888256 item = stack.m_23235460();
         if (kind != OldItemPose.Kind.FLAT) {
            C_37925375.m_36201038(0.0F, 0.1875F, -0.3125F);
            C_37925375.m_51248307(20.0F, 1.0F, 0.0F, 0.0F);
            C_37925375.m_51248307(45.0F, 0.0F, 1.0F, 0.0F);
            C_37925375.m_77345436(-0.375F, -0.375F, 0.375F);
            cube(kind);
         } else {
            if (item instanceof C_76154632) {
               C_37925375.m_36201038(0.0F, 0.125F, 0.3125F);
               C_37925375.m_51248307(-20.0F, 0.0F, 1.0F, 0.0F);
               C_37925375.m_77345436(0.625F, -0.625F, 0.625F);
               C_37925375.m_51248307(-100.0F, 1.0F, 0.0F, 0.0F);
               C_37925375.m_51248307(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (item.m_13425626()) {
               if (item.m_49298884()) {
                  C_37925375.m_51248307(180.0F, 0.0F, 0.0F, 1.0F);
                  C_37925375.m_36201038(0.0F, -0.125F, 0.0F);
               }

               if (a.blockPose.get() && !inventory && blocking(entity, stack)) {
                  C_37925375.m_36201038(0.05F, 0.0F, -0.1F);
                  C_37925375.m_51248307(-50.0F, 0.0F, 1.0F, 0.0F);
                  C_37925375.m_51248307(-10.0F, 1.0F, 0.0F, 0.0F);
                  C_37925375.m_51248307(-60.0F, 0.0F, 0.0F, 1.0F);
               }

               C_37925375.m_36201038(0.0F, 0.1875F, 0.0F);
               C_37925375.m_77345436(0.625F, -0.625F, 0.625F);
               C_37925375.m_51248307(-100.0F, 1.0F, 0.0F, 0.0F);
               C_37925375.m_51248307(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
               C_37925375.m_36201038(0.25F, 0.1875F, -0.1875F);
               C_37925375.m_77345436(0.375F, 0.375F, 0.375F);
               C_37925375.m_51248307(60.0F, 0.0F, 0.0F, 1.0F);
               C_37925375.m_51248307(-90.0F, 1.0F, 0.0F, 0.0F);
               C_37925375.m_51248307(20.0F, 0.0F, 0.0F, 1.0F);
            }

            flat();
         }

         if (!ItemDirect.ON || !ItemDirect.held(renderer, entity, stack, C_68196853.f_71281597)) {
            renderer.m_36303312(entity, stack, C_68196853.f_71281597);
         }

         return true;
      }
   }

   private static boolean blocking(C_74425583 entity, C_88708284 stack) {
      return entity instanceof C_40996800 player && player.m_91163182() > 0 && stack.m_34822152() == C_51467731.f_88008583;
   }

   private static void flat() {
      C_37925375.m_36201038(0.0F, -0.3F, 0.0F);
      C_37925375.m_77345436(1.5F, 1.5F, 1.5F);
      C_37925375.m_51248307(50.0F, 0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(335.0F, 0.0F, 0.0F, 1.0F);
      C_37925375.m_36201038(-0.9375F, -0.0625F, 0.0F);
      C_37925375.m_36201038(0.5F, 0.5F, -0.03125F);
      C_37925375.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
   }

   private static void cube(OldItemPose.Kind kind) {
      C_37925375.m_51248307(kind == OldItemPose.Kind.SOUTH_FRONT_CUBE ? -90.0F : 90.0F, 0.0F, 1.0F, 0.0F);
   }

   private static OldItemPose.Kind kind(C_88708284 stack) {
      C_41102159 model = Minecraft.m_20213497().m_84598725().m_08567970().m_24478184(stack);
      if (model == null || model.m_77851320()) {
         return OldItemPose.Kind.VANILLA;
      } else if (!model.m_39719062()) {
         return OldItemPose.Kind.FLAT;
      } else {
         C_81592558 block = C_81592558.m_39854697(stack.m_23235460());
         if (block != null && block.m_76696200()) {
            return block != C_53524147.f_59963875
                  && block != C_53524147.f_97410861
                  && block != C_53524147.f_05158665
                  && block != C_53524147.f_98076128
                  && block != C_53524147.f_51274940
                  && block != C_53524147.f_81793310
               ? OldItemPose.Kind.CUBE
               : OldItemPose.Kind.SOUTH_FRONT_CUBE;
         } else {
            return OldItemPose.Kind.VANILLA;
         }
      }
   }

   private static enum Kind {
      FLAT,
      CUBE,
      SOUTH_FRONT_CUBE,
      VANILLA;
   }
}
