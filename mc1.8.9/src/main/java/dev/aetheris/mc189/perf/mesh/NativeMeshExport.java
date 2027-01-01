package dev.aetheris.mc189.perf.mesh;

import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.mixin.nativemesh.BlockFluidRendererNativeMeshAccessor;
import dev.aetheris.mc189.perf.mixin.nativemesh.BlockRendererDispatcherNativeMeshAccessor;
import dev.aetheris.mc189.perf.mixin.nativemesh.MathHelperNativeMeshAccessor;
import dev.aetheris.mc189.perf.mixin.nativemesh.WeightedBakedModelNativeMeshAccessor;
import dev.aetheris.mc189.perf.mixin.nativemesh.WeightedItemNativeMeshAccessor;
import dev.aetheris.mc189.perf.mixin.nativemesh.WeightedRandomItemNativeMeshAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.unmapped.C_01975579;
import net.minecraft.unmapped.C_03079205;
import net.minecraft.unmapped.C_03091284;
import net.minecraft.unmapped.C_03243459;
import net.minecraft.unmapped.C_03839261;
import net.minecraft.unmapped.C_05042406;
import net.minecraft.unmapped.C_05804276;
import net.minecraft.unmapped.C_05963319;
import net.minecraft.unmapped.C_06506491;
import net.minecraft.unmapped.C_07475022;
import net.minecraft.unmapped.C_07875330;
import net.minecraft.unmapped.C_07974392;
import net.minecraft.unmapped.C_10672040;
import net.minecraft.unmapped.C_11340426;
import net.minecraft.unmapped.C_12473236;
import net.minecraft.unmapped.C_13231860;
import net.minecraft.unmapped.C_14830046;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_16195607;
import net.minecraft.unmapped.C_17024976;
import net.minecraft.unmapped.C_17036358;
import net.minecraft.unmapped.C_17388568;
import net.minecraft.unmapped.C_18719811;
import net.minecraft.unmapped.C_18811114;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_19265696;
import net.minecraft.unmapped.C_21700931;
import net.minecraft.unmapped.C_21942897;
import net.minecraft.unmapped.C_22534799;
import net.minecraft.unmapped.C_23330260;
import net.minecraft.unmapped.C_23969718;
import net.minecraft.unmapped.C_25664286;
import net.minecraft.unmapped.C_25781992;
import net.minecraft.unmapped.C_27391661;
import net.minecraft.unmapped.C_27773343;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_28872247;
import net.minecraft.unmapped.C_29334217;
import net.minecraft.unmapped.C_31957804;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_33141561;
import net.minecraft.unmapped.C_34150852;
import net.minecraft.unmapped.C_34225397;
import net.minecraft.unmapped.C_34265200;
import net.minecraft.unmapped.C_35870192;
import net.minecraft.unmapped.C_36401657;
import net.minecraft.unmapped.C_36947929;
import net.minecraft.unmapped.C_39000935;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_41649100;
import net.minecraft.unmapped.C_42647749;
import net.minecraft.unmapped.C_42856767;
import net.minecraft.unmapped.C_42993438;
import net.minecraft.unmapped.C_44663923;
import net.minecraft.unmapped.C_44969212;
import net.minecraft.unmapped.C_45302099;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_49068284;
import net.minecraft.unmapped.C_50604430;
import net.minecraft.unmapped.C_50815387;
import net.minecraft.unmapped.C_50819962;
import net.minecraft.unmapped.C_51971578;
import net.minecraft.unmapped.C_52161073;
import net.minecraft.unmapped.C_53244639;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_54163610;
import net.minecraft.unmapped.C_54274409;
import net.minecraft.unmapped.C_57103744;
import net.minecraft.unmapped.C_57199446;
import net.minecraft.unmapped.C_57750635;
import net.minecraft.unmapped.C_60248056;
import net.minecraft.unmapped.C_60779176;
import net.minecraft.unmapped.C_61736033;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_62066625;
import net.minecraft.unmapped.C_62147686;
import net.minecraft.unmapped.C_62418920;
import net.minecraft.unmapped.C_62524457;
import net.minecraft.unmapped.C_62693445;
import net.minecraft.unmapped.C_65131087;
import net.minecraft.unmapped.C_65583979;
import net.minecraft.unmapped.C_66846378;
import net.minecraft.unmapped.C_67629120;
import net.minecraft.unmapped.C_67691656;
import net.minecraft.unmapped.C_68680121;
import net.minecraft.unmapped.C_69835601;
import net.minecraft.unmapped.C_70629407;
import net.minecraft.unmapped.C_72517745;
import net.minecraft.unmapped.C_73034413;
import net.minecraft.unmapped.C_74307218;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_75648698;
import net.minecraft.unmapped.C_75957563;
import net.minecraft.unmapped.C_76946627;
import net.minecraft.unmapped.C_77715910;
import net.minecraft.unmapped.C_80821451;
import net.minecraft.unmapped.C_81168785;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82108633;
import net.minecraft.unmapped.C_82146372;
import net.minecraft.unmapped.C_83152105;
import net.minecraft.unmapped.C_85259637;
import net.minecraft.unmapped.C_85408440;
import net.minecraft.unmapped.C_88513211;
import net.minecraft.unmapped.C_88996113;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_89914243;
import net.minecraft.unmapped.C_89915781;
import net.minecraft.unmapped.C_89967701;
import net.minecraft.unmapped.C_90574280;
import net.minecraft.unmapped.C_90783128;
import net.minecraft.unmapped.C_91643418;
import net.minecraft.unmapped.C_92949082;
import net.minecraft.unmapped.C_94218005;
import net.minecraft.unmapped.C_94274465;
import net.minecraft.unmapped.C_95568557;
import net.minecraft.unmapped.C_96081713;
import net.minecraft.unmapped.C_97899968;
import net.minecraft.unmapped.C_97987537;
import net.minecraft.unmapped.C_98800562;
import net.minecraft.unmapped.C_13231860.C_68797768;
import net.minecraft.unmapped.C_28786548.C_48670619;

