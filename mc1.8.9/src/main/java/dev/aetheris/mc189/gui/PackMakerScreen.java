package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.mixin.ResourcePackEntryAccessor;
import dev.aetheris.mc189.packs.PackMaker;
import java.io.File;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02398648;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_02398648.C_53553981;

public final class PackMakerScreen extends MenuScreen {
   private static final int ROW_H = 44;
   private static final int CARD_H = 52;
   private static final int GAP = 4;
   private static final int HEAD = 30;
   private final C_02398648 repo;
   private final List<C_53553981> packs = new ArrayList<>();
   private final Map<File, Map<PackMaker.Part, Integer>> contents = new HashMap<>();
   private final Map<PackMaker.Part, PackMaker.Choice> choices = new EnumMap<>(PackMaker.Part.class);
   private File base;
   private int selected = -1;
   private final MenuKit.Scroll left = new MenuKit.Scroll();
   private final MenuKit.Scroll right = new MenuKit.Scroll();
   private final float[] rowHover = new float[PackMaker.Part.values().length + 1];
   private final List<PackMakerScreen.Option> options = new ArrayList<>();
   private volatile String status = "";
   private volatile int statusColour = -6511694;
   private volatile boolean working;
   private volatile double progress;
   private boolean made;
   private File replacing;

   public PackMakerScreen(C_85740840 parent) {
      super(parent);
      this.repo = Minecraft.m_20213497().m_21067396();
      this.repo.m_62580839();
      this.packs.addAll(this.repo.m_08797075());

      for (PackMaker.Part p : PackMaker.Part.values()) {
         this.choices.put(p, PackMaker.Choice.BASE);
      }
   }

   @Override
   protected String title() {
      return "Pack maker";
   }

   @Override
   protected int maxWidth() {
      return 1100;
   }

   @Override
   protected void build() {
      String name = this.headerField == null ? "" : this.headerField.text;
      this.headerField = new MenuKit.Field("Name of the new pack", "pencil");
      this.headerField.set(name);
      this.footerLeft.clear();
      this.footerRight.clear();
      this.footerLeft.add(new MenuKit.Btn("Open pack folder", "folder-open", 1, () -> MenuKit.openFolder(this.repo.m_08141491())));
      this.footerLeft.add(new MenuKit.Btn("Reset", "rotate-ccw", 2, this::reset));
      this.footerRight.add(new MenuKit.Btn("Make pack", "package", 0, this::make));
      this.rebuildOptions();
   }

   @Override
   protected void layout() {
      float lw = Math.min(380.0F, this.cw * 0.42F);
      this.left.bounds(this.cx, this.cy + 30, lw, this.ch - 30 - 26);
      this.right.bounds(this.cx + lw + 16.0F, this.cy + 30, this.cw - lw - 16.0F, this.ch - 30 - 26);
      this.left.content = (PackMaker.Part.values().length + 1) * 48 - 4;
      this.rebuildOptions();
   }

   private void reset() {
      this.base = null;

      for (PackMaker.Part p : PackMaker.Part.values()) {
         this.choices.put(p, PackMaker.Choice.BASE);
      }

      this.status = "";
      this.rebuildOptions();
   }

   private File fileOf(C_53553981 e) {
      return ((ResourcePackEntryAccessor)e).aetheris$getFile();
   }

   private Map<PackMaker.Part, Integer> contentsOf(File f) {
      return this.contents.computeIfAbsent(f, PackMaker::contents);
   }

   private void rebuildOptions() {
      this.options.clear();
      if (this.selected < 0) {
         this.options.add(new PackMakerScreen.Option(PackMaker.Choice.VANILLA, null));
      } else {
         this.options.add(new PackMakerScreen.Option(PackMaker.Choice.BASE, null));
         this.options.add(new PackMakerScreen.Option(PackMaker.Choice.VANILLA, null));
      }

      for (C_53553981 e : this.packs) {
         this.options.add(new PackMakerScreen.Option(PackMaker.Choice.of(this.fileOf(e)), e));
      }

      this.right.content = this.options.size() * 56 - 4;
   }

