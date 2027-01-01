package dev.aetheris.mc189.perf.mixin.fontbatch;

import dev.aetheris.mc189.fixes.GlyphSize;
import dev.aetheris.mc189.perf.font.FontGate;
import dev.aetheris.mc189.perf.font.GlyphBatch;
import dev.aetheris.mc189.perf.font.GlyphTables;
import dev.aetheris.mc189.perf.font.HudGlyphs;
import dev.aetheris.mc189.perf.font.LabelGlyphs;
import dev.aetheris.mc189.perf.font.LogoGlyph;
import dev.aetheris.mc189.perf.gui.HudKeep;
import dev.aetheris.mc189.perf.text.TextJoin;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_88095733;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_23014920.class},
   priority = 500
)
public abstract class FontRendererMixin implements LabelGlyphs.Font {
   @Unique
   private final LabelGlyphs aetheris$faint = new LabelGlyphs();
   @Unique
   private final LabelGlyphs aetheris$hud = new LabelGlyphs();
   @Unique
   private int aetheris$reloads;
   @Unique
   private float aetheris$whiteU = -1.0F;
   @Unique
   private float aetheris$whiteV;
   @Shadow
   private int[] f_45069205;
   @Shadow
   public int f_30706543;
   @Shadow
   public Random f_86442698;
   @Shadow
   private byte[] f_90606761;
   @Shadow
   private int[] f_85537185;
   @Shadow
   @Final
   private C_22168528 f_17758444;
   @Shadow
   @Final
   private C_82920792 f_62601189;
   @Shadow
   private float f_60959653;
   @Shadow
   private float f_85565820;
   @Shadow
   private boolean f_37600056;
   @Shadow
   private boolean f_05537463;
   @Shadow
   private float f_39818106;
   @Shadow
   private float f_15886489;
   @Shadow
   private float f_85293190;
   @Shadow
   private float f_05426864;
   @Shadow
   private int f_56142666;
   @Shadow
   private boolean f_54450819;
   @Shadow
   private boolean f_11210598;
   @Shadow
   private boolean f_89745975;
   @Shadow
   private boolean f_28543058;
   @Shadow
   private boolean f_76264799;
   @Unique
   private boolean aetheris$defer;
   @Unique
   private boolean aetheris$colorTouched;
   @Unique
   private int aetheris$baseColor;
   @Unique
   private int aetheris$curColor;
   @Unique
   private int aetheris$curPacked;
   @Unique
   private boolean aetheris$isShadow;

   @Inject(
      method = {"readFontTexture"},
      at = {@At("TAIL")}
   )
   private void aetheris$findWhite(CallbackInfo ci) {
      this.aetheris$whiteU = -1.0F;

      int[] px;
      int w;
      int h;
      try (InputStream in = Minecraft.m_20213497().m_11332062().m_47960211(this.f_17758444).m_96038928()) {
         BufferedImage image = C_88095733.m_44042584(in);
         w = image.getWidth();
         h = image.getHeight();
         px = image.getRGB(0, 0, w, h, new int[w * h], 0, w);
      } catch (Exception var10) {
         return;
      }

      for (int row = 1; row + 1 < h; row++) {
         for (int col = 1; col + 1 < w; col++) {
            if (aetheris$whiteBlock(px, w, col, row)) {
               this.aetheris$whiteU = (col + 0.5F) / w;
               this.aetheris$whiteV = (row + 0.5F) / h;
               return;
            }
         }
      }
   }

   @Unique
   private static boolean aetheris$whiteBlock(int[] px, int w, int col, int row) {
      for (int dy = -1; dy <= 1; dy++) {
         for (int dx = -1; dx <= 1; dx++) {
            if (px[(row + dy) * w + col + dx] != -1) {
               return false;
            }
         }
      }

      return true;
   }

   @Unique
   private boolean aetheris$decoration(float x0, float y0, float x1, float y1) {
      if (GlyphBatch.decorations && !(this.aetheris$whiteU < 0.0F)) {
         GlyphBatch.useTexture(this.f_62601189, this.f_17758444);
         float u = this.aetheris$whiteU;
         float v = this.aetheris$whiteV;
         GlyphBatch.quad(x0, y0, u, v, x1, y0, u, v, x1, y1, u, v, x0, y1, u, v, this.aetheris$curPacked);
         GlyphBatch.markDecoration();
         return true;
      } else {
         return false;
      }
   }

