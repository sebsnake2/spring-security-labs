package com.example.lab1.report;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PdfFontValidatorTest {

    @TempDir
    Path tempDir;

    @Test
    void acceptsExistingReadableFontFile()
            throws Exception {

        Path font = tempDir.resolve("font.ttf");

        Files.write(
                font,
                new byte[]{1, 2, 3}
        );

        PdfFontValidator validator =
                new PdfFontValidator(
                        font.toString()
                );

        assertDoesNotThrow(
                validator::validate
        );
    }

    @Test
    void failsWhenFontIsMissing() {
        Path missing =
                tempDir.resolve("missing.ttf");

        PdfFontValidator validator =
                new PdfFontValidator(
                        missing.toString()
                );

        assertThrows(
                IllegalStateException.class,
                validator::validate
        );
    }
}