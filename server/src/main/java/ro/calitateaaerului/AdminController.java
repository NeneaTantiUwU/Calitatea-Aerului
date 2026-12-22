package ro.calitateaaerului;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/** Doar pentru administrator: regula e în SecurityConfig, pentru toate adresele „/admin”. */
@Controller
class AdminController {

    private static final int RUNS_SHOWN = 50;

    private final AdminRepository admin;

    AdminController(AdminRepository admin) {
        this.admin = admin;
    }

    @GetMapping("/admin")
    String page(Model model) {
        model.addAttribute("sensors", admin.sensors());
        model.addAttribute("runs", admin.latestRuns(RUNS_SHOWN));
        return "admin";
    }

    @PostMapping("/admin/sensors/{id}/active")
    String setActive(@PathVariable int id, @RequestParam boolean active) {
        if (!admin.setActive(id, active)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/admin";
    }
}