final class NativeMeshExport {
   private static final int FIXED = 1;
   private static final int SNOWY = 2;
   private static final int NO_CULL = 3;
   private static final int FLUID = 4;
   private static final int STAIRS = 5;
   private static final int FENCE = 6;
   private static final int WALL = 7;
   private static final int PANE = 8;
   private static final int GATE = 9;
   private static final int BOUNDS = 10;
   private static final int DOOR = 11;
   private static final int VINE = 12;
   private static final int DOUBLE_PLANT = 13;
   private static final int STEM = 14;
   private static final int REPEATER = 15;
   private static final int TRIPWIRE = 16;
   static final boolean STAGE4 = PerfConfig.bool("aetheris.nativemesh.stage4", true);
   private static final Map<Class<?>, Integer> KINDS = new IdentityHashMap<>();
   private static final String[] REFUSALS;

   private NativeMeshExport() {
   }

   static NativeMeshExport.Result build(C_57103744 dispatcher) {
      C_97899968 shapes = dispatcher.m_35215294();
      NativeMeshExport.Words w = new NativeMeshExport.Words(1048576);
      NativeMeshExport.Result r = new NativeMeshExport.Result();

      for (int i = 0; i < 8; i++) {
         w.add(0);
      }

      Map<C_89604096, Integer> materials = new IdentityHashMap<>();
      Set<C_89604096> shared = Collections.newSetFromMap(new IdentityHashMap<>());

      for (int id = 0; id < 4096; id++) {
         C_81592558 b = C_81592558.m_64320102(id);
         materials.putIfAbsent(b.m_80029306(), materials.size());
         if (b.getClass() != C_05042406.class && b.getClass() != C_65131087.class) {
            shared.add(b.m_80029306());
         }
      }

      for (int idx = 0; idx < 4096; idx++) {
         C_81592558 b = C_81592558.m_64320102(idx);
         C_89604096 m = b.m_80029306();
         int flags = 0;
         if (b.m_57757663()) {
            flags |= 1;
         }

         if (b.m_90880983()) {
            flags |= 2;
         }

         if (b.m_76696200()) {
            flags |= 4;
         }

         if (b.m_48533760()) {
            flags |= 8;
         }

         if (b instanceof C_60248056) {
            flags |= 16;
         }

         if (b instanceof C_13231860) {
            flags |= 8192;
         }

         if (b instanceof C_89914243) {
            flags |= 16384;
         }

         if (b instanceof C_19120995) {
            flags |= 32768;
         }

         if (b instanceof C_10672040) {
            flags |= 65536;
         }

         if (b == C_53524147.f_75048302 || b == C_53524147.f_21511884) {
            flags |= 131072;
         }

         if (b == C_53524147.f_81688932) {
            flags |= 262144;
         }

         if (b == C_53524147.f_47253994) {
            flags |= 524288;
         }

         if (m.m_99227315()) {
            flags |= 1048576;
         }

         if (m == C_89604096.f_11404709) {
            flags |= 2097152;
         }

         if (m == C_89604096.f_74758574) {
            flags |= 4194304;
         }

         if (b == C_53524147.f_79314703 || b == C_53524147.f_47633165) {
            flags |= 32;
         }

         if (b.m_80741346()) {
            flags |= 64;
         }

         if (b.m_48193954()) {
            flags |= 128;
         }

         if (m.m_16301600()) {
            flags |= 256;
         }

         if (m.m_99009358()) {
            flags |= 512;
         }

         if (m == C_89604096.f_13130403) {
            flags |= 1024;
         }

         if (m == C_89604096.f_70482856) {
            flags |= 2048;
         }

         if (b == C_53524147.f_43271121 || b == C_53524147.f_75239921 || b == C_53524147.f_38117647) {
            flags |= 4096;
         }

         if (C_91643418.m_25764023(b)) {
            flags |= 8388608;
         }

         if (b == C_53524147.f_70326550 || b == C_53524147.f_29559290) {
            flags |= 16777216;
         }

         if (b == C_53524147.f_35975258 || b == C_53524147.f_29559290) {
            flags |= 33554432;
         }

         if (b == C_53524147.f_66166915) {
            flags |= 67108864;
         }

         if (b == C_53524147.f_07918343) {
            flags |= 134217728;
         }

         int cull = 0;
         if (b != C_53524147.f_75048302 && b != C_53524147.f_21511884) {
            if ((b instanceof C_03079205 || b instanceof C_27391661) && b.m_57757663()) {
               cull = 2;
            } else if (b.getClass() == C_03091284.class || b.getClass() == C_35870192.class) {
               cull = 2;
            } else if (b instanceof C_60248056 && !((C_60248056)b).m_07905513()) {
               cull = 3;
            } else if (b instanceof C_89914243 || b instanceof C_19120995) {
               cull = 4;
            } else if (b instanceof C_97987537) {
               cull = 5;
            } else if (b instanceof C_10672040) {
               cull = 6;
            } else if (b.getClass() == C_57199446.class) {
               cull = 7;
            } else if (b instanceof C_91643418) {
               cull = 8;
            } else if (b.getClass() == C_41649100.class) {
               cull = 4;
            }
         } else {
            cull = 1;
         }

         int forced = 0;
         if (b.m_87001552() > 0.0) {
            forced |= 1 << C_28786548.f_49145803.m_56607180();
         }

         if (b.m_34246495() < 1.0) {
            forced |= 1 << C_28786548.f_59813843.m_56607180();
         }

         if (b.m_31019677() > 0.0) {
            forced |= 1 << C_28786548.f_85894169.m_56607180();
         }

         if (b.m_61749209() < 1.0) {
            forced |= 1 << C_28786548.f_69435489.m_56607180();
         }

         if (b.m_48635736() > 0.0) {
            forced |= 1 << C_28786548.f_22873477.m_56607180();
         }

         if (b.m_00876361() < 1.0) {
            forced |= 1 << C_28786548.f_13837784.m_56607180();
         }

         if (b instanceof C_13231860 || b instanceof C_97987537) {
            forced = 0;
         }

         w.add(flags);
         w.add(b.m_27425159());
         w.add(b.m_52943252().ordinal());
         w.add(b.m_43136364());
         w.add(b.m_24605284().ordinal());
         w.add(cull);
         w.add(forced);
         w.add(Float.floatToRawIntBits(b.m_62524161()));
         w.add(materials.get(m));
         Integer kind = KINDS.get(b.getClass());
         byte var10001;
         if (kind == null) {
            var10001 = 0;
         } else {
            switch (kind) {
               case 5:
                  var10001 = 1;
                  break;
               case 6:
                  var10001 = 2;
                  break;
               case 7:
                  var10001 = 3;
                  break;
               case 8:
                  var10001 = 4;
                  break;
               case 9:
                  var10001 = 5;
                  break;
               case 10:
               default:
                  var10001 = 0;
                  break;
               case 11:
                  var10001 = 6;
                  break;
               case 12:
                  var10001 = 7;
                  break;
               case 13:
                  var10001 = 8;
                  break;
               case 14:
                  var10001 = 9;
                  break;
               case 15:
                  var10001 = 10;
                  break;
               case 16:
                  var10001 = 11;
            }
         }

         w.add(var10001);
         C_81592558 fruit = kind != null && kind == 14 ? stemFruit(b) : null;
         w.add(fruit == null ? 0 : C_81592558.m_63461719(fruit));
      }

      int idsAt = w.size;

      for (int i = 0; i < 65536; i++) {
         w.add(-3);
      }

      NativeMeshExport.Words states = new NativeMeshExport.Words(16384);
      NativeMeshExport.Words alts = new NativeMeshExport.Words(16384);
      NativeMeshExport.Words models = new NativeMeshExport.Words(16384);
      NativeMeshExport.Words quads = new NativeMeshExport.Words(262144);
      Map<C_41102159, Integer> modelIndex = new IdentityHashMap<>();
      Map<C_15815210, Integer> stateIndex = new IdentityHashMap<>();

      for (int idx = 0; idx < 65536; idx++) {
         C_15815210 state = C_81592558.f_04547090.m_06589052(idx);
         if (state != null) {
            C_81592558 block = state.m_41958956();
            Integer kind = KINDS.get(block.getClass());
            if (kind != null && kind == 4) {
               if (block.m_43136364() == 1 && !shared.contains(block.m_80029306())) {
                  w.words[idsAt + idx] = -4;
                  r.nativeIds++;
                  r.nativeBlocks.add(block.getClass().getSimpleName());
               } else {
                  w.words[idsAt + idx] = -1;
                  r.javaIds++;
                  r.refused.add(block.getClass().getSimpleName() + " (material shared with other blocks or not drawn by BlockFluidRenderer)");
               }
            } else if (kind != null && block.m_43136364() == 3) {
               int rs;
               if (kind == 2) {
                  C_15815210 plain = block.m_43334227(state, NativeMeshExport.StubAccess.AIR, C_32594356.f_39884733);
                  C_15815210 snowy = block.m_43334227(state, NativeMeshExport.StubAccess.SNOW, C_32594356.f_39884733);
                  rs = renderState(shapes, plain, kind, -1, stateIndex, modelIndex, states, alts, models, quads);
                  int rsSnowy = plain == snowy ? -1 : renderState(shapes, snowy, kind, -1, stateIndex, modelIndex, states, alts, models, quads);
                  if (rs >= 0 && rsSnowy < -1) {
                     rs = rsSnowy;
                  } else if (rs >= 0 && rsSnowy >= 0 && rsSnowy != rs) {
                     states.words[rs * 7 + 5] = rsSnowy;
                  }
               } else if (kind >= 5) {
                  rs = -1;
                  List<C_15815210> variants;
                  List<Integer> forcedx;
                  if (kind >= 10) {
                     variants = new ArrayList<>();
                     forcedx = new ArrayList<>();
                     String bad = neighbourVariants(kind, state, shapes, variants, forcedx);
                     if (bad != null) {
                        w.words[idsAt + idx] = -1;
                        r.javaIds++;
                        r.refused.add(block.getClass().getSimpleName() + " (" + bad + ")");
                        continue;
                     }
                  } else {
                     variants = variants(kind, state);
                     forcedx = Collections.nCopies(variants.size(), -1);
                  }

                  for (int k = 0; k < variants.size(); k++) {
                     int one = renderState(shapes, variants.get(k), kind, forcedx.get(k), null, modelIndex, states, alts, models, quads);
                     if (one < 0) {
                        rs = one;
                        break;
                     }

                     if (k == 0) {
                        rs = one;
                     } else if (one != rs + k) {
                        rs = -6;
                        break;
                     }
                  }
               } else {
                  rs = renderState(shapes, state, kind, -1, stateIndex, modelIndex, states, alts, models, quads);
               }

               if (rs < 0) {
                  String why = REFUSALS[-rs - 2];
                  w.words[idsAt + idx] = -1;
                  r.javaIds++;
                  r.refused.add(block.getClass().getSimpleName() + " (" + why + ")");
               } else {
                  w.words[idsAt + idx] = rs;
                  r.nativeIds++;
                  r.nativeBlocks.add(block.getClass().getSimpleName());
               }
            } else {
               w.words[idsAt + idx] = -1;
               r.javaIds++;
            }
         }
      }

      r.states = states.size / 7;
      r.models = models.size / 15;
      r.quads = quads.size / 30;
      w.addAll(states);
      w.addAll(alts);
      w.addAll(models);
      w.addAll(quads);
      BlockFluidRendererNativeMeshAccessor fluids = (BlockFluidRendererNativeMeshAccessor)((BlockRendererDispatcherNativeMeshAccessor)dispatcher)
         .aetheris$fluidRenderer();

      for (C_74688326[] pair : List.of(fluids.aetheris$water(), fluids.aetheris$lava())) {
         for (C_74688326 sp : pair) {
            w.add(Float.floatToRawIntBits(sp.m_69911196()));
            w.add(Float.floatToRawIntBits(sp.m_53884276()));
            w.add(Float.floatToRawIntBits(sp.m_77620165()));
            w.add(Float.floatToRawIntBits(sp.m_50184343()));
         }
      }

      for (float f : SineTable.of(MathHelperNativeMeshAccessor.aetheris$sinTable(), C_45510667::m_61414107)) {
         w.add(Float.floatToRawIntBits(f));
      }

      for (double[] table : List.of(MathHelperNativeMeshAccessor.aetheris$asinTable(), MathHelperNativeMeshAccessor.aetheris$cosTable())) {
         if (table.length != 257) {
            throw new IllegalStateException("MathHelper's atan2 table has " + table.length + " entries");
         }

         for (double d : table) {
            long bits = Double.doubleToRawLongBits(d);
            w.add((int)bits);
            w.add((int)(bits >>> 32));
         }
      }

      int[] h = new int[]{827149889, 4, 4096, 65536, r.states, alts.size / 2, r.models, r.quads};
      System.arraycopy(h, 0, w.words, 0, h.length);
      r.words = w.words;
      r.count = w.size;
      return r;
   }

