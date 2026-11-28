package jfx.support.fxml;

import static jfx.support.common.Constants.JAVAFX_CSS;
import static jfx.support.utils.PropertyReaderHelper.getEnvProperty;
import static jfx.support.utils.PropertyReaderHelper.getPackageDirectoryPath;
import static java.util.ResourceBundle.getBundle;

import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import jfx.support.common.GUIState;
import jfx.support.fxml.annotation.FXMLView;
import jfx.support.utils.ResourceBundleControl;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.env.Environment;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.MissingResourceException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Base class for fxml-based view classes.
 * <p>
 * It is derived from Adam Bien's
 * <a href="http://afterburner.adam-bien.com/">afterburner.fx</a> project.
 * <p>
 * {@link AbstractFxmlView} is a stripped down version of <a href=
 * "https://github.com/AdamBien/afterburner.fx/blob/02f25fdde9629fcce50ea8ace5dec4f802958c8d/src/main/java/com/airhacks/afterburner/views/FXMLView.java"
 * >FXMLView</a> that provides DI for Java FX Controllers via Spring.
 * </p>
 * <p>
 * Supports annotation driven creation of FXML based view beans with {@link FXMLView}
 * </p>
 */
@Slf4j
@ToString(onlyExplicitlyIncluded = true)
public abstract class AbstractFxmlView implements FxmlView, ApplicationContextAware {

  private static final String FXML_VIEW_CLASS_SUFFIX = "view";
  private static final String CSS_EXT = ".css";
  private static final String FXML_EXT = ".fxml";

  private static ApplicationContext applicationContext;

  @ToString.Include
  private final ObjectProperty<Object> presenterProperty = new SimpleObjectProperty<>();

  @Getter
  @ToString.Include
  private final ResourceBundle resourceBundle;

  @ToString.Include
  private final URL resource;

  private final FXMLView annotation;

  @ToString.Include
  private final String fxmlRootPath;

  private FXMLLoader fxmlLoader;

  private Stage stage;

  private Modality currentStageModality;

  private boolean isPrimaryStageView;

  /**
   * Instantiates a new abstract fxml view.
   */
  protected AbstractFxmlView() {
    log.debug("{} construction", getClass().getSimpleName());
    fxmlRootPath = getPackageDirectoryPath(getClass());
    annotation = getFXMLAnnotation();
    resource = getURLResource(annotation);
    resourceBundle = getResourceBundle(getBundleName()).orElse(null);
  }

  private static Environment getEnvironment() {
    return applicationContext.getEnvironment();
  }

  /**
   * Creates the controller for provided class.
   *
   * @param controllerClass Controller class.
   * @return the object
   */
  private static Object getController(Class<?> controllerClass) {
    return applicationContext.getBean(controllerClass);
  }

  /**
   * Strips View suffix from class name.
   *
   * @param className FXML View Class name.
   * @return Class name without View suffix.
   */
  static String stripClassSuffix(String className) {
    int pos = StringUtils.lastIndexOf(className, FXML_VIEW_CLASS_SUFFIX);
    return pos >= 0 ? StringUtils.left(className, pos) : className;
  }

  @Override
  public void setApplicationContext(ApplicationContext appCtx) throws BeansException {
    if (applicationContext != null) {
      return;
    }
    applicationContext = appCtx;
  }

  /**
   * Gets the URL resource. This will be derived from applied annotation value or from naming
   * convention.
   *
   * @param annotation the annotation as defined by inheriting class.
   * @return the URL resource
   */
  private URL getURLResource(FXMLView annotation) {
    String resourcePath;
    if (annotation == null || StringUtils.isEmpty(annotation.value())) {
      resourcePath = getFxmlPath();
    } else {
      resourcePath = annotation.value();
    }
    return getClass().getResource(resourcePath);
  }

  /**
   * Gets the {@link FXMLView} annotation from a subclass.
   *
   * @return the FXMLView annotation
   */
  private FXMLView getFXMLAnnotation() {
    return getClass().getAnnotation(FXMLView.class);
  }


  /**
   * Load synchronously.
   *
   * @param resource the resource
   * @param bundle   the bundle
   * @return the FXML loader
   * @throws IllegalStateException the illegal state exception
   */
  private synchronized FXMLLoader loadSynchronously(URL resource, ResourceBundle bundle)
      throws IllegalStateException {

    var fxmlResourceLoader = new FXMLLoader(resource, bundle);
    fxmlResourceLoader.setControllerFactory(AbstractFxmlView::getController);

    try {
      fxmlResourceLoader.load();
      return fxmlResourceLoader;
    } catch (IOException | IllegalStateException e) {
      throw new IllegalStateException("Cannot load " + getConventionalName(), e);
    }
  }

  /**
   * Ensure fxml loader initialized.
   */
  private void ensureFxmlLoaderInitialized() {
    if (fxmlLoader != null) {
      return;
    }
    fxmlLoader = loadSynchronously(resource, resourceBundle);
    presenterProperty.set(fxmlLoader.getController());
  }

