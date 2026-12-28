package ro.calitateaaerului;

import at.favre.lib.crypto.bcrypt.BCrypt;
import java.nio.charset.StandardCharsets;

/** Parolele se salvează doar criptate cu bcrypt, care e lent intenționat, ca să nu poată fi ghicite în masă. */
final class Passwords {

    /** bcrypt folosește doar primii 72 de octeți ai parolei. */
    static final int MAX_BYTES = 72;

    /** 2 la puterea 10 repetări. */
    private static final int COST = 10;

    /** Se verifică atunci când emailul nu există, ca răspunsul să dureze la fel. */
    private static final String NOBODY = hash("niciun cont");

    private Passwords() {
    }

    static boolean isTooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES;
    }

    static String hash(String password) {
        return BCrypt.withDefaults().hashToString(COST, password.toCharArray());
    }

    /** `account` e null dacă emailul nu există. */
    static boolean matches(String password, Account account) {
        if (isTooLong(password)) {
            return false;
        }
        String hash = account == null ? NOBODY : account.passwordHash();
        return BCrypt.verifyer().verify(password.toCharArray(), hash).verified && account != null;
    }
}
