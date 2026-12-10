package ru.vedmetskii;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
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
  private long currFileSize = 0;
  private long fileLenght = 0;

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
  private void openButtonClick(ActionEvent event) {
    LOGGER.debug("start getting file");
    fileChooser.setTitle("Загрузить изображение");
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter("bmp files", "*.bmp"),
        new FileChooser.ExtensionFilter("BMP files", "*.BMP"));
    inputFile = fileChooser.showOpenDialog(null);

    if (inputFile == null) {
      return;
    }

    inputImageView.setImage(new Image(inputFile.toURI().toString()));

    LOGGER.debug("file is get");
  }

  @FXML
  private void saveButtonClick(ActionEvent event) throws IOException {
    LOGGER.debug("start getting file");
    fileChooser.setTitle("Сохранить изображение");
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter("bmp files", "*.bmp"),
        new FileChooser.ExtensionFilter("BMP files", "*.BMP"));
    outputFile = fileChooser.showSaveDialog(null);
    if (outputFile == null) {
      return;
    }

    var fileHeader = new byte[14];

    try (InputStream iStream = new FileInputStream(inputFile)) {
      fileHeader = iStream.readNBytes(14);
      iStream.close();
    }

    LOGGER.debug(fileHeader[0]);
    LOGGER.debug(fileHeader[1]);

    if (!((fileHeader[0] == 0x42
        && fileHeader[1] == 0x4d)
        || (fileHeader[0] == 0x4d
            && fileHeader[1] == 0x42))) {
      LOGGER.warn("File not supported");
      return;
    }

    for (int i = 2; i < 6; i++) {
      fileLenght = (fileLenght << 8) + (fileHeader[i] & 255);
    }

    long startFile = 0;

    for (int i = 10; i < 14; i++) {
      startFile = (startFile << 8) + (fileHeader[i] & 255);
    }

    try (InputStream iStream = new BufferedInputStream(new FileInputStream(inputFile));
        OutputStream oStream = new BufferedOutputStream(new FileOutputStream(outputFile));) {
      currFileSize = 0;
      updateProgress();
      Supplier<Stream<Byte>> sByte = () -> IntStream.generate(() -> {
        try {
          return iStream.read();
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
      })
          .takeWhile(b -> b != -1)
          .mapToObj(b -> (byte) b);

      sByte.get()
          .limit(startFile)
          .forEach(b -> {
            try {
              oStream.write(b);
              updateProgress();
              oStream.flush();
            } catch (IOException e) {
              throw new UncheckedIOException(e);
            }
          });
      Stega.tmp(
          sByte.get().skip(startFile),
          inputText.toString())
          .forEach(b -> {
            try {
              oStream.write(b);
              updateProgress();
              oStream.flush();
            } catch (IOException e) {
              throw new UncheckedIOException(e);
            }
          });
      iStream.close();
      oStream.close();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }

    LOGGER.debug("File updated");

    savedLabel.setVisible(true);
    progressBar.setProgress(1F);

    outputImageView.setImage(new Image(outputFile.toURI().toString()));
  }

  private void updateProgress() {
    currFileSize++;
    for (int i = 0; i < 4; i++) {
      if (currFileSize * 4 / fileLenght == i) {
        progressBar.setProgress(i / 4F);
        LOGGER.debug("test");
        return;
      }
    }
  }
}
