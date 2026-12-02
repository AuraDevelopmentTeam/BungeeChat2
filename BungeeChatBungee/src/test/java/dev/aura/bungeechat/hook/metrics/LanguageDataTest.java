package dev.aura.bungeechat.hook.metrics;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import dev.aura.bungeechat.BungeeChat;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;

public class LanguageDataTest {
  @Test
  public void verifyBuiltinLanguages() throws IOException, URISyntaxException {
    final String folder = "/assets/" + BungeeChat.ID + "/lang";
    final URI uri = BungeeChat.class.getResource(folder).toURI();
    final List<String> translationFiles;

    // The translations live in the common module: a jar or a directory depending on the build
    if ("jar".equals(uri.getScheme())) {
      try (FileSystem jar = FileSystems.newFileSystem(uri, Collections.emptyMap())) {
        translationFiles = listFileNames(jar.getPath(folder));
      }
    } else {
      translationFiles = listFileNames(Paths.get(uri));
    }

    assertFalse(translationFiles.isEmpty());

    for (String translationFile : translationFiles) {
      final String translationName = translationFile.replace(".lang", "");

      assertTrue("language: " + translationName, LanguageData.isValidLanguage(translationName));
    }
  }

  private static List<String> listFileNames(Path folder) throws IOException {
    try (Stream<Path> files = Files.list(folder)) {
      return files
          .map(Path::getFileName)
          .map(Path::toString)
          .map(name -> name.replace("/", ""))
          .collect(Collectors.toList());
    }
  }

  @Test
  public void randomTranslationsTest() {
    for (String lang :
        new String[] {
          "xx", "xx_XX", "en_XX", "xx_US", "xx_XX_XX", "xx_XX_XX_xx_xx_xx", "gfjdhgkdnhjfgjnj", ""
        }) {
      assertFalse("language: " + lang, LanguageData.isValidLanguage(lang));
    }
  }
}
