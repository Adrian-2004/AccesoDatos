package es.aula.sakila.modelo;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "language")
public class Idioma {
    /*
    CREATE TABLE `language` (
      `language_id` tinyint(3) unsigned NOT NULL AUTO_INCREMENT,
      `name` char(20) NOT NULL,
      `last_update` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
      PRIMARY KEY (`language_id`)
    ) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci
    */

    @Id
    @Column(name = "language_id")
    private Integer id;

    @Column(name = "name")
    private String nombre;

    @Column(name = "last_update")
    private Instant ultimo_cambio;

    @OneToMany(mappedBy = "idioma")
    private List<Pelicula> peliculas = new ArrayList<>();

    protected Idioma() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Instant getUltimo_cambio() {
        return ultimo_cambio;
    }

    public void setUltimo_cambio(Instant ultimo_cambio) {
        this.ultimo_cambio = ultimo_cambio;
    }

    public List<Pelicula> getPeliculas() {
        return peliculas;
    }
}