package ru.vedmetskii.tasks;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.concurrent.Task;
import ru.vedmetskii.alg.Stega;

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
  long batchSize;
  long max;

  public SaveFileTask(String outputFilePath, String inputFilePath, String inputText) {
    this.outputFile = new File(outputFilePath);
    this.inputFile = new File(inputFilePath);
    this.inputText = inputText;
  }

  @Override
  protected String call() throws Exception {
    var fileMetaInf = new BMPFileMetaInf(inputFile.toPath().toString());
    var startFile = fileMetaInf.getStartPixelPos();
    max = fileMetaInf.getFileSize();
    batchSize = Math.max(1, max / 10);

    try (OutputStream oStream = new BufferedOutputStream(new FileOutputStream(outputFile));) {
      Supplier<Stream<Byte>> sByte = () -> {
        try {
          return getFileAsByteStream();
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
      };
      writeBytesToFileFromStream(
          sByte.get()
              .limit(startFile),
          oStream);

      writeBytesToFileFromStream(
          Stega.tmp(
              sByte.get(),
              inputText),
          oStream);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    updateProgress(workDone, max);
    return outputFile.toURI().toString();
  }

  private Stream<Byte> getFileAsByteStream() throws IOException {
    var iStream = new BufferedInputStream(new FileInputStream(inputFile));
    Stream<Byte> sByte = IntStream.generate(() -> {
      try {
        return iStream.read();
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      }
    })
        .takeWhile(b -> b != -1)
        .mapToObj(b -> (byte) b);
    iStream.close();
    return sByte;
  }

  private void writeBytesToFileFromStream(Stream<Byte> input, OutputStream oStream) throws IOException {
    input.forEach(b -> {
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
  }
}
