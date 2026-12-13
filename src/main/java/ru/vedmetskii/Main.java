package ru.vedmetskii;

/**
 * Точка входа приложения.
 *
 * <p>Класс намеренно не наследует {@code javafx.application.Application}. Лаунчер
 * JVM, встретив в манифесте класс-наследник {@code Application}, пытается запустить
 * его через собственный механизм JavaFX, который требует наличия модуля
 * {@code javafx.graphics} на module path. В fat jar модулей нет, поэтому такой
 * запуск падает с сообщением
 * {@code "JavaFX runtime components are missing"}. Обычный класс с {@code main}
 * обходит эту проверку: лаунчер вызывает {@code main}, а JavaFX стартует из кода.
 *
 * <p>Запуск из командной строки:
 *
 * <pre>{@code
 * java --enable-native-access=ALL-UNNAMED -jar stega-all.jar
 * }</pre>
 *
 * @see App
 */
public class Main {

  /** Закрытый конструктор: класс не предназначен для создания экземпляров. */
  private Main() {
  }

  /**
   * Запускает приложение.
   *
   * @param args аргументы командной строки, передаются в JavaFX
   */
  public static void main(String[] args) {
    App.launch(args);
  }
}
