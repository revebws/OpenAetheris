package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Chat;
import dev.aetheris.mc189.features.ChatEntry;
import dev.aetheris.mc189.features.ChatFace;
import dev.aetheris.mc189.features.ChatGlide;
import dev.aetheris.mc189.features.ChatLayout;
import dev.aetheris.mc189.features.ChatTab;
import dev.aetheris.mc189.features.ChatView;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.Servers;
import dev.aetheris.mc189.gui.ChatTools;
import dev.aetheris.mc189.hud.Overlay;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_76333330;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_51094326.class})
public abstract class ChatMixin implements ChatView {
   @Shadow
   private List<C_46155730> f_59243976;
   @Shadow
   private List<C_46155730> f_88224172;
   @Shadow
   private int f_01826520;
   @Unique
   private static final int AETHERIS$FOUND = 500;
   @Unique
   private String aetheris$query = "";
   @Unique
   private int aetheris$matches;
   @Unique
   private ChatTab aetheris$tab = ChatTab.ALL;
   @Unique
   private static final int AETHERIS$FIRST = 100;
   @Unique
   private static final int AETHERIS$PORTION = 200;
   @Unique
   private final ChatLayout<C_46155730, C_46155730> aetheris$layout = new ChatLayout<>(((ChatView)this)::aetheris$linesOf);
   @Unique
   private boolean aetheris$vanilla;
   @Unique
   private ChatEntry aetheris$printing;
   @Unique
   private String aetheris$lastText;
   @Unique
   private C_46155730 aetheris$lastLine;
   @Unique
   private int aetheris$lastDrawn;
   @Unique
   private int aetheris$count;
   @Unique
   private int aetheris$split;
   @Unique
   private int aetheris$id;
   @Unique
   private final ChatGlide aetheris$glide = new ChatGlide();
   @Unique
   private int aetheris$scrolledFrom;
   @Unique
   private boolean aetheris$alongWithLines;
   @Unique
   private float aetheris$shownPart;

   @Shadow
   public abstract void m_43105399(int var1);

   @Shadow
   public abstract void m_72776213();

   @Shadow
   public abstract boolean m_96530659();

   @Shadow
   public abstract float m_22474860();

   @Shadow
   public abstract int m_55446995();

   @Shadow
   public abstract int m_81289727();

   @Shadow
   public abstract void m_27568887();

