package br.edu.ifpr.pgua.eic.tads.models.entities;

import java.time.LocalDateTime;

public class Reserva {

    public enum StatusReserva{
        pendente,
        confirmada,
        cancelada;
    }

    protected int id;
    protected Hospedagem hospedagem;
    protected Usuario usuario;
    protected LocalDateTime dataHoraEntrada;
    protected LocalDateTime dataHoraSaida;
    protected double valorTotal;
    protected StatusReserva statusReserva;
    protected LocalDateTime dataCriacao;

    public Reserva(Hospedagem hospedagem, Usuario usuario, LocalDateTime dataHoraEntrada, LocalDateTime dataHoraSaida,
            double valorTotal, StatusReserva statusReserva, LocalDateTime dataCriacao) {
        this.hospedagem = hospedagem;
        this.usuario = usuario;
        this.dataHoraEntrada = dataHoraEntrada;
        this.dataHoraSaida = dataHoraSaida;
        this.valorTotal = valorTotal;
        this.statusReserva = statusReserva;
        this.dataCriacao = dataCriacao;
    }

    public Reserva(int id, Hospedagem hospedagem, Usuario usuario, LocalDateTime dataHoraEntrada,
            LocalDateTime dataHoraSaida, double valorTotal, StatusReserva statusReserva, LocalDateTime dataCriacao) {
        this.id = id;
        this.hospedagem = hospedagem;
        this.usuario = usuario;
        this.dataHoraEntrada = dataHoraEntrada;
        this.dataHoraSaida = dataHoraSaida;
        this.valorTotal = valorTotal;
        this.statusReserva = statusReserva;
        this.dataCriacao = dataCriacao;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Hospedagem getHospedagem() {
        return hospedagem;
    }

    public void setHospedagem(Hospedagem hospedagem) {
        this.hospedagem = hospedagem;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getDataHoraEntrada() {
        return dataHoraEntrada;
    }

    public void setDataHoraEntrada(LocalDateTime dataHoraEntrada) {
        this.dataHoraEntrada = dataHoraEntrada;
    }

    public LocalDateTime getDataHoraSaida() {
        return dataHoraSaida;
    }

    public void setDataHoraSaida(LocalDateTime dataHoraSaida) {
        this.dataHoraSaida = dataHoraSaida;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public StatusReserva getStatusReserva() {
        return statusReserva;
    }

    public void setStatusReserva(StatusReserva statusReserva) {
        this.statusReserva = statusReserva;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

}
