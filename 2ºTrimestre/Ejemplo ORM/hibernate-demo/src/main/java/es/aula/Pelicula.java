package es.aula;

import java.math.BigDecimal;
import java.util.LinkedHashSet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Set;

@Entity
@Table(name = "film")
public class Pelicula {

    @Id
    @Column(name = "film_id")
    private Integer id;

    @Column(name = "title")
    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id")
    private Idioma idioma;

    @Column(name = "rental_rate")
    private BigDecimal tarifa;

    protected Pelicula() {
    }

    public Integer getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public Idioma getIdioma() {
        return idioma;
    }

    public BigDecimal getTarifa() {
        return tarifa;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setIdioma(Idioma idioma) {
        this.idioma = idioma;
    }

    public void setTarifa(BigDecimal tarifa) {
        this.tarifa = tarifa;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    @ManyToMany
 @JoinTable(name = "film_category",
 joinColumns = @JoinColumn(name = "film_id"),
 inverseJoinColumns = @JoinColumn(name = "category_id"))
 private Set<Categoria> categorias = new LinkedHashSet<>();

public Set<Categoria> getCategorias() {
 return categorias; }
}