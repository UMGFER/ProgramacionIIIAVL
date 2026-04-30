package vista;

import modelo.*;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.*;
import javax.swing.Timer;

public class VentanaPrincipal extends JFrame{

    ArbolBinarioBusqueda arbol = new ArbolBinarioBusqueda();
    PanelArbol panel = new PanelArbol();

    JTextField campoId       = new JTextField(5);
    JTextField campoNombre   = new JTextField(12);
    JTextField campoDuracion = new JTextField(5);
    JTextField campoAutor    = new JTextField(10);
    JTextField campoAlbum    = new JTextField(10);
    JTextArea resultados = new JTextArea();

    JLabel infoAltura    = new JLabel("Altura: 0");
    JLabel infoNodos     = new JLabel("Nodos: 0");
    JLabel infoDesbalance = new JLabel("Nodo desbalanceado: Ninguno");
    JLabel infoFE        = new JLabel("Factor de equilibrio: 0");
    JLabel infoRotacion  = new JLabel("Rotación: Ninguna");

    public VentanaPrincipal(){

        setTitle("Sistema de Gestión de Canciones - Arbol AVL");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("SISTEMA DE GESTIÓN DE CANCIONES - ÁRBOL AVL", JLabel.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titulo, BorderLayout.NORTH);

        // Panel de controles
        JPanel controles = new JPanel(new GridLayout(3, 6, 6, 6));
        controles.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        controles.add(new JLabel("ID:"));
        controles.add(campoId);
        controles.add(new JLabel("Nombre:"));
        controles.add(campoNombre);
        controles.add(new JLabel("Duración (min):"));
        controles.add(campoDuracion);
        controles.add(new JLabel("Autor:"));
        controles.add(campoAutor);
        controles.add(new JLabel("Álbum:"));
        controles.add(campoAlbum);

        JButton btnInsertar  = new JButton("Insertar");
        JButton btnEliminar  = new JButton("Eliminar");
        JButton btnBuscarId  = new JButton("Buscar por ID");
        JButton btnBuscarNom = new JButton("Buscar por Nombre");
        JButton btnRecorrer  = new JButton("Animar Recorridos");
        JButton btnGuardar   = new JButton("Guardar Resultados");
        JButton btnCargarDatos = new JButton("Cargar Canciones del Parcial");

        controles.add(btnInsertar);
        controles.add(btnEliminar);
        controles.add(btnBuscarId);
        controles.add(btnBuscarNom);
        controles.add(btnRecorrer);
        controles.add(btnGuardar);
        controles.add(btnCargarDatos);

        add(controles, BorderLayout.SOUTH);
        add(panel, BorderLayout.CENTER);

        // Panel info AVL izquierda
        JPanel info = new JPanel(new GridLayout(5, 1, 4, 4));
        info.setBorder(BorderFactory.createTitledBorder("Info AVL"));
        info.add(infoAltura);
        info.add(infoNodos);
        info.add(infoDesbalance);
        info.add(infoFE);
        info.add(infoRotacion);
        add(info, BorderLayout.WEST);

        resultados.setEditable(false);
        resultados.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scroll = new JScrollPane(resultados);
        scroll.setPreferredSize(new Dimension(350, 0));
        add(scroll, BorderLayout.EAST);

        // ===== ACCIONES =====

        btnInsertar.addActionListener(e -> {
            try {
                int id         = Integer.parseInt(campoId.getText().trim());
                String nombre  = campoNombre.getText().trim();
                double duracion = Double.parseDouble(campoDuracion.getText().trim());
                String autor   = campoAutor.getText().trim();
                String album   = campoAlbum.getText().trim();

                Cancion c = new Cancion(id, nombre, duracion, autor, album);
                arbol.tipoRotacion = "Ninguna";
                arbol.nodoDesbalanceado = null;

                arbol.raiz = arbol.insertarAnimado(arbol.raiz, c);
                actualizar();

                Timer timer = new Timer(800, ev -> {
                    limpiarAnimacion(arbol.raiz);
                    panel.repaint();
                });
                timer.setRepeats(false);
                timer.start();

            } catch(Exception ex){
                JOptionPane.showMessageDialog(this, "Verifica que todos los campos sean válidos.");
            }
        });

        btnEliminar.addActionListener(e -> {
            try {
                int id = Integer.parseInt(campoId.getText().trim());
                arbol.raiz = arbol.eliminar(arbol.raiz, id);
                actualizar();
            } catch(Exception ex){
                JOptionPane.showMessageDialog(this, "Ingresa un ID válido.");
            }
        });

        btnBuscarId.addActionListener(e -> {
            try {
                int id = Integer.parseInt(campoId.getText().trim());
                Nodo encontrado = arbol.obtenerNodo(arbol.raiz, id);

                if(encontrado == null){
                    resultados.setText("Canción con ID " + id + " no encontrada.");
                } else {
                    int nivel = arbol.buscar(arbol.raiz, id, 0);
                    resultados.setText("=== BUSCAR POR ID ===\n"
                            + "Nivel encontrado: " + nivel + "\n\n"
                            + encontrado.cancion.toString());

                    encontrado.resaltado = true;
                    panel.repaint();

                    Timer timer = new Timer(1500, ev -> {
                        encontrado.resaltado = false;
                        panel.repaint();
                    });
                    timer.setRepeats(false);
                    timer.start();
                }
            } catch(Exception ex){
                JOptionPane.showMessageDialog(this, "Ingresa un ID válido.");
            }
        });

        btnBuscarNom.addActionListener(e -> {
            String nombre = campoNombre.getText().trim();
            if(nombre.isEmpty()){
                JOptionPane.showMessageDialog(this, "Ingresa un nombre para buscar.");
                return;
            }

            int[] nivelResultado = {-1};
            java.util.List<Nodo> resultado = new ArrayList<>();
            arbol.buscarPorNombre(arbol.raiz, nombre, 0, nivelResultado, resultado);

            if(resultado.isEmpty()){
                resultados.setText("Canción \"" + nombre + "\" no encontrada.");
            } else {
                Nodo encontrado = resultado.get(0);
                resultados.setText("=== BUSCAR POR NOMBRE ===\n"
                        + "Nivel encontrado: " + nivelResultado[0] + "\n\n"
                        + encontrado.cancion.toString());

                encontrado.resaltado = true;
                panel.repaint();

                Timer timer = new Timer(1500, ev -> {
                    encontrado.resaltado = false;
                    panel.repaint();
                });
                timer.setRepeats(false);
                timer.start();
            }
        });

        btnRecorrer.addActionListener(e -> {
            new Thread(() -> {
                try {
                    java.util.List<String> lista = new ArrayList<>();
                    java.util.List<Nodo> nodos = new ArrayList<>();

                    arbol.preOrden(arbol.raiz, lista);
                    arbol.preOrdenNodos(arbol.raiz, nodos);
                    resultados.setText("=== PRE-ORDEN ===\n");
                    for(String s : lista) resultados.append(s + "\n");
                    animarRecorrido(nodos);

                    Thread.sleep(2000);
                    lista.clear(); nodos.clear();

                    arbol.inOrden(arbol.raiz, lista);
                    arbol.inOrdenNodos(arbol.raiz, nodos);
                    resultados.append("\n=== IN-ORDEN ===\n");
                    for(String s : lista) resultados.append(s + "\n");
                    animarRecorrido(nodos);

                    Thread.sleep(2000);
                    lista.clear(); nodos.clear();

                    arbol.postOrden(arbol.raiz, lista);
                    arbol.postOrdenNodos(arbol.raiz, nodos);
                    resultados.append("\n=== POST-ORDEN ===\n");
                    for(String s : lista) resultados.append(s + "\n");
                    animarRecorrido(nodos);

                } catch(Exception ex){}
            }).start();
        });

        btnGuardar.addActionListener(e -> {
            JFileChooser selector = new JFileChooser();
            int op = selector.showSaveDialog(this);
            if(op == JFileChooser.APPROVE_OPTION){
                arbol.guardarResultados(selector.getSelectedFile(), resultados.getText());
            }
        });

        // Cargar las canciones del parcial automáticamente
        btnCargarDatos.addActionListener(e -> cargarCancionesParcial());

        // Cargar automáticamente al iniciar
        SwingUtilities.invokeLater(() -> cargarCancionesParcial());
    }

