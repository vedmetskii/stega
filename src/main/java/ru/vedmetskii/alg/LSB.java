package ru.vedmetskii.alg;

import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Stega
 */
public class LSB {
  private static final Logger LOGGER = LogManager.getLogger();

  private static final byte[] metaInfo = {
      0x53, // S
      0x54, // T
      0x45, // E
      0x47, // G
  };
  private int c = 0;

  public LSB() {
  }

  public Stream<Byte> hide(Stream<Byte> iStream, String text) {
    byte[] msg = (text).getBytes(StandardCharsets.UTF_8);
    int msgBytesNum = msg.length;
    var res = iStream.map(b -> {
      byte newByte = b;
      if (c >= msgBytesNum * 8 + 64) {
        c++;
        return newByte;
      }
      // Первые 8 байт под информацию об стенографии
      if (c < 64) {
        newByte = getMetaInfo(b, c, msgBytesNum);
        c++;
        return newByte;
      }
      byte secByte = msg[c / 8 - 8];
      newByte = getUpdatedByte(b, c, secByte);
      c++;
      return newByte;
    });
    c = 0;
    return res;
  }

  private static byte getMetaInfo(byte b, int c, int msgBytesNum) {
    if (c < 32) {
      byte ch = metaInfo[c / 8];
      return getUpdatedByte(b, c, ch);
    }
    byte x = (byte) (7 - (c - 32) / 8);
    byte secByte = (byte) ((msgBytesNum >>> (8 * x)) & 0xFF);
    return getUpdatedByte(b, c, secByte);
  }

  private static byte getUpdatedByte(byte b, int c, byte secByte) {
    byte f = (byte) 0xFE;
    byte x = (byte) ((secByte & (1 << (7 - c % 8))) == 0 ? 0 : 1);
    return (byte) ((b & f) | x);
  }
}
