package entity;

import javax.persistence.*;

/**
 * Cart entity maps a user's cart item for a product.
 */
@Entity
@Table(name = "cart")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    // =========================
    // User who added the product to cart
    // =========================
    @ManyToOne
    @JoinColumn(name = "user_mail")
    private User user;

    // =========================
    // Product added to cart
    // =========================
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    // =========================
    // Quantity of the product
    // =========================
    @Column(name = "quantity", nullable = false)
    private int quantity;

    // =========================
    // Getters & Setters
    // =========================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}