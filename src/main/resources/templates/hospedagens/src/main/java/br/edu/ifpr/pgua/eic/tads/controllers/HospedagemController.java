package br.edu.ifpr.pgua.eic.tads.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.entities.Hospedagem;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario.TipoUsuario;
import br.edu.ifpr.pgua.eic.tads.models.repositories.HospedagemRepository;
import br.edu.ifpr.pgua.eic.tads.models.repositories.UsuarioRepository;
import io.javalin.http.Context;

public class HospedagemController {
    private HospedagemRepository repositorio;
    private UsuarioRepository usuarioRepositorio;

    public HospedagemController(HospedagemRepository repositorio, UsuarioRepository usuarioRepositorio) {
        this.repositorio = repositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    public void get(Context ctx){
        Map<String, Object> dados = new HashMap<>();
        dados.put("usuario", ctx.sessionAttribute("usuario"));
        ctx.render("/hospedagens/cadastro", dados);
    }

    public void post(Context ctx){

        Usuario usuarioLogado = ctx.sessionAttribute("usuario");

        if(usuarioLogado == null || usuarioLogado.getTipoUsuario() != TipoUsuario.Anfitriao){
            ctx.redirect("/usuarios/login");
            return;
        }

        String titulo = ctx.formParam("titulo");
        String descricao = ctx.formParam("descricao");
        double preco = Double.parseDouble(ctx.formParam("preco"));
        String localizacao = ctx.formParam("localizacao");
        int capacidade = Integer.parseInt(ctx.formParam("capacidade"));

        Resultado<Hospedagem> res = repositorio.criar(usuarioLogado.getId(), titulo, descricao, preco, localizacao, capacidade);

        Map<String, Object> dados = new HashMap<>();

        dados.put("usuario", usuarioLogado);
        dados.put("mensagem", res.getMsg());
        dados.put("sucesso", res.foiSucesso());

        ctx.render("/hospedagens/cadastro", Map.of("mensagem", res.getMsg(), "sucesso", res.foiSucesso()));
    }

    public void listar(Context ctx){

        String busca = ctx.queryParam("busca");
        Resultado<List<Hospedagem>> res = repositorio.listar();

        Map<String, Object> dados = new HashMap<>();
        dados.put("usuario", ctx.sessionAttribute("usuario"));
        dados.put("busca", busca);

        if(res.foiSucesso()){
            List<Hospedagem> lista = res.comoSucesso().getObj();

            if(busca != null && !busca.trim().isEmpty()){
                String termo = busca.toLowerCase();
               lista = lista.stream().filter(h -> h.getTitulo().toLowerCase().contains(termo)
                || h.getLocalizacao().toLowerCase().contains(termo)).collect(Collectors.toList());
            }
            dados.put("hospedagens", lista);

        } else{
            System.out.println("Erro ao listar: " + res.getMsg());
            dados.put("mensagem", res.getMsg());
        }

        ctx.render("/hospedagens/hospedagem", dados);
    }

    public void getAtualizar(Context ctx){
        Usuario usuarioLogado = ctx.sessionAttribute("usuario");
        
        if(usuarioLogado == null || usuarioLogado.getTipoUsuario() != TipoUsuario.Anfitriao){
            ctx.redirect("/usuarios/login");
            return;
        }

        int id = Integer.parseInt(ctx.pathParam("id"));
        Resultado<Hospedagem> res = repositorio.buscarId(id);

        Map<String, Object> dados =new HashMap<>();
        dados.put("usuario", usuarioLogado);

        if (res.foiSucesso()){
            Hospedagem h = res.comoSucesso().getObj();

            if(h.getAnfitriao().getId() != usuarioLogado.getId()){
                ctx.redirect("/hospedagens/listar");
                return;
            }
            dados.put("hospedagem", h);
        }
        ctx.render("/hospedagens/cadastro", dados);
    }

    public void postAtualizar(Context ctx){

        Usuario usuarioLogado = ctx.sessionAttribute("usuario");
        
        if(usuarioLogado == null || usuarioLogado.getTipoUsuario() != TipoUsuario.Anfitriao){
            ctx.redirect("/usuarios/login");
            return;
        }

        int id = Integer.parseInt(ctx.pathParam("id"));
        Resultado<Hospedagem> resBusca = repositorio.buscarId(id);

        if(!resBusca.foiSucesso()){
            ctx.redirect("/hospedagens/listar");
            return;
        }

        Hospedagem h = resBusca.comoSucesso().getObj();
        if (h.getAnfitriao().getId() != usuarioLogado.getId()){
            ctx.redirect("/hospedagens/listar");
            return;
        }

        String titulo = ctx.formParam("titulo");
        String descricao = ctx.formParam("descricao");
        double preco = Double.parseDouble(ctx.formParam("preco"));
        String localizacao = ctx.formParam("localizacao");
        int capacidade = Integer.parseInt(ctx.formParam("capacidade"));

        Resultado<Hospedagem> res = repositorio.atualizar(id, titulo, descricao, preco, localizacao, capacidade);

        Map<String, Object> dados = new HashMap<>();

        dados.put("usuario", usuarioLogado);
        dados.put("mensagem", res.getMsg());
        dados.put("sucesso", res.foiSucesso());

        if(res.foiSucesso()){
            dados.put("hospedagem", res.comoSucesso());
        } else{
            dados.put("hospedagem", h);
        }

        ctx.render("/hospedagens/cadastro", dados);
    }

    public void getRemover(Context ctx) {
        Usuario usuarioLogado = ctx.sessionAttribute("usuario");

        if (usuarioLogado == null || usuarioLogado.getTipoUsuario() != TipoUsuario.Anfitriao) {
            ctx.redirect("/usuarios/login");
            return;
        }

        int id = Integer.parseInt(ctx.pathParam("id"));
        Resultado<Hospedagem> resBusca = repositorio.buscarId(id);

        if (resBusca.foiSucesso()) {
            Hospedagem h = resBusca.comoSucesso().getObj();

            if (h.getAnfitriao().getId() == usuarioLogado.getId()) {
                Resultado<Hospedagem> resRemover = repositorio.remover(id);

                if (!resRemover.foiSucesso()) {
                    Resultado<List<Hospedagem>> resLista = repositorio.listar();
                    Map<String, Object> dados = new HashMap<>();
                    dados.put("usuario", usuarioLogado);
                    dados.put("mensagem", resRemover.getMsg());
                    if (resLista.foiSucesso()) {
                        dados.put("hospedagens", resLista.comoSucesso().getObj());
                    }
                    ctx.render("/hospedagens/hospedagem", dados);
                    return;
                }
            }
        }

        ctx.redirect("/hospedagens/hospedagem");
    }    
}
