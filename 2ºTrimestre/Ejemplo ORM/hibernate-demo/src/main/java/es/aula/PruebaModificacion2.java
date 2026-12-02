package es.aula;

import java.math.BigDecimal;

import org.hibernate.Session;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

public class PruebaModificacion2 {
 public static void main(String[] args) {
        int id = 1001; // Sustituye 1001 por el ID de tu alta.
        //String titulo = "Los caballeros de la programación ";

       
        EntityManagerFactory fabrica = Persistence.createEntityManagerFactory("aulaPU");
             EntityManager em = fabrica.createEntityManager();

        EntityTransaction tx = em.getTransaction();
            tx.begin();

        Session sesion = em.unwrap(Session.class);

        int total = sesion.createMutationQuery("""
                update Pelicula p
                set p.tarifa = :tarifa
                where p.id = :id and p.titulo = :titulo 
                """)
                .setParameter("tarifa", new BigDecimal("3.99"))
                .setParameter("id", id)
                .setParameter("titulo", "Los caballeros de la programación ")
                .executeUpdate();
        if (total != 1) {
            throw new IllegalStateException("Entidades afectadas: " + total);
        }
        System.out.println("Entidades afectadas: " + total);
        tx.commit();
        //return id;
    }

}
