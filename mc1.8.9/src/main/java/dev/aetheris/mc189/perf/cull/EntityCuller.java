package dev.aetheris.mc189.perf.cull;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.diag.TickCost;
import dev.aetheris.mc189.perf.PerfConfig;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_13509111;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_22460678;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_44627882;
import net.minecraft.unmapped.C_44755940;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_57383223;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_71021207;
import net.minecraft.unmapped.C_78879162;
import net.minecraft.unmapped.C_80160488;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_85546361;
import net.minecraft.unmapped.C_93318205;

public final class EntityCuller {
   private static final double MIN_DISTANCE_SQ = PerfConfig.distanceSq("aetheris.entcull.minDistance", 6.0);
   private static final double ENTITY_MARGIN = PerfConfig.number("aetheris.entcull.entityMargin", 0.5);
   private static final double TILE_MARGIN = PerfConfig.number("aetheris.entcull.tileMargin", 0.3);
   private static final double JUMP_DISTANCE_SQ = 64.0;
   private static final int RESUME_DELAY_TICKS = 3;
   private static final int STALL_TICKS = 60;
   private static final boolean DEBUG = PerfConfig.bool("aetheris.entcull.debug", false);
   private static final boolean FAST = PerfConfig.bool("aetheris.entcull.fast", true);
   public static final boolean FAST_AB = Boolean.getBoolean("aetheris.diag.entcullFastAB");
   private static final double RANGE_MARGIN = 8.0;
   private static volatile boolean fastAbOff = FAST_AB;
   private static int abRow;
   private static long rowBusyNs;
   private static long rowTested;
   private static long rowSubmits;
   public static volatile boolean active;
   public static boolean abOff;
   private static final EntityCuller.Snapshot SNAP = new EntityCuller.Snapshot(null);
   private static volatile boolean busy;
   private static volatile int epoch;
   private static Thread worker;
   private static int tick;
   private static int resumeTick;
   private static boolean clearPending;
   private static C_64041439 lastWorld;
   private static double lastCamX;
   private static double lastCamY;
   private static double lastCamZ;
   private static boolean haveLastCam;
   private static int submitTick;
   private static volatile int statCandidates;
   private static volatile int statOccluded;
   private static volatile long statBusyNs;
   private static volatile long statTested;
   private static volatile long statSubmits;
   private static boolean forget;
   private static final boolean KEEP_TILES = PerfConfig.bool("aetheris.entcull.keepTiles", true);
   private static final boolean TILES_CHECK = Boolean.getBoolean("aetheris.diag.entcullTilesCheck");
   private static final Class<?>[] TILE_CLASSES = new Class[]{
      C_51369719.class, C_22460678.class, C_85546361.class, C_44755940.class, C_13509111.class, C_57383223.class
   };
   private static final EntityCuller.Snapshot TILES = new EntityCuller.Snapshot(SNAP);
   private static final AtomicInteger TILE_CHANGES = new AtomicInteger();
   private static int tileChangesSeen = -1;
   private static C_40735137[] tileSeen = new C_40735137[0];
   private static int tileCount;
   private static byte[] tileClass = new byte[0];
   private static int[] tilePos = new int[0];
   private static int[] tileReread = new int[0];
   private static int rereadCount;
   private static final double[] TILE_RANGE = new double[TILE_CLASSES.length];
   private static long tileChecks;
   private static long tileDifferences;
   private static long tileRebuilds;

   private EntityCuller() {
   }

   public static void onClientTick(Minecraft mc) {
      tick++;
      C_64041439 world = mc.f_26407825;
      C_42232651 view = mc.m_67314413();
      boolean ok = !abOff
         && world != null
         && mc.f_28396371 != null
         && view != null
         && mc.f_58088711.f_33865429 == 0
         && !mc.f_28396371.m_13836848()
         && !mc.f_28396371.f_95719371;
      if (ok) {
         double dx = view.f_78826675 - lastCamX;
         double dy = view.f_31030949 - lastCamY;
         double dz = view.f_97691941 - lastCamZ;
         boolean jumped = haveLastCam && dx * dx + dy * dy + dz * dz > 64.0;
         if (world != lastWorld || jumped) {
            invalidate();
         }

         lastCamX = view.f_78826675;
         lastCamY = view.f_31030949;
         lastCamZ = view.f_97691941;
         haveLastCam = true;
      } else {
         haveLastCam = false;
         if (active || SNAP.lastMode == 0) {
            invalidate();
         }
      }

      lastWorld = world;
      if (busy && tick - submitTick > 60) {
         active = false;
      } else if (!busy) {
         if (world == null || forget) {
            forget = false;
            forgetTiles();
         }

         if (!ok) {
            active = false;
            if (clearPending && world != null) {
               submit(mc, world, view, 1);
               clearPending = false;
            }
         } else if (tick < resumeTick) {
            active = false;
            if (clearPending) {
               submit(mc, world, view, 1);
               clearPending = false;
            }
         } else {
            active = true;
            submit(mc, world, view, 0);
         }
      }
   }

