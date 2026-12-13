package ru.vedmetskii.tasks;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ru.vedmetskii.exceptions.FileNotSupported;

/**
 * BMPFileMetaInf
 */
public class BMPFileMetaInf {
  private static final Logger LOGGER = LogManager.getLogger();
  private static final int colorChanelByteSize = 1;
  private long startPixelPos;
  private long fileSize;

  public int getColorChanelByteSize() {
    return colorChanelByteSize;
  }

  public long getFileSize() {
    return fileSize;
  }

  public long getStartPixelPos() {
    return startPixelPos;
  }

  public BMPFileMetaInf(String filePath) throws IOException {
    var file = new File(filePath);

    if (!file.exists()) {
      throw new FileNotFoundException("Файл " + filePath + " не найден");
    }

    fileSize = file.length();

    try (InputStream iStream = new FileInputStream(file)) {
      int headerMapSize = (int) parseHeader(iStream.readNBytes(18));
      var biBitCount = getBiBitCount(headerMapSize, iStream.readNBytes(headerMapSize));
      if (biBitCount != 24 && biBitCount != 32) {
        throw new FileNotSupported("Файл не поддерживается, это не bmp изображение");
      }
    } catch (FileNotFoundException e) {
      throw e;
    } catch (FileNotSupported e) {
      throw e;
    }
  }

  private long parseHeader(byte[] fileHeader) throws FileNotSupported {
    if (fileHeader.length < 18 || fileHeader[0] != 0x42 || fileHeader[1] != 0x4d) {
      throw new FileNotSupported("Файл не поддерживается, это не bmp изображение");
    }

    startPixelPos = byteArrayToLong(Arrays.copyOfRange(fileHeader, 10, 14));

    long headerMapSize = byteArrayToLong(fileHeader);

    return headerMapSize;
  }

  private long byteArrayToLong(byte[] input) {
    var res = 0;
    for (int i = 0; i < input.length; i++) {
      res += (long) (input[i] & 255) << (8 * i);
    }
    return res;
  }

  private int getBiBitCount(int headerMapSize, byte[] headerMap) throws FileNotSupported {
    if (headerMap.length < headerMapSize) {
      throw new FileNotSupported("Файл не поддерживается, это не bmp изображение");
    }
    int fId = 0;
    if (headerMapSize == 12) {
      fId = 6;
    } else if (headerMapSize == 40 || headerMapSize == 108 || headerMapSize == 124) {
      fId = 10;
    } else {
      throw new FileNotSupported("Файл не поддерживается, это не bmp изображение");
    }
    return ((headerMap[fId + 1] & 255) << 8) + headerMap[fId];
  }
}
