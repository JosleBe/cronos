package mx.cronos.web;

import jakarta.validation.Valid;
import java.util.List;
import mx.cronos.dominio.Epoca;
import mx.cronos.servicio.EpocaService;
import mx.cronos.web.dto.EpocaRequest;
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

@RestController
@RequestMapping("/api/epocas")
public class EpocaController {

    private final EpocaService servicio;

    public EpocaController(EpocaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Epoca> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Epoca obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Epoca crear(@Valid @RequestBody EpocaRequest req) {
        return servicio.crear(req);
    }

    @PutMapping("/{id}")
    public Epoca actualizar(@PathVariable Long id, @Valid @RequestBody EpocaRequest req) {
        return servicio.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
