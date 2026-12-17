package cl.duoc.tiotec.usuarios.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;

/** Objetos que Spring entrega a UsuarioService por su constructor. */
@Configuration
public class SeguridadConfig {

    /** BCrypt: cifra la contraseña con una "sal" distinta cada vez y no se puede revertir. */
    @Bean
    public PasswordEncoder cifrador() {
        return new BCryptPasswordEncoder();
    }

    /** Hora del sistema. En las pruebas se reemplaza por un reloj fijo. */
    @Bean
    public Clock reloj() {
        return Clock.systemDefaultZone();
    }
}
