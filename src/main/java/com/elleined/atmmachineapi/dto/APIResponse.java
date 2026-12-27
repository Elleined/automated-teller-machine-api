package com.elleined.atmmachineapi.dto;

import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Data
public class APIResponse {
    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Manila");

    private final HttpStatus status;
    private final String message;
    private final LocalDateTime timeStamp;

    public APIResponse(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
        this.timeStamp = LocalDateTime.now(DEFAULT_ZONE);
    }
}
