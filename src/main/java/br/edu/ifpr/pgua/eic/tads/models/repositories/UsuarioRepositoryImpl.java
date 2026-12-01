package br.edu.ifpr.pgua.eic.tads.models.repositories;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.daos.UsuarioDao;

import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;

import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario.TipoUsuario;

public class UsuarioRepositoryImpl implements UsuarioRepository {

    private UsuarioDao dao;
    private int texo_limite = 255;
    
    public UsuarioRepositoryImpl(UsuarioDao dao) {
        this.dao = dao;
    }

    @Override
    public Resultado<Usuario> criar(String nome, String telefone, String email, String senha, TipoUsuario tipoUsuario, LocalDateTime dataCriacao) {
        if (nome == null || nome.isBlank()) {
            return Resultado.erro("Nome de usuário é obrigatório!");
        } else if (nome.length() > texo_limite){
            return Resultado.erro("Excedeu o limite de caracteres (255)");
        }

        if (email == null || email.isBlank() || !email.contains("@")) {
            return Resultado.erro("E-mail de usuário inválido!");
        } 
        else if (email.length() > texo_limite){
            return Resultado.erro("Excedeu o limite de caracteres (255)");
        }

        if (senha == null || senha.isBlank()){
            return Resultado.erro("A senha é obrigatória!");
        } else if (senha.length() > texo_limite){
            return Resultado.erro("Excedeu o limite de caracteres (255)");
        }

        Usuario u = new Usuario(nome, telefone, email, senha, tipoUsuario, dataCriacao);
        return dao.criar(u);
    }

    @Override
    public Resultado<List<Usuario>> listar() {
        
        return dao.listar();
    }

    @Override
    public Resultado<Usuario> buscarId(int id) {
        return dao.buscarId(id);
    }

    @Override
    public Resultado<Usuario> atualizar(int id, String nome, String telefone, String email, String senha,
            TipoUsuario tipoUsuario) {

        Resultado<Usuario> busca = dao.buscarId(id);        
        
        if(!busca.foiSucesso()){
            return Resultado.erro("Usuário não encontrado!");
        }        

        Usuario usuario = busca.comoSucesso().getObj();
        usuario.setNome(nome);
        usuario.setTelefone(telefone);
        usuario.setEmail(email);
        usuario.setSenha(senha);
        usuario.setTipoUsuario(tipoUsuario);

        return dao.atualizar(usuario);
    }

    @Override
    public Resultado<Usuario> remover(int id) {
        return dao.remover(id);
    }

    @Override
    public Resultado<Usuario> autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            return Resultado.erro("Preencha e-mail e senha!");
        }

    Resultado<List<Usuario>> resLista = dao.listar();
        if (!resLista.foiSucesso()) {
            return Resultado.erro("Erro ao buscar usuários: " + resLista.getMsg());
        }

        for (Usuario u : resLista.comoSucesso().getObj()) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getSenha().equals(senha)) {
                return Resultado.sucesso("Login realizado com sucesso!", u);
            }
        }
        return Resultado.erro("E-mail ou senha inválidos!");
    }
}

  
  
