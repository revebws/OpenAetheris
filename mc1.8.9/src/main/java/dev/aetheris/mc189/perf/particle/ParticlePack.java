package dev.aetheris.mc189.perf.particle;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.diag.ThreadCycles;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.light.LightGate;
import dev.aetheris.mc189.perf.light.LightMemo;
import dev.aetheris.mc189.perf.limits.ParticleCull;
import dev.aetheris.mc189.perf.mixin.particlepack.EntityCloudFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntityCrit2FXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntityDiggingFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntityDropParticleFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntityFlameFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntityHeartFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntityLavaFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntityNoteFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntityPortalFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntityReddustFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntitySmokeFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntitySnowShovelFXPackAccessor;
import dev.aetheris.mc189.perf.mixin.particlepack.EntitySparkFXPackAccessor;
import dev.aetheris.mc189.perf.vertex.QuadData;
import dev.aetheris.mc189.perf.vertex.QuadWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.unmapped.C_00465824;
import net.minecraft.unmapped.C_05507225;
import net.minecraft.unmapped.C_07929715;
import net.minecraft.unmapped.C_08627449;
import net.minecraft.unmapped.C_13986175;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_17842697;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_36959400;
import net.minecraft.unmapped.C_40435978;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_45898477;
import net.minecraft.unmapped.C_46601080;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_47900077;
import net.minecraft.unmapped.C_48201836;
import net.minecraft.unmapped.C_51396237;
import net.minecraft.unmapped.C_61658427;
import net.minecraft.unmapped.C_62281153;
import net.minecraft.unmapped.C_63701906;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_66564777;
import net.minecraft.unmapped.C_68907513;
import net.minecraft.unmapped.C_75904072;
import net.minecraft.unmapped.C_77955669;
import net.minecraft.unmapped.C_80518613;
import net.minecraft.unmapped.C_84093255;
import net.minecraft.unmapped.C_85349123;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_89812909;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_92343016;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_93577926;
import net.minecraft.unmapped.C_94377999;
import net.minecraft.unmapped.C_95807626;
import net.minecraft.unmapped.C_96603444;
import net.minecraft.unmapped.C_99553402;
import net.minecraft.unmapped.C_28393265.C_51138243;
import net.minecraft.unmapped.C_28393265.C_57598519;
import net.minecraft.unmapped.C_28393265.C_68080401;

public final class ParticlePack {
   public static final boolean ON = Opt.enabled("particlepack") && Opt.enabled("particlejob") && Opt.enabled("quads") && Opt.enabled("lightmemo");
   public static final boolean COUNT = Boolean.getBoolean("aetheris.diag.particlePackCheck") || Boolean.getBoolean("aetheris.diag.particlePackCount");
   private static final boolean CULL = Opt.enabled("particles");
   private static final int OTHER = 0;
   private static final int PLAIN = 1;
   private static final int REDDUST = 2;
   private static final int SMOKE = 3;
   private static final int CLOUD = 4;
   private static final int HEART = 5;
   private static final int NOTE = 6;
   private static final int CRIT2 = 7;
   private static final int SNOW = 8;
   private static final int LETTER = 9;
   private static final int SWIRL = 10;
   private static final int FLAME = 11;
   private static final int LAVA = 12;
   private static final int DRIP = 13;
   private static final int PIECE = 14;
   private static final int BARRIER = 15;
   private static final int SPARK = 16;
   private static final int FLASH = 17;
   private static final int NOTHING = 18;
   static final int GROWING = 512;
   static final int PORTAL = 1024;
   private static final int GLOW = 2048;
   static final int BURNS = 4096;
   static final int COOLS = 8192;
   static final int FLASHES = 16384;
   static final int ICON = 32768;
   private static final int LIT = 65536;
   static final int LISTED = 131072;
   private static final int GROUPS = 6;
   private static final int QUAD = 28;
   private static final int BATCH = 1792;
   static final int[] NEAR = new int[17];
   static final int[] FAR = new int[17];
   private static final boolean FOLLOW;
   private static final int FOLLOW_FROM = 64;
   private static final ParticlePack.Pack[] PACKS;
   private static final int[] QUADS;
   private static int version;
   private static ParticlePack.Pack filling;
   private static int filled;
   private static Follower follower;
   private static boolean follow;
   private static boolean following;
   private static boolean followingList;
   private static ParticlePack.Pack behind;
   private static int behindCount;
   private static boolean on;
   private static boolean failed;
   private static int gate;
   private static String off;
   private static int cursor;
   private static boolean active;
   private static final int BLOCKS = 1024;
   private static final int[] SEEN;
   private static final int[] SEEN_AT;
   private static int seenStamp;
   private static int seenEpoch;
   private static C_64041439 seenWorld;
   private static boolean check;
   private static long packed;
   private static long listed;
   private static long passed;
   private static long inView;
   private static final Map<Class<?>, long[]> WITHOUT;
   private static long classFrames;
   private static int classRows;
   private static long syncs;
   private static long syncCycles;
   private static long relights;
   private static long checked;
   private static long mismatches;
   private static C_93396801 checkBuffer;
   private static int[] checkWant;
   private static int[] checkGot;
   private static float[] checkScale;
   private static double perUs;
   private static float partial;
   private static float rx;
   private static float uy;
   private static float rz;
   private static float ux;
   private static float uz;
   private static double cx;
   private static double cy;
   private static double cz;
   private static float[][] planes;
   private static final int FROM_OBJECT = -2147352576;
   static final Set<String> KNOWN;
   private static boolean listedKinds;
   public static final String HEADER;

