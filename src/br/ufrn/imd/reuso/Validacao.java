package br.ufrn.imd.reuso;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.Base64;

/* Validacoes simples e funcoes de senha compartilhadas pelas classes do projeto. */
final class Validacao {
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Validacao() { }

    static String texto(String valor, String campo) throws DadosInvalidosException {
        if (valor == null || valor.isBlank()) {
            throw new DadosInvalidosException("O campo '" + campo + "' e obrigatorio.");
        }
        return valor.trim();
    }

    static int positivo(int valor, String campo) throws DadosInvalidosException {
        if (valor <= 0) {
            throw new DadosInvalidosException("O campo '" + campo + "' deve ser maior que zero.");
        }
        return valor;
    }

    static int naoNegativo(int valor, String campo) throws DadosInvalidosException {
        if (valor < 0) {
            throw new DadosInvalidosException("O campo '" + campo + "' nao pode ser negativo.");
        }
        return valor;
    }

    static String normalizar(String texto) {
        if (texto == null) return "";
        String semAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcentos.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    static String gerarHash(String senha) {
        byte[] salt = new byte[16];
        ALEATORIO.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(calcularHash(salt, senha));
    }

    static boolean conferirSenha(String senha, String hashSalvo) {
        if (senha == null || hashSalvo == null) return false;
        String[] partes = hashSalvo.split("\\$");
        if (partes.length != 2) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hash = Base64.getDecoder().decode(partes[1]);
            return MessageDigest.isEqual(calcularHash(salt, senha), hash);
        } catch (IllegalArgumentException erro) {
            return false;
        }
    }

    private static byte[] calcularHash(byte[] salt, String senha) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            return digest.digest(senha.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException erro) {
            throw new IllegalStateException("SHA-256 nao esta disponivel.", erro);
        }
    }
}
