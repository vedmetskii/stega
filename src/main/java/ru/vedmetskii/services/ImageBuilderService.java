package ru.vedmetskii.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import ru.vedmetskii.tasks.ImageBuilderTask;

/**
 * Сервис построения картинки «плоскости младших бит».
 *
 * <p>Используется дважды в контроллере: для исходного изображения и для
 * результата. Каждый экземпляр хранит собственные пути, поэтому две операции не
 * мешают друг другу.
 *
 * <p>В отличие от {@link SaveFileService}, результат здесь не несёт смысловой
 * нагрузки — это вспомогательная визуализация. Временный файл создаётся рядом с
 * исходным с суффиксом {@code .stega.bmp}.
 *
 * @see ru.vedmetskii.tasks.ImageBuilderTask
 */
public class ImageBuilderService extends Service<String> {
  private static final Logger LOGGER = LogManager.getLogger();

  /** Путь к выходному BMP с картинкой плоскости бит. */
  private StringProperty outputFileUrl = new SimpleStringProperty(this, "outputFileUrl");

  /** Путь к исходному BMP. */
  private StringProperty inputFileUrl = new SimpleStringProperty(this, "inputFileUrl");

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
   * @param value путь для записи картинки плоскости бит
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
   * @param value путь к BMP, из которого строится плоскость бит
   */
  public final void setInputFileUrl(String value) {
    inputFileUrl.set(value);
  }

  /**
   * Создаёт задачу построения по текущим параметрам.
   *
   * <p>Вызывается JavaFX в FX-потоке; параметры копируются в {@code final}
   * локальные переменные.
   *
   * @return новая задача
   */
  @Override
  protected Task<String> createTask() {
    final String _outputFileUrl = getOutputFileUrl();
    final String _inputFileUrl = getInputFileUrl();
    LOGGER.info("Create task for pixel image");
    return new ImageBuilderTask(
        _outputFileUrl,
        _inputFileUrl);
  }
}
