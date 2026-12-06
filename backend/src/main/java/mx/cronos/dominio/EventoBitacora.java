package mx.cronos.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "bitacora")
public class EventoBitacora {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime momento;
    private String tipo;
    private String mensaje;

    @Column(name = "expedicion_id")
    private Long expedicionId;

    protected EventoBitacora() {
    }

    public EventoBitacora(String tipo, String mensaje, Long expedicionId) {
        this.momento = LocalDateTime.now().withNano(0);
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.expedicionId = expedicionId;
    }

    public Long getId() { return id; }
    public LocalDateTime getMomento() { return momento; }
    public String getTipo() { return tipo; }
    public String getMensaje() { return mensaje; }
    public Long getExpedicionId() { return expedicionId; }
}
