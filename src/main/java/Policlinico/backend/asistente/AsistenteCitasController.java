package Policlinico.backend.asistente;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/asistente")
public class AsistenteCitasController {

    public record Pregunta(@NotBlank @Size(max = 500) String pregunta) {}

    private final AsistenteCitasService servicio;
    private final VentanaSolicitudes limites = new VentanaSolicitudes();

    public AsistenteCitasController(AsistenteCitasService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/preguntar")
    public ResponseEntity<?> preguntar(@Valid @RequestBody Pregunta solicitud, HttpServletRequest request) {
        String cliente = request.getRemoteAddr() == null ? "desconocido" : request.getRemoteAddr();
        if (!limites.permitir(cliente)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("mensaje", "Alcanzaste el límite temporal de consultas. Inténtalo en un minuto."));
        }
        try {
            return ResponseEntity.ok(servicio.responder(solicitud.pregunta()));
        } catch (AsistenteNoDisponibleException ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("mensaje", ex.getMessage()));
        }
    }

    private static final class VentanaSolicitudes {
        private static final int MAX_POR_MINUTO = 8;
        private final Map<String, ArrayDeque<Instant>> ventanas = new HashMap<>();

        synchronized boolean permitir(String cliente) {
            Instant ahora = Instant.now();
            Instant limite = ahora.minusSeconds(60);
            ventanas.values().forEach(cola -> cola.removeIf(instante -> instante.isBefore(limite)));
            ventanas.entrySet().removeIf(entry -> entry.getValue().isEmpty());
            if (ventanas.size() >= 2000 && !ventanas.containsKey(cliente)) return false;
            ArrayDeque<Instant> cola = ventanas.computeIfAbsent(cliente, ignored -> new ArrayDeque<>());
            if (cola.size() >= MAX_POR_MINUTO) return false;
            cola.addLast(ahora);
            return true;
        }
    }
}