   public static void cameraMoved() {
      invalidate();
   }

   private static void invalidate() {
      epoch++;
      active = false;
      resumeTick = tick + 3;
      clearPending = true;
   }

   private static void submit(Minecraft mc, C_64041439 world, C_42232651 view, int mode) {
      EntityCuller.Snapshot s = SNAP;
      s.mode = mode;
      s.fast = FAST && !fastAbOff;
      s.epoch = epoch;
      s.world = world;
      s.n = 0;
      s.tiles = null;
      if (mode == 0) {
         fillOrigins(s, view);
         fillCandidates(s, mc, world, view);
         if (s.n == 0 && s.tiles == null) {
            s.world = null;
            return;
         }
      } else {
         fillCandidatesForClear(s, world);
         if (s.n == 0) {
            s.lastMode = mode;
            s.world = null;
            return;
         }
      }

      s.lastMode = mode;
      s.tick = tick;
      submitTick = tick;
      busy = true;
      ensureWorker();
      LockSupport.unpark(worker);
   }

   private static void fillOrigins(EntityCuller.Snapshot s, C_42232651 view) {
      double ex = view.f_78826675;
      double ey = view.f_31030949 + view.m_75246573();
      double ez = view.f_97691941;
      double vx = view.f_78826675 - view.f_09368719;
      double vy = view.f_31030949 - view.f_93723721;
      double vz = view.f_97691941 - view.f_84066837;
      s.camX = ex;
      s.camY = ey;
      s.camZ = ez;
      int n = 0;
      n = setOrigin(s, n, ex, ey, ez);
      boolean still = vx == 0.0 && vy == 0.0 && vz == 0.0;
      if (!still || !s.fast) {
         n = setOrigin(s, n, ex + vx, ey + vy, ez + vz);
         n = setOrigin(s, n, ex + 2.0 * vx, ey + 2.0 * vy, ez + 2.0 * vz);
      }

      if (vx * vx + vy * vy + vz * vz > 0.0025) {
         n = setOrigin(s, n, view.f_09368719, view.f_93723721 + view.m_75246573(), view.f_84066837);
      }

      s.originCount = n;
   }

   private static int setOrigin(EntityCuller.Snapshot s, int n, double x, double y, double z) {
      s.ox[n] = x;
      s.oy[n] = y;
      s.oz[n] = z;
      return n + 1;
   }

   private static void fillCandidates(EntityCuller.Snapshot s, Minecraft mc, C_64041439 world, C_42232651 view) {
      C_42232651 player = mc.f_28396371;
      List<C_42232651> entities = world.f_97717459;
      int i = 0;

      for (int size = entities.size(); i < size; i++) {
         C_42232651 e = entities.get(i);
         if (e != null && !e.f_42219270) {
            C_82690114 bb = e.m_41837471();
            boolean always = e == player
               || e == view
               || e.f_80637786
               || e.f_03824457 != null
               || e.f_31600557 != null
               || e instanceof C_71021207
               || e instanceof C_80160488
               || e instanceof C_78879162 && ((C_78879162)e).m_12360046()
               || e instanceof C_21461336 && ((C_21461336)e).m_58665741()
               || bb == null
               || bb.m_88345813()
               || bb.m_96315807() == 0.0;
            if (!always && s.fast && beyondRange(e, s.camX, s.camY, s.camZ)) {
               always = true;
            }

            double margin = ENTITY_MARGIN;
            if (!always) {
               double sp = Math.abs(e.f_78826675 - e.f_09368719) + Math.abs(e.f_31030949 - e.f_93723721) + Math.abs(e.f_97691941 - e.f_84066837);
               margin += 2.0 * Math.min(sp, 4.0);
            }

            add(s, e, bb, margin, 0.0, always);
         }
      }

      long t0 = TickCost.begin();
      if (TickCost.use(KEEP_TILES)) {
         int from = s.n;
         keepTiles(s, world);
         if (TILES_CHECK) {
            checkTiles(s, from, world);
         }
      } else {
         fillTiles(s, world);
      }

      TickCost.end(TickCost.Item.CULL_TILES, t0);
   }

