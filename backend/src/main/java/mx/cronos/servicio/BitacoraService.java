package mx.cronos.servicio;

import java.util.List;
import mx.cronos.dominio.EventoBitacora;
import mx.cronos.repositorio.BitacoraRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BitacoraService {

    private final BitacoraRepository repo;

    public BitacoraService(BitacoraRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public void registrar(String tipo, String mensaje, Long expedicionId) {
        repo.save(new EventoBitacora(tipo, mensaje, expedicionId, usuarioActual()));
    }

    @Transactional
    public void registrar(String tipo, String mensaje) {
        registrar(tipo, mensaje, null);
    }

    /** Nombre del usuario autenticado que origina la operación, si lo hay. */
    private static String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() ? auth.getName() : null;
    }

    @Transactional(readOnly = true)
    public List<EventoBitacora> recientes(int limite) {
        return repo.findAllByOrderByIdDesc(PageRequest.of(0, Math.max(1, Math.min(500, limite))));
    }

    @Transactional(readOnly = true)
    public List<EventoBitacora> deExpedicion(Long expedicionId) {
        return repo.findByExpedicionIdOrderByIdDesc(expedicionId);
    }
}
