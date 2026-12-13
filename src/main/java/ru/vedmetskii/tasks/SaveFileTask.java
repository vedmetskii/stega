package ru.vedmetskii.tasks;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javafx.concurrent.Task;
import ru.vedmetskii.alg.LSB;
import ru.vedmetskii.exceptions.SizeException;

/**
 * SaveFileTask
 */
public class SaveFileTask extends Task<String> {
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
    batchSize = Math.max(1, max / 50);
    int k = fileMetaInf.getColorChanelByteSize();
    long needSize = inputText.getBytes(StandardCharsets.UTF_8).length
        * 8 * k
        + 64 * k
        + startFile;

    if (needSize >= max) {
      throw new SizeException("Файл слишком мал для такого текста");
    }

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
      writeBytesToFileFromStream(
          sByte.get()
              .limit(startFile),
          oStream);

      writeBytesToFileFromStream(
          LSB
              .embed(sByte.get(), inputText, k),
          oStream);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    updateProgress(workDone, max);
    return outputFile.toURI().toString();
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
