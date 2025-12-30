package models;

public class Supervisor extends User {
    public Supervisor(int id, String username, String password, String fullName) {
        super(id, username, password, fullName, "SUPERVISOR");
    }
}
