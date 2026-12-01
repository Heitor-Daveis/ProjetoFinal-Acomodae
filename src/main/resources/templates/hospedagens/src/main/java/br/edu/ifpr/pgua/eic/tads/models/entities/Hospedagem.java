package br.edu.ifpr.pgua.eic.tads.models.entities;

import java.time.LocalDateTime;

public class Hospedagem {
    protected int id;
    protected Usuario anfitriao; 
    protected String titulo;
    protected String descricao;
    protected double precoNoite;
    protected String localizacao;
    protected int capacidadeHospede;
    protected LocalDateTime dataCriacao;

    public Hospedagem(Usuario anfitriao, String titulo, String descricao, double precoNoite, String localizacao,
            int capacidadeHospede, LocalDateTime dataCriacao) {
        this.anfitriao = anfitriao;
        this.titulo = titulo;
        this.descricao = descricao;
        this.precoNoite = precoNoite;
        this.localizacao = localizacao;
        this.capacidadeHospede = capacidadeHospede;
        this.dataCriacao = dataCriacao;
    }


    //com int
    public Hospedagem(int id, Usuario anfitriao, String titulo, String descricao, double precoNoite, String localizacao,
            int capacidadeHospede, LocalDateTime dataCriacao) {
        this.id = id;
        this.anfitriao = anfitriao;
        this.titulo = titulo;
        this.descricao = descricao;
        this.precoNoite = precoNoite;
        this.localizacao = localizacao;
        this.capacidadeHospede = capacidadeHospede;
        this.dataCriacao = dataCriacao;
    }


    public int getId() {
        return id;
    }


    public void setId(int id) {
        this.id = id;
    }


    public Usuario getAnfitriao() {
        return anfitriao;
    }


    public void setAnfitriao(Usuario anfitriao) {
        this.anfitriao = anfitriao;
    }


    public String getTitulo() {
        return titulo;
    }


    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }


    public String getDescricao() {
        return descricao;
    }


    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }


    public double getPrecoNoite() {
        return precoNoite;
    }


    public void setPrecoNoite(double precoNoite) {
        this.precoNoite = precoNoite;
    }


    public String getLocalizacao() {
        return localizacao;
    }


    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }


    public int getCapacidadeHospede() {
        return capacidadeHospede;
    }


    public void setCapacidadeHospede(int capacidadeHospede) {
        this.capacidadeHospede = capacidadeHospede;
    }


    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }


    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

}


