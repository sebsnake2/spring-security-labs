package com.example.lab1.batch;

public class InvalidTaskImportRowException extends RuntimeException {

    public InvalidTaskImportRowException(String message) {
        super(message);
    }
}