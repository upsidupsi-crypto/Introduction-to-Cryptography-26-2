package com.practicas.bloques;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Interfaz gráfica Swing para cifrar y descifrar imágenes BMP por bloques (DES / AES).
 */
public class InterfazBloques extends JFrame {

    private final JTextField txtArchivo;
    private final JTextField txtLlave;
    private final JTextField txtIV = new JTextField();
    private final JComboBox<CifradorBloques.Algoritmo> cmbAlgoritmo;
    private final JRadioButton rbCifrar;
    private final JRadioButton rbDescifrar;
    private final Map<CifradorBloques.Modo, JRadioButton> rbModos = new EnumMap<>(CifradorBloques.Modo.class);
    private final JLabel lblInfoLongitud;
    private final JButton btnEjecutar;
    private File archivoSeleccionado;

    public InterfazBloques() {
        setTitle("Cifrador por Bloques (DES / AES) - ESCOM IPN");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(580, 460);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));
        panelPrincipal.setBorder(new EmptyBorder(15, 20, 15, 20));

        // 1. Selección de Algoritmo y Operación
        JPanel panelTop = new JPanel(new GridLayout(1, 2, 15, 0));

        JPanel panelAlg = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAlg.setBorder(BorderFactory.createTitledBorder("Algoritmo"));
        cmbAlgoritmo = new JComboBox<>(CifradorBloques.Algoritmo.values());
        cmbAlgoritmo.addActionListener(e -> actualizarEtiquetasLongitud());
        panelAlg.add(new JLabel("Seleccionar: "));
        panelAlg.add(cmbAlgoritmo);

        JPanel panelOp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelOp.setBorder(BorderFactory.createTitledBorder("Operación"));
        rbCifrar = new JRadioButton("Cifrado", true);
        rbDescifrar = new JRadioButton("Descifrado");
        ButtonGroup grupoOp = new ButtonGroup();
        grupoOp.add(rbCifrar);
        grupoOp.add(rbDescifrar);
        panelOp.add(rbCifrar);
        panelOp.add(rbDescifrar);

        panelTop.add(panelAlg);
        panelTop.add(panelOp);
        panelPrincipal.add(panelTop);
        panelPrincipal.add(Box.createVerticalStrut(10));

        // 2. Modos de Operación
        JPanel panelModos = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        panelModos.setBorder(BorderFactory.createTitledBorder("Modo de Operación"));
        ButtonGroup grupoModos = new ButtonGroup();
        for (CifradorBloques.Modo modo : CifradorBloques.Modo.values()) {
            JRadioButton rb = new JRadioButton(modo.name(), modo == CifradorBloques.Modo.ECB);
            rb.addActionListener(e -> txtIV.setEnabled(modo.requiereIV));
            grupoModos.add(rb);
            panelModos.add(rb);
            rbModos.put(modo, rb);
        }
        panelPrincipal.add(panelModos);
        panelPrincipal.add(Box.createVerticalStrut(10));

        // 3. Campos de Archivo, Llave e IV
        JPanel panelCampos = new JPanel(new GridBagLayout());
        panelCampos.setBorder(BorderFactory.createTitledBorder("Parámetros de Entrada"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.2;
        panelCampos.add(new JLabel("Archivo (.bmp):"), gbc);

        txtArchivo = new JTextField();
        txtArchivo.setEditable(false);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.6;
        panelCampos.add(txtArchivo, gbc);

        JButton btnBuscar = new JButton("Examinar...");
        btnBuscar.addActionListener(e -> seleccionarArchivo());
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0.2;
        panelCampos.add(btnBuscar, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.2;
        panelCampos.add(new JLabel("Llave (K):"), gbc);

        txtLlave = new JTextField();
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panelCampos.add(txtLlave, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.2;
        panelCampos.add(new JLabel("Vector C0 (IV):"), gbc);

        txtIV.setEnabled(false); // ECB inicia seleccionado
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panelCampos.add(txtIV, gbc);

        lblInfoLongitud = new JLabel();
        lblInfoLongitud.setForeground(new Color(0, 102, 153));
        lblInfoLongitud.setFont(new Font("SansSerif", Font.ITALIC, 11));
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panelCampos.add(lblInfoLongitud, gbc);
        actualizarEtiquetasLongitud();

        panelPrincipal.add(panelCampos);
        panelPrincipal.add(Box.createVerticalStrut(15));

        // 4. Botón principal
        btnEjecutar = new JButton("Ejecutar Proceso");
        btnEjecutar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnEjecutar.setBackground(new Color(108, 92, 231));
        btnEjecutar.setForeground(Color.WHITE);
        btnEjecutar.setOpaque(true);
        btnEjecutar.setBorderPainted(false);
        btnEjecutar.setFocusPainted(false);
        btnEjecutar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEjecutar.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        btnEjecutar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnEjecutar.addActionListener(e -> procesarArchivo());
        panelPrincipal.add(btnEjecutar);

        setContentPane(panelPrincipal);
    }

    private void actualizarEtiquetasLongitud() {
        CifradorBloques.Algoritmo alg = (CifradorBloques.Algoritmo) cmbAlgoritmo.getSelectedItem();
        if (alg != null) {
            lblInfoLongitud.setText(
                    "Requerido para " + alg.name() + ": Llave = " + alg.bytesBloque
                            + " bytes | C0 = " + alg.bytesBloque + " bytes");
        }
    }

    private void seleccionarArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Imágenes BMP (*.bmp)", "bmp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            archivoSeleccionado = chooser.getSelectedFile();
            txtArchivo.setText(archivoSeleccionado.getAbsolutePath());
        }
    }

    private CifradorBloques.Modo obtenerModoSeleccionado() {
        for (Map.Entry<CifradorBloques.Modo, JRadioButton> entry : rbModos.entrySet()) {
            if (entry.getValue().isSelected()) {
                return entry.getKey();
            }
        }
        return CifradorBloques.Modo.ECB;
    }

    private void procesarArchivo() {
        if (archivoSeleccionado == null || !archivoSeleccionado.isFile()) {
            JOptionPane.showMessageDialog(this, "Por favor selecciona un archivo .bmp válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        CifradorBloques.Algoritmo algoritmo = (CifradorBloques.Algoritmo) cmbAlgoritmo.getSelectedItem();
        CifradorBloques.Modo modo = obtenerModoSeleccionado();
        boolean esCifrado = rbCifrar.isSelected();
        String llave = txtLlave.getText();
        String iv = txtIV.getText();

        int longitudRequerida = algoritmo.bytesBloque;
        int lenLlave = llave.getBytes(StandardCharsets.UTF_8).length;
        if (lenLlave != longitudRequerida) {
            JOptionPane.showMessageDialog(this,
                    "La Llave debe tener exactamente " + longitudRequerida + " bytes para " + algoritmo.name()
                            + ".\nLongitud actual: " + lenLlave + " bytes.",
                    "Validación de Llave", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (modo.requiereIV) {
            int lenIV = iv.getBytes(StandardCharsets.UTF_8).length;
            if (lenIV != longitudRequerida) {
                JOptionPane.showMessageDialog(this,
                        "El Vector de Inicialización (C0) debe tener exactamente " + longitudRequerida
                                + " bytes para " + algoritmo.name() + ".\nLongitud actual: " + lenIV + " bytes.",
                        "Validación de Vector C0", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        btnEjecutar.setEnabled(false);
        String mensajeTrabajando = esCifrado
                ? "ESPERE UN MOMENTO ESTAMOS TRABAJANDO EN EL CIFRADO..."
                : "ESPERE UN MOMENTO ESTAMOS TRABAJANDO EN EL DESCIFRADO...";
        String tituloTrabajando = esCifrado ? "Cifrando archivo" : "Descifrando archivo";
        JOptionPane panelEspera = new JOptionPane(
                mensajeTrabajando,
                JOptionPane.INFORMATION_MESSAGE,
                JOptionPane.DEFAULT_OPTION,
                null,
                new Object[]{},
                null);
        JDialog dialogoEspera = panelEspera.createDialog(this, tituloTrabajando);
        dialogoEspera.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        SwingWorker<File, Void> worker = new SwingWorker<>() {
            @Override
            protected File doInBackground() throws Exception {
                return CifradorBloques.procesarBmp(archivoSeleccionado, algoritmo, modo, esCifrado, llave, iv);
            }

            @Override
            protected void done() {
                dialogoEspera.dispose();
                btnEjecutar.setEnabled(true);
                try {
                    File archivoSalida = get();
                    JOptionPane.showMessageDialog(InterfazBloques.this,
                            "Proceso completado exitosamente.\nArchivo guardado como:\n" + archivoSalida.getName(),
                            "Éxito", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(InterfazBloques.this,
                            "Error al procesar el archivo:\n" + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
        dialogoEspera.setVisible(true);
    }

    public static void main(String[] args) {
        System.setProperty("sun.java2d.xrender", "false");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            InterfazBloques ventana = new InterfazBloques();
            ventana.setVisible(true);
            ventana.revalidate();
            ventana.repaint();
        });
    }
}
