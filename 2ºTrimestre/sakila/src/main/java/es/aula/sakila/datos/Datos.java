package es.aula.sakila.datos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Datos {

    public static class Opcion {
        private int id;
        private String descripcion;

        public Opcion(int id, String descripcion) {
            this.id = id;
            this.descripcion = descripcion;
        }

        public int getId() {
            return id;
        }

        public String getDescripcion() {
            return descripcion;
        }

        @Override
        public String toString() {
            return descripcion;
        }
    }

    public static class Fila {
        private int id;
        private String titulo;
        private String idioma;
        private BigDecimal tarifa;

        public Fila(int id, String titulo, String idioma, BigDecimal tarifa) {
            this.id = id;
            this.titulo = titulo;
            this.idioma = idioma;
            this.tarifa = tarifa;
        }

        public int getId() {
            return id;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getIdioma() {
            return idioma;
        }

        public BigDecimal getTarifa() {
            return tarifa;
        }
    }

    public static class Detalle {
        private int id;
        private String titulo;
        private String idioma;
        private BigDecimal tarifa;
        private int dias;
        private List<Opcion> categorias;

        public Detalle(int id, String titulo, String idioma, BigDecimal tarifa,
                       int dias, List<Opcion> categorias) {
            this.id = id;
            this.titulo = titulo;
            this.idioma = idioma;
            this.tarifa = tarifa;
            this.dias = dias;
            this.categorias = (categorias != null) ? categorias : new ArrayList<>();
        }

        public int getId() {
            return id;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getIdioma() {
            return idioma;
        }

        public BigDecimal getTarifa() {
            return tarifa;
        }

        public int getDias() {
            return dias;
        }

        public List<Opcion> getCategorias() {
            return categorias;
        }
    }

    public static class Cambios {
        private int peliculaId;
        private BigDecimal tarifa;
        private int dias;
        private Integer categoriaId;

        public Cambios(int peliculaId, BigDecimal tarifa, int dias, Integer categoriaId) {
            this.peliculaId = peliculaId;
            this.tarifa = tarifa;
            this.dias = dias;
            this.categoriaId = categoriaId;
        }

        public int getPeliculaId() {
            return peliculaId;
        }

        public BigDecimal getTarifa() {
            return tarifa;
        }

        public int getDias() {
            return dias;
        }

        public Integer getCategoriaId() {
            return categoriaId;
        }
    }
}