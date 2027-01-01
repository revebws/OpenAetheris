package dev.aetheris.mc189.perf.frame;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import paulscode.sound.CommandObject;
import paulscode.sound.FilenameURL;
import paulscode.sound.ICodec;
import paulscode.sound.SoundBuffer;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;

public final class SoundDecode {
   private static final Logger LOGGER = LogManager.getLogger("Sound decode");
   private static final long LIMIT_MS = 30000L;
   private final SoundDecode.Host host;
   private final long limitMs;
   private final Map<String, SoundDecode.Job> jobs = new ConcurrentHashMap<>();
   private volatile SoundDecode.Job waitingFor;
   private volatile boolean closed;

   public SoundDecode(SoundDecode.Host host) {
      this(host, 30000L);
   }

   SoundDecode(SoundDecode.Host host, long limitMs) {
      this.host = host;
      this.limitMs = limitMs;
   }

   public static SoundDecode of(SoundSystem system) {
      return system instanceof SoundDecode.Host ? ((SoundDecode.Host)system).soundDecode() : null;
   }

   public void drain() {
      boolean interrupted = false;

      for (SoundDecode.Job job = this.pass(null); job != null; job = this.pass(job)) {
         interrupted |= this.await(job);
      }

      if (interrupted) {
         Thread.currentThread().interrupt();
      }
   }

   private SoundDecode.Job pass(SoundDecode.Job job) {
      synchronized (SoundSystemConfig.THREAD_SYNC) {
         this.waitingFor = null;
         List<CommandObject> queue = this.host.soundQueue();
         if (!this.closed && queue != null) {
            SoundBuffer sound = job == null ? null : job.take();
            if (sound != null) {
               queue.add(0, load(job.file, sound));
            }

            int[] at = new int[]{0};
            SoundDecode.Job next = this.prepare(queue, at);
            this.run(queue, next == null ? queue.size() : at[0], job != null);
            this.waitingFor = next;
            return next;
         } else {
            return null;
         }
      }
   }

   private SoundDecode.Job prepare(List<CommandObject> queue, int[] at) {
      Set<String> given = null;
      ListIterator<CommandObject> it = queue.listIterator();

      while (it.hasNext()) {
         CommandObject c = it.next();
         String file = wholeFile(c);
         if (file != null && !this.host.soundLoaded(file)) {
            if (given == null) {
               given = new HashSet<>();
            }

            if (given.add(file) && c.Command != 3) {
               SoundBuffer sound = queued(queue, file);
               if (sound == null) {
                  SoundDecode.Job job = this.jobs.get(file);
                  if (job == null) {
                     job = this.start(file, (FilenameURL)c.objectArgs[0]);
                  }

                  if (!job.done()) {
                     at[0] = it.previousIndex();
                     return job;
                  }

                  sound = job.take();
               }

               if (sound != null) {
                  it.previous();
                  it.add(load(file, sound));
                  it.next();
               }
            }
         }
      }

      return null;
   }

   private static String wholeFile(CommandObject c) {
      switch (c.Command) {
         case 3:
            return c.stringArgs[0];
         case 10:
         case 12:
            if (c.boolArgs[1]) {
               return null;
            }
         case 2:
            return c.objectArgs[0] instanceof FilenameURL ? ((FilenameURL)c.objectArgs[0]).getFilename() : null;
         default:
            return null;
      }
   }

   private static SoundBuffer queued(List<CommandObject> queue, String file) {
      for (CommandObject c : queue) {
         if (c.Command == 3 && file.equals(c.stringArgs[0])) {
            return (SoundBuffer)c.objectArgs[0];
         }
      }

      return null;
   }

   private static CommandObject load(String file, SoundBuffer sound) {
      return new CommandObject(3, file, sound);
   }

   private void run(List<CommandObject> queue, int count, boolean inOrder) {
      if (count == queue.size() && !inOrder) {
         this.host.drainSoundQueue();
      } else if (count != 0) {
         List<CommandObject> all = new ArrayList<>(queue);
         queue.clear();

         for (int i = 0; i < count; i++) {
            CommandObject c = all.get(i);
            queue.add(c);
            if (i == count - 1 || inOrder && c.Command == 24) {
               this.host.drainSoundQueue();
            }
         }

         queue.addAll(all.subList(count, all.size()));
      }
   }