   private static List<C_15815210> variants(int kind, C_15815210 state) {
      List<C_15815210> out = new ArrayList<>();
      switch (kind) {
         case 5:
            for (C_68797768 shape : C_68797768.values()) {
               out.add(state.m_58033855(C_13231860.f_28955814, shape));
            }
            break;
         case 6:
            for (int bits = 0; bits < 16; bits++) {
               out.add(
                  state.m_58033855(C_89914243.f_15126853, (bits & 1) != 0)
                     .m_58033855(C_89914243.f_72188588, (bits & 2) != 0)
                     .m_58033855(C_89914243.f_87080121, (bits & 4) != 0)
                     .m_58033855(C_89914243.f_04764861, (bits & 8) != 0)
               );
            }
            break;
         case 7:
            for (int bits = 0; bits < 32; bits++) {
               out.add(
                  state.m_58033855(C_97987537.f_20636220, (bits & 1) != 0)
                     .m_58033855(C_97987537.f_24097213, (bits & 2) != 0)
                     .m_58033855(C_97987537.f_20351599, (bits & 4) != 0)
                     .m_58033855(C_97987537.f_02646622, (bits & 8) != 0)
                     .m_58033855(C_97987537.f_91639399, (bits & 16) != 0)
               );
            }
            break;
         case 8:
            for (int bits = 0; bits < 16; bits++) {
               out.add(
                  state.m_58033855(C_10672040.f_13411396, (bits & 1) != 0)
                     .m_58033855(C_10672040.f_77979698, (bits & 2) != 0)
                     .m_58033855(C_10672040.f_35083202, (bits & 4) != 0)
                     .m_58033855(C_10672040.f_60812000, (bits & 8) != 0)
               );
            }
            break;
         case 9:
            out.add(state);
            out.add(state.m_58033855(C_19120995.f_93478484, true));
            break;
         default:
            throw new IllegalArgumentException("kind " + kind);
      }

      return out;
   }