   private String sourceLabel(int row) {
      if (row < 0) {
         return this.base == null ? "None" : PackMaker.displayName(this.base);
      } else {
         PackMaker.Choice c = this.choices.get(PackMaker.Part.values()[row]);
         if (c == PackMaker.Choice.BASE) {
            return this.base == null ? "Minecraft default" : "Base pack";
         } else {
            return c.label;
         }
      }
   }

   private boolean isChosen(PackMakerScreen.Option o) {
      if (this.selected < 0) {
         return o.choice.pack == null ? this.base == null : o.choice.pack.equals(this.base);
      } else {
         PackMaker.Choice c = this.choices.get(PackMaker.Part.values()[this.selected]);
         return o.choice.pack == null ? c == o.choice : o.choice.equals(c);
      }
   }

   private void choose(PackMakerScreen.Option o) {
      if (this.selected < 0) {
         this.base = o.choice.pack;
      } else {
         this.choices.put(PackMaker.Part.values()[this.selected], o.choice);
      }
   }

   private void make() {
      if (!this.working) {
         String name = PackMaker.cleanName(this.headerField.text);
         if (name.isEmpty()) {
            this.status = "Give the pack a name first.";
            this.statusColour = -1019528;
            this.headerField.focused = true;
         } else {
            boolean any = this.base != null;

            for (PackMaker.Choice c : this.choices.values()) {
               any |= c.pack != null;
            }

            if (!any) {
               this.status = "Choose a base pack or a pack for at least one part.";
               this.statusColour = -1019528;
            } else {
               File dir = this.repo.m_08141491();
               File out = PackMaker.target(dir, name);
               boolean replace = out.equals(this.replacing);
               this.replacing = null;
               if (out.exists() && !replace) {
                  this.replacing = out;
                  this.status = out.getName() + " exists. Click Make pack again to replace it.";
                  this.statusColour = -1019528;
               } else {
                  this.working = true;
                  this.progress = 0.0;
                  this.status = "Making " + name + "...";
                  this.statusColour = -6511694;
                  File b = this.base;
                  Map<PackMaker.Part, PackMaker.Choice> snapshot = new EnumMap<>(this.choices);
                  Thread t = new Thread(() -> {
                     try {
                        PackMaker.Result r = PackMaker.make(dir, name, b, snapshot, replace, p -> this.progress = p);
                        this.status = "Saved " + r.file.getName() + " with " + r.files + " files. Turn it on in Resource packs.";
                        this.statusColour = -8285953;
                        this.made = true;
                     } catch (Exception var10x) {
                        AetherisClient.LOGGER.warn("Pack maker failed", var10x);
                        this.status = var10x.getMessage() == null ? "Could not make the pack." : var10x.getMessage();
                        this.statusColour = -1019528;
                     } finally {
                        this.working = false;
                     }
                  }, "Aetheris pack maker");
                  t.setDaemon(true);
                  t.start();
               }
            }
         }
      }
   }

   @Override
   protected void onBack() {
      if (!this.working) {
         if (this.made && this.parent instanceof PacksScreen) {
            ((PacksScreen)this.parent).rescan();
         }

         this.f_78495264.m_52715402(this.parent);
      }
   }

