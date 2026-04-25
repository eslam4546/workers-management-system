package model;

public class Partner {
    private int partnerId;
    private String partnerName;
    private String type; // Factory or Supplier
    private String contactPerson;
    private String phone;

    public Partner() {}

    public Partner(int partnerId, String partnerName, String type, String contactPerson, String phone) {
        this.partnerId = partnerId;
        this.partnerName = partnerName;
        this.type = type;
        this.contactPerson = contactPerson;
        this.phone = phone;
    }

    public int getPartnerId() { return partnerId; }
    public void setPartnerId(int partnerId) { this.partnerId = partnerId; }

    public String getPartnerName() { return partnerName; }
    public void setPartnerName(String partnerName) { this.partnerName = partnerName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    @Override
    public String toString() {
        return partnerName + " (" + type + ")"; // هيظهر كده: مصنع الشيبسي (Factory)
    }
}