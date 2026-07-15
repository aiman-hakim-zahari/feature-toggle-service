package com.example.featuretoggle.exception;

public class DuplicateFlagKeyException extends RuntimeException {

    public DuplicateFlagKeyException(String flagKey) {
        super("Feature flag already exists: " + flagKey);
    }
}