   @Override
   protected void drawContent(Widgets.Ctx c) {
      Paint p = c.p;
      this.left.update(c.dt);
      this.right.update(c.dt);
      p.text("Parts", this.left.x + 2.0F, this.cy + 12, 13.0F, 1, -1512463);
      String rightTitle = this.selected < 0
         ? "Base pack: used for every part set to Base pack"
         : PackMaker.Part.values()[this.selected].label + ": take it from";
      p.text(p.fit(rightTitle, this.right.w, 13.0F, 1), this.right.x + 2.0F, this.cy + 12, 13.0F, 1, -1512463);
      p.pushClip(this.left.x - 4.0F, this.left.y, this.left.w + 8.0F, this.left.h);

      for (int i = -1; i < PackMaker.Part.values().length; i++) {
         float y = this.left.y + (i + 1) * 48 - this.left.offset;
         if (!(y > this.left.y + this.left.h) && !(y + 44.0F < this.left.y)) {
            boolean over = this.left.contains(c.mouseX, c.mouseY) && c.mouseY >= y && c.mouseY < y + 44.0F;
            this.rowHover[i + 1] = Anim.approach(this.rowHover[i + 1], over ? 1.0F : 0.0F, c.dt, 18.0F);
            boolean sel = this.selected == i;
            card(c, this.left.x, y, this.left.w, 44.0F, this.rowHover[i + 1], sel);
            String icon = i < 0 ? "package-open" : PackMaker.Part.values()[i].icon;
            String label = i < 0 ? "Base pack" : PackMaker.Part.values()[i].label;
            p.icon(icon, this.left.x + 22.0F, y + 22.0F, 15.0F, sel ? -8285953 : -6511694);
            p.text(label, this.left.x + 42.0F, y + 22.0F, 12.5F, 1, -1512463);
            float lw = p.width(label, 12.5F, 1);
            String src = this.sourceLabel(i);
            boolean fromPack = i < 0 ? this.base != null : this.choices.get(PackMaker.Part.values()[i]).pack != null;
            p.textRight(p.fit(src, this.left.w - lw - 70.0F, 11.5F, 0), this.left.x + this.left.w - 14.0F, y + 22.0F, 11.5F, 0, fromPack ? -8285953 : -9209206);
         }
      }

      p.popClip();
      this.left.drawBar(c);
      p.pushClip(this.right.x - 4.0F, this.right.y, this.right.w + 8.0F, this.right.h);
      float y0 = this.right.y - this.right.offset;

      for (int ix = 0; ix < this.options.size(); ix++) {
         PackMakerScreen.Option o = this.options.get(ix);
         float y = y0 + ix * 56;
         if (!(y > this.right.y + this.right.h) && !(y + 52.0F < this.right.y)) {
            boolean over = this.right.contains(c.mouseX, c.mouseY) && c.mouseY >= y && c.mouseY < y + 52.0F;
            o.hover = Anim.approach(o.hover, over ? 1.0F : 0.0F, c.dt, 18.0F);
            boolean chosen = this.isChosen(o);
            card(c, this.right.x, y, this.right.w, 52.0F, o.hover, chosen);
            float tx = this.right.x + 14.0F;
            if (o.entry != null) {
               p.image(this.icon(o.entry), this.right.x + 8.0F, y + 8.0F, 36.0F, 36.0F, 0.0F, 0.0F, 1.0F, 1.0F, -1);
               tx = this.right.x + 54.0F;
               String detail;
               if (this.selected >= 0) {
                  int n = this.contentsOf(o.choice.pack).getOrDefault(PackMaker.Part.values()[this.selected], 0);
                  detail = n == 0 ? "Has none" : n + (n == 1 ? " file" : " files");
               } else {
                  int total = 0;

                  for (int n : this.contentsOf(o.choice.pack).values()) {
                     total += n;
                  }

                  detail = total + " files";
               }

               MenuKit.mcText(p, MenuKit.mcFit(o.entry.m_46157105(), this.right.w - 150.0F, 11.0F), tx, y + 12.0F, 11.0F, -1, false);
               String desc = C_49122968.m_43649046(o.entry.m_29195402());
               MenuKit.mcText(p, MenuKit.mcFit(desc == null ? "" : desc, this.right.w - 150.0F, 10.0F), tx, y + 28.0F, 10.0F, -8355712, false);
               p.textRight(detail, this.right.x + this.right.w - 14.0F, y + 26.0F, 11.5F, 0, -9209206);
            } else {
               String title = o.choice == PackMaker.Choice.BASE ? "Base pack" : (this.selected < 0 ? "None" : "Minecraft default");
               String sub = o.choice == PackMaker.Choice.BASE
                  ? "Whatever the base pack has for this part"
                  : (this.selected < 0 ? "Only the parts taken from packs" : "Leave this part as the game has it");
               p.text(title, tx, y + 18.0F, 12.5F, 1, -1512463);
               p.text(sub, tx, y + 35.0F, 11.5F, 0, -9209206);
            }

            if (chosen) {
               p.icon("check", this.right.x + this.right.w - (o.entry != null ? 90 : 24), y + 26.0F, 15.0F, -8285953);
            }
         }
      }

      if (this.packs.isEmpty()) {
         p.textCentre("Put packs in the pack folder first", this.right.x + this.right.w / 2.0F, this.right.y + 156.0F, 12.5F, 0, -9209206);
      }

      p.popClip();
      this.right.drawBar(c);
      float sy = this.cy + this.ch - 10;
      if (this.working) {
         p.round(this.cx, sy - 3.0F, this.cw, 6.0F, 3.0F, 822083583);
         p.round(this.cx, sy - 3.0F, this.cw * (float)this.progress, 6.0F, 3.0F, -9667073);
      } else if (!this.status.isEmpty()) {
         p.text(p.fit(this.status, this.cw, 12.5F, 0), this.cx, sy, 12.5F, 0, this.statusColour);
      }
   }