   private ParticlePack() {
   }

   public static void pair(boolean use) {
      on = use;
   }

   public static void pairTicks(boolean use) {
      follow = use;
   }

   private static void settle() {
      Follower f = follower;
      Throwable t = f == null ? null : f.settle();
      if (t != null) {
         behind = null;
         fail(t);
      }
   }

   public static void ticking() {
      settle();
      ParticleList.ticking();
      followingList = false;
      following = false;
      int most = 0;

      for (ParticlePack.Pack p : PACKS) {
         if (p != null) {
            p.drawn = p.used;
            if (p.drawn) {
               most += p.count;
            }

            p.used = false;
            if (!p.drawn && p.count > 0) {
               p.clear();
            }
         }
      }

      version++;
      filling = null;
      if (FOLLOW && follow && most >= 64 && listed()) {
         if (follower == null) {
            follower = new Follower("Aetheris particle records", ParticlePack::followed, ParticlePack::followedList);
         }

         ParticleList.beginTick();
         follower.begin(most + most / 4 + 64);
         following = true;
      }
   }

   public static void allTicked() {
      if (following) {
         following = false;
         follower.end();
      }
   }

   private static void followed(Object o) {
      if (o instanceof C_47540058 fx) {
         ParticlePack.Pack p = behind;
         int i = behindCount;
         if (i == 0) {
            p.world = fx.f_94306729;
            lightNow(p.world);
         }

         p.room(i + 1);
         pack(p, i, fx);
         behindCount = i + 1;
      } else {
         followedList();
         behind = (ParticlePack.Pack)o;
         behindCount = 0;
      }
   }

   private static void followedList() {
      ParticlePack.Pack p = behind;
      if (p != null) {
         behind = null;
         packed(p, behindCount);
         ParticleList.prepare(p);
      }
   }

   public static void tickingList(C_16190149 renderer, List<C_47540058> list) {
      filling = null;
      followingList = false;
      List<C_47540058>[][] layers = ((ParticleJob.Layers)renderer).aetheris$fxLayers();

      for (int g = 0; g < 6; g++) {
         ParticlePack.Pack p = PACKS[g];
         if (p != null && p.drawn && layers[g >> 1][g & 1] == list) {
            p.epoch = LightMemo.epoch;
            if (following) {
               followingList = follower.add(p);
            } else {
               filling = p;
               filled = 0;
            }

            return;
         }
      }
   }

   public static void ticked(C_47540058 fx) {
      if (followingList) {
         followingList = follower.add(fx);
      } else {
         ParticlePack.Pack p = filling;
         if (p != null) {
            int i = filled;

            try {
               if (i == 0) {
                  p.world = fx.f_94306729;
                  lightNow(p.world);
               }

               p.room(i + 1);
               pack(p, i, fx);
               filled = i + 1;
            } catch (RuntimeException var4) {
               fail(var4);
            }
         }
      }
   }

   public static void listTicked() {
      followingList = false;
      ParticlePack.Pack p = filling;
      if (p != null) {
         filling = null;
         packed(p, filled);
      }
   }

   private static void packed(ParticlePack.Pack p, int n) {
      for (int i = n; i < p.count; i++) {
         p.from[i] = null;
      }

      p.count = n;
      p.rewritten = ++p.changes;
      p.version = version;
   }

   private static void fail(Throwable e) {
      failed = true;
      filling = null;
      clear();
      AetherisClient.LOGGER.error("[particlepack] off, particles are drawn from their objects: packing failed", e);
   }

   public static void clear() {
      settle();
      seenWorld = null;

      for (ParticlePack.Pack p : PACKS) {
         if (p != null) {
            p.clear();
         }
      }
   }

   public static void beginRender() {
      cursor = 0;
      active = false;
      ParticleList.beginRender();
   }

   static boolean listed() {
      return ON && on && !failed && ParticleList.ready() && open();
   }

   public static boolean active() {
      return active;
   }

   public static void endRender() {
      active = false;
      ParticleList.endRender();
   }

