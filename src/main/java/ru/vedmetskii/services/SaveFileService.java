package ru.vedmetskii.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

import ru.vedmetskii.tasks.SaveFileTask;

/**
 * Сервис встраивания текста в изображение.
 *
 * <p>Хранит параметры операции и создаёт {@link SaveFileTask} при каждом запуске.
 * Параметры читаются в {@link #createTask()}, который JavaFX вызывает в FX-потоке,
 * и копируются в локальные переменные: задача не должна обращаться к свойствам
 * сервиса из фонового потока.
 *
 * <h2>Использование из контроллера</h2>
 *
 * <pre>{@code
 * saveFileService.setInputFileUrl(inputPath);
 * saveFileService.setInputText(textArea.getText());
 * saveFileService.setOutputFileUrl(outputPath);
 * saveFileService.restart();
 * }</pre>
 *
 * <p>Порядок важен: параметры выставляются <em>до</em> {@code restart()}, иначе
 * задача увидит предыдущие значения. Повторный вызов {@code restart()} отменяет
 * текущую задачу и запускает новую.
 *
 * <p>Результат ({@link #getValue()}) — URI записанного файла. Он доступен в
 * обработчике {@code onSucceeded}.
 *
 * @see ru.vedmetskii.tasks.SaveFileTask
 */
public class SaveFileService extends Service<String> {
  private static final Logger LOGGER = LogManager.getLogger();

  /** URI или путь выходного файла. */
  private StringProperty outputFileUrl = new SimpleStringProperty(this, "outputFileUrl");

  /** URI или путь исходного файла. */
  private StringProperty inputFileUrl = new SimpleStringProperty(this, "inputFileUrl");

  /** Встраиваемый текст. */
  private StringProperty inputText = new SimpleStringProperty(this, "inputText");

  /**
   * Возвращает встраиваемый текст.
   *
   * @return текст
   */
  public String getInputText() {
    return inputText.get();
  }

  /**
   * Задаёт встраиваемый текст.
   *
   * @param value текст
   */
  public void setInputText(String value) {
    inputText.set(value);
  }

  /**
   * Возвращает путь выходного файла.
   *
   * @return путь или URI
   */
  public final String getOutputFileUrl() {
    return outputFileUrl.get();
  }

  /**
   * Задаёт путь выходного файла.
   *
   * @param value путь к файлу, в который будет записано изображение
   */
  public final void setOutputFileUrl(String value) {
    outputFileUrl.set(value);
  }

  /**
   * Возвращает путь исходного файла.
   *
   * @return путь или URI
   */
  public final String getInputFileUrl() {
    return inputFileUrl.get();
  }

  /**
   * Задаёт путь исходного файла.
   *
   * @param value путь к BMP-файлу, в который встраивается текст
   */
  public final void setInputFileUrl(String value) {
    inputFileUrl.set(value);
  }

  /**
   * Создаёт задачу встраивания по текущим параметрам.
   *
   * <p>Вызывается JavaFX в FX-потоке. Параметры копируются в {@code final}
   * локальные переменные, чтобы задача не читала JavaFX-свойства из фонового
   * потока.
   *
   * @return новая задача
   */
  @Override
  protected Task<String> createTask() {
    final String _outputFileUrl = getOutputFileUrl();
    final String _inputFileUrl = getInputFileUrl();
    final String _inputText = getInputText();
    LOGGER.info("Create task for image");

    return new SaveFileTask(
        _outputFileUrl,
        _inputFileUrl,
        _inputText);
  }
}
