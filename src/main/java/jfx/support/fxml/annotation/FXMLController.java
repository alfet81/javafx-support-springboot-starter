package jfx.support.fxml.annotation;

import org.springframework.stereotype.Component;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * The annotation <code>FXMLController</code> is used to mark JavaFX controller classes.
 * Usage of this annotation happens besides registration of such within fxml descriptors.
 */
@Component
@Retention(RetentionPolicy.RUNTIME)
public @interface FXMLController {

}
