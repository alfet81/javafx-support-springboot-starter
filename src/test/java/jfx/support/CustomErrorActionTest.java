package jfx.support;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import jfx.support.jfxtest.JavaFxTestApp;
import jfx.support.jfxtest.SampleIncorrectView;
import jfx.support.jfxtest.SampleView;
import jfx.support.utils.SplashScreen;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxToolkit;

interface ErrorAction {

  void action();
}

public class CustomErrorActionTest {

  ErrorAction errorAction;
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
    errorAction = mock(ErrorAction.class);
    FxToolkit.registerPrimaryStage();
    app = new JavaFxTestApp();
    AbstractJavaFxApplication.savedInitialView = SampleView.class;
    AbstractJavaFxApplication.splashScreen = new SplashScreen();
    AbstractJavaFxApplication.setErrorAction(throwable -> errorAction.action());
    FxToolkit.setupApplication(() -> app);
  }

  @Test
  @DisplayName("Custom error action is executed")
  void loadDefaultIcons() {
    AbstractJavaFxApplication.showInitialView(SampleIncorrectView.class);
    verify(errorAction, times(2)).action();
  }
}
