package com.practicas.bloques;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Interfaz gráfica Swing para cifrar y descifrar imágenes BMP por bloques (DES / AES).
 */
public class InterfazBloques extends JFrame {

    private static final Color COLOR_FONDO = new Color(250, 246, 248);
    private static final Color COLOR_TEXTO = new Color(45, 52, 54);
    private static final Color COLOR_TEXTO_ATENUADO = new Color(178, 190, 195);
    private static final Color COLOR_TARJETA_BORDE = new Color(223, 230, 233);
    private static final Color COLOR_ACENTO = new Color(108, 92, 231);
    private static final Color COLOR_SECUNDARIO = new Color(162, 155, 254);
    private static final Color COLOR_CORAL = new Color(225, 112, 85);
    private static final Color COLOR_PILL_INACTIVA = new Color(241, 239, 253);
    private static final Color COLOR_PILL_BORDE = new Color(216, 210, 254);
    private static final Color COLOR_CAMPO_DESHABILITADO = new Color(241, 242, 246);
    private static final String FUENTE_UI = "Montserrat";

    public InterfazBloques() {
        setTitle("Cifrador por Bloques");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new PanelBloques(this));
        setSize(720, 540);
        setMinimumSize(new Dimension(680, 500));
        setLocationRelativeTo(null);
    }

    static PanelBloques crearPanelHeadless() {
        return new PanelBloques(null);
    }

    static class PanelBloques extends JPanel {
        private final Component parentWindow;
        private final JTabbedPane tabs;
        private final Map<CifradorBloques.Algoritmo, TabAlgoritmo> tabsPorAlgoritmo =
                new EnumMap<>(CifradorBloques.Algoritmo.class);
        private File ultimoDirectorio;

        PanelBloques(Component parentWindow) {
            super(new BorderLayout());
            this.parentWindow = parentWindow;
            setBackground(COLOR_FONDO);

            JPanel headerPanel = new JPanel(new GridLayout(1, 1));
            headerPanel.setOpaque(false);
            headerPanel.setBorder(new EmptyBorder(24, 0, 12, 0));

            JLabel title = new JLabel("Cifrador por Bloques", SwingConstants.CENTER);
            title.setFont(new Font(FUENTE_UI, Font.BOLD, 30));
            title.setForeground(COLOR_TEXTO);
            headerPanel.add(title);
            add(headerPanel, BorderLayout.NORTH);

            tabs = new JTabbedPane();
            tabs.setFont(new Font(FUENTE_UI, Font.BOLD, 15));
            tabs.setBorder(new EmptyBorder(0, 28, 18, 28));

            for (CifradorBloques.Algoritmo algoritmo : CifradorBloques.Algoritmo.values()) {
                TabAlgoritmo tab = new TabAlgoritmo(algoritmo);
                tabsPorAlgoritmo.put(algoritmo, tab);
                tabs.addTab(algoritmo.name(), tab);
            }
            add(tabs, BorderLayout.CENTER);
        }

        void seleccionarTab(CifradorBloques.Algoritmo algoritmo) {
            tabs.setSelectedComponent(tabsPorAlgoritmo.get(algoritmo));
        }

        TabAlgoritmo obtenerTab(CifradorBloques.Algoritmo algoritmo) {
            return tabsPorAlgoritmo.get(algoritmo);
        }

        final class TabAlgoritmo extends JPanel {
            private final CifradorBloques.Algoritmo algoritmo;
            private final Map<CifradorBloques.Modo, BotonRedondeado> botonesModo =
                    new EnumMap<>(CifradorBloques.Modo.class);
            private final JTextField txtArchivo;
            private final JTextField txtLlave;
            private final JLabel lblVector;
            private final JTextField txtIV;
            private final BotonRedondeado btnCifrar;
            private final BotonRedondeado btnDescifrar;

            private CifradorBloques.Modo modoSeleccionado = CifradorBloques.Modo.ECB;
            private File archivoSeleccionado;

            private final Border bordeCampoActivo = crearBordeCampo(COLOR_SECUNDARIO);
            private final Border bordeCampoInactivo = crearBordeCampo(COLOR_TARJETA_BORDE);

            TabAlgoritmo(CifradorBloques.Algoritmo algoritmo) {
                super(new BorderLayout());
                this.algoritmo = algoritmo;
                setBackground(COLOR_FONDO);

                JPanel centerWrapper = new JPanel(new GridBagLayout());
                centerWrapper.setOpaque(false);

                JPanel cardPanel = new JPanel(new GridBagLayout());
                cardPanel.setBackground(Color.WHITE);
                cardPanel.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_TARJETA_BORDE, 1, true),
                        new EmptyBorder(24, 34, 24, 34)
                ));

                GridBagConstraints gbc = new GridBagConstraints();
                gbc.insets = new Insets(9, 10, 9, 10);
                gbc.anchor = GridBagConstraints.WEST;

                // Fila 0: Modo
                gbc.gridx = 0;
                gbc.gridy = 0;
                gbc.fill = GridBagConstraints.NONE;
                gbc.weightx = 0;
                cardPanel.add(crearEtiqueta("Modo:"), gbc);

                JPanel panelModos = new JPanel(new GridLayout(1, CifradorBloques.Modo.values().length, 8, 0));
                panelModos.setOpaque(false);
                for (CifradorBloques.Modo modo : CifradorBloques.Modo.values()) {
                    BotonRedondeado pill = new BotonRedondeado(modo.name(), 18);
                    pill.setFont(new Font(FUENTE_UI, Font.BOLD, 13));
                    pill.setBorder(new EmptyBorder(8, 14, 8, 14));
                    pill.addActionListener(e -> seleccionarModo(modo));
                    botonesModo.put(modo, pill);
                    panelModos.add(pill);
                }
                gbc.gridx = 1;
                gbc.gridwidth = 2;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.weightx = 1.0;
                cardPanel.add(panelModos, gbc);

                // Fila 1: Archivo
                gbc.gridx = 0;
                gbc.gridy = 1;
                gbc.gridwidth = 1;
                gbc.fill = GridBagConstraints.NONE;
                gbc.weightx = 0;
                cardPanel.add(crearEtiqueta("Archivo:"), gbc);

                txtArchivo = crearCampoTexto(18);
                txtArchivo.setEditable(false);
                txtArchivo.setBackground(Color.WHITE);
                gbc.gridx = 1;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.weightx = 1.0;
                cardPanel.add(txtArchivo, gbc);

                BotonRedondeado btnSeleccionar = new BotonRedondeado("Seleccionar", 14);
                btnSeleccionar.setColores(COLOR_SECUNDARIO, null);
                btnSeleccionar.setForeground(Color.WHITE);
                btnSeleccionar.setFont(new Font(FUENTE_UI, Font.BOLD, 14));
                btnSeleccionar.setBorder(new EmptyBorder(9, 18, 9, 18));
                btnSeleccionar.addActionListener(e -> seleccionarArchivo());
                gbc.gridx = 2;
                gbc.fill = GridBagConstraints.NONE;
                gbc.weightx = 0;
                cardPanel.add(btnSeleccionar, gbc);

                // Fila 2: Llave (K)
                gbc.gridx = 0;
                gbc.gridy = 2;
                cardPanel.add(crearEtiqueta("Llave (K):"), gbc);

                txtLlave = crearCampoTexto(22);
                gbc.gridx = 1;
                gbc.gridwidth = 2;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.weightx = 1.0;
                cardPanel.add(txtLlave, gbc);

                // Fila 3: Vector (C0)
                gbc.gridx = 0;
                gbc.gridy = 3;
                gbc.gridwidth = 1;
                gbc.fill = GridBagConstraints.NONE;
                gbc.weightx = 0;
                lblVector = crearEtiqueta("Vector (C0):");
                cardPanel.add(lblVector, gbc);

                txtIV = crearCampoTexto(22);
                gbc.gridx = 1;
                gbc.gridwidth = 2;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.weightx = 1.0;
                cardPanel.add(txtIV, gbc);

                centerWrapper.add(cardPanel);
                add(centerWrapper, BorderLayout.CENTER);

                // Botones inferiores
                JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 45, 22));
                footerPanel.setOpaque(false);

                btnCifrar = crearBotonAccion("Cifrar", COLOR_ACENTO);
                btnDescifrar = crearBotonAccion("Descifrar", COLOR_CORAL);
                btnCifrar.addActionListener(e -> procesar(true));
                btnDescifrar.addActionListener(e -> procesar(false));

                footerPanel.add(btnCifrar);
                footerPanel.add(btnDescifrar);
                add(footerPanel, BorderLayout.SOUTH);

                seleccionarModo(CifradorBloques.Modo.ECB);
            }

            void seleccionarModo(CifradorBloques.Modo modo) {
                this.modoSeleccionado = modo;
                for (Map.Entry<CifradorBloques.Modo, BotonRedondeado> entry : botonesModo.entrySet()) {
                    boolean activo = entry.getKey() == modo;
                    BotonRedondeado pill = entry.getValue();
                    if (activo) {
                        pill.setColores(COLOR_ACENTO, null);
                        pill.setForeground(Color.WHITE);
                    } else {
                        pill.setColores(COLOR_PILL_INACTIVA, COLOR_PILL_BORDE);
                        pill.setForeground(COLOR_TEXTO);
                    }
                }
                boolean requiereIV = modo.requiereIV;
                txtIV.setEnabled(requiereIV);
                txtIV.setBackground(requiereIV ? Color.WHITE : COLOR_CAMPO_DESHABILITADO);
                txtIV.setBorder(requiereIV ? bordeCampoActivo : bordeCampoInactivo);
                lblVector.setForeground(requiereIV ? COLOR_TEXTO : COLOR_TEXTO_ATENUADO);
            }

            void setEstadoPrueba(File archivo, String llave, String iv) {
                this.archivoSeleccionado = archivo;
                txtArchivo.setText(archivo != null ? archivo.getName() : "");
                txtArchivo.setToolTipText(archivo != null ? archivo.getAbsolutePath() : null);
                txtLlave.setText(llave != null ? llave : "");
                txtIV.setText(iv != null ? iv : "");
            }

            private void seleccionarArchivo() {
                JFileChooser chooser = ultimoDirectorio != null
                        ? new JFileChooser(ultimoDirectorio)
                        : new JFileChooser();
                chooser.setDialogTitle("Seleccionar imagen BMP");
                chooser.setFileFilter(new FileNameExtensionFilter("Imágenes BMP (*.bmp)", "bmp"));
                if (chooser.showOpenDialog(parentWindow) == JFileChooser.APPROVE_OPTION) {
                    archivoSeleccionado = chooser.getSelectedFile();
                    ultimoDirectorio = archivoSeleccionado.getParentFile();
                    txtArchivo.setText(archivoSeleccionado.getName());
                    txtArchivo.setToolTipText(archivoSeleccionado.getAbsolutePath());
                }
            }

            private void procesar(boolean esCifrado) {
                if (archivoSeleccionado == null || !archivoSeleccionado.isFile()) {
                    JOptionPane.showMessageDialog(
                            parentWindow,
                            "Por favor selecciona un archivo .bmp válido.",
                            "Dato faltante",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String llave = txtLlave.getText();
                String iv = txtIV.getText();
                int bytesRequeridos = algoritmo.bytesBloque;

                int lenLlave = llave.getBytes(StandardCharsets.UTF_8).length;
                if (lenLlave != bytesRequeridos) {
                    JOptionPane.showMessageDialog(
                            parentWindow,
                            "La Llave (K) debe tener exactamente " + bytesRequeridos + " bytes para "
                                    + algoritmo.name() + ".\nLongitud actual: " + lenLlave + " bytes.",
                            "Validación de Llave",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (modoSeleccionado.requiereIV) {
                    int lenIV = iv.getBytes(StandardCharsets.UTF_8).length;
                    if (lenIV != bytesRequeridos) {
                        JOptionPane.showMessageDialog(
                                parentWindow,
                                "El Vector (C0) debe tener exactamente " + bytesRequeridos + " bytes para "
                                        + algoritmo.name() + ".\nLongitud actual: " + lenIV + " bytes.",
                                "Validación de Vector C0",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                btnCifrar.setEnabled(false);
                btnDescifrar.setEnabled(false);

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
                JDialog dialogoEspera = panelEspera.createDialog(parentWindow, tituloTrabajando);
                dialogoEspera.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

                final File archivoObjetivo = archivoSeleccionado;
                final CifradorBloques.Modo modoObjetivo = modoSeleccionado;

                SwingWorker<File, Void> worker = new SwingWorker<>() {
                    @Override
                    protected File doInBackground() throws Exception {
                        return CifradorBloques.procesarBmp(
                                archivoObjetivo, algoritmo, modoObjetivo, esCifrado, llave, iv);
                    }

                    @Override
                    protected void done() {
                        dialogoEspera.dispose();
                        btnCifrar.setEnabled(true);
                        btnDescifrar.setEnabled(true);
                        try {
                            File archivoSalida = get();
                            JOptionPane.showMessageDialog(
                                    parentWindow,
                                    "Proceso completado con éxito.\nArchivo guardado como:\n"
                                            + archivoSalida.getName(),
                                    "Éxito",
                                    JOptionPane.INFORMATION_MESSAGE);
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        } catch (ExecutionException ex) {
                            Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                            JOptionPane.showMessageDialog(
                                    parentWindow,
                                    "Ocurrió un error al procesar el archivo:\n" + causa.getMessage(),
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE);
                        }
                    }
                };

                worker.execute();
                dialogoEspera.setVisible(true);
            }
        }

        private static JLabel crearEtiqueta(String texto) {
            JLabel lbl = new JLabel(texto);
            lbl.setFont(new Font(FUENTE_UI, Font.BOLD, 16));
            lbl.setForeground(COLOR_TEXTO);
            return lbl;
        }

        private static JTextField crearCampoTexto(int columnas) {
            JTextField campo = new JTextField(columnas);
            campo.setFont(new Font(FUENTE_UI, Font.BOLD, 16));
            campo.setForeground(COLOR_TEXTO);
            campo.setBorder(crearBordeCampo(COLOR_SECUNDARIO));
            return campo;
        }

        private static Border crearBordeCampo(Color colorBorde) {
            return BorderFactory.createCompoundBorder(
                    new LineBorder(colorBorde, 2, true),
                    new EmptyBorder(8, 12, 8, 12)
            );
        }

        private static BotonRedondeado crearBotonAccion(String texto, Color colorFondo) {
            BotonRedondeado boton = new BotonRedondeado(texto, 16);
            boton.setColores(colorFondo, null);
            boton.setFont(new Font(FUENTE_UI, Font.BOLD, 17));
            boton.setForeground(Color.WHITE);
            boton.setBorder(new EmptyBorder(14, 42, 14, 42));
            return boton;
        }
    }

    private static final class BotonRedondeado extends JButton {
        private final int radio;
        private Color colorFondo = COLOR_ACENTO;
        private Color colorBorde;

        BotonRedondeado(String texto, int radio) {
            super(texto);
            this.radio = radio;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        void setColores(Color fondo, Color borde) {
            this.colorFondo = fondo;
            this.colorBorde = borde;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = colorFondo;
            if (!isEnabled()) {
                fill = new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), 135);
            } else if (getModel().isPressed()) {
                fill = fill.darker();
            } else if (getModel().isRollover()) {
                fill = ajustarBrillo(fill, 1.07f);
            }

            int w = getWidth();
            int h = getHeight();
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, radio, radio);

            if (colorBorde != null) {
                g2.setColor(colorBorde);
                g2.drawRoundRect(0, 0, w - 1, h - 1, radio, radio);
            }
            g2.dispose();
            super.paintComponent(g);
        }

        private static Color ajustarBrillo(Color c, float factor) {
            int r = Math.min(255, Math.round(c.getRed() * factor));
            int g = Math.min(255, Math.round(c.getGreen() * factor));
            int b = Math.min(255, Math.round(c.getBlue() * factor));
            return new Color(r, g, b, c.getAlpha());
        }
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
