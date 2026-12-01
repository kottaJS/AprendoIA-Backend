package cl.duoc.aprendoia.usuarios.controller;

import cl.duoc.aprendoia.usuarios.dto.ActualizarPuntajeRequest;
import cl.duoc.aprendoia.usuarios.dto.ApiResponse;
import cl.duoc.aprendoia.usuarios.dto.LoginRequest;
import cl.duoc.aprendoia.usuarios.dto.RecuperarPasswordRequest;
import cl.duoc.aprendoia.usuarios.model.Usuario;
import cl.duoc.aprendoia.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Usuario>>> listar() {
        List<Usuario> lista = service.obtenerTodos();
        return ResponseEntity.ok(ApiResponse.ok("Usuarios obtenidos exitosamente", lista));
    }

    @GetMapping("/ranking")
    public ResponseEntity<ApiResponse<List<Usuario>>> ranking() {
        List<Usuario> ranking = service.obtenerRanking();
        return ResponseEntity.ok(ApiResponse.ok("Ranking obtenido exitosamente", ranking));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Usuario>> obtenerPorId(@PathVariable Long id) {
        return service.obtenerPorId(id)
                .map(u -> ResponseEntity.ok(ApiResponse.ok("Usuario encontrado", u)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("No se encontró el usuario con ID: " + id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Usuario>> registrar(@Valid @RequestBody Usuario usuario) {
        try {
            Usuario nuevo = service.registrar(usuario);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok("Usuario registrado exitosamente", nuevo));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Usuario>> login(@Valid @RequestBody LoginRequest request) {
        return service.autenticar(request.getEmailOrAlias(), request.getPassword())
                .map(u -> ResponseEntity.ok(ApiResponse.ok("Inicio de sesión exitoso", u)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Credenciales inválidas. Verifique correo/alias y clave")));
    }

    @PutMapping("/{id}/puntaje")
    public ResponseEntity<ApiResponse<Usuario>> sumarPuntaje(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarPuntajeRequest request) {

        return service.sumarPuntos(id, request.getPuntosGanados(), Boolean.TRUE.equals(request.getIncrementoQr()))
                .map(u -> ResponseEntity.ok(ApiResponse.ok("Puntaje actualizado exitosamente", u)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("No se encontró el usuario con ID: " + id)));
    }

    @PutMapping("/{id}/perfil")
    public ResponseEntity<ApiResponse<Usuario>> actualizarPerfil(
            @PathVariable Long id,
            @RequestBody Usuario datos) {

        return service.actualizarPerfil(id, datos)
                .map(u -> ResponseEntity.ok(ApiResponse.ok("Perfil actualizado exitosamente", u)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("No se encontró el usuario con ID: " + id)));
    }

    @PutMapping("/recuperar-password")
    public ResponseEntity<ApiResponse<Usuario>> recuperarPassword(
            @Valid @RequestBody RecuperarPasswordRequest request) {

        return service.recuperarPassword(request.getEmailOrAlias(), request.getNuevaPassword())
                .map(u -> ResponseEntity.ok(ApiResponse.ok("Contraseña actualizada correctamente", u)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("No se encontró ninguna cuenta asociada a ese correo o alias")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.ok(ApiResponse.ok("Usuario eliminado exitosamente", null));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("No se encontró el usuario con ID: " + id));
    }
}
