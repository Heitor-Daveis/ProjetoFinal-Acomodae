package br.edu.ifpr.pgua.eic.tads.models.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Usuario extends Pessoa {

    public enum TipoUsuario{
        Hospede,
        Anfitriao;
    }
    
    private String telefone;
    private String email;
    private String senha;
    private TipoUsuario tipoUsuario;
    private LocalDateTime dataCadastro; 

    public Usuario(int id, String nome, String telefone, String email, String senha, TipoUsuario tipoUsuario,
            LocalDateTime dataCadastro) {
        super(id, nome);
        this.telefone = telefone;
        this.email = email;
        this.senha = senha;
        this.tipoUsuario = tipoUsuario;

        if (dataCadastro != null) {
            this.dataCadastro = (dataCadastro != null) ? dataCadastro : LocalDateTime.now();
        }
    }

    public Usuario(String nome, String telefone, String email, String senha, TipoUsuario tipoUsuario,
            LocalDateTime dataCriacao) {
        super(nome);
        this.telefone = telefone;
        this.email = email;
        this.senha = senha;
        this.tipoUsuario = tipoUsuario;
        this.dataCadastro = (dataCadastro != null) ? dataCadastro : LocalDateTime.now();
    }


    public String getTelefone() {
        return telefone;
    }


    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }


    public String getEmail() {
        return email;
    }


    public void setEmail(String email) {
        this.email = email;
    }


    public String getSenha() {
        return senha;
    }


    public void setSenha(String senha) {
        this.senha = senha;
    }


    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(TipoUsuario tipoUsuario){
        this.tipoUsuario = tipoUsuario;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro){
        this.dataCadastro = dataCadastro;
    }

}
