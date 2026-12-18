package dto;

import com.google.gson.annotations.Expose;
import java.io.Serializable;

public class OrderDTO implements Serializable {

    // ================= Order Fields =================
    @Expose
    private String id;

    @Expose
    private String name;

    @Expose
    private String date;

    @Expose
    private String quantity;

    @Expose
    private String price;

    @Expose
    private String mobile;

    @Expose
    private String address;

    @Expose
    private String user_mail; // ✅ Added user email

    // City and Status
    @Expose
    private String city;

    @Expose
    private String status;

    @Expose
    private Integer statusId; // <-- added status ID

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
    private String image; // <-- added image

    // Category
    @Expose
    private Long categoryId;

    @Expose
    private String categoryName;

    // ================= Constructor =================
    public OrderDTO() {}

    public OrderDTO(String id, String name, String date, String quantity, String price,
                    String mobile, String address, String user_mail, String city, String status, Integer statusId,
                    Integer productId, String productName, Double productWeight,
                    String productPrice, String image, Long categoryId, String categoryName) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.quantity = quantity;
        this.price = price;
        this.mobile = mobile;
        this.address = address;
        this.user_mail = user_mail; // ✅ set user email
        this.city = city;
        this.status = status;
        this.statusId = statusId;
        this.productId = productId;
        this.productName = productName;
        this.productWeight = productWeight;
        this.productPrice = productPrice;
        this.image = image;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    // ================= Getters & Setters =================
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }

    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getUser_mail() { return user_mail; } // ✅ getter
    public void setUser_mail(String user_mail) { this.user_mail = user_mail; } // ✅ setter

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getStatusId() { return statusId; }
    public void setStatusId(Integer statusId) { this.statusId = statusId; }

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