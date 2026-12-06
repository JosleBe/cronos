package mx.cronos.web;

import jakarta.validation.Valid;
import java.util.List;
import mx.cronos.servicio.ParadojaService;
import mx.cronos.simulacion.Informe;
import mx.cronos.simulacion.SimulacionService;
import mx.cronos.web.dto.ParadojaRequest;
import mx.cronos.web.dto.ParadojaResponse;
import mx.cronos.web.dto.ResolverRequest;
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
@RequestMapping("/api/paradojas")
public class ParadojaController {

    private final ParadojaService servicio;
    private final SimulacionService simulacion;

    public ParadojaController(ParadojaService servicio, SimulacionService simulacion) {
        this.servicio = servicio;
        this.simulacion = simulacion;
    }

    @GetMapping
    public List<ParadojaResponse> listar(@RequestParam(required = false) Long expedicionId) {
        return servicio.listar(expedicionId);
    }

    @GetMapping("/{id}")
    public ParadojaResponse obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParadojaResponse crear(@Valid @RequestBody ParadojaRequest req) {
        return servicio.crear(req);
    }

    @PutMapping("/{id}")
    public ParadojaResponse actualizar(@PathVariable Long id, @Valid @RequestBody ParadojaRequest req) {
        return servicio.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    /** Asigna un agente para intentar corregir la paradoja. */
    @PostMapping("/{id}/resolver")
    public Informe.Accion resolver(@PathVariable Long id, @Valid @RequestBody ResolverRequest req) {
        return simulacion.resolverParadoja(id, req.agenteId());
    }
}
