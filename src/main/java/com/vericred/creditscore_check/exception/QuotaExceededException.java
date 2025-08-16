package com.vericred.creditscore_check.exception;

import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class QuotaExceededException extends RuntimeException {

    public QuotaExceededException(String message) {
        super(message);
    }
}
