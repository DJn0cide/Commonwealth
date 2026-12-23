package com.commonwealth.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** core/ stays free of the game, so its rules can be tested in milliseconds. */
class PlainJavaTest {
    private static final Pattern GAME = Pattern.compile("\\b(net\\.minecraft|net\\.fabricmc|com\\.mojang)\\.");

    @Test
    void coreUsesNoGameClass() throws IOException {
        List<Path> files;
        try (var walk = Files.walk(Path.of("src/main/java"))) { files = walk.filter(p -> p.toString().endsWith(".java")).toList(); }
        assertFalse(files.isEmpty(), "no sources found, the test looks in the wrong place");
        for (Path file : files) assertEquals(List.of(), Files.readAllLines(file).stream().filter(l -> GAME.matcher(l).find()).toList(), file.toString());
    }
}
