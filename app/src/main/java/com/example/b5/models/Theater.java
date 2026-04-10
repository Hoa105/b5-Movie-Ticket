package com.example.b5.models;

/**
 * Model Theater - ánh xạ document trong Firestore collection "theaters"
 */
public class Theater {
    private String id;
    private String name;
    private String address;
    private String city;
    private String phone;

    // Constructor rỗng bắt buộc cho Firestore
    public Theater() {}

    public Theater(String id, String name, String address, String city, String phone) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.phone = phone;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
