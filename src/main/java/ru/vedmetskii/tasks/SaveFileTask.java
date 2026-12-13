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
 * Фоновая задача встраивания текста в BMP-изображение.
 *
 * <p>Задача выполняется в потоке пула JavaFX (daemon), поэтому интерфейс остаётся
 * отзывчивым. Прогресс сообщается через {@link #updateProgress(long, long)} и
 * отображается привязанным {@code ProgressBar}.
 *
 * <h2>Порядок работы</h2>
 *
 * <ol>
 *   <li>Разбор заголовка через {@link BMPFileMetaInf}: получение {@code bfOffBits},
 *       размера файла, проверка формата.</li>
 *   <li>Проверка ёмкости <em>до</em> открытия выходного файла. Если текст не
 *       помещается, выбрасывается {@link SizeException} и на диске не остаётся
 *       частично записанного результата.</li>
 *   <li>Копирование заголовка: первые {@code bfOffBits} байт переносятся без
 *       изменений.</li>
 *   <li>Встраивание: оставшаяся часть потока проходит через
 *       {@link LSB#embed(Stream, String, int)}.</li>
 * </ol>
 *
 * <h2>Один проход по файлу</h2>
 *
 * <p>Заголовок и пиксели читаются из <em>одного</em> {@link InputStream}. Первый
 * проход ограничен {@code limit(bfOffBits)} и вычитывает ровно это число байтов;
 * второй продолжает с текущей позиции. Повторный {@code skip(bfOffBits)} привёл бы
 * к потере середины файла, а второе открытие файла — к лишней работе.
 *
 * <h2>Ёмкость</h2>
 *
 * <p>Проверка использует формулу
 * {@code textBytes * 8 * k + 64 * k + bfOffBits}, то есть учитывает, что один байт
 * текста занимает восемь байтов носителя, а шапка сообщения — 64 бита. Для
 * 24-битного BMP при {@code k = 1} в 1 123 770-байтном файле помещается
 * 140 446 байт текста.
 *
 * <p>Значение, возвращаемое {@link #call()}, — URI выходного файла. Обработчик
 * {@code onSucceeded} в контроллере использует его для отображения результата и
 * запуска построения картинки «плоскости бит».
 */
public class SaveFileTask extends Task<String> {

  /** Выходной файл, в который записывается изображение с текстом. */
  File outputFile = null;

  /** Исходный файл-контейнер. */
  File inputFile = null;

  /** Встраиваемый текст. */
  String inputText = null;

  /** Количество обработанных байт, для прогресса. */
  long workDone = 0L;

  /** Счётчик байтов с момента последнего обновления прогресса. */
  int batch = 0;

  /** Сколько байтов нужно обработать между обновлениями прогресса. */
  long batchSize;

  /** Полный размер файла, то есть максимум шкалы прогресса. */
  long max;

  /**
   * Создаёт задачу встраивания.
   *
   * @param outputFilePath путь к выходному файлу
   * @param inputFilePath  путь к исходному файлу
   * @param inputText      текст, который нужно встроить
   */
  public SaveFileTask(String outputFilePath, String inputFilePath, String inputText) {
    this.outputFile = new File(outputFilePath);
    this.inputFile = new File(inputFilePath);
    this.inputText = inputText;
  }

  /**
   * Выполняет встраивание в фоновом потоке.
   *
   * @return URI выходного файла
   * @throws SizeException если текст не помещается в изображение
   * @throws IOException   если файл не читается или не записывается
   */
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

    if (needSize > max) {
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

  /**
   * Записывает поток байтов в файл и периодически обновляет прогресс.
   *
   * <p>Прогресс обновляется не на каждый байт, а раз в {@code batchSize} байтов:
   * на файле в 1 МБ это около 50 обновлений, чего достаточно для плавной шкалы и
   * при этом не создаёт нагрузки на очередь JavaFX-потока. Последнее значение
   * выставляется вызывающим кодом после завершения цикла.
   *
   * @param input   байты для записи
   * @param oStream поток вывода
   * @throws IOException при ошибке записи
   */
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
