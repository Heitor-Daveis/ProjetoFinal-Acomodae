package br.edu.ifpr.pgua.eic.tads.models.daos;

import java.util.List;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.entities.Reserva;

public interface ReservaDao {
    public Resultado<Reserva> criar(Reserva r);
    public Resultado<List<Reserva>> listar();
    public Resultado<Reserva> buscarId(int id);
    public Resultado<Reserva> atualizar(Reserva r);
    public Resultado<Reserva> remover(int id);
}
