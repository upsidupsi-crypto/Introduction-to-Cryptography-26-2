package com.practicas.des;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class CifradorDES {

    public static void archivo(String ruta, boolean cifrar, String claveStr) throws Exception {
        File archivoOriginal = new File(ruta);
        File destino = archivoDestino(archivoOriginal, cifrar);
        boolean bmp = archivoOriginal.getName().toLowerCase().endsWith(".bmp");
        int tCabecera = 54;

        // DES requiere una clave de exactamente 8 bytes (64 bits)
        byte[] keyBytes = Arrays.copyOf(claveStr.getBytes(StandardCharsets.UTF_8), 8);
        SecretKeySpec key = new SecretKeySpec(keyBytes, "DES");

        // Usamos DES en modo ECB (Electronic Codebook)
        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(cifrar ? Cipher.ENCRYPT_MODE : Cipher.DECRYPT_MODE, key);

        try (FileInputStream fis = new FileInputStream(archivoOriginal);
             FileOutputStream fos = new FileOutputStream(destino)) {

            // Si es un BMP, copiamos la cabecera intacta para no corromper la imagen
            if (bmp) {
                byte[] cabecera = fis.readNBytes(tCabecera);
                if (cabecera.length > 0) {
                    fos.write(cabecera);
                }
            }

            // Procesamos el resto del archivo (o el archivo completo si es TXT) en bloques
            byte[] buffer = new byte[8192];
            int leidos;
            while ((leidos = fis.read(buffer)) != -1) {
                byte[] output = cipher.update(buffer, 0, leidos);
                if (output != null) {
                    fos.write(output);
                }
            }

            // Finalizamos el cifrado/descifrado (aplica el padding)
            byte[] outputBytes = cipher.doFinal();
            if (outputBytes != null) {
                fos.write(outputBytes);
            }
        }
    }

    private static File archivoDestino(File archivo, boolean cifrar) {
        String nombre = archivo.getName();
        int punto = nombre.lastIndexOf('.');
        String sufijo = cifrar ? "_E_DES" : "_D_DES";
        String nuevoNombre = (punto == -1)
                ? nombre + sufijo
                : nombre.substring(0, punto) + sufijo + nombre.substring(punto);
        return new File(archivo.getParentFile(), nuevoNombre);
    }
}