   public static void fill(C_16190149 renderer, C_42232651 view, float partialTicks) {
      active = false;
      List<C_47540058>[][] layers = ((ParticleJob.Layers)renderer).aetheris$fxLayers();
      int g = cursor;

      while (g < 6 && layers[g >> 1][g & 1].isEmpty()) {
         g++;
      }

      cursor = g + 1;
      if (g < 6 && ON && on && !failed && !ParticleJob.active() && partialTicks >= 0.0F && open()) {
         C_93396801 wr = C_96603444.m_23865043().m_74061400();
         if (wr.m_34710145() == 0 && wr instanceof QuadWriter.Sink sink && sink.aetheris$quad(true) != null) {
            settle();
            if (!failed) {
               List<C_47540058> list = layers[g >> 1][g & 1];
               ParticlePack.Pack p = PACKS[g];
               if (p == null) {
                  PACKS[g] = p = new ParticlePack.Pack(g);
               }

               try {
                  sync(p, list);
               } catch (RuntimeException var10) {
                  fail(var10);
                  return;
               }

               p.used = true;
               active = true;
               if (!ParticleList.draw(g, p, partialTicks)) {
                  draw(p, wr, view, partialTicks);
                  if (check) {
                     check(p, list, wr, view, partialTicks);
                  }
               } else {
                  if (COUNT || check) {
                     packed = packed + p.count;
                     listed = listed + p.count;
                  }

                  if (check) {
                     checked = checked + p.count;
                     mismatches = mismatches + (ParticleList.check(g, list, view, partialTicks) ? 0L : 1L);
                  }
               }
            }
         }
      }
   }

   private static void sync(ParticlePack.Pack p, List<C_47540058> list) {
      int n = list.size();
      int same = 0;
      if (p.version == version) {
         same = sameUntil(p.from, list, Math.min(p.count, n));
         if (same == n && n == p.count && p.epoch == LightMemo.epoch) {
            return;
         }
      }

      long c0 = COUNT ? ThreadCycles.now() : 0L;
      int epoch = LightMemo.epoch;
      if (same == 0) {
         p.world = list.get(0).f_94306729;
      }

      lightNow(p.world);
      boolean grew = p.version == version && same == p.count && n > same;
      boolean changed = !grew && (p.version != version || same != n || n != p.count);
      if (same > 0 && p.epoch != epoch) {
         changed |= relight(p, same);
      }

      p.room(n);

      for (int i = same; i < n; i++) {
         pack(p, i, list.get(i));
      }

      for (int i = n; i < p.count; i++) {
         p.from[i] = null;
      }

      p.count = n;
      p.version = version;
      p.epoch = epoch;
      if (grew || changed) {
         p.changes++;
      }

      if (changed) {
         p.rewritten = p.changes;
      }

      if (COUNT) {
         syncs++;
         syncCycles = syncCycles + (ThreadCycles.now() - c0);
      }
   }

   private static int sameUntil(C_47540058[] from, List<C_47540058> list, int n) {
      int i = 0;

      while (i < n && from[i] == list.get(i)) {
         i++;
      }

      return i;
   }

   private static void pack(ParticlePack.Pack p, int i, C_47540058 fx) {
      p.from[i] = fx;
      int l = i * 4;
      int kind = kind(fx.getClass());
      if (kind != 0
         && fx.f_94306729 == p.world
         && (
            kind != 14 && kind != 15
               ? ((ParticlePack.Source)fx).aetheris$pack(p.pos, p.look, p.age, p.cell, i)
               : ((ParticlePack.Source)fx).aetheris$packIcon(p.pos, p.look, p.age, p.cell, p.icons(), i, kind == 15)
         )) {
         if (kind >= 11) {
            special(p, i, fx, kind);
         } else if (kind == 9) {
            p.look[l] = p.look[l] | 2048;
         } else if (kind == 10) {
            p.look[l] = p.look[l] | 3072;
            p.look[l + 3] = Float.floatToRawIntBits(((EntityPortalFXPackAccessor)fx).aetheris$packFullScale());
         } else if (kind != 1) {
            p.look[l + 3] = Float.floatToRawIntBits(fullScale(fx, kind));
            if (!((float)p.age[i * 2] / p.age[i * 2 + 1] * 32.0F >= 1.0F)) {
               p.look[l] = p.look[l] | 512;
            }
         }

         light(p, i);
      } else {
         p.look[l] = -1;
      }
   }

