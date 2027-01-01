package dev.aetheris.mc189.features;

import dev.aetheris.mc189.screenshot.ShotChat;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_95231345;

public final class ChatEntry {
   public final C_95231345 sent;
   private final C_95231345 shown;
   public final ChatFace face;
   private final boolean hypixel;
   public final boolean screenshot = ShotChat.saying();
   private ChatSorter.Kind kind;
   private boolean hidden;
   private int hiddenBy = -1;
   private Chat.Named named;
   private String searched;
   private List<C_46155730> lines;
   private long linesFor = -1L;

   public ChatEntry(C_95231345 sent, C_95231345 shown, ChatFace face, boolean hypixel) {
      this.sent = sent;
      this.shown = shown;
      this.face = face;
      this.hypixel = hypixel;
   }

   static String plain(C_95231345 message) {
      return C_49122968.m_43649046(message.m_30058393());
   }

   public String text() {
      String text = plain(this.shown);
      return this.face == null ? text : this.face.without(text);
   }

   public String searched() {
      if (this.searched == null) {
         this.searched = this.text().toLowerCase(Locale.ROOT);
      }

      return this.searched;
   }

   public ChatSorter.Kind kind(Predicate<String> online) {
      if (this.kind == null) {
         String key = this.sent instanceof C_52592795 t ? t.m_75053466() : null;
         this.kind = ChatSorter.kind(plain(this.sent), key, this.hypixel, online);
      }

      return this.kind;
   }

   boolean hidden(Chat chat, String player, Predicate<String> online) {
      if (this.hiddenBy != chat.rules()) {
         this.hidden = this.kind(online) != ChatSorter.Kind.PRIVATE && chat.hides(plain(this.sent), this.hypixel, player);
         this.hiddenBy = chat.rules();
      }

      return this.hidden;
   }

   public Chat.Named named(String player) {
      if (this.named == null) {
         this.named = Chat.named(this.sent.m_30058393(), player);
      }

      return this.named;
   }

   public List<C_46155730> lines(long cutFor) {
      return this.linesFor == cutFor ? this.lines : null;
   }

   public void lines(List<C_46155730> cut, long cutFor) {
      this.lines = cut;
      this.linesFor = cutFor;
      if (this.face != null) {
         this.face.moved();
      }
   }

   public boolean faceIn(C_46155730 line) {
      return this.face != null && this.lines != null && !this.lines.isEmpty() && this.lines.get(this.lines.size() - 1) == line;
   }
}
