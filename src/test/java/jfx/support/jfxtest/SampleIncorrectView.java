package jfx.support.jfxtest;

import jfx.support.fxml.annotation.FXMLView;
import jfx.support.fxml.AbstractFxmlView;

@FXMLView(value = "/i_do_not_exist.fxml", bundle = "testview", css = "style.css")
public class SampleIncorrectView extends AbstractFxmlView {

}
