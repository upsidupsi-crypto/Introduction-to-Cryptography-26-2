package com.practicas.p0;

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
import java.io.IOException;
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
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

public class InterfazP0 extends JFrame {

    private final PanelCifrador panelPrincipal;

    public InterfazP0() {
        setTitle("Cifrador por Corrimiento <3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panelPrincipal = new PanelCifrador(this);
        setContentPane(panelPrincipal);

        setSize(700, 500);
        setLocationRelativeTo(null);
    }

    static PanelCifrador crearPanelHeadless() {
        return new PanelCifrador(null);
    }

    static class PanelCifrador extends JPanel {
        private final Component parentWindow;
        private final JTabbedPane tabs;
        private final JTextField txtCorrimiento;
        private final JTextField txtR;
        private final JTextField txtG;
        private final JTextField txtB;

        PanelCifrador(Component parentWindow) {
            super(new BorderLayout());
            this.parentWindow = parentWindow;
            setBackground(new Color(250, 246, 248));

            JPanel headerPanel = new JPanel(new GridLayout(1, 1));
            headerPanel.setOpaque(false);
            headerPanel.setBorder(new EmptyBorder(28, 0, 14, 0));

            JLabel title = new JLabel("Cifrador por Corrimiento", SwingConstants.CENTER);
            title.setFont(new Font("Montserrat", Font.BOLD, 30));
            title.setForeground(new Color(45, 52, 54));
            headerPanel.add(title);
            add(headerPanel, BorderLayout.NORTH);

            tabs = new JTabbedPane();
            tabs.setFont(new Font("Montserrat", Font.BOLD, 15));
            tabs.setBorder(new EmptyBorder(0, 28, 22, 28));

            txtCorrimiento = crearCampoTexto(5);
            txtR = crearCampoTexto(4);
            txtG = crearCampoTexto(4);
            txtB = crearCampoTexto(4);

            tabs.addTab("Archivo .TXT", crearTabTxt());
            tabs.addTab("Archivo .BMP (RGB)", crearTabBmp());
            add(tabs, BorderLayout.CENTER);
        }

        void seleccionarTab(int index) {
            tabs.setSelectedIndex(index);
        }

        void setTxtCorrimiento(String val) {
            txtCorrimiento.setText(val);
        }

        void setRgb(String r, String g, String b) {
            txtR.setText(r);
            txtG.setText(g);
            txtB.setText(b);
        }

        private JPanel crearTabTxt() {
            JPanel tab = new JPanel(new BorderLayout());
            tab.setBackground(new Color(250, 246, 248));

            JPanel centerWrapper = new JPanel(new GridBagLayout());
            centerWrapper.setOpaque(false);

            JPanel cardPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 32));
            cardPanel.setBackground(Color.WHITE);
            cardPanel.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(223, 230, 233), 1, true),
                    new EmptyBorder(10, 45, 10, 45)
            ));

            JLabel lblCorrimiento = crearEtiqueta("Valor del corrimiento:");
            cardPanel.add(lblCorrimiento);
            cardPanel.add(txtCorrimiento);
            centerWrapper.add(cardPanel);
            tab.add(centerWrapper, BorderLayout.CENTER);

            JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 45, 24));
            footerPanel.setOpaque(false);

            JButton bCifrar = crearBoton("Cifrar TXT", new Color(108, 92, 231));
            JButton bDescifrar = crearBoton("Descifrar TXT", new Color(225, 112, 85));
            bCifrar.addActionListener(e -> ejecutarTxt(true));
            bDescifrar.addActionListener(e -> ejecutarTxt(false));

            footerPanel.add(bCifrar);
            footerPanel.add(bDescifrar);
            tab.add(footerPanel, BorderLayout.SOUTH);
            return tab;
        }

        private JPanel crearTabBmp() {
            JPanel tab = new JPanel(new BorderLayout());
            tab.setBackground(new Color(250, 246, 248));

            JPanel centerWrapper = new JPanel(new GridBagLayout());
            centerWrapper.setOpaque(false);

            JPanel cardPanel = new JPanel(new GridBagLayout());
            cardPanel.setBackground(Color.WHITE);
            cardPanel.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(223, 230, 233), 1, true),
                    new EmptyBorder(22, 36, 22, 36)
            ));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 12, 6, 12);
            gbc.gridy = 0;

            gbc.gridx = 0;
            cardPanel.add(crearEtiqueta("R:"), gbc);
            gbc.gridx = 1;
            cardPanel.add(txtR, gbc);
            gbc.gridx = 2;
            cardPanel.add(crearEtiqueta("G:"), gbc);
            gbc.gridx = 3;
            cardPanel.add(txtG, gbc);
            gbc.gridx = 4;
            cardPanel.add(crearEtiqueta("B:"), gbc);
            gbc.gridx = 5;
            cardPanel.add(txtB, gbc);

            centerWrapper.add(cardPanel);
            tab.add(centerWrapper, BorderLayout.CENTER);

            JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 45, 24));
            footerPanel.setOpaque(false);

            JButton bCifrar = crearBoton("Cifrar BMP", new Color(108, 92, 231));
            JButton bDescifrar = crearBoton("Descifrar BMP", new Color(225, 112, 85));
            bCifrar.addActionListener(e -> ejecutarBmp(true));
            bDescifrar.addActionListener(e -> ejecutarBmp(false));

            footerPanel.add(bCifrar);
            footerPanel.add(bDescifrar);
            tab.add(footerPanel, BorderLayout.SOUTH);
            return tab;
        }

        private JLabel crearEtiqueta(String texto) {
            JLabel lbl = new JLabel(texto);
            lbl.setFont(new Font("Montserrat", Font.BOLD, 19));
            lbl.setForeground(new Color(45, 52, 54));
            return lbl;
        }

        private JTextField crearCampoTexto(int columnas) {
            JTextField campo = new JTextField(columnas);
            campo.setFont(new Font("Montserrat", Font.BOLD, 22));
            campo.setHorizontalAlignment(JTextField.CENTER);
            campo.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(162, 155, 254), 2, true),
                    new EmptyBorder(7, 10, 7, 10)
            ));
            return campo;
        }

        private JButton crearBoton(String texto, Color colorFondo) {
            JButton boton = new JButton(texto);
            boton.setFont(new Font("Montserrat", Font.BOLD, 17));
            boton.setForeground(Color.WHITE);
            boton.setBackground(colorFondo);
            boton.setOpaque(true);
            boton.setContentAreaFilled(true);
            boton.setBorderPainted(false);
            boton.setFocusPainted(false);
            boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            boton.setBorder(BorderFactory.createEmptyBorder(14, 36, 14, 36));
            return boton;
        }

        private Integer leerEntero(JTextField campo, String nombre) {
            String text = campo.getText().trim();
            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(parentWindow,
                        "Por favor, ingresa un valor para " + nombre + ".",
                        "Dato faltante",
                        JOptionPane.WARNING_MESSAGE);
                return null;
            }
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(parentWindow,
                        "Ingresa únicamente números enteros en " + nombre + ".",
                        "Error de formato",
                        JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }

        private void ejecutarTxt(boolean cifrar) {
            Integer corrimiento = leerEntero(txtCorrimiento, "el corrimiento");
            if (corrimiento == null) {
                return;
            }
            seleccionarYProcesar(cifrar, "Archivos TXT", "txt",
                    ruta -> Cifrador.archivoTxt(ruta, cifrar, corrimiento));
        }

        private void ejecutarBmp(boolean cifrar) {
            Integer r = leerEntero(txtR, "R");
            if (r == null) {
                return;
            }
            Integer g = leerEntero(txtG, "G");
            if (g == null) {
                return;
            }
            Integer b = leerEntero(txtB, "B");
            if (b == null) {
                return;
            }
            seleccionarYProcesar(cifrar, "Imágenes BMP", "bmp",
                    ruta -> Cifrador.archivoBmp(ruta, cifrar, r, g, b));
        }

        @FunctionalInterface
        private interface ProcesadorArchivo {
            void procesar(String ruta) throws IOException;
        }

        private void seleccionarYProcesar(boolean cifrar, String descFiltro, String ext, ProcesadorArchivo accion) {
            JFileChooser selectorArchivo = new JFileChooser();
            selectorArchivo.setDialogTitle(cifrar ? "Selecciona el archivo para Cifrar" : "Selecciona el archivo para Descifrar");
            selectorArchivo.setFileFilter(new FileNameExtensionFilter(descFiltro, ext));

            if (selectorArchivo.showOpenDialog(parentWindow) == JFileChooser.APPROVE_OPTION) {
                File archivoSeleccionado = selectorArchivo.getSelectedFile();
                String mensajeTrabajando = cifrar
                        ? "ESPERE UN MOMENTO ESTAMOS TRABAJANDO EN EL CIFRADO..."
                        : "ESPERE UN MOMENTO ESTAMOS TRABAJANDO EN EL DESCIFRADO...";
                String tituloTrabajando = cifrar ? "Cifrando archivo" : "Descifrando archivo";

                JOptionPane panelEspera = new JOptionPane(mensajeTrabajando, JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
                JDialog dialogoEspera = panelEspera.createDialog(parentWindow, tituloTrabajando);
                dialogoEspera.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

                new Thread(() -> {
                    try {
                        accion.procesar(archivoSeleccionado.getAbsolutePath());
                        SwingUtilities.invokeLater(() -> {
                            dialogoEspera.dispose();
                            JOptionPane.showMessageDialog(parentWindow,
                                    "¡Proceso terminado con éxito!\nRevisa la carpeta original.",
                                    "Éxito",
                                    JOptionPane.INFORMATION_MESSAGE);
                        });
                    } catch (IOException e) {
                        SwingUtilities.invokeLater(() -> {
                            dialogoEspera.dispose();
                            JOptionPane.showMessageDialog(parentWindow,
                                    "Ocurrió un error:\n" + e.getMessage(),
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE);
                        });
                    }
                }).start();
                dialogoEspera.setVisible(true);
            }
        }
    }

    public static void main(String[] args) {
        System.setProperty("sun.java2d.xrender", "false");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            InterfazP0 ventana = new InterfazP0();
            ventana.setVisible(true);
            ventana.revalidate();
            ventana.repaint();
        });
    }
}
