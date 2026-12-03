package dev.valekseev.jct.task03.error;

public class TransferException extends RuntimeException {

    private final TransferError error;

    public TransferException(TransferError error) {
        super(error.name());
        this.error = error;
    }

    public TransferError getError() {
        return error;
    }

}
