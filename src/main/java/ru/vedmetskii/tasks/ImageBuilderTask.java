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

/**
 * Фоновая задача построения «плоскости младших бит» для наглядной демонстрации.
 *
 * <p>Результат — обычный BMP того же размера, в котором каждый байт пиксельных
 * данных заменён на {@code 0x00} или {@code 0xFF} в зависимости от значения
 * младшего бита. Такой файл показывает, что изображение выглядит как шум, но после
 * встраивания в нём появляется структура: сигнатура и символы текста.
 *
 * <p>Заголовок копируется без изменений, поэтому результат открывается любым
 * просмотрщиком BMP. Пиксельные байты сохраняют исходное количество, поэтому
 * размер файла и структура строк не меняются.
 *
 * <h2>Ограничение</h2>
 *
 * <p>Преобразование выполняется <em>побайтово</em>, а не попиксельно. В 24-битном
 * BMP каждый пиксель занимает три байта, поэтому в картинке одновременно видны
 * три плоскости — синяя, зелёная и красная. Результат получается цветным
 * (восемь насыщенных цветов), а не чёрно-белым. Для строго чёрно-белой картинки
 * следовало бы брать один канал из трёх.
 *
 * <p>Файлы-результаты имеют суффикс {@code .stega.bmp} и создаются рядом с
 * исходным изображением.
 */
public class ImageBuilderTask extends Task<String> {

  /** Файл, в который записывается картинка плоскости бит. */
  File outputFile = null;

  /** Исходный файл изображения. */
  File inputFile = null;

  /**
   * Создаёт задачу построения картинки.
   *
   * @param outputFilePath путь к выходному BMP
   * @param inputFilePath  путь к исходному BMP
   */
  public ImageBuilderTask(String outputFilePath, String inputFilePath) {
    this.outputFile = new File(outputFilePath);
    this.inputFile = new File(inputFilePath);
  }

  /**
   * Выполняет построение в фоновом потоке.
   *
   * @return URI выходного файла
   * @throws IOException если файл не читается или не записывается
   */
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
