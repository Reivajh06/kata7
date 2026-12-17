package reivajh06.kata7.exceptions;

public class WriterException extends RuntimeException {

	public WriterException(String message) {
		super(message);
	}

	public WriterException(String message, Throwable cause) {
		super(message, cause);
	}
}
