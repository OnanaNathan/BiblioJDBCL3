
package sn.isi.biblio.model;

public class Category {

    private int id;
    private String label;

    // Constructeur vide
    public Category() {
    }

    // Constructeur sans id
    public Category(String label) {
        this.label = label;
    }

    // Constructeur complet
    public Category(int id, String label) {
        this.id = id;
        this.label = label;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    // Affichage de l'objet
    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", label='" + label + '\'' +
                '}';
    }
}
