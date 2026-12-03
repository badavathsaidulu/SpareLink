package com.sparelink.dto;

public class OtpVerifyRequest {
    private String mobileNumber;
    private String otpCode;

    public OtpVerifyRequest() {}
    public OtpVerifyRequest(String mobileNumber, String otpCode) {
        this.mobileNumber = mobileNumber;
        this.otpCode = otpCode;
    }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getOtpCode() { return otpCode; }
    public void setOtpCode(String otpCode) { this.otpCode = otpCode; }
}
