package jfx.support.utils;

import static jfx.support.utils.PropertyReaderHelper.getEnvProperty;
import static jfx.support.utils.PropertyReaderHelper.getPackageDirectoryPath;
import static jfx.support.utils.PropertyReaderHelper.setIfPresent;
import static org.assertj.core.api.Assertions.assertThat;

import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.env.MockEnvironment;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class PropertyReaderHelperTest {

  private static final MockEnvironment envArrayEntryMock = new MockEnvironment();
  private static final MockEnvironment envSingleEntryMock = new MockEnvironment();

  @BeforeAll
  static void setUp() {
    envSingleEntryMock.setProperty("entry", "value");
    envArrayEntryMock.setProperty("entry[0]", "entry_0");
    envArrayEntryMock.setProperty("entry[1]", "entry_1");
    envArrayEntryMock.setProperty("entry[2]", "entry_2");
  }

  @Test
  @DisplayName("Single value")
  void testSingleValueEnvProperty() {
    List<String> list = getEnvProperty(envSingleEntryMock, "entry");
    assertThat(list).containsOnlyOnce("value");
  }

  @Test
  @DisplayName("Multiple values")
  void testMultipleValuesEnvProperty() {
    List<String> list = getEnvProperty(envArrayEntryMock, "entry");
    assertThat(list).containsExactlyInAnyOrder("entry_0", "entry_1", "entry_2");
  }

  @Test
  @DisplayName("Set if existing key is present ")
  void testIfExistingKeyIsPresent() {
    var testObject = new TestObject();
    setIfPresent(envSingleEntryMock, "entry", String.class, testObject::setStringEntry);
    assertThat(testObject.getStringEntry()).isEqualTo("value");
  }

  @Test
  @DisplayName("Set if existing key is not present ")
  void testIfExistingKeyIsNotPresent() {
    var testObject = new TestObject();
    setIfPresent(envSingleEntryMock, "no_entry", String.class, testObject::setStringEntry);
    assertThat(testObject.getStringEntry()).isNull();
  }

  @Test
  @DisplayName("Determine file path from package name")
  void determineFilePathFromPackageNameTest() {
    String path = getPackageDirectoryPath(getClass());
    assertThat(path).isEqualTo("/jfx/support/utils/");
  }

  @Getter
  @Setter
  static class TestObject {

    private String stringEntry;
    private Long longEntry;
  }
}