   private static void special(ParticlePack.Pack p, int i, C_47540058 fx, int kind) {
      int l = i * 4;
      p.look[l] = p.look[l] | 131072;
      switch (kind) {
         case 11:
            p.look[l] = p.look[l] | 4096;
            p.look[l + 3] = Float.floatToRawIntBits(((EntityFlameFXPackAccessor)fx).aetheris$packFullScale());
            break;
         case 12:
            p.look[l] = p.look[l] | 8192;
            p.look[l + 3] = Float.floatToRawIntBits(((EntityLavaFXPackAccessor)fx).aetheris$packFullScale());
            break;
         case 13:
            if (((EntityDropParticleFXPackAccessor)fx).aetheris$packMaterial() != C_89604096.f_99458234) {
               p.look[l] = p.look[l] | 65536;
               p.look[l + 2] = 257;
            }
            break;
         case 14:
         case 15:
            p.look[l] = p.look[l] | 32768;
            break;
         case 16:
            p.look[l] = p.look[l] | 65536;
            p.look[l + 2] = 15728880;
            int age = p.age[i * 2];
            int maxAge = p.age[i * 2 + 1];
            if (((EntitySparkFXPackAccessor)fx).aetheris$packTwinkle() && age >= maxAge / 3 && (age + maxAge) / 3 % 2 != 0) {
               p.look[l + 3] = 0;
            }
            break;
         case 17:
            p.look[l] = p.look[l] | 49152;
            float[] uv = p.icons();
            uv[l] = 0.5F;
            uv[l + 1] = 0.25F;
            uv[l + 2] = 0.125F;
            uv[l + 3] = 0.375F;
            p.look[l + 3] = Float.floatToRawIntBits(71.0F);
            break;
         default:
            p.look[l + 3] = 0;
      }
   }

   private static void light(ParticlePack.Pack p, int i) {
      int l = i * 4;
      int cell = p.look[l];
      if ((cell & 65536) == 0) {
         int light = lightAt(p.world, p.cell[i * 3], p.cell[i * 3 + 1], p.cell[i * 3 + 2]);
         if ((cell & 133120) != 0) {
            if ((cell & 2048) != 0) {
               light = glow(light, p.age[i * 2], p.age[i * 2 + 1]);
            } else if ((cell & 4096) != 0) {
               light &= 16711935;
            } else if ((cell & 8192) != 0) {
               light = 240 | light & 0xFF0000;
            } else if (light == 0 && p.from[i] instanceof C_13986175) {
               C_32594356 from = ((EntityDiggingFXPackAccessor)p.from[i]).aetheris$packSource();
               light = from == null ? 0 : lightAt(p.world, from.m_32364273(), from.m_62825721(), from.m_23514936());
            }
         }

         p.look[l + 2] = light;
      }
   }

   private static int glow(int light, int age, int maxAge) {
      float f = (float)age / maxAge;
      f *= f;
      f *= f;
      int sky = (light >> 16 & 0xFF) + (int)(f * 15.0F * 16.0F);
      return light & 0xFF | (sky > 240 ? 240 : sky) << 16;
   }

   private static int kind(Class<?> c) {
      if (c == C_66564777.class) {
         return 1;
      } else if (c == C_89812909.class) {
         return 2;
      } else if (c == C_77955669.class || c == C_99553402.class) {
         return 3;
      } else if (c == C_36959400.class) {
         return 4;
      } else if (c == C_46601080.class
         || c == C_85349123.class
         || c == C_45898477.class
         || c == C_80518613.class
         || c == C_92343016.class
         || c == C_07929715.class
         || c == C_62281153.class) {
         return 1;
      } else if (c == C_63701906.class) {
         return 7;
      } else if (c == C_17842697.class) {
         return 5;
      } else if (c == C_08627449.class) {
         return 6;
      } else if (c == C_84093255.class) {
         return 8;
      } else if (c == C_00465824.class) {
         return 10;
      } else if (c == C_40435978.class) {
         return 9;
      } else if (!listedKinds) {
         return 0;
      } else if (c == C_13986175.class || c == C_05507225.class || c == C_47900077.class) {
         return 14;
      } else if (c == C_68907513.class) {
         return 11;
      } else if (c == C_51396237.class) {
         return 12;
      } else if (c == C_48201836.class) {
         return 13;
      } else if (c == C_68080401.class) {
         return 16;
      } else if (c == C_51138243.class) {
         return 17;
      } else if (c == C_75904072.class) {
         return 15;
      } else {
         return c != C_61658427.class && c != C_57598519.class ? 0 : 18;
      }
   }

   private static float fullScale(C_47540058 fx, int kind) {
      return switch (kind) {
         case 2 -> ((EntityReddustFXPackAccessor)fx).aetheris$packFullScale();
         case 3 -> ((EntitySmokeFXPackAccessor)fx).aetheris$packFullScale();
         case 4 -> ((EntityCloudFXPackAccessor)fx).aetheris$packFullScale();
         case 5 -> ((EntityHeartFXPackAccessor)fx).aetheris$packFullScale();
         case 6 -> ((EntityNoteFXPackAccessor)fx).aetheris$packFullScale();
         case 7 -> ((EntityCrit2FXPackAccessor)fx).aetheris$packFullScale();
         case 8 -> ((EntitySnowShovelFXPackAccessor)fx).aetheris$packFullScale();
         default -> throw new IllegalStateException("kind " + kind);
      };
   }

   private static boolean relight(ParticlePack.Pack p, int n) {
      if (COUNT) {
         relights++;
      }

      boolean changed = false;

      for (int i = 0; i < n; i++) {
         if (p.look[i * 4] >= 0) {
            int before = p.look[i * 4 + 2];
            light(p, i);
            changed |= p.look[i * 4 + 2] != before;
         }
      }

      return changed;
   }

