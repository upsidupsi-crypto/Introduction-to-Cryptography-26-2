package com.practicas.practica2;

public class Practica2 {

    public static int gcd(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    public static int modInverse(int a, int m) {
        if (m <= 1) {
            return 0;
        }
        int m0 = m;
        a = Math.floorMod(a, m);
        if (gcd(a, m) != 1) {
            throw new IllegalArgumentException("No existe inverso multiplicativo.");
        }

        int x0 = 0;
        int x1 = 1;
        while (a > 1) {
            int q = a / m;
            int t = m;
            m = a % m;
            a = t;
            t = x0;
            x0 = x1 - q * x0;
            x1 = t;
        }
        if (x1 < 0) {
            x1 += m0;
        }
        return x1;
    }

    public static String procesarCifrado(int n, int a, int b) throws Exception {
        if (n <= 1) {
            throw new Exception("El módulo n debe ser mayor que 1.");
        }
        if (a >= n || b >= n || a <= 0 || b < 0) {
            throw new Exception("Alfa y beta deben ser menores que n y positivos.");
        }
        if (gcd(a, n) != 1) {
            throw new Exception("Alfa (" + a + ") no tiene inverso multiplicativo módulo " + n + ".");
        }

        int aInv = modInverse(a, n);
        int minusBMod = (n - (b % n)) % n;
        long dk2Const = ((long) aInv * minusBMod) % n;

        return String.format(
                "\n\nn=%d  a=%d  b=%d  \n\n\n\n"
                + "Función de cifrado:      EK     C=%dp+%d mod %d\n\n"
                + "Funciones de descifrado: DK1    p=%d[C+%d] mod %d\n"
                + "                         DK2    p=%dC+%d mod %d",
                n, a, b, a, b, n, aInv, minusBMod, n, aInv, dk2Const, n
        );
    }
}
