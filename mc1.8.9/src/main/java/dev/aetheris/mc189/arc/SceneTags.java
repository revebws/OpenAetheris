package dev.aetheris.mc189.arc;

import dev.aetheris.arc.KeptTags;
import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.perf.MixinTargets;
import dev.aetheris.mc189.perf.cull.CullFlag;
import dev.aetheris.mc189.perf.cull.EntityCuller;
import dev.aetheris.mc189.perf.font.GlyphBatch;
import dev.aetheris.mc189.perf.font.LabelGlyphs;
import dev.aetheris.mc189.perf.font.LabelKeep;
import dev.aetheris.mc189.perf.font.LabelStream;
import dev.aetheris.mc189.perf.limits.EntityLimits;
import dev.aetheris.mc189.perf.limits.FastLabels;
import dev.aetheris.mc189.perf.limits.NameTagBatch;
import dev.aetheris.mc189.perf.mixin.holoskip.RenderHoloSkipInvoker;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82920792;

public final class SceneTags {
   public static final boolean ON = TickScene.ON && !"false".equals(System.getProperty("aetheris.diag.tickSceneTags"));
   public static final boolean CHECK = SceneTagCheck.ON;
   private static final int MOST = 2;
   private static final byte TODAY = 0;
   private static final byte KEPT = 1;
   private static final int HEIGHT = 14;
   private static final int ENTITY = 15;
   private static final int BOX = 16;
   private static final int COUNTS = 21;
   private static final int FACE = 6;
   private static final int BASE = 16;
   private static final int AXES = 12;
   private static final int VIEWER = 7;
   private static final KeptTags TAGS = new KeptTags();
   private static byte[] way = new byte[64];
   private static int[] firstTag = new int[64];
   private static int[] tagCount = new int[64];
   private static String[] texts = new String[64];
   private static LabelGlyphs.Run[] runs = new LabelGlyphs.Run[64];
   private static C_42232651[] owners = new C_42232651[64];
   private static int total;
   public static boolean taking;
   private static int taken;
   private static boolean odd;
   private static boolean comparing;
   private static final String[] takenText = new String[2];
   private static final float[] takenDistance = new float[2];
   private static final double[] takenX = new double[2];
   private static final double[] takenY = new double[2];
   private static final double[] takenZ = new double[2];
   private static final LabelGlyphs.Run[] takenRun = new LabelGlyphs.Run[2];
   private static final int[][] takenRecord = new int[2][24];
   private static final int[][] takenParts = new int[2][];
   private static final int[] takenInts = new int[2];
   private static boolean active;
   private static boolean waits;
   private static boolean buffered;
   private static boolean all = true;
   private static TickScene.Slot[] changed = new TickScene.Slot[16];
   private static int changedN;
   private static float partial;
   private static C_23014920 font;
   private static LabelGlyphs.Font glyphs;
   private static C_82920792 textures;
   private static C_42232651 viewed;
   private static boolean gui;
   private static int nick;
   private static int logos;
   private static int releases;
   private static long epoch;
   private static boolean pages;
   private static boolean decorations;
   private static int[] words = new int[64];
   private static int[] pageNames = new int[8];
   private static int pageN;
   private static int gate;
   private static boolean pairOn = true;
   private static long cKept;
   private static long cToday;
   private static long cHidden;
   private static long cLists;
   private static long cSent;

   private SceneTags() {
   }

   public static void pair(boolean on) {
      pairOn = on;
   }

   static void changedAll() {
      all = true;
   }

   static void changed(TickScene.Slot s) {
      if (!SceneTagCheck.faulty(0)) {
         if (changedN == changed.length) {
            changed = Arrays.copyOf(changed, changedN * 2);
         }

         changed[changedN++] = s;
      }
   }

   static void looks() {
      if (!SceneTagCheck.faulty(1)) {
         all = true;
      }
   }

   static void scoreboard() {
      if (!SceneTagCheck.faulty(2)) {
         all = true;
      }
   }

   static void forget() {
      letGo();
      TAGS.forget();
      drainChanged();
      viewed = null;
      active = false;
      waits = false;
      buffered = false;
      all = true;
   }

   private static void letGo() {
      TAGS.clear();
      Arrays.fill(runs, 0, total, null);
      Arrays.fill(owners, null);
      Arrays.fill(texts, 0, total, null);
      total = 0;
      pageN = 0;
   }

