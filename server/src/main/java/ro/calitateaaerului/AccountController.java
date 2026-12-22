package ro.calitateaaerului;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
class AccountController {

    /** bcrypt folosește doar primii 72 de octeți ai parolei. */
    private static final int BCRYPT_MAX_BYTES = 72;

    /** Doar aceste câmpuri se citesc din formular. Un câmp „role” trimis în plus se ignoră. */
    record Registration(
            @NotBlank(message = "Scrie adresa de email.")
            @Email(message = "Adresa de email nu e corectă. Exemplu: nume@exemplu.ro")
            @Size(max = 254, message = "Adresa de email e prea lungă.")
            String email,
            @Size(min = 10, message = "Parola trebuie să aibă cel puțin 10 caractere.")
            String password) {

        Registration {
            email = email == null ? "" : UserRepository.normalize(email);
            password = password == null ? "" : password;
        }
    }

    private final UserRepository users;
    private final PasswordEncoder passwords;

    AccountController(UserRepository users, PasswordEncoder passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    @GetMapping("/login")
    String login() {
        return "login";
    }

    @GetMapping("/register")
    String registerForm(Model model) {
        model.addAttribute("registration", new Registration("", ""));
        return "register";
    }

    @PostMapping("/register")
    String register(@Valid @ModelAttribute("registration") Registration form, BindingResult errors) {
        if (form.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            errors.rejectValue("password", "tooLong", "Parola e prea lungă. Alege una de cel mult 36 de caractere.");
        }
        if (errors.hasErrors()) {
            return "register";
        }
        if (!users.create(form.email(), passwords.encode(form.password()))) {
            errors.rejectValue("email", "duplicate", "Există deja un cont cu acest email. Intră în cont sau folosește alt email.");
            return "register";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/account")
    String account(Authentication user, Model model) {
        model.addAttribute("email", user.getName());
        model.addAttribute("admin", user.getAuthorities().stream().anyMatch(role -> "ROLE_ADMIN".equals(role.getAuthority())));
        return "account";
    }
}
