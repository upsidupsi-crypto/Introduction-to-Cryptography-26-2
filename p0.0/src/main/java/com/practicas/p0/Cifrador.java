package com.practicas.p0;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class Cifrador {
    public static void archivo(String ruta, boolean cifrar, int corrimiento) throws IOException {
        File archivoOriginal = new File(ruta);
        File destino = archivoDestino(archivoOriginal, cifrar);
        boolean bmp = archivoOriginal.getName().toLowerCase().endsWith(".bmp");
        int tCabecera = 54;

        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(archivoOriginal));
             BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(destino))) {
            int bmpByte;
            int c = 0;
            while ((bmpByte = bis.read()) != -1) {
                if (bmp && c < tCabecera) {
                    bos.write(bmpByte);
                } else {
                    int cbmp = cifrar
                            ? (bmpByte + corrimiento) & 0xFF
                            : (bmpByte - corrimiento) & 0xFF;
                    bos.write(cbmp);
                }
                c++;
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
