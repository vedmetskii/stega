package ru.vedmetskii.controllers;

import java.io.File;
import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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
import ru.vedmetskii.services.SaveFileService;

/**
 * MainController
 */
public class MainController {
  private final FileChooser fileChooser = new FileChooser();
  private static final Logger LOGGER = LogManager.getLogger();

  private File inputFile = null;
  private SaveFileService saveFileService = new SaveFileService();

  @FXML
  private Button openButton;

  @FXML
  private Button saveButton;

  @FXML
  private TextArea inputText;

  @FXML
  private ImageView inputImageView;

  @FXML
  private ImageView inputImageViewBytes;

  @FXML
  private ImageView outputImageView;

  @FXML
  private ImageView outputImageViewBytes;

  @FXML
  private Label savedLabel;

  @FXML
  private ProgressBar progressBar;

  @FXML
  public void initialize() {
    fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("bmp files", "*.bmp"));

    saveFileService.setOnSucceeded(e -> {
      LOGGER.debug("File updated");
      savedLabel.setVisible(true);
      outputImageView.setImage(new Image(saveFileService.getValue()));
    });

    saveFileService.setOnFailed(e -> {
      savedLabel.setVisible(false);
      var exception = saveFileService.getException();
      var alert = new Alert(AlertType.ERROR);
      alert.setTitle("Ошибка обработки файла");
      alert.setContentText(exception.getMessage());
      alert.showAndWait();
    });

    progressBar.progressProperty().bind(saveFileService.progressProperty());
    saveButton.disableProperty().bind(saveFileService.runningProperty());
    openButton.disableProperty().bind(saveFileService.runningProperty());
  }

  @FXML
  private void openButtonClick(ActionEvent event) {
    fileChooser.setTitle("Загрузить изображение");
    inputFile = fileChooser.showOpenDialog(null);

    if (inputFile == null) {
      return;
    }

    inputImageView.setImage(new Image(inputFile.toURI().toString()));
  }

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
