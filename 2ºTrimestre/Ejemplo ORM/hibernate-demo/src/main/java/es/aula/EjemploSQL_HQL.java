package es.aula;

import jakarta.persistence.*;
import org.hibernate.*;

import java.util.*;

public class EjemploSQL_HQL {
    public static void main(String[] args) {
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("aulaPU");
                EntityManager em = emf.createEntityManager()) {

            List<Pelicula> hql = em.createQuery("""
                    SELECT p FROM Pelicula p JOIN p.categorias c WHERE c.id = :categoria ORDER BY p.id
                    """, Pelicula.class)
                    .setParameter("categoria", 2)
                    .getResultList();

            hql.forEach(p -> {
                System.out.println(p.getId() + " - " + p.getTitulo() + " - " + p.getTarifa());
            });

            Session session = em.unwrap(Session.class);
            List<Pelicula> sql = session.createNativeQuery("""
                    select f.*
                    from film f join film_category fc on fc.film_id = f.film_id
                    where fc.category_id = :categoria
                    order by f.film_id
                    """, Pelicula.class)
                    .setParameter("categoria", 2)
                    .getResultList();

sql.forEach(p -> {
                System.out.println(p.getId() + " - " + p.getTitulo() + " - " + p.getTarifa());
            });

           List<Integer> idsHql = hql.stream().map(Pelicula::getId).toList();
           List<Integer> idsSql = sql.stream().map(Pelicula::getId).toList();
           System.out.println("Coinciden: " + idsHql.equals(idsSql));
        }
    }
}
