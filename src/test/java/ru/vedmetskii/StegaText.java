package ru.vedmetskii;

import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * StegaText
 */
public class StegaText {

  private static final Logger LOGGER = LogManager.getLogger();

  @Test
  public void testStegaWork() {
    LOGGER.debug("Test");
    assertEquals(5, 4);
  }

}
