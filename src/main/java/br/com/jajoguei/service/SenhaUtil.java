package br.com.jajoguei.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class SenhaUtil {

    private static final String ALGORITMO
            = "PBKDF2WithHmacSHA256";

    private static final int ITERACOES = 600_000;
    private static final int TAMANHO_SALT = 16;
    private static final int TAMANHO_HASH = 256;

    private static final SecureRandom RANDOM
            = new SecureRandom();

    private SenhaUtil() {
    }

    public static String gerarHash(String senha) {

        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException(
                    "A senha deve ser informada.");
        }

        byte[] salt = new byte[TAMANHO_SALT];
        RANDOM.nextBytes(salt);

        byte[] hash = calcularHash(
                senha, salt, ITERACOES);

        return "PBKDF2$"
                + ITERACOES + "$"
                + Base64.getEncoder().encodeToString(salt)
                + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificarSenha(
            String senha, String hashArmazenado) {

        if (senha == null || hashArmazenado == null) {
            return false;
        }

        try {

            String[] partes
                    = hashArmazenado.split("\\$", -1);

            if (partes.length != 4
                    || !"PBKDF2".equals(partes[0])) {
                return false;
            }

            int iteracoes = Integer.parseInt(partes[1]);

            if (iteracoes < ITERACOES
                    || iteracoes > 2_000_000) {
                return false;
            }

            byte[] salt = Base64.getDecoder()
                    .decode(partes[2]);

            byte[] hashOriginal = Base64.getDecoder()
                    .decode(partes[3]);

            if (salt.length != TAMANHO_SALT
                    || hashOriginal.length != TAMANHO_HASH / 8) {
                return false;
            }

            byte[] hashCalculado = calcularHash(
                    senha, salt, iteracoes);

            return MessageDigest.isEqual(
                    hashOriginal, hashCalculado);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] calcularHash(
            String senha, byte[] salt, int iteracoes) {

        PBEKeySpec especificacao = new PBEKeySpec(
                senha.toCharArray(),
                salt,
                iteracoes,
                TAMANHO_HASH
        );

        try {

            SecretKeyFactory fabrica
                    = SecretKeyFactory.getInstance(ALGORITMO);

            return fabrica.generateSecret(
                    especificacao).getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Falha no processamento da senha.", e);

        } finally {
            especificacao.clearPassword();
        }
    }
}
