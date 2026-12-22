package ro.calitateaaerului;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Cine are voie unde (D-014). Protecția CSRF e pornită implicit de Spring Security. */
@Configuration
class SecurityConfig {

    private static final String[] PUBLIC = {
        "/", "/error", "/health", "/api/sensors", "/login", "/register",
        "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**",
    };

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(PUBLIC).permitAll()
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        // Orice pagină nouă cere login, până o trecem explicit la cele publice.
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/account"))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService accounts(UserRepository users) {
        return email -> users.findByEmail(UserRepository.normalize(email))
                .map(account -> User.withUsername(account.email())
                        .password(account.passwordHash())
                        .roles(account.role())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Cont inexistent"));
    }
}
