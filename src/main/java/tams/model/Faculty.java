package tams.model;

public record Faculty(Account account, String department, String post) {

    // This text is shown in the list where the admin chooses who picks the TAs.
    @Override
    public String toString() {
        return account.name() + " (" + account.id() + "), " + department;
    }
}
