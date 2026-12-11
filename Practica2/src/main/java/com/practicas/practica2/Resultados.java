package com.practicas.practica2;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

public class Resultados extends JFrame {

    private JPanel jPanel1;
    private JScrollPane jScrollPane1;
    private JTextArea jTextArea1;

    public Resultados() {
        initComponents();
        setSize(500, 400);
    }

    private void initComponents() {
        jPanel1 = new JPanel();
        jScrollPane1 = new JScrollPane();
        jTextArea1 = new JTextArea();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setLayout(new BorderLayout());

        jTextArea1.setBackground(new Color(227, 227, 255));
        jTextArea1.setColumns(20);
        jTextArea1.setFont(new Font("Lucida Console", Font.PLAIN, 14));
        jTextArea1.setRows(5);
        jTextArea1.setBorder(BorderFactory.createTitledBorder(
                null,
                "Output",
                TitledBorder.DEFAULT_JUSTIFICATION,
                TitledBorder.DEFAULT_POSITION,
                new Font("Times New Roman", Font.BOLD, 14),
                new Color(153, 153, 0)
        ));
        jScrollPane1.setViewportView(jTextArea1);

        jPanel1.add(jScrollPane1, BorderLayout.CENTER);
        getContentPane().add(jPanel1, BorderLayout.CENTER);

        pack();
    }

    public void mostrarResultados(String texto) {
        jTextArea1.setText(texto);
        jTextArea1.setEditable(false);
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
            Logger.getLogger(Resultados.class.getName()).log(Level.SEVERE, null, ex);
        }

        EventQueue.invokeLater(() -> new Resultados().setVisible(true));
    }
}
