package ru.vedmetskii;

import java.io.InputStream;
import java.io.OutputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Stega
 */
public class Stega {
  private static final Logger LOGGER = LogManager.getLogger();

  public static void stega(InputStream iStream, OutputStream oStream, String text) {
    LOGGER.debug("Start proceed");
    return;
  }
}
