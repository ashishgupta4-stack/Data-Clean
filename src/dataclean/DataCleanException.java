package dataclean;

// Our own exception class. It is thrown when something goes wrong
// while reading, writing or cleaning a dataset.
public class DataCleanException extends Exception {

    public DataCleanException(String message) {
        super(message);   // pass the message to the parent Exception class
    }
}
