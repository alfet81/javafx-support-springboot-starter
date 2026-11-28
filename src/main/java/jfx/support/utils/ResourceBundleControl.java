package jfx.support.utils;

import static java.util.Objects.requireNonNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

/**
 * Control that uses a custom {@link Charset} when reading resource bundles, compared to the default
 * charset which is UTF-8.
 */
public final class ResourceBundleControl extends ResourceBundle.Control {

  private final Charset charset;

  public ResourceBundleControl(Charset charset) {
    this.charset = requireNonNull(charset);
  }

  @Override
  public ResourceBundle newBundle(String baseName, Locale locale, String format, ClassLoader loader,
      boolean reload) throws IllegalAccessException, InstantiationException, IOException {

    String bundleName = toBundleName(baseName, locale);
    String resourceName = toResourceName(bundleName, "properties");

    ResourceBundle bundle = null;
    InputStream stream = null;

    if (reload) {
      URL url = loader.getResource(resourceName);
      if (url != null) {
        URLConnection connection = url.openConnection();
        if (connection != null) {
          connection.setUseCaches(false);
          stream = connection.getInputStream();
        }
      }
    } else {
      stream = loader.getResourceAsStream(resourceName);
    }

    if (stream != null) {
      try (var inputStreamReader = new InputStreamReader(stream, charset)) {
        bundle = new PropertyResourceBundle(inputStreamReader);
      }
    }
    return bundle;
  }
}