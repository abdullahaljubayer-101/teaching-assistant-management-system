package tams.model;

// What every user has. The photo is null when there is none.
public record Account(String id, Role role, String name, String email, String phone, byte[] photo) {
}
