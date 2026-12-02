package br.edu.ifpr.pgua.eic.tads.models.daos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.FabricaConexoes;
import br.edu.ifpr.pgua.eic.tads.models.entities.Hospedagem;
import br.edu.ifpr.pgua.eic.tads.models.entities.Reserva;
import br.edu.ifpr.pgua.eic.tads.models.entities.Reserva.StatusReserva;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario.TipoUsuario;
public class ReservaDaoImpl implements ReservaDao {

        private FabricaConexoes fabrica;

    public ReservaDaoImpl(FabricaConexoes fabrica){
        this.fabrica = fabrica;
    }

    @Override
    public Resultado<Reserva> criar(Reserva r) {
        
        String sql = "INSERT INTO acomodae_reserva(id_hospedagem, id_usuario, data_entrada, data_saida, hora_entrada, hora_saida, valor_total, status_reserva, data_criacao) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try(Connection con = fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            pstm.setInt(1, r.getHospedagem().getId());
            pstm.setInt(2, r.getUsuario().getId());
            pstm.setDate(3, Date.valueOf(r.getDataHoraEntrada().toLocalDate()));
            pstm.setDate(4, Date.valueOf(r.getDataHoraSaida().toLocalDate()));
            pstm.setTime(5, Time.valueOf(r.getDataHoraEntrada().toLocalTime()));
            pstm.setTime(6, Time.valueOf(r.getDataHoraSaida().toLocalTime()));
            pstm.setDouble(7, r.getValorTotal());
            pstm.setString(8, r.getStatusReserva().name().toLowerCase());
            pstm.setTimestamp(9, Timestamp.valueOf(r.getDataCriacao()));

            pstm.executeUpdate();

            ResultSet rs = pstm.getGeneratedKeys();
            if(rs.next()){
                r.setId(rs.getInt(1));
            }
            return Resultado.sucesso("Reserva realizada!", r);
        }
        catch(SQLException e){
            System.out.println(e.getMessage());
            return Resultado.erro(e.getMessage());
        }
    }

    @Override
    public Resultado<List<Reserva>> listar() {
    ArrayList<Reserva> lista = new ArrayList<>();

    try (Connection con = fabrica.getConnection()) {
        String sql = "SELECT r.*, h.titulo AS titulo_hospedagem, h.usuario_anfitriao AS id_anfitriao, u.nome AS nome_hospede " +
                     "FROM acomodae_reserva r " +
                     "INNER JOIN acomodae_hospedagem h ON r.id_hospedagem = h.id_hospedagem " +
                     "INNER JOIN acomodae_usuario u ON r.id_usuario = u.id_usuario";

        PreparedStatement pstm = con.prepareStatement(sql);
        ResultSet rs = pstm.executeQuery();

        while (rs.next()) {
            int id = rs.getInt("id_reserva");
            int idHospedagem = rs.getInt("id_hospedagem");
            int idUsuario = rs.getInt("id_usuario");
            String tituloHospedagem = rs.getString("titulo_hospedagem");
            int idAnfitriao = rs.getInt("id_anfitriao");
            String nomeHospede = rs.getString("nome_hospede");

            LocalDate dataEntrada = rs.getDate("data_entrada").toLocalDate();
            LocalDate dataSaida = rs.getDate("data_saida").toLocalDate();
            LocalTime horaEntrada = rs.getTime("hora_entrada").toLocalTime();
            LocalTime horaSaida = rs.getTime("hora_saida").toLocalTime();

            LocalDateTime dataHoraEntrada = dataEntrada.atTime(horaEntrada);
            LocalDateTime dataHoraSaida = dataSaida.atTime(horaSaida);

            double valorTotal = rs.getDouble("valor_total");
            LocalDateTime dataCriacao = rs.getTimestamp("data_criacao").toLocalDateTime();

            String statusR = rs.getString("status_reserva");
            StatusReserva statusReserva;

            if (statusR.equalsIgnoreCase("confirmada")) {
                statusReserva = StatusReserva.confirmada;
            } else if (statusR.equalsIgnoreCase("cancelada")) {
                statusReserva = StatusReserva.cancelada;
            } else {
                statusReserva = StatusReserva.pendente;
            }

            Usuario anfitriao = new Usuario(idAnfitriao, null, null, null, null, TipoUsuario.Anfitriao, null);
            Hospedagem hospedagem = new Hospedagem(idHospedagem, anfitriao, tituloHospedagem, null, 0, null, 0, null);
            Usuario usuario = new Usuario(idUsuario, nomeHospede, null, null, null, TipoUsuario.Hospede, null);

            Reserva r = new Reserva(id, hospedagem, usuario, dataHoraEntrada, dataHoraSaida, valorTotal, statusReserva, dataCriacao);
            lista.add(r);
        }

        return Resultado.sucesso("Lista carregada", lista);

        } catch (SQLException e) {
        System.out.println("Erro ao listar: " + e.getMessage());
        return Resultado.erro(e.getMessage());
        }
    }

    @Override
    public Resultado<Reserva> buscarId(int id) {
    String sql = "SELECT * FROM acomodae_reserva WHERE id_reserva=?";

        try(Connection con = fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sql);
            pstm.setInt(1, id);

            ResultSet rs = pstm.executeQuery();

            if(rs.next()){
                int idHospedagem = rs.getInt("id_hospedagem");
                int idUsuario = rs.getInt("id_usuario");
                LocalDate dataEntrada = rs.getDate("data_entrada").toLocalDate();
                LocalDate dataSaida = rs.getDate("data_saida").toLocalDate();

                LocalTime horaEntrada = rs.getTime("hora_entrada").toLocalTime();
                LocalTime horaSaida = rs.getTime("hora_saida").toLocalTime();

                LocalDateTime dataHoraEntrada = dataEntrada.atTime(horaEntrada);
                LocalDateTime dataHoraSaida = dataSaida.atTime(horaSaida);

                double valorTotal = rs.getDouble("valor_total");

                LocalDateTime dataCriacao = rs.getTimestamp("data_criacao").toLocalDateTime();
                
                String statusR = rs.getString("status_reserva");
                StatusReserva statusReserva;

                    if(statusR.equalsIgnoreCase("confirmada")){
                        statusReserva = StatusReserva.confirmada;
                    } else if(statusR.equalsIgnoreCase("cancelada")){
                        statusReserva = StatusReserva.cancelada;
                    } else {
                        statusReserva = StatusReserva.pendente;
                    }
                Hospedagem hospedagem = new Hospedagem(idHospedagem, null, null, null, 0, null, 0, null);
                Usuario usuario = new Usuario(idUsuario, null, null, null, null, TipoUsuario.Hospede, null);

                Reserva r = new Reserva(id, hospedagem, usuario, dataHoraEntrada, dataHoraSaida, valorTotal, statusReserva, dataCriacao);

                return Resultado.sucesso("Reserva: \n", r);
                
            }
            return Resultado.erro("Não foi possível acessar a reserva");
        }
        catch(SQLException e){
            System.out.println(e.getMessage());
            return Resultado.erro(e.getMessage());
        }
    }

    @Override
    public Resultado<Reserva> atualizar(Reserva r) {

        String sql = "UPDATE acomodae_reserva SET data_entrada=?, data_saida=?, hora_entrada=?, hora_saida=?, valor_total=?, status_reserva=? WHERE id_reserva=?";
        try(Connection con = fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sql);

            pstm.setDate(1, Date.valueOf(r.getDataHoraEntrada().toLocalDate()));
            pstm.setDate(2, Date.valueOf(r.getDataHoraSaida().toLocalDate()));
            pstm.setTime(3, Time.valueOf(r.getDataHoraEntrada().toLocalTime()));
            pstm.setTime(4, Time.valueOf(r.getDataHoraSaida().toLocalTime()));
            pstm.setDouble(5, r.getValorTotal());
            pstm.setString(6, r.getStatusReserva().name().toLowerCase());
            pstm.setInt(7, r.getId());

            int res = pstm.executeUpdate();

            if(res == 1){
                return Resultado.sucesso("Reserva atualizada", r);
            }

            return Resultado.erro("Erro ao atualizar");
        } 
        catch(SQLException e){
            System.out.println(e.getMessage());
            return Resultado.erro(e.getMessage());
        }

    }

    @Override
    public Resultado<Reserva> remover(int id) {
        String sql = "DELETE FROM acomodae_reserva WHERE id_reserva=?";

        try(Connection con = fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sql);

            pstm.setInt(1, id);

            int res = pstm.executeUpdate();

            if(res == 1){
                return Resultado.sucesso("Reserva removida", null);
            } 
            return Resultado.erro("Erro ao remover reserva");
        }
        catch(SQLException e){
            System.out.println(e.getMessage());
            return Resultado.erro(e.getMessage());
        }
    }

}