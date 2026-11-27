package com.company.shop.domain;

public class Product {

    private Long productId;
    private String productCode;
    private String name;
    private Long consumerPrice;
    private Long price;
    private String status;
    private String imagePath;
    private String description;
    private String regDt;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getConsumerPrice() { return consumerPrice; }
    public void setConsumerPrice(Long consumerPrice) { this.consumerPrice = consumerPrice; }
    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getRegDt() { return regDt; }
    public void setRegDt(String regDt) { this.regDt = regDt; }

}