   private static String neighbourVariants(int kind, C_15815210 state, C_97899968 shapes, List<C_15815210> actual, List<Integer> forced) {
      C_81592558 b = state.m_41958956();
      int meta = b.m_14593609(state);
      List<NativeMeshExport.MapAccess> worlds = new ArrayList<>();
      switch (kind) {
         case 10:
            if (b instanceof C_75957563) {
               C_41102159 free = shapes.m_50076884(state.m_58033855(C_75957563.f_65472434, false));
               if (free != shapes.m_50076884(state.m_58033855(C_75957563.f_65472434, true))) {
                  return "model depends on OCCUPIED";
               }
            }

            worlds.add(new NativeMeshExport.MapAccess(state));
            break;
         case 11:
            C_28786548 other = (meta & 8) == 0 ? C_28786548.f_59813843 : C_28786548.f_49145803;

            for (int v = 0; v < 32; v++) {
               worlds.add(new NativeMeshExport.MapAccess(state).with(other, stored((v & 16) != 0 ? b : C_53524147.f_06064716, v & 15)));
            }
            break;
         case 12:
            worlds.add(new NativeMeshExport.MapAccess(state));
            worlds.add(new NativeMeshExport.MapAccess(state).with(C_28786548.f_59813843, C_53524147.f_55862445.m_52891069()));
            break;
         case 13:
            worlds.add(new NativeMeshExport.MapAccess(state));
            if ((meta & 8) != 0) {
               for (int m = 0; m < 16; m++) {
                  worlds.add(new NativeMeshExport.MapAccess(state).with(C_28786548.f_49145803, stored(b, m)));
               }
            }
            break;
         case 14:
            C_81592558 fruit = stemFruit(b);
            if (fruit == null) {
               return "unknown fruit";
            }

            worlds.add(new NativeMeshExport.MapAccess(state));

            for (C_28786548 f : C_48670619.f_63668067) {
               worlds.add(new NativeMeshExport.MapAccess(state).with(f, fruit.m_52891069()));
            }
            break;
         case 15:
            for (boolean locked : new boolean[]{false, true}) {
               actual.add(state.m_58033855(C_73034413.f_09220510, locked));
               forced.add(forcedOf(b, new NativeMeshExport.MapAccess(state)));
            }

            return null;
         case 16:
            int f = forcedOf(b, new NativeMeshExport.MapAccess(state));

            for (int bits = 0; bits < 16; bits++) {
               actual.add(
                  state.m_58033855(C_25781992.f_71259854, (bits & 1) != 0)
                     .m_58033855(C_25781992.f_60451672, (bits & 2) != 0)
                     .m_58033855(C_25781992.f_79989994, (bits & 4) != 0)
                     .m_58033855(C_25781992.f_53739526, (bits & 8) != 0)
               );
               forced.add(f);
            }

            return null;
         default:
            throw new IllegalArgumentException("kind " + kind);
      }

      for (NativeMeshExport.MapAccess world : worlds) {
         actual.add(b.m_43334227(state, world, C_32594356.f_39884733));
         forced.add(forcedOf(b, world));
      }

      return null;
   }

