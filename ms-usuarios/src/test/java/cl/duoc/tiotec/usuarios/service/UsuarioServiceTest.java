package cl.duoc.tiotec.usuarios.service;

import cl.duoc.tiotec.usuarios.dto.CodigoRespuesta;
import cl.duoc.tiotec.usuarios.dto.LoginSolicitud;
import cl.duoc.tiotec.usuarios.dto.RegistroSolicitud;
import cl.duoc.tiotec.usuarios.dto.RestablecerSolicitud;
import cl.duoc.tiotec.usuarios.dto.UsuarioRespuesta;
import cl.duoc.tiotec.usuarios.exception.AccesoDenegadoException;
import cl.duoc.tiotec.usuarios.exception.CodigoInvalidoException;
import cl.duoc.tiotec.usuarios.exception.CorreoDuplicadoException;
import cl.duoc.tiotec.usuarios.exception.CredencialesInvalidasException;
import cl.duoc.tiotec.usuarios.model.Rol;
import cl.duoc.tiotec.usuarios.model.Usuario;
import cl.duoc.tiotec.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Prueba la lógica del servicio de usuarios.
 * - Se simula (mock): el repositorio, así no se necesita MySQL.
 * - Se usan reales: BCrypt (para comprobar el cifrado) y un reloj fijo (para probar el vencimiento).
 */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    UsuarioRepository repositorio;

    private final PasswordEncoder cifrador = new BCryptPasswordEncoder();
    // Hora fija: 15-12-2026 09:00 en Chile
    private final Clock reloj = Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneId.of("America/Santiago"));

    private UsuarioService servicio;

    @BeforeEach
    void preparar() {
        servicio = new UsuarioService(repositorio, cifrador, reloj);
    }

    private Usuario usuario(Long id, Rol rol, String clave) {
        Usuario u = new Usuario("Ana Usuaria", "ana@tiotec.cl", cifrador.encode(clave), rol, "Básico");
        u.setId(id);
        return u;
    }

    @Test
    void registrar_guardaLaClaveCifradaYConRolUsuario() {
        when(repositorio.existsByCorreoIgnoreCase("ana@tiotec.cl")).thenReturn(false);
        when(repositorio.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        UsuarioRespuesta respuesta = servicio.registrar(
                new RegistroSolicitud("  Ana Usuaria ", " Ana@TioTec.cl ", "Clave1234", "Básico"));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(repositorio).save(guardado.capture());
        assertEquals("ana@tiotec.cl", guardado.getValue().getCorreo());
        assertNotEquals("Clave1234", guardado.getValue().getClaveHash());
        assertTrue(cifrador.matches("Clave1234", guardado.getValue().getClaveHash()));
        assertEquals("USUARIO", respuesta.rol());
        assertEquals("Ana Usuaria", respuesta.nombre());
    }

    @Test
    void registrar_correoRepetido_lanzaCorreoDuplicado() {
        when(repositorio.existsByCorreoIgnoreCase("ana@tiotec.cl")).thenReturn(true);

        assertThrows(CorreoDuplicadoException.class, () -> servicio.registrar(
                new RegistroSolicitud("Ana Usuaria", "ana@tiotec.cl", "Clave1234", "Básico")));
        verify(repositorio, never()).save(any());
    }

    @Test
    void login_claveCorrecta_devuelveElUsuarioConSuRol() {
        when(repositorio.findByCorreoIgnoreCase("ana@tiotec.cl"))
                .thenReturn(Optional.of(usuario(1L, Rol.TECNICO, "Clave1234")));

        UsuarioRespuesta respuesta = servicio.login(new LoginSolicitud("ana@tiotec.cl", "Clave1234"));

        assertEquals(1L, respuesta.id());
        assertEquals("TECNICO", respuesta.rol());
    }

    @Test
    void login_claveIncorrecta_lanzaCredencialesInvalidas() {
        when(repositorio.findByCorreoIgnoreCase("ana@tiotec.cl"))
                .thenReturn(Optional.of(usuario(1L, Rol.USUARIO, "Clave1234")));

        assertThrows(CredencialesInvalidasException.class,
                () -> servicio.login(new LoginSolicitud("ana@tiotec.cl", "OtraClave99")));
    }

    @Test
    void recuperar_generaCodigoDeSeisNumerosQueVenceEnDiezMinutos() {
        Usuario ana = usuario(1L, Rol.USUARIO, "Clave1234");
        when(repositorio.findByCorreoIgnoreCase("ana@tiotec.cl")).thenReturn(Optional.of(ana));

        CodigoRespuesta respuesta = servicio.solicitarRecuperacion("ana@tiotec.cl");

        assertTrue(respuesta.codigo().matches("\\d{6}"));
        assertEquals(respuesta.codigo(), ana.getCodigoRecuperacion());
        assertEquals(LocalDateTime.now(reloj).plusMinutes(10), ana.getCodigoVence());
        verify(repositorio).save(ana);
    }

    @Test
    void restablecer_codigoCorrecto_cambiaLaClaveYBorraElCodigo() {
        Usuario ana = usuario(1L, Rol.USUARIO, "Clave1234");
        ana.setCodigoRecuperacion("123456");
        ana.setCodigoVence(LocalDateTime.now(reloj).plusMinutes(5));
        when(repositorio.findByCorreoIgnoreCase("ana@tiotec.cl")).thenReturn(Optional.of(ana));

        servicio.restablecer(new RestablecerSolicitud("ana@tiotec.cl", "123456", "NuevaClave1"));

        assertTrue(cifrador.matches("NuevaClave1", ana.getClaveHash()));
        assertNull(ana.getCodigoRecuperacion());
        verify(repositorio).save(ana);
    }

    @Test
    void restablecer_codigoVencido_lanzaCodigoInvalido() {
        Usuario ana = usuario(1L, Rol.USUARIO, "Clave1234");
        ana.setCodigoRecuperacion("123456");
        ana.setCodigoVence(LocalDateTime.now(reloj).minusMinutes(1));
        when(repositorio.findByCorreoIgnoreCase("ana@tiotec.cl")).thenReturn(Optional.of(ana));

        assertThrows(CodigoInvalidoException.class,
                () -> servicio.restablecer(new RestablecerSolicitud("ana@tiotec.cl", "123456", "NuevaClave1")));
        verify(repositorio, never()).save(any());
    }

    @Test
    void cambiarRol_quienPideNoEsAdmin_lanzaAccesoDenegado() {
        when(repositorio.findById(2L)).thenReturn(Optional.of(usuario(2L, Rol.EDITOR, "Clave1234")));

        assertThrows(AccesoDenegadoException.class, () -> servicio.cambiarRol(2L, 1L, Rol.TECNICO));
        verify(repositorio, never()).save(any());
    }

    @Test
    void cambiarRol_admin_cambiaElRolDelUsuario() {
        Usuario ana = usuario(1L, Rol.USUARIO, "Clave1234");
        when(repositorio.findById(9L)).thenReturn(Optional.of(usuario(9L, Rol.ADMIN, "Admin123")));
        when(repositorio.findById(1L)).thenReturn(Optional.of(ana));
        when(repositorio.save(ana)).thenReturn(ana);

        UsuarioRespuesta respuesta = servicio.cambiarRol(9L, 1L, Rol.TECNICO);

        assertEquals("TECNICO", respuesta.rol());
    }

    @Test
    void eliminar_adminASiMismo_lanzaAccesoDenegado() {
        when(repositorio.findById(9L)).thenReturn(Optional.of(usuario(9L, Rol.ADMIN, "Admin123")));

        assertThrows(AccesoDenegadoException.class, () -> servicio.eliminar(9L, 9L));
        verify(repositorio, never()).delete(any());
    }
}
