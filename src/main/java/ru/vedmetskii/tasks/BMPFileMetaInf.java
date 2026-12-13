package ru.vedmetskii.tasks;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ru.vedmetskii.exceptions.FileNotSupported;

/**
 * Метаданные BMP-файла, необходимые для встраивания текста.
 *
 * <p>Класс читает ровно те поля заголовка, которые влияют на работу алгоритма, и
 * отвергает файлы, для которых метод LSB неприменим.
 *
 * <h2>Разбираемая структура файла</h2>
 *
 * <pre>
 * смещение  размер  поле
 *    0..1      2    сигнатура "BM"
 *    2..5      4    bfSize          (не используется)
 *   10..13     4    bfOffBits       -> startPixelPos
 *   14..17     4    biSize          -> размер блока сведений о изображении
 *   18..       -    блок сведений (BITMAPCOREHEADER / INFO / V4 / V5)
 * </pre>
 *
 * <p>Поле {@code biBitCount} находится внутри блока сведений: для 12-байтного
 * {@code BITMAPCOREHEADER} — по смещению 6 от начала блока, для 40/108/124-байтных
 * вариантов — по смещению 10. Отсюда массив {@code fId} в
 * {@link #getBiBitCount(int, byte[])}.
 *
 * <h2>Проверки</h2>
 *
 * <ul>
 *   <li>файл существует и читается;</li>
 *   <li>длина не меньше 18 байт (14 файлового заголовка + 4 поля {@code biSize});</li>
 *   <li>первые два байта — {@code "BM"};</li>
 *   <li>размер блока сведений — 12, 40, 108 или 124;</li>
 *   <li>глубина цвета — 24 или 32 бита.</li>
 * </ul>
 *
 * <p>Изображения с палитрой (1, 4, 8 бит) и упакованными каналами (16 бит) не
 * поддерживаются: изменение младшего бита индекса палитры меняет цвет пикселя на
 * соседний по таблице, что визуально заметно и необратимо.
 *
 * @see ru.vedmetskii.alg.LSB
 */
public class BMPFileMetaInf {
  private static final Logger LOGGER = LogManager.getLogger();

  /**
   * Количество младших бит, используемых в каждом байте канала.
   *
   * <p>Значение 1 означает, что правится только младший бит, а остальные семь
   * остаются нетронутыми. Это же число используется как шаг {@code k} в
   * {@link ru.vedmetskii.alg.LSB#embed}.
   */
  private static final int colorChanelByteSize = 1;

  /** Смещение первого байта пиксельных данных, то есть {@code bfOffBits}. */
  private long startPixelPos;

  /** Размер файла в байтах. */
  private long fileSize;

  /**
   * Возвращает шаг встраивания (число используемых младших бит на байт канала).
   *
   * @return всегда 1 при поддерживаемой глубине цвета
   */
  public int getColorChanelByteSize() {
    return colorChanelByteSize;
  }

  /**
   * Возвращает размер файла в байтах.
   *
   * @return размер файла
   */
  public long getFileSize() {
    return fileSize;
  }

  /**
   * Возвращает смещение первого байта пиксельных данных.
   *
   * <p>Именно с этой позиции поток файла передаётся в
   * {@link ru.vedmetskii.alg.LSB#embed}: байты заголовка и палитры не изменяются.
   *
   * @return значение {@code bfOffBits}
   */
  public long getStartPixelPos() {
    return startPixelPos;
  }

  /**
   * Читает и проверяет заголовок BMP-файла.
   *
   * @param filePath путь к файлу изображения
   * @throws FileNotFoundException если файл не существует
   * @throws FileNotSupported      если файл не является поддерживаемым BMP
   * @throws IOException           при ошибке чтения файла
   */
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

  /**
   * Проверяет сигнатуру, извлекает {@code bfOffBits} и размер блока сведений.
   *
   * <p>На вход подаются первые 18 байт файла: 14 байт {@code BITMAPFILEHEADER} и
   * 4 байта {@code biSize}. Все многобайтные поля BMP хранятся в порядке
   * little-endian, поэтому используются срезы вида {@code [10, 14)}.
   *
   * @param fileHeader первые 18 байт файла
   * @return размер блока сведений о изображении ({@code biSize})
   * @throws FileNotSupported если заголовок короче 18 байт или сигнатура не {@code "BM"}
   */
  private long parseHeader(byte[] fileHeader) throws FileNotSupported {
    if (fileHeader.length < 18 || fileHeader[0] != 0x42 || fileHeader[1] != 0x4d) {
      throw new FileNotSupported("Файл не поддерживается, это не bmp изображение");
    }

    startPixelPos = byteArrayToLong(Arrays.copyOfRange(fileHeader, 10, 14));

    return byteArrayToLong(Arrays.copyOfRange(fileHeader, 14, 18));
  }

  /**
   * Собирает целое число из байтов в порядке little-endian.
   *
   * <p>Порядок little-endian означает, что младший байт идёт первым, поэтому
   * байт с индексом {@code i} вносит вклад {@code value << (8 * i)}.
   *
   * <p>Маска {@code & 255} обязательна: {@code byte} в Java знаковый, и без маски
   * байт {@code 0x8A} был бы прочитан как {@code -118}, что испортило бы результат.
   *
   * @param input байты числа, от младшего к старшему
   * @return собранное беззнаковое значение
   */
  private long byteArrayToLong(byte[] input) {
    var res = 0;
    for (int i = 0; i < input.length; i++) {
      res += (long) (input[i] & 255) << (8 * i);
    }
    return res;
  }

  /**
   * Извлекает глубину цвета {@code biBitCount} из блока сведений.
   *
   * <p>Позиция поля зависит от версии заголовка:
   *
   * <pre>
   * biSize = 12   BITMAPCOREHEADER           biBitCount по смещению 6 (2 байта)
   * biSize = 40   BITMAPINFOHEADER           biBitCount по смещению 10 (2 байта)
   * biSize = 108  BITMAPV4HEADER             biBitCount по смещению 10 (2 байта)
   * biSize = 124  BITMAPV5HEADER             biBitCount по смещению 10 (2 байта)
   * </pre>
   *
   * <p>V4 и V5 начинаются с тех же 40 байт, что и {@code BITMAPINFOHEADER}, поэтому
   * смещение 10 подходит для всех трёх расширенных вариантов.
   *
   * @param headerMapSize заявленный размер блока сведений
   * @param headerMap     прочитанные байты блока сведений
   * @return глубина цвета в битах на пиксель
   * @throws FileNotSupported если блок короче заявленного размера или версия
   *                          заголовка не поддерживается
   */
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
    return ((headerMap[fId + 1] & 255) << 8) + (headerMap[fId] & 255);
  }
}
