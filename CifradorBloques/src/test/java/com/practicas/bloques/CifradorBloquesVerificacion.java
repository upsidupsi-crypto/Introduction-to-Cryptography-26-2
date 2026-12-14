package com.practicas.bloques;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import javax.imageio.ImageIO;

/**
 * Verificación automatizada (sin dependencias externas) para {@link CifradorBloques}.
 */
public class CifradorBloquesVerificacion {

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("cifrador-bloques-test-");
        try {
            File bmpReal = new File("p0.0/circulo.bmp");
            if (bmpReal.isFile()) {
                Path copiaReal = tempDir.resolve("circulo.bmp");
                Files.copy(bmpReal.toPath(), copiaReal);
                verificarTodasCombinaciones(copiaReal.toFile(), 1152, 720, 54, "circulo.bmp");
            }

            // Imagen 102x101 (31108 bytes de píxeles: no múltiplo de 8 ni de 16)
            File bmpImpar = crearBmpSintetico(tempDir.resolve("impar.bmp").toFile(), 102, 101, 54);
            verificarTodasCombinaciones(bmpImpar, 102, 101, 54, "impar(102x101)");

            // BMP con cabecera extendida (bfOffBits = 122)
            File bmpExt = crearBmpSintetico(tempDir.resolve("extendido.bmp").toFile(), 24, 19, 122);
            verificarCabeceraExtendida(bmpExt, 122);

            verificarErroresEsperados(bmpImpar);
            System.out.println("TODAS LAS VERIFICACIONES DE CifradorBloques PASARON CORRECTAMENTE.");
        } finally {
            borrarRecursivo(tempDir);
        }
    }

    private static void verificarTodasCombinaciones(
            File origen, int anchoEsperado, int altoEsperado, int headerSize, String etiqueta) throws Exception {

        byte[] bytesOriginales = Files.readAllBytes(origen.toPath());
        byte[] pixelesOriginales = Arrays.copyOfRange(bytesOriginales, headerSize, bytesOriginales.length);

        for (CifradorBloques.Algoritmo alg : CifradorBloques.Algoritmo.values()) {
            String llave = alg == CifradorBloques.Algoritmo.DES ? "12345678" : "1234567890123456";
            String iv = alg == CifradorBloques.Algoritmo.DES ? "abcdefgh" : "abcdefghijklmnop";

            for (CifradorBloques.Modo modo : CifradorBloques.Modo.values()) {
                File cifrado = CifradorBloques.procesarBmp(
                        origen, alg, modo, true, llave, modo.requiereIV ? iv : "");
                assert cifrado.getName().endsWith("_e" + modo.name() + ".bmp")
                        : "Nombre de salida inesperado para cifrado: " + cifrado.getName();

                BufferedImage imgCifrada = ImageIO.read(cifrado);
                assert imgCifrada != null
                        : "ImageIO no pudo leer el BMP cifrado en " + etiqueta + " " + alg + "/" + modo;
                assert imgCifrada.getWidth() == anchoEsperado && imgCifrada.getHeight() == altoEsperado
                        : "Dimensiones alteradas tras cifrar en " + etiqueta + " " + alg + "/" + modo;

                byte[] bytesCifrados = Files.readAllBytes(cifrado.toPath());
                assert Arrays.equals(
                        Arrays.copyOfRange(bytesOriginales, 0, headerSize),
                        Arrays.copyOfRange(bytesCifrados, 0, headerSize))
                        : "La cabecera BMP cambió en " + etiqueta + " " + alg + "/" + modo;
                byte[] pixelesCifrados = Arrays.copyOfRange(bytesCifrados, headerSize, bytesCifrados.length);
                assert !Arrays.equals(pixelesOriginales, pixelesCifrados)
                        : "Los píxeles no cambiaron tras cifrar en " + etiqueta + " " + alg + "/" + modo;

                File descifrado = CifradorBloques.procesarBmp(
                        cifrado, alg, modo, false, llave, modo.requiereIV ? iv : "");
                assert descifrado.getName().endsWith("_d" + modo.name() + ".bmp")
                        : "Nombre de salida inesperado para descifrado: " + descifrado.getName();

                byte[] bytesDescifrados = Files.readAllBytes(descifrado.toPath());
                assert Arrays.equals(bytesOriginales, bytesDescifrados)
                        : "Round-trip no idéntico en " + etiqueta + " " + alg + "/" + modo;

                Files.deleteIfExists(cifrado.toPath());
                Files.deleteIfExists(descifrado.toPath());
            }
        }
    }

    private static void verificarCabeceraExtendida(File bmpExt, int offsetCabecera) throws Exception {
        byte[] originales = Files.readAllBytes(bmpExt.toPath());
        File cifrado = CifradorBloques.procesarBmp(
                bmpExt, CifradorBloques.Algoritmo.AES, CifradorBloques.Modo.CBC, true,
                "1234567890123456", "abcdefghijklmnop");
        byte[] cifrados = Files.readAllBytes(cifrado.toPath());
        assert Arrays.equals(
                Arrays.copyOfRange(originales, 0, offsetCabecera),
                Arrays.copyOfRange(cifrados, 0, offsetCabecera))
                : "Se alteró la cabecera extendida de " + offsetCabecera + " bytes.";

        File descifrado = CifradorBloques.procesarBmp(
                cifrado, CifradorBloques.Algoritmo.AES, CifradorBloques.Modo.CBC, false,
                "1234567890123456", "abcdefghijklmnop");
        assert Arrays.equals(originales, Files.readAllBytes(descifrado.toPath()))
                : "Round-trip falló en BMP con cabecera extendida.";
    }

    private static void verificarErroresEsperados(File bmpValido) throws Exception {
        // Llave inválida DES y AES
        esperarIllegalArgument(() -> CifradorBloques.procesarBmp(
                bmpValido, CifradorBloques.Algoritmo.DES, CifradorBloques.Modo.ECB, true, "1234567", ""),
                "llave corta DES");
        esperarIllegalArgument(() -> CifradorBloques.procesarBmp(
                bmpValido, CifradorBloques.Algoritmo.DES, CifradorBloques.Modo.ECB, true, "123456789", ""),
                "llave larga DES");
        esperarIllegalArgument(() -> CifradorBloques.procesarBmp(
                bmpValido, CifradorBloques.Algoritmo.AES, CifradorBloques.Modo.ECB, true, "corta", ""),
                "llave corta AES");

        // IV inválido en CBC/CTR (y ECB funciona con IV vacío)
        esperarIllegalArgument(() -> CifradorBloques.procesarBmp(
                bmpValido, CifradorBloques.Algoritmo.AES, CifradorBloques.Modo.CBC, true, "1234567890123456", "corto"),
                "IV corto CBC");
        esperarIllegalArgument(() -> CifradorBloques.procesarBmp(
                bmpValido, CifradorBloques.Algoritmo.DES, CifradorBloques.Modo.CTR, true, "12345678", "123"),
                "IV corto CTR");
        File ecbVacio = CifradorBloques.procesarBmp(
                bmpValido, CifradorBloques.Algoritmo.DES, CifradorBloques.Modo.ECB, true, "12345678", "");
        assert ecbVacio.isFile() : "ECB debe aceptar IV vacío";

        // Archivo no-BMP
        Path dir = bmpValido.toPath().getParent();
        File noBmp = dir.resolve("invalido.bmp").toFile();
        Files.write(noBmp.toPath(), "NO_ES_UN_BMP_VALIDO".getBytes());
        esperarIllegalArgument(() -> CifradorBloques.procesarBmp(
                noBmp, CifradorBloques.Algoritmo.DES, CifradorBloques.Modo.ECB, true, "12345678", ""),
                "archivo menor a 54 bytes");

        File sinFirma = dir.resolve("sin_firma.bmp").toFile();
        byte[] basura = new byte[120];
        Files.write(sinFirma.toPath(), basura);
        esperarIllegalArgument(() -> CifradorBloques.procesarBmp(
                sinFirma, CifradorBloques.Algoritmo.DES, CifradorBloques.Modo.ECB, true, "12345678", ""),
                "archivo sin firma BM");

        // Descifrado ECB/CBC con llave equivocada
        File cifradoCbc = CifradorBloques.procesarBmp(
                bmpValido, CifradorBloques.Algoritmo.AES, CifradorBloques.Modo.CBC, true,
                "1234567890123456", "abcdefghijklmnop");
        esperarIllegalArgument(() -> CifradorBloques.procesarBmp(
                cifradoCbc, CifradorBloques.Algoritmo.AES, CifradorBloques.Modo.CBC, false,
                "0000000000000000", "abcdefghijklmnop"),
                "llave equivocada CBC");
    }

    @FunctionalInterface
    private interface Bloque {
        void ejecutar() throws Exception;
    }

    private static void esperarIllegalArgument(Bloque bloque, String caso) throws Exception {
        try {
            bloque.ejecutar();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Se esperaba IllegalArgumentException para: " + caso);
    }

    private static File crearBmpSintetico(File destino, int ancho, int alto, int offsetCabecera) throws IOException {
        BufferedImage img = new BufferedImage(ancho, alto, BufferedImage.TYPE_3BYTE_BGR);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int rgb = ((x * 7) & 0xFF) << 16 | ((y * 11) & 0xFF) << 8 | ((x + y) * 5 & 0xFF);
                img.setRGB(x, y, rgb);
            }
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(img, "bmp", baos);
        byte[] base = baos.toByteArray();

        if (offsetCabecera == 54) {
            Files.write(destino.toPath(), base);
            return destino;
        }

        int extra = offsetCabecera - 54;
        byte[] extendido = new byte[base.length + extra];
        System.arraycopy(base, 0, extendido, 0, 54);
        for (int i = 0; i < extra; i++) {
            extendido[54 + i] = (byte) (i + 1);
        }
        System.arraycopy(base, 54, extendido, offsetCabecera, base.length - 54);

        ByteBuffer bb = ByteBuffer.wrap(extendido).order(ByteOrder.LITTLE_ENDIAN);
        bb.putInt(2, extendido.length);
        bb.putInt(10, offsetCabecera);
        Files.write(destino.toPath(), extendido);
        return destino;
    }

    private static void borrarRecursivo(Path dir) throws IOException {
        if (!Files.exists(dir)) {
            return;
        }
        try (var stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                }
            });
        }
    }
}
