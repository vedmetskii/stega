package ru.vedmetskii.exceptions;

/**
 * Текст не помещается в выбранное изображение.
 *
 * <p>Проверка выполняется до открытия выходного файла, поэтому при этом исключении
 * на диске не остаётся частично записанного результата.
 *
 * <p>Ёмкость контейнера рассчитывается как
 * {@code ((fileSize - bfOffBits) / k - 64) / 8} байт, где {@code k} — шаг записи.
 * Для 24-битного BMP при {@code k = 1} один байт текста занимает восемь байтов
 * изображения.
 *
 * @see ru.vedmetskii.tasks.SaveFileTask
 */
public class SizeException extends Exception {

  private static final long serialVersionUID = 1L;

  /** Создаёт исключение без сообщения. */
  public SizeException() {
    super();
  }

  /**
   * Создаёт исключение с сообщением, пригодным для показа пользователю.
   *
   * @param message текст ошибки
   */
  public SizeException(String message) {
    super(message);
  }
}
