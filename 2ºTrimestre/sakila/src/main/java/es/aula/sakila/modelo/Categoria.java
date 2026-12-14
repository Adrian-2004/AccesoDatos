package es.aula.sakila.modelo;
import jakarta.persistence.*;

@Entity
 @Table(name = "category")
public class Categoria {
 @Id
 @Column(name = "category_id")
 private Integer id;

 @Column(name = "name")
 private String nombre;

 protected Categoria() {}

 public Integer getId() { return id; }
 public String getNombre() { return nombre; }
 
 }
