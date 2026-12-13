package com.pawel.snake3d;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class SaveInputTest {
    @TempDir Path directory;

    @Test
    void oversizedSavesFallBackWithoutParsingAPrefix() throws IOException {
        Path file = directory.resolve("local.txt");
        Files.writeString(file, "91\n" + " ".repeat(SaveInput.MAX_BYTES));
        assertThrows(IOException.class, () -> SaveInput.read(file));
        assertEquals(0, new HighScoreStore(file).load());
        assertTrue(new Leaderboard(file).top().isEmpty());
        Files.writeString(file, "sound=false\n" + " ".repeat(SaveInput.MAX_BYTES));
        assertTrue(new Settings(file).isSoundEnabled());
    }

    @Test
    void handlesTheExactLimitAndRegularSaves() throws IOException {
        Path file = directory.resolve("local.txt");
        Files.writeString(file, "17" + " ".repeat(SaveInput.MAX_BYTES - 2));
        assertEquals(17, new HighScoreStore(file).load());
        assertEquals(17, new Leaderboard(file).best());
        Files.writeString(file, "sound=false\n");
        assertFalse(new Settings(file).isSoundEnabled());
        assertThrows(IOException.class, () -> SaveInput.read(directory));
    }
}