   private static C_15815210 stored(C_81592558 b, int meta) {
      C_15815210 st = C_81592558.f_04547090.m_06589052(C_81592558.m_63461719(b) << 4 | meta);
      return st == null ? C_53524147.f_11276734.m_52891069() : st;
   }

   private static C_81592558 stemFruit(C_81592558 stem) {
      if (stem == C_53524147.f_03620724) {
         return C_53524147.f_51274940;
      } else {
         return stem == C_53524147.f_11290978 ? C_53524147.f_17924149 : null;
      }
   }

   private static int forcedOf(C_81592558 b, C_46108969 world) {
      int last = forcedOnce(b, world);

      for (int attempt = 0; attempt < 16; attempt++) {
         int again = forcedOnce(b, world);
         if (again == last) {
            break;
         }

         last = again;
      }

      if (b.getClass() == C_19265696.class) {
         last |= 1 << C_28786548.f_59813843.m_56607180();
      }

      return last;
   }

   private static int forcedOnce(C_81592558 b, C_46108969 world) {
      b.m_98737217(world, C_32594356.f_39884733);
      int forced = 0;
      if (b.m_87001552() > 0.0) {
         forced |= 1 << C_28786548.f_49145803.m_56607180();
      }

      if (b.m_34246495() < 1.0) {
         forced |= 1 << C_28786548.f_59813843.m_56607180();
      }

      if (b.m_31019677() > 0.0) {
         forced |= 1 << C_28786548.f_85894169.m_56607180();
      }

      if (b.m_61749209() < 1.0) {
         forced |= 1 << C_28786548.f_69435489.m_56607180();
      }

      if (b.m_48635736() > 0.0) {
         forced |= 1 << C_28786548.f_22873477.m_56607180();
      }

      if (b.m_00876361() < 1.0) {
         forced |= 1 << C_28786548.f_13837784.m_56607180();
      }

      return forced;
   }

