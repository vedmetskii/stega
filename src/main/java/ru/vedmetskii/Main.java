package ru.vedmetskii;

import javafx.application.Application;

/**
 * Точка входа приложения.
 *
 * <p>Класс намеренно не наследует {@link Application}. Лаунчер JVM, встретив в
 * манифесте класс-наследник {@code Application}, пытается запустить его через
 * собственный механизм JavaFX, который требует наличия модуля
 * {@code javafx.graphics} на module path. В fat jar модулей нет, поэтому такой
 * запуск падает с сообщением
 * {@code "JavaFX runtime components are missing"}. Обычный класс с {@code main}
 * обходит эту проверку: лаунчер вызывает {@code main}, а JavaFX стартует из кода.
 *
 * <h2>Почему не {@code App.launch(args)}</h2>
 *
 * <p>Статический метод {@link Application#launch(String...)} определяет класс
 * приложения по <em>вызывающему</em> классу и требует, чтобы тот наследовал
 * {@code Application}. Вызов {@code App.launch(args)} из {@code Main} завершается
 * ошибкой {@code "class ru.vedmetskii.Main is not a subclass of ..."}. Поэтому
 * используется перегрузка {@link Application#launch(Class, String...)}, которая
 * принимает класс приложения явно.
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
    Application.launch(App.class, args);
  }
}
