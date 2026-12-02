package es.aula;


import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;

public class PruebaModificacion {

    public static void main(String [] args) {
        try (EntityManagerFactory fabrica = Persistence.createEntityManagerFactory("aulaPU");
             EntityManager em = fabrica.createEntityManager()) {

            // Inicia una transacción
            EntityTransaction tx = em.getTransaction();
            tx.begin();

            // Recupera la película con ID 1
            Pelicula pelicula = em.find(Pelicula.class, 1001);
            if (pelicula != null) {
                System.out.println("Película antes de la modificación: " + pelicula.getTitulo());

                // Modifica el título de la película
                pelicula.setTitulo("Sharknado 2: The Second One");

                // La modificación se reflejará en la base de datos al hacer commit
                //tx.commit();
                em.flush();
                tx.rollback();
                System.out.println("Película después de la modificación: " + pelicula.getTitulo());
            } else {
                System.out.println("No se encontró la película con ID 1.");
                tx.rollback();
            }
        } catch (PersistenceException e) {
            System.out.println("Error de persistencia: " + e.getMessage());
        }
    }

}