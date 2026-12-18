package dto;

import com.google.gson.annotations.Expose;
import java.io.Serializable;

public class CategoryDTO implements Serializable {

    @Expose
    private Long id;
    
    @Expose
    private String category;

    // Constructor
    public CategoryDTO() {}

    // Parameterized constructor for easier initialization
    public CategoryDTO(Long id, String category) {
        this.id = id;
        this.category = category;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
