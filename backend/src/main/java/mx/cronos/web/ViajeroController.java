package mx.cronos.web;

import jakarta.validation.Valid;
import java.util.List;
import mx.cronos.dominio.Viajero;
import mx.cronos.servicio.ViajeroService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import mx.cronos.web.dto.ViajeroRequest;

@RestController
@RequestMapping("/api/viajeros")
public class ViajeroController {

    private final ViajeroService servicio;

    public ViajeroController(ViajeroService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Viajero> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Viajero obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Viajero crear(@Valid @RequestBody ViajeroRequest req) {
        return servicio.crear(req);
    }

    @PutMapping("/{id}")
    public Viajero actualizar(@PathVariable Long id, @Valid @RequestBody ViajeroRequest req) {
        return servicio.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
