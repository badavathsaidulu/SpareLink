package com.sparelink.dto;

public class AiQueryRequest {
    private String modelName;
    private String partName;
    private String partNumber;
    private String section; // AUTOMOTIVE or ELECTRONIC

    public AiQueryRequest() {}

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public String getPartNumber() { return partNumber; }
    public void setPartNumber(String partNumber) { this.partNumber = partNumber; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
}
