/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package binarios_lab8;

import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 *
 * @author kyomii
 */
public class Ventana_p extends javax.swing.JFrame {
    
    private static final File CARPETA_CANCIONES = new File("canciones");
    private static final int LADO_PORTADA = 166;
    private static final String TEXTO_SIN_CANCION = "Sin canción seleccionada";
    private static final String[] GENEROS_COMUNES = {
        "Pop", "Rock", "Hip-Hop", "Rap", "R&B", "Reggaetón", "Salsa", "Bachata",
        "Merengue", "Cumbia", "Jazz", "Blues", "Electrónica", "Clásica", "Country",
        "Metal", "Alternativa", "Soundtrack", "Sin género", "Otro"
    };

    private static final Color FONDO = new Color(246, 247, 251);
    private static final Color TEXTO = new Color(32, 36, 48);
    private static final Color TEXTO_SUAVE = new Color(110, 116, 132);
    private static final Color ACENTO = new Color(54, 116, 246);
    private static final Color VERDE = new Color(40, 160, 105);
    private static final Color AMBAR = new Color(232, 158, 42);
    private static final Color ROJO = new Color(214, 82, 82);
    private static final Color INACTIVO = new Color(224, 227, 234);
    private static final Color BORDE = new Color(219, 223, 231);
    private static final Color FILA_ALTERNA = new Color(247, 248, 252);

    private final Reproductor reproductor = new Reproductor();
    private final List<Cancion> canciones = new ArrayList<>();
    private final DefaultTableModel modeloLista = new DefaultTableModel(
            new Object[]{"Título", "Artista", "Género", "Duración"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tablaCanciones = new JTable(modeloLista);
    private final Timer temporizador;

    private Cancion actual;
    private boolean actualizandoLista;

    /**
     * Creates new form Ventana_p
     */
    public Ventana_p() {
        initComponents();
        configurarInterfaz();
        configurarEventos();
        mostrarCancion(null);

        pack();
        setSize(Math.max(getWidth(), 820), Math.max(getHeight(), 520));
        setMinimumSize(new Dimension(700, 430));
        setLocationRelativeTo(null);

        temporizador = new Timer(200, e -> actualizarEstado());
        temporizador.start();
    }

    private void configurarInterfaz() {
        setTitle("Reproductor de Música");
        getContentPane().setBackground(FONDO);

        btn_play.setText("▶");
        btn_pause.setText("II");
        btn_stop.setText("■");
        Font fuenteBotones = new Font("Segoe UI Symbol", Font.BOLD, 16);
        btn_play.setFont(fuenteBotones);
        btn_pause.setFont(fuenteBotones);
        btn_stop.setFont(fuenteBotones);
        btn_play.setToolTipText("Play / reanudar");
        btn_pause.setToolTipText("Pausa");
        btn_stop.setToolTipText("Detener");

        btn_add.setText("Agregar");
        btn_delete.setText("Eliminar");
        btn_add.setToolTipText("Agregar canciones MP3");
        btn_delete.setToolTipText("Quitar la canción seleccionada de la lista");

        estilizarBoton(btn_play, VERDE, Color.WHITE);
        estilizarBoton(btn_pause, INACTIVO, TEXTO_SUAVE);
        estilizarBoton(btn_stop, INACTIVO, TEXTO_SUAVE);
        estilizarBoton(btn_add, new Color(230, 238, 255), ACENTO);
        estilizarBoton(btn_delete, new Color(252, 236, 236), new Color(190, 72, 72));

        btn_pause.setEnabled(false);
        btn_stop.setEnabled(false);

        imgcan.setHorizontalAlignment(SwingConstants.CENTER);
        imgcan.setVerticalAlignment(SwingConstants.CENTER);
        imgcan.setOpaque(true);
        imgcan.setBackground(new Color(35, 39, 51));
        imgcan.setForeground(Color.WHITE);
        imgcan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 76, 94), 1, true),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        imgcan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        imgcan.setToolTipText("Seleccione una canción para asignarle una imagen");

        txt_nomcan.setFont(new Font("Segoe UI", Font.BOLD, 17));
        txt_nomcan.setForeground(TEXTO);
        txt_nomcan.setText(TEXTO_SIN_CANCION);

        txt_artista.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txt_artista.setForeground(TEXTO_SUAVE);
        txt_artista.setText(" ");

        txt_duracion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txt_duracion.setForeground(TEXTO_SUAVE);
        txt_duracion.setHorizontalAlignment(SwingConstants.LEFT);
        txt_duracion.setText("0:00");
        txt_duracion.setToolTipText("Duración total");

        txt_cant_can.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txt_cant_can.setForeground(ACENTO);
        txt_cant_can.setHorizontalAlignment(SwingConstants.CENTER);
        txt_cant_can.setToolTipText("Canciones en la lista");
        actualizarCantidad();

        configurarTabla();
        configurarProgreso();
    }

