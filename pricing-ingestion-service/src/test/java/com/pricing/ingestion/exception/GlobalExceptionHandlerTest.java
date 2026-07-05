package com.pricing.ingestion.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldReturnFieldValidationDetailsForMethodArgumentErrors() throws Exception {
        Method method = TestController.class.getMethod("doThing", String.class);
        BindingResult bindingResult = new BeanPropertyBindingResult(new TestPayload(), "testPayload");
        bindingResult.rejectValue("value", "NotBlank", "must not be blank");

        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(
                new org.springframework.core.MethodParameter(method, 0),
                bindingResult
        );

        HttpServletRequest request = new org.springframework.mock.web.MockHttpServletRequest("POST", "/api/v1/test");
        ResponseEntity<?> response = handler.handleMethodArgument(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().toString()).contains("VALIDATION_ERROR");
    }

    private static class TestController {
        public void doThing(String value) {
        }
    }

    private static class TestPayload {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }
}
