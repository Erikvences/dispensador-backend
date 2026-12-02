package com.utsem.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.utsem.app.dto.DashboardAdminResponse;
import com.utsem.app.dto.HistorialConsumoDTO;
import com.utsem.app.model.BloqueoTemporal;
import com.utsem.app.model.Incidencia;
import com.utsem.app.service.AdminService;
import com.utsem.app.service.BloqueoTemporalService;
import com.utsem.app.service.IncidenciaService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService service;
    private final IncidenciaService incidenciaService;
    private final BloqueoTemporalService bloqueoTemporalService;

    public AdminController(AdminService service, IncidenciaService incidenciaService,
                          BloqueoTemporalService bloqueoTemporalService) {
        this.service = service;
        this.incidenciaService = incidenciaService;
        this.bloqueoTemporalService = bloqueoTemporalService;
    }

    @GetMapping("/dashboard")
    public DashboardAdminResponse dashboard(){
        return service.obtenerDashboard();
    }

    @GetMapping("/historial")
    public ResponseEntity<List<HistorialConsumoDTO>> obtenerHistorial(){
        return ResponseEntity.ok(service.obtenerHistorial());
    }

    // ==================== ENDPOINTS R5: INCIDENCIAS ====================

    @GetMapping("/usuarios/{clvUsuario}/incidencias")
    public ResponseEntity<List<Incidencia>> consultarIncidenciasUsuario(
            @PathVariable String clvUsuario) {
        List<Incidencia> incidencias = incidenciaService.consultarIncidenciasUsuario(clvUsuario);
        return ResponseEntity.ok(incidencias);
    }

    @GetMapping("/usuarios/{clvUsuario}/incidencias/conteo")
    public ResponseEntity<Long> contarIncidenciasUsuario(
            @PathVariable String clvUsuario) {
        long cantidad = incidenciaService.contarIncidenciasUsuario(clvUsuario);
        return ResponseEntity.ok(cantidad);
    }

    // ==================== ENDPOINTS R5: BLOQUEOS TEMPORALES ====================

    @GetMapping("/usuarios/{clvUsuario}/bloqueos/vigente")
    public ResponseEntity<?> consultarBloqueoVigente(
            @PathVariable String clvUsuario) {
        var bloqueo = bloqueoTemporalService.obtenerInfoBloqueo(clvUsuario);
        if (bloqueo == null) {
            return ResponseEntity.ok().body(new Object() {
                public boolean bloqueado = false;
                public String mensaje = "El usuario no tiene bloqueo vigente";
            });
        }
        return ResponseEntity.ok(bloqueo);
    }

    @GetMapping("/usuarios/{clvUsuario}/bloqueos/historial")
    public ResponseEntity<List<BloqueoTemporal>> consultarHistorialBloqueos(
            @PathVariable String clvUsuario) {
        List<BloqueoTemporal> historial = bloqueoTemporalService.consultarHistorialBloqueos(clvUsuario);
        return ResponseEntity.ok(historial);
    }

    @PostMapping("/usuarios/{clvUsuario}/bloquear")
    public ResponseEntity<?> crearBloqueoTemporal(
            @PathVariable String clvUsuario,
            @RequestBody BloqueoTemporalRequest request) {
        
        if (clvUsuario == null || clvUsuario.isBlank()) {
            return ResponseEntity.badRequest().body(new Object() {
                public String mensaje = "El usuario es requerido";
            });
        }

        if (request == null || request.getClvAdmin() == null || request.getClvAdmin().isBlank()) {
            return ResponseEntity.badRequest().body(new Object() {
                public String mensaje = "El administrador que autoriza es requerido";
            });
        }

        try {
            BloqueoTemporal bloqueo = bloqueoTemporalService.crearBloqueo(
                clvUsuario,
                request.getClvAdmin(),
                request.getMotivo()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(bloqueo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new Object() {
                public String mensaje = "Error al crear el bloqueo: " + e.getMessage();
            });
        }
    }

    @DeleteMapping("/usuarios/{clvUsuario}/desbloquear")
    public ResponseEntity<?> desbloquearUsuario(
            @PathVariable String clvUsuario) {
        
        if (clvUsuario == null || clvUsuario.isBlank()) {
            return ResponseEntity.badRequest().body(new Object() {
                public String mensaje = "El usuario es requerido";
            });
        }

        try {
            BloqueoTemporal bloqueo = bloqueoTemporalService.desbloquearUsuario(clvUsuario);
            if (bloqueo == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new Object() {
                    public String mensaje = "No es posible desbloquear usuarios de forma manual. El desbloqueo ocurre automáticamente después de 7 días.";
                });
            }
            return ResponseEntity.ok(bloqueo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new Object() {
                public String mensaje = "Error al procesar el desbloqueo: " + e.getMessage();
            });
        }
    }

    // ==================== DTO PARA SOLICITUD DE BLOQUEO ====================

    public static class BloqueoTemporalRequest {
        private String clvAdmin;
        private String motivo;

        public String getClvAdmin() {
            return clvAdmin;
        }

        public void setClvAdmin(String clvAdmin) {
            this.clvAdmin = clvAdmin;
        }

        public String getMotivo() {
            return motivo;
        }

        public void setMotivo(String motivo) {
            this.motivo = motivo;
        }
    }
}