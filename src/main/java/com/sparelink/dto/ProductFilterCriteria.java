package com.sparelink.dto;

import com.sparelink.model.ModuleType;
import com.sparelink.model.ProductCondition;
import com.sparelink.model.SectionType;

public class ProductFilterCriteria {
    private SectionType section;
    private ModuleType moduleType;
    private String category;
    private String brand;
    private String model;
    private ProductCondition condition;
    private Double minPrice;
    private Double maxPrice;
    private String search;
    private String city;
    private Double userLat;
    private Double userLng;
    private Double maxDistanceKm;

    public ProductFilterCriteria() {}

    public SectionType getSection() { return section; }
    public void setSection(SectionType section) { this.section = section; }

    public ModuleType getModuleType() { return moduleType; }
    public void setModuleType(ModuleType moduleType) { this.moduleType = moduleType; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public ProductCondition getCondition() { return condition; }
    public void setCondition(ProductCondition condition) { this.condition = condition; }

    public Double getMinPrice() { return minPrice; }
    public void setMinPrice(Double minPrice) { this.minPrice = minPrice; }

    public Double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }

    public String getSearch() { return search; }
    public void setSearch(String search) { this.search = search; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Double getUserLat() { return userLat; }
    public void setUserLat(Double userLat) { this.userLat = userLat; }

    public Double getUserLng() { return userLng; }
    public void setUserLng(Double userLng) { this.userLng = userLng; }

    public Double getMaxDistanceKm() { return maxDistanceKm; }
    public void setMaxDistanceKm(Double maxDistanceKm) { this.maxDistanceKm = maxDistanceKm; }
}
