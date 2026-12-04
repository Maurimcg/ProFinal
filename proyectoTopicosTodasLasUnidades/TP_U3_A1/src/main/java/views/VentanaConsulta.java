package views;

import controller.AlumnoController;
import controller.CatalogoController;
import exception.AppException;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.Alumno;
import model.AlumnoResumen;
import model.Domicilio;
import model.ItemCatalogo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.swing.table.DefaultTableCellRenderer;

// Consulta de alumnos activos, filtros, acciones de tabla y reportes.
public class VentanaConsulta extends javax.swing.JFrame
{

    private AlumnoController controllerConsulta;
    private static final Logger log = LoggerFactory.getLogger(VentanaConsulta.class);

    public VentanaConsulta(AlumnoController controller)
    {
        initComponents();
        jLabel13.setIcon(EstiloVentanas.icono("s3.png", 48));
        setTitle("Consulta de alumnos");

        controllerConsulta = controller;
        configurarFiltros();
        jTableAlumnos.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        jTableAlumnos.getTableHeader().setReorderingAllowed(false);
        int[] anchos = {115, 250, 250, 80, 85, 80, 70, 75, 230, 100, 150};
        for (int i = 0; i < anchos.length; i++)
            jTableAlumnos.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        limpiarResultados();
        permiteClickEnTabla();
        configurarIconosTabla();
        configurarMenuPestañas();
        configurarPresentacion();
        cargarCatalogo();
    }