   @Inject(
      method = {"onResourceManagerReload"},
      at = {@At("HEAD")}
   )
   private void aetheris$forgetLabels(CallbackInfo ci) {
      this.aetheris$faint.clear();
      this.aetheris$hud.clear();
      this.aetheris$reloads++;
   }

   @Override
   public int aetheris$textState() {
      return FontGate.OPEN && !this.f_37600056 && !this.f_05537463 && !this.aetheris$defer && GlyphBatch.isEmpty() && HudGlyphs.ON && HudGlyphs.on()
         ? (this.aetheris$reloads & 268435455) << 2 | (GlyphBatch.decorations ? 2 : 0) | (LabelGlyphs.pages() ? 1 : 0)
         : -1;
   }

   @Override
   public LabelGlyphs.Run aetheris$joinTexts(String[] texts, int[] xs, int[] ys, int[] colors, boolean[] shadows, int n) {
      boolean extended = false;

      for (int i = 0; i < n; i++) {
         int kind = LabelGlyphs.kind(texts[i], GlyphBatch.decorations && this.aetheris$whiteU >= 0.0F);
         if (kind == 0 || kind == 2 && !LabelGlyphs.pages()) {
            return null;
         }

         extended |= kind == 2;
      }

      LabelGlyphs.Run run = new LabelGlyphs.Run(0, 0, extended);
      int prior = this.f_56142666;
      GlyphBatch.recordOnly(run);
      this.aetheris$defer = true;

      try {
         for (int i = 0; i < n; i++) {
            this.f_56142666 = Integer.MIN_VALUE;
            run.width = this.aetheris$drawString(texts[i], xs[i], ys[i], colors[i], shadows[i]);
            if (this.f_56142666 == Integer.MIN_VALUE) {
               this.f_56142666 = prior;
            } else {
               prior = this.f_56142666;
               run.setsTextColor = true;
            }

            GlyphBatch.flush();
         }
      } finally {
         this.aetheris$defer = false;
         GlyphBatch.record(null);
      }

      this.aetheris$keepEnd(run);
      run.join();
      run.residentSoon();
      return run;
   }

   @Override
   public void aetheris$drawJoined(LabelGlyphs.Run run) {
      C_37925375.m_65692258();
      this.m_81476468();
      run.replay(this.f_62601189);
      this.aetheris$takeEnd(run);
      this.aetheris$finish();
   }

   @Unique
   private void aetheris$keepEnd(LabelGlyphs.Run run) {
      run.textColor = this.f_56142666;
      run.endX = this.f_60959653;
      run.endY = this.f_85565820;
      run.styles = this.aetheris$styles();
      run.red = this.f_39818106;
      run.green = this.f_85293190;
      run.blue = this.f_15886489;
      run.alpha = this.f_05426864;
      run.baseColor = this.aetheris$baseColor;
      run.lastColor = this.aetheris$curColor;
   }

   @Unique
   private void aetheris$takeEnd(LabelGlyphs.Run run) {
      this.f_60959653 = run.endX;
      this.f_85565820 = run.endY;
      if (run.setsTextColor) {
         this.f_56142666 = run.textColor;
      }

      this.aetheris$setStyles(run.styles);
      this.f_39818106 = run.red;
      this.f_85293190 = run.green;
      this.f_15886489 = run.blue;
      this.f_05426864 = run.alpha;
      this.aetheris$baseColor = run.baseColor;
      this.aetheris$setColor(run.lastColor);
      this.aetheris$colorTouched = true;
   }

   @Override
   public LabelGlyphs.Run aetheris$labelRun(String text) {
      return !this.f_37600056 && !this.f_05537463 && !this.aetheris$defer ? this.aetheris$faint.get(text) : null;
   }

   @Override
   public boolean aetheris$labelsKept() {
      return !this.f_37600056 && !this.f_05537463 && !this.aetheris$defer;
   }

   @Override
   public boolean aetheris$labelsReady() {
      return !this.f_37600056 && !this.f_05537463 && !this.aetheris$defer && GlyphBatch.isEmpty();
   }

   @Override
   public C_82920792 aetheris$textures() {
      return this.f_62601189;
   }

   @Override
   public void aetheris$labelsEnd(int lastColor) {
      this.m_81476468();
      this.aetheris$setColor(lastColor);
      this.aetheris$colorTouched = false;
      C_37925375.m_46595713();
      this.aetheris$applyGlColor();
   }

