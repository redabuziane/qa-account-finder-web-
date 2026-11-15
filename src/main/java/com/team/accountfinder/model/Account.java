package com.team.accountfinder.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Account {

    private String accountId;
    private String username;
    private String password;
    private String residentialAccountNumber;
    private String status;
    private String accountCharacteristics;
    private String services;
    private String serviceCategory;
    private String mobileNumber;
    private String mobilityAccountNumber;
    private String internetB1;
    private String internetPlatform;
    private String modem;
    private String internetSpeed;
    private String hasPods;
    private String tvAccount;
    private String tvTechnology;
    private String tvPlatform;
    private String tvEquipment;
    private String phoneNumber;
    private String loopType;
    private String email;
    private String province;
    private String address;
    private String nip;
    private String availability;
    private String reservedBy;
    private String lastUpdatedBy;

    private LocalDateTime reservedDate;
    private LocalDate expectedReleaseDate;
    private LocalDateTime lastUpdated;

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = safe(accountId);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = safe(username);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = safe(password);
    }

    public String getResidentialAccountNumber() {
        return residentialAccountNumber;
    }

    public void setResidentialAccountNumber(String residentialAccountNumber) {
        this.residentialAccountNumber = safe(residentialAccountNumber);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = safe(status);
    }

    public String getAccountCharacteristics() {
        return accountCharacteristics;
    }

    public void setAccountCharacteristics(String accountCharacteristics) {
        this.accountCharacteristics = safe(accountCharacteristics);
    }

    public String getServices() {
        return services;
    }

    public void setServices(String services) {
        this.services = safe(services);
    }

    public String getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(String serviceCategory) {
        this.serviceCategory = safe(serviceCategory);
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = safe(mobileNumber);
    }

    public String getMobilityAccountNumber() {
        return mobilityAccountNumber;
    }

    public void setMobilityAccountNumber(String mobilityAccountNumber) {
        this.mobilityAccountNumber = safe(mobilityAccountNumber);
    }

    public String getInternetB1() {
        return internetB1;
    }

    public void setInternetB1(String internetB1) {
        this.internetB1 = safe(internetB1);
    }

    public String getInternetPlatform() {
        return internetPlatform;
    }

    public void setInternetPlatform(String internetPlatform) {
        this.internetPlatform = safe(internetPlatform);
    }

    public String getModem() {
        return modem;
    }

    public void setModem(String modem) {
        this.modem = safe(modem);
    }

    public String getInternetSpeed() {
        return internetSpeed;
    }

    public void setInternetSpeed(String internetSpeed) {
        this.internetSpeed = safe(internetSpeed);
    }

    public String getHasPods() {
        return hasPods;
    }

    public void setHasPods(String hasPods) {
        this.hasPods = safe(hasPods);
    }

    public String getTvAccount() {
        return tvAccount;
    }

    public void setTvAccount(String tvAccount) {
        this.tvAccount = safe(tvAccount);
    }

    public String getTvTechnology() {
        return tvTechnology;
    }

    public void setTvTechnology(String tvTechnology) {
        this.tvTechnology = safe(tvTechnology);
    }

    public String getTvPlatform() {
        return tvPlatform;
    }

    public void setTvPlatform(String tvPlatform) {
        this.tvPlatform = safe(tvPlatform);
    }

    public String getTvEquipment() {
        return tvEquipment;
    }

    public void setTvEquipment(String tvEquipment) {
        this.tvEquipment = safe(tvEquipment);
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = safe(phoneNumber);
    }

    public String getLoopType() {
        return loopType;
    }

    public void setLoopType(String loopType) {
        this.loopType = safe(loopType);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = safe(email);
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = safe(province);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = safe(address);
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = safe(nip);
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = safe(availability);
    }

    public String getReservedBy() {
        return reservedBy;
    }

    public void setReservedBy(String reservedBy) {
        this.reservedBy = safe(reservedBy);
    }

    public String getLastUpdatedBy() {
        return lastUpdatedBy;
    }

    public void setLastUpdatedBy(String lastUpdatedBy) {
        this.lastUpdatedBy = safe(lastUpdatedBy);
    }

    public LocalDateTime getReservedDate() {
        return reservedDate;
    }

    public void setReservedDate(LocalDateTime reservedDate) {
        this.reservedDate = reservedDate;
    }

    public LocalDate getExpectedReleaseDate() {
        return expectedReleaseDate;
    }

    public void setExpectedReleaseDate(LocalDate expectedReleaseDate) {
        this.expectedReleaseDate = expectedReleaseDate;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}