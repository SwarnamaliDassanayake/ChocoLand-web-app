package entity;

import javax.persistence.*;

@Entity
@Table(name = "category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "category")
    private String category;

    // ✅ Getter for id
    public int getId() {
        return id;
    }

    // ✅ Setter for id
    public void setId(int id) {
        this.id = id;
    }

    // ✅ Getter for category name
    public String getCategory() {
        return category;
    }

    // ✅ Setter for category name
    public void setCategory(String category) {
        this.category = category;
    }

    public String getName() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
