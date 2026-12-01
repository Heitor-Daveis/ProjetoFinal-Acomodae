package br.edu.ifpr.pgua.eic.tads.models.daos;

import java.util.List;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.entities.Hospedagem;

public interface HospedagemDao {
    public Resultado<Hospedagem> criar(Hospedagem h);
    public Resultado<List<Hospedagem>> listar();
    public Resultado<Hospedagem> buscarId(int id);
    public Resultado<Hospedagem> atualizar(Hospedagem h);
    public Resultado<Hospedagem> remover(int id); 
}
