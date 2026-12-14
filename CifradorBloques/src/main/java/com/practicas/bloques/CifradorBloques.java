package com.practicas.bloques;

import java.io.File;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Lógica de cifrado y descifrado por bloques (DES / AES) para imágenes BMP.
 */
public class CifradorBloques {

    private static final int CABECERA_BMP_MINIMA = 54;
    private static final int OFFSET_DATOS_PIXELES = 10;

    public enum Algoritmo {
        DES(8),
        AES(16);

        public final int bytesBloque;

        Algoritmo(int bytesBloque) {
            this.bytesBloque = bytesBloque;
        }
    }

    public enum Modo {
        ECB(false, true),
        CBC(true, true),
        CFB(true, false),
        OFB(true, false),
        CTR(true, false);

        public final boolean requiereIV;
        public final boolean usaPadding;

        Modo(boolean requiereIV, boolean usaPadding) {
            this.requiereIV = requiereIV;
            this.usaPadding = usaPadding;
        }
    }

    /**
     * Cifra o descifra los datos de píxeles de un archivo BMP preservando su cabecera intacta.
     */
    public static File procesarBmp(
            File archivoEntrada,
            Algoritmo algoritmo,
            Modo modo,
            boolean cifrar,
            String llave,
            String iv) throws Exception {

        if (archivoEntrada == null || !archivoEntrada.isFile()) {
            throw new IllegalArgumentException("Por favor selecciona un archivo .bmp válido.");
        }
        if (algoritmo == null || modo == null) {
            throw new IllegalArgumentException("Debes seleccionar un algoritmo y un modo de operación válidos.");
        }

        byte[] keyBytes = (llave == null ? "" : llave).getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length != algoritmo.bytesBloque) {
            throw new IllegalArgumentException(
                    "La Llave debe tener exactamente " + algoritmo.bytesBloque + " bytes para "
                            + algoritmo.name() + ". Longitud actual: " + keyBytes.length + " bytes.");
        }

        byte[] ivBytes = null;
        if (modo.requiereIV) {
            ivBytes = (iv == null ? "" : iv).getBytes(StandardCharsets.UTF_8);
            if (ivBytes.length != algoritmo.bytesBloque) {
                throw new IllegalArgumentException(
                        "El Vector de Inicialización (C0) debe tener exactamente " + algoritmo.bytesBloque
                                + " bytes para " + algoritmo.name() + ". Longitud actual: " + ivBytes.length + " bytes.");
            }
        }

        byte[] archivoCompleto = Files.readAllBytes(archivoEntrada.toPath());
        if (archivoCompleto.length < CABECERA_BMP_MINIMA || archivoCompleto[0] != 'B' || archivoCompleto[1] != 'M') {
            throw new IllegalArgumentException("El archivo no tiene una cabecera BMP válida de al menos 54 bytes.");
        }

        int offsetPixeles = ByteBuffer.wrap(archivoCompleto, OFFSET_DATOS_PIXELES, 4)
                .order(ByteOrder.LITTLE_ENDIAN)
                .getInt();
        if (offsetPixeles < CABECERA_BMP_MINIMA || offsetPixeles >= archivoCompleto.length) {
            throw new IllegalArgumentException(
                    "El desplazamiento de píxeles de la cabecera BMP es inválido (" + offsetPixeles + ").");
        }

        byte[] cabecera = Arrays.copyOfRange(archivoCompleto, 0, offsetPixeles);
        byte[] datosPixeles = Arrays.copyOfRange(archivoCompleto, offsetPixeles, archivoCompleto.length);
        int tamEsperado = tamanoPixelesEsperado(cabecera);
        boolean intentarQuitarPadding = (tamEsperado < 0) || (datosPixeles.length > tamEsperado);
        byte[] datosResultado = procesarBytes(
                datosPixeles, algoritmo, modo, cifrar, keyBytes, ivBytes, intentarQuitarPadding);

