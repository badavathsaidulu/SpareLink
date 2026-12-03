package com.sparelink.dto;

import com.sparelink.model.ModuleType;
import com.sparelink.model.ProductCondition;
import com.sparelink.model.SectionType;

public class CreateProductRequest {
    private String title;
    private SectionType section; // AUTOMOTIVE, ELECTRONIC
    private ModuleType moduleType; // SPARE_PART, DISCONTINUED
    private String category;
    private String brand;
    private String modelCompatibility;
    private String partNumber;
    private String description;
    private String imageUrl;
    private ProductCondition condition;
    private String workingStatus;
    private String damageDetails;
    private String repairHistory;
    private Double price;
    private Integer quantity;
    private Long sellerId;

    public CreateProductRequest() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public SectionType getSection() { return section; }
    public void setSection(SectionType section) { this.section = section; }

    public ModuleType getModuleType() { return moduleType; }
    public void setModuleType(ModuleType moduleType) { this.moduleType = moduleType; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModelCompatibility() { return modelCompatibility; }
    public void setModelCompatibility(String modelCompatibility) { this.modelCompatibility = modelCompatibility; }

    public String getPartNumber() { return partNumber; }
    public void setPartNumber(String partNumber) { this.partNumber = partNumber; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public ProductCondition getCondition() { return condition; }
    public void setCondition(ProductCondition condition) { this.condition = condition; }

    public String getWorkingStatus() { return workingStatus; }
    public void setWorkingStatus(String workingStatus) { this.workingStatus = workingStatus; }

    public String getDamageDetails() { return damageDetails; }
    public void setDamageDetails(String damageDetails) { this.damageDetails = damageDetails; }

    public String getRepairHistory() { return repairHistory; }
    public void setRepairHistory(String repairHistory) { this.repairHistory = repairHistory; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
}
