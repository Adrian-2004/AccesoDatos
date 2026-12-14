package es.aula.sakila.datos;

import es.aula.sakila.datos.Datos.Cambios;
import es.aula.sakila.datos.Datos.Detalle;
import es.aula.sakila.datos.Datos.Fila;
import es.aula.sakila.datos.Datos.Opcion;
import es.aula.sakila.modelo.Categoria;
import es.aula.sakila.modelo.Pelicula;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class CatalogoHibernate implements Catalogo {

    
    private final EntityManagerFactory emf;

    public CatalogoHibernate() {
        this.emf = Persistence.createEntityManagerFactory("aulaPU");
    }

    public CatalogoHibernate(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public List<Opcion> listarCategorias() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Categoria> consulta = em.createQuery(
                    "SELECT c FROM Categoria c ORDER BY c.nombre ASC, c.id ASC",
                    Categoria.class
            );
            List<Categoria> categorias = consulta.getResultList();

            List<Opcion> lista = new ArrayList<>();
            for (Categoria c : categorias) {
                lista.add(new Opcion(c.getId(), c.getNombre()));
            }
            return lista;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Fila> buscar(Integer categoriaId) {
        EntityManager em = emf.createEntityManager();
        try {
            List<Pelicula> peliculas;

            if (categoriaId == null) {
                TypedQuery<Pelicula> consulta = em.createQuery(
                        "SELECT DISTINCT p FROM Pelicula p " +
                        "LEFT JOIN FETCH p.idioma " +
                        "ORDER BY p.titulo ASC, p.id ASC",
                        Pelicula.class
                );
                peliculas = consulta.getResultList();
            } else {
                TypedQuery<Pelicula> consulta = em.createQuery(
                        "SELECT DISTINCT p FROM Pelicula p " +
                        "LEFT JOIN FETCH p.idioma " +
                        "JOIN p.categorias cat " +
                        "WHERE cat.id = :categoriaId " +
                        "ORDER BY p.titulo ASC, p.id ASC",
                        Pelicula.class
                );
                consulta.setParameter("categoriaId", categoriaId);
                peliculas = consulta.getResultList();
            }

            List<Fila> filas = new ArrayList<>();
            List<Integer> idsVistos = new ArrayList<>();

            for (Pelicula p : peliculas) {
                if (!idsVistos.contains(p.getId())) {
                    idsVistos.add(p.getId());
                    String nombreIdioma = (p.getIdioma() != null) ? p.getIdioma().getNombre() : "";
                    filas.add(new Fila(p.getId(), p.getTitulo(), nombreIdioma, p.getTarifa()));
                }
            }
            return filas;
        } finally {
            em.close();
        }
    }

    @Override
    public Detalle cargar(int peliculaId) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Pelicula> consulta = em.createQuery(
                    "SELECT DISTINCT p FROM Pelicula p " +
                    "LEFT JOIN FETCH p.idioma " +
                    "LEFT JOIN FETCH p.categorias " +
                    "WHERE p.id = :id",
                    Pelicula.class
            );
            consulta.setParameter("id", peliculaId);

            List<Pelicula> resultados = consulta.getResultList();
            if (resultados.isEmpty()) {
                throw new IllegalArgumentException("No existe la película con ID " + peliculaId);
            }

            Pelicula p = resultados.get(0);
            String nombreIdioma = (p.getIdioma() != null) ? p.getIdioma().getNombre() : "";
            int dias = (p.getDiasAlquiler() != null) ? p.getDiasAlquiler() : 1;

            List<Categoria> cats = new ArrayList<>(p.getCategorias());
            Collections.sort(cats, new Comparator<Categoria>() {
                @Override
                public int compare(Categoria a, Categoria b) {
                    int cmpNombre = a.getNombre().compareToIgnoreCase(b.getNombre());
                    if (cmpNombre != 0) {
                        return cmpNombre;
                    }
                    return a.getId().compareTo(b.getId());
                }
            });

            List<Opcion> opcionesCat = new ArrayList<>();
            for (Categoria c : cats) {
                opcionesCat.add(new Opcion(c.getId(), c.getNombre()));
            }

            return new Detalle(p.getId(), p.getTitulo(), nombreIdioma, p.getTarifa(), dias, opcionesCat);
        } finally {
            em.close();
        }
    }

    @Override
    public void guardar(Cambios cambios) {
        Validacion.comprobar(cambios);

        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Pelicula pelicula = em.find(Pelicula.class, cambios.getPeliculaId());
            if (pelicula == null) {
                throw new IllegalArgumentException("La película no existe en la base de datos.");
            }

            Categoria categoriaNueva = null;
            if (cambios.getCategoriaId() != null) {
                categoriaNueva = em.find(Categoria.class, cambios.getCategoriaId());
                if (categoriaNueva == null) {
                    throw new IllegalArgumentException("La categoría seleccionada no existe.");
                }

                for (Categoria catActual : pelicula.getCategorias()) {
                    if (catActual.getId().equals(cambios.getCategoriaId())) {
                        throw new IllegalArgumentException("La película ya tiene esa categoría.");
                    }
                }
            }

            pelicula.setTarifa(cambios.getTarifa());
            pelicula.setDiasAlquiler(cambios.getDias());

            if (categoriaNueva != null) {
                pelicula.getCategorias().add(categoriaNueva);
            }

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al guardar los cambios.", e);
        } finally {
            em.close();
        }
    }
}