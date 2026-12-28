package ro.calitateaaerului;

import static ro.calitateaaerului.Route.Access.ADMIN;
import static ro.calitateaaerului.Route.Access.PUBLIC;
import static ro.calitateaaerului.Route.Access.SIGNED_IN;

import java.time.Clock;
import java.util.List;

/** Toate adresele aplicației, într-un singur loc. */
final class Routes {

    private Routes() {
    }

    static List<Route> of(Database database, Clock clock) {
        var api = new ApiHandlers(database, new SensorRepository(database));
        var averages = new AverageHandlers(new AverageRepository(database), clock);
        var accounts = new AccountHandlers(new UserRepository(database));
        var admin = new AdminHandlers(new AdminRepository(database));
        return List.of(
                Route.get("/health", PUBLIC, api::health),
                Route.get("/api/sensors", PUBLIC, api::sensors),
                Route.get("/api/sensors/{id}/averages", PUBLIC, averages::averages),
                Route.get("/v3/api-docs", PUBLIC, api::documentation),

                Route.get("/login", PUBLIC, accounts::loginPage),
                Route.post("/login", PUBLIC, accounts::login),
                Route.get("/register", PUBLIC, accounts::registerPage),
                Route.post("/register", PUBLIC, accounts::register),
                Route.get("/account", SIGNED_IN, accounts::accountPage),
                Route.post("/logout", SIGNED_IN, accounts::logout),

                Route.get("/admin", ADMIN, admin::page),
                Route.post("/admin/sensors/{id}/active", ADMIN, admin::setActive));
    }
}
