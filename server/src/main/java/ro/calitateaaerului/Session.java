package ro.calitateaaerului;

import java.time.Instant;

/** Un vizitator. Browserul lui ține doar codul secret `id`, într-un cookie; restul rămâne pe server. */
final class Session {

    final String id;
    /** Codul pus în formulare. Alt site nu îl știe, deci nu poate trimite formulare în numele vizitatorului (CSRF). */
    final String formToken;
    /** Contul cu care a intrat sau null. */
    final Account account;
    /** Pagina cerută înainte de login. */
    String returnTo;
    Instant lastUsed = Instant.now();

    Session(String id, String formToken, Account account) {
        this.id = id;
        this.formToken = formToken;
        this.account = account;
    }

    boolean isAdmin() {
        return account != null && "ADMIN".equals(account.role());
    }
}
