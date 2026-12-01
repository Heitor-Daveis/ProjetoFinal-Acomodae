package br.edu.ifpr.pgua.eic.tads.models.repositories;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.daos.HospedagemDao;
import br.edu.ifpr.pgua.eic.tads.models.daos.UsuarioDao;
import br.edu.ifpr.pgua.eic.tads.models.entities.Hospedagem;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;



public class HospedagemRepositoryImpl implements HospedagemRepository {

    private HospedagemDao dao;
    private UsuarioDao usuarioDao;
    private int titulo_limite = 170;
    private int localizacao_limite = 255;

    
    public HospedagemRepositoryImpl(HospedagemDao dao, UsuarioDao usuarioDao) {
        this.dao = dao;
        this.usuarioDao = usuarioDao;
    }

    @Override
    public Resultado<Hospedagem> criar(int idAnfitriao, String titulo, String descricao, double precoNoite,
            String localizacao, int capacidadeHospede) {
                
        if (titulo == null || titulo.isBlank()){
            return Resultado.erro("Título inválido!");
        } else if(titulo.length() > titulo_limite){
            return Resultado.erro("Excedeu o limite de caracteres (170)");
        }

        if (precoNoite<= 0){
            return Resultado.erro("Valor inválido");
        }

        if(localizacao == null || localizacao.isBlank()){
            return Resultado.erro("Título inválido!");
        } else if (localizacao.length() > localizacao_limite){
            return Resultado.erro("Excedeu o limite de caracteres (255)");
        }

        if(capacidadeHospede == 0){
            return Resultado.erro("Valor inválido");
        } 

        Resultado<Usuario> resUsuario = usuarioDao.buscarId(idAnfitriao);
        if (!resUsuario.foiSucesso()) {
            return Resultado.erro(resUsuario.getMsg());
        }

        Usuario anfitriao = resUsuario.comoSucesso().getObj();
        Hospedagem h = new Hospedagem(anfitriao, titulo, descricao, precoNoite, localizacao, capacidadeHospede, LocalDateTime.now());

        return dao.criar(h);
    }

    @Override
    public Resultado<List<Hospedagem>> listar() {
        return dao.listar();
    }

    @Override
    public Resultado<Hospedagem> buscarId(int id) {
        return dao.buscarId(id);
    }

    @Override
    public Resultado<Hospedagem> atualizar(int id, String titulo, String descricao, double precoNoite,
            String localizacao, int capacidadeHospede) {

        
            if (titulo == null || titulo.isBlank()) {
                return Resultado.erro("O título da hospedagem é obrigatório!");
            }

            if (precoNoite <= 0) {
                return Resultado.erro("O preço por noite deve ser maior que zero!");
            }

            if (capacidadeHospede <= 0) {
                return Resultado.erro("A capacidade de hóspedes deve ser de pelo menos 1 pessoa!");
            }

            Resultado<Hospedagem> busca = dao.buscarId(id);
            if (!busca.foiSucesso()) {
                return Resultado.erro("Hospedagem não encontrada!");
            }

        Hospedagem hospedagem = busca.comoSucesso().getObj();
        hospedagem.setTitulo(titulo);
        hospedagem.setDescricao(descricao);
        hospedagem.setPrecoNoite(precoNoite);
        hospedagem.setLocalizacao(localizacao);
        hospedagem.setCapacidadeHospede(capacidadeHospede);

        return dao.atualizar(hospedagem);
    }

    @Override
    public Resultado<Hospedagem> remover(int id) {
        return dao.remover(id);
    }
    
}
