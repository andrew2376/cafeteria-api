package co.edu.autonoma.cafeteriaapi.service;

import java.util.Locale;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import co.edu.autonoma.cafeteriaapi.entity.UsuarioEntity;
import co.edu.autonoma.cafeteriaapi.repository.UsuarioRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        UsuarioEntity usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No se encontró el usuario: " + username
                ));

        String rol = usuario.getRol().trim().toUpperCase(Locale.ROOT);

        String autoridad = rol.startsWith("ROLE_")
                ? rol
                : "ROLE_" + rol;

        return User.withUsername(usuario.getUsername())
                .password(usuario.getPasswordHash())
                .authorities(autoridad)
                .disabled(!usuario.isActivo())
                .build();
    }
}