package dev.interview;

class TransferException extends RuntimeException {

    private final ErrorCode errorCode;

    public TransferException(ErrorCode errorCode) {
        super(errorCode.name());
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
