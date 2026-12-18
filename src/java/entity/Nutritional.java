package entity;

import javax.persistence.*;

@Entity
@Table(name = "nutritional")
public class Nutritional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "nutritional")
    private String nutritional; // this is the column with string name

    // ✅ Getter
    public String getNutritional() {
        return nutritional;
    }

    // ✅ Setter
    public void setNutritional(String nutritional) {
        this.nutritional = nutritional;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}