   private static void lightNow(C_64041439 world) {
      if (world != seenWorld || seenEpoch != LightMemo.epoch) {
         seenWorld = world;
         seenEpoch = LightMemo.epoch;
         if (++seenStamp == 0) {
            Arrays.fill(SEEN_AT, 0);
            seenStamp = 1;
         }
      }
   }

   private static int lightAt(C_64041439 world, int x, int y, int z) {
      int h = (x * 31 + y) * 31 + z;
      h = (h ^ h >>> 10) & 1023;
      int s = h * 4;
      if (SEEN_AT[h] != seenStamp || SEEN[s] != x || SEEN[s + 1] != y || SEEN[s + 2] != z) {
         SEEN[s + 3] = light(world, x, y, z);
         SEEN[s] = x;
         SEEN[s + 1] = y;
         SEEN[s + 2] = z;
         SEEN_AT[h] = seenStamp;
      }

      return SEEN[s + 3];
   }

   private static int light(C_64041439 world, int x, int y, int z) {
      C_32594356 at = new C_32594356(x, y, z);
      return world.m_09893682(at) ? world.m_72193523(at, 0) : 0;
   }

   private static void draw(ParticlePack.Pack p, C_93396801 wr, C_42232651 view, float partialTicks) {
      partial = partialTicks;
      cx = C_47540058.f_37914722;
      cy = C_47540058.f_59479165;
      cz = C_47540058.f_68501249;
      rx = C_93577926.m_31936200();
      uy = C_93577926.m_22523009();
      rz = C_93577926.m_45107731();
      ux = C_93577926.m_75620942();
      uz = C_93577926.m_53664240();
      planes = ParticleCull.planes();
      double[] pos = p.pos;
      int[] look = p.look;
      int o = 0;
      int i = 0;

      for (int n = p.count; i < n; i++) {
         if ((look[i * 4] & -2147352576) != 0) {
            o = drawOther(p, i, o, wr, view);
         } else {
            o = quad(p, pos, look, i, o);
            if (o == 1792) {
               o = append(wr, o);
            }
         }
      }

      append(wr, o);
      if (COUNT || check) {
         packed = packed + p.count;
         inView = inView + wr.m_34710145() / 4;
      }
   }

   private static int append(C_93396801 wr, int ints) {
      if (ints > 0) {
         ((ParticleJob.Ints)wr).aetheris$appendInts(QUADS, ints);
      }

      return 0;
   }

   private static int quad(ParticlePack.Pack p, double[] pos, int[] look, int i, int o) {
      int l = i * 4;
      int q = i * 6;
      double t = partial;
      double px = pos[q];
      double py = pos[q + 2];
      double pz = pos[q + 4];
      float x = (float)(px + (pos[q + 1] - px) * t - cx);
      float y = (float)(py + (pos[q + 3] - py) * t - cy);
      float z = (float)(pz + (pos[q + 5] - pz) * t - cz);
      int cell = look[l];
      float scale = (cell & 1536) == 0 ? Float.intBitsToFloat(look[l + 3]) : grown(p, i, partial);
      if (CULL && outside(x, y, z, scale)) {
         return o;
      } else {
         float s = 0.1F * scale;
         int color = look[l + 1];
         int light = look[l + 2];
         int u = cell & 31;
         int v = (cell >> 5 & 15) + 1;
         int u0 = NEAR[u];
         int u1 = FAR[u];
         int v0 = NEAR[v];
         int v1 = FAR[v];
         float left = x - rx * s;
         float right = x + rx * s;
         float bottom = y - uy * s;
         float top = y + uy * s;
         float near = z - rz * s;
         float far = z + rz * s;
         float dx = ux * s;
         float dz = uz * s;
         int[] out = QUADS;
         vertex(out, o, left - dx, bottom, near - dz, u1, v1, color, light);
         vertex(out, o + 7, left + dx, top, near + dz, u1, v0, color, light);
         vertex(out, o + 14, right + dx, top, far + dz, u0, v0, color, light);
         vertex(out, o + 21, right - dx, bottom, far - dz, u0, v1, color, light);
         return o + 28;
      }
   }

   private static boolean outside(float x, float y, float z, float scale) {
      float r = -(0.2F * scale + 0.3F);

      for (float[] a : planes) {
         if (a[0] * x + a[1] * y + a[2] * z + a[3] < r) {
            return true;
         }
      }

      return false;
   }

   private static float grown(ParticlePack.Pack p, int i, float partialTicks) {
      float full = Float.intBitsToFloat(p.look[i * 4 + 3]);
      float f = (p.age[i * 2] + partialTicks) / p.age[i * 2 + 1];
      if ((p.look[i * 4] & 1024) != 0) {
         f = 1.0F - f;
         f *= f;
         f = 1.0F - f;
         return full * f;
      } else {
         return full * C_45510667.m_08389758(f * 32.0F, 0.0F, 1.0F);
      }
   }