   @Override
   public LabelGlyphs.Run aetheris$drawLabel(String text, LabelGlyphs.Run known, int x, int y, int color) {
      boolean opaquePass = color == -1;
      if (!this.f_37600056 && !this.f_05537463 && !this.aetheris$defer && GlyphBatch.isEmpty()) {
         LabelGlyphs.Run parent = opaquePass && known != null && !known.dead ? known : null;
         LabelGlyphs.Run run = opaquePass ? (parent != null ? parent.opaque : null) : (known != null && !known.dead ? known : this.aetheris$faint.get(text));
         boolean hit = run != null && run.x == x && run.y == y && (!run.extended || LabelGlyphs.pages()) && (!run.decorated || GlyphBatch.decorations);
         if (LabelGlyphs.REASONS) {
            if (hit) {
               LabelGlyphs.cached++;
            } else if (run == null) {
               LabelGlyphs.fresh++;
            } else {
               LabelGlyphs.moved++;
            }

            LabelGlyphs.largest = Math.max(LabelGlyphs.largest, this.aetheris$faint.size());
         }

         if (hit && !LabelGlyphs.VERIFY) {
            if (run.extended) {
               LabelGlyphs.hits++;
            }

            if (run.decorated) {
               GlyphBatch.decorationQuads++;
            }

            C_37925375.m_65692258();
            this.m_81476468();
            run.replay(this.f_62601189);
            this.aetheris$setColor(run.lastColor);
            this.aetheris$colorTouched = true;
            this.aetheris$finish();
            return opaquePass ? parent : run;
         } else {
            int kind = LabelGlyphs.kind(text, GlyphBatch.decorations && this.aetheris$whiteU >= 0.0F);
            if (kind == 0 || kind == 2 && !LabelGlyphs.pages()) {
               if (LabelGlyphs.REASONS) {
                  if (kind == 0) {
                     LabelGlyphs.dynamic++;
                  } else {
                     LabelGlyphs.pagesOff++;
                  }
               }

               this.m_11445413(text, x, y, color, false);
               return opaquePass ? parent : null;
            } else {
               C_37925375.m_65692258();
               this.m_81476468();
               this.aetheris$defer = true;
               LabelGlyphs.Run fresh = new LabelGlyphs.Run(x, y, kind == 2);
               GlyphBatch.record(fresh);

               try {
                  this.m_83960853(text, x, y, color, false);
                  GlyphBatch.flush();
                  fresh.lastColor = this.aetheris$curColor;
                  if (hit) {
                     LabelGlyphs.checks++;
                     if (!run.matches(fresh)) {
                        LabelGlyphs.mismatches++;
                     }
                  } else {
                     if (fresh.extended) {
                        LabelGlyphs.misses++;
                     }

                     if (LabelGlyphs.REASONS) {
                        LabelGlyphs.puts++;
                     }

                     if (!opaquePass) {
                        this.aetheris$faint.put(text, fresh);
                     } else if (parent != null) {
                        parent.keepOpaque(fresh);
                     }
                  }
               } finally {
                  GlyphBatch.record(null);
                  this.aetheris$defer = false;
                  this.aetheris$finish();
               }

               return opaquePass ? parent : (hit ? run : fresh);
            }
         }
      } else {
         if (LabelGlyphs.REASONS) {
            LabelGlyphs.busy++;
         }

         this.m_11445413(text, x, y, color, false);
         return null;
      }
   }

   @Shadow
   protected abstract void m_81476468();

   @Shadow
   protected abstract String m_00181024(String var1);

   @Shadow
   protected abstract void m_55974978(String var1, boolean var2);

   @Shadow
   protected abstract C_22168528 m_88235493(int var1);

   @Unique
   private void aetheris$setColor(int argb) {
      this.aetheris$curColor = argb;
      this.aetheris$curPacked = GlyphBatch.pack(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24);
   }

   @Unique
   private void aetheris$applyGlColor() {
      int c = this.aetheris$curColor;
      C_37925375.m_64365553((c >> 16 & 0xFF) / 255.0F, (c >> 8 & 0xFF) / 255.0F, (c & 0xFF) / 255.0F, (c >>> 24) / 255.0F);
   }

   @Unique
   private void aetheris$finish() {
      GlyphBatch.flush();
      if (this.aetheris$colorTouched) {
         this.aetheris$colorTouched = false;
         this.aetheris$applyGlColor();
      }
   }

