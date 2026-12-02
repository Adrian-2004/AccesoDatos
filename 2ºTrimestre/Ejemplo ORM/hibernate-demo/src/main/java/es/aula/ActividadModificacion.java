package es.aula;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;


public class ActividadModificacion {
    public static void main(String[] args) {
        int id = 1;
        int idNoExiste = 20000;
        int pagina = 5;

        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("aulaPU");
              
             EntityManager em = emf.createEntityManager()) {
EntityTransaction tx = em.getTransaction();
tx.begin();

            Pelicula peli = em.find(Pelicula.class, id);
            if (peli == null) {
                System.out.println("No existe la pelicula con ID " + id);
            } else {
                System.out.println("Titulo: " + peli.getTitulo() + ", Idioma: " + peli.getIdioma());
            }

            Pelicula peli2 = em.find(Pelicula.class, idNoExiste);
            if (peli2 == null) {
                System.out.println("No existe la pelicula con ID " + idNoExiste);
            } else {
               
                System.out.println("Titulo: " + peli2.getTitulo() + ", idioma: " + peli2.getIdioma());
            }

            /*
            AulaPU controla la unidad de persistencia de la base de datos, lo que permite que sea
            accesible para poder trabajar con ella desde el código.
            Se guarda en el archivo "persistence.xml" en la carpeta de "resources/META-INF".
            */

            List<String> idiomas = new ArrayList<>(List.of("English", "Italian"));

            List<Pelicula> pelis1= em.createQuery("""
                    select p from Pelicula p
                    where p.titulo like :prefijo
                      and p.tarifa between :minTarifa and :maxTarifa
                      and p.idioma.nombre in (:idiomas)
                    order by p.titulo asc, p.id asc
                    """, Pelicula.class)
                    .setParameter("prefijo", "B%")
                    .setParameter("minTarifa", new BigDecimal("0.99"))
                    .setParameter("maxTarifa", new BigDecimal("2.99"))
                    .setParameter("idiomas", idiomas)
                    .setFirstResult(0)
                    .setMaxResults(pagina)
                    .getResultList();
                System.out.println("Estas son las 5 primeras peliculas");
                //quiero practicar las lambdas:

                pelis1.forEach(p -> System.out.println(p.getId()+" | "+p.getTitulo()+" | "+p.getTarifa()+" | "+p.getTarifa()));

            System.out.println("Resultados: " + pelis1.size());
            List<Pelicula> pelis2= em.createQuery("""
                    select p from Pelicula p
                    where p.titulo like :prefijo
                      and p.tarifa between :minTarifa and :maxTarifa
                      and p.idioma.nombre in (:idiomas)
                    order by p.titulo asc, p.id asc
                    """, Pelicula.class)
                    .setParameter("prefijo", "B%")
                    .setParameter("minTarifa", new BigDecimal("0.99"))
                    .setParameter("maxTarifa", new BigDecimal("2.99"))
                    .setParameter("idiomas", idiomas)
                    .setFirstResult(5)
                    .setMaxResults(pagina)
                    .getResultList();
                System.out.println("-------------------------------------");
                System.out.println("Estas son las siguientes 5 peliculas");
                
            pelis2.forEach(p -> System.out.println(p.getId()+" | "+p.getTitulo()+" | "+p.getTarifa()+" | "+p.getTarifa()+" | "+p.getIdioma()));

            System.out.println("Resultados: " + pelis2.size());

            List<String> idiomasGrupo = em.createQuery("""
                select p.idioma.nombre
                from Pelicula p
                group by p.idioma.nombre
                having count(p) >= 2
                order by p.idioma.nombre
            """, String.class).getResultList();

            List<Long> conteo = em.createQuery("""
                select count(p)
                from Pelicula p
                group by p.idioma.nombre
                having count (p)>= 2
                order by p.idioma.nombre

            """, Long.class).getResultList();
            
            conteo.forEach(total-> System.out.println("Total de peliculas por idioma: "+total));

               List<BigDecimal> tarifasMaximas = em.createQuery("""
        select max(p.tarifa)
        from Pelicula p
        group by p.idioma.nombre
        having count(p) >= 2
        order by p.idioma.nombre
        """, BigDecimal.class)
        .getResultList();

System.out.println("--- Tarifa maxima por idioma (>= 2 peliculas) ---");
tarifasMaximas.forEach(maxTarifa -> System.out.println("La tarifa máxima es: "+maxTarifa));

        List<Long> conteoConParametro = em.createQuery("""
        select count(p)
        from Pelicula p
        group by p.idioma.nombre
        having count(p) >= :minimo
        order by p.idioma.nombre
        """, Long.class)
        .setParameter("minimo", 2L)
        .getResultList();

System.out.println("--- Conteo con parametro (>= 2) ---");
conteoConParametro.forEach(cant -> System.out.println("Cantidad: " + cant));

            idiomasGrupo.forEach(idioma -> {
                int idx = idiomasGrupo.indexOf(idioma);
                System.out.println("Idioma: " + idioma + " | Total: " + conteo.get(idx) + " | Tarifa maxima: " + tarifasMaximas.get(idx));
            });

            // 5. Escritura, setter confirmado, rollback y update HQL
            Pelicula nueva = new Pelicula();
            nueva.setTitulo("PRUEBA ALTA");
            nueva.setTarifa(new BigDecimal("1.99"));
            if (peli != null) {
                nueva.setIdioma(peli.getIdioma());
            }

            em.persist(nueva);
            em.flush();
            System.out.println("Alta -> ID: " + nueva.getId() + " | Titulo: " + nueva.getTitulo() + " | Tarifa: " + nueva.getTarifa());

            nueva.setTarifa(new BigDecimal("3.49"));
            em.flush();
            Pelicula leida = em.find(Pelicula.class, nueva.getId());
            System.out.println("Setter confirmado -> ID: " + leida.getId() + " | Titulo: " + leida.getTitulo() + " | Tarifa: " + leida.getTarifa());

            tx.rollback();
            System.out.println("Rollback hecho: cambios de la transaccion deshechos");

            EntityTransaction txUpdate = em.getTransaction();
            txUpdate.begin();
            int actualizadas = em.createQuery("""
                    update Pelicula p
                    set p.tarifa = :nuevaTarifa
                    where p.id = :idPeli
                    """)
                    .setParameter("nuevaTarifa", new BigDecimal("2.49"))
                    .setParameter("idPeli", id)
                    .executeUpdate();
            System.out.println("Update HQL -> Filas actualizadas: " + actualizadas);
            txUpdate.rollback();
        }
    }
}