   private static void vertex(int[] out, int o, float x, float y, float z, int u, int v, int color, int light) {
      QuadData.position(out, o, x, y, z);
      out[o + 3] = u;
      out[o + 4] = v;
      out[o + 5] = color;
      out[o + 6] = light;
   }

   private static int drawOther(ParticlePack.Pack p, int i, int ints, C_93396801 wr, C_42232651 view) {
      int o = append(wr, ints);
      C_47540058 fx = p.from[i];
      if (COUNT || check) {
         packed--;
         passed++;
         if (COUNT) {
            WITHOUT.computeIfAbsent(fx.getClass(), c -> new long[1])[0]++;
         }
      }

      try {
         float scale = CULL ? ParticleCull.scale(fx) : 0.0F;
         if (check) {
            if (checkScale.length <= i) {
               checkScale = Arrays.copyOf(checkScale, i * 2 + 64);
            }

            checkScale[i] = scale;
         }

         if (!CULL || ParticleCull.visible(fx, partial, scale, planes)) {
            fx.m_32469004(wr, view, partial, rx, uy, rz, ux, uz);
         }

         return o;
      } catch (Throwable var9) {
         C_95807626 report = C_95807626.m_88527793(var9, "Rendering Particle");
         report.m_56707617("Particle being rendered").m_16534273("Particle", fx::toString);
         throw new C_94377999(report);
      }
   }

   private static void check(ParticlePack.Pack p, List<C_47540058> list, C_93396801 wr, C_42232651 view, float partialTicks) {
      C_93396801 w = checkBuffer;
      if (w == null) {
         checkBuffer = w = new C_93396801(262144);
      }

      float[][] planes = ParticleCull.planes();
      int lightDiffers = 0;
      w.m_90389466(7, C_90362304.f_53443463);

      for (int i = 0; i < list.size(); i++) {
         C_47540058 fx = list.get(i);
         boolean record = (p.look[i * 4] & -2147352576) == 0;
         float scale = !record ? checkScale[i] : ((p.look[i * 4] & 1536) != 0 ? grown(p, i, partialTicks) : Float.intBitsToFloat(p.look[i * 4 + 3]));
         int light = light(
            fx.f_94306729, C_45510667.m_80489169(fx.f_78826675), C_45510667.m_80489169(fx.f_31030949 + fx.m_75246573()), C_45510667.m_80489169(fx.f_97691941)
         );
         if (record && p.look[i * 4 + 2] != ((p.look[i * 4] & 2048) == 0 ? light : fx.m_81920515(partialTicks))) {
            lightDiffers++;
         }

         if (!CULL || ParticleCull.visible(fx, partialTicks, scale, planes)) {
            fx.m_32469004(
               w,
               view,
               partialTicks,
               C_93577926.m_31936200(),
               C_93577926.m_22523009(),
               C_93577926.m_45107731(),
               C_93577926.m_75620942(),
               C_93577926.m_53664240()
            );
         }
      }

      w.m_21091689();
      int want = w.m_34710145() * 7;
      int got = wr.m_34710145() * 7;
      if (checkWant.length < want) {
         checkWant = new int[want * 2];
      }

      if (checkGot.length < got) {
         checkGot = new int[got * 2];
      }

      ((ParticleJob.Ints)w).aetheris$copyInts(checkWant, want);
      ((ParticleJob.Ints)wr).aetheris$copyInts(checkGot, got);
      checked = checked + list.size();
      int at = Arrays.mismatch(checkWant, 0, want, checkGot, 0, got);
      if ((at >= 0 || lightDiffers > 0) && mismatches++ < 5L) {
         AetherisClient.LOGGER
            .warn(
               "[particlepack] {} particles: {} ints from the records, {} from the particles, first difference at {}, {} differ in light",
               list.size(),
               got,
               want,
               at,
               lightDiffers
            );
      }
   }

   public static String offReason() {
      return !ON ? "switched off by property" : (gate == 0 ? "never asked" : (failed ? "packing failed, see the log" : off));
   }

   public static void test(boolean use) {
      ParticleList.tested = use;
      ParticleJob.held = use;
      check = use || Boolean.getBoolean("aetheris.diag.particlePackCheck");
      mismatches = 0L;
      checked = 0L;
      listed = 0L;
      passed = 0L;
      packed = 0L;
      ParticleList.testPrepared = 0L;
   }

   public static long testFollowed() {
      return FOLLOW ? ParticleList.testPrepared : -1L;
   }

   public static long[] testCounts() {
      return new long[]{packed, passed, checked, mismatches, listed};
   }

   private static String light() {
      return LightGate.ENTITIES ? null : "another mod changes the light (see [light])";
   }

