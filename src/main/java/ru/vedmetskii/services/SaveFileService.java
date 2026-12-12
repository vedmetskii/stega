package ru.vedmetskii.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

import ru.vedmetskii.tasks.SaveFileTask;

/**
 * SaveFileService
 */
public class SaveFileService extends Service<String> {
  private static final Logger LOGGER = LogManager.getLogger();
  private StringProperty outputFileUrl = new SimpleStringProperty(this, "outputFileUrl");
  private StringProperty inputFileUrl = new SimpleStringProperty(this, "inputFileUrl");
  private StringProperty inputText = new SimpleStringProperty(this, "inputText");

  public String getInputText() {
    return inputText.get();
  }

  public void setInputText(String value) {
    inputText.set(value);
  }

  public final String getOutputFileUrl() {
    return outputFileUrl.get();
  }

  public final void setOutputFileUrl(String value) {
    outputFileUrl.set(value);
  }

  public final String getInputFileUrl() {
    return inputFileUrl.get();
  }

  public final void setInputFileUrl(String value) {
    inputFileUrl.set(value);
  }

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
