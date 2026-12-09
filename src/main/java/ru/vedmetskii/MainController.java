package ru.vedmetskii;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

/**
 * MainController
 */
public class MainController {
  private final FileChooser fileChooser = new FileChooser();
  private static final Logger LOGGER = LogManager.getLogger();

  private File inputFile = null;
  private File outputFile = null;

  @FXML
  private Button openButton;

  @FXML
  private Button saveButton;

  @FXML
  private TextArea inputText;

  @FXML
  private ImageView inputImageView;

  @FXML
  private TextArea inputImageBytes;

  @FXML
  private ImageView outputImageView;

  @FXML
  private TextArea outputImageBytes;

  @FXML
  private void openButtonClick(ActionEvent event) {
    LOGGER.debug("start getting file");
    fileChooser.setTitle("Загрузить изображение");
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter("bmp files", "*.bmp"),
        new FileChooser.ExtensionFilter("BMP files", "*.BMP"),
        new FileChooser.ExtensionFilter("dib files", "*.dib"),
        new FileChooser.ExtensionFilter("DIB files", "*.DIB"));
    inputFile = fileChooser.showOpenDialog(null);
    if (inputFile == null) {
      return;
    }

    inputImageView.setImage(new Image(inputFile.toURI().toString()));

    LOGGER.debug("file is get");
  }

  @FXML
  private void saveButtonClick(ActionEvent event) throws FileNotFoundException {
    LOGGER.debug("start getting file");
    fileChooser.setTitle("Загрузить изображение");
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter("bmp files", "*.bmp"),
        new FileChooser.ExtensionFilter("BMP files", "*.BMP"),
        new FileChooser.ExtensionFilter("dib files", "*.dib"),
        new FileChooser.ExtensionFilter("DIB files", "*.DIB"));
    outputFile = fileChooser.showSaveDialog(null);
    if (outputFile == null) {
      return;
    }

    Stega.stega(
        new FileInputStream(inputFile),
        new FileOutputStream(outputFile),
        inputText.toString());

    outputImageView.setImage(new Image(inputFile.toURI().toString()));
  }
}
