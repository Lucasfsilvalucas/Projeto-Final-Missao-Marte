package missaomarte.application;
import java.util.List;
import missaomarte.domain.Posicao;

public record ResultadoTurno(String mensagem, EstadoPartida estado,
                             List<EventoTurno> eventos, List<Posicao> impactos) {
    public ResultadoTurno(String mensagem, EstadoPartida estado) {
        this(mensagem, estado, List.of(), List.of());
    }
    public ResultadoTurno(String mensagem, EstadoPartida estado, List<EventoTurno> eventos) {
        this(mensagem, estado, eventos, List.of());
    }
    public ResultadoTurno {
        eventos = List.copyOf(eventos);
        impactos = List.copyOf(impactos);
    }
}
