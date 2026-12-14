package com.practicas.p0;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public class Cifrador {

    private static final int BMP_CABECERA = 54;

    public static void archivo(String ruta, boolean cifrar, int corrimiento) throws IOException {
        if (ruta.toLowerCase().endsWith(".bmp")) {
            archivoBmp(ruta, cifrar, corrimiento, corrimiento, corrimiento);
        } else {
            archivoTxt(ruta, cifrar, corrimiento);
        }
    }

    public static void archivoTxt(String ruta, boolean cifrar, int corrimiento) throws IOException {
        File archivoOriginal = new File(ruta);
        File destino = archivoDestino(archivoOriginal, cifrar);
        int desplazamiento = cifrar ? corrimiento : -corrimiento;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivoOriginal), StandardCharsets.UTF_8));
             BufferedWriter bw = new BufferedWriter(
                     new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            int ch;
            while ((ch = br.read()) != -1) {
                if (ch >= 'A' && ch <= 'Z') {
                    int cifrado = 'A' + Math.floorMod((ch - 'A') + desplazamiento, 26);
                    bw.write(cifrado);
                } else if (ch >= 'a' && ch <= 'z') {
                    int cifrado = 'a' + Math.floorMod((ch - 'a') + desplazamiento, 26);
                    bw.write(cifrado);
                } else {
                    bw.write(ch);
                }
            }
        }
    }

    public static void archivoBmp(String ruta, boolean cifrar, int corrR, int corrG, int corrB) throws IOException {
        File archivoOriginal = new File(ruta);
        File destino = archivoDestino(archivoOriginal, cifrar);
        int dR = cifrar ? corrR : -corrR;
        int dG = cifrar ? corrG : -corrG;
        int dB = cifrar ? corrB : -corrB;

        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(archivoOriginal));
             BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(destino))) {
            byte[] cabecera = bis.readNBytes(BMP_CABECERA);
            if (cabecera.length < BMP_CABECERA || cabecera[0] != 'B' || cabecera[1] != 'M') {
                throw new IOException("El archivo no tiene una cabecera BMP válida de 54 bytes.");
            }
            bos.write(cabecera);

            ByteBuffer bb = ByteBuffer.wrap(cabecera).order(ByteOrder.LITTLE_ENDIAN);
            int ancho = bb.getInt(18);
            int alto = Math.abs(bb.getInt(22));
            int bytesPorFila = ancho * 3;
            int padding = (4 - (bytesPorFila % 4)) % 4;
            byte[] fila = new byte[bytesPorFila];
            byte[] padBytes = new byte[padding];

            for (int y = 0; y < alto; y++) {
                int leidos = bis.readNBytes(fila, 0, bytesPorFila);
                if (leidos < bytesPorFila) {
                    throw new IOException("Datos de píxeles BMP incompletos en la fila " + y);
                }
                // En BMP de 24 bits los canales se almacenan en orden BGR
                for (int x = 0; x < bytesPorFila; x += 3) {
                    fila[x] = (byte) ((Byte.toUnsignedInt(fila[x]) + dB) & 0xFF);
                    fila[x + 1] = (byte) ((Byte.toUnsignedInt(fila[x + 1]) + dG) & 0xFF);
                    fila[x + 2] = (byte) ((Byte.toUnsignedInt(fila[x + 2]) + dR) & 0xFF);
                }
                bos.write(fila);
                if (padding > 0) {
                    int padLeidos = bis.readNBytes(padBytes, 0, padding);
                    if (padLeidos > 0) {
                        bos.write(padBytes, 0, padLeidos);
                    }
                }
            }
        }
    }

    private static File archivoDestino(File archivo, boolean cifrar) {
        String nombre = archivo.getName();
        int punto = nombre.lastIndexOf('.');
        String sufijo = cifrar ? "_E" : "_D";
        String nuevoNombre = (punto == -1)
                ? nombre + sufijo
                : nombre.substring(0, punto) + sufijo + nombre.substring(punto);
        return new File(archivo.getParentFile(), nuevoNombre);
    }
}
