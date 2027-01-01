package dev.aetheris.mc189.worldhud;

import com.google.common.net.InetAddresses;
import dev.aetheris.core.ServerAddress;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.discord.PublicAddress;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.replay.Recording;
import java.net.IDN;
import java.net.URI;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_91543234;

final class ServerAddressHud extends ReadoutHud {
   private static final String HIDDEN = "Hidden";
   private static final String NO_ADDRESS = "Unavailable";
   private static final String PREVIEW_ADDRESS = "play.example.org:25570";
   private final EnumSetting<ServerAddressHud.Privacy> privacy = this.add(new EnumSetting<>("privacy", "Address", ServerAddressHud.Privacy.HIDDEN))
      .describe("Domain names only masks numeric addresses. Minecraft's Hide Server Address always takes priority.");
   private final BooleanSetting trimPort = this.add(new BooleanSetting("trimPort", "Omit default port", true))
      .visibleWhen(() -> this.privacy.get() == ServerAddressHud.Privacy.FULL);
   private final SliderSetting maxLength = this.add(new SliderSetting("maxLength", "Maximum characters", 32.0, 16.0, 44.0, 1.0))
      .visibleWhen(() -> this.privacy.get() != ServerAddressHud.Privacy.HIDDEN);
   private final BooleanSetting showSingleplayer = this.add(new BooleanSetting("singleplayer", "Show in singleplayer", false));
   private final BooleanSetting showLabel = this.addLabel(true);
   private final EnumSetting<ServerAddressHud.LabelLook> labelLook = this.add(new EnumSetting<>("labelLook", "Label style", ServerAddressHud.LabelLook.WORD))
      .describe("Server icon shows the server's own one where its address is shown, else the drawing of a server.")
      .visibleWhen(this.showLabel::get);
   private final ServerIcon icon = new ServerIcon();
   private String address;
   private String picture;
   private boolean local;
   private String shownAddress;
   private String text;
   private ServerAddressHud.Privacy shownPrivacy;
   private boolean shownLabel;
   private boolean shownLocal;
   private boolean shownTrim;
   private int shownLength;

   ServerAddressHud() {
      super(
         "serveraddress", "Server Address", "Show a server address. Hidden by default and always masked for LAN games.", Anchor.MIDDLE_RIGHT, 0.71F, -1001028
      );
      this.accentColor.visibleWhen(this.showLabel::get);
      this.privacy.observe(this::clearAddress);
   }

   @Override
   protected void sample(Minecraft mc) {
      this.local = Replay.singleplayer(mc.m_10057689());
      if (mc.f_26407825 != null && mc.f_28396371 != null && (this.local ? this.showSingleplayer.get() : !mc.f_58088711.f_39380965)) {
         this.address = !this.local && this.privacy.get() != ServerAddressHud.Privacy.HIDDEN ? address(mc) : null;
         C_91543234 server = this.address != null && Replay.recording() == null ? mc.m_73689431() : null;
         this.picture = server == null ? null : server.m_93007113();
         this.setAvailable(true);
      } else {
         this.clearAddress();
      }
   }

   private static String address(Minecraft mc) {
      Recording rec = Replay.recording();
      if (rec != null) {
         return !rec.address.isEmpty() && !inLocalNetwork(rec.address) ? rec.address : null;
      } else {
         C_91543234 server = mc.m_73689431();
         return server != null && !server.m_73763716() ? server.f_01631523 : null;
      }
   }

   static boolean inLocalNetwork(String address) {
      String host = ServerAddress.host(address);
      return InetAddresses.isInetAddress(host) && PublicAddress.isPrivate(InetAddresses.forString(host));
   }

   private void clearAddress() {
      this.setAvailable(false);
      this.address = null;
      this.picture = null;
      this.shownAddress = null;
      this.shownPrivacy = null;
      this.setText("", "", "");
   }

   @Override
   protected void onDisable() {
      super.onDisable();
      this.clearAddress();
      this.icon.free();
   }

   @Override
   protected void drawIcon(HudCanvas canvas, float x, float y, float size, int color) {
      this.icon.draw(canvas, this.hasAddress() ? this.picture : null, x, y, size, this.getElement().getScale(), color);
   }

   private boolean hasAddress() {
      return !isEditorPreview() && this.picture != null && this.text != null && !this.text.equals("Hidden") && !this.text.equals("Unavailable");
   }

