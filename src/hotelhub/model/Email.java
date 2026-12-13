package hotelhub.model;

import hotelhub.exception.InvalidEmailException;

public final class Email {

    private final String value;

    public Email(String value) {
        if (value == null || !isValid(value)) {
            throw new InvalidEmailException("Invalid email: " + value);
        }
        this.value = value;
    }

    private boolean isValid(String text) {
        int at = text.indexOf("@");
        int dot = text.lastIndexOf(".");
        // must have text before @, and a dot after the @ with text after it
        return at > 0 && dot > at + 1 && dot < text.length() - 1 && !text.contains(" ");
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}