  /**
   * Sets up the first view using the primary {@link Stage}
   */
  @Override
  public void initFirstView() {
    isPrimaryStageView = true;
    stage = GUIState.getStage();
    Scene scene = getScene();
    stage.setScene(scene);
    GUIState.setScene(scene);
  }

  @Override
  public void hide() {
    if (stage != null) {
      stage.hide();
    }
  }

  /**
   * Shows the FxmlView instance being the child stage of the given {@link Window}
   *
   * @param window   The owner of the FxmlView instance
   * @param modality See {@code javafx.stage.Modality}.
   */
  @Override
  public void showView(Window window, Modality modality) {
    if (!isPrimaryStageView && (stage == null || currentStageModality != modality
        || !Objects.equals(stage.getOwner(), window))) {
      stage = createStage(modality);
      stage.initOwner(window);
    }
    stage.show();
  }

  /**
   * Shows the FxmlView instance on a top level {@link Window}
   *
   * @param modality See {@code javafx.stage.Modality}.
   */
  @Override
  public void showView(Modality modality) {
    if (!isPrimaryStageView && (stage == null || currentStageModality != modality)) {
      stage = createStage(modality);
    }
    stage.show();
  }

  /**
   * Shows the FxmlView instance being the child stage of the given {@link Window} and waits to be
   * closed before returning to the caller.
   *
   * @param window   The owner of the FxmlView instance
   * @param modality See {@code javafx.stage.Modality}.
   */
  @Override
  public void showViewAndWait(Window window, Modality modality) {
    if (isPrimaryStageView) {
      showView(modality); // this modality will be ignored anyway
      return;
    }
    if (stage == null || currentStageModality != modality || !Objects.equals(stage.getOwner(),
        window)) {
      stage = createStage(modality);
      stage.initOwner(window);
    }
    stage.showAndWait();
  }

  /**
   * Shows the FxmlView instance on a top level {@link Window} and waits to be closed before
   * returning to the caller.
   *
   * @param modality See {@code javafx.stage.Modality}.
   */
  @Override
  public void showViewAndWait(Modality modality) {
    if (isPrimaryStageView) {
      showView(modality); // this modality will be ignored anyway
      return;
    }
    if (stage == null || currentStageModality != modality) {
      stage = createStage(modality);
    }
    stage.showAndWait();
  }

  private Stage createStage(Modality modality) {
    currentStageModality = modality;

    var currentStage = new Stage();
    currentStage.initModality(modality);
    currentStage.setTitle(getDefaultTitle());
    currentStage.initStyle(getDefaultStyle());
    currentStage.getIcons().addAll(getPrimaryStageIcons());
    currentStage.setScene(getScene());
    return currentStage;
  }

  private Scene getScene() {
    var view = getView();
    var scene = view.getScene();
    return scene != null ? scene : new Scene(view);
  }

  private List<Image> getPrimaryStageIcons() {
    return GUIState.getStage() != null ? GUIState.getStage().getIcons() : Collections.emptyList();
  }

  /**
   * Initializes the view by loading the FXML (if not happened yet) and returns the top Node
   * (parent) specified in the FXML file.
   *
   * @return the root view as determined from {@link FXMLLoader}.
   */
  @Override
  public Parent getView() {
    ensureFxmlLoaderInitialized();
    Parent parent = fxmlLoader.getRoot();
    addCss(parent);
    return parent;
  }

  /**
   * Initializes the view synchronously and invokes the consumer with the created parent Node within
   * the FX UI thread.
   *
   * @param consumer - an object interested in received the {@link Parent} as callback
   */
  @Override
  public void getView(Consumer<Parent> consumer) {
    CompletableFuture.supplyAsync(this::getView, Platform::runLater).thenAccept(consumer);
  }

  /**
   * Scene Builder creates for each FXML document a root container. This method omits the root
   * container (e.g. {@link AnchorPane}) and gives you the access to its first child.
   *
   * @return the first child of the {@link AnchorPane} or null if there are no children available
   * from this view.
   */
  @Override
  public Node getViewWithoutRootContainer() {
    ObservableList<Node> children = getView().getChildrenUnmodifiable();
    return !children.isEmpty() ? children.listIterator().next() : null;
  }

  private Optional<String> getResourceUrl(String resFilePath) {
    return getResource(resFilePath).map(URL::toExternalForm);
  }

  private Optional<URL> getResource(String resFilePath) {
    return Optional.ofNullable(getClass().getResource(resFilePath));
  }

  /**
   * Adds the CSS if available.
   *
   * @param parent the parent
   */
  private void addCss(Parent parent) {
    Stream.concat(getCssFromGlobalEnvironment().stream(), getCssFromAnnotation().stream())
        .forEach(css -> parent.getStylesheets().add(css));
    getDefaultCss().ifPresent(css -> parent.getStylesheets().add(css));
  }