   @Overwrite
   public int m_11668766(char character) {
      if (character == 167) {
         return -1;
      } else if (character == ' ') {
         return 4;
      } else {
         int i = FontGate.OPEN
            ? GlyphTables.slot(character)
            : "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
               .indexOf(character);
         if (character > 0 && i != -1 && !this.f_37600056) {
            return this.f_45069205[i];
         } else if (this.f_90606761[character] != 0) {
            int j = this.f_90606761[character] >>> 4 & 15;
            int k = this.f_90606761[character] & 15;
            if (k > 7) {
               k = 15;
               j = 0;
            }

            k++;
            return (k - j) / 2 + 1;
         } else {
            return character == 57342 ? 10 : 0;
         }
      }
   }

   @Overwrite
   public int m_11445413(String text, float x, float y, int color, boolean dropShadow) {
      if (FontGate.OPEN) {
         return TextJoin.ON && TextJoin.takes((C_23014920)(Object)this, text, x, y, color, dropShadow) ? 0 : this.aetheris$shown(text, x, y, color, dropShadow);
      } else {
         C_37925375.m_65692258();
         this.m_81476468();
         int width;
         if (dropShadow) {
            width = this.m_83960853(text, x + 1.0F, y + 1.0F, color, true);
            this.m_81476468();
            width = Math.max(width, this.m_83960853(text, x, y, color, false));
         } else {
            width = this.m_83960853(text, x, y, color, false);
         }

         return width;
      }
   }

   @Unique
   private int aetheris$shown(String text, float x, float y, int color, boolean shadow) {
      if (HudGlyphs.ON && !this.aetheris$defer && text != null && HudGlyphs.on()) {
         int kept = this.aetheris$hudString(text, x, y, color, shadow);
         if (kept != Integer.MIN_VALUE) {
            return kept;
         }
      }

      return this.aetheris$drawString(text, x, y, color, shadow);
   }

   @Override
   public void aetheris$drawShown(String text, int x, int y, int color, boolean shadow) {
      this.aetheris$shown(text, x, y, color, shadow);
   }

   @Unique
   private int aetheris$hudString(String text, float x, float y, int color, boolean shadow) {
      if (!this.f_37600056 && !this.f_05537463 && GlyphBatch.isEmpty() && x == (int)x && y == (int)y) {
         int ix = (int)x;
         int iy = (int)y;
         LabelGlyphs.Run run = this.aetheris$hud.get(text);
         boolean same = run != null && run.x == ix && run.y == iy && run.color == color && run.shadow == shadow;
         if (!same || !run.recorded || HudGlyphs.CHECK || run.extended && !LabelGlyphs.pages() || run.decorated && !GlyphBatch.decorations) {
            int kind = LabelGlyphs.kind(text, GlyphBatch.decorations && this.aetheris$whiteU >= 0.0F);
            if (kind != 0 && (kind != 2 || LabelGlyphs.pages())) {
               if (!same) {
                  if (run != null && (!run.recorded || ++run.conflicts < 3) && run.extended == (kind == 2)) {
                     if (!run.recorded) {
                        run.retarget(ix, iy);
                        run.color = color;
                        run.shadow = shadow;
                        HudGlyphs.first();
                     } else {
                        HudGlyphs.conflict(text, run.x, run.y, ix, iy);
                     }
                  } else {
                     if (run != null && run.recorded) {
                        HudGlyphs.conflict(text, run.x, run.y, ix, iy);
                     }

                     run = new LabelGlyphs.Run(ix, iy, kind == 2);
                     run.color = color;
                     run.shadow = shadow;
                     this.aetheris$hud.put(text, run);
                     HudGlyphs.first();
                  }

                  return Integer.MIN_VALUE;
               } else {
                  LabelGlyphs.Run fresh = new LabelGlyphs.Run(ix, iy, kind == 2);
                  fresh.color = color;
                  fresh.shadow = shadow;
                  int prior = this.f_56142666;
                  this.f_56142666 = Integer.MIN_VALUE;
                  GlyphBatch.record(fresh);

                  int width;
                  try {
                     width = this.aetheris$drawString(text, x, y, color, shadow);
                  } finally {
                     GlyphBatch.record(null);
                  }

                  fresh.setsTextColor = this.f_56142666 != Integer.MIN_VALUE;
                  if (!fresh.setsTextColor) {
                     this.f_56142666 = prior;
                  }

                  fresh.width = width;
                  this.aetheris$keepEnd(fresh);
                  fresh.recorded = true;
                  if (run.recorded) {
                     HudGlyphs.checked(run.matches(fresh) && run.sameEnd(fresh));
                  } else {
                     this.aetheris$hud.put(text, fresh);
                     HudGlyphs.recorded();
                  }

                  return width;
               }
            } else {
               HudGlyphs.dynamic(text);
               return Integer.MIN_VALUE;
            }
         } else {
            HudGlyphs.hit();
            run.conflicts = 0;
            C_37925375.m_65692258();
            this.m_81476468();
            run.replay(this.f_62601189);
            this.aetheris$takeEnd(run);
            this.aetheris$finish();
            return run.width;
         }
      } else {
         return Integer.MIN_VALUE;
      }
   }

