package jfx.support;

import static javafx.stage.Modality.APPLICATION_MODAL;
import static javafx.stage.Modality.NONE;
import static javafx.stage.Modality.WINDOW_MODAL;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;

import javafx.application.Platform;
import javafx.stage.Stage;
import jfx.support.jfxtest.BaseSpringBootJavaFxTest;
import jfx.support.jfxtest.SampleView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

class SampleViewTest extends BaseSpringBootJavaFxTest {

  @Autowired
  private SampleView view;

  private Stage stage;

  @Start
  @Override
  public void start(Stage stage) throws Exception {
    this.stage = stage;
  }

  @AfterEach
  void afterEach() {
    Platform.runLater(() -> view.hide());
  }

  @Test
  @DisplayName("Show view")
  void showViewTest() {
    Platform.runLater(() -> view.showView(APPLICATION_MODAL));
    WaitForAsyncUtils.waitForFxEvents();
    verifyThat(view.getView(), isVisible());
  }

  @Test
  @DisplayName("Show view given stage")
  void showViewGivenStageTest() {
    Platform.runLater(() -> view.showView(stage, NONE));
    WaitForAsyncUtils.waitForFxEvents();
    verifyThat(view.getView(), isVisible());
  }

  @Test
  @DisplayName("Show view and wait")
  void showViewAndWaitTest() {
    Platform.runLater(() -> view.showViewAndWait(WINDOW_MODAL));
    WaitForAsyncUtils.waitForFxEvents();
    verifyThat(view.getView(), isVisible());
  }

  @Test
  @DisplayName("Show view and wait given stage")
  void showViewAndWaitGivenStageTest() {
    Platform.runLater(() -> view.showViewAndWait(stage, APPLICATION_MODAL));
    WaitForAsyncUtils.waitForFxEvents();
    verifyThat(view.getView(), isVisible());
  }
}