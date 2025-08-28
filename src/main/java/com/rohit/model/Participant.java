package com.rohit.model;

public class Participant {
    private int partId;
    private String partName;
    private String partAddress;
    private Integer batchId; // Use Integer to allow for null
    private String batchName;
    
    // Constructors
    public Participant() {}

    public Participant(int partId, String partName, String partAddress, Integer batchId, String batchName) {
        this.partId = partId;
        this.partName = partName;
        this.partAddress = partAddress;
        this.batchId = batchId;
        this.batchName = batchName;
    }

    // Getters and Setters
    public int getPartId() {
        return partId;
    }
    public void setPartId(int partId) {
        this.partId = partId;
    }
    public String getPartName() {
        return partName;
    }
    public void setPartName(String partName) {
        this.partName = partName;
    }
    public String getPartAddress() {
        return partAddress;
    }
    public void setPartAddress(String partAddress) {
        this.partAddress = partAddress;
    }
    public Integer getBatchId() {
        return batchId;
    }
    public void setBatchId(Integer batchId) {
        this.batchId = batchId;
    }
    public String getBatchName() {
        return batchName;
    }
    public void setBatchName(String batchName) {
        this.batchName = batchName;
    }
}