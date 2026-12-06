package mx.cronos.web;

import jakarta.validation.Valid;
import java.util.List;
import mx.cronos.servicio.ArtefactoService;
import mx.cronos.web.dto.ArtefactoRequest;
import mx.cronos.web.dto.ArtefactoResponse;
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
@RequestMapping("/api/artefactos")
public class ArtefactoController {

    private final ArtefactoService servicio;

    public ArtefactoController(ArtefactoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<ArtefactoResponse> listar(@RequestParam(required = false) Long expedicionId) {
        return servicio.listar(expedicionId);
    }

    @GetMapping("/{id}")
    public ArtefactoResponse obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArtefactoResponse crear(@Valid @RequestBody ArtefactoRequest req) {
        return servicio.crear(req);
    }

    @PutMapping("/{id}")
    public ArtefactoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ArtefactoRequest req) {
        return servicio.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
