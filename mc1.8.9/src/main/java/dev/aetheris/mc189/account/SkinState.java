package dev.aetheris.mc189.account;

public final class SkinState<P> {
   static final long AGAIN_NANOS = 60000000000L;
   private String account;
   private P profile;
   private boolean loading;
   private boolean failed;
   private long failedAt;

   public boolean account(String id) {
      if (id.equals(this.account)) {
         return false;
      } else {
         boolean switched = this.account != null;
         this.account = id;
         this.profile = null;
         this.loading = false;
         this.failed = false;
         return switched;
      }
   }

   public boolean isAccount(String id) {
      return id.equals(this.account);
   }

   public P profile() {
      return this.profile;
   }

   public boolean loading() {
      return this.loading;
   }

   public boolean failed() {
      return this.failed;
   }

   public boolean ask() {
      if (this.profile == null && !this.loading && !this.failed) {
         this.loading = true;
         return true;
      } else {
         return false;
      }
   }

   public boolean answer(String id, P answer, long now) {
      if (!this.isAccount(id)) {
         return false;
      } else {
         this.loading = false;
         this.failed = answer == null;
         this.failedAt = now;
         this.profile = answer;
         return true;
      }
   }

   public boolean changed(String id, P now) {
      if (!this.isAccount(id)) {
         return false;
      } else {
         this.profile = now;
         this.failed = false;
         return true;
      }
   }

   public void retry() {
      this.failed = false;
   }

   public void opened(long now) {
      if (this.failed && now - this.failedAt >= 60000000000L) {
         this.failed = false;
      }
   }
}
