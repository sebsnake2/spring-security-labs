package com.example.lab1.report;

public class PdfRenderingException extends RuntimeException {

    public PdfRenderingException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}