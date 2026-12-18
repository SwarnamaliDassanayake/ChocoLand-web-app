package dto;

import com.google.gson.annotations.Expose;
import java.io.Serializable;

public class WatchDTO implements Serializable {

    // ================= Cart Fields =================
    @Expose
    private Integer id;

    @Expose
    private String quantity;

    // ================= Product Fields =================
    @Expose
    private Integer productId;

    @Expose
    private String productName;

    @Expose
    private Double productWeight;

    @Expose
    private String productPrice;

    @Expose
    private String image;

    // ================= Category =================
    @Expose
    private Long categoryId;

    @Expose
    private String categoryName;

    // ================= Constructor =================
    public WatchDTO() {}

    public WatchDTO(Integer id, String quantity,
                   Integer productId, String productName, Double productWeight,
                   String productPrice, String image,
                   Long categoryId, String categoryName) {
        this.id = id;
        this.quantity = quantity;
        this.productId = productId;
        this.productName = productName;
        this.productWeight = productWeight;
        this.productPrice = productPrice;
        this.image = image;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    // ================= Getters & Setters =================

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Double getProductWeight() { return productWeight; }
    public void setProductWeight(Double productWeight) { this.productWeight = productWeight; }

    public String getProductPrice() { return productPrice; }
    public void setProductPrice(String productPrice) { this.productPrice = productPrice; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
}