package jfx.support;

import static org.junit.jupiter.api.Assertions.assertThrows;

import javafx.stage.Stage;
import jfx.support.jfxtest.BaseSpringBootJavaFxTest;
import jfx.support.jfxtest.SampleIncorrectView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.testfx.framework.junit5.Start;

public class IncorrectViewTest extends BaseSpringBootJavaFxTest {

  @Autowired
  SampleIncorrectView incorrectView;

  Stage stage;

  @Start
  public void start(Stage stage) throws Exception {
    this.stage = stage;
  }

  @Test
  @DisplayName("View with incorrect location")
  void viewWithIncorrectLocationTest() {
    init(incorrectView);
    assertThrows(IllegalStateException.class, () -> super.start(stage));
  }
}