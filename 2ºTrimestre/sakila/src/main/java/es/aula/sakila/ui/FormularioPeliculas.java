package es.aula.sakila.ui;

import es.aula.sakila.datos.Catalogo;
import es.aula.sakila.datos.Datos.Cambios;
import es.aula.sakila.datos.Datos.Detalle;
import es.aula.sakila.datos.Datos.Fila;
import es.aula.sakila.datos.Datos.Opcion;
import es.aula.sakila.datos.Validacion;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Formulario de la práctica de Sakila.
 *
 * Esta clase dibuja la pantalla y responde a sus botones.
 * Las consultas y las transacciones se realizan en CatalogoHibernate.
 *
 * Para leerla: constructor -> crearPantalla -> conectarBotones -> iniciar.
 * Después, sigue buscarPeliculas, cargarSeleccion y guardarCambios.
 */
public class FormularioPeliculas extends JPanel {

    // Objeto al que pedimos consultar o guardar en la base de datos.
    // Se recibe en el constructor; el formulario no crea conexiones JDBC.
    private final Catalogo catalogo;

    // Datos de la película que estamos editando. null significa ninguna.
    private Detalle peliculaSeleccionada;

    // Desplegable superior: elige qué películas se muestran en la tabla.
    private final JComboBox<Opcion> filtroCategorias = new JComboBox<>();

    // Desplegable del formulario: categoría que queremos añadir al guardar.
    private final JComboBox<Opcion> categoriaParaAnadir = new JComboBox<>();

    private final JTextField campoTitulo = new JTextField();
    private final JTextField campoIdioma = new JTextField();
    private final JTextField campoTarifa = new JTextField();

