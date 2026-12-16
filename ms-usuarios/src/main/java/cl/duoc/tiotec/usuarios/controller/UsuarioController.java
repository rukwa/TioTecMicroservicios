package cl.duoc.tiotec.usuarios.controller;

import cl.duoc.tiotec.usuarios.dto.CodigoRespuesta;
import cl.duoc.tiotec.usuarios.dto.LoginSolicitud;
import cl.duoc.tiotec.usuarios.dto.PerfilSolicitud;
import cl.duoc.tiotec.usuarios.dto.RecuperarSolicitud;
import cl.duoc.tiotec.usuarios.dto.RegistroSolicitud;
import cl.duoc.tiotec.usuarios.dto.RestablecerSolicitud;
import cl.duoc.tiotec.usuarios.dto.RolSolicitud;
import cl.duoc.tiotec.usuarios.dto.UsuarioRespuesta;
import cl.duoc.tiotec.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints REST de usuarios.
 *
 * POST   /api/usuarios/registro      crea una cuenta USUARIO    → 201
 * POST   /api/usuarios/login         inicia sesión              → 200 o 401
 * POST   /api/usuarios/recuperar     pide un código temporal    → 200 o 404
 * POST   /api/usuarios/restablecer   cambia la contraseña       → 204 o 400
 * GET    /api/usuarios/{id}          un usuario                 → 200 o 404
 * PUT    /api/usuarios/{id}          modifica el perfil         → 200
 * Solo ADMIN (encabezado X-Usuario-Id = id de quien pide):
 * GET    /api/usuarios               lista                      → 200 o 403
 * PUT    /api/usuarios/{id}/rol      cambia el rol              → 200 o 403
 * DELETE /api/usuarios/{id}          elimina                    → 204 o 403
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    public static final String ENCABEZADO_USUARIO = "X-Usuario-Id";

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioRespuesta> registrar(@Valid @RequestBody RegistroSolicitud datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.registrar(datos));
    }

    @PostMapping("/login")
    public UsuarioRespuesta login(@Valid @RequestBody LoginSolicitud datos) {
        return servicio.login(datos);
    }

    @PostMapping("/recuperar")
    public CodigoRespuesta recuperar(@Valid @RequestBody RecuperarSolicitud datos) {
        return servicio.solicitarRecuperacion(datos.correo());
    }

    @PostMapping("/restablecer")
    public ResponseEntity<Void> restablecer(@Valid @RequestBody RestablecerSolicitud datos) {
        servicio.restablecer(datos);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public UsuarioRespuesta buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PutMapping("/{id}")
    public UsuarioRespuesta actualizarPerfil(@PathVariable Long id, @Valid @RequestBody PerfilSolicitud datos) {
        return servicio.actualizarPerfil(id, datos);
    }

    @GetMapping
    public List<UsuarioRespuesta> listar(@RequestHeader(ENCABEZADO_USUARIO) Long adminId) {
        return servicio.listar(adminId);
    }

    @PutMapping("/{id}/rol")
    public UsuarioRespuesta cambiarRol(@RequestHeader(ENCABEZADO_USUARIO) Long adminId,
                                       @PathVariable Long id,
                                       @Valid @RequestBody RolSolicitud datos) {
        return servicio.cambiarRol(adminId, id, datos.rol());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@RequestHeader(ENCABEZADO_USUARIO) Long adminId, @PathVariable Long id) {
        servicio.eliminar(adminId, id);
        return ResponseEntity.noContent().build();
    }
}
