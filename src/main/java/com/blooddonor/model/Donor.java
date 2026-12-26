package com.blooddonor.model;

/**
 * Model class representing a single blood donor.
 * Stores all details entered during donor registration.
 */
public class Donor {

    private String name;
    private String bloodGroup;
    private String city;
    private String contact;
    private int age;
    private boolean available;

    /**
     * Default constructor.
     */
    public Donor() {
    }

    /**
     * Parameterized constructor to create a Donor object.
     *
     * @param name       Full name of the donor
     * @param bloodGroup Blood group (A+, A-, B+, B-, AB+, AB-, O+, O-)
     * @param city       City where the donor lives
     * @param contact    10-digit mobile contact number
     * @param age        Age of the donor (18 to 65)
     * @param available  Whether the donor is currently available to donate
     */
    public Donor(String name, String bloodGroup, String city, String contact, int age, boolean available) {
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.city = city;
        this.contact = contact;
        this.age = age;
        this.available = available;
    }

    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