  private List<String> getCssFromGlobalEnvironment() {
    // Read global css when available:
    return getEnvProperty(getEnvironment(), JAVAFX_CSS).stream()
        .map(this::getResourceUrl)
        .filter(Optional::isPresent)
        .map(Optional::get)
        .toList();
  }

  /**
   * Returns the CSS from annotation.
   */
  private List<String> getCssFromAnnotation() {
    if (annotation == null) {
      return Collections.emptyList();
    }
    List<String> result = new ArrayList<>();
    for (String cssFile : annotation.css()) {
      getResourceUrl(cssFile).ifPresentOrElse(urlToCss -> {
        result.add(urlToCss);
        log.debug("CSS file '{}' was successfully located", cssFile);
      }, () -> log.warn("Referenced '{}' CSS file could not be located", cssFile));
    }
    return result;
  }

  private Optional<String> getDefaultCss() {
    return getResourceUrl(getDefaultCssPath());
  }

  /*
   * Gets the default title for to be shown in a (un)modal window.
   */
  protected String getDefaultTitle() {
    return annotation.title();
  }

  /*
   * Gets the default style for a (un)modal window.
   */
  protected StageStyle getDefaultStyle() {
    String style = annotation.stageStyle();
    return StageStyle.valueOf(style.toUpperCase());
  }

  /**
   * Gets path to default style sheet name residing in the CSS file alongside with FXML file.
   *
   * @return Style sheet name path.
   */
  private String getDefaultCssPath() {
    return fxmlRootPath + getConventionalName(CSS_EXT);
  }

  /**
   * In case the view was not initialized yet, the conventional fxml (airhacks.fxml for the
   * AirhacksView and AirhacksPresenter) are loaded and the specified presenter / controller is
   * going to be constructed and returned.
   *
   * @return the corresponding controller / presenter (usually for a AirhacksView the
   * AirhacksPresenter)
   */
  public Object getPresenter() {
    ensureFxmlLoaderInitialized();
    return presenterProperty.get();
  }

  /**
   * Does not initialize the view. Only registers the Consumer and waits until the view is going to
   * be created / the method FXMLView#getView or FXMLView#getViewAsync invoked.
   *
   * @param presenterConsumer listener for the presenter construction
   */
  public void getPresenter(Consumer<Object> presenterConsumer) {
    presenterProperty.addListener(
        (ObservableValue<? extends Object> o, final Object oldValue, final Object newValue) ->
            presenterConsumer.accept(newValue));
  }

  /**
   * Gets the conventional name.
   *
   * @param fileExtension the file extension to append
   * @return the conventional name with stripped ending
   */
  private String getConventionalName(String fileExtension) {
    return getConventionalName() + fileExtension;
  }

  /**
   * Gets the conventional name.
   *
   * @return the name of the view without the "View" prefix in lowerCase. Example: For AirhacksView
   * just airhacks is going to be returned.
   */
  private String getConventionalName() {
    return stripClassSuffix(getClass().getSimpleName().toLowerCase());
  }

  /**
   * Gets the bundle name.
   *
   * @return the bundle name
   */
  private String getBundleName() {
    String bundleName = annotation.bundle();

    if (StringUtils.isEmpty(bundleName)) {
      bundleName = getClass().getPackage().getName() + "." + getConventionalName();
      log.debug("Bundle: {} based on conventional name.", bundleName);
      return bundleName;
    }

    log.debug("Annotated bundle: {}", bundleName);
    return bundleName;
  }

  /**
   * Gets the fxml file path.
   *
   * @return the relative path to the fxml file derived from the FXML view. e.g. The name for the
   * AirhacksView is going to be
   * <PATH>/airhacks.fxml.
   */

  protected final String getFxmlPath() {
    String fxmlPath = fxmlRootPath + getConventionalName(FXML_EXT);
    log.debug("Determined fxmlPath: {}", fxmlPath);
    return fxmlPath;
  }

  /**
   * Returns a resource bundle if available
   *
   * @param name the name of the resource bundle.
   * @return the resource bundle
   */
  private Optional<ResourceBundle> getResourceBundle(String name) {
    try {
      log.debug("Resource bundle name: {}", name);
      var resourceBundleControl = new ResourceBundleControl(getResourceBundleCharset());
      var bundle = getBundle(name, resourceBundleControl);
      return Optional.of(bundle);
    } catch (MissingResourceException ex) {
      log.debug("No resource bundle '{}' could be determined. Error: {}", name, ex.getMessage());
      return Optional.empty();
    }
  }

  /**
   * Returns the charset to use when reading resource bundles as specified in the annotation.
   *
   * @return the charset
   */
  private Charset getResourceBundleCharset() {
    return Charset.forName(annotation.encoding());
  }
}
