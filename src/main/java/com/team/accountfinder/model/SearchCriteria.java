package com.team.accountfinder.model;

public class SearchCriteria {
	private boolean internetRequired;
	private boolean tvRequired;
	private boolean mobilityRequired;
	private boolean phoneRequired;
	private boolean subscriptionRequired;
    private String serviceMode;

    private String accountId;
    private String username;
    private String residentialAccountNumber;
    private String status;
    private String accountCharacteristics;
    private String services;
    private String mobileNumber;
    private String mobilityAccountNumber;
    private String internetB1;
    private String internetPlatform;
    private String internetSpeed;
    private String hasPods;
    private String tvAccount;
    private String tvTechnology;
    private String tvPlatform;
    private String customerType;
    private String loopType;
    private String email;
    private String province;
    private String availability;
    private String brand;
    private String generalKeyword;


    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = clean(accountId);
    }


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = clean(username);
    }


    public String getResidentialAccountNumber() {
        return residentialAccountNumber;
    }

    public void setResidentialAccountNumber(String residentialAccountNumber) {
        this.residentialAccountNumber = clean(residentialAccountNumber);
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = clean(status);
    }


    public String getAccountCharacteristics() {
        return accountCharacteristics;
    }

    public void setAccountCharacteristics(String accountCharacteristics) {
        this.accountCharacteristics = clean(accountCharacteristics);
    }


    public String getServices() {
        return services;
    }

    public void setServices(String services) {
        this.services = clean(services);
    }


    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = clean(mobileNumber);
    }


    public String getMobilityAccountNumber() {
        return mobilityAccountNumber;
    }

    public void setMobilityAccountNumber(String mobilityAccountNumber) {
        this.mobilityAccountNumber = clean(mobilityAccountNumber);
    }


    public String getInternetB1() {
        return internetB1;
    }

    public void setInternetB1(String internetB1) {
        this.internetB1 = clean(internetB1);
    }


    public String getInternetPlatform() {
        return internetPlatform;
    }

    public void setInternetPlatform(String internetPlatform) {
        this.internetPlatform = clean(internetPlatform);
    }


    public String getInternetSpeed() {
        return internetSpeed;
    }

    public void setInternetSpeed(String internetSpeed) {
        this.internetSpeed = clean(internetSpeed);
    }


    public String getHasPods() {
        return hasPods;
    }

    public void setHasPods(String hasPods) {
        this.hasPods = clean(hasPods);
    }


    public String getTvAccount() {
        return tvAccount;
    }

    public void setTvAccount(String tvAccount) {
        this.tvAccount = clean(tvAccount);
    }


    public String getTvTechnology() {
        return tvTechnology;
    }

    public void setTvTechnology(String tvTechnology) {
        this.tvTechnology = clean(tvTechnology);
    }


    public String getTvPlatform() {
        return tvPlatform;
    }

    public void setTvPlatform(String tvPlatform) {
        this.tvPlatform = clean(tvPlatform);
    }


    public String getCustomerType() {
        return customerType;
    }

    public void setCustomerType(String customerType) {
        this.customerType = clean(customerType);
    }


    public String getLoopType() {
        return loopType;
    }

    public void setLoopType(String loopType) {
        this.loopType = clean(loopType);
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = clean(email);
    }


    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = clean(province);
    }


    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = clean(availability);
    }
    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = clean(brand);
    }

    public String getGeneralKeyword() {
        return generalKeyword;
    }

    public void setGeneralKeyword(String generalKeyword) {
        this.generalKeyword = clean(generalKeyword);
    }


    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
    public boolean isInternetRequired() {
        return internetRequired;
    }

    public void setInternetRequired(boolean internetRequired) {
        this.internetRequired = internetRequired;
    }


    public boolean isTvRequired() {
        return tvRequired;
    }

    public void setTvRequired(boolean tvRequired) {
        this.tvRequired = tvRequired;
    }


    public boolean isMobilityRequired() {
        return mobilityRequired;
    }

    public void setMobilityRequired(boolean mobilityRequired) {
        this.mobilityRequired = mobilityRequired;
    }


    public boolean isPhoneRequired() {
        return phoneRequired;
    }

    public void setPhoneRequired(boolean phoneRequired) {
        this.phoneRequired = phoneRequired;
    }


    public boolean isSubscriptionRequired() {
        return subscriptionRequired;
    }

    public void setSubscriptionRequired(boolean subscriptionRequired) {
        this.subscriptionRequired = subscriptionRequired;
    }

    public String getServiceMode() {
    return serviceMode;
}

public void setServiceMode(String serviceMode) {
    this.serviceMode = clean(serviceMode);
}
}