   static void enter() {
      active = false;
      TAGS.begin();
   }

   static void update(C_32232284 rm, TickScene.Slot[] slots, int n, float t) {
      boolean usable = pairOn && ready();
      if (CHECK) {
         SceneTagRounds.frame(usable);
      }

      if (!usable) {
         all = true;
         drainChanged();
      } else {
         SceneTagCheck.frame();
         partial = SceneTagCheck.faulty(6) ? t * 0.999F : t;
         if (moved(rm)) {
            all = true;
         }

         if (!all && changedN > 0) {
            all = anyOther();
         }

         drainChanged();
         if (all) {
            all = false;
            keep(slots, n);
         }

         TAGS.begin();
         active = true;
      }
   }

   private static boolean ready() {
      font = Minecraft.m_20213497().f_21497584;
      if (gate == 0) {
         look();
      }

      if (gate == 1 && !Features.NAMETAGS.shadow() && font instanceof LabelGlyphs.Font) {
         glyphs = (LabelGlyphs.Font)font;
         return NameTagBatch.keepsRuns()
            && LabelStream.enabled()
            && !LabelStream.TRACE
            && !LabelGlyphs.VERIFY
            && !LabelKeep.CHECK
            && !FastLabels.COUNT
            && FastLabels.on()
            && FastLabels.op()
            && glyphs.aetheris$labelsKept()
            && CompatRecorder.labelOps();
      } else {
         return false;
      }
   }

   private static void look() {
      String why = MixinTargets.theirs(SceneClasses.NAMES);
      gate = why == null ? 1 : 2;
      if (why != null) {
         AetherisClient.LOGGER.info("[tickscene] name tags stay on the usual path: {}", why);
      }
   }

   private static boolean moved(C_32232284 rm) {
      int hidden = Features.NICK_HIDER.state();
      int users = Features.USER_LOGO.state();
      boolean shown = SceneTagCheck.faulty(4) ? gui : Minecraft.m_28306370();
      C_82920792 t = glyphs.aetheris$textures();
      boolean same = nick == hidden
         && logos == users
         && gui == shown
         && viewed == rm.f_95552023
         && releases == LabelGlyphs.releases
         && epoch == CompatRecorder.meshEpoch()
         && pages == LabelGlyphs.pages()
         && decorations == GlyphBatch.decorations
         && textures == t;
      nick = hidden;
      logos = users;
      gui = shown;
      viewed = rm.f_95552023;
      releases = LabelGlyphs.releases;
      epoch = CompatRecorder.meshEpoch();
      pages = LabelGlyphs.pages();
      decorations = GlyphBatch.decorations;
      textures = t;
      return !same;
   }

   private static void drainChanged() {
      Arrays.fill(changed, 0, changedN, null);
      changedN = 0;
   }

   private static boolean anyOther() {
      for (int i = 0; i < changedN; i++) {
         if (other(changed[i])) {
            return true;
         }
      }

      return false;
   }

