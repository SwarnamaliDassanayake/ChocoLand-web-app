package entity;

import javax.persistence.*;

@Entity
@Table(name = "user")
public class User {

    // Primary Key (Email)
    @Id
    @Column(name = "mail", nullable = false, unique = true)
    private String mail;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "mobile", nullable = false)
    private String mobile;

    @Column(name = "password", nullable = false)
    private String password;

    // Constructors
    public User() {}

    public User(String mail, String name, String mobile, String password) {
        this.mail = mail;
        this.name = name;
        this.mobile = mobile;
        this.password = password;
    }

    // Getters & Setters

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}