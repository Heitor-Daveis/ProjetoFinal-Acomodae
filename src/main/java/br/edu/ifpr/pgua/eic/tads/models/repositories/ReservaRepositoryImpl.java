package br.edu.ifpr.pgua.eic.tads.models.repositories;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.daos.HospedagemDao;
import br.edu.ifpr.pgua.eic.tads.models.daos.HospedagemDaoImpl;
import br.edu.ifpr.pgua.eic.tads.models.daos.ReservaDao;
import br.edu.ifpr.pgua.eic.tads.models.daos.UsuarioDao;
import br.edu.ifpr.pgua.eic.tads.models.entities.Hospedagem;
import br.edu.ifpr.pgua.eic.tads.models.entities.Reserva;
import br.edu.ifpr.pgua.eic.tads.models.entities.Reserva.StatusReserva;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;

public class ReservaRepositoryImpl implements ReservaRepository {

    private ReservaDao dao;
    private HospedagemDao hospedagemDao;
    private UsuarioDao usuarioDao;
    

    public ReservaRepositoryImpl(ReservaDao dao, HospedagemDao hospedagemDao, UsuarioDao usuarioDao) {
        this.dao = dao;
        this.hospedagemDao = hospedagemDao;
        this.usuarioDao = usuarioDao;
    }

    @Override
    public Resultado<Reserva> criar(int idHospedagem, int idUsuario, LocalDateTime dataHoraEntrada,
            LocalDateTime dataHoraSaida, double valorTotal, StatusReserva statusReserva) {
        

        Resultado<Hospedagem> resHospedagem = hospedagemDao.buscarId(idHospedagem);
        if (!resHospedagem.foiSucesso()) {
            return Resultado.erro(resHospedagem.getMsg());
        }

        Resultado<Usuario> resUsuario = usuarioDao.buscarId(idUsuario);
        if (!resUsuario.foiSucesso()) {
            return Resultado.erro(resUsuario.getMsg());
        }

        if(dataHoraEntrada == null || dataHoraSaida == null){
            return Resultado.erro("Insira a data");
        } else if (dataHoraSaida.isBefore(dataHoraEntrada) || dataHoraSaida.isEqual(dataHoraEntrada)) {
            return Resultado.erro("Data de saída inválida!");
        }

        long noites = ChronoUnit.DAYS.between(dataHoraEntrada.toLocalDate(), dataHoraSaida.toLocalDate());

        
        Hospedagem h = resHospedagem.comoSucesso().getObj();

        valorTotal = noites * h.getPrecoNoite();

        Usuario u = resUsuario.comoSucesso().getObj();
        Reserva r = new Reserva(0, h, u, dataHoraEntrada, dataHoraSaida, valorTotal, statusReserva, LocalDateTime.now());

        return dao.criar(r);
        
    }

    @Override
    public Resultado<List<Reserva>> listar() {
        return dao.listar();
 
    }

    @Override
    public Resultado<Reserva> buscarId(int id) {
        return dao.buscarId(id);
    }

    @Override
    public Resultado<Reserva> atualizar(int id, LocalDateTime dataHoraEntrada, LocalDateTime dataHoraSaida,
            double valorTotal, StatusReserva statusReserva) {
        
        Resultado<Reserva> busca = dao.buscarId(id);
        if(!busca.foiSucesso()){
            return Resultado.erro("Reserva não encontrada!");
        }        

        Reserva reserva = busca.comoSucesso().getObj();
        reserva.setDataHoraEntrada(dataHoraEntrada);
        reserva.setDataHoraSaida(dataHoraSaida);
        reserva.setValorTotal(valorTotal);
        reserva.setStatusReserva(statusReserva);

        return dao.atualizar(reserva);
    }

    @Override
    public Resultado<Reserva> remover(int id) {
        return dao.remover(id);
    }
    
}
