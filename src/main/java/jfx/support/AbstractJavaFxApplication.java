package jfx.support;

import static javafx.stage.StageStyle.DECORATED;
import static jfx.support.common.Constants.DEFAULT_ERROR_MSG;
import static jfx.support.common.Constants.ICON_IMG_FILES;
import static jfx.support.common.Constants.JAVAFX_APP_ICONS;
import static jfx.support.common.Constants.JAVAFX_STAGE_HEIGHT;
import static jfx.support.common.Constants.JAVAFX_STAGE_RESIZABLE;
import static jfx.support.common.Constants.JAVAFX_STAGE_STYLE;
import static jfx.support.common.Constants.JAVAFX_STAGE_WIDTH;
import static jfx.support.common.Constants.JAVAFX_TITLE;
import static jfx.support.utils.PropertyReaderHelper.getEnvProperty;
import static jfx.support.utils.PropertyReaderHelper.setIfPresent;

import static java.util.concurrent.Executors.newSingleThreadExecutor;

import javafx.application.Application;
import javafx.application.HostServices;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import jfx.support.common.GUIState;
import jfx.support.fxml.AbstractFxmlView;
import jfx.support.fxml.FxmlView;
import jfx.support.utils.SplashScreen;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.awt.SystemTray;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Class for Java FX application.
 */
@Slf4j
public abstract class AbstractJavaFxApplication extends Application {

  private static final List<Image> icons = new ArrayList<>();

  static Class<? extends FxmlView> savedInitialView;

  static SplashScreen splashScreen;

  private static String[] savedArgs = new String[0];

  private static ConfigurableApplicationContext applicationContext;

  private static Consumer<Throwable> errorAction = defaultErrorAction();

  private final List<Image> defaultIcons = new ArrayList<>();

  private final CompletableFuture<Runnable> splashIsShowing = new CompletableFuture<>();

  public static Stage getStage() {
    return GUIState.getStage();
  }

  public static Scene getScene() {
    return GUIState.getScene();
  }

  public static HostServices getAppHostServices() {
    return GUIState.getHostServices();
  }

  public static SystemTray getSystemTray() {
    return GUIState.getSystemTray();
  }

  /**
   * Show view.
   *
   * @param newView the new view
   */
  public static void showInitialView(Class<? extends FxmlView> newView) {
    try {
      var fxmlView = getFxmlView(newView);
      fxmlView.initFirstView();
      applyEnvPropsToView();
      getStage().getIcons().addAll(icons);
      getStage().show();
    } catch (Exception e) {
      log.error("Failed to load application: ", e);
      errorAction.accept(e);
    }
  }

  protected static void setErrorAction(Consumer<Throwable> callback) {
    errorAction = callback;
  }

  /**
   * Default error action that shows a message and closes the app.
   */
  private static Consumer<Throwable> defaultErrorAction() {
    return e -> {
      var alert = new Alert(AlertType.ERROR, DEFAULT_ERROR_MSG);
      alert.showAndWait().ifPresent(response -> Platform.exit());
    };
  }

  /**
   * Apply env props to view.
   */
  private static void applyEnvPropsToView() {
    setIfPresent(getEnvironment(), JAVAFX_TITLE, String.class, getStage()::setTitle);
    setIfPresent(getEnvironment(), JAVAFX_STAGE_WIDTH, Double.class, getStage()::setWidth);
    setIfPresent(getEnvironment(), JAVAFX_STAGE_HEIGHT, Double.class, getStage()::setHeight);
    setIfPresent(getEnvironment(), JAVAFX_STAGE_RESIZABLE, Boolean.class, getStage()::setResizable);
  }

  /**
   * Sets the title. Allows to overwrite values applied during construction at a later time.
   *
   * @param title the new title
   */
  protected static void setTitle(String title) {
    getStage().setTitle(title);
  }

  /**
   * Launch app.
   *
   * @param appClass the app class
   * @param view     the view
   * @param args     the args
   */
  public static void launch(Class<? extends Application> appClass,
      Class<? extends AbstractFxmlView> view, String... args) {
    launch(appClass, view, null, args);
  }

  /**
   * Launch app.
   *
   * @param appClass        the app class
   * @param view            the view
   * @param splashScreenArg the splash screen
   * @param args            the args
   */
  public static void launch(Class<? extends Application> appClass,
      Class<? extends AbstractFxmlView> view, SplashScreen splashScreenArg, String... args) {
    savedInitialView = view;
    savedArgs = args;

    if (splashScreen != null) {
      splashScreen = splashScreenArg;
    } else {
      splashScreen = new SplashScreen();
    }

    if (SystemTray.isSupported()) {
      GUIState.setSystemTray(SystemTray.getSystemTray());
    }

    Application.launch(appClass, args);
  }

