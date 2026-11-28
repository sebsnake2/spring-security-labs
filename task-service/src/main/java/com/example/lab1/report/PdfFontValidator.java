package com.example.lab1.report;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class PdfFontValidator {

    private final Path fontPath;

    public PdfFontValidator(
            @Value("${lab12.pdf.font-path}") String fontPath
    ) {
        this.fontPath = Path.of(fontPath)
                .toAbsolutePath()
                .normalize();
    }

    @PostConstruct
    public void validate() {
        if (!Files.isRegularFile(fontPath)
                || !Files.isReadable(fontPath)) {
            throw new IllegalStateException(
                    "PDF font is missing or unreadable: "
                            + fontPath
            );
        }
    }

    public Path getFontPath() {
        return fontPath;
    }
}