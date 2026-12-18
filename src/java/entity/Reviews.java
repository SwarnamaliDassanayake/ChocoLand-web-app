package entity;

import javax.persistence.*;

@Entity
@Table(name = "reviews")
public class Reviews {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "product_id", nullable = false)
    private int productId;

    @Column(name = "status", nullable = true)  // nullable allowed
    private Integer status;  // ✅ change from int to Integer

    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "customer", length = 100)
    private String customer;

    // ======================
    // Constructors
    // ======================

    public Reviews() {
    }

    public Reviews(int productId, Integer status, String note, String customer) {
        this.productId = productId;
        this.status = status;
        this.note = note;
        this.customer = customer;
    }

    // ======================
    // Getters and Setters
    // ======================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }
}