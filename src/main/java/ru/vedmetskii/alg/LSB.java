package ru.vedmetskii.alg;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/**
 * Stega
 */
public class LSB {

  private static final byte[] metaInfo = {
      0x53, // S
      0x54, // T
      0x45, // E
      0x47, // G
  };

  public static Stream<Byte> embed(Stream<Byte> byteStream, String text, int k) {
    byte[] msg = (text).getBytes(StandardCharsets.UTF_8);
    AtomicInteger index = new AtomicInteger();
    Stream<Byte> res = byteStream
        .map(b -> updateByte(msg, index.getAndIncrement(), b, k));
    return res;
  }

  private static byte updateByte(byte[] msg, int ind, byte b, int k) {
    int msgBytesNum = msg.length;
    int i = ind / k;
    if (i >= msgBytesNum * 8 + 64 || ind % k != 0) {
      return b;
    }
    if (i < 64) {
      return getMetaInfo(b, i, msgBytesNum);
    }
    byte secByte = msg[i / 8 - 8];
    return getUpdatedByte(b, i, secByte);
  }

  private static byte getMetaInfo(byte b, int i, int msgBytesNum) {
    if (i < 32) {
      byte secByte = metaInfo[i / 8];
      return getUpdatedByte(b, i, secByte);
    }
    byte x = (byte) (7 - i / 8);
    byte secByte = (byte) ((msgBytesNum >>> (8 * x)) & 0xFF);
    return getUpdatedByte(b, i, secByte);
  }

  private static byte getUpdatedByte(byte b, int i, byte secByte) {
    byte x = (byte) ((secByte & (1 << (7 - i % 8))) == 0 ? 0 : 1);
    return (byte) ((b & 0xFE) | x);
  }
}
