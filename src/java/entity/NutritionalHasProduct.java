package entity;

import javax.persistence.*;

@Entity
@Table(name = "nutritional_has_product")
public class NutritionalHasProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-increment
    private int id;

    @ManyToOne
    @JoinColumn(name = "nutritional_id", nullable = false)
    private Nutritional nutritional;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private double weight;

    // ================= Getters and Setters =================
    public int getId() {
        return id;
    }

    // No need to set id manually, Hibernate will auto-generate it
    public void setId(int id) {
        this.id = id;
    }

    public Nutritional getNutritional() {
        return nutritional;
    }

    public void setNutritional(Nutritional nutritional) {
        this.nutritional = nutritional;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }
}