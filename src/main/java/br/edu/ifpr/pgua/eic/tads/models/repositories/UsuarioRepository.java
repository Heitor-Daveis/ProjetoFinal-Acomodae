package br.edu.ifpr.pgua.eic.tads.models.repositories;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario.TipoUsuario;

public interface UsuarioRepository {
    public Resultado<Usuario> criar(String nome, String telefone, String email, String senha, TipoUsuario tipoUsuario, LocalDateTime dataCriacao);
    public Resultado<List<Usuario>> listar();
    public Resultado<Usuario> buscarId(int id);
    public Resultado<Usuario> atualizar(int id, String nome, String telefone, String email, String senha, TipoUsuario tipoUsuario);
    public Resultado<Usuario> remover(int id);
    public Resultado<Usuario> autenticar(String email, String senha);
}
