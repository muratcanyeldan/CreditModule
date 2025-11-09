package com.muratcan.yeldan.creditmodule.exception;

public class ParameterNotFoundException extends RuntimeException {
    public ParameterNotFoundException(String name) {
        super("Parameter not found with name: " + name);
    }
}
