
package model;

public class Household {
    private String id;
    private String ownerName;
    private String phone;
    private String address;

    public Household() {
    }

    public Household(String id, String ownerName, String phone, String address) {
        this.id = id;
        this.ownerName = ownerName;
        this.phone = phone;
        this.address = address;
    }

    public String getId() {
        return id;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }
    
    
}
