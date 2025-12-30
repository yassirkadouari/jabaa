package models;

public class Professor extends User {
    public Professor(int id, String username, String password, String fullName) {
        super(id, username, password, fullName, "PROFESSOR");
    }
}
