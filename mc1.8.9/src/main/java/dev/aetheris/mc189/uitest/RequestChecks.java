package dev.aetheris.mc189.uitest;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.VisualSwing;
import dev.aetheris.mc189.account.SkinTextures;
import dev.aetheris.mc189.features.Chat;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.fixes.OldSkins;
import dev.aetheris.mc189.mixin.GuiNewChatAccessor;
import dev.aetheris.module.AnimationsModule;
import dev.aetheris.module.RepeatCount;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_24605386;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_49202226;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class RequestChecks {
   private static final String SKIN = "ae7e51500000000000000000000000000000000000000000000000000000f4ce";
   private static final UUID KNOWN = new UUID(16384L, 113L);
   private static final UUID UNKNOWN = new UUID(16384L, 114L);
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private final List<UUID> asked = new ArrayList<>();
   private SkinTextures.Source source;
   private boolean focus;

   RequestChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.swings();
      this.chat();
      this.faces();
   }

   private void step(UiTestController.Step s) {
      this.t.steps.add(s);
   }

   private void server(Consumer<C_49202226> what) {
      C_29144146 server = this.mc.m_37046522();
      UUID id = this.mc.f_28396371.m_90846921();
      server.m_78135006(() -> what.accept(server.m_49852985().m_26937057(id)));
   }

   private void hold(boolean use, boolean attack) {
      C_23708450.m_57566831(this.mc.f_58088711.f_49149367.m_31350030(), use);
      C_23708450.m_57566831(this.mc.f_58088711.f_16700522.m_31350030(), attack);
   }

   private void look(float pitch) {
      this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = pitch;
      this.t.waitTicks(12);
   }

   private String state() {
      return "using "
         + this.mc.f_28396371.m_14571956()
         + ", swing "
         + this.swing()
         + ", at "
         + (this.mc.f_81460813 == null ? null : this.mc.f_81460813.f_92820457);
   }

   private float swing() {
      return VisualSwing.progress(this.mc.f_28396371, 0.0F, 1.0F);
   }

   private void swings() {
      AnimationsModule animations = AetherisCore.get().animations;
      this.step(() -> {
         this.mc.m_52715402(null);
         animations.resetSettings();
         animations.setEnabled(true);
         this.focus = this.mc.f_92501186;
         this.mc.f_92501186 = true;
         this.mc.f_28396371.f_29439708.f_13682807 = 0;
         this.server(p -> p.f_29439708.m_33431716(0, new C_88708284(C_97448347.f_77207181)));
         this.t.waitTicks(10);
      });
      this.step(() -> {
         this.hold(true, false);
         this.look(70.0F);
      });
      this.step(() -> {
         this.t.check("1.7 Animations: no swing while only blocking", this.mc.f_28396371.m_14571956() && this.swing() == 0.0F, this.state());
         this.hold(true, true);
         this.look(70.0F);
      });
      this.step(() -> {
         this.t.check("1.7 Animations: clicking at a block while blocking swings", this.mc.f_28396371.m_14571956() && this.swing() > 0.0F, this.state());
         this.look(-80.0F);
      });
      this.step(() -> {
         this.t.check("1.7 Animations: clicking in the air while blocking does not", this.mc.f_28396371.m_14571956() && this.swing() == 0.0F, this.state());
         animations.punchAir.set(true);
         this.t.waitTicks(12);
      });
      this.step(() -> {
         this.t.check("1.7 Animations: it does with Punch in the air", this.mc.f_28396371.m_14571956() && this.swing() > 0.0F, this.state());
         this.hold(true, false);
         this.t.waitTicks(10);
      });
      this.step(() -> {
         this.hold(false, false);
         this.mc.f_92501186 = this.focus;
         animations.resetSettings();
         animations.setEnabled(false);
         this.server(p -> p.f_29439708.m_33431716(0, null));
         this.look(20.0F);
      });
   }

   private void chat() {
      this.step(
         () -> {
            Chat chat = Features.CHAT;
            boolean on = chat.isEnabled();
            boolean stack = chat.stack.get();
            boolean times = chat.timestamps.get();
            boolean faces = chat.faces.get();
            RepeatCount style = chat.countStyle.get();
            chat.setEnabled(true);
            chat.stack.set(true);
            chat.timestamps.set(false);
            chat.faces.set(false);
            StringBuilder said = new StringBuilder();

            for (RepeatCount r : RepeatCount.values()) {
               chat.countStyle.set(r);

               for (int i = 0; i < 3; i++) {
                  this.mc.f_28235293.m_20387035().m_01836522(new C_69136080("uitest " + r.ordinal()));
               }

               said.append(((GuiNewChatAccessor)this.mc.f_28235293.m_20387035()).aetheris$lines().get(0).m_15183391().m_30058393()).append(';');
            }

            this.t
               .check(
                  "Chat: the count of repeats in every style",
                  said.toString().equals("uitest 0 (x3);uitest 1 (3);uitest 2 [x3];uitest 3 [3];uitest 4 {x3};uitest 5 {3};uitest 6 x3;"),
                  said.toString()
               );
            chat.countStyle.set(style);
            chat.stack.set(stack);
            chat.timestamps.set(times);
            chat.faces.set(faces);
            chat.setEnabled(on);
            this.t.shotAfter("uitest-159-chat-counts.png", 3);
         }
      );
   }

   private static C_22168528 skin() {
      return new C_22168528("skins/ae7e51500000000000000000000000000000000000000000000000000000f4ce");
   }

   private void faces() {
      File[] cached = new File[1];
      this.step(
         () -> {
            this.source = SkinTextures.source;
            SkinTextures.source = (profile, fresh) -> {
               synchronized (this.asked) {
                  this.asked.add(profile.getId());
               }

               GameProfile full = new GameProfile(profile.getId(), profile.getName());
               if (profile.getId().equals(KNOWN)) {
                  String textures = "{\"timestamp\":1,\"profileId\":\""
                     + KNOWN.toString().replace("-", "")
                     + "\",\"profileName\":\"Uitest\",\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/ae7e51500000000000000000000000000000000000000000000000000000f4ce\",\"metadata\":{\"model\":\"slim\"}}}}";
                  full.getProperties().put("textures", new Property("textures", Base64.getEncoder().encodeToString(textures.getBytes(StandardCharsets.UTF_8))));
               }

               return full;
            };
            File folder = new File(
               ((OldSkins.Loader)this.mc.m_00917909()).aetheris$folder(), "ae7e51500000000000000000000000000000000000000000000000000000f4ce".substring(0, 2)
            );
            cached[0] = new File(folder, "ae7e51500000000000000000000000000000000000000000000000000000f4ce");
            BufferedImage picture = new BufferedImage(64, 64, 2);

            for (int i = 0; i < 4096; i++) {
               picture.setRGB(i % 64, i / 64, -14647104);
            }

            try {
               folder.mkdirs();
               ImageIO.write(picture, "png", cached[0]);
            } catch (IOException var5) {
               this.t.check("the made-up skin can be written", false, var5.toString());
            }

            this.t
               .check(
                  "Account faces: the default skin until the account's own is there",
                  C_24605386.m_86876235(KNOWN).equals(SkinTextures.player(KNOWN.toString(), "Uitest", true).location()),
                  ""
               );
            SkinTextures.player(UNKNOWN.toString(), "Nobody", true);
            this.t.waitTicks(30);
         }
      );
      this.step(
         () -> {
            SkinTextures.Skin known = SkinTextures.player(KNOWN.toString().replace("-", ""), "Uitest", true);
            this.t
               .check(
                  "Account faces: the skin of an account that is not signed in",
                  skin().equals(known.location()) && known.slim && known.texture() != 0,
                  known.location() + ", slim " + known.slim
               );
            SkinTextures.Skin none = SkinTextures.player(UNKNOWN.toString(), "Nobody", true);
            this.t
               .check(
                  "Account faces: the default skin when nothing is found",
                  C_24605386.m_86876235(UNKNOWN).equals(none.location()),
                  String.valueOf(none.location())
               );
            this.t.waitTicks(10);
         }
      );
      this.step(() -> {
         synchronized (this.asked) {
            this.t.check("Account faces: each account is asked for once", this.asked.size() == 2, this.asked.toString());
         }

         SkinTextures.source = this.source;
         cached[0].delete();
      });
   }
}
