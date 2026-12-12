package ru.vedmetskii.exceptions;

import java.io.IOException;

/**
 * FileNotSupported
 */
public class FileNotSupported extends IOException {

  public FileNotSupported() {
    super();
  }

  public FileNotSupported(String message) {
    super(message);
  }
}
