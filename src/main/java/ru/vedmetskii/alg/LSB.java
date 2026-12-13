package ru.vedmetskii.alg;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/**
 * Встраивание текста в младшие биты пиксельных байтов BMP.
 *
 * <p>Класс реализует классический метод LSB (Least Significant Bit): каждый бит
 * сообщения заменяет младший бит очередного байта изображения. Изменение младшего
 * бита меняет значение канала не более чем на 1 из 256, поэтому на глаз результат
 * неотличим от оригинала.
 *
 * <p>Класс не знает ни о файлах, ни о заголовках BMP: на вход подаётся поток
 * <em>пиксельных</em> байтов (то есть начиная с {@code bfOffBits}), а не весь файл.
 * Отделение заголовка выполняет {@link ru.vedmetskii.tasks.BMPFileMetaInf}.
 *
 * <p>Формат сообщения и правила раскладки битов описаны в описании пакета
 * {@link ru.vedmetskii.alg}. Кратко: сигнатура {@code "STEG"}, 32-битная длина
 * big-endian, затем текст в UTF-8; биты передаются от старшего к младшему.
 *
 * <h2>Пример использования</h2>
 *
 * <pre>{@code
 * // carrier — пиксельные байты BMP, начиная с bfOffBits
 * Stream<Byte> result = LSB.embed(carrier, "секретный текст", 1);
 * // result можно записать сразу после заголовка исходного файла
 * }</pre>
 *
 * <h2>Ограничения</h2>
 *
 * <ul>
 *   <li>Метод необратимо портит исходные младшие биты; повторное встраивание
 *       в тот же файл затрёт предыдущее сообщение.</li>
 *   <li>Любое пересохранение изображения (JPEG, изменение размера, кадрирование)
 *       уничтожает сообщение.</li>
 *   <li>Класс не проверяет, что поток достаточно длинный: если данных меньше, чем
 *       нужно для сообщения, лишние биты просто не запишутся. Проверку ёмкости
 *       обязан выполнить вызывающий код.</li>
 * </ul>
 *
 * @see ru.vedmetskii.tasks.SaveFileTask
 */
public class LSB {

  /** Сигнатура встроенного сообщения: ASCII {@code "STEG"}. */
  private static final byte[] metaInfo = {
      0x53, // S
      0x54, // T
      0x45, // E
      0x47, // G
  };

  /** Размер шапки сообщения в битах: 32 бита сигнатуры + 32 бита длины. */
  private static final int HEADER_BITS = 64;

  /**
   * Встраивает текст в поток пиксельных байтов.
   *
   * <p>Метод ленивый: байты преобразуются по мере потребления возвращённого потока.
   * Поток можно потребить только один раз.
   *
   * @param byteStream пиксельные байты BMP, начиная с {@code bfOffBits}
   * @param text       встраиваемый текст; кодируется в UTF-8
   * @param k          шаг записи: бит попадает в каждый {@code k}-й байт носителя;
   *                   должен быть не меньше 1
   * @return поток байтов той же длины, что и входной, с изменёнными младшими битами
   * @throws ArithmeticException если {@code k} равен 0
   */
  public static Stream<Byte> embed(Stream<Byte> byteStream, String text, int k) {
    byte[] msg = text.getBytes(StandardCharsets.UTF_8);
    AtomicInteger index = new AtomicInteger();
    return byteStream
        .map(b -> updateByte(msg, index.getAndIncrement(), b, k));
  }

  /**
   * Возвращает изменённый или неизменённый байт носителя.
   *
   * @param msg         байты сообщения в UTF-8, без шапки
   * @param ind         индекс байта в потоке носителя, начиная с нуля
   * @param b           исходный байт носителя
   * @param k           шаг записи
   * @return байт с записанным в младшую позицию битом сообщения либо исходный байт,
   *         если позиция вне сообщения или не кратна {@code k}
   */
  private static byte updateByte(byte[] msg, int ind, byte b, int k) {
    int msgBytesNum = msg.length;
    int i = ind / k;
    if (i >= msgBytesNum * 8 + HEADER_BITS || ind % k != 0) {
      return b;
    }
    if (i < HEADER_BITS) {
      return getMetaInfo(b, i, msgBytesNum);
    }
    byte secByte = msg[i / 8 - 8];
    return getUpdatedByte(b, i, secByte);
  }

  /**
   * Формирует бит шапки сообщения для указанной позиции.
   *
   * <p>Первые 32 бита — сигнатура {@code "STEG"}. Следующие 32 бита — длина текста
   * в big-endian.
   *
   * @param b           исходный байт носителя
   * @param i           номер бита сообщения, от 0 до 63
   * @param msgBytesNum длина текста в байтах
   * @return байт носителя с записанным битом шапки
   */
  private static byte getMetaInfo(byte b, int i, int msgBytesNum) {
    if (i < 32) {
      byte secByte = metaInfo[i / 8];
      return getUpdatedByte(b, i, secByte);
    }
    byte x = (byte) (7 - i / 8);
    byte secByte = (byte) ((msgBytesNum >>> (8 * x)) & 0xFF);
    return getUpdatedByte(b, i, secByte);
  }

  /**
   * Заменяет младший бит байта носителя на указанный бит сообщения.
   *
   * <p>Старшие семь бит сохраняются неизменными: маска {@code 0xFE} очищает младший
   * бит, после чего в него записывается значение {@code 0} или {@code 1}.
   *
   * @param b       исходный байт носителя
   * @param i       номер бита сообщения
   * @param secByte байт сообщения, из которого берётся бит
   * @return байт носителя с обновлённым младшим битом
   */
  private static byte getUpdatedByte(byte b, int i, byte secByte) {
    int bit = ((secByte & (1 << (7 - i % 8))) == 0) ? 0 : 1;
    return (byte) ((b & 0xFE) | bit);
  }

  /** Закрытый конструктор: класс содержит только статические методы. */
  private LSB() {
  }
}
