package com.example.featuretoggle.exception;

public class MissingUserIdException extends RuntimeException {

    public MissingUserIdException(String flagKey) {
        super("A userId is required to evaluate partially rolled out flag: " + flagKey);
    }
}