   @Unique
   private int aetheris$styles() {
      return (this.f_54450819 ? 1 : 0) | (this.f_11210598 ? 2 : 0) | (this.f_76264799 ? 4 : 0) | (this.f_28543058 ? 8 : 0) | (this.f_89745975 ? 16 : 0);
   }

   @Unique
   private void aetheris$setStyles(int styles) {
      this.f_54450819 = (styles & 1) != 0;
      this.f_11210598 = (styles & 2) != 0;
      this.f_76264799 = (styles & 4) != 0;
      this.f_28543058 = (styles & 8) != 0;
      this.f_89745975 = (styles & 16) != 0;
   }

   @Unique
   private int aetheris$drawString(String text, float x, float y, int color, boolean dropShadow) {
      C_37925375.m_65692258();
      this.m_81476468();
      boolean outer = !this.aetheris$defer;
      this.aetheris$defer = true;

      int width;
      try {
         if (dropShadow) {
            width = this.m_83960853(text, x + 1.0F, y + 1.0F, color, true);
            this.m_81476468();
            width = Math.max(width, this.m_83960853(text, x, y, color, false));
         } else {
            width = this.m_83960853(text, x, y, color, false);
         }
      } finally {
         if (outer) {
            this.aetheris$defer = false;
         }
      }

      if (outer) {
         this.aetheris$finish();
      }

      return width;
   }

   @Overwrite
   private int m_83960853(String text, float x, float y, int color, boolean dropShadow) {
      if (text == null) {
         return 0;
      } else {
         if (this.f_05537463) {
            text = this.m_00181024(text);
         }

         if ((color & -67108864) == 0) {
            color |= -16777216;
         }

         if (dropShadow) {
            color = (color & 16579836) >> 2 | color & 0xFF000000;
         }

         this.f_39818106 = (color >> 16 & 0xFF) / 255.0F;
         this.f_15886489 = (color >> 8 & 0xFF) / 255.0F;
         this.f_85293190 = (color & 0xFF) / 255.0F;
         this.f_05426864 = (color >> 24 & 0xFF) / 255.0F;
         if (FontGate.OPEN) {
            this.aetheris$baseColor = color;
            this.aetheris$setColor(color);
            this.aetheris$colorTouched = true;
         } else {
            C_37925375.m_64365553(this.f_39818106, this.f_15886489, this.f_85293190, this.f_05426864);
         }

         this.f_60959653 = x;
         this.f_85565820 = y;
         this.aetheris$isShadow = dropShadow;
         if (FontGate.OPEN) {
            this.aetheris$textAtPos(text, dropShadow);
            if (!this.aetheris$defer) {
               this.aetheris$finish();
            }
         } else {
            this.m_55974978(text, dropShadow);
         }

         return (int)this.f_60959653;
      }
   }

