package esprit.user.exception;

public record ErrorResponse(int status, String error, String message) {
}
