package reivajh06.kata7.exceptions;

public class SeismSourceException extends RuntimeException {

	public SeismSourceException(String message) {
		super(message);
	}

	public SeismSourceException(String message, Throwable cause) {
		super(message, cause);
	}
}

