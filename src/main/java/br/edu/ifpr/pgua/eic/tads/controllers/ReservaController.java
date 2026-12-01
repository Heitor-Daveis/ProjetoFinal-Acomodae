package br.edu.ifpr.pgua.eic.tads.controllers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.FabricaConexoes;
import br.edu.ifpr.pgua.eic.tads.models.entities.Hospedagem;
import br.edu.ifpr.pgua.eic.tads.models.entities.Reserva;
import br.edu.ifpr.pgua.eic.tads.models.entities.Reserva.StatusReserva;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario.TipoUsuario;
import br.edu.ifpr.pgua.eic.tads.models.repositories.HospedagemRepository;
import br.edu.ifpr.pgua.eic.tads.models.repositories.ReservaRepository;
import io.javalin.http.Context;

public class ReservaController {
    private ReservaRepository repositorio;
    private HospedagemRepository hospedagemR;

    public ReservaController(ReservaRepository repositorio, HospedagemRepository hospedagemR) {
        this.repositorio = repositorio;
        this.hospedagemR = hospedagemR;
    }

    public void get(Context ctx){
        Usuario usuarioLogado = ctx.sessionAttribute("usuario");

        if(usuarioLogado == null) {
            ctx.redirect("/usuarios/login");
            return;
        }

        Map<String, Object> dados = new HashMap<>();
        dados.put("usuario", usuarioLogado);

        Resultado<List<Hospedagem>> resHospedagens = hospedagemR.listar();
        if (resHospedagens.foiSucesso()){
            dados.put("hospedagens", resHospedagens.comoSucesso().getObj());
        }else{
            dados.put("mensagem", resHospedagens.getMsg());
        }
        ctx.render("/reservas/cadastro", dados);
    }

    public void post(Context ctx){
        Usuario usuarioLogado = ctx.sessionAttribute("usuario");

        if(usuarioLogado == null) {
            ctx.redirect("/usuarios/login");
            return;
        }

        int idHospedagem = Integer.parseInt(ctx.formParam("idHospedagem"));
        LocalDateTime dataHoraEntrada = LocalDateTime.parse(ctx.formParam("dataHoraEntrada"));
        LocalDateTime dataHoraSaida = LocalDateTime.parse(ctx.formParam("dataHoraSaida"));

        double valorTotal = 0;
        Resultado<List<Hospedagem>> resHospedagens = hospedagemR.listar();
        if(resHospedagens.foiSucesso()){
            for (Hospedagem h : resHospedagens.comoSucesso().getObj()){
                if(h.getId() == idHospedagem){
                    long diarias = ChronoUnit.DAYS.between(dataHoraEntrada.toLocalDate(), dataHoraSaida.toLocalDate());
                    if (diarias <= 0) diarias = 1;
                    valorTotal = diarias * h.getPrecoNoite();
                    break;
                }
            }
        }

        Resultado<Reserva> res = repositorio.criar(idHospedagem, usuarioLogado.getId(), dataHoraEntrada, 
            dataHoraSaida, valorTotal, StatusReserva.pendente);

        Map<String, Object> dados = new HashMap<>();
        dados.put("usuario", usuarioLogado);
        dados.put("mensagem", res.getMsg());
        dados.put("sucesso", res.foiSucesso());

        if(resHospedagens.foiSucesso()){
            dados.put("hospedagens", resHospedagens.comoSucesso().getObj());
        }

        ctx.render("/reservas/cadastro", dados);
    }