    private void cargarCancionesParcial(){

        arbol = new ArbolBinarioBusqueda();

        Cancion[] canciones = {
            new Cancion(30, "Imagine",                    3.1, "John Lennon", "Imagine"),
            new Cancion(20, "Hey Jude",                   4.2, "The Beatles", "Hey Jude"),
            new Cancion(40, "Let It Be",                  3.9, "The Beatles", "Let it Be"),
            new Cancion(10, "Yesterday",                  2.3, "The Beatles", "Help!"),
            new Cancion(25, "Bohemian Rhapsody",          5.5, "Queen",       "Opera"),
            new Cancion(50, "Another One Bites the Dust", 3.5, "Queen",       "The Game"),
            new Cancion(5,  "Smooth",                     4.3, "Santana",     "Supernatural"),
            new Cancion(15, "Shape of You",               3.8, "Ed Sheeran",  "Divide"),
            new Cancion(27, "Hotel California",           6.3, "Eagles",      "Hotel California")
        };

        StringBuilder log = new StringBuilder("=== CANCIONES INSERTADAS ===\n");

        for(Cancion c : canciones){
            arbol.tipoRotacion = "Ninguna";
            arbol.nodoDesbalanceado = null;
            arbol.raiz = arbol.insertar(arbol.raiz, c);
            log.append("ID:").append(c.id).append(" - ").append(c.nombre)
               .append(" -> Rotación: ").append(arbol.tipoRotacion).append("\n");
        }

        log.append("\n=== IN-ORDEN (orden por ID) ===\n");
        java.util.List<String> inorden = new ArrayList<>();
        arbol.inOrden(arbol.raiz, inorden);
        for(String s : inorden) log.append(s).append("\n");

        resultados.setText(log.toString());
        actualizar();
    }

    private void actualizar(){
        panel.setRaiz(arbol.raiz);

        int altura = arbol.altura(arbol.raiz);
        int nodos  = arbol.contarNodos(arbol.raiz);

        infoAltura.setText("Altura: " + altura);
        infoNodos.setText("Nodos: " + nodos);

        if(arbol.nodoDesbalanceado != null){
            infoDesbalance.setText("Nodo desbalanceado: ID " + arbol.nodoDesbalanceado.cancion.id);
            infoFE.setText("Factor de equilibrio: " + arbol.ultimoFE);
            infoRotacion.setText("Rotación: " + arbol.tipoRotacion);
        } else {
            infoDesbalance.setText("Nodo desbalanceado: Ninguno");
            infoFE.setText("Factor de equilibrio: 0");
            infoRotacion.setText("Rotación: Ninguna");
        }
    }

    private void limpiarAnimacion(Nodo nodo){
        if(nodo == null) return;
        nodo.animado = false;
        limpiarAnimacion(nodo.izquierdo);
        limpiarAnimacion(nodo.derecho);
    }

    private void animarRecorrido(java.util.List<Nodo> nodos){
        try {
            for(Nodo n : nodos){
                n.recorrido = true;
                panel.repaint();
                Thread.sleep(600);
                n.recorrido = false;
            }
            panel.repaint();
        } catch(Exception e){}
    }
}
