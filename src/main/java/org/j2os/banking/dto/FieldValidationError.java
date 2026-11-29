package org.j2os.banking.dto;

public record FieldValidationError(
        String field,
        String message
) {
}
