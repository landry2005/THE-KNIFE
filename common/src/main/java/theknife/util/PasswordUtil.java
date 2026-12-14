package theknife.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

/**
 * Classe di utilità per la gestione delle password.
 * Fornisce metodi per cifrare e verificare password usando PBKDF2-HMAC-SHA256.
 * 
 * @author Scafidi Michaela - 760101 - VA
 * @author Wafo Tene Wilfried Landry - 763687 - VA
 * @author Fotso Alex Castany - 762919 - VA
 */
public class PasswordUtil {
  /**
 * Cifra (con hashing) una password usando PBKDF2-HMAC-SHA256 con sale casuale.
 * Il risultato ha il formato {@code iterazioni:sale:hash} (sale e hash in Base64).
 *
 * @param password La password in chiaro
 * @return La password cifrata, pronta per essere salvata nel database
 */
public static String cifraPassword(String password) {
    try {
        // 1. Genera un sale casuale di 16 byte
        byte[] sale = new byte[16];
        new SecureRandom().nextBytes(sale);

        // 2. Deriva la chiave con PBKDF2: 65536 iterazioni, chiave da 256 bit
        KeySpec spec = new PBEKeySpec(password.toCharArray(), sale, 65536, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hash = factory.generateSecret(spec).getEncoded();

        // 3. Converte sale e hash in Base64, per poterli salvare come testo
        String saleB64 = Base64.getEncoder().encodeToString(sale);// Base64.getEncoder().encodeToString(sale)
        String hashB64 = Base64.getEncoder().encodeToString(hash);  // Base64.getEncoder().encodeToString(hash)

        // 4. Restituisce il formato finale: iterazioni:sale:hash
        return "65536:" + saleB64 + ":" + hashB64;            // "65536:" + saleB64 + ":" + hashB64
    } catch (Exception e) {
        throw new RuntimeException("Errore nella cifratura della password", e);
    }
}
    
    /**
     * Verifica se una password corrisponde a quella cifrata
     * @param passwordChiaro La password in chiaro da verificare
     * @param passwordCifrata La password cifrata salvata
     * @return true se le password corrispondono, false altrimenti
     */
   public static boolean verificaPassword(String passwordChiaro, String passwordCifrata) {
    try {
        // 1. Separa iterazioni, sale e hash salvati nel database
        String[] parti = passwordCifrata.split(":");
        int iterazioni = Integer.parseInt(parti[0]);
        byte[] sale = Base64.getDecoder().decode(parti[1]);
        byte[] hashAtteso = Base64.getDecoder().decode(parti[2]);

        // 2. Ricalcola il hash con lo stesso sale e le stesse iterazioni
        KeySpec spec = new PBEKeySpec(passwordChiaro.toCharArray(), sale, iterazioni, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hashCalcolato = factory.generateSecret(spec).getEncoded();

        // 3. Confronto a tempo costante (evita attacchi per misura del tempo)
        return MessageDigest.isEqual(hashAtteso, hashCalcolato);
    } catch (Exception e) {
        // Formato non valido (ad esempio un vecchio hash SHA-256): accesso negato
        return false;
    }
}
}