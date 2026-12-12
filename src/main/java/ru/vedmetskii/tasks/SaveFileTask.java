package ru.vedmetskii.tasks;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.concurrent.Task;
import ru.vedmetskii.alg.Stega;
import ru.vedmetskii.exceptions.FileNotSupported;

/**
 * SaveFileTask
 */
public class SaveFileTask extends Task<String> {
  private static final Logger LOGGER = LogManager.getLogger();
  File outputFile = null;
  File inputFile = null;
  String inputText = null;
  long workDone = 0L;
  int batch = 0;

  public SaveFileTask(String outputFilePath, String inputFilePath, String inputText) {
    this.outputFile = new File(outputFilePath);
    this.inputFile = new File(inputFilePath);
    this.inputText = inputText;
  }

  private long getStartFile() throws FileNotSupported, FileNotFoundException {
    var fileHeader = new byte[14];
    try (InputStream iStream = new FileInputStream(inputFile)) {
      fileHeader = iStream.readNBytes(14);
    } catch (IOException e) {
      LOGGER.error("InputFile not found");
      throw new FileNotFoundException("Файл " + inputFile.toURI().toString() + " не найден");
    }

    if (fileHeader.length < 14 || fileHeader[0] != 0x42 || fileHeader[1] != 0x4d) {
      LOGGER.warn("File not supported");
      throw new FileNotSupported("Файл не поддерживается, это не bmp изображение");
    }

    long startFile = 0;

    for (int i = 10; i < 14; i++) {
      startFile += (long) (fileHeader[i] & 255) << (8 * (i - 10));
    }

    return startFile;
  }

  @Override
  protected String call() throws Exception {
    var max = inputFile.length();
    var batchSize = Math.max(1, max / 10);

    if (!inputFile.exists()) {
      LOGGER.error("InputFile not found");
      throw new FileNotFoundException("Файл " + inputFile.toURI().toString() + " не найден");
    }

    var startFile = getStartFile();

    try (InputStream iStream = new BufferedInputStream(new FileInputStream(inputFile));
        OutputStream oStream = new BufferedOutputStream(new FileOutputStream(outputFile));) {
      Supplier<Stream<Byte>> sByte = () -> IntStream.generate(() -> {
        try {
          return iStream.read();
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
      })
          .takeWhile(b -> b != -1)
          .mapToObj(b -> (byte) b);

      sByte.get()
          .limit(startFile)
          .forEach(b -> {
            try {
              oStream.write(b);
              workDone++;
              batch++;
              if (batch == batchSize) {
                updateProgress(workDone, max);
                batch = 0;
              }
            } catch (IOException e) {
              throw new UncheckedIOException(e);
            }
          });
      Stega.tmp(
          sByte.get(),
          inputText)
          .forEach(b -> {
            try {
              oStream.write(b);
              workDone++;
              batch++;
              if (batch == batchSize) {
                updateProgress(workDone, max);
                batch = 0;
              }
            } catch (IOException e) {
              throw new UncheckedIOException(e);
            }
          });
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    updateProgress(workDone, max);
    return outputFile.toURI().toString();
  }
}
