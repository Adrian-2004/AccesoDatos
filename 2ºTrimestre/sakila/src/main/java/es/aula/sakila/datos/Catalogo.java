package es.aula.sakila.datos;

import es.aula.sakila.datos.Datos.Cambios;
import es.aula.sakila.datos.Datos.Detalle;
import es.aula.sakila.datos.Datos.Fila;
import es.aula.sakila.datos.Datos.Opcion;
import java.util.List;

public interface Catalogo {
    List<Opcion> listarCategorias();
    List<Fila> buscar(Integer categoriaId);
    Detalle cargar(int peliculaId);
    void guardar(Cambios cambios);
}