package com.pricing.common.exception;

import java.util.Collections;
import java.util.List;

public class ValidationException extends PricingException {

    private final List<String> errors;

    public ValidationException(String message) {
        super(message);
        this.errors = List.of(message);
    }

    public ValidationException(String message, List<String> errors) {
        super(message);
        this.errors = errors != null ? List.copyOf(errors) : Collections.emptyList();
    }

    public List<String> getErrors() {
        return errors;
    }
}
