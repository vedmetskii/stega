package ru.vedmetskii.controllers;

import java.io.File;
import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.net.URISyntaxException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import ru.vedmetskii.services.ImageBuilderService;
import ru.vedmetskii.services.SaveFileService;

/**
 * Контроллер главного окна.
 *
 * <p>Связывает элементы интерфейса из {@code /views/main.fxml} с тремя сервисами:
 *
 * <ul>
 *   <li>{@link #saveFileService} — встраивание текста и запись результата;</li>
 *   <li>{@link #inputImageBuilder} — картинка «плоскости бит» исходного файла;</li>
 *   <li>{@link #outputImageBuilder} — картинка «плоскости бит» результата.</li>
 * </ul>
 *
 * <h2>Поток работы пользователя</h2>
 *
 * <ol>
 *   <li><b>Upload</b> — выбор исходного BMP. Сразу после выбора запускается
 *       построение картинки плоскости бит исходника и загружается обычное
 *       изображение.</li>
 *   <li><b>Ввод текста</b> в поле слева.</li>
 *   <li><b>Save</b> — выбор места сохранения. Запускается встраивание; по
 *       завершении показывается результат и строится картинка плоскости бит
 *       результата.</li>
 * </ol>
 *
 * <h2>Привязки</h2>
 *
 * <p>{@link #initialize()} выполняется один раз после инъекции {@code @FXML}-полей
 * и до показа окна. Здесь выполняется всё, что должно произойти ровно один раз:
 * настройка фильтров диалога, обработчики {@code onSucceeded}/{@code onFailed} и
 * привязки свойств. Перепривязка в обработчике кнопки была бы ошибкой: связанное
 * свойство нельзя {@code set}, а повторный {@code bind} без {@code unbind}
 * выбрасывает исключение.
 *
 * <h2>Потоки</h2>
 *
 * <p>Обработчики кнопок выполняются в JavaFX Application Thread и должны
 * возвращаться быстро. Всё, что читает или пишет файлы, вынесено в
 * {@link javafx.concurrent.Task}-и. Обработчики {@code onSucceeded} и
 * {@code onFailed} также вызываются в FX-потоке, поэтому внутри них можно
 * безопасно менять сцену и показывать диалоги.
 */
public class MainController {
  private final FileChooser fileChooser = new FileChooser();
  private static final Logger LOGGER = LogManager.getLogger();

  /** Последний выбранный исходный файл; {@code null}, пока файл не выбран. */
  private File inputFile = null;

  /** Сервис встраивания текста. */
  private SaveFileService saveFileService = new SaveFileService();

  /** Сервис построения плоскости бит для исходного файла. */
  private ImageBuilderService inputImageBuilder = new ImageBuilderService();

  /** Сервис построения плоскости бит для результата. */
  private ImageBuilderService outputImageBuilder = new ImageBuilderService();

  /** Кнопка выбора исходного файла. */
  @FXML
  private Button openButton;

  /** Кнопка сохранения результата. */
  @FXML
  private Button saveButton;

  /** Поле ввода текста, который будет встроен. */
  @FXML
  private TextArea inputText;

  /** Изображение исходного файла. */
  @FXML
  private ImageView inputImageView;

  /** Картинка плоскости младших бит исходного файла. */
  @FXML
  private ImageView inputImageViewBytes;

  /** Изображение результата. */
  @FXML
  private ImageView outputImageView;

  /** Картинка плоскости младших бит результата. */
  @FXML
  private ImageView outputImageViewBytes;

  /** Надпись «Saved!», появляющаяся после успешной записи. */
  @FXML
  private Label savedLabel;

  /** Шкала прогресса встраивания. */
  @FXML
  private ProgressBar progressBar;

  /**
   * Настраивает интерфейс: фильтры диалога, обработчики сервисов и привязки.
   *
   * <p>Вызывается {@code FXMLLoader} один раз, в FX-потоке, после заполнения
   * полей {@code @FXML}. Все {@code bind} выполняются здесь, чтобы не
   * перепривязывать свойства при каждом клике.
   */
  @FXML
  public void initialize() {
    fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("bmp files", "*.bmp"));

