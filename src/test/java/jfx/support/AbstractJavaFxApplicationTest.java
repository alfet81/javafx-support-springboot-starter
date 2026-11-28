package jfx.support;

import static org.assertj.core.api.Assertions.assertThat;

import javafx.scene.image.Image;
import jfx.support.utils.SplashScreen;
import jfx.support.jfxtest.JavaFxTestApp;
import jfx.support.jfxtest.SampleView;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxToolkit;
import java.util.ArrayList;
import java.util.List;

public class AbstractJavaFxApplicationTest {

  private AbstractJavaFxApplication app;

  @BeforeAll
  public static void beforeClass() {
    System.setProperty("testfx.headless", "true");
  }

  @AfterAll
  public static void afterClass() {
    System.setProperty("testfx.headless", "false");
  }

  @BeforeEach
  public void setup() throws Exception {
    FxToolkit.registerPrimaryStage();
    app = new JavaFxTestApp();
    AbstractJavaFxApplication.savedInitialView = SampleView.class;
    AbstractJavaFxApplication.splashScreen = new SplashScreen();
    FxToolkit.setupApplication(() -> app);
  }

  @Test
  @DisplayName("Load default icons")
  void loadDefaultIcons() {
    List<Image> images = new ArrayList<>(app.loadDefaultIcons());
    assertThat(images).hasSize(5);
  }
}