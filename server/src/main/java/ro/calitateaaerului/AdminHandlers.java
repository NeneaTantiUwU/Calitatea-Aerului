package ro.calitateaaerului;

import java.sql.SQLException;

/** Doar pentru administrator: regula e în Routes. */
final class AdminHandlers {

    private static final int RUNS_SHOWN = 50;

    private final AdminRepository admin;

    AdminHandlers(AdminRepository admin) {
        this.admin = admin;
    }

    Response page(Request request) throws SQLException {
        return Response.html(200, Pages.admin(request.session(), admin.sensors(), admin.latestRuns(RUNS_SHOWN)));
    }

    Response setActive(Request request) throws SQLException {
        boolean active = switch (request.form.getOrDefault("active", "")) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException("active");
        };
        return admin.setActive(request.id, active) ? Response.redirect("/admin") : Pages.error(404, "Senzorul nu există");
    }
}
