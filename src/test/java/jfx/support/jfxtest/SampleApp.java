package jfx.support.jfxtest;

import javafx.stage.Stage;
import jfx.support.AbstractJavaFxApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class SampleApp extends AbstractJavaFxApplication {

  public static void main(String... args) {
    launch(SampleApp.class, SampleView.class, null, args);
  }

  @Override
  public void beforeInitialView(Stage stage, ConfigurableApplicationContext ctx) {
    stage.setTitle("Sample app");
  }

  @Override
  public void beforeShowingSplash(Stage splashStage) {
    splashStage.setTitle("Sample splash");
  }
}