    private void configurarTabla() {
        jScrollPane2.setViewportView(tablaCanciones);
        jScrollPane2.setBorder(BorderFactory.createLineBorder(BORDE, 1, true));
        jScrollPane2.getViewport().setBackground(Color.WHITE);

        tablaCanciones.setRowHeight(27);
        tablaCanciones.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaCanciones.setShowVerticalLines(false);
        tablaCanciones.setShowHorizontalLines(true);
        tablaCanciones.setGridColor(new Color(235, 237, 243));
        tablaCanciones.setIntercellSpacing(new Dimension(0, 1));
        tablaCanciones.setSelectionBackground(new Color(206, 224, 255));
        tablaCanciones.setSelectionForeground(TEXTO);
        tablaCanciones.setFillsViewportHeight(true);
        tablaCanciones.setRowSelectionAllowed(true);
        tablaCanciones.setColumnSelectionAllowed(false);
        tablaCanciones.setPreferredScrollableViewportSize(new Dimension(520, 260));

        int[] anchos = {220, 150, 100, 70};
        for (int i = 0; i < anchos.length; i++) {
            tablaCanciones.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        DefaultTableCellRenderer celdas = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor,
                    boolean seleccionada, boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(columna == 3 ? SwingConstants.CENTER : SwingConstants.LEFT);
                if (!seleccionada) {
                    setBackground(fila % 2 == 0 ? Color.WHITE : FILA_ALTERNA);
                    setForeground(TEXTO);
                }
                return this;
            }
        };
        for (int i = 0; i < 4; i++) {
            tablaCanciones.getColumnModel().getColumn(i).setCellRenderer(celdas);
        }

