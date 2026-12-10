package cl.mpaz.usuarios.servicio;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.stereotype.Component;

/**
 * Cifra los PIN con PBKDF2 (incluido en Java, sin dependencias extra).
 * Cada PIN lleva una "sal" aleatoria: dos usuarios con el mismo PIN tienen hashes distintos.
 */
@Component
public class Claves {

    private static final int ITERACIONES = 65_536;
    private static final int LARGO_BITS = 256;
    private final SecureRandom azar = new SecureRandom();

    public String cifrar(String pin) {
        byte[] sal = new byte[16];
        azar.nextBytes(sal);
        return b64(sal) + ":" + b64(hash(pin, sal));
    }

    public boolean coincide(String pin, String guardado) {
        if (pin == null || guardado == null || !guardado.contains(":")) {
            return false;
        }
        String[] partes = guardado.split(":");
        byte[] sal = Base64.getDecoder().decode(partes[0]);
        byte[] esperado = Base64.getDecoder().decode(partes[1]);
        return MessageDigest.isEqual(hash(pin, sal), esperado);   // comparación en tiempo constante
    }

    /** Código de recuperación de 6 dígitos. */
    public String codigo() {
        return String.format("%06d", azar.nextInt(1_000_000));
    }

    private byte[] hash(String pin, byte[] sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), sal, ITERACIONES, LARGO_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo cifrar el PIN", e);
        }
    }

    private static String b64(byte[] datos) {
        return Base64.getEncoder().encodeToString(datos);
    }
}