    // Valor inicial 1, mínimo 1, máximo 30 y avance de uno en uno.
    private final JSpinner campoDias = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));

    // El modelo guarda los elementos; la JList los dibuja en pantalla.
    private final DefaultListModel<Opcion> modeloCategorias = new DefaultListModel<>();
    private final JList<Opcion> listaCategorias = new JList<>(modeloCategorias);

    // Cada fila de este modelo contiene: ID, título, idioma y tarifa.
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[] { "ID", "Título", "Idioma", "Tarifa" }, 0);
    private final JTable tablaPeliculas = new JTable(modeloTabla);

    private final JButton botonBuscar = new JButton("Buscar");
    private final JButton botonGuardar = new JButton("Guardar");
    private final JButton botonCancelar = new JButton("Cancelar");
    private final JButton botonRecargar = new JButton("Recargar");
    private final JLabel mensaje = new JLabel("Selecciona una película.");

    public FormularioPeliculas(Catalogo catalogo) {
        this.catalogo = catalogo;
        crearPantalla();
        conectarBotones();
        permitirEdicion(false);
    }

    /** Coloca los componentes. Aquí no se consulta la base de datos. */
    private void crearPantalla() {
        // BorderLayout divide la pantalla en norte, centro y sur.
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Arriba: filtro de categoría y botón Buscar.
        JPanel panelBusqueda = new JPanel();
        panelBusqueda.add(new JLabel("Categoría:"));
        panelBusqueda.add(filtroCategorias);
        panelBusqueda.add(botonBuscar);
        add(panelBusqueda, BorderLayout.NORTH);

        // La tabla solo sirve para seleccionar; se edita en los campos.
        tablaPeliculas.setDefaultEditor(Object.class, null);
        tablaPeliculas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaPeliculas.setRowHeight(25);

        campoTitulo.setEditable(false);
        campoIdioma.setEditable(false);
        listaCategorias.setVisibleRowCount(3);

        // GridLayout coloca los componentes en 6 filas y 2 columnas:
        // una etiqueta a la izquierda y su campo a la derecha.
        JPanel panelCampos = new JPanel(new GridLayout(6, 2, 8, 8));
        panelCampos.add(new JLabel("Película:"));
        panelCampos.add(campoTitulo);
        panelCampos.add(new JLabel("Idioma:"));
        panelCampos.add(campoIdioma);
        panelCampos.add(new JLabel("Tarifa (€):"));
        panelCampos.add(campoTarifa);
        panelCampos.add(new JLabel("Duración (días):"));
        panelCampos.add(campoDias);
        panelCampos.add(new JLabel("Categorías actuales:"));
        panelCampos.add(new JScrollPane(listaCategorias));
        panelCampos.add(new JLabel("Añadir categoría:"));
        panelCampos.add(categoriaParaAnadir);

        JPanel panelBotones = new JPanel();
        panelBotones.add(botonGuardar);
        panelBotones.add(botonCancelar);
        panelBotones.add(botonRecargar);

        JPanel panelEdicion = new JPanel(new BorderLayout(8, 8));
        panelEdicion.setBorder(
                BorderFactory.createTitledBorder("Condiciones de alquiler"));
        // Colocamos los campos arriba para que no se estiren en altura.
        panelEdicion.add(panelCampos, BorderLayout.NORTH);
        panelEdicion.add(panelBotones, BorderLayout.SOUTH);

        // Centro: tabla a la izquierda y formulario a la derecha.
        JPanel panelCentral = new JPanel(new GridLayout(1, 2, 15, 0));
        panelCentral.add(new JScrollPane(tablaPeliculas));
        panelCentral.add(panelEdicion);
        add(panelCentral, BorderLayout.CENTER);

        // Abajo: mensajes de información o error.
        add(mensaje, BorderLayout.SOUTH);
    }

    /** Asocia cada clic con un método de esta clase. */
    private void conectarBotones() {
        botonBuscar.addActionListener(e -> buscarPeliculas());
        botonGuardar.addActionListener(e -> guardarCambios());

        // Ambos botones recuperan los valores guardados en la base.
        // Cancelar descarta la edición pendiente; no deshace un commit.
        botonCancelar.addActionListener(e -> cargarSeleccion());
        botonRecargar.addActionListener(e -> cargarSeleccion());

        // Cambiar la fila seleccionada carga el detalle de esa película.
        tablaPeliculas.getSelectionModel().addListSelectionListener(e -> {
            // La selección puede producir varios avisos. Atendemos el final.
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });
    }

    /** Ventana llama a este método después de construir el formulario. */
    public void iniciar() {
        try {
            List<Opcion> categorias = catalogo.listarCategorias();
            filtroCategorias.removeAllItems();
            categoriaParaAnadir.removeAllItems();

            // El ID 0 representa una opción del formulario, no una fila de BD.
            filtroCategorias.addItem(new Opcion(0, "Todas"));
            categoriaParaAnadir.addItem(new Opcion(0, "No añadir"));

            for (Opcion categoria : categorias) {
                filtroCategorias.addItem(categoria);
                categoriaParaAnadir.addItem(categoria);
            }
            buscarPeliculas();
        } catch (RuntimeException e) {
            mostrarError(e.getMessage());
        }
    }

    /** Lee el filtro, consulta las películas y rellena la tabla. */
    private void buscarPeliculas() {
        Opcion categoria = (Opcion) filtroCategorias.getSelectedItem();
        Integer categoriaId = null; // null significa buscar todas.

        if (categoria != null && categoria.getId() != 0) {
            categoriaId = categoria.getId();
        }

        try {
            List<Fila> peliculas = catalogo.buscar(categoriaId);
            limpiarFormulario();
            modeloTabla.setRowCount(0); // Quita las filas de la búsqueda anterior.

            for (Fila pelicula : peliculas) {
                modeloTabla.addRow(new Object[] {
                        pelicula.getId(),
                        pelicula.getTitulo(),
                        pelicula.getIdioma(),
                        pelicula.getTarifa()
                });
            }
            mensaje.setText(peliculas.size() + " películas encontradas.");
        } catch (RuntimeException e) {
            mostrarError(e.getMessage());
        }
    }

    /** Recupera de la base la película de la fila seleccionada. */
    private void cargarSeleccion() {
        int fila = tablaPeliculas.getSelectedRow();
        if (fila == -1) { // La tabla no tiene una fila seleccionada.
            limpiarFormulario();
            return;
        }

        // La primera columna (posición 0) contiene el ID de la película.
        // No hemos añadido ordenación de filas: fila y modelo coinciden.
        int peliculaId = (Integer) modeloTabla.getValueAt(fila, 0);

        try {
            Detalle detalle = catalogo.cargar(peliculaId);
            mostrarPelicula(detalle);
            mensaje.setText("Datos recuperados de la base de datos.");
        } catch (RuntimeException e) {
            limpiarFormulario();
            mostrarError(e.getMessage());
        }
    }

    /** Copia los datos recibidos a los componentes Swing. */
    private void mostrarPelicula(Detalle pelicula) {
        peliculaSeleccionada = pelicula;
        campoTitulo.setText(pelicula.getId() + " - " + pelicula.getTitulo());
        campoIdioma.setText(pelicula.getIdioma());
        campoTarifa.setText(pelicula.getTarifa().toPlainString());
        campoDias.setValue(pelicula.getDias());

        modeloCategorias.clear();
        for (Opcion categoria : pelicula.getCategorias()) {
            modeloCategorias.addElement(categoria);
        }
        categoriaParaAnadir.setSelectedIndex(0); // Volver a "No añadir".
        permitirEdicion(true);
    }

    /** Recoge los campos y pide guardar todos los cambios juntos. */
    private void guardarCambios() {
        if (peliculaSeleccionada == null) {
            return;
        }

        Cambios cambios;
        try {
            // Aceptamos que la tarifa se escriba con coma o con punto.
            String textoTarifa = campoTarifa.getText().trim().replace(',', '.');
            BigDecimal nuevaTarifa = new BigDecimal(textoTarifa);

            // Incorpora también los días escritos a mano en el JSpinner.
            campoDias.commitEdit();
            int nuevosDias = ((Number) campoDias.getValue()).intValue();

            Opcion categoria = (Opcion) categoriaParaAnadir.getSelectedItem();
            Integer categoriaId = null; // null significa no añadir categoría.
            if (categoria != null && categoria.getId() != 0) {
                categoriaId = categoria.getId();
            }

            // Cambios agrupa los valores que CatalogoHibernate debe guardar.
            cambios = new Cambios(peliculaSeleccionada.getId(),
                    nuevaTarifa, nuevosDias, categoriaId);
            Validacion.comprobar(cambios);
        } catch (NumberFormatException e) {
            mostrarError("Escribe una tarifa numérica.");
            return;
        } catch (ParseException e) {
            mostrarError("Escribe un número entero de días entre 1 y 30.");
            return;
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            // Este método se encarga de la transacción y del rollback.
            catalogo.guardar(cambios);
        } catch (RuntimeException e) {
            mostrarError(e.getMessage());
            return;
        }

        // Llegar aquí significa que el guardado terminó correctamente.
        // Actualizamos la tarifa de la fila que se estaba editando.
        int fila = tablaPeliculas.getSelectedRow();
        if (fila != -1) {
            modeloTabla.setValueAt(cambios.getTarifa(), fila, 3);
        }
        tablaPeliculas.clearSelection();
        limpiarFormulario();
        mensaje.setText("Cambios guardados. Selecciona la película para verlos.");
    }

    /** Vacía los campos y deja el formulario sin película seleccionada. */
    private void limpiarFormulario() {
        peliculaSeleccionada = null;
        campoTitulo.setText("");
        campoIdioma.setText("");
        campoTarifa.setText("");
        campoDias.setValue(1);
        modeloCategorias.clear();
        if (categoriaParaAnadir.getItemCount() > 0) {
            categoriaParaAnadir.setSelectedIndex(0);
        }
        permitirEdicion(false);
    }

    /** Solo permite editar cuando hay una película cargada. */
    private void permitirEdicion(boolean permitir) {
        campoTarifa.setEnabled(permitir);
        campoDias.setEnabled(permitir);
        categoriaParaAnadir.setEnabled(permitir);
        botonGuardar.setEnabled(permitir);
        botonCancelar.setEnabled(permitir);
        botonRecargar.setEnabled(permitir);
    }

    /** Presenta el error en la ventana. */
    private void mostrarError(String texto) {
        if (texto == null) {
            texto = "No se pudo completar la operación.";
        }
        mensaje.setText(texto);
        JOptionPane.showMessageDialog(this, texto,
                "Editor Sakila", JOptionPane.ERROR_MESSAGE);
    }
}