package tams.model;

import java.math.BigDecimal;

public record Student(Account account, String department, int trimester, int completedCredits, BigDecimal cgpa,
                      boolean wantsToBeTA) {

    public static final BigDecimal MIN_CGPA = new BigDecimal("3.50");
    public static final int MIN_CREDITS = 80;

    public boolean canBeTA() {
        return cgpa.compareTo(MIN_CGPA) >= 0 && completedCredits >= MIN_CREDITS;
    }

    // This text is shown in the list where a faculty member picks a TA.
    @Override
    public String toString() {
        return account.name() + " (" + account.id() + "), CGPA " + cgpa + ", " + completedCredits + " credits";
    }
}
