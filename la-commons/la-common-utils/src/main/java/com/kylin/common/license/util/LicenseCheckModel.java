package com.kylin.common.license.util;

/**
 * license扩展加密项
 *
 * @author wuhao
 * @version 1.0 - 2019/7/25
 */
public class LicenseCheckModel {

    private String companyName;
    private String ipAddress;
    private String macAddress;
    private String CPUSerial;
    private String motherboardSN;
    private String hardDiskSN;


    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public String getCPUSerial() {
        return CPUSerial;
    }

    public void setCPUSerial(String CPUSerial) {
        this.CPUSerial = CPUSerial;
    }

    public String getMotherboardSN() {
        return motherboardSN;
    }

    public void setMotherboardSN(String motherboardSN) {
        this.motherboardSN = motherboardSN;
    }

    public String getHardDiskSN() {
        return hardDiskSN;
    }

    public void setHardDiskSN(String hardDiskSN) {
        this.hardDiskSN = hardDiskSN;
    }
}