    public void listar(Context ctx){
        Usuario usuarioLogado = ctx.sessionAttribute("usuario");

        if(usuarioLogado == null){
            ctx.redirect("/usuarios/login");
            return;
        }

        Resultado<List<Reserva>> res = repositorio.listar();

        Map<String, Object> dados = new HashMap<>();
        dados.put("usuario", usuarioLogado);

        if(res.foiSucesso()){
            List<Reserva> todas = res.comoSucesso().getObj();
            
            if(usuarioLogado.getTipoUsuario() == Usuario.TipoUsuario.Hospede){
                List<Reserva> minhasReservas = new ArrayList<>();
                for(Reserva r : todas){
                    if(r.getUsuario() != null && r.getUsuario().getId() == usuarioLogado.getId()){
                        minhasReservas.add(r);
                    }
                } dados.put("reservas", minhasReservas);
            } else {
                List<Reserva> reservasDoAnfitriao = new ArrayList<>();
                for (Reserva r : todas) {
                    if (r.getHospedagem() != null && r.getHospedagem().getAnfitriao() != null
                            && r.getHospedagem().getAnfitriao().getId() == usuarioLogado.getId()) {
                        reservasDoAnfitriao.add(r);
                    }
                    else {
                    System.out.println("Erro ao listar reservas " + res.getMsg());
                    dados.put("mensagem", res.getMsg()); }
                }   
            }
        }            
                    
        ctx.render("/reservas/lista", dados);
    }

    public void postAtualizarStatus(Context ctx) {
        Usuario usuarioLogado = ctx.sessionAttribute("usuario");

        if (usuarioLogado == null) {
            ctx.redirect("/usuarios/login");
            return;
        }

        int idReserva = Integer.parseInt(ctx.pathParam("id"));
        String statusStr = ctx.formParam("status"); 
        StatusReserva novoStatus = StatusReserva.valueOf(statusStr.toLowerCase());

        Resultado<Reserva> resBusca = repositorio.buscarId(idReserva);

        if (resBusca.foiSucesso()) {
            Reserva r = resBusca.comoSucesso().getObj();

            Resultado<Hospedagem> resHosp = hospedagemR.buscarId(r.getHospedagem().getId());

            boolean ehHospede = r.getUsuario() != null && r.getUsuario().getId() == usuarioLogado.getId();
            boolean ehAnfitriao = resHosp.foiSucesso() 
                    && resHosp.comoSucesso().getObj().getAnfitriao().getId() == usuarioLogado.getId();

            if (ehHospede || ehAnfitriao) {
                repositorio.atualizar( r.getId(), r.getDataHoraEntrada(), r.getDataHoraSaida(), r.getValorTotal(), novoStatus);
            }
        }

        ctx.redirect("/reservas/lista");
    }

    public void getRemover(Context ctx) {
        Usuario usuarioLogado = ctx.sessionAttribute("usuario");

        if (usuarioLogado == null) {
            ctx.redirect("/usuarios/login");
            return;
        }

        int idReserva = Integer.parseInt(ctx.pathParam("id"));
        Resultado<Reserva> resBusca = repositorio.buscarId(idReserva);

        if (resBusca.foiSucesso()) {
            Reserva r = resBusca.comoSucesso().getObj();
            Resultado<Hospedagem> resHosp = hospedagemR.buscarId(r.getHospedagem().getId());

            boolean ehHospede = r.getUsuario() != null && r.getUsuario().getId() == usuarioLogado.getId();
            boolean ehAnfitriao = resHosp.foiSucesso() 
                    && resHosp.comoSucesso().getObj().getAnfitriao().getId() == usuarioLogado.getId();

            if (ehHospede || ehAnfitriao) {
                Resultado<Reserva> resRemover = repositorio.remover(idReserva);

                if (!resRemover.foiSucesso()) {
                    Resultado<List<Reserva>> resLista = repositorio.listar();
                    Map<String, Object> dados = new HashMap<>();
                    dados.put("usuario", usuarioLogado);
                    dados.put("mensagem", resRemover.getMsg());
                    if (resLista.foiSucesso()) {
                        dados.put("reservas", resLista.comoSucesso().getObj());
                    }
                    ctx.render("/reservas/lista", dados);
                    return;
                }
            }
        }

        ctx.redirect("/reservas/lista");
    }
 
}
