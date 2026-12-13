package ru.vedmetskii.exceptions;

import java.io.IOException;

/**
 * Файл не является BMP либо использует неподдерживаемый вариант формата.
 *
 * <p>Наследует {@link IOException}, поэтому может быть выброшено из методов,
 * работающих с файлами, без дополнительной обёртки. Сообщение исключения
 * предназначено для показа пользователю в диалоге ошибки.
 *
 * <p>Типичные причины:
 *
 * <ul>
 *   <li>первые два байта не равны {@code 'B' 'M'};</li>
 *   <li>размер заголовка {@code biSize} не равен 12, 40, 108 или 124;</li>
 *   <li>глубина цвета {@code biBitCount} не равна 24 или 32 (8- и 16-битные
 *       изображения содержат палитру либо упакованные каналы, и их младшие биты
 *       нельзя менять без потери цветов).</li>
 * </ul>
 *
 * @see ru.vedmetskii.tasks.BMPFileMetaInf
 */
public class FileNotSupported extends IOException {

  private static final long serialVersionUID = 1L;

  /** Создаёт исключение без сообщения. */
  public FileNotSupported() {
    super();
  }

  /**
   * Создаёт исключение с сообщением, пригодным для показа пользователю.
   *
   * @param message текст ошибки
   */
  public FileNotSupported(String message) {
    super(message);
  }
}
