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
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javafx.concurrent.Task;

public class ImageBuilderTask extends Task<String> {
  File outputFile = null;
  File inputFile = null;

  public ImageBuilderTask(String outputFilePath, String inputFilePath) {
    this.outputFile = new File(outputFilePath);
    this.inputFile = new File(inputFilePath);
  }

  @Override
  protected String call() throws Exception {
    var fileMetaInf = new BMPFileMetaInf(inputFile.toPath().toString());
    var startFile = fileMetaInf.getStartPixelPos();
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
      // .mapToObj(b -> ((b & 1) != 0) ? (byte) 255 : 0);

      sByte.get().limit(startFile)
          .forEach(b -> {
            try {
              oStream.write(b);
            } catch (IOException e) {
              throw new UncheckedIOException(e);
            }
          });

      sByte.get()
          .map(b -> ((b & 1) != 0) ? (byte) 255 : 0)
          .forEach(b -> {
            try {
              oStream.write(b);
            } catch (IOException e) {
              throw new UncheckedIOException(e);
            }
          });
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return outputFile.toURI().toString();
  }
}
