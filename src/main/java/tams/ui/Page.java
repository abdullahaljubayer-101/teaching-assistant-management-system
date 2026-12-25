package tams.ui;

import java.sql.SQLException;

import tams.model.Account;

// A page in the main area, next to the menu.
interface Page {

    // Runs when the page opens, with the person who is logged in.
    void open(Account account) throws SQLException;

    // Runs when the user goes to another page, logs out or closes the window.
    default void close() {
    }
}
