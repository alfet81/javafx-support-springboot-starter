package jfx.support.fxml;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Modality;
import javafx.stage.Window;
import java.util.function.Consumer;

public interface FxmlView {
  void initFirstView();
  Parent getView();
  void getView(Consumer<Parent> consumer);
  void hide();
  void showView(Modality modality);
  void showView(Window window, Modality modality);
  void showViewAndWait(Modality modality);
  void showViewAndWait(Window window, Modality modality);
  Node getViewWithoutRootContainer();
  Object getPresenter();
  void getPresenter(Consumer<Object> presenterConsumer);
}
