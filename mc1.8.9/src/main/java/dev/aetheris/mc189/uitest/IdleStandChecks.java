package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.diag.EntitySnapshot;
import dev.aetheris.mc189.perf.entity.IdleStands;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_15548308;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_61027059.C_95179189;

final class IdleStandChecks {
   private static final int ID = -7700001;
   private static final int TICKS = 14;
   private static final int AFTER_A_MOVE = 260;
   private final Minecraft mc;
   private final IdleStandChecks.Check check;
   private final C_32594356 feet;
   private final List<IdleStandChecks.Touch> touches = new ArrayList<>();

   IdleStandChecks(Minecraft mc, IdleStandChecks.Check check) {
      this.mc = mc;
      this.check = check;
      this.feet = new C_32594356(mc.f_28396371.f_78826675 + 4.0, mc.f_28396371.f_31030949 + 6.0, mc.f_28396371.f_97691941 + 4.0);
      this.touch("a teleport", e -> e.m_12877971(this.feet.m_32364273() + 2.5, this.feet.m_62825721(), this.feet.m_23514936() + 0.5, 0.0F, 0.0F));
      this.touch("a teleport back, turned", e -> e.m_12877971(this.feet.m_32364273() + 0.5, this.feet.m_62825721(), this.feet.m_23514936() + 0.5, 40.0F, 5.0F));
      this.touch("a head turn", e -> e.m_79688606(25.0F));
      this.touch("a synced value that is the same", e -> synced(e, 0, 10, (byte)0));
      this.touch("a synced head rotation", e -> synced(e, 7, 11, new C_15548308(10.0F, 20.0F, 30.0F)));
      this.touch("a value written past the watcher", e -> {
         for (C_95179189 o : e.m_82885919().m_64545226()) {
            if (o.m_34487317() == 12) {
               o.m_55305107(new C_15548308(1.0F, 2.0F, 3.0F));
            }
         }
      });
      this.touch("a new name", e -> synced(e, 4, 2, "line " + e.f_41909716));
      this.touch("the marker flag", e -> synced(e, 0, 10, (byte)16));
      this.touches.add(new IdleStandChecks.Touch("water where a marker's body was", false, 14, e -> this.block(1, C_53524147.f_21368115)));
      this.touch("no marker flag, a body in water", e -> synced(e, 0, 10, (byte)0));
      this.touch("no water at the body", e -> this.block(1, C_53524147.f_11276734));
      this.touch("potion swirls", e -> synced(e, 2, 7, 3368652));
      this.touch("no potion swirls", e -> synced(e, 2, 7, 0));
      this.touch("water at its feet", e -> this.block(0, C_53524147.f_21368115));
      this.touch("no water at its feet", e -> this.block(0, C_53524147.f_11276734));
      this.touch("water at its head", e -> this.block(1, C_53524147.f_21368115));
      this.touch("a stone at its head", e -> this.block(1, C_53524147.f_55862445));
      this.touch("lava at its feet", e -> this.block(0, C_53524147.f_01150505));
      this.touch("no blocks", e -> {
         this.block(0, C_53524147.f_11276734);
         this.block(1, C_53524147.f_11276734);
      });
      this.touch("a block under its feet", e -> this.block(-1, C_53524147.f_55862445));
      this.touch("no block under its feet", e -> this.block(-1, C_53524147.f_11276734));
      this.touch("a push", e -> e.f_24826402 = 0.1);
      this.touch("a hurt animation", C_74425583::m_72822103);
      this.touch("a potion effect", e -> e.m_63240372(new C_30281404(C_26934808.f_83121517.f_00979005, 100)));
      this.touch("the end of the effect", e -> {
         e.m_21027143(C_26934808.f_83121517.f_00979005);
         synced(e, 0, 8, (byte)0);
      });
      this.touch("sprinting", e -> e.m_48388745(true));
      this.touch("no sprinting", e -> e.m_48388745(false));
      this.touches.add(new IdleStandChecks.Touch("the server's hurt status", true, 260, e -> e.m_48967522((byte)2)));
      this.touch("a rider", e -> e.f_31600557 = new C_32974152(e.f_94306729));
      this.touch("a mod's write to the body's rotation", e -> e.f_14416847 += 5.0F);
      this.touch("a mod's write to the rotation", e -> e.f_80130373 += 90.0F);
      this.touch("a target", e -> e.m_00266645(new C_32974152(e.f_94306729)));
      this.touch("no target", e -> {
         e.m_00266645(null);
         e.f_80036488 = 2.0F;
      });
      this.touch("no fall", e -> {
         e.f_80036488 = 0.0F;
         synced(e, 7, 13, new C_15548308(4.0F, 5.0F, 6.0F));
      });
      this.touches.add(new IdleStandChecks.Touch("an arm swing", false, 14, C_74425583::m_68509015));
      this.touches.add(new IdleStandChecks.Touch("equipment", false, 14, e -> e.m_37260269(4, new C_88708284(C_53524147.f_51274940))));
      this.touches
         .add(new IdleStandChecks.Touch("a move", true, 260, e -> e.m_83820343(e.f_78826675 + 0.25, e.f_31030949, e.f_97691941, 60.0F, 9.0F, 3, false)));
      this.touches.add(new IdleStandChecks.Touch("a piston's move", true, 260, e -> e.m_15512507(0.0, 0.25, 0.1)));
      this.touch("a name after the move", e -> synced(e, 4, 2, "moved"));
   }

   private void touch(String name, Consumer<C_32974152> act) {
      this.touches.add(new IdleStandChecks.Touch(name, true, 14, act));
   }

