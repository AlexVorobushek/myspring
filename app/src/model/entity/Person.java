package app.src.model.entity;

import java.util.UUID;

public class Person {
    private UUID id;
    private String name;

    public Person(String name) {
        this.name = name;
    }
    
    public UUID getId() {return id;}
    public void setId(UUID id) {this.id = id;}
    
    public String getName() {return name;}
    public void setName(String name) {this.name = name;}

    @Override
    public String toString() {
        return "Person [id=" + id + ", name=" + name + "]";
    }
}
