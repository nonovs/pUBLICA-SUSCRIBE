package Cliente;

import General.Avisos;
import General.GestorDatos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;
import javax.swing.Timer;

public class GUICliente extends JFrame {

    private Cliente cliente;
    private JTable tablaAcciones;
    private DefaultTableModel modeloTablaAcciones;
    private JTable tablaAlertas;
    private DefaultTableModel modeloTablaAlertas;
    private JLabel etiquetaEstado;
    private JButton botonConectar;
    private JButton botonAñadirAlerta;
    private JButton botonEliminarAlerta;
    private JButton botonActualizar;
    private Timer temporizadorActualizacion;

    public GUICliente() {
        super("Sistema de Alertas Bursátiles - IBEX 35");
        System.out.println("[INTERFAZ-CLIENTE] Constructor iniciado");

        try {
            cliente = new Cliente();
            cliente.getCallback().setGUI(this);
            System.out.println("[INTERFAZ-CLIENTE] Cliente creado");
        } catch (RemoteException e) {
            System.err.println("[INTERFAZ-CLIENTE] ERROR: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al crear el cliente: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        inicializarInterfaz();
        configurarTemporizadorActualizacion();
    }

    private void inicializarInterfaz() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelPrincipal.add(crearPanelSuperior(), BorderLayout.NORTH);
        panelPrincipal.add(crearPanelCentral(), BorderLayout.CENTER);
        panelPrincipal.add(crearPanelInferior(), BorderLayout.SOUTH);

        add(panelPrincipal);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                limpiarRecursos();
            }
        });
    }

    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel etiquetaTitulo = new JLabel("Sistema de Alertas Bursátiles IBEX-35");
        etiquetaTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        etiquetaTitulo.setHorizontalAlignment(JLabel.CENTER);
        panel.add(etiquetaTitulo, BorderLayout.NORTH);

        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.LEFT));
        etiquetaEstado = new JLabel("Desconectado");
        etiquetaEstado.setFont(new Font("Arial", Font.PLAIN, 14));
        etiquetaEstado.setForeground(Color.RED);

        botonConectar = new JButton("Conectar");
        botonConectar.addActionListener(e -> cambiarEstadoConexion());

        panelEstado.add(new JLabel("Estado: "));
        panelEstado.add(etiquetaEstado);
        panelEstado.add(Box.createHorizontalStrut(20));
        panelEstado.add(botonConectar);

        panel.add(panelEstado, BorderLayout.CENTER);
        return panel;
    }

    private JSplitPane crearPanelCentral() {
        // Panel izquierdo - Cotizaciones
        JPanel panelAcciones = new JPanel(new BorderLayout());
        panelAcciones.setBorder(BorderFactory.createTitledBorder("Cotizaciones en Tiempo Real"));

        String[] columnasAcciones = {"Símbolo", "Nombre", "Precio (€)", "Variación (%)", "Última Actualización"};
        modeloTablaAcciones = new DefaultTableModel(columnasAcciones, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaAcciones = new JTable(modeloTablaAcciones);
        tablaAcciones.setFillsViewportHeight(true);

        JScrollPane scrollAcciones = new JScrollPane(tablaAcciones);
        panelAcciones.add(scrollAcciones, BorderLayout.CENTER);

        // Panel derecho - Alertas
        JPanel panelAlertas = new JPanel(new BorderLayout());
        panelAlertas.setBorder(BorderFactory.createTitledBorder("Mis Alertas"));

        String[] columnasAlertas = {"ID", "Símbolo", "Tipo", "Umbral (€)"};
        modeloTablaAlertas = new DefaultTableModel(columnasAlertas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaAlertas = new JTable(modeloTablaAlertas);
        tablaAlertas.setFillsViewportHeight(true);

        JScrollPane scrollAlertas = new JScrollPane(tablaAlertas);
        panelAlertas.add(scrollAlertas, BorderLayout.CENTER);

        // Panel dividido
        JSplitPane panelDividido = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelAcciones, panelAlertas);
        panelDividido.setDividerLocation(700);
        panelDividido.setResizeWeight(0.6);

        return panelDividido;
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        botonAñadirAlerta = new JButton("Añadir Alerta");
        botonAñadirAlerta.setEnabled(false);
        botonAñadirAlerta.addActionListener(e -> mostrarDialogoAñadirAlerta());

        botonEliminarAlerta = new JButton("Eliminar Alerta");
        botonEliminarAlerta.setEnabled(false);
        botonEliminarAlerta.addActionListener(e -> eliminarAlertaSeleccionada());

        botonActualizar = new JButton("Actualizar Datos");
        botonActualizar.setEnabled(false);
        botonActualizar.addActionListener(e -> {
            System.out.println("[INTERFAZ-CLIENTE] Botón actualizar presionado");
            actualizarDatos();
        });

        panel.add(botonAñadirAlerta);
        panel.add(botonEliminarAlerta);
        panel.add(botonActualizar);

        return panel;
    }

    private void configurarTemporizadorActualizacion() {
        temporizadorActualizacion = new Timer(5000, e -> {
            System.out.println("[INTERFAZ-CLIENTE] Temporizador tick");
            if (cliente.estaServidorActivo()) {
                actualizarDatos();
            }
        });
    }

    private void cambiarEstadoConexion() {
        System.out.println("[INTERFAZ-CLIENTE] cambiarEstadoConexion()");

        if (cliente.estaServidorActivo()) {
            cliente.desconectar();
            temporizadorActualizacion.stop();
            actualizarEstadoConexion(false);
        } else {
            System.out.println("[INTERFAZ-CLIENTE] Conectando...");
            boolean conectado = cliente.conectar();
            System.out.println("[INTERFAZ-CLIENTE] Conectado: " + conectado);

            if (conectado) {
                System.out.println("[INTERFAZ-CLIENTE] LLAMANDO actualizarDatos()");
                actualizarDatos();
                temporizadorActualizacion.start();
                actualizarEstadoConexion(true);
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudo conectar al servidor",
                        "Error de Conexión",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void actualizarEstadoConexion(boolean conectado) {
        if (conectado) {
            etiquetaEstado.setText("Conectado (" + cliente.getIdCliente() + ")");
            etiquetaEstado.setForeground(new Color(0, 150, 0));
            botonConectar.setText("Desconectar");
            botonAñadirAlerta.setEnabled(true);
            botonEliminarAlerta.setEnabled(true);
            botonActualizar.setEnabled(true);
        } else {
            etiquetaEstado.setText("Desconectado");
            etiquetaEstado.setForeground(Color.RED);
            botonConectar.setText("Conectar");
            botonAñadirAlerta.setEnabled(false);
            botonEliminarAlerta.setEnabled(false);
            botonActualizar.setEnabled(false);
            modeloTablaAcciones.setRowCount(0);
            modeloTablaAlertas.setRowCount(0);
        }
    }

    private void actualizarDatos() {
        System.out.println("[INTERFAZ-CLIENTE] === ACTUALIZACIÓN INICIO ===");

        SwingUtilities.invokeLater(() -> {
            Map<String, GestorDatos> datosAcciones = cliente.getDatosAccionesEmpresa();
            System.out.println("[INTERFAZ-CLIENTE] Datos: " + (datosAcciones != null ? datosAcciones.size() : "NULL"));

            if (datosAcciones != null && !datosAcciones.isEmpty()) {
                modeloTablaAcciones.setRowCount(0);
                int contador = 0;

                for (GestorDatos accion : datosAcciones.values()) {
                    modeloTablaAcciones.addRow(new Object[]{
                            accion.getSimbolo(),
                            accion.getNombre(),
                            String.format("%.2f", accion.getPrecio()),
                            String.format("%+.2f%%", accion.getPorcentajeCambio()),
                            accion.getMarcaTiempo().format(
                                    java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
                    });

                    if (++contador <= 3) {
                        System.out.println("[INTERFAZ-CLIENTE] " + accion.getSimbolo() +
                                ": " + accion.getPrecio());
                    }
                }

                System.out.println("[INTERFAZ-CLIENTE] Filas en tabla: " + modeloTablaAcciones.getRowCount());

                modeloTablaAcciones.fireTableDataChanged();
                tablaAcciones.revalidate();
                tablaAcciones.repaint();

            } else {
                System.err.println("[INTERFAZ-CLIENTE] ERROR: Sin datos de acciones");
            }

            // Actualizar alertas
            List<Avisos> alertas = cliente.getAvisosCliente();
            if (alertas != null) {
                modeloTablaAlertas.setRowCount(0);

                for (Avisos alerta : alertas) {
                    modeloTablaAlertas.addRow(new Object[]{
                            alerta.getId().substring(0, 8),
                            alerta.getSimbolo(),
                            alerta.getTipo() == Avisos.TipoAviso.COMPRAR ? "COMPRA" : "VENTA",
                            String.format("%.2f", alerta.getUmbral())
                    });
                }

                modeloTablaAlertas.fireTableDataChanged();
                tablaAlertas.revalidate();
                tablaAlertas.repaint();
            }

            System.out.println("[INTERFAZ-CLIENTE] === ACTUALIZACIÓN FIN ===");
        });
    }

    private void mostrarDialogoAñadirAlerta() {
        JDialog dialogo = new JDialog(this, "Añadir Nueva Alerta", true);
        dialogo.setSize(400, 250);
        dialogo.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Símbolo
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Símbolo:"), gbc);

        JComboBox<String> comboSimbolo = new JComboBox<>();
        Map<String, GestorDatos> datosAcciones = cliente.getDatosAccionesEmpresa();
        if (datosAcciones != null) {
            datosAcciones.keySet().forEach(comboSimbolo::addItem);
        }
        gbc.gridx = 1;
        panel.add(comboSimbolo, gbc);

        // Tipo
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Tipo:"), gbc);

        JComboBox<String> comboTipo = new JComboBox<>(new String[]{"COMPRA", "VENTA"});
        gbc.gridx = 1;
        panel.add(comboTipo, gbc);

        // Umbral
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Umbral (€):"), gbc);

        JTextField campoUmbral = new JTextField();
        gbc.gridx = 1;
        panel.add(campoUmbral, gbc);

        // Precio actual
        JLabel etiquetaPrecioActual = new JLabel();
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(etiquetaPrecioActual, gbc);

        // Listener para mostrar precio actual
        comboSimbolo.addActionListener(e -> {
            String simbolo = (String) comboSimbolo.getSelectedItem();
            if (simbolo != null) {
                GestorDatos accion = cliente.obtenerDatosAccion(simbolo);
                if (accion != null) {
                    etiquetaPrecioActual.setText(
                            String.format("Precio actual: %.2f€", accion.getPrecio()));
                }
            }
        });

        // Inicializar con primera opción
        if (comboSimbolo.getItemCount() > 0) {
            comboSimbolo.setSelectedIndex(0);
        }

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout());
        JButton botonAceptar = new JButton("Añadir");
        JButton botonCancelar = new JButton("Cancelar");

        botonAceptar.addActionListener(e -> {
            try {
                String simbolo = (String) comboSimbolo.getSelectedItem();
                Avisos.TipoAviso tipo = comboTipo.getSelectedIndex() == 0 ?
                        Avisos.TipoAviso.COMPRAR : Avisos.TipoAviso.VENDER;
                double umbral = Double.parseDouble(campoUmbral.getText());

                cliente.anhadirAviso(simbolo, tipo, umbral);
                actualizarDatos();
                dialogo.dispose();

                JOptionPane.showMessageDialog(this,
                        "Alerta añadida correctamente",
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo,
                        "Por favor, introduce un número válido",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        botonCancelar.addActionListener(e -> dialogo.dispose());

        panelBotones.add(botonAceptar);
        panelBotones.add(botonCancelar);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(panelBotones, gbc);

        dialogo.add(panel);
        dialogo.setVisible(true);
    }

    private void eliminarAlertaSeleccionada() {
        int filaSeleccionada = tablaAlertas.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, seleccione una alerta para eliminar",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idAlertaCorto = (String) modeloTablaAlertas.getValueAt(filaSeleccionada, 0);
        List<Avisos> alertas = cliente.getAvisosCliente();

        if (alertas != null) {
            for (Avisos alerta : alertas) {
                if (alerta.getId().startsWith(idAlertaCorto)) {
                    if (cliente.quitarAlerta(alerta.getId())) {
                        actualizarDatos();
                        JOptionPane.showMessageDialog(this,
                                "Alerta eliminada correctamente",
                                "Éxito",
                                JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "No se pudo eliminar la alerta",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                    return;
                }
            }
        }
    }

    /**
     * Muestra una notificación cuando se activa una alerta
     */
    public void mostrarNotificacion(String mensaje, Avisos alerta, GestorDatos datosAccion) {
        SwingUtilities.invokeLater(() -> {
            actualizarDatos();

            String mensajeCompleto = String.format(
                    "%s\n\nSímbolo: %s\nPrecio actual: %.2f€\nUmbral: %.2f€",
                    mensaje,
                    alerta.getSimbolo(),
                    datosAccion != null ? datosAccion.getPrecio() : 0.0,
                    alerta.getUmbral()
            );

            JOptionPane.showMessageDialog(this,
                    mensajeCompleto,
                    "¡ALERTA ACTIVADA!",
                    JOptionPane.WARNING_MESSAGE);
        });
    }

    private void limpiarRecursos() {
        if (temporizadorActualizacion != null) {
            temporizadorActualizacion.stop();
        }
        if (cliente != null) {
            cliente.desconectar();
        }
    }

    public static void main(String[] args) {
        System.out.println("[INTERFAZ-CLIENTE] Iniciando aplicación...");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            GUICliente interfaz = new GUICliente();
            interfaz.setVisible(true);
        });
    }
}