    saveFileService.setOnSucceeded(e -> {
      LOGGER.debug("File updated");
      savedLabel.setVisible(true);
      outputImageView.setImage(new Image(saveFileService.getValue()));
      try {
        String file = new File(new URI(saveFileService.getValue())).toPath().toString();
        outputImageBuilder.setInputFileUrl(file);
        outputImageBuilder.setOutputFileUrl(file + ".stega.bmp");
        outputImageBuilder.restart();
      } catch (URISyntaxException exc) {
        var alert = new Alert(AlertType.ERROR);
        alert.setTitle("Ошибка обработки файла");
        alert.setContentText("Ошибка получения выходного файла для сравнения");
        alert.showAndWait();
      }
    });

    saveFileService.setOnFailed(e -> {
      savedLabel.setVisible(false);
      var exception = saveFileService.getException();
      var alert = new Alert(AlertType.ERROR);
      alert.setTitle("Ошибка обработки файла");
      alert.setContentText(exception.getMessage());
      alert.showAndWait();
    });

    inputImageBuilder.setOnSucceeded(e -> {
      inputImageViewBytes.setImage(new Image(inputImageBuilder.getValue()));
    });

    inputImageBuilder.setOnFailed(e -> {
      var exception = inputImageBuilder.getException();
      var alert = new Alert(AlertType.ERROR);
      alert.setTitle("Ошибка отображения файла наименьших бит");
      alert.setContentText(exception.getMessage());
      alert.showAndWait();
    });

    outputImageBuilder.setOnSucceeded(e -> {
      outputImageViewBytes.setImage(new Image(outputImageBuilder.getValue()));
    });

    outputImageBuilder.setOnFailed(e -> {
      var exception = outputImageBuilder.getException();
      var alert = new Alert(AlertType.ERROR);
      alert.setTitle("Ошибка отображения файла наименьших бит");
      alert.setContentText(exception.getMessage());
      alert.showAndWait();
    });

    progressBar.progressProperty().bind(saveFileService.progressProperty());
    saveButton.disableProperty().bind(saveFileService.runningProperty());
    openButton.disableProperty().bind(saveFileService.runningProperty());
  }

  /**
   * Обработчик кнопки <b>Upload</b>: выбор файла и запуск построения плоскости бит.
   *
   * <p>Если пользователь закрыл диалог, состояние не меняется. После выбора файла
   * запускается фоновое построение картинки плоскости бит ({@code .stega.bmp}
   * рядом с исходником) и сразу загружается обычное изображение.
   *
   * @param event событие нажатия
   */
  @FXML
  private void openButtonClick(ActionEvent event) {
    fileChooser.setTitle("Загрузить изображение");
    inputFile = fileChooser.showOpenDialog(null);

    if (inputFile == null) {
      return;
    }

    inputImageBuilder.setInputFileUrl(inputFile.toPath().toString());
    inputImageBuilder.setOutputFileUrl(inputFile.toPath().toString() + ".stega.bmp");
    inputImageBuilder.restart();

    inputImageView.setImage(new Image(inputFile.toURI().toString()));
  }

  /**
   * Обработчик кнопки <b>Save</b>: выбор места сохранения и запуск встраивания.
   *
   * <p>Проверяет два условия перед запуском: выбран ли исходный файл и выбрано ли
   * место сохранения. В обоих случаях показывается диалог с объяснением — иначе
   * клик выглядел бы как «ничего не произошло».
   *
   * <p>Параметры передаются в сервис <em>до</em> {@code restart()}: задача читает
   * их в момент запуска.
   *
   * @param event событие нажатия
   * @throws IOException не выбрасывается; объявлено для совместимости с FXML
   */
  @FXML
  private void saveButtonClick(ActionEvent event) throws IOException {
    fileChooser.setTitle("Сохранить изображение");
    File outputFile = fileChooser.showSaveDialog(null);

    if (inputFile == null) {
      var alert = new Alert(AlertType.ERROR);
      alert.setTitle("Ошибка обработки файла");
      alert.setContentText("Файл, в который проходит вложение, не добавлен");
      alert.showAndWait();
      return;
    }

    if (outputFile == null) {
      var alert = new Alert(AlertType.ERROR);
      alert.setTitle("Ошибка обработки файла");
      alert.setContentText("Файл для сохранения не добавлен");
      alert.showAndWait();
      return;
    }

    saveFileService.setInputFileUrl(inputFile.toPath().toString());
    saveFileService.setInputText(inputText.getText());
    saveFileService.setOutputFileUrl(outputFile.toPath().toString());

    saveFileService.restart();
  }
}