   private SoundDecode.Job start(String file, FilenameURL source) {
      SoundDecode.Job job = new SoundDecode.Job(file, null);
      SoundDecode.Job other = this.jobs.putIfAbsent(file, job);
      if (other != null) {
         return other;
      } else {
         try {
            Thread t = new Thread(() -> {
               SoundBuffer sound = null;

               try {
                  sound = decode(file, source);
               } finally {
                  job.finish(sound);
               }
            }, "Sound decode");
            t.setDaemon(true);
            t.setPriority(5);
            t.start();
         } catch (OutOfMemoryError var6) {
            failed(file, var6);
            job.finish(null);
         }

         return job;
      }
   }

   private static SoundBuffer decode(String file, FilenameURL source) {
      ICodec codec = null;

      Object e;
      try {
         codec = SoundSystemConfig.getCodec(file);
         if (codec != null) {
            codec.reverseByteOrder(true);
            return codec.initialize(source.getURL()) ? codec.readAll() : null;
         }

         e = null;
      } catch (Throwable var15) {
         failed(file, var15);
         return null;
      } finally {
         if (codec != null) {
            try {
               codec.cleanup();
            } catch (RuntimeException var14) {
            }
         }
      }

      return (SoundBuffer)e;
   }

   private static void failed(String file, Throwable e) {
      LOGGER.warn("{} is left to the sound library: {}", file, e.toString());
   }

   private boolean await(SoundDecode.Job job) {
      Thread worker = job.worker;
      if (worker != null && worker.getPriority() < 5) {
         worker.setPriority(5);
      }

      long start = System.nanoTime();
      boolean interrupted = false;
      synchronized (job) {
         while (!job.done && !this.closed) {
            long left = this.limitMs - (System.nanoTime() - start) / 1000000L;
            if (left <= 0L) {
               LOGGER.warn("{} is left to the sound library: not decoded after {} ms", job.file, this.limitMs);
               job.finish(null);
               break;
            }

            try {
               job.wait(left);
            } catch (InterruptedException var11) {
               interrupted = true;
            }
         }

         return interrupted;
      }
   }

   public int queued(String source) {
      synchronized (SoundSystemConfig.THREAD_SYNC) {
         List<CommandObject> queue = this.waitingFor == null ? null : this.host.soundQueue();
         int state = 0;
         if (queue != null) {
            for (CommandObject c : queue) {
               int then;
               switch (c.Command) {
                  case 10:
                  case 27:
                  case 33:
                     then = -1;
                     break;
                  case 12:
                  case 24:
                     then = 1;
                     break;
                  default:
                     continue;
               }

               if (source.equals(c.stringArgs[0])) {
                  state = then;
               }
            }
         }

         return state;
      }
   }

   public void close() {
      this.closed = true;
      SoundDecode.Job job = this.waitingFor;
      if (job != null) {
         synchronized (job) {
            job.notifyAll();
         }
      }
   }

   public SoundDecode.Job begin(String file) {
      if (this.closed) {
         return null;
      } else {
         SoundDecode.Job job = new SoundDecode.Job(file, Thread.currentThread());
         return this.jobs.putIfAbsent(file, job) == null ? job : null;
      }
   }

   public void end(SoundDecode.Job job, boolean handed) {
      if (!handed) {
         this.jobs.remove(job.file, job);
      }

      job.finish(null);
      if (handed) {
         job.take();
      }
   }

   public interface Host {
      SoundDecode soundDecode();

      List<CommandObject> soundQueue();

      boolean soundLoaded(String var1);

      void drainSoundQueue();
   }

   public static final class Job {
      private final String file;
      private final Thread worker;
      private SoundBuffer sound;
      private boolean done;

      private Job(String file, Thread worker) {
         this.file = file;
         this.worker = worker;
      }

      public synchronized void finish(SoundBuffer result) {
         if (!this.done) {
            this.done = true;
            this.sound = result != null && result.audioData != null ? result : null;
            this.notifyAll();
         }
      }

      private synchronized boolean done() {
         return this.done;
      }

      private synchronized SoundBuffer take() {
         SoundBuffer s = this.sound;
         this.sound = null;
         return s;
      }
   }
}