   @Unique
   private void aetheris$textAtPos(String text, boolean shadow) {
      int length = text.length();
      String lowered = null;
      if (length > 1 && text.indexOf(167) >= 0 && text.indexOf(304) >= 0) {
         lowered = text.toLowerCase(Locale.ENGLISH);
      }

      for (int i = 0; i < length; i++) {
         char c = text.charAt(i);
         if (c == 167 && i + 1 < length) {
            char next = lowered != null ? lowered.charAt(i + 1) : Character.toLowerCase(text.charAt(i + 1));
            int j = GlyphTables.formatCode(next);
            if (j < 16) {
               this.f_54450819 = false;
               this.f_11210598 = false;
               this.f_76264799 = false;
               this.f_28543058 = false;
               this.f_89745975 = false;
               if (j < 0 || j > 15) {
                  j = 15;
               }

               if (shadow) {
                  j += 16;
               }

               int k = this.f_85537185[j];
               this.f_56142666 = k;
               this.aetheris$setColor(this.aetheris$baseColor & 0xFF000000 | k & 16777215);
            } else if (j == 16) {
               this.f_54450819 = true;
            } else if (j == 17) {
               this.f_11210598 = true;
            } else if (j == 18) {
               this.f_76264799 = true;
            } else if (j == 19) {
               this.f_28543058 = true;
            } else if (j == 20) {
               this.f_89745975 = true;
            } else if (j == 21) {
               this.f_54450819 = false;
               this.f_11210598 = false;
               this.f_76264799 = false;
               this.f_28543058 = false;
               this.f_89745975 = false;
               this.aetheris$setColor(this.aetheris$baseColor);
            }

            i++;
         } else {
            int j = GlyphTables.slot(c);
            if (this.f_54450819 && j != -1) {
               if (HudKeep.ON) {
                  HudKeep.random();
               }

               int width = this.m_11668766(c);

               char replacement;
               do {
                  j = this.f_86442698
                     .nextInt(
                        "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                           .length()
                     );
                  replacement = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                     .charAt(j);
               } while (width != this.m_11668766(replacement));

               c = replacement;
            }

            float offset = this.f_37600056 ? 0.5F : 1.0F;
            boolean shadowShift = (c == 0 || j == -1 || this.f_37600056) && shadow;
            if (shadowShift) {
               this.f_60959653 -= offset;
               this.f_85565820 -= offset;
            }

            float advance = this.aetheris$renderChar(c, this.f_89745975);
            if (shadowShift) {
               this.f_60959653 += offset;
               this.f_85565820 += offset;
            }

            if (this.f_11210598) {
               this.f_60959653 += offset;
               if (shadowShift) {
                  this.f_60959653 -= offset;
                  this.f_85565820 -= offset;
               }

               this.aetheris$renderChar(c, this.f_89745975);
               this.f_60959653 -= offset;
               if (shadowShift) {
                  this.f_60959653 += offset;
                  this.f_85565820 += offset;
               }

               advance++;
            }

            if (this.f_76264799
               && !this.aetheris$decoration(
                  this.f_60959653, this.f_85565820 + this.f_30706543 / 2, this.f_60959653 + advance, this.f_85565820 + this.f_30706543 / 2 - 1.0F
               )) {
               this.aetheris$beforeDecoration();
               C_96603444 tessellator = C_96603444.m_23865043();
               C_93396801 worldRenderer = tessellator.m_74061400();
               C_37925375.m_52015173();
               worldRenderer.m_90389466(7, C_90362304.f_63729920);
               worldRenderer.m_07150154(this.f_60959653, this.f_85565820 + this.f_30706543 / 2, 0.0).m_27858740();
               worldRenderer.m_07150154(this.f_60959653 + advance, this.f_85565820 + this.f_30706543 / 2, 0.0).m_27858740();
               worldRenderer.m_07150154(this.f_60959653 + advance, this.f_85565820 + this.f_30706543 / 2 - 1.0F, 0.0).m_27858740();
               worldRenderer.m_07150154(this.f_60959653, this.f_85565820 + this.f_30706543 / 2 - 1.0F, 0.0).m_27858740();
               tessellator.m_70070273();
               C_37925375.m_33736929();
            }

            if (this.f_28543058
               && !this.aetheris$decoration(
                  this.f_60959653 - 1.0F, this.f_85565820 + this.f_30706543, this.f_60959653 + advance, this.f_85565820 + this.f_30706543 - 1.0F
               )) {
               this.aetheris$beforeDecoration();
               C_96603444 tessellator = C_96603444.m_23865043();
               C_93396801 worldRenderer = tessellator.m_74061400();
               C_37925375.m_52015173();
               worldRenderer.m_90389466(7, C_90362304.f_63729920);
               int l = -1;
               worldRenderer.m_07150154(this.f_60959653 + l, this.f_85565820 + this.f_30706543, 0.0).m_27858740();
               worldRenderer.m_07150154(this.f_60959653 + advance, this.f_85565820 + this.f_30706543, 0.0).m_27858740();
               worldRenderer.m_07150154(this.f_60959653 + advance, this.f_85565820 + this.f_30706543 - 1.0F, 0.0).m_27858740();
               worldRenderer.m_07150154(this.f_60959653 + l, this.f_85565820 + this.f_30706543 - 1.0F, 0.0).m_27858740();
               tessellator.m_70070273();
               C_37925375.m_33736929();
            }

            this.f_60959653 += (int)advance;
         }
      }
   }

