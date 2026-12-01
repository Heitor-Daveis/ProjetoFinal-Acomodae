package br.edu.ifpr.pgua.eic.tads.controllers;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.daos.UsuarioDao;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario.TipoUsuario;
import br.edu.ifpr.pgua.eic.tads.models.repositories.UsuarioRepository;
import io.javalin.http.Context;

public class UsuarioController {

    private UsuarioRepository repositorio;
    private UsuarioDao dao;

    public UsuarioController(UsuarioRepository repositorio, UsuarioDao usuarioDao) {
        this.repositorio = repositorio;
        this.dao = usuarioDao; 
    }

    public void get(Context ctx) {
        ctx.render("/usuarios/cadastro");
    }

    public void post(Context ctx) {
        String nome = ctx.formParam("nome");
        String email = ctx.formParam("email");
        String senha = ctx.formParam("senha");
        String telefone = ctx.formParam("telefone");
        String tipo = ctx.formParam("tipo-u");

        TipoUsuario tipoUsuario;

        if ("anfitriao".equals(tipo)) {
            tipoUsuario = TipoUsuario.Anfitriao;
        } else {
            tipoUsuario = TipoUsuario.Hospede;
        }

        Resultado<Usuario> res = repositorio.criar(nome, telefone, email, senha, tipoUsuario, LocalDateTime.now());

        ctx.render("/usuarios/cadastro", Map.of("mensagem", res.getMsg(), "sucesso", res.foiSucesso()));
    }

    public void getAtualizar(Context ctx){
        Usuario usuarioLogado = ctx.sessionAttribute("usuario");

        if (usuarioLogado == null) {
            ctx.redirect("/usuarios/login");
            return;
        }
        
        Resultado<Usuario> res = repositorio.buscarId(usuarioLogado.getId());

        Map <String, Object> dados = new HashMap<>();
        if(res.foiSucesso()){
            dados.put("usuario", res.comoSucesso().getObj());
        } else{
            dados.put("usuario", usuarioLogado);
        }

        ctx.render("/usuarios/cadastro", dados);
    }

    public void postAtualizar(Context ctx) {
        Usuario usuarioLogado = ctx.sessionAttribute("usuario");

        if (usuarioLogado == null) {
            ctx.redirect("/usuarios/login");
            return;
        }

        int id = usuarioLogado.getId();
        String nome = ctx.formParam("nome");
        String telefone = ctx.formParam("telefone");
        String email = ctx.formParam("email");
        String senha = ctx.formParam("senha");

        String tipoStr = ctx.formParam("tipoUsuario");
        TipoUsuario tipoUsuario = (tipoStr != null && !tipoStr.isEmpty()) 
                ? TipoUsuario.valueOf(tipoStr) 
                : usuarioLogado.getTipoUsuario();

        Resultado<Usuario> res = repositorio.atualizar(id, nome, telefone, email, senha, tipoUsuario);

        Map<String, Object> dados = new HashMap<>();
        dados.put("mensagem", res.getMsg());
        dados.put("sucesso", res.foiSucesso());

        if (res.foiSucesso()) {
            Usuario usuarioAtualizado = res.comoSucesso().getObj();
            ctx.sessionAttribute("usuario", usuarioAtualizado);
            dados.put("usuario", usuarioAtualizado);
        } else {
            dados.put("usuario", usuarioLogado);
        }
        ctx.render("/usuarios/cadastro", dados);
    }

    public void listar(Context ctx) {
        Resultado<List<Usuario>> res = repositorio.listar();

        Map<String, Object> dados = new HashMap<>();

        if (res.foiSucesso()) {
            dados.put("usuarios", res.comoSucesso().getObj());
        } else {
            System.out.println("Erro ao listar: " + res.getMsg());
            dados.put("mensagem", res.getMsg());
        }

        ctx.render("/usuarios/lista", dados);
    }

    public void paginaLogin(Context ctx) {
        ctx.render("/usuarios/login");
    }

    public void autenticar(Context ctx) {
        String email = ctx.formParam("email");
        String senha = ctx.formParam("senha");

        Resultado<List<Usuario>> resultado = repositorio.listar();

        if (resultado.foiSucesso()) {
            List<Usuario> usuarios = resultado.comoSucesso().getObj();

            for (Usuario usuario : usuarios) {
                
                if (email != null && usuario.getEmail().equalsIgnoreCase(email) &&
                        usuario.getSenha() != null && usuario.getSenha().equals(senha)) {
                    ctx.sessionAttribute("usuario", usuario);
                    ctx.redirect("/hospedagens/hospedagem");
                    return;
                }
            }
        } else {
            System.out.println("Erro no listar durante login: " + resultado.getMsg());
        }

        Map<String, Object> dados = new HashMap<>();
        dados.put("mensagem", "E-mail ou senha inválidos!");
        ctx.status(400).render("/usuarios/login", dados);
    }

    public void getLogout(Context ctx) {
        ctx.req().getSession().invalidate();
        ctx.redirect("/usuarios/login");
    }

    public void getRemover(Context ctx) {
        Usuario usuarioLogado = ctx.sessionAttribute("usuario");

        if (usuarioLogado == null) {
            ctx.redirect("/usuarios/login");
            return;
        }

        Resultado<Usuario> res = repositorio.remover(usuarioLogado.getId());

        if (res.foiSucesso()) {
            ctx.req().getSession().invalidate();
            ctx.redirect("/usuarios/login");
            return;
        }

        Map<String, Object> dados = new HashMap<>();
        dados.put("usuario", usuarioLogado);
        dados.put("mensagem", res.getMsg());
        dados.put("sucesso", false);
        ctx.render("/usuarios/cadastro", dados);
    }
}