package tams.ui;

import java.math.BigDecimal;

import javafx.scene.control.TextInputControl;

// Checks what the user typed. A bad value throws an error with a message to show.
class Input {

    static final int MIN_PASSWORD_LENGTH = 8;

    static String text(TextInputControl field, String name, int maxLength) {
        String text = field.getText().strip();

        if (text.isEmpty())
            throw wrong(field, name + " can not be empty.");

        if (text.length() > maxLength)
            throw wrong(field, name + " can have " + maxLength + " characters at most.");

        return text;
    }

    static String email(TextInputControl field) {
        String email = text(field, "Email", 100);

        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw wrong(field, "Type a full email address, like name@example.com.");

        return email;
    }

    static int number(TextInputControl field, String name, int min, int max) {
        String text = field.getText().strip();

        if (!text.matches("[0-9]{1,6}") || Integer.parseInt(text) < min || Integer.parseInt(text) > max)
            throw wrong(field, name + " should be a number from " + min + " to " + max + ".");

        return Integer.parseInt(text);
    }

    static BigDecimal cgpa(TextInputControl field) {
        String text = field.getText().strip();

        if (!text.matches("[0-3](\\.[0-9]{1,2})?|4(\\.0{1,2})?"))
            throw wrong(field, "CGPA should be a number from 0.00 to 4.00.");

        return new BigDecimal(text);
    }

    // Spaces are kept, because they can be a part of the password.
    static String newPassword(TextInputControl field) {
        if (field.getText().length() < MIN_PASSWORD_LENGTH)
            throw wrong(field, "The password needs at least " + MIN_PASSWORD_LENGTH + " characters.");

        return field.getText();
    }

    private static IllegalArgumentException wrong(TextInputControl field, String message) {
        field.requestFocus();
        return new IllegalArgumentException(message);
    }
}