   @Unique
   private void aetheris$beforeDecoration() {
      GlyphBatch.flush();
      this.aetheris$applyGlColor();
   }

   @Unique
   private float aetheris$renderChar(char ch, boolean italic) {
      if (ch == ' ') {
         return 4.0F;
      } else {
         int slot = GlyphTables.slot(ch);
         return slot != -1 && !this.f_37600056 ? this.aetheris$sheetGlyph(slot, italic) : this.aetheris$unicodeGlyph(ch, italic);
      }
   }

   @Unique
   private float aetheris$sheetGlyph(int ch, boolean italic) {
      GlyphBatch.useTexture(this.f_62601189, this.f_17758444);
      int i = ch % 16 * 8;
      int j = ch / 16 * 8;
      int k = italic ? 1 : 0;
      int l = this.f_45069205[ch];
      float f = l - 0.01F;
      float x = this.f_60959653;
      float y = this.f_85565820;
      float u1 = (i + f - 1.0F) / 128.0F;
      GlyphBatch.quad(
         x + k,
         y,
         i / 128.0F,
         j / 128.0F,
         x - k,
         y + 7.99F,
         i / 128.0F,
         (j + 7.99F) / 128.0F,
         x + f - 1.0F - k,
         y + 7.99F,
         u1,
         (j + 7.99F) / 128.0F,
         x + f - 1.0F + k,
         y,
         u1,
         j / 128.0F,
         this.aetheris$curPacked
      );
      return l;
   }

   @Unique
   private float aetheris$unicodeGlyph(char ch, boolean italic) {
      byte size = this.f_90606761[ch];
      if (size == 0) {
         return ch == '\udffe' ? this.aetheris$logo(this.aetheris$curColor >>> 24) : 0.0F;
      } else {
         int page = ch / 256;
         GlyphBatch.useTexture(this.f_62601189, this.m_88235493(page));
         float f = GlyphSize.first(size);
         float g = GlyphSize.last(size) + 1;
         float h = ch % 16 * 16 + f;
         float l = (ch & 255) / 16 * 16;
         float m = g - f - 0.02F;
         float n = italic ? 1.0F : 0.0F;
         float x = this.f_60959653;
         float y = this.f_85565820;
         float u1 = (h + m) / 256.0F;
         GlyphBatch.quad(
            x + n,
            y,
            h / 256.0F,
            l / 256.0F,
            x - n,
            y + 7.99F,
            h / 256.0F,
            (l + 15.98F) / 256.0F,
            x + m / 2.0F - n,
            y + 7.99F,
            u1,
            (l + 15.98F) / 256.0F,
            x + m / 2.0F + n,
            y,
            u1,
            l / 256.0F,
            this.aetheris$curPacked
         );
         return GlyphSize.drawn(size);
      }
   }

   @Unique
   private float aetheris$logo(int alpha) {
      if (!this.aetheris$isShadow) {
         GlyphBatch.useTexture(this.f_62601189, LogoGlyph.TEXTURE);
         float x = this.f_60959653;
         float y = this.f_85565820;
         float x1 = x + 8.0F;
         float y1 = y + 8.0F;
         GlyphBatch.quad(x, y, 0.0F, 0.0F, x, y1, 0.0F, 1.0F, x1, y1, 1.0F, 1.0F, x1, y, 1.0F, 0.0F, GlyphBatch.pack(255, 255, 255, alpha));
      }

      return 10.0F;
   }

   @Inject(
      method = {"renderUnicodeChar"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$logoAlone(char ch, boolean italic, CallbackInfoReturnable<Float> ci) {
      if (ch == '\udffe') {
         float width = this.aetheris$logo(Math.round(this.f_05426864 * 255.0F));
         GlyphBatch.flush();
         C_37925375.m_46595713();
         C_37925375.m_64365553(this.f_39818106, this.f_15886489, this.f_85293190, this.f_05426864);
         ci.setReturnValue(width);
      }
   }
}
