package br.edu.ifpr.pgua.eic.tads.models.repositories;

import java.time.LocalDateTime;
import java.util.List;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.entities.Hospedagem;

public interface HospedagemRepository {
    public Resultado<Hospedagem> criar(int idAnfitriao, String titulo, String descricao, double precoNoite, String localizacao,
            int capacidadeHospede);
    
    public Resultado<List<Hospedagem>> listar();
    public Resultado<Hospedagem> buscarId(int id);
    public Resultado<Hospedagem> atualizar(int id, String titulo, String descricao, double precoNoite, String localizacao, int capacidadeHospede);
    public Resultado<Hospedagem> remover(int id);
}
