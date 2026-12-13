package ru.vedmetskii;

import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX-приложение: создаёт главное окно и загружает интерфейс из FXML.
 *
 * <p>Класс вызывается из {@link Main#main(String[])} через {@link #launch(String...)}.
 * Жизненный цикл стандартный для JavaFX: {@link #start(Stage)} вызывается на
 * JavaFX Application Thread, после чего {@code Stage} становится видимым.
 *
 * <p>Интерфейс описан в ресурсе {@code /views/main.fxml}, контроллер —
 * {@link ru.vedmetskii.controllers.MainController}.
 */
public class App extends Application {
  private static final Logger LOGGER = LogManager.getLogger();

  /**
   * Инициализирует сцену и показывает окно.
   *
   * <p>Любая ошибка загрузки FXML (отсутствующий контроллер, неверный
   * {@code fx:id}, ошибка в разметке) не должна оставлять пользователя перед
   * пустым экраном, поэтому исключение логируется и процесс завершается с кодом 1.
   *
   * @param stage главное окно, предоставленное JavaFX
   */
  @Override
  public void start(Stage stage) {
    try {
      init(stage);
      stage.show();
    } catch (Exception e) {
      LOGGER.error("Application is end with expention.", e);
      System.exit(1);
    }
  }

  /**
   * Загружает FXML, настраивает и присоединяет сцену к окну.
   *
   * @param stage окно, которое нужно заполнить
   * @throws IOException если FXML не найден или не может быть загружен
   */
  private void init(Stage stage) throws IOException {
    Scene scene = FXMLLoader.load(App.class.getResource("/views/main.fxml"));
    stage.setTitle("Stega v0.1.0");
    stage.setHeight(700);
    stage.setWidth(950);
    stage.setResizable(false);
    stage.setScene(scene);
    LOGGER.info("App is initialized");
  }
}