   private static void fillTiles(EntityCuller.Snapshot s, C_64041439 world) {
      List<C_40735137> tiles = world.f_26916838;
      int i = 0;

      for (int size = tiles.size(); i < size; i++) {
         C_40735137 te = tiles.get(i);
         if (te != null && !te.m_36387514() && isCullableTile(te)) {
            addTile(s, te);
         }
      }
   }

   private static void addTile(EntityCuller.Snapshot s, C_40735137 te) {
      C_32594356 p = te.m_98430793();
      double up = te instanceof C_13509111 ? 1.0 : 0.0;
      addTile(s, te, p.m_32364273(), p.m_62825721(), p.m_23514936(), up, s.fast && beyondRange(te, s.camX, s.camY, s.camZ));
   }

   private static void addTile(EntityCuller.Snapshot s, C_40735137 te, int x, int y, int z, double up, boolean beyond) {
      int idx = s.n;
      if (idx == s.targets.length) {
         s.grow();
      }

      s.targets[idx] = te;
      s.always[idx] = beyond;
      s.n = idx + 1;
      if (!beyond) {
         s.minX[idx] = x - TILE_MARGIN;
         s.minY[idx] = y - TILE_MARGIN;
         s.minZ[idx] = z - TILE_MARGIN;
         s.maxX[idx] = x + 1 + TILE_MARGIN;
         s.maxY[idx] = y + 1 + up + TILE_MARGIN;
         s.maxZ[idx] = z + 1 + TILE_MARGIN;
      }
   }

   public static void tileChanged() {
      TILE_CHANGES.incrementAndGet();
   }

   private static void keepTiles(EntityCuller.Snapshot s, C_64041439 world) {
      List<C_40735137> tiles = world.f_26916838;
      int size = tiles.size();
      int changes = TILE_CHANGES.get();
      boolean same = changes == tileChangesSeen && size == tileCount;
      C_40735137[] seen = tileSeen;

      for (int i = 0; same && i < size; i++) {
         same = seen[i] == tiles.get(i);
      }

      if (!same) {
         tileChangesSeen = changes;
         readTiles(tiles, size);
      }

      EntityCuller.Snapshot b = TILES;
      b.fast = s.fast;
      b.camX = s.camX;
      b.camY = s.camY;
      b.camZ = s.camZ;
      b.originCount = s.originCount;
      Arrays.fill(TILE_RANGE, -1.0);

      for (int i = 0; i < b.n; i++) {
         boolean beyond = false;
         if (s.fast) {
            double dx = tilePos[i * 3] + 0.5 - s.camX;
            double dy = tilePos[i * 3 + 1] + 0.5 - s.camY;
            double dz = tilePos[i * 3 + 2] + 0.5 - s.camZ;
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz) - 8.0;
            if (d > 0.0) {
               double range = TILE_RANGE[tileClass[i]];
               if (range < 0.0) {
                  range = ((C_40735137)b.targets[i]).m_63676680();
                  TILE_RANGE[tileClass[i]] = range;
               }

               beyond = d * d >= range;
            }
         }

         b.always[i] = beyond;
      }

      s.tiles = b.n > 0 ? b : null;

