package dto;

import com.google.gson.annotations.Expose;
import java.io.Serializable;

public class ProductDTO implements Serializable {

    @Expose
    private Long id;

    @Expose
    private String image;

    @Expose
    private String name;

    @Expose
    private String description;

    @Expose
    private Double price;

    @Expose
    private Integer stock;

    @Expose
    private String ingredients;

    @Expose
    private Double weight;

    @Expose
    private String warehouse;

    @Expose
    private String source;

    @Expose
    private Long category_id;

    @Expose
    private Integer sold;

    // Constructor
    public ProductDTO() {
    }

    // Parameterized constructor for easier initialization
    public ProductDTO(Long id, String image, String name, String description, Double price, Integer stock,
            String ingredients, Double weight, String warehouse, String source,
            Long category_id, Integer sold) {
        this.id = id;
        this.image = image;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.ingredients = ingredients;
        this.weight = weight;
        this.warehouse = warehouse;
        this.source = source;
        this.category_id = category_id;
        this.sold = sold;
    }
    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public String getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(String warehouse) {
        this.warehouse = warehouse;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Long getCategory_id() {
        return category_id;
    }

    public void setCategory_id(Long category_id) {
        this.category_id = category_id;
    }

    public Integer getSold() {
        return sold;
    }

    public void setSold(Integer sold) {
        this.sold = sold;
    }
}
