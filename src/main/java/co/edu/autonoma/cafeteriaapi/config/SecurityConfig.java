
package co.edu.autonoma.cafeteriaapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService usuarios(PasswordEncoder encoder) {

        UserDetails usuario = User.withUsername("ana")
                .password(encoder.encode("ana123"))
                .roles("USUARIO")
                .build();

        UserDetails administrador = User.withUsername("admin")
                .password(encoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(usuario, administrador);
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/error").permitAll()

                // Consultas públicas
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/estado",
                    "/api/menu",
                    "/api/productos-menu",
                    "/api/productos-menu/**",
                    "/api/pedidos/**"
                ).permitAll()

                // Eliminar ítems: solamente ADMIN
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/items-pedido/**"
                ).hasRole("ADMIN")

                // Las demás operaciones requieren autenticación
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