   @Override
   protected void refreshText() {
      boolean singleplayer = !isEditorPreview() && this.local;
      this.setIcon(this.showLabel.get() && !singleplayer && this.labelLook.get() == ServerAddressHud.LabelLook.ICON);
      ServerAddressHud.Privacy mode = this.privacy.get();
      String input = isEditorPreview() ? "play.example.org:25570" : this.address;
      boolean label = this.showLabel.get();
      int limit = this.maxLength.getInt();
      if (mode != this.shownPrivacy
         || !Objects.equals(input, this.shownAddress)
         || singleplayer != this.shownLocal
         || label != this.shownLabel
         || this.trimPort.get() != this.shownTrim
         || limit != this.shownLength) {
         this.shownAddress = input;
         this.shownPrivacy = mode;
         this.shownLocal = singleplayer;
         this.shownLabel = label;
         this.shownTrim = this.trimPort.get();
         this.shownLength = limit;
         this.text = singleplayer
            ? "Singleplayer"
            : (mode != ServerAddressHud.Privacy.HIDDEN && input != null ? displayAddress(input, mode, this.shownTrim, limit) : "Hidden");
         this.setText(label && !singleplayer ? "Server" : "", this.text, "");
      }
   }

   static String displayAddress(String address, boolean withPort) {
      return displayAddress(address, withPort ? ServerAddressHud.Privacy.FULL : ServerAddressHud.Privacy.HOST, false, 44);
   }

   private static String displayAddress(String address, ServerAddressHud.Privacy mode, boolean trim, int limit) {
      if (address != null && !address.isBlank() && address.length() <= 300) {
         String value = address.strip();
         int first = value.indexOf(58);
         int close = value.indexOf(93);
         boolean bracketed = value.charAt(0) == '[';
         boolean ipv6 = first != value.lastIndexOf(58);
         int end = bracketed ? close + 1 : (!ipv6 && first >= 0 ? first : value.length());
         if (end != 0 && (!bracketed || ipv6)) {
            String host = value.substring(0, end);
            String port = value.substring(end);

            try {
               label101:
               if (!port.isEmpty()) {
                  if (port.charAt(0) == ':' && port.length() >= 2 && port.length() <= 6) {
                     for (int i = 1; i < port.length(); i++) {
                        if (port.charAt(i) < '0' || port.charAt(i) > '9') {
                           return "Unavailable";
                        }
                     }

                     int number = Integer.parseInt(port, 1, port.length(), 10);
                     if (number >= 1 && number <= 65535) {
                        if (trim && number == 25565) {
                           port = "";
                        }
                        break label101;
                     }

                     return "Unavailable";
                  }

                  return "Unavailable";
               }

               if (ipv6) {
                  if (mode == ServerAddressHud.Privacy.DOMAIN) {
                     return "Hidden";
                  }

                  String literal = bracketed ? host : "[" + host + "]";
                  if (literal.indexOf(37) >= 0 || !literal.equals(URI.create("mc://" + literal).getHost())) {
                     return "Unavailable";
                  }
               } else {
                  label165: {
                     host = IDN.toASCII(host, 2);
                     if (!host.isEmpty() && host.length() <= 254) {
                        if (mode != ServerAddressHud.Privacy.DOMAIN || host.indexOf(46) >= 0 && !host.matches("[0-9.]+")) {
                           break label165;
                        }

                        return "Hidden";
                     }

                     return "Unavailable";
                  }
               }
            } catch (IllegalArgumentException var14) {
               return "Unavailable";
            }

            String result = mode == ServerAddressHud.Privacy.FULL ? host + port : host;
            if (result.length() <= limit) {
               return result;
            } else {
               int left = (limit - 3) / 2;
               return result.substring(0, left) + "..." + result.substring(result.length() - (limit - 3 - left));
            }
         } else {
            return "Unavailable";
         }
      } else {
         return "Unavailable";
      }
   }

   private static enum LabelLook {
      WORD("Word"),
      ICON("Server icon");

      final String label;

      private LabelLook(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Privacy {
      HIDDEN("Hidden"),
      DOMAIN("Domain names only"),
      HOST("Host only"),
      FULL("Host and port");

      final String label;

      private Privacy(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