   private int icon(C_53553981 e) {
      C_22168528 loc = ((ResourcePackEntryAccessor)e).aetheris$getIcon();
      if (loc == null) {
         e.m_02283218(this.f_78495264.m_65924382());
         loc = ((ResourcePackEntryAccessor)e).aetheris$getIcon();
      }

      return MenuTextures.glTex(loc);
   }

   @Override
   protected boolean contentClick(int mx, int my, int button) {
      if (this.left.mouseDown(mx, my) || this.right.mouseDown(mx, my)) {
         return true;
      } else if (button == 0 && !this.working) {
         if (this.left.contains(mx, my)) {
            int i = (int)Math.floor((my - this.left.y + this.left.offset) / 48.0F) - 1;
            if (i >= -1 && i < PackMaker.Part.values().length) {
               this.selected = i;
               this.rebuildOptions();
               this.right.offset = 0.0F;
               return true;
            }
         }

         if (this.right.contains(mx, my)) {
            int i = (int)Math.floor((my - this.right.y + this.right.offset) / 56.0F);
            if (i >= 0 && i < this.options.size()) {
               this.choose(this.options.get(i));
               this.status = "";
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   protected void contentDrag(int mx, int my, int button) {
      this.left.mouseDrag(my);
      this.right.mouseDrag(my);
   }

   @Override
   protected void contentRelease(int mx, int my, int button) {
      this.left.mouseUp();
      this.right.mouseUp();
   }

   @Override
   protected void contentWheel(int mx, int my, int delta) {
      if (this.left.contains(mx, my)) {
         this.left.wheel(delta);
      } else {
         this.right.wheel(delta);
      }
   }

   public void testMake(String name, File basePack, PackMaker.Part part, File partPack) {
      this.headerField.set(name);
      this.base = basePack;
      if (part != null) {
         this.choices.put(part, partPack == null ? PackMaker.Choice.VANILLA : PackMaker.Choice.of(partPack));
      }

      this.make();
   }

   public boolean testWorking() {
      return this.working;
   }

   public String testStatus() {
      return this.status;
   }

   public List<File> testPacks() {
      List<File> out = new ArrayList<>();

      for (C_53553981 e : this.packs) {
         out.add(this.fileOf(e));
      }

      return out;
   }

   private static final class Option {
      final PackMaker.Choice choice;
      final C_53553981 entry;
      float hover;

      Option(PackMaker.Choice choice, C_53553981 entry) {
         this.choice = choice;
         this.entry = entry;
      }
   }
}
