package entity;

import javax.persistence.*;

/**
 * Watch entity maps user watching a product.
 */
@Entity
@Table(name = "watch")
public class Watch {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
@Column(name = "id")
private int id;

    // =========================
    // User who is watching
    // =========================
    @ManyToOne
    @JoinColumn(name = "user_mail")
    private User user;

    // =========================
    // Product being watched
    // =========================
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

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
}