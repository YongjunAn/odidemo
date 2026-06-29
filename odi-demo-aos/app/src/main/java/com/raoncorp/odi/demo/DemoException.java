package com.raoncorp.odi.demo;

public class DemoException extends Exception{

    public DemoException(String message) {
        super(message);
    }

    public DemoException(String message, Throwable cause) {
        super(message, cause);
    }
}

