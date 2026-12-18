package entity;

import java.sql.Date;
import javax.persistence.*;

@Entity
@Table(name = "`order`") // backticks because "order" is reserved
public class Order {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(nullable = true)
    private Date date;

    @Column(nullable = true)
    private String name;

    @Column(name = "user_mail", nullable = true)
    private String userMail;

    @Column(nullable = true)
    private String quantity;

    @Column(nullable = true)
    private String price;

    @ManyToOne
    @JoinColumn(name = "city_id", nullable = true)
    private City city;

    // -------------------- Status relationship --------------------
    @ManyToOne
    @JoinColumn(name = "status_id", insertable = false, updatable = false)
    private Status status;

    @Column(name = "status_id", nullable = true )
    private Integer statusId; 

    // -------------------- Product relationship --------------------
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false) 
    private Product product;

    @Column(name = "product_id", nullable = true)
    private Integer productId;

    @Column(nullable = true)
    private String mobile;

    @Column(nullable = true)
    private String address;

    // =========================
    // Getters and Setters
    // =========================
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUserMail() { return userMail; }
    public void setUserMail(String userMail) { this.userMail = userMail; }

    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }

    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }

    public City getCity() { return city; }
    public void setCity(City city) { this.city = city; }

       public Integer getStatusId() { return statusId; }
    public void setStatusId(Integer statusId) { 
        this.statusId = statusId; 
    }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { 
        this.status = status; 
    }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}