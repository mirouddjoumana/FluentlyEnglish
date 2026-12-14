package com.miashs.fluentlyenglish.models;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "learners",
        indices = {@Index(value = {"email"}, unique = true)}
)
public class Learner {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private int age;
    private String level;
    private String email;
    private String passwordHash;
    private String passwordSalt;

    public Learner(String name, int age, String level,
                   String email, String passwordHash, String passwordSalt) {
        this.name = name;
        this.age = age;
        this.level = level;
        this.email = email;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getLevel() { return level; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getPasswordSalt() { return passwordSalt; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setLevel(String level) { this.level = level; }
    public void setEmail(String email) { this.email = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setPasswordSalt(String passwordSalt) { this.passwordSalt = passwordSalt; }
}