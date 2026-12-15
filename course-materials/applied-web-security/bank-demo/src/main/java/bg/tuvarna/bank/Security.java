package bg.tuvarna.bank;

import java.time.Duration;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
class Security {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(DataSource ds) {
        var users = new JdbcUserDetailsManager(ds);
        users.setUsersByUsernameQuery("select login, password_hash, true from bank_users where login = ?");
        users.setAuthoritiesByUsernameQuery("select login, concat('ROLE_', role) from bank_users where login = ?");
        return users;
    }

    @Bean
    SecurityFilterChain filter(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/login"))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(r -> r
                .requestMatchers("/", "/login", "/bank.css", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").loginProcessingUrl("/login")
                .successHandler((request, response, authentication) -> {
                    String role = authentication.getAuthorities().stream()
                            .map(authority -> authority.getAuthority())
                            .filter(authority -> authority.equals("ROLE_USER") || authority.equals("ROLE_ADMIN"))
                            .map(authority -> authority.substring("ROLE_".length()))
                            .findFirst().orElse("USER");
                    String token = JwtTokens.issue(authentication.getName(), role);
                    ResponseCookie cookie = ResponseCookie.from(JwtTokens.COOKIE_NAME, token)
                            .httpOnly(false).secure(request.isSecure()).sameSite("Lax")
                            .path("/").maxAge(Duration.ofHours(8)).build();
                    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
                    response.sendRedirect("/accounts");
                })
                .failureUrl("/login?error").permitAll())
            .logout(l -> l.logoutUrl("/logout").logoutSuccessHandler((request, response, authentication) -> {
                ResponseCookie cookie = ResponseCookie.from(JwtTokens.COOKIE_NAME, "")
                        .httpOnly(false).secure(request.isSecure()).sameSite("Lax")
                        .path("/").maxAge(Duration.ZERO).build();
                response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
                response.sendRedirect("/login?logout");
            }))
            .addFilterBefore(new JwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
            // Inline scripts intentionally execute for the stored-XSS classroom demonstration.
            .headers(h -> h.contentSecurityPolicy(c -> c.policyDirectives(
                "default-src 'none'; script-src 'unsafe-inline'; style-src 'self'; img-src 'self' data:; "
                + "form-action 'self'; frame-ancestors 'none'; base-uri 'none'")))
            .build();
    }
}
