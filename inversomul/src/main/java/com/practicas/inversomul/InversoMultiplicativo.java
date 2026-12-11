package com.practicas.inversomul;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class InversoMultiplicativo {
    public static int invert(int alpha, int n) {
        if (n <= 1) {
            return -1;
        }
        long a = Math.floorMod(alpha, n);
        for (int i = 1; i < n; i++) {
            if ((a * i) % n == 1) {
                return i;
            }
        }
        return -1;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.print("Ingresa el valor de \u03B1: ");
        String alphaLinea = br.readLine();
        System.out.print("Ingresa el valor del modulo n: ");
        String nLinea = br.readLine();
        if (alphaLinea == null || nLinea == null) {
            System.out.println("Entrada incompleta. Se esperaban dos números enteros.");
            return;
        }

        int alpha;
        int n;
        try {
            alpha = Integer.parseInt(alphaLinea.trim());
            n = Integer.parseInt(nLinea.trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: ingresa únicamente números enteros válidos.");
            return;
        }

        int resultado = invert(alpha, n);
        if (resultado != -1) {
            System.out.println("El inverso multiplicativo de " + alpha + " mod " + n + " es: " + resultado);
        } else {
            System.out.println("No existe el inverso multiplicativo para los datos ingresados.");
        }
    }
}
