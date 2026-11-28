package jfx.support.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.core.env.Environment;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * The utility class for property reader helper.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PropertyReaderHelper {

  /**
   * Lookup in {@link Environment} a certain property or a list of properties.
   *
   * @param env          the {@link Environment} context from which to
   * @param propertyName the name of the property to lookup from {@link Environment}.
   * @return the list
   */
  public static List<String> getEnvProperty(Environment env, String propertyName) {
    String singleProperty = env.getProperty(propertyName);
    if (singleProperty != null) {
      return List.of(singleProperty);
    }

    return Stream.iterate(0, i -> i + 1).limit(100)
        .map(num -> propertyName + "[" + num + "]")
        .map(env::getProperty)
        .takeWhile(Objects::nonNull)
        .toList();
  }

  /**
   * Load from {@link Environment} a key with a given type. If such key is present supply it in
   * {@link Consumer}.
   *
   * @param <T>      the generic type
   * @param env      the env
   * @param key      the key
   * @param type     the type
   * @param function the function
   */
  public static <T> void setIfPresent(Environment env, String key, Class<T> type,
      Consumer<T> function) {
    T value = env.getProperty(key, type);
    if (value != null) {
      function.accept(value);
    }
  }

  /**
   * Determine file path from package name creates from class package instance the file path
   * equivalent. The path will be prefixed and suffixed with a slash.
   *
   * @param clazz Class for which to find the package path.
   *
   * @return the path equivalent to a package structure.
   */
  public static String getPackageDirectoryPath(Class<?> clazz) {
    return "/" + clazz.getPackage().getName().replace('.', '/') + "/";
  }
}