   private static int renderState(
      C_97899968 shapes,
      C_15815210 actual,
      int kind,
      int forced,
      Map<C_15815210, Integer> stateIndex,
      Map<C_41102159, Integer> modelIndex,
      NativeMeshExport.Words states,
      NativeMeshExport.Words alts,
      NativeMeshExport.Words models,
      NativeMeshExport.Words quads
   ) {
      Integer known = stateIndex == null ? null : stateIndex.get(actual);
      if (known != null) {
         return known;
      } else {
         C_41102159 model = shapes.m_50076884(actual);
         List<C_41102159> list = new ArrayList<>();
         List<Integer> weights = new ArrayList<>();
         int total = 0;
         if (!(model instanceof C_05804276 weighted)) {
            list.add(model);
            weights.add(1);
         } else {
            for (Object item : ((WeightedBakedModelNativeMeshAccessor)weighted).aetheris$models()) {
               list.add(((WeightedItemNativeMeshAccessor)item).aetheris$model());
               weights.add(((WeightedRandomItemNativeMeshAccessor)item).aetheris$itemWeight());
            }

            total = ((WeightedBakedModelNativeMeshAccessor)weighted).aetheris$totalWeight();
            if (list.isEmpty() || total <= 0) {
               return -5;
            }
         }

         int tint = -1;

         for (C_41102159 m : list) {
            List<List<C_85259637>> lists = quadLists(m);

            for (int f = 0; f < 7; f++) {
               List<C_85259637> qs = lists.get(f);
               if (qs == null) {
                  return -5;
               }

               if (f < 6 && !qs.isEmpty() && kind == 3) {
                  return -3;
               }

               for (C_85259637 q : qs) {
                  if (q.m_02641246().length != 28) {
                     return -4;
                  }

                  if (q.m_19123181()) {
                     if (tint == -1) {
                        tint = q.m_86353134();
                     } else if (tint != q.m_86353134()) {
                        return -2;
                     }
                  }
               }
            }
         }

         int index = states.size / 7;
         states.add(C_81592558.m_63461719(actual.m_41958956()));
         states.add(tint);
         states.add(alts.size / 2);
         states.add(list.size());
         states.add(total);
         states.add(-1);
         states.add(forced);

         for (int i = 0; i < list.size(); i++) {
            alts.add(weights.get(i));
            alts.add(model(list.get(i), modelIndex, models, quads));
         }

         if (stateIndex != null) {
            stateIndex.put(actual, index);
         }

         return index;
      }
   }

