
package com.example.system1.config;

import com.example.system1.client.System2Client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public AuthenticationProvider authenticationProvider(
            System2Client system2Client,
            @Value("${app.admin.username:admin}") String adminUsername,
            @Value("${app.admin.password-hash}") String adminPasswordHash) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        return new AuthenticationProvider() {

            @Override
            public Authentication authenticate(Authentication authentication) {

                String username = authentication.getName().trim();
                String password = authentication.getCredentials().toString();

                String role;

                if (username.equals(adminUsername)) {

                    if (!encoder.matches(password, adminPasswordHash)) {
                        throw new BadCredentialsException("Invalid credentials");
                    }

                    role = "ROLE_ADMIN";

                } else {

                    if (!username.matches("4\\d{11,18}")
                            || !system2Client.authenticate(username, password)) {
                        throw new BadCredentialsException("Invalid credentials");
                    }

                    role = "ROLE_CUSTOMER";
                }

                List<GrantedAuthority> authorities =
                        List.of(new SimpleGrantedAuthority(role));

                return new UsernamePasswordAuthenticationToken(
                        username, null, authorities);
            }

            @Override
            public boolean supports(Class<?> authentication) {
                return UsernamePasswordAuthenticationToken.class
                        .isAssignableFrom(authentication);
            }
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider) throws Exception {

        http
            .authenticationProvider(authenticationProvider)

            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/", "/login", "/css/**", "/js/**", "/error"
                ).permitAll()
                .requestMatchers(
                    org.springframework.http.HttpMethod.POST,
                    "/transaction"
                ).permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/customer/**").hasRole("CUSTOMER")
                .anyRequest().authenticated()
            )

            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/transaction")
            )

            .formLogin(login -> login
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            .sessionManagement(session -> session
                .sessionFixation(fixation -> fixation.migrateSession())
            );

        return http.build();
    }
}
