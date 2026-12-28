package ro.calitateaaerului;

import java.util.regex.Pattern;

/** O adresă a aplicației: cine are voie la ea și ce cod răspunde. */
record Route(String method, Pattern path, Access access, Handler handler) {

    /** Fiecare rută trebuie să spună pentru cine e (D-014). */
    enum Access { PUBLIC, SIGNED_IN, ADMIN }

    interface Handler {
        Response handle(Request request) throws Exception;
    }

    static Route get(String path, Access access, Handler handler) {
        return new Route("GET", pattern(path), access, handler);
    }

    static Route post(String path, Access access, Handler handler) {
        return new Route("POST", pattern(path), access, handler);
    }

    /** „{id}” înseamnă un număr de cel mult 9 cifre, deci încape într-un int. */
    private static Pattern pattern(String path) {
        return Pattern.compile(path.replace("{id}", "(\\d{1,9})"));
    }
}
