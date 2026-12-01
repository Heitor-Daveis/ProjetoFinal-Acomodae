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
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario;
import br.edu.ifpr.pgua.eic.tads.models.entities.Usuario.TipoUsuario;

public class UsuarioDaoImpl implements UsuarioDao {

    private FabricaConexoes fabrica;

    public UsuarioDaoImpl(FabricaConexoes fabrica) {
        this.fabrica = fabrica;
    }

    @Override
    public Resultado<Usuario> criar(Usuario u) {
        String sqlUsuario = "INSERT INTO acomodae_usuario(nome, email, senha, tipo_usuario, data_cadastro) VALUES (?, ?, ?, ?, ?)";
        String sqlTelefone = "INSERT INTO acomodae_telefone (telefone, id_usuario) VALUES (?, ?)";

        try(Connection con=fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS);

            pstm.setString(1, u.getNome());
            pstm.setString(2, u.getEmail());
            pstm.setString(3, u.getSenha());
            pstm.setString(4, u.getTipoUsuario().name().toLowerCase());
            pstm.setTimestamp(5, Timestamp.valueOf(u.getDataCadastro()));

            pstm.executeUpdate();

            ResultSet rs = pstm.getGeneratedKeys();
            if (rs.next()) {
                u.setId(rs.getInt(1));
            }

            if(u.getTelefone() != null && !u.getTelefone().isBlank()){
                PreparedStatement pstmTel = con.prepareStatement(sqlTelefone);

                pstmTel.setString(1, u.getTelefone());
                pstmTel.setInt(2, u.getId());

                pstmTel.executeUpdate();
            }

            return Resultado.sucesso("Usuario cadastrado!", u);
            
        }catch(SQLException e){
            System.out.println(e.getMessage());
            return Resultado.erro(e.getMessage());
        }
       
    }

    @Override
    public Resultado<List<Usuario>> listar() {
        ArrayList<Usuario> lista = new ArrayList<>();

        try(Connection con=fabrica.getConnection()){
            String sql = "SELECT * FROM acomodae_usuario";

            PreparedStatement pstm = con.prepareStatement(sql);

            ResultSet rs = pstm.executeQuery();

            while(rs.next()){
                int id = rs.getInt("id_usuario");
                String nome = rs.getString("nome");
                String telefone = buscarTelefone(con, id);
                String email = rs.getString("email");
                String senha = rs.getString("senha");

                String tipoU = rs.getString("tipo_usuario");
                TipoUsuario tipoUsuario; 

                if(tipoU.equalsIgnoreCase("anfitriao")){
                    tipoUsuario = TipoUsuario.Anfitriao;
                }else tipoUsuario = TipoUsuario.Hospede;

                
                LocalDateTime dataCadastro = rs.getTimestamp("data_cadastro").toLocalDateTime();

                Usuario u = new Usuario(id, nome, telefone, email, senha, tipoUsuario, dataCadastro);

                lista.add(u);
            }
            return Resultado.sucesso("Lista carregada!", lista);

        }catch(SQLException e){
                System.out.println("Erro ao listar usuarios :( " + e.getMessage());
                return Resultado.erro(e.getMessage());

        }
        
    }

    @Override
    public Resultado<Usuario> buscarId(int id) {
        String sql = "SELECT * FROM acomodae_usuario WHERE id_usuario=?";

        try (Connection con = fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sql);
            pstm.setInt(1, id);

            ResultSet rs = pstm.executeQuery();

            if (rs.next()){
            
                String nome = rs.getString("nome");
                String telefone = buscarTelefone(con, id);
                String email = rs.getString("email");
                String senha = rs.getString("senha");

                String tipoU = rs.getString("tipo_usuario");
                TipoUsuario tipoUsuario = tipoU.equalsIgnoreCase("anfitriao")
                    ? TipoUsuario.Anfitriao
                    : TipoUsuario.Hospede;
                

                LocalDateTime dataCadastro = rs.getTimestamp("data_cadastro").toLocalDateTime();
   
                Usuario u = new Usuario(id, nome, telefone, email, senha, tipoUsuario, dataCadastro);
                return Resultado.sucesso("Usuario cencontrado!", u);
                
            }return Resultado.erro("Usuário não encontrado!");
            
        }catch(SQLException e){
                return Resultado.erro(e.getMessage());
            }

    }

    private String buscarTelefone(Connection con, int idUsuario) throws SQLException {

        String sqlTel = "Select telefone from acomodae_telefone WHERE id_usuario = ?";
        PreparedStatement pstmTel = con.prepareStatement(sqlTel);
        pstmTel.setInt(1, idUsuario);
        ResultSet rsTel = pstmTel.executeQuery();

        if (rsTel.next()) {
            return rsTel.getString("telefone");
        }

        return null;
    }

    @Override
    public Resultado<Usuario> atualizar(Usuario u) {
        String sql = "UPDATE acomodae_usuario SET nome=?, email=?, senha=?, tipo_usuario=? WHERE id_usuario=?";

        try (Connection con = fabrica.getConnection()){
            PreparedStatement pstm = con.prepareStatement(sql);

            pstm.setString(1, u.getNome());
            pstm.setString(2, u.getEmail());
            pstm.setString(3, u.getSenha());
            pstm.setString(4, u.getTipoUsuario().name().toLowerCase());
            pstm.setInt(5, u.getId());

            int res = pstm.executeUpdate();

            if (res ==1){
                return Resultado.sucesso("Usuário atualizado!", u);
            }return Resultado.erro("Usuário não encontrado!");

        }
        
        catch(SQLException e){
                return Resultado.erro(e.getMessage());
            }
        
    }

    @Override
    public Resultado<Usuario> remover(int id) {
        String sqlTel = "DELETE FROM acomodae_telefone WHERE id_usuario=?";
        String sqlUsuario = "DELETE FROM acomodae_usuario WHERE id_usuario=?";
       

        try (Connection con = fabrica.getConnection()){
            PreparedStatement pstmTel = con.prepareStatement(sqlTel);
            pstmTel.setInt(1, id);
            pstmTel.executeUpdate();

            PreparedStatement pstm = con.prepareStatement(sqlUsuario);
            pstm.setInt(1, id);
            int res = pstm.executeUpdate();

            if(res == 1){
                return Resultado.sucesso("Usuário removido!", null);
            }
            return Resultado.erro("Usuário não encontrado!");
        } catch(SQLException e){
                return Resultado.erro(e.getMessage());
            }
    }

    

    
}