   private static boolean open() {
      if (gate == 0) {
         String other = MixinTargets.changing(
            KNOWN,
            C_42232651.class,
            C_47540058.class,
            C_16190149.class,
            C_66564777.class,
            C_89812909.class,
            C_77955669.class,
            C_99553402.class,
            C_36959400.class,
            C_46601080.class,
            C_85349123.class,
            C_45898477.class,
            C_80518613.class,
            C_92343016.class,
            C_07929715.class,
            C_62281153.class,
            C_63701906.class,
            C_17842697.class,
            C_08627449.class,
            C_84093255.class,
            C_00465824.class,
            C_40435978.class
         );
         if (other == null) {
            other = light();
         }

         boolean lists = ParticleList.ON && CompatRecorder.full();
         String rest = lists && other == null
            ? MixinTargets.changing(
               KNOWN,
               C_68907513.class,
               C_51396237.class,
               C_48201836.class,
               C_13986175.class,
               C_05507225.class,
               C_47900077.class,
               C_68080401.class,
               C_51138243.class,
               C_57598519.class,
               C_75904072.class,
               C_61658427.class
            )
            : null;
         if (rest != null) {
            AetherisClient.LOGGER.info("[particlelist] flames, pieces of blocks, sparks and the like are drawn from their objects: {}", rest);
         }

         listedKinds = lists && rest == null;
         gate = other == null ? 1 : 2;
         off = other;
         if (other == null) {
            AetherisClient.LOGGER.info("[particlepack] on: only known mixins on the particle classes");
         } else {
            AetherisClient.LOGGER.info("[particlepack] off, particles are drawn from their objects: {}", other);
         }
      }

      return gate == 1;
   }

   public static String finishRow(long frames) {
      if (perUs == 0.0) {
         perUs = ThreadCycles.perNanosecond(5) * 1000.0;
      }

      long f = Math.max(1L, frames);
      String s = String.format(
         Locale.ROOT,
         ",%d,%d,%d,%d,%.1f,%d,%d,%d,%d,%d,%d,%d",
         packed / f,
         passed / f,
         inView / f,
         syncs,
         perUs > 0.0 ? syncCycles / perUs / f : 0.0,
         relights,
         checked,
         mismatches,
         listed / f,
         ParticleList.sent(),
         ParticleList.sentRecords(),
         follower == null ? 0L : follower.waited() / 1000L
      );
      mismatches = 0L;
      checked = 0L;
      relights = 0L;
      syncCycles = 0L;
      syncs = 0L;
      inView = 0L;
      passed = 0L;
      packed = 0L;
      listed = 0L;
      classFrames += frames;
      if (++classRows == 20) {
         StringBuilder b = new StringBuilder();
         WITHOUT.entrySet()
            .stream()
            .sorted((x, y) -> Long.compare(y.getValue()[0], x.getValue()[0]))
            .limit(12L)
            .forEach(
               e -> b.append(' ')
                  .append(e.getKey().getSimpleName())
                  .append(' ')
                  .append(String.format(Locale.ROOT, "%.1f", (double)e.getValue()[0] / Math.max(1L, classFrames)))
            );
         AetherisClient.LOGGER.info("[particlepack] without a record, per frame:{}", b.length() == 0 ? " none" : b);
         WITHOUT.clear();
         classRows = 0;
         classFrames = 0;
      }

      return s;
   }

