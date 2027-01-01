package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.gui.gfx.Paint;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.net.IDN;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_57884255;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_84401788;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_70802293.C_67849684;
import net.minecraft.unmapped.C_70802293.C_70214551;
import net.minecraft.unmapped.C_70802293.C_72180471;
import net.minecraft.unmapped.C_91543234.C_10009344;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ServersScreen extends MenuScreen {
   private static final Logger LOGGER = LogManager.getLogger("Aetheris");
   private static final int PROTOCOL = 47;
   private static final int CARD_H = 72;
   private static final int GAP = 8;
   private static final int SECTION_H = 34;
   private static final int GOOD = -10758502;
   private static final int WARN = -867219;
   private static final C_22168528 UNKNOWN_ICON = new C_22168528("textures/misc/unknown_server.png");
   private static final AtomicInteger THREADS = new AtomicInteger();
   private static final ExecutorService PING = Executors.newFixedThreadPool(5, r -> {
      Thread t = new Thread(r, "Aetheris server pinger #" + THREADS.incrementAndGet());
      t.setDaemon(true);
      return t;
   });
   private final C_57884255 servers;
   private final C_84401788 pinger = new C_84401788();
   private final C_72180471 lanList = new C_72180471();
   private C_70214551 lanThread;
   private List<C_67849684> lan = new ArrayList<>();
   private final MenuTextures textures = new MenuTextures();
   private final Map<C_91543234, ServersScreen.Icon> icons = new HashMap<>();
   private final MenuKit.Scroll scroll = new MenuKit.Scroll();
   private final List<ServersScreen.Row> rows = new ArrayList<>();
   private ServersScreen.Row selected;
   private long lastClick;
   private ServersScreen.Row lastClicked;
   private ServersScreen.Row pressed;
   private int pressY;
   private float grab;
   private boolean dragging;
   private int dragMouseY;
   private MenuKit.Btn join;
   private MenuKit.Btn edit;
   private MenuKit.Btn delete;
   private String tooltip;
   private int tooltipX;
   private int tooltipY;

   public ServersScreen(C_85740840 parent) {
      super(parent);
      this.servers = new C_57884255(Minecraft.m_20213497());
   }

   @Override
   protected String title() {
      return "Multiplayer";
   }

   @Override
   protected void build() {
      this.headerButtons.clear();
      this.footerLeft.clear();
      this.footerRight.clear();
      String query = this.headerField == null ? "" : this.headerField.text;
      this.headerField = new MenuKit.Field("Search servers", "search");
      this.headerField.set(query);
      this.headerField.onChange = s -> this.rebuildRows();
      this.footerLeft.add(new MenuKit.Btn("Add server", "plus", 1, () -> this.openEditor(null)));
      this.footerLeft.add(new MenuKit.Btn("Direct connect", "log-in", 1, this::openDirect));
      MenuKit.Btn refresh = new MenuKit.Btn(this.pw >= 880 ? "Refresh" : "", "refresh", 1, this::refresh);
      refresh.tip = "Refresh (F5)";
      this.footerLeft.add(refresh);
      this.delete = new MenuKit.Btn("Delete", "trash", 1, this::confirmDelete);
      this.edit = new MenuKit.Btn("Edit", "pencil", 1, () -> {
         if (this.selected instanceof ServersScreen.ServerRow s) {
            this.openEditor(s);
         }
      });
      this.join = new MenuKit.Btn("Join server", "play", 0, this::joinSelected);
      this.footerRight.add(this.delete);
      this.footerRight.add(this.edit);
      this.footerRight.add(this.join);
      if (this.lanThread == null) {
         try {
            this.lanThread = new C_70214551(this.lanList);
            this.lanThread.start();
         } catch (Exception var4) {
            LOGGER.warn("LAN server detection failed to start: {}", var4.getMessage());
         }
      }

      this.rebuildRows();
   }

   @Override
   protected void layout() {
      this.scroll.bounds(this.cx, this.cy, this.cw, this.ch);
   }

   private void rebuildRows() {
      Object keep = this.selected instanceof ServersScreen.ServerRow s ? s.data : (this.selected instanceof ServersScreen.LanRow l ? l.server : null);
      C_91543234 held = this.pressed instanceof ServersScreen.ServerRow sx ? sx.data : null;
      String q = this.headerField == null ? "" : this.headerField.text.trim().toLowerCase(Locale.ROOT);
      this.rows.clear();
      this.selected = null;

      for (int i = 0; i < this.servers.m_39715249(); i++) {
         C_91543234 d = this.servers.m_74634226(i);
         if (q.isEmpty() || d.f_20279990.toLowerCase(Locale.ROOT).contains(q) || d.f_01631523.toLowerCase(Locale.ROOT).contains(q)) {
            ServersScreen.ServerRow r = new ServersScreen.ServerRow(d, i);
            this.rows.add(r);
            if (d == keep) {
               this.selected = r;
            }
         }
      }

      this.rows.add(new ServersScreen.SectionRow("Local network"));

      for (C_67849684 lx : this.lan) {
         if (q.isEmpty() || lx.m_50915178().toLowerCase(Locale.ROOT).contains(q)) {
            ServersScreen.LanRow r = new ServersScreen.LanRow(lx);
            this.rows.add(r);
            if (lx == keep) {
               this.selected = r;
            }
         }
      }

      float y = 0.0F;

      for (ServersScreen.Row r : this.rows) {
         r.y = y;
         y += r.h + (r instanceof ServersScreen.SectionRow ? 4 : 8);
      }

      this.scroll.content = Math.max(0.0F, y - 8.0F);
      this.pressed = held != null && !this.searching() ? rowOf(this.rows, held) : null;
      this.dragging = this.dragging & this.pressed != null;
      this.updateButtons();
   }

   private static ServersScreen.ServerRow rowOf(List<ServersScreen.Row> rows, C_91543234 data) {
      for (ServersScreen.Row r : rows) {
         if (r instanceof ServersScreen.ServerRow s && s.data == data) {
            return s;
         }
      }

      return null;
   }

   static int landing(List<ServersScreen.Row> rows, C_91543234 data, int slot) {
      if (rowOf(rows, data) == null) {
         return -1;
      } else {
         List<ServersScreen.ServerRow> order = new ArrayList<>();

         for (ServersScreen.Row r : rows) {
            if (r instanceof ServersScreen.ServerRow s) {
               order.add(s);
            }
         }

         return order.get(Math.max(0, Math.min(order.size() - 1, slot))).index;
      }
   }

   private void updateButtons() {
      if (this.join != null) {
         this.join.enabled = this.selected instanceof ServersScreen.ServerRow || this.selected instanceof ServersScreen.LanRow;
         this.edit.enabled = this.selected instanceof ServersScreen.ServerRow;
         this.delete.enabled = this.selected instanceof ServersScreen.ServerRow;
      }
   }

   private boolean searching() {
      return this.headerField != null && !this.headerField.text.trim().isEmpty();
   }

   private void refresh() {
      this.f_78495264.m_52715402(new ServersScreen(this.parent));
   }

   private void ping(C_91543234 d) {
      if (!d.f_94322754) {
         d.f_94322754 = true;
         d.f_42674065 = -2L;
         d.f_66672935 = "";
         d.f_90739178 = "";
         PING.submit(() -> {
            try {
               this.pinger.m_29914745(d);
            } catch (Exception var3) {
               d.f_42674065 = -1L;
               d.f_66672935 = C_49122968.f_10222237 + (var3 instanceof UnknownHostException ? "Can't resolve hostname" : "Can't connect to server");
            }
         });
      }
   }

   private int iconTexture(C_91543234 d) {
      String data = d.m_93007113();
      ServersScreen.Icon icon = this.icons.computeIfAbsent(d, k -> new ServersScreen.Icon());
      if (data == null ? icon.data != null : !data.equals(icon.data)) {
         this.textures.free(icon.tex);
         icon.tex = null;
         icon.data = data;
         if (data != null) {
            try {
               BufferedImage img = SizedImage.read(new ByteArrayInputStream(Base64.getDecoder().decode(data)), 64);
               if (img != null) {
                  icon.tex = this.textures.upload(img);
               }
            } catch (Exception var5) {
               LOGGER.debug("Bad server icon for {}: {}", d.f_01631523, var5.getMessage());
            }

            if (icon.tex == null) {
               d.m_19541485(null);
               icon.data = null;
            }
         }
      }

      return icon.tex != null ? MenuTextures.glTex(icon.tex) : MenuTextures.glTex(UNKNOWN_ICON);
   }

   private void join(C_91543234 d) {
      if (!hasHost(d.f_01631523)) {
         MenuKit.Modal m = new MenuKit.Modal("Join server");
         m.message = "This server's address can't be used. Edit the server to correct it.";
         m.onCancel = this::closeModal;
         m.button("Close", 0, this::closeModal);
         this.showModal(m);
      } else {
         this.f_78495264.m_52715402(new C_43496149(this, this.f_78495264, d));
      }
   }

   private void joinSelected() {
      if (this.selected instanceof ServersScreen.ServerRow s) {
         this.join(s.data);
      } else if (this.selected instanceof ServersScreen.LanRow l) {
         this.join(new C_91543234(l.server.m_50915178(), l.server.m_67501074(), true));
      }
   }

   private void openEditor(ServersScreen.ServerRow row) {
      MenuKit.Modal m = new MenuKit.Modal(row == null ? "Add server" : "Edit server");
      MenuKit.Field name = m.field("Server name", "Minecraft Server", row == null ? "" : row.data.f_20279990);
      MenuKit.Field address = m.field("Address", "play.example.net", row == null ? "" : row.data.f_01631523);
      name.max = 64;
      address.max = 128;
      C_10009344[] mode = new C_10009344[]{row == null ? C_10009344.f_35823541 : row.data.m_70457797()};
      MenuKit.Btn packs = m.choice("Server resource packs", modeName(mode[0]), null);
      packs.action = () -> {
         C_10009344[] all = C_10009344.values();
         mode[0] = all[(mode[0].ordinal() + 1) % all.length];
         packs.label = modeName(mode[0]);
      };
      Runnable save = () -> {
         String n = name.text.trim().isEmpty() ? "Minecraft Server" : name.text.trim();
         String a = address.text.trim();
         String problem = checkAddress(a);
         if (problem != null) {
            m.error = problem;
         } else {
            if (row == null) {
               C_91543234 d = new C_91543234(n, a, false);
               d.m_92501440(mode[0]);
               this.servers.m_09560277(d);
            } else {
               row.data.f_20279990 = n;
               if (!row.data.f_01631523.equals(a)) {
                  row.data.f_01631523 = a;
                  row.data.f_94322754 = false;
               }

               row.data.m_92501440(mode[0]);
            }

            this.servers.m_50190931();
            this.closeModal();
            this.rebuildRows();
         }
      };
      m.onSubmit = save;
      m.onCancel = this::closeModal;
      m.button("Cancel", 2, this::closeModal);
      m.button(row == null ? "Add server" : "Save", 0, save);
      this.showModal(m);
   }

   private static String modeName(C_10009344 mode) {
      return switch (mode) {
         case f_30721518 -> "Enabled";
         case f_24996401 -> "Disabled";
         default -> "Prompt";
      };
   }

   static String checkAddress(String a) {
      if (a.isEmpty()) {
         return "Enter the server's address.";
      } else if (a.contains(" ")) {
         return "The address can't contain spaces.";
      } else {
         int colon = a.lastIndexOf(58);
         if (colon > 0 && a.indexOf(93) < colon && a.indexOf(58) == colon) {
            try {
               int port = Integer.parseInt(a.substring(colon + 1));
               if (port < 1 || port > 65535) {
                  return "The port must be between 1 and 65535.";
               }
            } catch (NumberFormatException var3) {
               return "The port after ':' must be a number.";
            }
         }

         return hasHost(a) ? null : "This is not a server address.";
      }
   }

   static boolean hasHost(String address) {
      String host = address;
      int close = address.startsWith("[") ? address.indexOf(93) : -1;
      if (close > 0) {
         host = address.substring(1, close);
      } else {
         String[] parts = address.split(":");
         if (parts.length == 0) {
            return false;
         }

         if (parts.length <= 2) {
            host = parts[0];
         }
      }

      try {
         IDN.toASCII(host);
         return true;
      } catch (IllegalArgumentException var4) {
         return false;
      }
   }

   private void openDirect() {
      MenuKit.Modal m = new MenuKit.Modal("Direct connect");
      MenuKit.Field address = m.field("Address", "play.example.net", this.f_78495264.f_58088711.f_29321489 == null ? "" : this.f_78495264.f_58088711.f_29321489);
      address.max = 128;
      Runnable go = () -> {
         String a = address.text.trim();
         String problem = checkAddress(a);
         if (problem != null) {
            m.error = problem;
         } else {
            this.f_78495264.f_58088711.f_29321489 = a;
            this.f_78495264.f_58088711.m_18664673();
            this.closeModal();
            this.join(new C_91543234("Minecraft Server", a, false));
         }
      };
      m.onSubmit = go;
      m.onCancel = this::closeModal;
      m.button("Cancel", 2, this::closeModal);
      m.button("Join server", 0, go);
      this.showModal(m);
   }

   private void confirmDelete() {
      if (this.selected instanceof ServersScreen.ServerRow row) {
         this.pressed = null;
         this.dragging = false;
         MenuKit.Modal m = new MenuKit.Modal("Delete server");
         m.message = "Remove \"" + C_49122968.m_43649046(row.data.f_20279990) + "\" from the server list? This can't be undone.";
         m.onCancel = this::closeModal;
         m.button("Cancel", 2, this::closeModal);
         m.button("Delete", 3, () -> {
            this.servers.m_32776688(row.index);
            this.servers.m_50190931();
            this.textures.free(this.icons.containsKey(row.data) ? this.icons.remove(row.data).tex : null);
            this.selected = null;
            this.closeModal();
            this.rebuildRows();
         });
         this.showModal(m);
      }
   }

   private void move(int from, int to) {
      if (from != to) {
         int step = to > from ? 1 : -1;

         for (int i = from; i != to; i += step) {
            this.servers.m_88851313(i, i + step);
         }

         this.servers.m_50190931();
      }
   }

   @Override
   public void m_53520780() {
      super.m_53520780();
      if (this.lanList.m_58239590()) {
         this.lan = new ArrayList<>(this.lanList.m_29206620());
         this.lanList.m_49426099();
         this.rebuildRows();
      }

      this.pinger.m_58334340();
   }

   @Override
   public void m_47002234() {
      super.m_47002234();
      if (this.lanThread != null) {
         this.lanThread.interrupt();
         this.lanThread = null;
      }

      this.pinger.m_04045546();
      this.textures.free();
      this.icons.clear();
   }

   private int dragTarget() {
      if (!(this.pressed instanceof ServersScreen.ServerRow)) {
         return -1;
      } else {
         float top = this.dragMouseY - this.grab - this.cy + this.scroll.offset;
         int count = 0;

         for (ServersScreen.Row r : this.rows) {
            if (r instanceof ServersScreen.ServerRow) {
               count++;
            }
         }

         int slot = Math.round(top / 80.0F);
         return Math.max(0, Math.min(count - 1, slot));
      }
   }

   @Override
   protected void drawContent(Widgets.Ctx c) {
      Paint p = c.p;
      this.scroll.update(c.dt);
      int target = this.dragging ? this.dragTarget() : -1;
      int from = this.dragging ? this.rows.indexOf(this.pressed) : -1;
      p.pushClip(this.cx - 4, this.cy, this.cw + 8, this.ch);
      boolean empty = this.servers.m_39715249() == 0 && !this.searching();

      for (int i = 0; i < this.rows.size(); i++) {
         ServersScreen.Row r = this.rows.get(i);
         float y = r.y;
         if (this.dragging && r instanceof ServersScreen.ServerRow && r != this.pressed) {
            if (i > from && i <= target) {
               y -= 80.0F;
            } else if (i < from && i >= target) {
               y += 80.0F;
            }
         }

         r.shown = r.placed ? Anim.approach(r.shown, y, c.dt, 18.0F) : y;
         r.placed = true;
         if (r != this.pressed || !this.dragging) {
            float ry = this.cy + r.shown - this.scroll.offset;
            if (!(ry > this.cy + this.ch) && !(ry + r.h < this.cy)) {
               this.drawRow(c, r, ry, false);
            }
         }
      }

      if (empty) {
         float ey = this.cy + 40;
         p.icon("server", this.cx + this.cw / 2.0F, ey, 28.0F, -9209206);
         p.textCentre("No servers yet", this.cx + this.cw / 2.0F, ey + 34.0F, 15.0F, 1, -1512463);
         p.textCentre("Add a server or connect directly with the buttons below.", this.cx + this.cw / 2.0F, ey + 56.0F, 12.5F, 0, -9209206);
      }

      p.popClip();
      this.scroll.drawBar(c);
      if (this.dragging && this.pressed != null) {
         float ry = Math.max((float)(this.cy - 10), Math.min((float)(this.cy + this.ch - 72 + 10), this.dragMouseY - this.grab));
         p.shadow(this.cx, ry, this.cw, 72.0F, 12.0F, 24.0F, -1711276032);
         this.drawRow(c, this.pressed, ry, true);
      }
   }

   private void drawRow(Widgets.Ctx c, ServersScreen.Row r, float y, boolean lifted) {
      Paint p = c.p;
      boolean over = !this.dragging
         && this.scroll.contains(c.mouseX, c.mouseY)
         && c.mouseX >= this.cx
         && c.mouseX < this.cx + this.cw
         && c.mouseY >= y
         && c.mouseY < y + r.h;
      r.hover = Anim.approach(r.hover, !over && !lifted ? 0.0F : 1.0F, c.dt, 18.0F);
      if (r instanceof ServersScreen.SectionRow s) {
         p.text(s.label.toUpperCase(Locale.ROOT), this.cx + 4, y + 20.0F, 10.5F, 1, -9209206);
         float lw = p.width(s.label.toUpperCase(Locale.ROOT), 10.5F, 1);
         if (this.lan.isEmpty()) {
            int dots = (int)(c.now / 400000000L % 4L);
            p.text("Scanning" + ".".repeat(dots), this.cx + lw + 16.0F, y + 20.0F, 11.5F, 0, -9209206);
         }
      } else {
         card(c, this.cx, y, this.cw, r.h, r.hover, r == this.selected);
         float ix = this.cx + 10;
         float iy = y + 10.0F;
         float tx = this.cx + 76;
         if (r instanceof ServersScreen.ServerRow s) {
            C_91543234 d = s.data;
            this.ping(d);
            p.image(this.iconTexture(d), ix, iy, 52.0F, 52.0F, 0.0F, 0.0F, 1.0F, 1.0F, -1);
            boolean overIcon = over && c.mouseX < ix + 52.0F && c.mouseY >= iy && c.mouseY < iy + 52.0F;
            if (overIcon) {
               p.rect(ix, iy, 52.0F, 52.0F, -1728053248);
               p.icon("play", ix + 26.0F, iy + 26.0F, 22.0F, -1512463);
            }

            String name = C_49122968.m_43649046(d.f_20279990);
            float right = this.drawStatus(c, d, y);
            p.text(p.fit(name, right - tx - 12.0F, 14.0F, 1), tx, y + 20.0F, 14.0F, 1, -1512463);
            this.drawMotd(p, d.f_66672935 == null ? "" : d.f_66672935, tx, y + 32.0F, this.cx + this.cw - 14 - tx);
         } else if (r instanceof ServersScreen.LanRow l) {
            p.round(ix, iy, 52.0F, 52.0F, 10.0F, -14670803);
            p.icon("wifi", ix + 26.0F, iy + 26.0F, 22.0F, -6511694);
            p.text(p.fit(C_49122968.m_43649046(l.server.m_50915178()), this.cw - 100, 14.0F, 1), tx, y + 22.0F, 14.0F, 1, -1512463);
            String sub = this.f_78495264.f_58088711.f_39380965 ? "LAN world" : "LAN world  ·  " + l.server.m_67501074();
            p.text(p.fit(sub, this.cw - 100, 12.5F, 0), tx, y + 46.0F, 12.5F, 0, -9209206);
         }
      }
   }

   private float drawStatus(Widgets.Ctx c, C_91543234 d, float y) {
      Paint p = c.p;
      float rx = this.cx + this.cw - 16;
      String icon;
      int colour;
      String text;
      if (d.f_42674065 == -2L) {
         String[] cycle = new String[]{"signal-zero", "signal-low", "signal-medium", "signal-high", "signal"};
         icon = cycle[(int)(c.now / 150000000L % cycle.length)];
         colour = -9209206;
         text = "Pinging";
      } else if (d.f_42674065 < 0L) {
         icon = "wifi-off";
         colour = -1019528;
         text = "No connection";
      } else {
         long ms = d.f_42674065;
         icon = ms < 150L ? "signal" : (ms < 300L ? "signal-high" : (ms < 600L ? "signal-medium" : (ms < 1000L ? "signal-low" : "signal-zero")));
         colour = ms < 150L ? -10758502 : (ms < 600L ? -867219 : -1019528);
         text = ms + " ms";
      }

      boolean incompatible = d.f_42674065 >= 0L && d.f_02771442 != 47;
      if (incompatible) {
         icon = "triangle-alert";
         colour = -867219;
         text = d.f_80588774 == null ? "Other version" : C_49122968.m_43649046(d.f_80588774);
      }

      p.icon(icon, rx - 8.0F, y + 20.0F, 15.0F, colour);
      float tw = p.width(text, 11.5F, 1);
      p.textRight(text, rx - 22.0F, y + 20.0F, 11.5F, 1, incompatible ? -867219 : -6511694);
      float left = rx - 22.0F - tw;
      String pop = d.f_90739178 == null ? "" : d.f_90739178;
      if (!pop.isEmpty() && !incompatible) {
         float pw = MenuKit.mcWidth(pop, 10.0F);
         MenuKit.mcText(p, pop, rx - pw, y + 40.0F, 10.0F, -8355712, false);
         boolean overPop = c.mouseX >= rx - pw - 4.0F && c.mouseX < rx + 4.0F && c.mouseY >= y + 36.0F && c.mouseY < y + 54.0F;
         if (overPop && d.f_54272623 != null && !d.f_54272623.isEmpty()) {
            this.tooltip = d.f_54272623;
            this.tooltipX = c.mouseX;
            this.tooltipY = c.mouseY;
         }
      }

      return left;
   }

   private void drawMotd(Paint p, String motd, float x, float y, float max) {
      List<String> lines = this.f_78495264.f_21497584.m_99776868(motd, MenuKit.mcPixels(max - 160.0F, 10.0F));

      for (int i = 0; i < Math.min(2, lines.size()); i++) {
         MenuKit.mcText(p, lines.get(i), x, y + i * 14, 10.0F, -8355712, false);
      }
   }

   @Override
   protected void drawOverlay(Widgets.Ctx c) {
      if (this.tooltip != null) {
         Paint p = c.p;
         String[] lines = this.tooltip.split("\n");
         float w = 0.0F;

         for (String l : lines) {
            w = Math.max(w, MenuKit.mcWidth(l, 10.0F));
         }

         float tw = w + 20.0F;
         float th = lines.length * 13 + 14;
         float tx = Math.min(this.f_05230747 - tw - 8.0F, (float)(this.tooltipX + 12));
         float ty = Math.min(this.f_07021018 - th - 8.0F, (float)(this.tooltipY + 12));
         p.round(tx, ty, tw, th, 8.0F, -14670803);
         p.stroke(tx, ty, tw, th, 8.0F, 1.0F, 620756991);

         for (int i = 0; i < lines.length; i++) {
            MenuKit.mcText(p, lines[i], tx + 10.0F, ty + 8.0F + i * 13, 10.0F, -5592406, false);
         }

         this.tooltip = null;
      }
   }

   private ServersScreen.Row rowAt(int mx, int my) {
      if (this.scroll.contains(mx, my) && mx >= this.cx && mx < this.cx + this.cw) {
         float y = my - this.cy + this.scroll.offset;

         for (ServersScreen.Row r : this.rows) {
            if (!(r instanceof ServersScreen.SectionRow) && y >= r.y && y < r.y + r.h) {
               return r;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @Override
   protected boolean contentClick(int mx, int my, int button) {
      if (this.scroll.mouseDown(mx, my)) {
         return true;
      } else {
         ServersScreen.Row r = this.rowAt(mx, my);
         if (r != null && button == 0) {
            this.selected = r;
            this.updateButtons();
            float ry = this.cy + r.y - this.scroll.offset;
            boolean onIcon = mx < this.cx + 62 && my >= ry + 10.0F && my < ry + 62.0F;
            long now = System.currentTimeMillis();
            if (!onIcon && (r != this.lastClicked || now - this.lastClick >= 300L)) {
               this.lastClicked = r;
               this.lastClick = now;
               if (r instanceof ServersScreen.ServerRow && !this.searching()) {
                  this.pressed = r;
                  this.pressY = my;
                  this.grab = my - ry;
                  this.dragMouseY = my;
               }

               return true;
            } else {
               this.lastClicked = null;
               this.joinSelected();
               return true;
            }
         } else {
            return false;
         }
      }
   }

   @Override
   protected void contentDrag(int mx, int my, int button) {
      this.scroll.mouseDrag(my);
      if (this.pressed != null) {
         this.dragMouseY = my;
         if (!this.dragging && Math.abs(my - this.pressY) > 5) {
            this.dragging = true;
         }

         if (this.dragging) {
            if (my < this.cy + 24) {
               this.scroll.wheel(1);
            } else if (my > this.cy + this.ch - 24) {
               this.scroll.wheel(-1);
            }
         }
      }
   }

   @Override
   protected void contentRelease(int mx, int my, int button) {
      this.scroll.mouseUp();
      if (this.dragging && this.pressed instanceof ServersScreen.ServerRow s) {
         C_91543234 moved = s.data;
         int toIndex = landing(this.rows, moved, this.dragTarget());
         this.pressed = null;
         this.dragging = false;
         if (toIndex < 0) {
            return;
         }

         this.move(s.index, toIndex);
         Map<C_91543234, Float> shownBy = new HashMap<>();

         for (ServersScreen.Row r : this.rows) {
            if (r instanceof ServersScreen.ServerRow sr) {
               shownBy.put(sr.data, sr.shown);
            }
         }

         this.rebuildRows();

         for (ServersScreen.Row rx : this.rows) {
            if (rx instanceof ServersScreen.ServerRow sr) {
               Float sh = shownBy.get(sr.data);
               if (sh != null) {
                  sr.shown = sr.data == moved ? this.dragMouseY - this.grab - this.cy + this.scroll.offset : sh;
                  sr.placed = true;
               }

               if (sr.data == moved) {
                  this.selected = sr;
               }
            }
         }

         this.updateButtons();
         this.lastClicked = null;
      }

      this.pressed = null;
      this.dragging = false;
   }

   @Override
   protected void contentWheel(int mx, int my, int delta) {
      this.scroll.wheel(delta);
   }

   @Override
   protected boolean contentKey(char ch, int key) {
      if (key == 63) {
         this.refresh();
         return true;
      } else if (key != 28 && key != 156) {
         if (key == 211 && this.selected instanceof ServersScreen.ServerRow) {
            this.confirmDelete();
            return true;
         } else if (key != 200 && key != 208) {
            return false;
         } else {
            List<ServersScreen.Row> pick = new ArrayList<>();

            for (ServersScreen.Row r : this.rows) {
               if (!(r instanceof ServersScreen.SectionRow)) {
                  pick.add(r);
               }
            }

            if (pick.isEmpty()) {
               return true;
            } else {
               int i = pick.indexOf(this.selected);
               if (m_31868779() && this.selected instanceof ServersScreen.ServerRow s && !this.searching()) {
                  int to = s.index + (key == 200 ? -1 : 1);
                  if (to >= 0 && to < this.servers.m_39715249()) {
                     this.move(s.index, to);
                     this.rebuildRows();
                  }

                  return true;
               } else {
                  i = i < 0 ? 0 : Math.max(0, Math.min(pick.size() - 1, i + (key == 200 ? -1 : 1)));
                  this.selected = pick.get(i);
                  this.scroll.reveal(this.selected.y, this.selected.h);
                  this.updateButtons();
                  return true;
               }
            }
         }
      } else {
         this.joinSelected();
         return true;
      }
   }

   public int serverCount() {
      return this.servers.m_39715249();
   }

   public String serverName(int i) {
      return this.servers.m_74634226(i).f_20279990;
   }

   public String serverText(int i) {
      return this.servers.m_74634226(i).f_66672935;
   }

   public String testDirect(String address) {
      this.openDirect();
      this.modal.fields.get(0).set(address);
      this.modal.onSubmit.run();
      return this.modal == null ? null : this.modal.error;
   }

   public String testJoin(String address) {
      this.closeModal();
      this.join(new C_91543234("test", address, false));
      return this.modal == null ? null : this.modal.message;
   }

   public void testAdd(String name, String address) {
      this.openEditor(null);
      this.modal.fields.get(0).set(name);
      this.modal.fields.get(1).set(address);
      this.modal.onSubmit.run();
   }

   public void testDelete(int i) {
      for (ServersScreen.Row r : this.rows) {
         if (r instanceof ServersScreen.ServerRow s && s.index == i) {
            this.selected = r;
         }
      }

      this.confirmDelete();
      this.modal.buttons.get(1).action.run();
   }

   public void testMove(int from, int to) {
      this.move(from, to);
      this.rebuildRows();
   }

   public boolean hasModal() {
      return this.modal != null;
   }

   private static final class Icon {
      String data;
      C_66554568 tex;
   }

   private static final class LanRow extends ServersScreen.Row {
      final C_67849684 server;

      LanRow(C_67849684 server) {
         this.server = server;
         this.h = 72.0F;
      }
   }

   abstract static class Row {
      float y;
      float shown;
      float h;
      float hover;
      boolean placed;
   }

   static final class SectionRow extends ServersScreen.Row {
      final String label;

      SectionRow(String label) {
         this.label = label;
         this.h = 34.0F;
      }
   }

   static final class ServerRow extends ServersScreen.Row {
      final C_91543234 data;
      final int index;

      ServerRow(C_91543234 data, int index) {
         this.data = data;
         this.index = index;
         this.h = 72.0F;
      }
   }
}
