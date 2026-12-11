package com.practicas.practica2;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.EventQueue;
import java.awt.Font;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.WindowConstants;

public class Interfaz extends JFrame {

    private JTextField alfaA;
    private JTextField betaB;
    private JButton jButton1;
    private JLabel jLabel1;
    private JLabel jLabel2;
    private JLabel jLabel3;
    private JLabel jLabel4;
    private JPanel jPanel1;
    private JTextField moduloN;

    public Interfaz() {
        initComponents();
        setTitle("Sistema de cifrado");
        setSize(500, 400);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        jPanel1 = new JPanel();
        jLabel1 = new JLabel();
        jLabel2 = new JLabel();
        betaB = new JTextField();
        jLabel3 = new JLabel();
        moduloN = new JTextField();
        jLabel4 = new JLabel();
        alfaA = new JTextField();
        jButton1 = new JButton();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(null);

        jPanel1.setBackground(new Color(255, 204, 204));
        jPanel1.setLayout(null);

        jLabel1.setFont(new Font("Impact", Font.PLAIN, 24));
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setText("Sistema de cifrado");
        jLabel1.setToolTipText("");
        jPanel1.add(jLabel1);
        jLabel1.setBounds(120, 30, 230, 30);

        jLabel2.setFont(new Font("Tahoma", Font.BOLD, 14));
        jLabel2.setForeground(new Color(153, 153, 0));
        jLabel2.setText("Ingrese el valor de beta (b):");
        jPanel1.add(jLabel2);
        jLabel2.setBounds(30, 230, 230, 17);

        betaB.setFont(new Font("Lucida Console", Font.BOLD, 14));
        betaB.setHorizontalAlignment(JTextField.CENTER);
        betaB.setCursor(new Cursor(Cursor.TEXT_CURSOR));
        jPanel1.add(betaB);
        betaB.setBounds(280, 220, 160, 30);

        jLabel3.setFont(new Font("Tahoma", Font.BOLD, 14));
        jLabel3.setForeground(new Color(153, 153, 0));
        jLabel3.setText("Ingrese el valor del modulo (n):");
        jPanel1.add(jLabel3);
        jLabel3.setBounds(30, 110, 230, 17);

        moduloN.setFont(new Font("Lucida Console", Font.BOLD, 12));
        moduloN.setHorizontalAlignment(JTextField.CENTER);
        jPanel1.add(moduloN);
        moduloN.setBounds(280, 100, 160, 30);

        jLabel4.setFont(new Font("Tahoma", Font.BOLD, 14));
        jLabel4.setForeground(new Color(153, 153, 0));
        jLabel4.setText("Ingrese el valor de alfa (a):");
        jPanel1.add(jLabel4);
        jLabel4.setBounds(30, 170, 230, 17);

        alfaA.setFont(new Font("Lucida Console", Font.BOLD, 14));
        alfaA.setHorizontalAlignment(JTextField.CENTER);
        jPanel1.add(alfaA);
        alfaA.setBounds(280, 160, 160, 30);

        jButton1.setBackground(new Color(204, 102, 255));
        jButton1.setFont(new Font("Lucida Console", Font.BOLD, 14));
        jButton1.setForeground(new Color(255, 255, 255));
        jButton1.setText("Calcular");
        jButton1.addActionListener(evt -> jButton1ActionPerformed());
        jPanel1.add(jButton1);
        jButton1.setBounds(180, 290, 130, 30);

        getContentPane().add(jPanel1);
        jPanel1.setBounds(-1, -1, 530, 380);

        pack();
    }

    private void jButton1ActionPerformed() {
        try {
            int n = Integer.parseInt(moduloN.getText().trim());
            int a = Integer.parseInt(alfaA.getText().trim());
            int b = Integer.parseInt(betaB.getText().trim());

            String textoResultado = Practica2.procesarCifrado(n, a, b);

            Resultados ventanaRes = new Resultados();
            ventanaRes.mostrarResultados(textoResultado);
            ventanaRes.setVisible(true);
            ventanaRes.setLocationRelativeTo(null);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, ingresa solo números enteros válidos.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException ex) {
            Logger.getLogger(Interfaz.class.getName()).log(Level.SEVERE, null, ex);
        }

        EventQueue.invokeLater(() -> new Interfaz().setVisible(true));
    }
}
