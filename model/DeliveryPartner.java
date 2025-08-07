package model;

public class DeliveryPartner {
    private int partnerId;
    private String partnerName;
    private String phoneNumber;
    private boolean isActive;
    
    public DeliveryPartner() {}
    
    public DeliveryPartner(int partnerId, String partnerName, String phoneNumber) {
        this.partnerId = partnerId;
        this.partnerName = partnerName;
        this.phoneNumber = phoneNumber;
        this.isActive = true;
    }
    
   
    public int getPartnerId() { return partnerId; }
    public void setPartnerId(int partnerId) { this.partnerId = partnerId; }
    
    public String getPartnerName() { return partnerName; }
    public void setPartnerName(String partnerName) { this.partnerName = partnerName; }
    
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}
