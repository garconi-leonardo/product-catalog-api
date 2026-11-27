package br.com.catalogo.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String PRODUTOS = "/v1/produtos/**";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.GET, PRODUTOS, "/v1/produtos").permitAll()
                        .requestMatchers(HttpMethod.POST, PRODUTOS, "/v1/produtos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, PRODUTOS).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, PRODUTOS).hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public UserDetailsService usuarios(PasswordEncoder passwordEncoder,
                                       @Value("${app.security.admin.usuario}") String usuario,
                                       @Value("${app.security.admin.senha}") String senha) {
        return new InMemoryUserDetailsManager(
                User.withUsername(usuario)
                        .password(passwordEncoder.encode(senha))
                        .roles("ADMIN")
                        .build()
        );
    }
}