    // Al cambiar cualquier filtro se invalida el reporte anterior.
    private void configurarFiltros() {
        for (javax.swing.JComboBox<?> combo : new javax.swing.JComboBox<?>[]{jCbCarrera,jCbSemestre,filtroSexo,filtroEstado})
            combo.addActionListener(e -> limpiarResultados());
        javax.swing.event.DocumentListener escucha = new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { limpiarResultados(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { limpiarResultados(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { limpiarResultados(); }
        };
        for (javax.swing.JTextField campo : new javax.swing.JTextField[]{jTxtBusqueda,filtroPromedio})
            campo.getDocument().addDocumentListener(escucha);
        panelFiltros.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        jScrollPane1.setVerticalScrollBarPolicy(javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    }

    private void limpiarResultados() {
        ((javax.swing.table.DefaultTableModel) jTableAlumnos.getModel()).setRowCount(0);
        mostrarTabla();
        jButtonPdf.setEnabled(false);
        if (jButtonMostrar.isEnabled()) jLabelEstado.setText("Esperando consulta…");
    }

    private boolean contiene(String valor, String filtro) {
        return (valor == null ? "" : valor).toLowerCase(java.util.Locale.ROOT)
                .contains(filtro.trim().toLowerCase(java.util.Locale.ROOT));
    }

    private void configurarMenuPestañas()
    {
        jButtonConsulta.setOpaque(true);
        jButtonConsulta.setBackground(new java.awt.Color(46, 108, 181));
        jButtonConsulta.setForeground(java.awt.Color.WHITE);
        jButtonConsulta.setBorderPainted(false);
        jButtonConsulta.setFocusPainted(false);
        estiloBotonInactivo(jButtonInicio);
        estiloBotonInactivo(jButtonAlta);
    }

    private void estiloBotonInactivo(javax.swing.JButton boton)
    {
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setForeground(new java.awt.Color(245, 247, 250));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void permiteClickEnTabla()
    {
        jTableAlumnos.addMouseListener(new java.awt.event.MouseAdapter()
        {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt)
            {
                int fila = jTableAlumnos.rowAtPoint(evt.getPoint());
                int columna = jTableAlumnos.columnAtPoint(evt.getPoint());
                if (fila == -1 || columna == -1)
                {
                    return;
                }
                // Ignorar filas que contienen mensajes
                Object valor = jTableAlumnos.getValueAt(fila, 0);
                if (valor == null || !valor.toString().matches("\\d+"))
                {
                    return;
                }
                // Columna 5: Más informacion
                if (columna == 5)
                {
                    mostrarInfo(fila);
                } // Columna 6: Editar
                else if (columna == 6)
                {
                    editarAlumno(fila);
                } // Columa 7: Eliminar
                else if (columna == 7)
                {
                    eliminarAlumno(fila);
                }
            }
        });
    }

    // La carga de Oracle puede tardar; se utiliza un solo hilo secundario.
    private void cargarCatalogo()
    {
        CatalogoController catalogo = new CatalogoController();
        List<String> semestres = new ArrayList<>(catalogo.obtenerSemestres());
        semestres.set(0, "Todos los semestres");
        jCbSemestre.setModel(new javax.swing.DefaultComboBoxModel<>(semestres.toArray(new String[0])));
        jButtonMostrar.setEnabled(false);
        jCbCarrera.setEnabled(false);
        filtroSexo.setEnabled(false);
        filtroEstado.setEnabled(false);
        jLabelEstado.setText("Cargando catálogos…");
        Cargando.mostrar(this, "Cargando catálogos…");   // pantalla de carga mientras trabaja el hilo

        // Este hilo solo obtiene y prepara datos, sin tocar los componentes Swing.
        new Thread(() -> {
            try
            {
                List<ItemCatalogo> carreras = new ArrayList<>(catalogo.obtenerCarrera());
                carreras.set(0, new ItemCatalogo(0, "Todas las carreras"));
                List<ItemCatalogo> sexos = new ArrayList<>(catalogo.obtenerSexo());
                sexos.set(0, new ItemCatalogo(0, "Todos"));
                List<ItemCatalogo> estados = new ArrayList<>(catalogo.obtenerEstados());
                estados.set(0, new ItemCatalogo(0, "Todos"));

                // invokeLater devuelve el trabajo al EDT (Event Dispatch Thread),
                // que es el único hilo que debe actualizar los controles de Swing.
                SwingUtilities.invokeLater(() -> {
                    Cargando.ocultar(this);
                    if (!isDisplayable()) return; // La ventana pudo cerrarse durante la carga.
                    System.out.println("Se llenan los combos en el hilo: " + Thread.currentThread().getName());
                    jCbCarrera.setModel(new javax.swing.DefaultComboBoxModel<>(carreras.toArray(new ItemCatalogo[0])));
                    filtroSexo.setModel(new javax.swing.DefaultComboBoxModel<>(sexos.toArray(new ItemCatalogo[0])));
                    filtroEstado.setModel(new javax.swing.DefaultComboBoxModel<>(estados.toArray(new ItemCatalogo[0])));
                    jCbCarrera.setEnabled(true);
                    filtroSexo.setEnabled(true);
                    filtroEstado.setEnabled(true);
                    jButtonMostrar.setEnabled(true);
                    jLabelEstado.setText("Esperando consulta…");
                });
            } catch (AppException e)
            {
                log.error("Error al cargar los catálogos", e);
                // Los mensajes de error también pertenecen al EDT.
                SwingUtilities.invokeLater(() -> {
                    Cargando.ocultar(this);
                    if (!isDisplayable()) return;
                    jLabelEstado.setText("No se pudieron cargar los catálogos.");
                    JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "carga-catalogos").start();
    }

    // Sustituye los registros anteriores por los resultados de la consulta actual.
    public void cargarTabla(List<AlumnoResumen> alumnos)
    {
        mostrarTabla();
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) jTableAlumnos.getModel();
        modelo.setRowCount(0);
        agregarFila(modelo, alumnos);
        jButtonPdf.setEnabled(!alumnos.isEmpty());
        jLabelEstado.setText(alumnos.size() + " alumno(s) encontrado(s)");
    }

    private void agregarFila(javax.swing.table.DefaultTableModel modelo, List<AlumnoResumen> alumnos)
    {
        for (AlumnoResumen a : alumnos)
        {
            modelo.addRow(new Object[]
            {
                a.getNoControl(),
                a.getNombreCompleto(),
                a.getCarrera(),
                a.getSemestre(),
                a.getPromedio(), null, null, null, a.getCorreo(), a.getSexo(), a.getEstado(),
            });
        }
    }

    // Consulta en segundo plano el alumno de la fila, con la pantalla de carga encima.
    // Si lo encuentra, ejecuta 'siEncontrado'; si no existe o hay error, muestra el mensaje.
    private void buscarAlumno(int fila, java.util.function.Consumer<Alumno> siEncontrado)
    {
        String noControl = jTableAlumnos.getValueAt(fila, 0).toString();
        Cargando.ejecutar(this, "Cargando alumno…",
                () -> controllerConsulta.consultarPorNoControl(noControl),
                alumno -> {
                    if (alumno == null)
                    {
                        JOptionPane.showMessageDialog(this,
                                "No se encontró al alumno.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    siEncontrado.accept(alumno);
                },
                e -> {
                    log.error("Error al consultar al alumno {}", noControl, e);
                    JOptionPane.showMessageDialog(this,
                            e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                });
    }

    private void mostrarInfo(int fila)
    {
        buscarAlumno(fila, this::mostrarInfo);
    }

    private void mostrarInfo(Alumno alumno)
    {
        StringBuilder materiasTexto = new StringBuilder();
        for (ItemCatalogo materia : alumno.getMaterias())
        {
            materiasTexto.append("\n- ").append(materia.getNombre());
        }
        String fechaTexto = (alumno.getFechaNacimiento() != null)
                ? new java.text.SimpleDateFormat("dd/MM/yyyy").format(alumno.getFechaNacimiento())
                : "";
        // Solo se muestra el estado, aunque existan otros datos de domicilio en Oracle.
        String domicilioTexto = "Sin domicilio registrado";
        Domicilio d = alumno.getDomicilio();
        if (d != null && d.getEstado() != null)
        {
            domicilioTexto = d.getEstado().getNombre();
        }
        JOptionPane.showMessageDialog(this,
                "Información adicional de " + alumno.getNombre() + "\n\n"
                + "Correo: " + alumno.getCorreo() + "\n"
                + "Fecha de nacimiento: " + fechaTexto + "\n"
                + "Domicilio: " + domicilioTexto + "\n"
                + "Materias: " + materiasTexto,
                "Información adicional",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void editarAlumno(int fila)
    {
        buscarAlumno(fila, alumno -> {
            VentanaEdicion ventana = new VentanaEdicion(controllerConsulta, alumno);
            ventana.setVisible(true);
            this.dispose();
        });
    }

    private void eliminarAlumno(int fila)
    {
        // SE OBTIENE EL ALUMNO DE LA FILA
        String noControl = jTableAlumnos.getValueAt(fila, 0).toString();
        String nombre = jTableAlumnos.getValueAt(fila, 1).toString();

        // CONFIRMACIÓN 
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Está seguro que desea dar de baja al alumno?\n\n"
                + "No. Control: " + noControl + "\n"
                + "Nombre: " + nombre + "\n",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        // CANCELAR BAJA
        if (respuesta != JOptionPane.YES_OPTION)
        {
            return;
        }

        //  BAJA DEL ALUMNO (baja lógica: ESTATUS = 'I'), en segundo plano
        Cargando.ejecutar(this, "Dando de baja al alumno…",
                () -> controllerConsulta.eliminarAlumno(noControl),
                eliminarEstudiante -> {
                    if (!eliminarEstudiante)
                    {
                        JOptionPane.showMessageDialog(this,
                                "El alumno no se encontró o ya estaba dado de baja.",
                                "Error",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    log.info("Alumno dado de baja. Control: {}", noControl);
                    JOptionPane.showMessageDialog(this,
                            "ALUMNO ELIMINADO CORRECTAMENTE",
                            "Alumno eliminado",
                            JOptionPane.INFORMATION_MESSAGE);
                    jButtonMostrarActionPerformed(null);
                },
                e -> {
                    log.error("Error al dar de baja al alumno {}", noControl, e);
                    JOptionPane.showMessageDialog(this,
                            e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                });
    }

    private void mostrarMensaje(String mensaje)
    {
        jLabelEstado.setText(mensaje);
        jButtonPdf.setEnabled(false);
    }

    private void mostrarTabla()
    {
        jScrollPane1.setViewportView(jTableAlumnos);
    }

    private void configurarIconosTabla()
    {
        ImageIcon iconoInfo = EstiloVentanas.icono("info32px.png", 20);
        ImageIcon iconoEditar = EstiloVentanas.icono("edit32px.png", 20);
        ImageIcon iconoEliminar = EstiloVentanas.icono("delete32px.png", 20);
        // Las tres columnas de acción no contienen datos del alumno.
        jTableAlumnos.getColumnModel()
                .getColumn(5)
                .setCellRenderer(new RenderIcono(iconoInfo));
        // Columna 6: Editar
        jTableAlumnos.getColumnModel()
                .getColumn(6)
                .setCellRenderer(new RenderIcono(iconoEditar));
        // Columna 7: Eliminar
        jTableAlumnos.getColumnModel()
                .getColumn(7)
                .setCellRenderer(new RenderIcono(iconoEliminar));
    }

    private class RenderIcono extends DefaultTableCellRenderer
    {

        private final ImageIcon icono;

        public RenderIcono(ImageIcon icono)
        {
            this.icono = icono;
            setHorizontalAlignment(JLabel.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(javax.swing.JTable tabla, Object valor, boolean seleccionado, boolean tieneFoco, int fila, int columna)
        {
            super.getTableCellRendererComponent(tabla, valor, seleccionado, tieneFoco, fila, columna);
            setText("");
            // Verificar si la fila actual es un alumno real (comprobando la columna 0)
            Object idVal = tabla.getValueAt(fila, 0);
            if (idVal == null || idVal.toString().trim().isEmpty() || !idVal.toString().matches("\\d+"))
            {
                setIcon(null); // Oculta el ícono si es un mensaje
            } else
            {
                setIcon(icono); // Muestra el ícono si es un alumno
            }
            return this;
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        panelSuperior = new javax.swing.JPanel();
        panelContenido = new javax.swing.JPanel();
        panelFiltros = new javax.swing.JPanel();
        panelAcciones = new javax.swing.JPanel();
        jButtonPdf = new javax.swing.JButton();
        jLabelEstado = new javax.swing.JLabel();
        panelFiltro0 = new javax.swing.JPanel();
        etiquetaFiltro0 = new javax.swing.JLabel();
        panelFiltro1 = new javax.swing.JPanel();
        etiquetaFiltro1 = new javax.swing.JLabel();
        panelFiltro2 = new javax.swing.JPanel();
        etiquetaFiltro2 = new javax.swing.JLabel();
        filtroSexo = new javax.swing.JComboBox<>();
        panelFiltro3 = new javax.swing.JPanel();
        etiquetaFiltro3 = new javax.swing.JLabel();
        filtroPromedio = new javax.swing.JTextField();
        panelFiltro6 = new javax.swing.JPanel();
        etiquetaFiltro6 = new javax.swing.JLabel();
        filtroEstado = new javax.swing.JComboBox<>();
        panelFiltro7 = new javax.swing.JPanel();
        etiquetaFiltro7 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jButtonInicio = new javax.swing.JButton();
        jButtonAlta = new javax.swing.JButton();
        jButtonConsulta = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jTxtBusqueda = new javax.swing.JTextField();
        jButtonMostrar = new javax.swing.JButton();
        jCbCarrera = new javax.swing.JComboBox<>();
        jCbSemestre = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTableAlumnos = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        jPanel2.setBackground(new java.awt.Color(35, 60, 96));

        jButtonInicio.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButtonInicio.setText("Inicio");
        jButtonInicio.setOpaque(false);
        jButtonInicio.setBorderPainted(false);
        jButtonInicio.setFocusPainted(false);
        jButtonInicio.setContentAreaFilled(false);
        jButtonInicio.setForeground(new java.awt.Color(245, 247, 250));
        jButtonInicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonInicioActionPerformed(evt);
            }
        });

        jButtonAlta.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButtonAlta.setText("Registrar alumnos");
        jButtonAlta.setOpaque(false);
        jButtonAlta.setBorderPainted(false);
        jButtonAlta.setFocusPainted(false);
        jButtonAlta.setContentAreaFilled(false);
        jButtonAlta.setForeground(new java.awt.Color(245, 247, 250));
        jButtonAlta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonAltaActionPerformed(evt);
            }
        });

        jButtonConsulta.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButtonConsulta.setText("Consultar alumnos");
        jButtonConsulta.setOpaque(true);
        jButtonConsulta.setBorderPainted(false);
        jButtonConsulta.setFocusPainted(false);
        jButtonConsulta.setContentAreaFilled(true);
        jButtonConsulta.setForeground(new java.awt.Color(255, 255, 255));
        jButtonConsulta.setBackground(new java.awt.Color(46, 108, 181));
        jButtonConsulta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonConsultaActionPerformed(evt);
            }
        });

        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/s3.png"))); // NOI18N

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel13)
                .addGap(18, 18, 18)
                .addComponent(jButtonInicio)
                .addGap(18, 18, 18)
                .addComponent(jButtonAlta)
                .addGap(18, 18, 18)
                .addComponent(jButtonConsulta)
                .addContainerGap(18, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButtonInicio)
                        .addComponent(jButtonAlta)
                        .addComponent(jButtonConsulta))
                    .addComponent(jLabel13))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Consulta de alumnos");



        jTxtBusqueda.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N





        jButtonMostrar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButtonMostrar.setText("Mostrar");
        jButtonMostrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonMostrarActionPerformed(evt);
            }
        });

        jCbCarrera.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jCbSemestre.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jTableAlumnos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {

            },
            new String []
            {
                "No. de Control", "Nombre", "Carrera", "Semestre", "Promedio", "Más info.", "Editar", "Eliminar", "Correo", "Sexo", "Estado"
            }
        )
        {
            boolean[] canEdit = new boolean []
            {
                false, false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex)
            {
                return false;
            }
        });
        jTableAlumnos.setRowHeight(30);
        jScrollPane1.setViewportView(jTableAlumnos);

        getContentPane().setLayout(new java.awt.BorderLayout());
        panelSuperior.setLayout(new java.awt.BorderLayout());
        panelContenido.setLayout(new java.awt.BorderLayout());
        panelFiltros.setLayout(new java.awt.GridLayout(0, 2, 16, 8));
        panelFiltro0.setLayout(new java.awt.BorderLayout(0, 3));
        etiquetaFiltro0.setText("Nombre o número de control");
        panelFiltro0.add(etiquetaFiltro0, java.awt.BorderLayout.NORTH);
        panelFiltro0.add(jTxtBusqueda, java.awt.BorderLayout.CENTER);
        panelFiltros.add(panelFiltro0);
        panelFiltro1.setLayout(new java.awt.BorderLayout(0, 3));
        etiquetaFiltro1.setText("Carrera");
        panelFiltro1.add(etiquetaFiltro1, java.awt.BorderLayout.NORTH);
        panelFiltro1.add(jCbCarrera, java.awt.BorderLayout.CENTER);
        panelFiltros.add(panelFiltro1);
        panelFiltro2.setLayout(new java.awt.BorderLayout(0, 3));
        etiquetaFiltro2.setText("Semestre");
        panelFiltro2.add(etiquetaFiltro2, java.awt.BorderLayout.NORTH);
        panelFiltro2.add(jCbSemestre, java.awt.BorderLayout.CENTER);
        panelFiltros.add(panelFiltro2);
        panelFiltro3.setLayout(new java.awt.BorderLayout(0, 3));
        etiquetaFiltro3.setText("Sexo");
        panelFiltro3.add(etiquetaFiltro3, java.awt.BorderLayout.NORTH);
        panelFiltro3.add(filtroSexo, java.awt.BorderLayout.CENTER);
        panelFiltros.add(panelFiltro3);
        panelFiltro6.setLayout(new java.awt.BorderLayout(0, 3));
        etiquetaFiltro6.setText("Promedio");
        filtroPromedio.setToolTipText("Ejemplo: 9 muestra de 9.00 a 9.99");
        panelFiltro6.add(etiquetaFiltro6, java.awt.BorderLayout.NORTH);
        panelFiltro6.add(filtroPromedio, java.awt.BorderLayout.CENTER);
        panelFiltros.add(panelFiltro6);
        panelFiltro7.setLayout(new java.awt.BorderLayout(0, 3));
        etiquetaFiltro7.setText("Estado");
        panelFiltro7.add(etiquetaFiltro7, java.awt.BorderLayout.NORTH);
        panelFiltro7.add(filtroEstado, java.awt.BorderLayout.CENTER);
        panelFiltros.add(panelFiltro7);
        jButtonPdf.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButtonPdf.setText("Generar PDF");
        jButtonPdf.setEnabled(false);
        jButtonPdf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonPdfActionPerformed(evt);
            }
        });
        jLabelEstado.setText("Esperando consulta…");
        panelAcciones.add(jButtonMostrar);
        panelAcciones.add(jButtonPdf);
        panelAcciones.add(jLabelEstado);
        panelContenido.add(jLabel1, java.awt.BorderLayout.NORTH);
        panelContenido.add(panelFiltros, java.awt.BorderLayout.CENTER);
        panelContenido.add(panelAcciones, java.awt.BorderLayout.SOUTH);
        panelSuperior.add(jPanel2, java.awt.BorderLayout.NORTH);
        panelSuperior.add(panelContenido, java.awt.BorderLayout.CENTER);
        getContentPane().add(panelSuperior, java.awt.BorderLayout.NORTH);
        jTableAlumnos.setAutoResizeMode(0);
        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);
        pack();
    }// </editor-fold>//GEN-END:initComponents


    private void jButtonInicioActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButtonInicioActionPerformed
    {//GEN-HEADEREND:event_jButtonInicioActionPerformed
        VentanaInicio ventana = new VentanaInicio(controllerConsulta);
        ventana.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButtonInicioActionPerformed

    private void jButtonAltaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButtonAltaActionPerformed
    {//GEN-HEADEREND:event_jButtonAltaActionPerformed
        VentanaAlta ventana = new VentanaAlta(controllerConsulta);
        ventana.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButtonAltaActionPerformed

    private void jButtonConsultaActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButtonConsultaActionPerformed
    {//GEN-HEADEREND:event_jButtonConsultaActionPerformed
        // Ya estamos en Consulta; se mantienen los filtros seleccionados.
    }//GEN-LAST:event_jButtonConsultaActionPerformed

    private void jButtonMostrarActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButtonMostrarActionPerformed
    {//GEN-HEADEREND:event_jButtonMostrarActionPerformed
        if (!jButtonMostrar.isEnabled()) return;
        limpiarResultados();
        String busqueda = jTxtBusqueda.getText().trim();
        Double promedio = null;
        if (!filtroPromedio.getText().trim().isEmpty()) {
            try {
                promedio = Double.parseDouble(filtroPromedio.getText().trim().replace(',', '.'));
                if (!Double.isFinite(promedio) || promedio < 0 || promedio > 10) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingrese un promedio entre 0 y 10.");
                return;
            }
        }
        // La consulta a Oracle corre en segundo plano con la pantalla de carga encima.
        Double filtroPromedioFinal = promedio;
        Cargando.ejecutar(this, "Consultando alumnos…",
                () -> controllerConsulta.consultarAlumnos(),
                alumnos -> aplicarFiltros(alumnos, busqueda, filtroPromedioFinal),
                e -> {
                    log.error("Error al consultar los alumnos", e);
                    JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
    }//GEN-LAST:event_jButtonMostrarActionPerformed

    // Se aplican juntos los filtros sin cambiar las consultas SQL existentes.
    private void aplicarFiltros(List<AlumnoResumen> alumnos, String busqueda, Double promedio)
    {
        List<AlumnoResumen> resultados = new ArrayList<>();
        for (AlumnoResumen a : alumnos) {
            if ((contiene(a.getNombreCompleto(), busqueda) || contiene(a.getNoControl(), busqueda))
                && (jCbCarrera.getSelectedIndex()==0 || java.util.Objects.equals(a.getCarrera(), jCbCarrera.getSelectedItem().toString()))
                && (jCbSemestre.getSelectedIndex()==0 || a.getSemestre()==jCbSemestre.getSelectedIndex())
                && (filtroSexo.getSelectedIndex()==0 || java.util.Objects.equals(a.getSexo(), filtroSexo.getSelectedItem().toString()))
                && (filtroEstado.getSelectedIndex()==0 || java.util.Objects.equals(a.getEstado(), filtroEstado.getSelectedItem().toString()))
                && (promedio == null || coincidePromedio(a.getPromedio(), promedio))) resultados.add(a);
        }
        if (resultados.isEmpty()) mostrarMensaje("Sin resultados");
        else cargarTabla(resultados);
    }


    // El promedio indica el inicio del rango, sin redondear las calificaciones guardadas.
    // Ejemplo: 9 incluye desde 9.00 hasta 9.99; 10 solo incluye 10.
    static boolean coincidePromedio(double valor, double inicio)
    {
        return valor >= inicio && (inicio == 10 ? valor == 10 : valor < Math.floor(inicio) + 1);
    }

    private void configurarPresentacion()
    {
        EstiloVentanas.barra(jPanel2);
        panelContenido.setBackground(EstiloVentanas.FONDO);
        panelFiltros.setBackground(EstiloVentanas.FONDO);
        panelAcciones.setBackground(EstiloVentanas.FONDO);
        for (java.awt.Component filtro : panelFiltros.getComponents())
            filtro.setBackground(EstiloVentanas.FONDO);
        getContentPane().setBackground(EstiloVentanas.FONDO);
        panelContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 18, 8, 18));
        panelFiltros.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 10, 0));
        jLabel1.setForeground(EstiloVentanas.TEXTO);
        EstiloVentanas.primario(jButtonMostrar);
        EstiloVentanas.secundario(jButtonPdf);
        jTableAlumnos.setRowHeight(32);
        jTableAlumnos.setFillsViewportHeight(true);
        jTableAlumnos.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        jScrollPane1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 18, 14, 18));
        // El ancho de las columnas se conserva; la barra horizontal permite ver todas.
        EstiloVentanas.ajustar(this, 1100, 760, 700, 600);
    }

    // Exporta las filas visibles de la tabla, sin volver a consultar la base de datos.
    private void jButtonPdfActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButtonPdfActionPerformed
    {//GEN-HEADEREND:event_jButtonPdfActionPerformed
        if (jTableAlumnos.getRowCount() == 0)
        {
            JOptionPane.showMessageDialog(this, "No hay registros para generar el PDF.");
            return;
        }
        javax.swing.JFileChooser selector = new javax.swing.JFileChooser();
        selector.setDialogTitle("Guardar reporte de alumnos");
        selector.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivo PDF (*.pdf)", "pdf"));
        selector.setAcceptAllFileFilterUsed(false);
        selector.setSelectedFile(new java.io.File("ReporteAlumnos.pdf"));
        if (selector.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) return;
        java.io.File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf"))
            archivo = new java.io.File(archivo.getParentFile(), archivo.getName() + ".pdf");
        if (archivo.exists() && JOptionPane.showConfirmDialog(this,
                "El archivo ya existe. ¿Desea reemplazarlo?", "Confirmar reemplazo",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        // El PDF se genera en segundo plano; la capa de carga bloquea la tabla mientras tanto,
        // así sus filas no cambian durante la exportación.
        java.io.File destino = archivo;
        Cargando.ejecutar(this, "Generando PDF…",
                () -> { ReporteAlumnos.generar(jTableAlumnos, destino.toPath()); return null; },
                sinResultado -> JOptionPane.showMessageDialog(this, "PDF generado correctamente:\n" + destino.getAbsolutePath(),
                        "Reporte de alumnos", JOptionPane.INFORMATION_MESSAGE),
                e -> {
                    log.error("Error al generar el PDF", e);
                    JOptionPane.showMessageDialog(this, "No se pudo generar el PDF: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                });
    }//GEN-LAST:event_jButtonPdfActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel panelSuperior;
    private javax.swing.JPanel panelContenido;
    private javax.swing.JPanel panelFiltros;
    private javax.swing.JPanel panelAcciones;
    private javax.swing.JButton jButtonPdf;
    private javax.swing.JLabel jLabelEstado;
    private javax.swing.JPanel panelFiltro0;
    private javax.swing.JLabel etiquetaFiltro0;
    private javax.swing.JPanel panelFiltro1;
    private javax.swing.JLabel etiquetaFiltro1;
    private javax.swing.JPanel panelFiltro2;
    private javax.swing.JLabel etiquetaFiltro2;
    private javax.swing.JComboBox<ItemCatalogo> filtroSexo;
    private javax.swing.JPanel panelFiltro3;
    private javax.swing.JLabel etiquetaFiltro3;
    private javax.swing.JTextField filtroPromedio;
    private javax.swing.JPanel panelFiltro6;
    private javax.swing.JLabel etiquetaFiltro6;
    private javax.swing.JComboBox<ItemCatalogo> filtroEstado;
    private javax.swing.JPanel panelFiltro7;
    private javax.swing.JLabel etiquetaFiltro7;

    private javax.swing.JButton jButtonAlta;
    private javax.swing.JButton jButtonConsulta;
    private javax.swing.JButton jButtonInicio;
    private javax.swing.JButton jButtonMostrar;
    private javax.swing.JComboBox<ItemCatalogo> jCbCarrera;
    private javax.swing.JComboBox<String> jCbSemestre;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTableAlumnos;
    private javax.swing.JTextField jTxtBusqueda;
    // End of variables declaration//GEN-END:variables
}
