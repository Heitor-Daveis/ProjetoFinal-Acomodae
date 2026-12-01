package br.edu.ifpr.pgua.eic.tads.models.repositories;

import java.time.LocalDateTime;
import java.util.List;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.entities.Reserva;
import br.edu.ifpr.pgua.eic.tads.models.entities.Reserva.StatusReserva;

public interface ReservaRepository {
    public Resultado<Reserva> criar(int idHospedagem, int idUsuario, LocalDateTime dataHoraEntrada, LocalDateTime dataHoraSaida, double valorTotal, StatusReserva statusReserva);
    public Resultado<List<Reserva>> listar();
    public Resultado<Reserva> buscarId(int id);
    public Resultado<Reserva> atualizar(int id, LocalDateTime dataHoraEntrada, LocalDateTime dataHoraSaida, double valorTotal, StatusReserva statusReserva);
    public Resultado<Reserva> remover(int id);
}
