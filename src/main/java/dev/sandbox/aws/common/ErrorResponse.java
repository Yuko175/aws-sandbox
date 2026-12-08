package dev.sandbox.aws.common;

public record ErrorResponse(int status, String error, String message) {
}
