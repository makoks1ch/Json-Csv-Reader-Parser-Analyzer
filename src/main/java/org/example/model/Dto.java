package org.example.model;

public class Dto {

    private String group;

    private String type;

    private long number;

    private long weight;

    public Dto(String group, String type, long number, long weight) {
        this.group = group;
        this.type = type;
        this.number = number;
        this.weight = weight;
    }

    public Dto() {
    }

    public String getGroup() {
        return group;
    }

    public String getType() {
        return type;
    }

    public long getNumber() {
        return number;
    }

    public long getWeight() {
        return weight;
    }
}