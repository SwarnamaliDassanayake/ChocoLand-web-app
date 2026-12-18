package dto;

import com.google.gson.annotations.Expose;
import java.io.Serializable;

public class CityDTO implements Serializable {
    
    @Expose
    private Long id;
    
    @Expose
    private String city;

    // Default Constructor
    public CityDTO() {}

    // Parameterized Constructor
    public CityDTO(Long id, String city) {
        this.id = id;
        this.city = city;
    }

    // Getters & Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}