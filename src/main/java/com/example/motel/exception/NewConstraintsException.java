package com.example.motel.exception;

import com.example.motel.constant.common.Errors;

public class NewConstraintsException extends Exception {

    public NewConstraintsException(Errors errors) {
        super(errors.getMessage());
    }

    public NewConstraintsException(String message) {
        super(message);
    }
}
