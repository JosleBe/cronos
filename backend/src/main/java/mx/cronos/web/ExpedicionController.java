package mx.cronos.web;

import jakarta.validation.Valid;
import java.util.List;
import mx.cronos.servicio.ExpedicionService;
import mx.cronos.simulacion.Informe;
import mx.cronos.simulacion.SimulacionService;
import mx.cronos.web.dto.ExpedicionRequest;
import mx.cronos.web.dto.ExpedicionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/expediciones")
public class ExpedicionController {

    private final ExpedicionService servicio;
    private final SimulacionService simulacion;

    public ExpedicionController(ExpedicionService servicio, SimulacionService simulacion) {
        this.servicio = servicio;
        this.simulacion = simulacion;
    }

    @GetMapping
    public List<ExpedicionResponse> listar(@RequestParam(required = false) Long viajeroId,
            @RequestParam(required = false) Long maquinaId, @RequestParam(required = false) Long epocaId) {
        return servicio.listar(viajeroId, maquinaId, epocaId);
    }

    @GetMapping("/{id}")
    public ExpedicionResponse obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpedicionResponse crear(@Valid @RequestBody ExpedicionRequest req) {
        return servicio.crear(req);
    }

    @PutMapping("/{id}")
    public ExpedicionResponse actualizar(@PathVariable Long id, @Valid @RequestBody ExpedicionRequest req) {
        return servicio.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    @PostMapping("/{id}/lanzar")
    public Informe.Accion lanzar(@PathVariable Long id) {
        return simulacion.lanzar(id);
    }

    @PostMapping("/{id}/regresar")
    public Informe.Regreso regresar(@PathVariable Long id) {
        return simulacion.regresar(id);
    }

    @PostMapping("/{id}/abortar")
    public Informe.Accion abortar(@PathVariable Long id) {
        return simulacion.abortar(id);
    }
}