        File archivoSalida = archivoDestino(archivoEntrada, modo, cifrar);
        try (OutputStream out = Files.newOutputStream(archivoSalida.toPath())) {
            out.write(cabecera);
            out.write(datosResultado);
        }
        return archivoSalida;
    }

    private static int tamanoPixelesEsperado(byte[] cabecera) {
        if (cabecera.length < CABECERA_BMP_MINIMA) {
            return -1;
        }
        ByteBuffer bb = ByteBuffer.wrap(cabecera).order(ByteOrder.LITTLE_ENDIAN);
        int compresion = bb.getInt(30);
        if (compresion != 0) {
            return -1;
        }
        int ancho = bb.getInt(18);
        int alto = Math.abs(bb.getInt(22));
        int bpp = Short.toUnsignedInt(bb.getShort(28));
        if (ancho <= 0 || alto <= 0 || bpp <= 0) {
            return -1;
        }
        long filaBytes = (((long) ancho * bpp + 31L) / 32L) * 4L;
        long total = filaBytes * alto;
        return total <= Integer.MAX_VALUE ? (int) total : -1;
    }

    static byte[] procesarBytes(
            byte[] datos,
            Algoritmo algoritmo,
            Modo modo,
            boolean cifrar,
            byte[] keyBytes,
            byte[] ivBytes,
            boolean intentarQuitarPadding) throws Exception {

        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, algoritmo.name());
        int opMode = cifrar ? Cipher.ENCRYPT_MODE : Cipher.DECRYPT_MODE;

        if (cifrar || !modo.usaPadding) {
            // ECB/CBC cifran con PKCS5Padding; CFB/OFB/CTR operan sin padding como cifrado de flujo.
            String padding = modo.usaPadding ? "PKCS5Padding" : "NoPadding";
            return ejecutarCipher(algoritmo, modo, padding, opMode, secretKey, ivBytes, datos);
        }

        // En descifrado ECB/CBC: intenta PKCS5Padding cuando hay bytes extra de padding;
        // si la imagen fue editada o cifrada sin padding (p. ej. CFB->CBC), usa NoPadding.
        int bloque = algoritmo.bytesBloque;
        if (intentarQuitarPadding && datos.length % bloque == 0) {
            try {
                return ejecutarCipher(algoritmo, modo, "PKCS5Padding", opMode, secretKey, ivBytes, datos);
            } catch (BadPaddingException | IllegalBlockSizeException ignored) {
                // Continúa con NoPadding para descifrar bloques sin padding válido.
            }
        }

        if (datos.length % bloque == 0) {
            return ejecutarCipher(algoritmo, modo, "NoPadding", opMode, secretKey, ivBytes, datos);
        }
        int tamAlineado = ((datos.length / bloque) + 1) * bloque;
        byte[] entradaAlineada = Arrays.copyOf(datos, tamAlineado);
        byte[] salida = ejecutarCipher(algoritmo, modo, "NoPadding", opMode, secretKey, ivBytes, entradaAlineada);
        return Arrays.copyOf(salida, datos.length);
    }

    private static byte[] ejecutarCipher(
            Algoritmo algoritmo,
            Modo modo,
            String padding,
            int opMode,
            SecretKeySpec secretKey,
            byte[] ivBytes,
            byte[] datos) throws Exception {
        Cipher cipher = Cipher.getInstance(algoritmo.name() + "/" + modo.name() + "/" + padding);
        if (modo.requiereIV) {
            cipher.init(opMode, secretKey, new IvParameterSpec(ivBytes));
        } else {
            cipher.init(opMode, secretKey);
        }
        return cipher.doFinal(datos);
    }

    /**
     * Construye el archivo de salida usando la convención {@code <nombre>_e<MODO>.bmp} o {@code _d<MODO>.bmp}.
     */
    public static File archivoDestino(File archivo, Modo modo, boolean cifrar) {
        String nombreOriginal = archivo.getName();
        int puntoIdx = nombreOriginal.lastIndexOf('.');
        String baseName = (puntoIdx > 0) ? nombreOriginal.substring(0, puntoIdx) : nombreOriginal;
        String ext = (puntoIdx > 0) ? nombreOriginal.substring(puntoIdx) : ".bmp";
        String sufijo = (cifrar ? "_e" : "_d") + modo.name();
        return new File(archivo.getParentFile(), baseName + sufijo + ext);
    }
}