      for (int i = 0; i < rereadCount; i++) {
         addTile(s, tiles.get(tileReread[i]));
      }
   }

   private static void readTiles(List<C_40735137> tiles, int size) {
      tileRebuilds++;
      if (size > tileSeen.length) {
         int cap = Math.max(size, tileSeen.length * 2);
         tileSeen = Arrays.copyOf(tileSeen, cap);
         tileClass = new byte[cap];
         tilePos = new int[cap * 3];
         tileReread = new int[cap];
      }

      EntityCuller.Snapshot b = TILES;
      int before = b.n;
      b.n = 0;
      rereadCount = 0;

      for (int i = 0; i < size; i++) {
         C_40735137 te = tiles.get(i);
         tileSeen[i] = te;
         if (te != null && !te.m_36387514() && isCullableTile(te)) {
            int k = 0;

            while (k < TILE_CLASSES.length && te.getClass() != TILE_CLASSES[k]) {
               k++;
            }

            if (k == TILE_CLASSES.length) {
               tileReread[rereadCount++] = i;
            } else {
               C_32594356 p = te.m_98430793();
               int n = b.n;
               tileClass[n] = (byte)k;
               tilePos[n * 3] = p.m_32364273();
               tilePos[n * 3 + 1] = p.m_62825721();
               tilePos[n * 3 + 2] = p.m_23514936();
               addTile(b, te, p.m_32364273(), p.m_62825721(), p.m_23514936(), te instanceof C_13509111 ? 1.0 : 0.0, false);
            }
         }
      }

      if (b.n < before) {
         Arrays.fill(b.targets, b.n, before, null);
      }

      if (size < tileCount) {
         Arrays.fill(tileSeen, size, tileCount, null);
      }

      tileCount = size;
   }

   private static void worldLeft() {
      lastWorld = null;
      if (busy) {
         forget = true;
      } else {
         forgetTiles();
      }
   }

   private static void forgetTiles() {
      if (tileCount > 0) {
         Arrays.fill(tileSeen, 0, tileCount, null);
         Arrays.fill(TILES.targets, 0, TILES.n, null);
         TILES.n = 0;
         tileCount = 0;
         rereadCount = 0;
      }
   }

   private static void checkTiles(EntityCuller.Snapshot s, int from, C_64041439 world) {
      EntityCuller.Snapshot f = new EntityCuller.Snapshot(null);
      f.fast = s.fast;
      f.camX = s.camX;
      f.camY = s.camY;
      f.camZ = s.camZ;
      fillTiles(f, world);
      EntityCuller.Snapshot b = TILES;
      int kept = s.tiles == null ? 0 : b.n;
      boolean same = f.n == kept + s.n - from;
      if (same && s.n == from) {
         for (int i = 0; same && i < f.n; i++) {
            same = f.targets[i] == b.targets[i]
               && f.always[i] == b.always[i]
               && (
                  f.always[i]
                     || f.minX[i] == b.minX[i]
                        && f.minY[i] == b.minY[i]
                        && f.minZ[i] == b.minZ[i]
                        && f.maxX[i] == b.maxX[i]
                        && f.maxY[i] == b.maxY[i]
                        && f.maxZ[i] == b.maxZ[i]
               );
         }
      }

      tileChecks++;
      if (!same && tileDifferences++ == 0L) {
         AetherisClient.LOGGER.warn("[entcull] tile check: {} kept candidates, {} fresh", kept + s.n - from, f.n);
      }

      if (tileChecks == 1L || tileChecks % 200L == 0L) {
         AetherisClient.LOGGER
            .info(
               "[entcull] tile check: {} ticks, {} candidates in this one, list read {} times, {} differences", tileChecks, f.n, tileRebuilds, tileDifferences
            );
      }
   }

   private static void add(EntityCuller.Snapshot s, Object target, C_82690114 bb, double margin, double up, boolean always) {
      int idx = s.n;
      if (idx == s.targets.length) {
         s.grow();
      }

      s.targets[idx] = target;
      s.minX[idx] = bb.f_87518512 - margin;
      s.minY[idx] = bb.f_80314167 - margin;
      s.minZ[idx] = bb.f_85940458 - margin;
      s.maxX[idx] = bb.f_89130367 + margin;
      s.maxY[idx] = bb.f_98553650 + margin + up;
      s.maxZ[idx] = bb.f_24562106 + margin;
      s.always[idx] = always;
      s.n = idx + 1;
   }

   private static void fillCandidatesForClear(EntityCuller.Snapshot s, C_64041439 world) {
      List<C_42232651> entities = world.f_97717459;
      int i = 0;

      for (int size = entities.size(); i < size; i++) {
         C_42232651 e = entities.get(i);
         if (e != null && ((CullFlag)e).aetheris$isOccluded()) {
            addClear(s, e);
         }
      }

      List<C_40735137> tiles = world.f_26916838;
      int ix = 0;

      for (int sizex = tiles.size(); ix < sizex; ix++) {
         C_40735137 te = tiles.get(ix);
         if (te != null && ((CullFlag)te).aetheris$isOccluded()) {
            addClear(s, te);
         }
      }
   }

   private static void addClear(EntityCuller.Snapshot s, Object target) {
      int idx = s.n;
      if (idx == s.targets.length) {
         s.grow();
      }

      s.targets[idx] = target;
      s.always[idx] = true;
      s.n = idx + 1;
   }

   private static boolean beyondRange(C_42232651 e, double cx, double cy, double cz) {
      double dx = e.f_78826675 - cx;
      double dy = e.f_31030949 - cy;
      double dz = e.f_97691941 - cz;
      double d = Math.sqrt(dx * dx + dy * dy + dz * dz) - 8.0;
      return d > 0.0 && !e.m_42189360(d * d);
   }

   private static boolean beyondRange(C_40735137 te, double cx, double cy, double cz) {
      double d = Math.sqrt(te.m_88525252(cx, cy, cz)) - 8.0;
      return d > 0.0 && d * d >= te.m_63676680();
   }

   public static String finishRow() {
      long busyNs = statBusyNs;
      long tested = statTested;
      long subs = statSubmits;
      String f = ","
         + (fastAbOff ? 0 : 1)
         + ","
         + String.format(Locale.ROOT, "%.1f", (busyNs - rowBusyNs) / 1000000.0)
         + ","
         + (tested - rowTested)
         + ","
         + (subs - rowSubmits);
      rowBusyNs = busyNs;
      rowTested = tested;
      rowSubmits = subs;
      abRow = abRow + 1 & 7;
      fastAbOff = (150 >>> abRow & 1) == 0;
      return f;
   }

   private static boolean isCullableTile(C_40735137 te) {
      return te instanceof C_51369719
         || te instanceof C_22460678
         || te instanceof C_85546361
         || te instanceof C_44755940
         || te instanceof C_13509111
         || te instanceof C_57383223;
   }

   private static synchronized void ensureWorker() {
      if (worker == null) {
         Thread t = new Thread(new EntityCuller.Worker(), "Aetheris EntityCull");
         t.setDaemon(true);
         t.setPriority(4);
         worker = t;
         t.start();
      }
   }

   static {
      WorldEnd.onLeave(EntityCuller::worldLeft);
   }

   private static final class Snapshot {
      static final int MODE_NORMAL = 0;
      static final int MODE_CLEAR = 1;
      int mode;
      int lastMode = -1;
      int epoch;
      int tick;
      C_64041439 world;
      double camX;
      double camY;
      double camZ;
      int originCount;
      boolean fast;
      final double[] ox;
      final double[] oy;
      final double[] oz;
      int n;
      Object[] targets = new Object[512];
      EntityCuller.Snapshot tiles;
      double[] minX = new double[512];
      double[] minY = new double[512];
      double[] minZ = new double[512];
      double[] maxX = new double[512];
      double[] maxY = new double[512];
      double[] maxZ = new double[512];
      boolean[] always = new boolean[512];
      boolean[] occluded = new boolean[512];

      Snapshot(EntityCuller.Snapshot origins) {
         this.ox = origins == null ? new double[4] : origins.ox;
         this.oy = origins == null ? new double[4] : origins.oy;
         this.oz = origins == null ? new double[4] : origins.oz;
      }

      void grow() {
         int cap = this.targets.length * 2;
         this.targets = Arrays.copyOf(this.targets, cap);
         this.minX = Arrays.copyOf(this.minX, cap);
         this.minY = Arrays.copyOf(this.minY, cap);
         this.minZ = Arrays.copyOf(this.minZ, cap);
         this.maxX = Arrays.copyOf(this.maxX, cap);
         this.maxY = Arrays.copyOf(this.maxY, cap);
         this.maxZ = Arrays.copyOf(this.maxZ, cap);
         this.always = Arrays.copyOf(this.always, cap);
         this.occluded = Arrays.copyOf(this.occluded, cap);
      }
   }

   private static final class Worker implements Runnable {
      private C_44627882 provider;
      private C_14917579 chunk;
      private C_56057114[] sections;
      private boolean fast;
      private int chunkX = Integer.MIN_VALUE;
      private int chunkZ = Integer.MIN_VALUE;
      private long nextLog;
      private int hidden;
      private int tested;

      @Override
      public void run() {
         while (true) {
            if (!EntityCuller.busy) {
               LockSupport.park(this);
            } else {
               long t0 = System.nanoTime();

               try {
                  this.process(EntityCuller.SNAP);
               } catch (Throwable var4) {
                  if (EntityCuller.DEBUG) {
                     AetherisClient.LOGGER.warn("[entcull] worker error", var4);
                  }
               }

               EntityCuller.statBusyNs = EntityCuller.statBusyNs + (System.nanoTime() - t0);
               EntityCuller.statSubmits++;
               EntityCuller.busy = false;
            }
         }
      }

      private void process(EntityCuller.Snapshot s) {
         int n = s.n;
         if (s.mode == 1) {
            for (int i = 0; i < n; i++) {
               ((CullFlag)s.targets[i]).aetheris$setOccluded(false);
               s.targets[i] = null;
            }

            s.world = null;
         } else {
            this.provider = s.world.m_42764957();
            this.chunk = null;
            this.sections = null;
            this.chunkX = Integer.MIN_VALUE;
            this.chunkZ = Integer.MIN_VALUE;
            this.fast = s.fast;
            if (this.fast) {
               this.fast = OpaqueStates.ensure();
            }

            EntityCuller.Snapshot tiles = s.tiles;
            this.hidden = 0;
            this.tested = 0;
            this.examine(s);
            if (tiles != null) {
               this.examine(tiles);
            }

            if (s.epoch == EntityCuller.epoch) {
               this.publish(s);
               if (tiles != null) {
                  this.publish(tiles);
               }
            }

            EntityCuller.statCandidates = n + (tiles == null ? 0 : tiles.n);
            EntityCuller.statOccluded = this.hidden;
            EntityCuller.statTested = EntityCuller.statTested + this.tested;

            for (int i = 0; i < n; i++) {
               s.targets[i] = null;
            }

            s.world = null;
            this.provider = null;
            this.chunk = null;
            this.sections = null;
            if (EntityCuller.DEBUG) {
               long now = System.nanoTime();
               if (now > this.nextLog) {
                  this.nextLog = now + 5000000000L;
                  AetherisClient.LOGGER
                     .info("[entcull] {} candidates, {} marched, {} occluded (fast {})", EntityCuller.statCandidates, this.tested, this.hidden, this.fast);
               }
            }
         }
      }

      private void examine(EntityCuller.Snapshot s) {
         boolean[] occ = s.occluded;
         int i = 0;

         for (int n = s.n; i < n; i++) {
            boolean o = false;
            if (!s.always[i]) {
               this.tested++;

               try {
                  o = this.isOccluded(s, i);
               } catch (Throwable var7) {
                  o = false;
               }
            }

            occ[i] = o;
            if (o) {
               this.hidden++;
            }
         }
      }

      private void publish(EntityCuller.Snapshot s) {
         int i = 0;

         for (int n = s.n; i < n; i++) {
            ((CullFlag)s.targets[i]).aetheris$setOccluded(s.occluded[i]);
         }
      }

      private boolean isOccluded(EntityCuller.Snapshot s, int i) {
         double minX = s.minX[i];
         double minY = s.minY[i];
         double minZ = s.minZ[i];
         double maxX = s.maxX[i];
         double maxY = s.maxY[i];
         double maxZ = s.maxZ[i];
         double cx = s.camX;
         double cy = s.camY;
         double cz = s.camZ;
         double ddx = cx < minX ? minX - cx : (cx > maxX ? cx - maxX : 0.0);
         double ddy = cy < minY ? minY - cy : (cy > maxY ? cy - maxY : 0.0);
         double ddz = cz < minZ ? minZ - cz : (cz > maxZ ? cz - maxZ : 0.0);
         if (ddx * ddx + ddy * ddy + ddz * ddz < EntityCuller.MIN_DISTANCE_SQ) {
            return false;
         } else {
            int nx = lattice(maxX - minX);
            int ny = lattice(maxY - minY);
            int nz = lattice(maxZ - minZ);
            int origins = s.originCount;

            for (int o = 0; o < origins; o++) {
               if (!this.blocked(s.ox[o], s.oy[o], s.oz[o], (minX + maxX) * 0.5, (minY + maxY) * 0.5, (minZ + maxZ) * 0.5)) {
                  return false;
               }
            }

            double sx = (maxX - minX) / (nx - 1);
            double sy = (maxY - minY) / (ny - 1);
            double sz = (maxZ - minZ) / (nz - 1);

            for (int iy = 0; iy < ny; iy++) {
               double py = minY + sy * iy;
               boolean edgeY = iy == 0 || iy == ny - 1;

               for (int ix = 0; ix < nx; ix++) {
                  double px = minX + sx * ix;
                  boolean edgeX = ix == 0 || ix == nx - 1;

                  for (int iz = 0; iz < nz; iz++) {
                     if (edgeY || edgeX || iz == 0 || iz == nz - 1) {
                        double pz = minZ + sz * iz;

                        for (int ox = 0; ox < origins; ox++) {
                           if (!this.blocked(s.ox[ox], s.oy[ox], s.oz[ox], px, py, pz)) {
                              return false;
                           }
                        }
                     }
                  }
               }
            }

            return true;
         }
      }

      private static int lattice(double extent) {
         int n = (int)Math.ceil(extent / 1.3) + 1;
         return n < 2 ? 2 : (n > 6 ? 6 : n);
      }

      private boolean blocked(double ox, double oy, double oz, double tx, double ty, double tz) {
         int x = floor(ox);
         int y = floor(oy);
         int z = floor(oz);
         int ex = floor(tx);
         int ey = floor(ty);
         int ez = floor(tz);
         if (x == ex && y == ey && z == ez) {
            return false;
         } else {
            double dx = tx - ox;
            double dy = ty - oy;
            double dz = tz - oz;
            int stepX = dx > 0.0 ? 1 : (dx < 0.0 ? -1 : 0);
            int stepY = dy > 0.0 ? 1 : (dy < 0.0 ? -1 : 0);
            int stepZ = dz > 0.0 ? 1 : (dz < 0.0 ? -1 : 0);
            double tMaxX = stepX == 0 ? Double.POSITIVE_INFINITY : (stepX > 0 ? x + 1 - ox : ox - x) / Math.abs(dx);
            double tMaxY = stepY == 0 ? Double.POSITIVE_INFINITY : (stepY > 0 ? y + 1 - oy : oy - y) / Math.abs(dy);
            double tMaxZ = stepZ == 0 ? Double.POSITIVE_INFINITY : (stepZ > 0 ? z + 1 - oz : oz - z) / Math.abs(dz);
            double tDeltaX = stepX == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dx);
            double tDeltaY = stepY == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dy);
            double tDeltaZ = stepZ == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dz);
            int budget = Math.abs(ex - x) + Math.abs(ey - y) + Math.abs(ez - z) + 2;

            while (budget-- > 0) {
               if (tMaxX < tMaxY && tMaxX < tMaxZ) {
                  if (tMaxX > 1.0) {
                     return false;
                  }

                  x += stepX;
                  tMaxX += tDeltaX;
               } else if (tMaxY < tMaxZ) {
                  if (tMaxY > 1.0) {
                     return false;
                  }

                  y += stepY;
                  tMaxY += tDeltaY;
               } else {
                  if (tMaxZ > 1.0) {
                     return false;
                  }

                  z += stepZ;
                  tMaxZ += tDeltaZ;
               }

               if (x == ex && y == ey && z == ez) {
                  return false;
               }

               if (this.opaque(x, y, z)) {
                  return true;
               }
            }

            return false;
         }
      }

      private static int floor(double v) {
         int i = (int)v;
         return v < i ? i - 1 : i;
      }

      private boolean opaque(int x, int y, int z) {
         if (y >= 0 && y < 256) {
            int cx = x >> 4;
            int cz = z >> 4;
            if (cx != this.chunkX || cz != this.chunkZ) {
               this.chunk = this.provider.m_63148559(cx, cz);
               this.chunkX = cx;
               this.chunkZ = cz;
               C_14917579 c = this.chunk;
               this.sections = !this.fast || c == null || c.getClass() != C_14917579.class && c.getClass() != C_93318205.class ? null : c.m_38475086();
            }

            C_56057114[] secs = this.sections;
            if (secs != null) {
               int sy = y >> 4;
               C_56057114 e = sy < secs.length ? secs[sy] : null;
               if (e == null) {
                  return false;
               } else {
                  char[] data = e.m_62107772();
                  return OpaqueStates.opaque(data[(y & 15) << 8 | (z & 15) << 4 | x & 15]);
               }
            } else {
               C_14917579 c = this.chunk;
               if (c == null) {
                  return false;
               } else {
                  C_81592558 b = c.m_91143625(x, y, z);
                  return b != null && b.m_57757663();
               }
            }
         } else {
            return false;
         }
      }
   }
}
