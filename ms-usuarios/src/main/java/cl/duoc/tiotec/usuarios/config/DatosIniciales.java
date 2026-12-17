package cl.duoc.tiotec.usuarios.config;

import cl.duoc.tiotec.usuarios.model.Rol;
import cl.duoc.tiotec.usuarios.model.Usuario;
import cl.duoc.tiotec.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

/**
 * La primera vez crea un usuario de prueba por cada rol, para la demostración:
 * usuario@tiotec.cl / Usuario123 · tecnico@tiotec.cl / Tecnico123
 * editor@tiotec.cl / Editor123 · admin@tiotec.cl / Admin123
 */
@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarUsuarios(UsuarioRepository repositorio, PasswordEncoder cifrador) {
        return args -> {
            if (repositorio.count() > 0) return;
            repositorio.saveAll(List.of(
                    new Usuario("Ana Usuaria", "usuario@tiotec.cl", cifrador.encode("Usuario123"), Rol.USUARIO, "Básico"),
                    new Usuario("Tomás Técnico", "tecnico@tiotec.cl", cifrador.encode("Tecnico123"), Rol.TECNICO, "Avanzado"),
                    new Usuario("Elena Editora", "editor@tiotec.cl", cifrador.encode("Editor123"), Rol.EDITOR, "Intermedio"),
                    new Usuario("Andrés Administrador", "admin@tiotec.cl", cifrador.encode("Admin123"), Rol.ADMIN, "Avanzado")
            ));
        };
    }
}
