package org.example.dao;

import org.example.Conexao;
import org.example.model.OrdemManutencao;
import org.example.model.Peca;
import org.example.model.Tecnico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PecaDAO {
    public boolean bucasrPecaPorNome(String nome) {
        String query = """
                SELECT nome
                FROM Peca
                WHERE nome = ?
                """;

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, nome);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void inserirPeca(Peca peca){
        String query = "INSERT INTO Peca(nome,estoque) VALUES(?,?)";

        try(Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(query)){

            stmt.setString(1, peca.getNome());
            stmt.setDouble(2, peca.getEstoque());
            stmt.executeUpdate();

            System.out.println("Peça cadastrada com sucesso!");

        }catch (SQLException e){
            e.printStackTrace();
        }
    }
    public List<Peca> listarPecas(){
        List<Peca> pecas = new ArrayList<>();
        String query = "SELECT id,nome,estoque FROM Peca";

        try(Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(query)){
            ResultSet rs = stmt.executeQuery();

            while(rs.next()){
                int id = rs.getInt("id");
                String nomePeca = rs.getString("nome");
                double estoquePeca = rs.getDouble("estoque");

                Peca peca = new Peca(id,nomePeca,estoquePeca);
                pecas.add(peca);
            }

        }catch (SQLException e){
            e.printStackTrace();
        }
        return pecas;
    }

    public double buscarEstoquePorId(int id){
        String query = "SELECT estoque FROM peca WHERE id = ?";
        double quantidade = 0;

        try(Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(query)){

                stmt.setInt(1, id);

                ResultSet rs = stmt.executeQuery();

                if(rs.next()){
                    quantidade = rs.getDouble("estoque");

                }

        }catch (SQLException e){
            e.printStackTrace();
        }
        return quantidade;
    }

    public void atualizarEstoque(double estoque, int id){
        String query = "UPDATE Peca set estoque WHERE id = ?";

        try(Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(query)){

            stmt.setDouble(1, estoque);
            stmt.setInt(2, id);
            stmt.executeUpdate();

            System.out.println("Estoque da Peça ID: " + id + "valor de estoque: " + estoque );

        }catch (SQLException e){
            e.printStackTrace();
        }

    }
}
