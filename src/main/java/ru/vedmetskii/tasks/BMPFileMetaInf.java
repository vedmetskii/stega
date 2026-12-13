package ru.vedmetskii.tasks;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import ru.vedmetskii.exceptions.FileNotSupported;

/**
 * BMPFileMetaInf
 */
public class BMPFileMetaInf {
  private long startPixelPos = 0;
  private long fileSize;
  private int colorChanelByteSize = 1;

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

    byte[] fileHeader;
    try (InputStream iStream = new FileInputStream(file)) {
      fileHeader = iStream.readNBytes(14);
    } catch (IOException e) {
      throw new FileNotFoundException("Файл " + file.toURI().toString() + " не найден");
    }

    if (fileHeader.length < 14 || fileHeader[0] != 0x42 || fileHeader[1] != 0x4d) {
      throw new FileNotSupported("Файл не поддерживается, это не bmp изображение");
    }

    for (int i = 10; i < 14; i++) {
      startPixelPos += (long) (fileHeader[i] & 255) << (8 * (i - 10));
    }
  }
}