   private static List<List<C_85259637>> quadLists(C_41102159 m) {
      List<List<C_85259637>> out = new ArrayList<>(7);

      for (C_28786548 f : C_28786548.values()) {
         out.add(m.m_14859469(f));
      }

      out.add(m.m_89748930());
      return out;
   }

   private static int model(C_41102159 m, Map<C_41102159, Integer> modelIndex, NativeMeshExport.Words models, NativeMeshExport.Words quads) {
      Integer known = modelIndex.get(m);
      if (known != null) {
         return known;
      } else {
         int index = models.size / 15;
         models.add(m.m_30380995() ? 1 : 0);
         List<List<C_85259637>> lists = quadLists(m);

         for (int f = 0; f < 7; f++) {
            List<C_85259637> qs = lists.get(f);
            models.add(quads.size / 30);
            models.add(qs.size());

            for (C_85259637 q : qs) {
               quads.addAll(q.m_02641246(), 28);
               quads.add(q.m_22904726().m_56607180());
               quads.add(q.m_19123181() ? q.m_86353134() : -1);
            }
         }

         modelIndex.put(m, index);
         return index;
      }
   }

   static {
      for (Class<?> c : List.of(
         C_81592558.class,
         C_68680121.class,
         C_33141561.class,
         C_01975579.class,
         C_60779176.class,
         C_66846378.class,
         C_23330260.class,
         C_07974392.class,
         C_72517745.class,
         C_18811114.class,
         C_62693445.class,
         C_36401657.class,
         C_17024976.class,
         C_14830046.class,
         C_34150852.class,
         C_82108633.class,
         C_16195607.class,
         C_90783128.class,
         C_57750635.class,
         C_44663923.class,
         C_76946627.class,
         C_06506491.class,
         C_50604430.class,
         C_49068284.class,
         C_03243459.class,
         C_53244639.class,
         C_52161073.class,
         C_36947929.class,
         C_07475022.class,
         C_25664286.class,
         C_95568557.class,
         C_29334217.class,
         C_42856767.class,
         C_70629407.class,
         C_62524457.class,
         C_50815387.class,
         C_80821451.class,
         C_83152105.class,
         C_75648698.class,
         C_54163610.class,
         C_62418920.class,
         C_88996113.class,
         C_54274409.class,
         C_45302099.class,
         C_03079205.class,
         C_27391661.class,
         C_89967701.class,
         C_85408440.class,
         C_31957804.class,
         C_50819962.class,
         C_51971578.class,
         C_44969212.class,
         C_21942897.class,
         C_82146372.class
      )) {
         KINDS.put(c, 1);
      }

      for (Class<?> c : List.of(C_18719811.class, C_28872247.class, C_11340426.class)) {
         KINDS.put(c, 2);
      }

      for (Class<?> c : List.of(
         C_21700931.class,
         C_42993438.class,
         C_34225397.class,
         C_77715910.class,
         C_94274465.class,
         C_90574280.class,
         C_62147686.class,
         C_05963319.class,
         C_88513211.class,
         C_27773343.class,
         C_67629120.class,
         C_89915781.class,
         C_94218005.class,
         C_39000935.class,
         C_07875330.class
      )) {
         KINDS.put(c, 3);
      }

      KINDS.put(C_05042406.class, 4);
      KINDS.put(C_13231860.class, 5);
      KINDS.put(C_89914243.class, 6);
      KINDS.put(C_97987537.class, 7);
      KINDS.put(C_10672040.class, 8);
      KINDS.put(C_19120995.class, 9);
      KINDS.put(C_65131087.class, 4);
      if (STAGE4) {
         for (Class<?> c : List.of(
            C_69835601.class,
            C_22534799.class,
            C_19265696.class,
            C_57199446.class,
            C_34265200.class,
            C_62066625.class,
            C_03839261.class,
            C_92949082.class,
            C_12473236.class,
            C_42647749.class,
            C_74307218.class,
            C_17388568.class,
            C_98800562.class,
            C_41649100.class,
            C_75957563.class,
            C_81168785.class
         )) {
            KINDS.put(c, 10);
         }

         KINDS.put(C_23969718.class, 11);
         KINDS.put(C_67691656.class, 12);
         KINDS.put(C_65583979.class, 13);
         KINDS.put(C_96081713.class, 14);
         KINDS.put(C_73034413.class, 15);

         for (Class<?> c : List.of(C_17036358.class, C_03091284.class, C_35870192.class)) {
            KINDS.put(c, 1);
         }

         KINDS.put(C_61736033.class, 8);
         KINDS.put(C_25781992.class, 16);
      }

      REFUSALS = new String[]{
         "several tint indices", "face quads with changing bounds", "not a 28-int quad", "model has no quads list", "variants without adjacent render states"
      };
   }

