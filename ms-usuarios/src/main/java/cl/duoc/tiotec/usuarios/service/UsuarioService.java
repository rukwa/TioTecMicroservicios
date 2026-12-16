package cl.duoc.tiotec.usuarios.service;

import cl.duoc.tiotec.usuarios.dto.CodigoRespuesta;
import cl.duoc.tiotec.usuarios.dto.LoginSolicitud;
import cl.duoc.tiotec.usuarios.dto.PerfilSolicitud;
import cl.duoc.tiotec.usuarios.dto.RegistroSolicitud;
import cl.duoc.tiotec.usuarios.dto.RestablecerSolicitud;
import cl.duoc.tiotec.usuarios.dto.UsuarioRespuesta;
import cl.duoc.tiotec.usuarios.exception.AccesoDenegadoException;
import cl.duoc.tiotec.usuarios.exception.CodigoInvalidoException;
import cl.duoc.tiotec.usuarios.exception.CorreoDuplicadoException;
import cl.duoc.tiotec.usuarios.exception.CredencialesInvalidasException;
import cl.duoc.tiotec.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.tiotec.usuarios.model.Rol;
import cl.duoc.tiotec.usuarios.model.Usuario;
import cl.duoc.tiotec.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Lógica de negocio de usuarios: registro, inicio de sesión, recuperación, perfil y roles. */
@Service
public class UsuarioService {

    public static final int MINUTOS_CODIGO = 10;

    private final UsuarioRepository repositorio;
    private final PasswordEncoder cifrador;
    // El reloj se inyecta para poder probar el vencimiento del código con una hora fija
    private final Clock reloj;
    private final SecureRandom aleatorio = new SecureRandom();

    public UsuarioService(UsuarioRepository repositorio, PasswordEncoder cifrador, Clock reloj) {
        this.repositorio = repositorio;
        this.cifrador = cifrador;
        this.reloj = reloj;
    }

    /** Crea la cuenta con la contraseña cifrada. Toda cuenta nueva parte como USUARIO. */
    public UsuarioRespuesta registrar(RegistroSolicitud datos) {
        String correo = normalizar(datos.correo());
        if (repositorio.existsByCorreoIgnoreCase(correo)) {
            throw new CorreoDuplicadoException("Ya existe una cuenta con el correo " + correo);
        }
        Usuario nuevo = new Usuario(
                datos.nombre().trim(),
                correo,
                cifrador.encode(datos.clave()),
                Rol.USUARIO,
                datos.nivelExperiencia()
        );
        return UsuarioRespuesta.desde(repositorio.save(nuevo));
    }

    /** Compara la contraseña con el hash guardado. El mismo mensaje para correo o clave incorrectos. */
    public UsuarioRespuesta login(LoginSolicitud datos) {
        Usuario usuario = repositorio.findByCorreoIgnoreCase(normalizar(datos.correo()))
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o contraseña incorrectos"));
        if (!cifrador.matches(datos.clave(), usuario.getClaveHash())) {
            throw new CredencialesInvalidasException("Correo o contraseña incorrectos");
        }
        return UsuarioRespuesta.desde(usuario);
    }

    /** Genera un código de 6 números que vence en 10 minutos. */
    public CodigoRespuesta solicitarRecuperacion(String correo) {
        Usuario usuario = buscarPorCorreo(correo);
        String codigo = String.format("%06d", aleatorio.nextInt(1_000_000));
        usuario.setCodigoRecuperacion(codigo);
        usuario.setCodigoVence(LocalDateTime.now(reloj).plusMinutes(MINUTOS_CODIGO));
        repositorio.save(usuario);
        return new CodigoRespuesta(
                codigo,
                MINUTOS_CODIGO,
                "Simulación: en producción este código llegaría por correo"
        );
    }

    /** Cambia la contraseña si el código coincide y no venció. El código se puede usar una sola vez. */
    public void restablecer(RestablecerSolicitud datos) {
        Usuario usuario = buscarPorCorreo(datos.correo());
        boolean coincide = datos.codigo().equals(usuario.getCodigoRecuperacion());
        boolean vigente = usuario.getCodigoVence() != null
                && LocalDateTime.now(reloj).isBefore(usuario.getCodigoVence());
        if (!coincide || !vigente) {
            throw new CodigoInvalidoException("El código es incorrecto o ya venció");
        }
        usuario.setClaveHash(cifrador.encode(datos.claveNueva()));
        usuario.setCodigoRecuperacion(null);
        usuario.setCodigoVence(null);
        repositorio.save(usuario);
    }

    public UsuarioRespuesta buscar(Long id) {
        return UsuarioRespuesta.desde(buscarEntidad(id));
    }

    /** Modificación de perfil: nombre y nivel. El correo y el rol no se cambian aquí. */
    public UsuarioRespuesta actualizarPerfil(Long id, PerfilSolicitud datos) {
        Usuario usuario = buscarEntidad(id);
        usuario.setNombre(datos.nombre().trim());
        usuario.setNivelExperiencia(datos.nivelExperiencia());
        return UsuarioRespuesta.desde(repositorio.save(usuario));
    }

    // ---------- Solo ADMIN ----------

    public List<UsuarioRespuesta> listar(Long adminId) {
        exigirAdministrador(adminId);
        return repositorio.findAllByOrderByIdAsc().stream()
                .map(UsuarioRespuesta::desde)
                .toList();
    }

    public UsuarioRespuesta cambiarRol(Long adminId, Long id, Rol rol) {
        exigirAdministrador(adminId);
        if (id.equals(adminId) && !rol.esAdministrador()) {
            throw new AccesoDenegadoException("No puedes quitarte el rol de administrador a ti mismo");
        }
        Usuario usuario = buscarEntidad(id);
        usuario.setRol(rol);
        return UsuarioRespuesta.desde(repositorio.save(usuario));
    }

    public void eliminar(Long adminId, Long id) {
        exigirAdministrador(adminId);
        if (id.equals(adminId)) {
            throw new AccesoDenegadoException("No puedes eliminar tu propia cuenta");
        }
        repositorio.delete(buscarEntidad(id));
    }

    // ---------- Apoyo ----------

    /** El privilegio se revisa en el servidor: no basta con esconder el botón en la app. */
    private void exigirAdministrador(Long adminId) {
        Usuario quienPide = repositorio.findById(adminId)
                .orElseThrow(() -> new AccesoDenegadoException("Usuario no válido"));
        if (!quienPide.getRol().esAdministrador()) {
            throw new AccesoDenegadoException("Solo un administrador puede gestionar usuarios");
        }
    }

    private Usuario buscarEntidad(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + id));
    }

    private Usuario buscarPorCorreo(String correo) {
        return repositorio.findByCorreoIgnoreCase(normalizar(correo))
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay una cuenta con el correo " + correo.trim()));
    }

    private String normalizar(String correo) {
        return correo.trim().toLowerCase();
    }
}