        JTableHeader cabecera = tablaCanciones.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setPreferredSize(new Dimension(0, 30));
        cabecera.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor,
                    boolean seleccionada, boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
                setOpaque(true);
                setBackground(new Color(237, 240, 248));
                setForeground(new Color(80, 86, 100));
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setHorizontalAlignment(columna == 3 ? SwingConstants.CENTER : SwingConstants.LEFT);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)));
                return this;
            }
        });
    }

    private void configurarProgreso() {
        jProgressBar1.setMinimum(0);
        jProgressBar1.setMaximum(1000);
        jProgressBar1.setValue(0);
        jProgressBar1.setOpaque(false);
        jProgressBar1.setBorder(BorderFactory.createEmptyBorder());
        jProgressBar1.setUI(new BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, JComponent c) {
                int ancho = Math.max(0, c.getWidth() - 20);
                int alto = Math.min(10, Math.max(2, c.getHeight() - 2));
                int x = 10;
                int y = (c.getHeight() - alto) / 2;
                double porcentaje = progressBar.getPercentComplete();
                if (porcentaje < 0) {
                    porcentaje = 0;
                }
                int avance = (int) Math.round(ancho * porcentaje);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(229, 232, 240));
                g2.fillRoundRect(x, y, ancho, alto, alto, alto);
                if (avance > 0) {
                    g2.setColor(ACENTO);
                    g2.fillRoundRect(x, y, avance, alto, alto, alto);
                }
                g2.dispose();
            }

            @Override
            protected void paintIndeterminate(Graphics g, JComponent c) {
                paintDeterminate(g, c);
            }
        });
    }

    private static void estilizarBoton(AbstractButton boton, Color fondo, Color texto) {
        boton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        boton.setBackground(fondo);
        boton.setForeground(texto);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(true);
        boton.setOpaque(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setRolloverEnabled(false);
    }

    private void configurarEventos() {
        btn_play.addActionListener(e -> reproducirSeleccionada());
        btn_pause.addActionListener(e -> reproductor.pausar());
        btn_stop.addActionListener(e -> reproductor.detener());

        tablaCanciones.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !actualizandoLista) {
                seleccionarDesdeLista();
            }
        });

        imgcan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (actual == null) {
                    mostrarAviso("Seleccione una canción para asignarle una imagen.");
                    return;
                }

                Image imagen = elegirImagen(actual.getArchivo().getParentFile());
                if (imagen == null) {
                    return;
                }

                actual.setImagen(imagen);
                imgcan.setText("");
                imgcan.setIcon(escalarImagen(imagen));
                imgcan.setToolTipText("Haz clic para cambiar la imagen");
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btn_play = new javax.swing.JButton();
        btn_pause = new javax.swing.JButton();
        btn_stop = new javax.swing.JButton();
        imgcan = new javax.swing.JLabel();
        txt_nomcan = new javax.swing.JLabel();
        btn_add = new javax.swing.JButton();
        btn_delete = new javax.swing.JButton();
        txt_artista = new javax.swing.JLabel();
        jProgressBar1 = new javax.swing.JProgressBar();
        txt_duracion = new javax.swing.JLabel();
        txt_cant_can = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jList2 = new javax.swing.JList<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        txt_nomcan.setText("jLabel2");

        btn_add.addActionListener(this::btn_addActionPerformed);

        btn_delete.addActionListener(this::btn_deleteActionPerformed);

        txt_artista.setText("jLabel2");

        txt_duracion.setText("jLabel4");

        txt_cant_can.setText("jLabel1");

        jList2.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane2.setViewportView(jList2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(imgcan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txt_nomcan, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(txt_artista, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btn_add, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_delete, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txt_cant_can, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(17, 17, 17))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(txt_duracion, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(144, 144, 144)
                        .addComponent(btn_pause, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_play, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_stop, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 206, Short.MAX_VALUE))
                    .addComponent(jProgressBar1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(imgcan, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txt_nomcan, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txt_artista, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(13, 13, 13)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(btn_add, javax.swing.GroupLayout.DEFAULT_SIZE, 32, Short.MAX_VALUE)
                                    .addComponent(btn_delete, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addComponent(txt_cant_can, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane2)))
                .addGap(30, 30, 30)
                .addComponent(jProgressBar1, javax.swing.GroupLayout.DEFAULT_SIZE, 6, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_stop, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_pause, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_play, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_duracion))
                .addGap(12, 12, 12))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_addActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_addActionPerformed
        agregarCanciones();
    }//GEN-LAST:event_btn_addActionPerformed

    private void btn_deleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_deleteActionPerformed
        eliminarCancion();
    }//GEN-LAST:event_btn_deleteActionPerformed

    private void agregarCanciones() {
        if (!CARPETA_CANCIONES.exists()) {
            CARPETA_CANCIONES.mkdirs();
        }

        JFileChooser selector = new JFileChooser(CARPETA_CANCIONES);
        selector.setDialogTitle("Seleccionar canciones MP3");
        selector.setMultiSelectionEnabled(true);
        selector.setFileFilter(new FileNameExtensionFilter("Archivos MP3 (*.mp3)", "mp3"));

        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File[] elegidos = selector.getSelectedFiles();
        if (elegidos == null || elegidos.length == 0) {
            return;
        }

        int primerIndice = canciones.size();
        int agregadas = 0;
        try {
            for (File archivo : elegidos) {
                if (yaEstaEnLista(archivo)) {
                    continue;
                }
                try {
                    setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                    Cancion cancion;
                    try {
                        cancion = Cancion.cargar(archivo);
                    } finally {
                        setCursor(Cursor.getDefaultCursor());
                    }

                    String genero = pedirGenero(cancion);
                    if (genero == null) {
                        continue;
                    }
                    cancion.setGenero(genero);

                    Image portada = elegirImagen(archivo.getParentFile());
                    if (portada != null) {
                        cancion.setImagen(portada);
                    }

                    canciones.add(cancion);
                    modeloLista.addRow(new Object[]{
                        cancion.getTitulo(),
                        cancion.getArtista(),
                        cancion.getGenero(),
                        Cancion.formatearDuracion(cancion.getDuracionMs())
                    });
                    agregadas++;
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "No se pudo agregar:\n" + archivo.getName() + "\n\n" + ex.getMessage(),
                            "Archivo no válido",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }

        if (agregadas > 0) {
            if (actual == null) {
                actualizandoLista = true;
                tablaCanciones.setRowSelectionInterval(primerIndice, primerIndice);
                actualizandoLista = false;
                mostrarCancion(canciones.get(primerIndice));
            }
            actualizarCantidad();
        }
    }

    private String pedirGenero(Cancion cancion) {
        JComboBox<String> combo = new JComboBox<>(GENEROS_COMUNES);
        combo.setEditable(true);
        combo.setSelectedItem(cancion.getGenero());

        JLabel titulo = new JLabel("Género para: " + cancion.getTitulo());
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel ayuda = new JLabel("Elige una opción o escribe otro género.");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        ayuda.setForeground(TEXTO_SUAVE);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 2, 6));
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);
        panel.add(ayuda, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(combo::requestFocusInWindow);

        int respuesta = JOptionPane.showConfirmDialog(this, panel, "Asignar género",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return null;
        }

        Object valor = combo.getEditor().getItem();
        return valor == null ? "" : valor.toString().trim();
    }

    private boolean yaEstaEnLista(File archivo) {
        String ruta = archivo.getAbsolutePath();
        for (Cancion cancion : canciones) {
            if (cancion.getArchivo().getAbsolutePath().equalsIgnoreCase(ruta)) {
                return true;
            }
        }
        return false;
    }

    private void seleccionarDesdeLista() {
        int fila = tablaCanciones.getSelectedRow();
        if (fila < 0 || fila >= canciones.size()) {
            return;
        }
        Cancion cancion = canciones.get(fila);
        if (cancion == actual) {
            return;
        }
        reproductor.detener();
        mostrarCancion(cancion);
    }

    private void reproducirSeleccionada() {
        int fila = tablaCanciones.getSelectedRow();
        if (fila < 0 || fila >= canciones.size()) {
            mostrarAviso("Agregue o seleccione una canción primero.");
            return;
        }
        Cancion cancion = canciones.get(fila);
        if (cancion != actual) {
            reproductor.detener();
            mostrarCancion(cancion);
        }
        reproductor.reproducir(cancion.getArchivo());
    }

    private void eliminarCancion() {
        int fila = tablaCanciones.getSelectedRow();
        if (fila < 0 || fila >= canciones.size()) {
            mostrarAviso("Seleccione la canción que desea eliminar.");
            return;
        }

        Cancion cancion = canciones.get(fila);
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar \"" + cancion.getTitulo() + "\" de la lista?\n"
                + "(El archivo MP3 no se borra de la computadora).",
                "Eliminar canción",
                JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        boolean eraLaActual = cancion == actual;
        if (eraLaActual) {
            reproductor.detener();
        }

        actualizandoLista = true;
        canciones.remove(fila);
        modeloLista.removeRow(fila);
        actualizandoLista = false;

        if (eraLaActual) {
            mostrarCancion(null);
            actualizandoLista = true;
            tablaCanciones.clearSelection();
            actualizandoLista = false;
            if (!canciones.isEmpty()) {
                int nuevaFila = Math.min(fila, canciones.size() - 1);
                actualizandoLista = true;
                tablaCanciones.setRowSelectionInterval(nuevaFila, nuevaFila);
                actualizandoLista = false;
                mostrarCancion(canciones.get(nuevaFila));
            }
        } else {
            int posicionActual = canciones.indexOf(actual);
            if (posicionActual >= 0) {
                actualizandoLista = true;
                tablaCanciones.setRowSelectionInterval(posicionActual, posicionActual);
                actualizandoLista = false;
            }
        }

        actualizarCantidad();
    }

    private void mostrarCancion(Cancion cancion) {
        actual = cancion;

        if (cancion == null) {
            txt_nomcan.setText(TEXTO_SIN_CANCION);
            txt_nomcan.setToolTipText(null);
            txt_artista.setText(" ");
            txt_artista.setToolTipText(null);
            txt_duracion.setText("0:00");
            txt_duracion.setToolTipText("Duración total");
            imgcan.setIcon(null);
            imgcan.setFont(new Font("Segoe UI", Font.BOLD, 13));
            imgcan.setText("Sin portada");
            imgcan.setToolTipText("Seleccione una canción para asignarle una imagen");
            jProgressBar1.setValue(0);
            jProgressBar1.setToolTipText(null);
            return;
        }

        txt_nomcan.setText(cancion.getTitulo());
        txt_nomcan.setToolTipText(cancion.getTitulo() + " - " + cancion.getArtista());
        txt_artista.setText(cancion.getArtista() + "  ·  " + cancion.getGenero());
        txt_artista.setToolTipText("Artista: " + cancion.getArtista()
                + " | Género: " + cancion.getGenero());
        txt_duracion.setText(Cancion.formatearDuracion(cancion.getDuracionMs()));
        txt_duracion.setToolTipText("Duración total: "
                + Cancion.formatearDuracion(cancion.getDuracionMs()));
        jProgressBar1.setValue(0);
        jProgressBar1.setToolTipText("0:00 / "
                + Cancion.formatearDuracion(cancion.getDuracionMs()));
        if (cancion.getImagen() != null) {
            imgcan.setText("");
            imgcan.setIcon(escalarImagen(cancion.getImagen()));
            imgcan.setToolTipText("Haz clic para cambiar la imagen");
        } else {
            imgcan.setIcon(null);
            imgcan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            imgcan.setText("<html><center>Sin portada<br><font size=\"2\">clic para asignar</font></center></html>");
            imgcan.setToolTipText("Haz clic para asignar una imagen");
        }
    }

    private void actualizarEstado() {
        String mensajeError = reproductor.consumirError();
        if (mensajeError != null) {
            JOptionPane.showMessageDialog(this, mensajeError,
                    "Error de reproducción", JOptionPane.ERROR_MESSAGE);
        }

        if (actual != null) {
            long total = actual.getDuracionMs();
            long posicion = (long) reproductor.getPosicionMs();
            if (posicion < 0) {
                posicion = 0;
            }
            if (total > 0 && posicion > total) {
                posicion = total;
            }
            jProgressBar1.setValue(total > 0
                    ? (int) Math.min(1000, posicion * 1000 / total)
                    : 0);
            jProgressBar1.setToolTipText((reproductor.estaPausado() ? "PAUSA - " : "")
                    + Cancion.formatearDuracion(posicion) + " / "
                    + Cancion.formatearDuracion(total));
        }

        boolean activo = reproductor.estaActivo();
        boolean pausado = reproductor.estaPausado();

        btn_pause.setEnabled(activo && !pausado);
        btn_stop.setEnabled(activo);
        btn_pause.setBackground(btn_pause.isEnabled() ? AMBAR : INACTIVO);
        btn_pause.setForeground(btn_pause.isEnabled() ? Color.WHITE : TEXTO_SUAVE);
        btn_stop.setBackground(btn_stop.isEnabled() ? ROJO : INACTIVO);
        btn_stop.setForeground(btn_stop.isEnabled() ? Color.WHITE : TEXTO_SUAVE);
    }

    private void actualizarCantidad() {
        int cantidad = canciones.size();
        txt_cant_can.setText(cantidad + (cantidad == 1 ? " canción" : " canciones"));
    }

    private Image elegirImagen(File carpeta) {
        JFileChooser selector = new JFileChooser(carpeta);
        selector.setDialogTitle("Seleccionar imagen de portada");
        selector.setFileFilter(new FileNameExtensionFilter(
                "Imágenes (*.jpg, *.jpeg, *.png, *.gif, *.bmp)",
                "jpg", "jpeg", "png", "gif", "bmp"));

        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        try {
            Image imagen = javax.imageio.ImageIO.read(selector.getSelectedFile());
            if (imagen == null) {
                JOptionPane.showMessageDialog(this,
                        "El archivo seleccionado no es una imagen válida.",
                        "Imagen no válida", JOptionPane.WARNING_MESSAGE);
            }
            return imagen;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo cargar la imagen:\n" + ex.getMessage(),
                    "Imagen no válida", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.INFORMATION_MESSAGE);
    }

    private static javax.swing.ImageIcon escalarImagen(Image original) {
        int ancho = original.getWidth(null);
        int alto = original.getHeight(null);
        if (ancho <= 0 || alto <= 0) {
            return null;
        }
        double factor = Math.min((double) LADO_PORTADA / ancho, (double) LADO_PORTADA / alto);
        int nuevoAncho = Math.max(1, (int) Math.round(ancho * factor));
        int nuevoAlto = Math.max(1, (int) Math.round(alto * factor));
        return new javax.swing.ImageIcon(
                original.getScaledInstance(nuevoAncho, nuevoAlto, Image.SCALE_SMOOTH));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_add;
    private javax.swing.JButton btn_delete;
    private javax.swing.JButton btn_pause;
    private javax.swing.JButton btn_play;
    private javax.swing.JButton btn_stop;
    private javax.swing.JLabel imgcan;
    private javax.swing.JList<String> jList2;
    private javax.swing.JProgressBar jProgressBar1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel txt_artista;
    private javax.swing.JLabel txt_cant_can;
    private javax.swing.JLabel txt_duracion;
    private javax.swing.JLabel txt_nomcan;
    // End of variables declaration//GEN-END:variables
}
