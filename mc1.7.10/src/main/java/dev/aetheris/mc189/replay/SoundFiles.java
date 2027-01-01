package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.features.OwnSounds;
import dev.aetheris.replay.AudioMix;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.Locale;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_34530577;
import paulscode.sound.ICodec;
import paulscode.sound.SoundBuffer;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.codecs.CodecWav;

final class SoundFiles {
   private SoundFiles() {
   }

   static AudioMix.Clip decode(String file) throws MalformedURLException {
      final C_22168528 loc = new C_22168528(file);
      String path = String.format("%s:%s:%s", "mcsounddomain", loc.m_28565097(), loc.m_88974028());
      URL url = new URL(null, path, new URLStreamHandler() {
         @Override
         protected URLConnection openConnection(URL u) {
            return new URLConnection(u) {
               @Override
               public void connect() {
               }

               @Override
               public InputStream getInputStream() throws IOException {
                  URL own = OwnSounds.url(loc);
                  if (own != null) {
                     return own.openStream();
                  } else {
                     C_34530577 r = Minecraft.m_20213497().m_11332062().m_47960211(loc);
                     return r.m_96038928();
                  }
               }
            };
         }
      });
      ICodec codec = (ICodec)(file.toLowerCase(Locale.ROOT).endsWith(".wav") ? new CodecWav() : new CodecJOrbis());

      AudioMix.Clip var22;
      try {
         if (!codec.initialize(url)) {
            return null;
         }

         SoundBuffer buf = codec.readAll();
         if (buf == null || buf.audioData == null) {
            return null;
         }

         AudioFormat f = buf.audioFormat != null ? buf.audioFormat : codec.getAudioFormat();
         int channels = Math.max(1, f.getChannels());
         boolean big = f.isBigEndian();
         byte[] b = buf.audioData;
         if (f.getSampleSizeInBits() != 8) {
            int count = b.length / 2;
            float[] data = new float[count - count % channels];

            for (int i = 0; i < data.length; i++) {
               int lo = b[i * 2] & 255;
               int hi = b[i * 2 + 1];
               short s = big ? (short)(lo << 8 | hi & 0xFF) : (short)(hi << 8 | lo);
               data[i] = s / 32768.0F;
            }

            return new AudioMix.Clip(data, Math.min(2, channels), (int)f.getSampleRate());
         }

         float[] data = new float[b.length - b.length % channels];

         for (int i = 0; i < data.length; i++) {
            data[i] = ((b[i] & 255) - 128) / 128.0F;
         }

         var22 = new AudioMix.Clip(data, Math.min(2, channels), (int)f.getSampleRate());
      } finally {
         codec.cleanup();
      }

      return var22;
   }
}