   static {
      for (int i = 0; i < 17; i++) {
         float near = (i - 1) / 16.0F;
         NEAR[i] = Float.floatToRawIntBits(near);
         FAR[i] = Float.floatToRawIntBits(near + 0.0624375F);
      }

      FOLLOW = ParticleList.ON
         && Opt.enabled("particleticks")
         && Runtime.getRuntime().availableProcessors() >= PerfConfig.integer("aetheris.particlejob.mincores", 6);
      PACKS = new ParticlePack.Pack[6];
      QUADS = new int[1792];
      follow = true;
      on = true;
      SEEN = new int[4096];
      SEEN_AT = new int[1024];
      check = Boolean.getBoolean("aetheris.diag.particlePackCheck");
      WITHOUT = new HashMap<>();
      checkWant = new int[0];
      checkGot = new int[0];
      checkScale = new float[0];
      WorldEnd.onLeave(ParticlePack::clear);
      KNOWN = Set.of(
         "dev.aetheris.mc189.mixin.BlockParticleFilterMixin",
         "dev.aetheris.mc189.mixin.DynamicLightsEntityMixin",
         "dev.aetheris.mc189.mixin.FreeLookParticlesMixin",
         "dev.aetheris.mc189.mixin.HitParticlesMixin",
         "dev.aetheris.mc189.mixin.OwnMovementParticlesMixin",
         "dev.aetheris.mc189.mixin.RecordEffectsMixin",
         "dev.aetheris.mc189.perf.mixin.arcentity.EntityArcEntityMixin",
         "dev.aetheris.mc189.perf.mixin.boxmemo.EntityBoxMemoMixin",
         "dev.aetheris.mc189.perf.mixin.capfast.EntityCapFastMixin",
         "dev.aetheris.mc189.perf.mixin.compat.EffectRendererCompatMixin",
         "dev.aetheris.mc189.perf.mixin.deadparticles.EffectRendererDeadParticlesMixin",
         "dev.aetheris.mc189.perf.mixin.deadparticles.EntityFXAddedMixin",
         "dev.aetheris.mc189.perf.mixin.diagparticle.EffectRendererParticleTimeMixin",
         "dev.aetheris.mc189.perf.mixin.diagterrainonly.EffectRendererTerrainOnlyMixin",
         "dev.aetheris.mc189.perf.mixin.diagtick.EffectRendererTickPartsMixin",
         "dev.aetheris.mc189.perf.mixin.diagtick.EntityTickPartsMixin",
         "dev.aetheris.mc189.perf.mixin.entcull.EntityCullFlagMixin",
         "dev.aetheris.mc189.perf.mixin.groupmemo.EntityGroupMemoMixin",
         "dev.aetheris.mc189.perf.mixin.idlestands.EntityIdleMixin",
         "dev.aetheris.mc189.perf.mixin.labelkeep.EntityLabelKeepMixin",
         "dev.aetheris.mc189.perf.mixin.lighthooks.EntityLightHooksMixin",
         "dev.aetheris.mc189.perf.mixin.lightmemo.EntityLightMemoMixin",
         "dev.aetheris.mc189.perf.mixin.parallel.EntityParallelMixin",
         "dev.aetheris.mc189.perf.mixin.particleair.EffectRendererParticleAirMixin",
         "dev.aetheris.mc189.perf.mixin.particleair.EntityFXParticleAirMixin",
         "dev.aetheris.mc189.perf.mixin.particleair.EntityFireAccessor",
         "dev.aetheris.mc189.perf.mixin.particlecollide.EffectRendererParticleCollideMixin",
         "dev.aetheris.mc189.perf.mixin.particlejob.EffectRendererParticleJobMixin",
         "dev.aetheris.mc189.perf.mixin.particlepack.EffectRendererParticlePackMixin",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityCloudFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityCrit2FXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityDiggingFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityDropParticleFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityFXPackMixin",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityFlameFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityHeartFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityLavaFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityNoteFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityPortalFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntityReddustFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntitySmokeFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntitySnowShovelFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particlepack.EntitySparkFXPackAccessor",
         "dev.aetheris.mc189.perf.mixin.particleplayer.EffectRendererParticlePlayerMixin",
         "dev.aetheris.mc189.perf.mixin.particleplayer.EntityCloudFXParticlePlayerMixin",
         "dev.aetheris.mc189.perf.mixin.particles.EffectRendererMixin",
         "dev.aetheris.mc189.perf.mixin.particles.EntityFXAccessor",
         "dev.aetheris.mc189.perf.mixin.quads.ParticleQuadMixin",
         "dev.aetheris.mc189.perf.mixin.rendermemo.EntityRenderMemoMixin",
         "dev.aetheris.mc189.perf.mixin.shadowfast.EntityShadowFastMixin",
         "dev.aetheris.mc189.perf.mixin.tickscene.EntitySceneMixin"
      );
      HEADER = COUNT
         ? ",pack_records,pack_objects,pack_view,pack_syncs,pack_sync_us,pack_relights,pack_checked,pack_mismatches,pack_listed,pack_lists_sent,pack_records_sent,pack_wait_us"
         : "";
   }

   static final class Pack {
      final int group;
      C_47540058[] from = new C_47540058[128];
      double[] pos = new double[768];
      int[] look = new int[512];
      int[] age = new int[256];
      int[] cell = new int[384];
      float[] uv = new float[0];
      int count;
      int changes;
      int rewritten;
      int version = -1;
      int epoch;
      C_64041439 world;
      boolean used;
      boolean drawn;

      Pack(int group) {
         this.group = group;
      }

      void room(int n) {
         if (this.from.length < n) {
            int cap = Math.max(n, this.from.length * 2);
            this.from = Arrays.copyOf(this.from, cap);
            this.pos = Arrays.copyOf(this.pos, cap * 6);
            this.look = Arrays.copyOf(this.look, cap * 4);
            this.age = Arrays.copyOf(this.age, cap * 2);
            this.cell = Arrays.copyOf(this.cell, cap * 3);
            if (this.uv.length > 0) {
               this.uv = Arrays.copyOf(this.uv, cap * 4);
            }
         }
      }

      float[] icons() {
         if (this.uv.length == 0) {
            this.uv = new float[this.from.length * 4];
         }

         return this.uv;
      }

      void clear() {
         Arrays.fill(this.from, null);
         this.count = 0;
         this.rewritten = ++this.changes;
         this.world = null;
      }
   }

   public interface Source {
      boolean aetheris$pack(double[] var1, int[] var2, int[] var3, int[] var4, int var5);

      boolean aetheris$packIcon(double[] var1, int[] var2, int[] var3, int[] var4, float[] var5, int var6, boolean var7);
   }
}