  /**
   * Launch application view.
   */
  private static void launchApplicationView(ConfigurableApplicationContext ctx) {
    applicationContext = ctx;
  }

  private static Environment getEnvironment() {
    return applicationContext.getEnvironment();
  }

  private static FxmlView getFxmlView(Class<? extends FxmlView> viewClass) {
    return applicationContext.getBean(viewClass);
  }

  private void loadIcons(ConfigurableApplicationContext appCtx) {
    try {
      var appIcons = getEnvProperty(appCtx.getEnvironment(), JAVAFX_APP_ICONS);
      if (!appIcons.isEmpty()) {
        appIcons.forEach(icon -> getResource(icon)
            .map(URL::toExternalForm)
            .map(Image::new)
            .ifPresent(icons::add));
      } else { // add factory images
        icons.addAll(defaultIcons);
      }
    } catch (Exception e) {
      log.error("Failed to load icons: ", e);
    }
  }

  @Override
  public void init() {
    // Load in JavaFx Thread and reused by Completable Future, but should not be a big deal.
    // Provide an executor instead of using default, otherwise spring application will fail
    // to start via JAR (mvn package)
    var executor = newSingleThreadExecutor();
    defaultIcons.addAll(loadDefaultIcons());
    CompletableFuture.supplyAsync(() -> SpringApplication.run(this.getClass(), savedArgs), executor)
        .whenComplete((ctx, throwable) -> {
          if (throwable != null) {
            log.error("Failed to load spring application context: ", throwable);
            executor.shutdown();
            Platform.runLater(() -> errorAction.accept(throwable));
          } else {
            Platform.runLater(() -> {
              loadIcons(ctx);
              launchApplicationView(ctx);
            });
          }
        }).thenAcceptBothAsync(splashIsShowing, (ctx, closeSplash) -> {
          executor.shutdown();
          Platform.runLater(closeSplash);
        });
  }

  @Override
  public void start(Stage stage) {
    GUIState.setStage(stage);
    GUIState.setHostServices(getHostServices());

    var splashStage = new Stage(StageStyle.TRANSPARENT);

    if (splashScreen.visible()) {
      var splashScene = new Scene(splashScreen.getParent(), Color.TRANSPARENT);
      splashStage.setScene(splashScene);
      splashStage.getIcons().addAll(defaultIcons);
      splashStage.initStyle(StageStyle.TRANSPARENT);
      beforeShowingSplash(splashStage);
      splashStage.show();
    }

    splashIsShowing.complete(() -> {
      showInitialView();
      if (splashScreen.visible()) {
        splashStage.hide();
        splashStage.setScene(null);
      }
    });
  }

  /**
   * Show initial view.
   */
  private void showInitialView() {
    var stageStyle = getStageStyle().orElse(DECORATED);
    getStage().initStyle(stageStyle);
    beforeInitialView(getStage(), applicationContext);
    showInitialView(savedInitialView);
  }

  private Optional<StageStyle> getStageStyle() {
    var stageStyle = getEnvironment().getProperty(JAVAFX_STAGE_STYLE);
    try {
      return Optional.ofNullable(stageStyle).map(String::toUpperCase).map(StageStyle::valueOf);
    } catch (IllegalArgumentException e) {
      log.error("Invalid stage style: {}", stageStyle, e);
      return Optional.empty();
    }
  }

  @Override
  public void stop() throws Exception {
    super.stop();
    if (applicationContext != null) {
      applicationContext.close();
    }
  }

  /**
   * Gets called after full initialization of Spring application context and JavaFX platform right
   * before the initial view is shown. Override this method as a hook to add special code for your
   * app. Especially meant to add AWT code to add a system tray icon and behavior by calling
   * GUIState.getSystemTray() and modifying it accordingly.
   *
   * @param stage can be used to customize the stage before being displayed
   * @param ctx   represents spring ctx where you can loop for beans.
   */
  protected void beforeInitialView(Stage stage, ConfigurableApplicationContext ctx) {
  }

  protected void beforeShowingSplash(Stage splashStage) {
  }

  public Collection<Image> loadDefaultIcons() {
    return Stream.of(ICON_IMG_FILES)
        .map(this::getResource)
        .filter(Optional::isPresent)
        .map(Optional::get)
        .map(URL::toExternalForm)
        .map(Image::new)
        .toList();
  }

  private Optional<URL> getResource(String fileName) {
    var resource = getClass().getResource(fileName);
    if (resource == null) {
      log.warn("Couldn't locate resource for {}", fileName);
    }
    return Optional.ofNullable(resource);
  }
}
