package dto;

import com.google.gson.annotations.Expose;
import java.io.Serializable;

public class NutritionalDTO implements Serializable {
    
    @Expose
    private Long id;
    
    @Expose
    private String nutritional;

    // Default Constructor
    public NutritionalDTO() {}

    // Parameterized Constructor
    public NutritionalDTO(Long id, String nutritional) {
        this.id = id;
        this.nutritional = nutritional;
    }

    // Getters & Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNutritional() {
        return nutritional;
    }

    public void setNutritional(String nutritional) {
        this.nutritional = nutritional;
    }
}