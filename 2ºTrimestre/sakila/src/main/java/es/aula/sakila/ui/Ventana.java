package es.aula.sakila.ui;

import es.aula.sakila.datos.CatalogoHibernate;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Ventana extends JFrame {

    public Ventana() {
        super("Editor de películas · Sakila");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        FormularioPeliculas formulario = new FormularioPeliculas(new CatalogoHibernate());
        setContentPane(formulario);
        pack();
        setLocationRelativeTo(null);

        formulario.iniciar();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Ventana().setVisible(true);
            }
        });
    }
}