package View;

import Controller.InventarioController;
import Controller.UsuarioController;
import Controller.VentaController;
import Model.Factura;
import Model.Producto;
import Model.Usuario;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AdminView extends JFrame {

    private final Usuario adminActual;
    private final InventarioController inventarioController;
    private final VentaController ventaController;
    private final UsuarioController usuarioController;

    // Componentes Inventario
    private final DefaultTableModel modeloInventario;
    private final JTable tablaInventario;
    private final JTextField txtBuscarInv = new JTextField();
    private final JTextField txtTitulo = new JTextField(14);
    private final JTextField txtPlataforma = new JTextField(10);
    private final JTextField txtDesarrollador = new JTextField(12);
    private final JTextField txtStock = new JTextField(6);
    private final JTextField txtPrecio = new JTextField(8);
    private List<Producto> listaProductos = new ArrayList<>();
    private int idSeleccionado = -1;

    // Componentes Reportes
    private final DefaultTableModel modeloReportes;
    private final JTable tablaReportes;
    private final JTextField txtFechaInicio = new JTextField(10);
    private final JTextField txtFechaFin = new JTextField(10);
    private final JLabel lblTotalReportes = new JLabel("Total vendido en el periodo: $0.00");

    // Componentes Usuarios
    private final DefaultTableModel modeloUsuarios;
    private final JTable tablaUsuarios;
    private final JTextField txtUsuarioForm = new JTextField(14);
    private final JPasswordField txtContraseniaForm = new JPasswordField(14);
    private final JCheckBox chkAdminForm = new JCheckBox("Administrador");
    private List<Usuario> listaUsuarios = new ArrayList<>();
    private int idUsuarioSeleccionado = -1;

    public AdminView(Usuario admin) {
        this.adminActual = admin;
        this.inventarioController = new InventarioController();
        this.ventaController = new VentaController();
        this.usuarioController = new UsuarioController();

        setTitle("Panel Administrador - " + admin.getUsuario());
        setSize(980, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Barra superior
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        topPanel.add(new JLabel("Administración - Tienda de Videojuegos"), BorderLayout.WEST);

        JPanel botonesTop = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnIrCaja = new JButton("Ir a Caja POS");
        btnIrCaja.addActionListener(e -> {
            dispose();
            new POSView(adminActual).setVisible(true);
        });
        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.addActionListener(e -> {
            dispose();
            new LoginView().setVisible(true);
        });
        botonesTop.add(btnIrCaja);
        botonesTop.add(btnSalir);
        topPanel.add(botonesTop, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        // ==================== PESTAÑA 1: INVENTARIO ====================
        JPanel panelInv = new JPanel(new BorderLayout(8, 8));
        panelInv.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelBusqInv = new JPanel(new BorderLayout(5, 0));
        panelBusqInv.add(new JLabel("Buscar (título/plataforma/desarrollador):"), BorderLayout.WEST);
        txtBuscarInv.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrarInventario(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrarInventario(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrarInventario(); }
        });
        panelBusqInv.add(txtBuscarInv, BorderLayout.CENTER);
        panelInv.add(panelBusqInv, BorderLayout.NORTH);

        modeloInventario = new DefaultTableModel(new String[]{"ID", "Título", "Plataforma", "Desarrollador", "Stock", "Precio"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaInventario = new JTable(modeloInventario);
        tablaInventario.getSelectionModel().addListSelectionListener(e -> cargarFilaSeleccionada());
        panelInv.add(new JScrollPane(tablaInventario), BorderLayout.CENTER);

        JPanel panelForm = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        campos.add(new JLabel("Título:")); campos.add(txtTitulo);
        campos.add(new JLabel("Plataforma:")); campos.add(txtPlataforma);
        campos.add(new JLabel("Desarrollador:")); campos.add(txtDesarrollador);
        campos.add(new JLabel("Stock:")); campos.add(txtStock);
        campos.add(new JLabel("Precio:")); campos.add(txtPrecio);

        JPanel botonesCrud = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNuevo = new JButton("Agregar");
        btnNuevo.addActionListener(e -> agregarProducto());
        JButton btnEditar = new JButton("Actualizar");
        btnEditar.addActionListener(e -> actualizarProducto());
        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarProducto());
        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        botonesCrud.add(btnNuevo);
        botonesCrud.add(btnEditar);
        botonesCrud.add(btnEliminar);
        botonesCrud.add(btnLimpiar);

        panelForm.add(campos);
        panelForm.add(botonesCrud);
        panelInv.add(panelForm, BorderLayout.SOUTH);

        tabs.addTab("Gestión de Inventario", panelInv);

        // ==================== PESTAÑA 2: REPORTES ====================
        JPanel panelRep = new JPanel(new BorderLayout(8, 8));
        panelRep.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filtroFechas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroFechas.add(new JLabel("Desde (YYYY-MM-DD):"));
        filtroFechas.add(txtFechaInicio);
        filtroFechas.add(new JLabel("Hasta (YYYY-MM-DD):"));
        filtroFechas.add(txtFechaFin);
        JButton btnBuscarVentas = new JButton("Filtrar Ventas");
        btnBuscarVentas.addActionListener(e -> buscarVentas());
        filtroFechas.add(btnBuscarVentas);
        panelRep.add(filtroFechas, BorderLayout.NORTH);

        modeloReportes = new DefaultTableModel(new String[]{"Folio Factura", "Fecha", "ID Usuario", "Monto Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaReportes = new JTable(modeloReportes);
        panelRep.add(new JScrollPane(tablaReportes), BorderLayout.CENTER);

        JPanel pieReportes = new JPanel(new BorderLayout());
        lblTotalReportes.setFont(new Font("SansSerif", Font.BOLD, 14));
        pieReportes.add(lblTotalReportes, BorderLayout.WEST);

        JButton btnVerDetalles = new JButton("Ver Detalles de Venta");
        btnVerDetalles.addActionListener(e -> verDetallesVenta());
        pieReportes.add(btnVerDetalles, BorderLayout.EAST);

        panelRep.add(pieReportes, BorderLayout.SOUTH);

        tabs.addTab("Reporte de Ventas", panelRep);

        // ==================== PESTAÑA 3: USUARIOS ====================
        JPanel panelUsr = new JPanel(new BorderLayout(8, 8));
        panelUsr.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloUsuarios = new DefaultTableModel(new String[]{"ID", "Usuario", "Rol"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaUsuarios = new JTable(modeloUsuarios);
        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> cargarUsuarioSeleccionado());
        panelUsr.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        JPanel panelFormUsr = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel camposUsr = new JPanel(new FlowLayout(FlowLayout.LEFT));
        camposUsr.add(new JLabel("Usuario:")); camposUsr.add(txtUsuarioForm);
        camposUsr.add(new JLabel("Contraseña (dejar vacío para conservar al editar):")); camposUsr.add(txtContraseniaForm);
        camposUsr.add(chkAdminForm);

        JPanel botonesUsr = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAgregarUsr = new JButton("Agregar");
        btnAgregarUsr.addActionListener(e -> agregarUsuario());
        JButton btnEditarUsr = new JButton("Actualizar");
        btnEditarUsr.addActionListener(e -> actualizarUsuario());
        JButton btnEliminarUsr = new JButton("Eliminar");
        btnEliminarUsr.addActionListener(e -> eliminarUsuario());
        JButton btnLimpiarUsr = new JButton("Limpiar");
        btnLimpiarUsr.addActionListener(e -> limpiarFormularioUsuario());

        botonesUsr.add(btnAgregarUsr);
        botonesUsr.add(btnEditarUsr);
        botonesUsr.add(btnEliminarUsr);
        botonesUsr.add(btnLimpiarUsr);

        panelFormUsr.add(camposUsr);
        panelFormUsr.add(botonesUsr);
        panelUsr.add(panelFormUsr, BorderLayout.SOUTH);

        tabs.addTab("Gestión de Usuarios", panelUsr);

        add(tabs, BorderLayout.CENTER);

        cargarTablaInventario();
        buscarVentas();
        cargarTablaUsuarios();
    }

    // ==================== LÓGICA INVENTARIO ====================

    private void cargarTablaInventario() {
        try {
            listaProductos = inventarioController.obtenerProductos();
            filtrarInventario();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar inventario: " + ex.getMessage());
        }
    }

    private void filtrarInventario() {
        String filtro = txtBuscarInv.getText().trim().toLowerCase();
        modeloInventario.setRowCount(0);
        for (Producto p : listaProductos) {
            boolean coincide = filtro.isEmpty()
                    || p.getTitulo().toLowerCase().contains(filtro)
                    || p.getPlataforma().toLowerCase().contains(filtro)
                    || p.getDesarrollador().toLowerCase().contains(filtro);
            if (coincide) {
                modeloInventario.addRow(new Object[]{
                        p.getIdProducto(), p.getTitulo(), p.getPlataforma(), p.getDesarrollador(), p.getStock(), p.getPrecio()
                });
            }
        }
    }

    private void cargarFilaSeleccionada() {
        int fila = tablaInventario.getSelectedRow();
        if (fila >= 0) {
            idSeleccionado = Integer.parseInt(modeloInventario.getValueAt(fila, 0).toString());
            txtTitulo.setText(modeloInventario.getValueAt(fila, 1).toString());
            txtPlataforma.setText(modeloInventario.getValueAt(fila, 2).toString());
            txtDesarrollador.setText(modeloInventario.getValueAt(fila, 3).toString());
            txtStock.setText(modeloInventario.getValueAt(fila, 4).toString());
            txtPrecio.setText(modeloInventario.getValueAt(fila, 5).toString());
        }
    }

    private void agregarProducto() {
        try {
            inventarioController.registrarProducto(
                    txtTitulo.getText(),
                    txtPlataforma.getText(),
                    txtDesarrollador.getText(),
                    Integer.parseInt(txtStock.getText().trim()),
                    Double.parseDouble(txtPrecio.getText().trim())
            );
            limpiarFormulario();
            cargarTablaInventario();
            JOptionPane.showMessageDialog(this, "Videojuego agregado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void actualizarProducto() {
        try {
            inventarioController.modificarProducto(
                    idSeleccionado,
                    txtTitulo.getText(),
                    txtPlataforma.getText(),
                    txtDesarrollador.getText(),
                    Integer.parseInt(txtStock.getText().trim()),
                    Double.parseDouble(txtPrecio.getText().trim())
            );
            limpiarFormulario();
            cargarTablaInventario();
            JOptionPane.showMessageDialog(this, "Videojuego actualizado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void eliminarProducto() {
        if (idSeleccionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto de la tabla para eliminar.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que deseas eliminar el videojuego \"" + txtTitulo.getText().trim() + "\"?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            inventarioController.borrarProducto(idSeleccionado);
            limpiarFormulario();
            cargarTablaInventario();
            JOptionPane.showMessageDialog(this, "Videojuego eliminado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        txtTitulo.setText("");
        txtPlataforma.setText("");
        txtDesarrollador.setText("");
        txtStock.setText("");
        txtPrecio.setText("");
        tablaInventario.clearSelection();
    }

    // ==================== LÓGICA REPORTES ====================

    private void buscarVentas() {
        try {
            List<Factura> facturas = ventaController.obtenerVentasPorRango(txtFechaInicio.getText(), txtFechaFin.getText());
            modeloReportes.setRowCount(0);
            double suma = 0;
            for (Factura f : facturas) {
                modeloReportes.addRow(new Object[]{
                        f.getIdFactura(), f.getFecha(), f.getIdUsuario(), String.format("$%.2f", f.getMontoTotal())
                });
                suma += f.getMontoTotal();
            }
            lblTotalReportes.setText(String.format("Total vendido en el periodo: $%.2f", suma));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido (usa YYYY-MM-DD): " + ex.getMessage());
        }
    }

    private void verDetallesVenta() {
        int fila = tablaReportes.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una venta de la tabla.");
            return;
        }

        try {
            int idFactura = Integer.parseInt(modeloReportes.getValueAt(fila, 0).toString());
            String detalleTexto = ventaController.obtenerDetallesVenta(idFactura);

            JTextArea area = new JTextArea(detalleTexto);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Detalles de la Venta", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al consultar detalles: " + ex.getMessage());
        }
    }

    // ==================== LÓGICA USUARIOS ====================

    private void cargarTablaUsuarios() {
        try {
            listaUsuarios = usuarioController.obtenerUsuarios();
            modeloUsuarios.setRowCount(0);
            for (Usuario u : listaUsuarios) {
                modeloUsuarios.addRow(new Object[]{
                        u.getIdUsuario(),
                        u.getUsuario(),
                        u.isAdministrador() ? "Administrador" : "Cajero"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar usuarios: " + ex.getMessage());
        }
    }

    private void cargarUsuarioSeleccionado() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila >= 0 && fila < listaUsuarios.size()) {
            Usuario u = listaUsuarios.get(fila);
            idUsuarioSeleccionado = u.getIdUsuario();
            txtUsuarioForm.setText(u.getUsuario());
            txtContraseniaForm.setText("");
            chkAdminForm.setSelected(u.isAdministrador());
        }
    }

    private void agregarUsuario() {
        try {
            String pass = new String(txtContraseniaForm.getPassword());
            usuarioController.registrarUsuario(txtUsuarioForm.getText(), pass, chkAdminForm.isSelected());
            limpiarFormularioUsuario();
            cargarTablaUsuarios();
            JOptionPane.showMessageDialog(this, "Usuario agregado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void actualizarUsuario() {
        try {
            String pass = new String(txtContraseniaForm.getPassword());
            if (pass.trim().isEmpty()) {
                for (Usuario u : listaUsuarios) {
                    if (u.getIdUsuario() == idUsuarioSeleccionado) {
                        pass = u.getContrasenia();
                        break;
                    }
                }
            }
            usuarioController.modificarUsuario(idUsuarioSeleccionado, txtUsuarioForm.getText(), pass, chkAdminForm.isSelected());
            limpiarFormularioUsuario();
            cargarTablaUsuarios();
            JOptionPane.showMessageDialog(this, "Usuario actualizado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void eliminarUsuario() {
        if (idUsuarioSeleccionado <= 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un usuario de la tabla para eliminar.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que deseas eliminar al usuario \"" + txtUsuarioForm.getText().trim() + "\"?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            usuarioController.borrarUsuario(idUsuarioSeleccionado, adminActual.getIdUsuario());
            limpiarFormularioUsuario();
            cargarTablaUsuarios();
            JOptionPane.showMessageDialog(this, "Usuario eliminado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void limpiarFormularioUsuario() {
        idUsuarioSeleccionado = -1;
        txtUsuarioForm.setText("");
        txtContraseniaForm.setText("");
        chkAdminForm.setSelected(false);
        tablaUsuarios.clearSelection();
    }
}