   private static void synced(C_32974152 e, int type, int id, Object value) {
      e.m_82885919().m_47989627(List.of(new C_95179189(type, id, value)));
   }

   private void block(int up, C_81592558 b) {
      this.mc.f_26407825.m_19433688(this.feet.m_64154259(up), b.m_52891069());
   }

   void run() {
      try {
         IdleStands.test(false, 0);
         this.atRest();
         List<String> missed = new ArrayList<>();
         IdleStands.pair(false);
         List<String> vanilla = this.play(new ArrayList<>());
         IdleStands.pair(true);
         IdleStands.test(false, 0);
         List<String> ours = this.play(missed);
         long[] c = IdleStands.testCounts();
         int same = 0;

         while (same < vanilla.size() && same < ours.size() && vanilla.get(same).equals(ours.get(same))) {
            same++;
         }

         int at = 0;

         for (int left = same; at < this.touches.size() - 1 && left >= this.touches.get(at).ticks; at++) {
            left -= this.touches.get(at).ticks;
         }

         this.check
            .check(
               "Idle stands: every value as after vanilla's ticks",
               same == vanilla.size() && same == ours.size() && c[0] > 100L,
               same
                  + " of "
                  + vanilla.size()
                  + " ticks the same, "
                  + c[0]
                  + " left out, "
                  + c[1]
                  + " full"
                  + (same < vanilla.size() ? "; first after " + this.touches.get(at).name + ": " + difference(vanilla.get(same), ours.get(same)) : "")
            );
         this.check
            .check(
               "Idle stands: whatever touches one makes it tick again at once",
               missed.isEmpty(),
               missed.isEmpty() ? this.touches.size() + " ways" : "not after " + missed
            );
         IdleStands.test(true, 0);
         this.play(new ArrayList<>());
         c = IdleStands.testCounts();
         this.check.check("Idle stands: the ticks left out would have changed nothing", c[0] > 100L && c[2] == 0L, c[0] + " compared, " + c[2] + " different");
         StringBuilder s = new StringBuilder();
         boolean all = true;

         for (int fault : new int[]{1, 2, 3}) {
            IdleStands.test(true, fault);
            this.play(new ArrayList<>());
            long wrong = IdleStands.testCounts()[2];
            all &= wrong > 0L;
            s.append(fault == 1 ? "blocks " : (fault == 2 ? ", synced values " : ", fields ")).append(wrong);
         }

         this.check.check("Idle stands: the check notices each condition that is left out", all, s + " different");
      } finally {
         IdleStands.test(false, 0);
         IdleStands.pair(true);
         this.mc.f_26407825.m_89704395(-7700001);
         this.block(-1, C_53524147.f_11276734);
         this.block(0, C_53524147.f_11276734);
         this.block(1, C_53524147.f_11276734);
      }
   }

   private C_32974152 stand() {
      C_34399650 w = this.mc.f_26407825;
      w.m_89704395(-7700001);
      this.block(-1, C_53524147.f_11276734);
      this.block(0, C_53524147.f_11276734);
      this.block(1, C_53524147.f_11276734);
      C_32974152 e = new C_32974152(w);
      e.m_12877971(this.feet.m_32364273() + 0.5, this.feet.m_62825721(), this.feet.m_23514936() + 0.5, 0.0F, 0.0F);
      e.f_50412996 = e.f_28781883 = 0.0F;
      e.f_75186175 = e.f_26584770 = 0.0F;
      w.m_34714727(-7700001, e);
      return e;
   }

   private void atRest() {
      C_32974152 e = this.stand();

      for (int i = 0; i < 4; i++) {
         this.mc.f_26407825.m_15238577(e, true);
      }

      String off = IdleStands.offReason();
      this.check.check("Idle stands: the opt is in use", off == null, off == null ? "on" : off);
      IdleStands.test(false, 0);
      int age = e.f_41909716;

      for (int i = 0; i < 20; i++) {
         this.mc.f_26407825.m_15238577(e, true);
      }

      long[] c = IdleStands.testCounts();
      this.check
         .check(
            "Idle stands: one at rest is left out and still counts its age",
            c[0] == 20L && c[1] == 0L && e.f_41909716 == age + 20,
            c[0] + " left out, " + c[1] + " full, " + (e.f_41909716 - age) + " older"
         );
   }

   private static String difference(String a, String b) {
      String[] x = a.split(" ");
      String[] y = b.split(" ");
      StringBuilder s = new StringBuilder();

      for (int i = 0; i < Math.max(x.length, y.length); i++) {
         if (i >= x.length || i >= y.length || !x[i].equals(y[i])) {
            s.append(i).append(": ").append(i < x.length ? x[i] : "-").append(" / ").append(i < y.length ? y[i] : "-").append("; ");
         }
      }

      return s.toString();
   }

   private List<String> play(List<String> missed) {
      List<String> all = new ArrayList<>();
      C_32974152 e = this.stand();

      for (int i = 0; i < 4; i++) {
         this.mc.f_26407825.m_15238577(e, true);
      }

      for (IdleStandChecks.Touch t : this.touches) {
         t.act.accept(e);
         long full = IdleStands.testCounts()[1];

         for (int i = 0; i < t.ticks; i++) {
            this.mc.f_26407825.m_15238577(e, true);
            if (i == 0 && t.wakes && IdleStands.testCounts()[1] == full) {
               missed.add(t.name);
            }

            all.add(EntitySnapshot.text(e));
         }
      }

      return all;
   }

   interface Check {
      void check(String var1, boolean var2, String var3);
   }

   private record Touch(String name, boolean wakes, int ticks, Consumer<C_32974152> act) {
   }
}
