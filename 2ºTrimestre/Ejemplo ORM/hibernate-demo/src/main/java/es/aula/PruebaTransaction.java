package es.aula;

import java.math.BigDecimal;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

public class PruebaTransaction {
    public static void main(String[] args) {
     try(EntityManagerFactory emf = Persistence.createEntityManagerFactory("AulaPU");
        EntityManager em = emf.createEntityManager()
    ){
EntityTransaction tx = em.getTransaction();
tx.begin();
        try{
            Pelicula p = em.find(Pelicula.class, 1);
            if (p==null) {
                throw new IllegalArgumentException("La pelicula no existe");
            }
            p.setTarifa(new BigDecimal("3.99"));
            tx.commit();

        }catch(RuntimeException e ){
            if(tx.isActive()){
                tx.rollback();
            }
            throw e;
        }
    }
    }
    static void actualizarCatalogo(EntityManagerFactory emf, int filmId, int categoriaId, BigDecimal nuevaTarifa ){
        try(EntityManager em = emf.createEntityManager()){
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try{
                Pelicula pelicula = em.find(Pelicula.class, filmId);
                if(pelicula == null){
                    throw new IllegalArgumentException("La pelicula no existe");
                }
                Categoria categoria= em.find(Categoria.class, categoriaId);
                if(categoria == null){
                    throw new IllegalArgumentException("La categoria no existe");
                }
                boolean yaVinculada = pelicula.getCategorias().stream()
                .anyMatch(c -> c.getId() == categoria.getId());
/* 
Explicación lambdas: 
c es el parámetro de la lambda. Java deduce que es de tipo Categoria
porque el Stream contiene categorias (inferencia de tipos?)
-> Separa  el parametro del cuerpo de la lambda. Puedes leerlo como "para cada c
evalúa esta expresión".
c.getId() = categoria.getId() es la expresión. Su resultado (true/false)
se devuelve automaticamente.
Tambien se puede escribir como:
---.anyMatch((Categoria c) -> {
return c.getId() == categoria.getId();
})
*/
                if (yaVinculada) {
                    throw new IllegalArgumentException("Categoria ya vinculada");
                }

                pelicula.setTarifa(nuevaTarifa);
                pelicula.getCategorias().add(categoria);
                em.flush();
                tx.commit();

            }catch(RuntimeException e ){
                if(tx.isActive())
                    tx.rollback();
                throw e;
            }
        }
    }
}
