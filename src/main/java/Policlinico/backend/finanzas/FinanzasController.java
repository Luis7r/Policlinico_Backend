package Policlinico.backend.finanzas;

import Policlinico.backend.finanzas.dto.AccionDevolucionRequest;
import Policlinico.backend.finanzas.dto.DevolucionResponse;
import Policlinico.backend.finanzas.dto.FinanzasDashboardResponse;
import Policlinico.backend.finanzas.dto.PagoResponse;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finanzas")
public class FinanzasController {

    private final FinanzasService finanzasService;

    public FinanzasController(FinanzasService finanzasService) {
        this.finanzasService = finanzasService;
    }

    @GetMapping("/pagos")
    public List<PagoResponse> listarPagos(
            @RequestParam(required = false) LocalDate fechaInicio,
            @RequestParam(required = false) LocalDate fechaFin) {
        return finanzasService.listarPagos(fechaInicio, fechaFin);
    }

    @GetMapping("/devoluciones")
    public List<DevolucionResponse> listarDevoluciones(
            @RequestParam(required = false) EstadoDevolucion estado,
            @RequestParam(required = false) LocalDate fechaInicio,
            @RequestParam(required = false) LocalDate fechaFin,
            @RequestParam(required = false) Integer codEspe,
            @RequestParam(required = false) String codMed) {
        return finanzasService.listarDevoluciones(estado, fechaInicio, fechaFin, codEspe, codMed);
    }

    @PutMapping("/devoluciones/{idSolicitud}/aprobar")
    public DevolucionResponse aprobar(@PathVariable Integer idSolicitud, @RequestBody AccionDevolucionRequest request) {
        return finanzasService.aprobar(idSolicitud, request);
    }

    @PutMapping("/devoluciones/{idSolicitud}/rechazar")
    public DevolucionResponse rechazar(@PathVariable Integer idSolicitud, @RequestBody AccionDevolucionRequest request) {
        return finanzasService.rechazar(idSolicitud, request);
    }

    @PutMapping("/devoluciones/{idSolicitud}/devolver")
    public DevolucionResponse devolver(@PathVariable Integer idSolicitud, @RequestBody AccionDevolucionRequest request) {
        return finanzasService.devolver(idSolicitud, request);
    }

    @GetMapping("/dashboard")
    public FinanzasDashboardResponse dashboard(
            @RequestParam(required = false) LocalDate fechaInicio,
            @RequestParam(required = false) LocalDate fechaFin) {
        return finanzasService.dashboard(fechaInicio, fechaFin);
    }
}
