package dev.aetheris.mc189.features;

public enum ChatTab {
   ALL("All", null),
   PLAYERS("Players", ChatSorter.Kind.PLAYERS),
   PARTY("Party", ChatSorter.Kind.PARTY),
   GUILD("Guild", ChatSorter.Kind.GUILD),
   PRIVATE("Private", ChatSorter.Kind.PRIVATE),
   HIDDEN("Hidden", null);

   public final String label;
   public final ChatSorter.Kind kind;

   private ChatTab(String label, ChatSorter.Kind kind) {
      this.label = label;
      this.kind = kind;
   }
}
