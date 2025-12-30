package models;

public class Student extends User {
    public Student(int id, String username, String password, String fullName) {
        super(id, username, password, fullName, "STUDENT");
    }
}
