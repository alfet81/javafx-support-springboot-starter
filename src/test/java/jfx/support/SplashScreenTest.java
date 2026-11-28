package jfx.support;

import static org.assertj.core.api.Assertions.assertThat;

import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import jfx.support.jfxtest.BaseSpringBootJavaFxTest;
import jfx.support.utils.SplashScreen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class SplashScreenTest extends BaseSpringBootJavaFxTest {

  SplashScreen splashScreen;

  @BeforeEach
  public void beforeEach() {
    splashScreen = new SplashScreen();
  }

  @Test
  @DisplayName("Get parent")
  public void getParentTest() {
    Parent parent = splashScreen.getParent();
    assertThat(parent).isInstanceOf(Pane.class);
  }

  @Test
  @DisplayName("Is visible test")
  public void isVisibleTest() {
    assertThat(splashScreen.visible()).isTrue();
  }

  @Test
  @DisplayName("Get image path")
  public void getImagePathTest() {
    assertThat(splashScreen.getImagePath()).isEqualTo("/splash/javafx.png");
  }
}
