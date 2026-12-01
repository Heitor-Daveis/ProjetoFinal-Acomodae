package br.edu.ifpr.pgua.eic.tads.models.daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.github.hugoperlin.results.Resultado;

import br.edu.ifpr.pgua.eic.tads.models.FabricaConexoes;
import br.edu.ifpr.pgua.eic.tads.models.entities.Hospedagem;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario.TipoUsuario;

public class HospedagemDaoImpl implements HospedagemDao{

    private FabricaConexoes fabrica;

    public HospedagemDaoImpl(FabricaConexoes fabrica){
        this.fabrica = fabrica;
    }

    @Override
    public Resultado<Hospedagem> criar(Hospedagem h) {
        String sql = "INSERT INTO acomodae_hospedagem(usuario_anfitriao, titulo, descricao, preco_noite, localizacao, capacidade_hospedes, data_criacao) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try(Connection con = fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            pstm.setInt(1, h.getAnfitriao().getId());
            pstm.setString(2, h.getTitulo());
            pstm.setString(3, h.getDescricao());
            pstm.setDouble(4, h.getPrecoNoite());
            pstm.setString(5, h.getLocalizacao());
            pstm.setInt(6, h.getCapacidadeHospede());
            pstm.setTimestamp(7, Timestamp.valueOf(h.getDataCriacao()));

            pstm.executeUpdate();

            ResultSet rs = pstm.getGeneratedKeys();
            if (rs.next()){
                h.setId(rs.getInt(1));
            }
            return Resultado.sucesso("Hospedagem cadastrado!", h);


        }catch(SQLException e){
            System.out.println(e.getMessage());
            return Resultado.erro(e.getMessage());
        }
    }

    @Override
    public Resultado<List<Hospedagem>> listar() {
        ArrayList<Hospedagem> lista = new ArrayList<>();

        try(Connection con=fabrica.getConnection()){
            String sql = "SELECT * FROM acomodae_hospedagem";

            PreparedStatement pstm = con.prepareStatement(sql);

            ResultSet rs = pstm.executeQuery();

            while(rs.next()){
                int id = rs.getInt("id_hospedagem");
                int idAnfitriao = rs.getInt("usuario_anfitriao");
                String titulo = rs.getString("titulo");
                String descricao = rs.getString("descricao");
                double precoNoite = rs.getDouble("preco_noite");
                String localizacao = rs.getString("localizacao");
                int capacidadeHospedes = rs.getInt("capacidade_hospedes");
                LocalDateTime dataCriacao = rs.getTimestamp("data_criacao").toLocalDateTime();

                Usuario anfitriao = new Usuario(idAnfitriao, null, null, null, null, TipoUsuario.Anfitriao, null);
                Hospedagem h = new Hospedagem(id, anfitriao, titulo, descricao, precoNoite, localizacao, capacidadeHospedes, dataCriacao);

                lista.add(h);

            }
            return Resultado.sucesso("Lista carregada com sucesso!", lista);

        }
        catch(SQLException e){
            System.out.println(e.getMessage());
            return Resultado.erro(e.getMessage());
        }
    }

    @Override
    public Resultado<Hospedagem> buscarId(int id) {
        String sql = "SELECT * FROM acomodae_hospedagem WHERE id_hospedagem=?";

        try(Connection con = fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sql);
            pstm.setInt(1, id);


            ResultSet rs = pstm.executeQuery();

            if(rs.next()){
                int idAnfitriao = rs.getInt("usuario_anfitriao");
                String titulo = rs.getString("titulo");
                String descricao = rs.getString("descricao");
                double precoNoite = rs.getDouble("preco_noite");
                String localizacao = rs.getString("localizacao");
                int capacidadeHospedes = rs.getInt("capacidade_hospedes");
                LocalDateTime dataCadastro = rs.getTimestamp("data_criacao").toLocalDateTime();

                Usuario anfitriao = new Usuario(idAnfitriao, null, null, null, null, TipoUsuario.Anfitriao, null );
                Hospedagem h = new Hospedagem(id, anfitriao, titulo, descricao, precoNoite, localizacao, capacidadeHospedes, dataCadastro);

                return Resultado.sucesso("Hospedagem: \n", h);
            }
            return Resultado.erro("Não foi possível acessar a hospedagem");
        }
        catch(SQLException e){
            System.out.println(e.getMessage());
            return Resultado.erro(e.getMessage());
        }
    }

    @Override
    public Resultado<Hospedagem> atualizar(Hospedagem h) {
        String sql = "UPDATE acomodae_hospedagem SET titulo=?, descricao=?, preco_noite=?, localizacao=?, capacidade_hospedes=? WHERE id_hospedagem=?";

        try(Connection con = fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sql);

            pstm.setString(1, h.getTitulo());
            pstm.setString(2, h.getDescricao());
            pstm.setDouble(3, h.getPrecoNoite());
            pstm.setString(4, h.getLocalizacao());
            pstm.setInt(5, h.getCapacidadeHospede());
            pstm.setInt(6, h.getId());

            int res = pstm.executeUpdate();

            if(res == 1){
                return Resultado.sucesso("Hospedagem atualizada", h);
            }
            return Resultado.erro("Erro ao atualizar");
        }
        catch(SQLException e){
            System.out.println(e.getMessage());
            return Resultado.erro(e.getMessage());
        }
    }

    @Override
    public Resultado<Hospedagem> remover(int id) {
        String sql ="DELETE FROM acomodae_hospedagem Where id_hospedagem=?";

        try(Connection con = fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sql);

            pstm.setInt(1, id);

            int res = pstm.executeUpdate();

            if(res == 1){
                return Resultado.sucesso("Hospedagem removida", null);                                                 
            }
            return Resultado.erro("Não foi possível realizar a remoção");
        }
        catch(SQLException e){
            System.out.println(e.getMessage());
            return Resultado.erro(e.getMessage());
        }
    }
}
