package com.sparelink.dto;

import com.sparelink.model.Role;
import com.sparelink.model.SectionType;

public class ShopRegistrationRequest {
    private String mobileNumber;
    private String name;
    private String email;
    private Role role; // GARAGE_OWNER, MOBILE_REPAIR_OWNER, CUSTOMER
    private String shopName;
    private String shopDescription;
    private SectionType sectionType; // AUTOMOTIVE, ELECTRONIC
    private String address;
    private String city;
    private String state;
    private String pincode;
    private Double latitude;
    private Double longitude;
    private String businessProofUrl;

    public ShopRegistrationRequest() {}

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }

    public String getShopDescription() { return shopDescription; }
    public void setShopDescription(String shopDescription) { this.shopDescription = shopDescription; }

    public SectionType getSectionType() { return sectionType; }
    public void setSectionType(SectionType sectionType) { this.sectionType = sectionType; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getBusinessProofUrl() { return businessProofUrl; }
    public void setBusinessProofUrl(String businessProofUrl) { this.businessProofUrl = businessProofUrl; }
}