   @ModifyExpressionValue(
      method = {"setChatLine"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=100"}
      )}
   )
   private int aetheris$history(int vanilla) {
      return Features.CHAT.history(vanilla);
   }

   @WrapOperation(
      method = {"setChatLine"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiUtilRenderComponents;splitText(Lnet/minecraft/util/IChatComponent;ILnet/minecraft/client/gui/FontRenderer;ZZ)Ljava/util/List;"
      )}
   )
   private List<C_95231345> aetheris$split(C_95231345 message, int width, C_23014920 font, boolean a, boolean b, Operation<List<C_95231345>> original) {
      List<C_95231345> lines = this.aetheris$printing != null && !this.aetheris$shows(this.aetheris$printing)
         ? Collections.emptyList()
         : original.call(message, width, font, a, b);
      this.aetheris$split = lines.size();
      return lines;
   }

   @Inject(
      method = {"printChatMessageWithOptionalDeletion"},
      at = {@At("HEAD")}
   )
   private void aetheris$id(C_95231345 message, int id, CallbackInfo ci) {
      this.aetheris$id = id;
   }

   @ModifyArg(
      method = {"printChatMessageWithOptionalDeletion"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiNewChat;setChatLine(Lnet/minecraft/util/IChatComponent;IIZ)V"
      )},
      index = 0
   )
   private C_95231345 aetheris$decorate(C_95231345 message) {
      Chat chat = Features.CHAT;
      String text = message.m_42269114();
      int count = 1;
      if (this.aetheris$id == 0 && chat.stacking() && text.equals(this.aetheris$lastText) && this.aetheris$removeLast()) {
         count = this.aetheris$count + 1;
      }

      this.aetheris$lastText = this.aetheris$id == 0 ? text : null;
      this.aetheris$count = count;
      ChatFace face = chat.face(message);
      C_95231345 shown = chat.decorate(message, count, face);
      this.aetheris$printing = new ChatEntry(message, shown, face, Servers.onHypixel(Minecraft.m_20213497()));
      return shown;
   }

   @Inject(
      method = {"printChatMessageWithOptionalDeletion"},
      at = {@At("TAIL")}
   )
   private void aetheris$printed(C_95231345 message, int id, CallbackInfo ci) {
      ChatEntry entry = this.aetheris$printing;
      this.aetheris$printing = null;
      this.aetheris$lastLine = this.f_59243976.isEmpty() ? null : this.f_59243976.get(0);
      this.aetheris$lastDrawn = this.aetheris$split;
      this.aetheris$layout.added(Features.CHAT.history(100));
      if (entry != null) {
         if (this.aetheris$lastLine != null) {
            ((ChatView.Line)this.aetheris$lastLine).aetheris$entry(entry);
         }

         Chat chat = Features.CHAT;
         if (chat.tabbed()) {
            entry.kind(Chat::online);
         }

         boolean drawn = this.aetheris$split > 0;
         if (drawn && this.aetheris$split <= this.f_88224172.size()) {
            entry.lines(List.copyOf(this.f_88224172.subList(0, this.aetheris$split)), this.aetheris$cutFor());
         }

         if (drawn && this.f_01826520 == 0) {
            chat.arrived(this.aetheris$split);
         }

         if (chat.highlights() && chat.highlightSound.get() && entry.named(Chat.playerName()) == Chat.Named.PLAYER) {
            Minecraft.m_20213497().m_08508000().m_76360080(C_70106630.m_45291123(new C_22168528("random.orb"), 1.0F));
         }

         if (!this.aetheris$query.isEmpty()) {
            this.aetheris$matches += drawn ? 1 : 0;
            ChatTools.found(this.aetheris$matches);
         } else if (!drawn && !chat.hides(entry)) {
            ChatTools.elsewhere(entry.kind(Chat::online));
         }
      }
   }

   @ModifyExpressionValue(
      method = {"setChatLine"},
      at = {@At(
         value = "NEW",
         ordinal = 0,
         target = "(ILnet/minecraft/util/IChatComponent;I)Lnet/minecraft/client/gui/ChatLine;"
      )}
   )
   private C_46155730 aetheris$line(C_46155730 drawn) {
      ((ChatView.Line)drawn).aetheris$entry(this.aetheris$printing);
      return drawn;
   }

   @Unique
   private boolean aetheris$shows(ChatEntry entry) {
      if (!this.aetheris$query.isEmpty()) {
         return entry.searched().contains(this.aetheris$query);
      } else {
         Chat chat = Features.CHAT;
         if (!chat.sorts()) {
            return true;
         } else {
            return chat.hides(entry)
               ? this.aetheris$tab == ChatTab.HIDDEN
               : this.aetheris$tab == ChatTab.ALL || this.aetheris$tab.kind != null && entry.kind(Chat::online) == this.aetheris$tab.kind;
         }
      }
   }

   @Unique
   private static ChatEntry aetheris$entryOf(C_46155730 line) {
      ChatEntry entry = ((ChatView.Line)line).aetheris$entry();
      if (entry == null) {
         entry = new ChatEntry(line.m_15183391(), line.m_15183391(), null, false);
         ((ChatView.Line)line).aetheris$entry(entry);
      }

      return entry;
   }

   @Inject(
      method = {"refreshChat"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$refresh(CallbackInfo ci) {
      if (!this.aetheris$vanilla) {
         this.aetheris$relayout();
         ci.cancel();
      }
   }

   @Override
   public void aetheris$relayout() {
      this.f_88224172.clear();
      this.m_72776213();
      this.aetheris$lastDrawn = 0;
      this.aetheris$matches = 0;
      List<C_46155730> messages;
      if (this.aetheris$query.isEmpty()) {
         messages = new ArrayList<>(this.f_59243976);
      } else {
         messages = new ArrayList<>();

         for (C_46155730 stored : this.f_59243976) {
            if (this.aetheris$shows(aetheris$entryOf(stored)) && ++this.aetheris$matches <= 500) {
               messages.add(stored);
            }
         }
      }

      this.aetheris$layout.start(messages, this.f_88224172, Features.CHAT.history(100));
      this.aetheris$layout.until(100);
   }

   @Unique
   private long aetheris$cutFor() {
      Minecraft mc = Minecraft.m_20213497();
      return (long)Features.CHAT.font() << 52 ^ (long)Features.NICK_HIDER.state() << 32
         | (long)C_45510667.m_44742066(this.m_55446995() / this.m_22474860()) << 2
         | (mc.f_58088711.f_35975266 ? 2 : 0)
         | (mc.f_21497584.m_04045367() ? 1 : 0);
   }

   @Override
   public List<C_46155730> aetheris$linesOf(C_46155730 stored) {
      ChatEntry entry = aetheris$entryOf(stored);
      if (!this.aetheris$shows(entry)) {
         return Collections.emptyList();
      } else {
         long cutFor = this.aetheris$cutFor();
         List<C_46155730> lines = entry.lines(cutFor);
         if (lines == null) {
            List<C_95231345> cut = C_76333330.m_07783905(
               stored.m_15183391(), C_45510667.m_44742066(this.m_55446995() / this.m_22474860()), Minecraft.m_20213497().f_21497584, false, false
            );
            lines = new ArrayList<>(cut.size());

            for (int n = cut.size() - 1; n >= 0; n--) {
               C_46155730 line = new C_46155730(stored.m_65631873(), cut.get(n), stored.m_36995598());
               ((ChatView.Line)line).aetheris$entry(entry);
               lines.add(line);
            }

            entry.lines(lines, cutFor);
         }

         if (stored == this.aetheris$lastLine) {
            this.aetheris$lastDrawn = lines.size();
         }

         return lines;
      }
   }

   @Override
   public void aetheris$layOutMore() {
      this.aetheris$layout.portion(200);
   }

   @Inject(
      method = {"scroll"},
      at = {@At("HEAD")}
   )
   private void aetheris$scrolled(int amount, CallbackInfo ci) {
      this.aetheris$scrolledFrom = this.f_01826520;
      if (amount > 0) {
         this.aetheris$layout.until(this.f_01826520 + amount + this.m_81289727());
      }
   }

   @Inject(
      method = {"scroll"},
      at = {@At("TAIL")}
   )
   private void aetheris$glideOn(int amount, CallbackInfo ci) {
      if (this.f_01826520 != this.aetheris$scrolledFrom && this.aetheris$printing == null && !this.aetheris$alongWithLines && Features.CHAT.moves()) {
         this.aetheris$glide.moved(this.f_01826520 - this.aetheris$scrolledFrom, System.nanoTime());
      }
   }

   @Inject(
      method = {"resetScroll"},
      at = {@At("HEAD")}
   )
   private void aetheris$glideEnds(CallbackInfo ci) {
      this.aetheris$glide.stop();
   }

   @Override
   public float aetheris$gliding() {
      return this.aetheris$glide.at(System.nanoTime());
   }

   @Override
   public void aetheris$holdGlide(float lines) {
      this.aetheris$glide.stop();
      if (lines != 0.0F) {
         this.aetheris$glide.hold(lines);
      }
   }

   @Inject(
      method = {"deleteChatLine"},
      at = {@At("HEAD")}
   )
   private void aetheris$deleted(int id, CallbackInfo ci) {
      this.aetheris$layout.deleted(line -> line.m_36995598() == id);
      if (!this.aetheris$query.isEmpty()) {
         for (C_46155730 stored : this.f_59243976) {
            if (stored.m_36995598() == id) {
               this.aetheris$gone(stored);
               break;
            }
         }
      }
   }

   @Inject(
      method = {"deleteChatLine"},
      at = {@At("TAIL")}
   )
   private void aetheris$closeGap(int id, CallbackInfo ci) {
      this.aetheris$layout.until(this.f_01826520 + this.m_81289727());
   }

   @ModifyExpressionValue(
      method = {"setChatLine"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;remove(I)Ljava/lang/Object;",
         ordinal = 1
      )}
   )
   private Object aetheris$oldest(Object stored) {
      this.aetheris$gone((C_46155730)stored);
      return stored;
   }

   @Unique
   private void aetheris$gone(C_46155730 stored) {
      if (!this.aetheris$query.isEmpty() && this.aetheris$shows(aetheris$entryOf(stored))) {
         ChatTools.found(--this.aetheris$matches);
      }
   }

   @Override
   public int aetheris$waiting() {
      return this.aetheris$layout.waiting();
   }

   @Override
   public void aetheris$layOutAll(boolean vanilla) {
      if (vanilla) {
         this.aetheris$layout.stop();
         this.aetheris$vanilla = true;
         this.m_27568887();
         this.aetheris$vanilla = false;
      }

      this.aetheris$layout.until(Integer.MAX_VALUE);
   }

   @Override
   public int aetheris$filter(String query) {
      this.aetheris$query = query;
      this.aetheris$relayout();
      return this.aetheris$matches;
   }

   @Override
   public void aetheris$show(ChatTab tab) {
      if (tab != this.aetheris$tab) {
         this.aetheris$tab = tab;
         this.aetheris$relayout();
      }
   }

   @Override
   public ChatTab aetheris$tab() {
      return this.aetheris$tab;
   }

   @Override
   public int[] aetheris$counts() {
      return new int[]{this.f_59243976.size(), this.f_88224172.size()};
   }

   @Override
   public ChatEntry aetheris$messageAt(int mouseX, int mouseY) {
      if (!this.m_96530659()) {
         return null;
      } else {
         Minecraft mc = Minecraft.m_20213497();
         mouseX = Overlay.chatMouseX(mc, mouseX);
         mouseY = Overlay.chatMouseY(mc, mouseY);
         int factor = new C_43718703(mc).m_51467571();
         float x = ((float)mouseX / factor - 2.0F) / this.m_22474860();
         float up = ((float)mouseY / factor - 28.0F) / this.m_22474860();
         int row = (int)Math.floor(up / 9.0F);
         return !(x < 0.0F)
               && !(x > this.m_55446995() / this.m_22474860() + 4.0F)
               && row >= 0
               && row < this.m_81289727()
               && row + this.f_01826520 < this.f_88224172.size()
            ? ((ChatView.Line)this.f_88224172.get(row + this.f_01826520)).aetheris$entry()
            : null;
      }
   }

   @Inject(
      method = {"clearChatMessages"},
      at = {@At("TAIL")}
   )
   private void aetheris$cleared(CallbackInfo ci) {
      this.aetheris$lastText = null;
      this.aetheris$lastLine = null;
      this.aetheris$lastDrawn = 0;
      this.aetheris$layout.stop();
      if (!this.aetheris$query.isEmpty()) {
         this.aetheris$matches = 0;
         ChatTools.found(0);
      }
   }

   @Unique
   private boolean aetheris$removeLast() {
      C_46155730 last = this.aetheris$lastLine;
      int drawn = this.aetheris$lastDrawn;
      if (last != null && !this.f_59243976.isEmpty() && this.f_59243976.get(0) == last && this.f_88224172.size() >= drawn) {
         for (int i = 0; i < drawn; i++) {
            C_46155730 line = this.f_88224172.get(i);
            if (line.m_65631873() != last.m_65631873() || line.m_36995598() != 0) {
               return false;
            }
         }

         this.f_59243976.remove(0);
         this.f_88224172.subList(0, drawn).clear();
         this.aetheris$matches -= drawn > 0 ? 1 : 0;
         if (this.f_01826520 > 0) {
            this.aetheris$alongWithLines = true;
            this.m_43105399(-drawn);
            this.aetheris$alongWithLines = false;
         }

         return true;
      } else {
         return false;
      }
   }

   @WrapMethod(
      method = {"drawChat"}
   )
   private void aetheris$glidingChat(int updateCounter, Operation<Void> original) {
      float at = Math.max(0.0F, this.f_01826520 + this.aetheris$glide.at(System.nanoTime()));
      int scrolledTo = this.f_01826520;
      this.f_01826520 = C_45510667.m_44742066(at);
      this.aetheris$shownPart = at - this.f_01826520;

      try {
         original.call(updateCounter);
      } finally {
         this.f_01826520 = scrolledTo;
         this.aetheris$shownPart = 0.0F;
      }
   }

   @ModifyExpressionValue(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiNewChat;getLineCount()I"
      )}
   )
   private int aetheris$shownLines(int lines) {
      return this.aetheris$shownPart > 0.0F ? lines + 1 : lines;
   }

   @ModifyArg(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;translate(FFF)V",
         ordinal = 0
      )},
      index = 1
   )
   private float aetheris$linesDown(float y) {
      return y + this.aetheris$shownPart * 9.0F * this.m_22474860();
   }

   @ModifyArg(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;translate(FFF)V",
         ordinal = 1
      )},
      index = 1
   )
   private float aetheris$barStays(float y) {
      return y - this.aetheris$shownPart * 9.0F;
   }

   @ModifyVariable(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;translate(FFF)V",
         ordinal = 1
      )},
      index = 4
   )
   private int aetheris$barLength(int linesDrawn) {
      return Math.min(linesDrawn, this.m_81289727());
   }

   @Unique
   private int aetheris$faded(int color, int row) {
      float part = this.aetheris$shownPart;
      return part != 0.0F && (row == 0 || row == this.m_81289727())
         ? Math.round((color >>> 24) * (row == 0 ? 1.0F - part : part)) << 24 | color & 16777215
         : color;
   }

   @ModifyArg(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiNewChat;drawRect(IIIII)V",
         ordinal = 0
      )},
      index = 4
   )
   private int aetheris$lineBackground(int left, int top, int right, int bottom, int color) {
      int row = -bottom / 9;
      if (Features.CHAT.highlights()) {
         int index = row + this.f_01826520;
         ChatEntry entry = index >= 0 && index < this.f_88224172.size() ? ((ChatView.Line)this.f_88224172.get(index)).aetheris$entry() : null;
         if (entry != null && entry.named(Chat.playerName()) != Chat.Named.NO) {
            return this.aetheris$faded(Features.CHAT.highlight(color), row);
         }
      }

      return Features.CHAT.background() ? this.aetheris$faded(color, row) : 0;
   }

   @WrapWithCondition(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiNewChat;drawRect(IIIII)V",
         ordinal = 0
      )}
   )
   private boolean aetheris$lineBackgroundShown(int left, int top, int right, int bottom, int color) {
      return color != 0;
   }

   @ModifyArg(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;FFI)I"
      )},
      index = 3
   )
   private int aetheris$textColor(String text, float x, float y, int color) {
      return this.aetheris$faded(color, Math.round(-(y + 8.0F) / 9.0F));
   }

   @WrapWithCondition(
      method = {"drawChat"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;FFI)I"
      )}
   )
   private boolean aetheris$lineText(C_23014920 font, String text, float x, float y, int color) {
      if ((color & -67108864) == 0) {
         return false;
      } else {
         int index = ChatFace.used() ? Math.round(-(y + 8.0F) / 9.0F) + this.f_01826520 : -1;
         if (index >= 0 && index < this.f_88224172.size()) {
            C_46155730 line = this.f_88224172.get(index);
            ChatEntry entry = ((ChatView.Line)line).aetheris$entry();
            if (entry != null && entry.faceIn(line)) {
               entry.face.draw(font, x, y, color >>> 24);
            }
         }

         if (Features.CHAT.shadow()) {
            return true;
         } else {
            font.m_11445413(text, x, y, color, false);
            return false;
         }
      }
   }
}