   private static boolean other(TickScene.Slot s) {
      int i = s.index;
      if (i >= 0 && s.drawn) {
         byte now = look(s);
         if (now != way[i]) {
            return true;
         } else if (now == 0) {
            return false;
         } else if (taken != tagCount[i]) {
            return true;
         } else {
            for (int k = 0; k < taken; k++) {
               if (!TAGS.same(firstTag[i] + k, takenDistance[k], takenRecord[k], takenParts[k], takenInts[k])) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private static void keep(TickScene.Slot[] slots, int n) {
      if (way.length < n) {
         int size = Math.max(n, way.length * 2);
         way = new byte[size];
         firstTag = new int[size];
         tagCount = new int[size];
      }

      letGo();

      for (int i = 0; i < n; i++) {
         one(slots[i], i);
      }

      waits = TAGS.finish();
      buffered = !waits;

      for (int i = 0; i < n; i++) {
         placed(i);
      }

      SceneTagCheck.kept(TAGS.size());
      cLists++;
   }

   private static void one(TickScene.Slot s, int i) {
      way[i] = s.drawn ? look(s) : 0;
      firstTag[i] = total;
      tagCount[i] = way[i] == 1 ? taken : 0;

      for (int k = 0; k < tagCount[i]; k++) {
         add(s, k);
      }
   }

   private static void add(TickScene.Slot s, int k) {
      int number = TAGS.add(TickScene.sectionOf(s), takenDistance[k], takenRecord[k], takenParts[k], takenInts[k]);
      if (number == texts.length) {
         texts = Arrays.copyOf(texts, number * 2);
         runs = Arrays.copyOf(runs, number * 2);
         owners = Arrays.copyOf(owners, number * 2);
      }

      texts[number] = takenText[k];
      runs[number] = takenRun[k];
      takenRun[k].kept = true;
      takenRun[k].opaque.kept = true;
      owners[number] = s.e;
      total = number + 1;

      for (int p = 0; p < takenInts[k]; p += 4) {
         page(takenParts[k][p]);
      }
   }

   private static void page(int name) {
      for (int i = 0; i < pageN; i++) {
         if (pageNames[i] == name) {
            return;
         }
      }

      if (pageN == pageNames.length) {
         pageNames = Arrays.copyOf(pageNames, pageN * 2);
      }

      pageNames[pageN++] = name;
   }

   private static void placed(int i) {
      if (way[i] == 1 && tagCount[i] > 0 && TAGS.place(firstTag[i]) < 0) {
         way[i] = 0;
      }
   }

   private static byte look(TickScene.Slot s) {
      if (s.e.m_40164672()) {
         return 0;
      } else {
         int function = CompatGl.alphaFunction();
         float reference = CompatGl.alphaReference();
         taken(s, 0.0, 0.0, 0.0);
         if (CompatGl.alphaFunction() != function || CompatGl.alphaReference() != reference) {
            C_37925375.m_65380947(function, reference);
         }

         if (!odd && (taken != 0 || EntityLimits.NAMETAG_SQ == Double.POSITIVE_INFINITY)) {
            for (int k = 0; k < taken; k++) {
               if (takenX[k] != 0.0 || takenZ[k] != 0.0 || !record(s, k)) {
                  return 0;
               }
            }

            return 1;
         } else {
            return 0;
         }
      }
   }

   static void taken(TickScene.Slot s, double x, double y, double z) {
      taken = 0;
      odd = false;
      taking = true;

      try {
         if (s.player != null) {
            playerName(s.rig.render, s.e, x, y, z);
         } else {
            standName(s.rig.render, s.e, x, y, z);
         }
      } finally {
         taking = false;
      }
   }

   private static void playerName(C_53593123<?> render, C_42232651 e, double x, double y, double z) {
      ((RenderHoloSkipInvoker)render).aetheris$holoName(e, x, y, z);
   }

   private static void standName(C_53593123<?> render, C_42232651 e, double x, double y, double z) {
      ((RenderHoloSkipInvoker)render).aetheris$holoName(e, x, y, z);
   }

   public static void take(String raw, String str, double x, double y, double z, double d) {
      int k = taken;
      if (k != 2 && d >= 0.0) {
         takenText[k] = !comparing && SceneTagCheck.faulty(3) ? raw : str;
         takenDistance[k] = (float)d;
         takenX[k] = x;
         takenY[k] = y;
         takenZ[k] = z;
         taken = k + 1;
      } else {
         odd = true;
      }
   }

   private static boolean record(TickScene.Slot s, int k) {
      String str = takenText[k];
      int offset = "deadmau5".equals(str) ? -10 : 0;
      LabelGlyphs.Run faint = glyphs.aetheris$labelRun(str);
      LabelGlyphs.Run opaque = faint != null && !faint.dead ? faint.opaque : null;
      if (opaque != null
         && -faint.x >= 0
         && NameTagBatch.keptAt(faint, faint.x, offset)
         && NameTagBatch.keptAt(opaque, faint.x, offset)
         && faint.ready()
         && opaque.ready()) {
         int[] parts = takenParts[k];
         if (parts == null) {
            parts = takenParts[k] = new int[256];
         }

         int middle = faint.keptParts(textures, parts, 0);
         int end = middle < 0 ? -1 : opaque.keptParts(textures, parts, middle);
         if (end < 0) {
            return false;
         } else {
            takenRun[k] = faint;
            takenInts[k] = end;
            C_74425583 e = s.e;
            int[] r = takenRecord[k];
            KeptTags.put(r, 0, e.f_09368719);
            KeptTags.put(r, 2, e.f_93723721);
            KeptTags.put(r, 4, e.f_84066837);
            KeptTags.put(r, 6, e.f_78826675);
            KeptTags.put(r, 8, e.f_31030949);
            KeptTags.put(r, 10, e.f_97691941);
            KeptTags.put(r, 12, takenY[k]);
            r[14] = Float.floatToRawIntBits(e.f_80245663);
            r[15] = s.index;
            r[16] = Float.floatToRawIntBits(faint.x - 1);
            r[17] = Float.floatToRawIntBits(-1 + offset);
            r[18] = Float.floatToRawIntBits(-faint.x + 1);
            r[19] = Float.floatToRawIntBits(8 + offset);
            r[21] = middle / 4 | (end - middle) / 4 << 16;
            return true;
         }
      } else {
         return false;
      }
   }

   static int bytes() {
      return active && waits ? TAGS.ints() * 4 + 64 : 0;
   }

   static boolean send(ArcEntity a) {
      if (active && waits) {
         if (!a.sceneWrite(4, 0, TAGS.data(), 0, TAGS.ints())) {
            return false;
         } else {
            TAGS.sent();
            cSent++;
            waits = false;
            buffered = true;
            return true;
         }
      } else {
         return true;
      }
   }

   static boolean met(TickScene.Slot s) {
      int i = s.index;
      if (active && way[i] != 0) {
         if (tagCount[i] > 0) {
            C_37925375.m_65380947(516, 0.1F);
            meet(firstTag[i], tagCount[i]);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void meet(int first, int n) {
      for (int k = 0; k < n; k++) {
         int serial = NameTagBatch.nextSerial();
         TAGS.meet(TAGS.place(first + k), SceneTagCheck.faulty(5) ? 0 : serial);
      }
   }

   public static boolean anyMet() {
      if (active && TAGS.metCount() != 0) {
         cKept = cKept + TAGS.metCount();
         return true;
      } else {
         return false;
      }
   }

   public static int size() {
      return TAGS.size();
   }

   public static int before(int from, float distance, int serial) {
      return TAGS.before(from, distance, serial);
   }

   public static int lastMet(int from, int to) {
      return TAGS.lastMet(from, to);
   }

   public static boolean met(int place) {
      return TAGS.met(place);
   }

   public static int serial(int place) {
      return TAGS.serial(place);
   }

   public static boolean inRenderer() {
      return buffered && releases == LabelGlyphs.releases && epoch == CompatRecorder.meshEpoch();
   }

   public static boolean backgrounds(C_32232284 rm, int from, int to, float scale, float cosYaw, float sinYaw, float cosPitch, float sinPitch, int colour) {
      int[] w = room(6, to - from);
      w[0] = Float.floatToRawIntBits(scale);
      w[1] = Float.floatToRawIntBits(cosYaw);
      w[2] = Float.floatToRawIntBits(sinYaw);
      w[3] = Float.floatToRawIntBits(cosPitch);
      w[4] = Float.floatToRawIntBits(sinPitch);
      w[5] = colour;
      return CompatRecorder.sceneBackgrounds(from, to - from, w, seen(rm, w, 6, from, to));
   }

   public static boolean texts(C_32232284 rm, int from, int to, int last, float[] basis) {
      int[] w = room(28, to - from);

      for (int i = 0; i < 12; i++) {
         w[16 + i] = Float.floatToRawIntBits(basis[i]);
      }

      LabelGlyphs.Run opaque = runs[TAGS.number(last)].opaque;
      opaque.bindLast(textures);
      return CompatRecorder.sceneTexts(from, to - from, w, seen(rm, w, 28, from, to), pageNames, pageN, 2 * (to - from), opaque.source(), opaque.vertices());
   }

   private static int[] room(int head, int n) {
      int need = head + 7 + (n + 31) / 32;
      if (words.length < need) {
         words = new int[need * 2];
      }

      return words;
   }

   private static int seen(C_32232284 rm, int[] w, int at, int from, int to) {
      KeptTags.put(w, at, rm.f_38088493);
      KeptTags.put(w, at + 2, rm.f_85335818);
      KeptTags.put(w, at + 4, rm.f_51446732);
      w[at + 6] = Float.floatToRawIntBits(partial);
      return TAGS.bits(from, to, w, at + 7);
   }

   public static int lastColour(int place) {
      return runs[TAGS.number(place)].opaque.lastColor;
   }

   public static String text(int place) {
      return texts[TAGS.number(place)];
   }

   public static C_42232651 owner(int place) {
      return owners[TAGS.number(place)];
   }

   public static float x(C_32232284 rm, int place) {
      int n = TAGS.number(place);
      return KeptTags.side(value(n, 0), value(n, 6), partial, rm.f_38088493);
   }

   public static float y(C_32232284 rm, int place) {
      int n = TAGS.number(place);
      return KeptTags.up(value(n, 2), value(n, 8), partial, rm.f_85335818, value(n, 12), Float.intBitsToFloat(TAGS.word(n, 14)));
   }

   public static float z(C_32232284 rm, int place) {
      int n = TAGS.number(place);
      return KeptTags.side(value(n, 4), value(n, 10), partial, rm.f_51446732);
   }

   public static int light(int place) {
      return TickScene.lightOf(TAGS.word(TAGS.number(place), 15));
   }

   private static double value(int number, int at) {
      return KeptTags.get(TAGS.word(number, at), TAGS.word(number, at + 1));
   }

   public static void countToday(C_42232651 e) {
      cToday++;
      TickScene.Slot s = ((SceneHolder)e).aetheris$sceneSlot();
      if (s != null && !s.drawn && bodyHidden(s)) {
         cHidden++;
      }
   }

   public static String header() {
      return ",st_kept,st_today,st_hidden,st_lists,st_sent";
   }

   public static String finishRow() {
      String s = "," + cKept + "," + cToday + "," + cHidden + "," + cLists + "," + cSent;
      cSent = 0L;
      cLists = 0L;
      cHidden = 0L;
      cToday = 0L;
      cKept = 0L;
      return s;
   }

   static String compare(C_32232284 rm, TickScene.Slot s, double x, double y, double z) {
      int i = s.index;
      if (!active || way[i] == 0) {
         return null;
      } else if (s.e.m_40164672()) {
         return "sneaking";
      } else {
         comparing = true;

         try {
            taken(s, x, y, z);
         } finally {
            comparing = false;
         }

         if (!odd && taken == tagCount[i]) {
            for (int k = 0; k < taken; k++) {
               String what = compare(rm, s, firstTag[i] + k, k);
               if (what != null) {
                  return what;
               }
            }

            return null;
         } else {
            return taken + " tags for " + tagCount[i];
         }
      }
   }

   private static String compare(C_32232284 rm, TickScene.Slot s, int number, int k) {
      int place = TAGS.place(number);
      if (!texts[number].equals(takenText[k])) {
         return "text";
      } else {
         float height = s.e.f_80245663;
         if (bits(x(rm, place)) == bits((float)takenX[k] + 0.0F)
            && bits(y(rm, place)) == bits((float)takenY[k] + height + 0.5F)
            && bits(z(rm, place)) == bits((float)takenZ[k] + 0.0F)) {
            takenY[k] = value(number, 12);
            if (!record(s, k)) {
               return "glyphs not kept";
            } else {
               return TAGS.same(number, takenDistance[k], takenRecord[k], takenParts[k], takenInts[k])
                  ? null
                  : (takenDistance[k] != TAGS.distance(number) ? "distance" : "record");
            }
         } else {
            return "place";
         }
      }
   }

   private static int bits(float f) {
      return Float.floatToRawIntBits(f);
   }

   public static void drawn(int from, int to) {
      for (int p = from; p < to; p++) {
         if (TAGS.met(p)) {
            SceneTagCheck.draws(TAGS.distance(TAGS.number(p)), TAGS.serial(p));
         }
      }
   }

   static String textOf(TickScene.Slot s) {
      return texts[firstTag[s.index] + tagCount[s.index] - 1];
   }

   static boolean bodyHidden(TickScene.Slot s) {
      return EntityCuller.active && ((CullFlag)s.e).aetheris$isOccluded();
   }

   static int tagsOf(TickScene.Slot s) {
      return active && way[s.index] == 1 ? tagCount[s.index] : -1;
   }

   static {
      WorldEnd.onLeave(SceneTags::forget);
   }
}
