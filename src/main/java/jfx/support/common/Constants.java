package jfx.support.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Constants {

  public static final String JAVAFX_STAGE_STYLE = "javafx.stage.style";
  public static final String JAVAFX_TITLE = "javafx.title";
  public static final String JAVAFX_STAGE_WIDTH = "javafx.stage.width";
  public static final String JAVAFX_STAGE_HEIGHT = "javafx.stage.height";
  public static final String JAVAFX_STAGE_RESIZABLE = "javafx.stage.resizable";
  public static final String JAVAFX_APP_ICONS = "javafx.appicons";
  public static final String JAVAFX_CSS = "javafx.css";
  public static final String DEFAULT_ERROR_MSG = """
      Oops! An unrecoverable error occurred.
      Please contact your software vendor.
      The application will stop now.
      """;
  public static final String[] ICON_IMG_FILES = {
      "/icons/gear_16x16.png",
      "/icons/gear_24x24.png",
      "/icons/gear_36x36.png",
      "/icons/gear_42x42.png",
      "/icons/gear_64x64.png"
  };
}