   private static final class MapAccess implements C_46108969 {
      private final Map<C_32594356, C_15815210> blocks = new HashMap<>();

      MapAccess(C_15815210 center) {
         this.blocks.put(C_32594356.f_39884733, center);
      }

      NativeMeshExport.MapAccess with(C_28786548 side, C_15815210 state) {
         this.blocks.put(C_32594356.f_39884733.m_39481470(side), state);
         return this;
      }

      @Override
      public C_40735137 m_40611090(C_32594356 pos) {
         return null;
      }

      @Override
      public int m_72193523(C_32594356 pos, int lightValue) {
         return 0;
      }

      @Override
      public C_15815210 m_77852500(C_32594356 pos) {
         C_15815210 s = this.blocks.get(pos);
         return s == null ? C_53524147.f_11276734.m_52891069() : s;
      }

      @Override
      public boolean m_64558657(C_32594356 pos) {
         return this.m_77852500(pos).m_41958956() == C_53524147.f_11276734;
      }

      @Override
      public C_28105876 m_25174963(C_32594356 pos) {
         return C_28105876.f_81101322;
      }

      @Override
      public boolean m_58307127() {
         return false;
      }

      @Override
      public int m_48917424(C_32594356 pos, C_28786548 direction) {
         return 0;
      }

      @Override
      public C_61837504 m_59003592() {
         return C_61837504.f_99408143;
      }
   }

   static final class Result {
      int[] words;
      int count;
      int nativeIds;
      int javaIds;
      int states;
      int models;
      int quads;
      final TreeSet<String> nativeBlocks = new TreeSet<>();
      final TreeSet<String> refused = new TreeSet<>();
   }

   private record StubAccess(C_15815210 fill) implements C_46108969 {
      static final NativeMeshExport.StubAccess AIR = new NativeMeshExport.StubAccess(C_53524147.f_11276734.m_52891069());
      static final NativeMeshExport.StubAccess SNOW = new NativeMeshExport.StubAccess(C_53524147.f_47633165.m_52891069());

      @Override
      public C_40735137 m_40611090(C_32594356 pos) {
         return null;
      }

      @Override
      public int m_72193523(C_32594356 pos, int lightValue) {
         return 0;
      }

      @Override
      public C_15815210 m_77852500(C_32594356 pos) {
         return this.fill;
      }

      @Override
      public boolean m_64558657(C_32594356 pos) {
         return this.fill.m_41958956() == C_53524147.f_11276734;
      }

      @Override
      public C_28105876 m_25174963(C_32594356 pos) {
         return C_28105876.f_81101322;
      }

      @Override
      public boolean m_58307127() {
         return false;
      }

      @Override
      public int m_48917424(C_32594356 pos, C_28786548 direction) {
         return 0;
      }

      @Override
      public C_61837504 m_59003592() {
         return C_61837504.f_99408143;
      }
   }

   private static final class Words {
      int[] words;
      int size;

      Words(int capacity) {
         this.words = new int[capacity];
      }

      void add(int v) {
         if (this.size == this.words.length) {
            this.words = Arrays.copyOf(this.words, this.words.length * 2);
         }

         this.words[this.size++] = v;
      }

      void addAll(int[] v, int n) {
         while (this.size + n > this.words.length) {
            this.words = Arrays.copyOf(this.words, this.words.length * 2);
         }

         System.arraycopy(v, 0, this.words, this.size, n);
         this.size += n;
      }

      void addAll(NativeMeshExport.Words other) {
         this.addAll(other.words, other.size);
      }
   }
}
