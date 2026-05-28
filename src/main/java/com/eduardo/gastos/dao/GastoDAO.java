package com.eduardo.gastos.dao;

import com.eduardo.gastos.model.Gasto;
import com.eduardo.gastos.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para operações de gastos no banco SQLite.
 * Autor: Eduardo Henrique Dos Santos
 */
public class GastoDAO {

    public void salvar(Gasto gasto) throws SQLException {
        String sql = "INSERT INTO gastos (descricao, valor, categoria, data) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, gasto.getDescricao());
            stmt.setDouble(2, gasto.getValor());
            stmt.setString(3, gasto.getCategoria());
            stmt.setString(4, gasto.getData().toString());
            stmt.executeUpdate();
        }
    }

    public void atualizar(Gasto gasto) throws SQLException {
        String sql = "UPDATE gastos SET descricao=?, valor=?, categoria=?, data=? WHERE id=?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, gasto.getDescricao());
            stmt.setDouble(2, gasto.getValor());
            stmt.setString(3, gasto.getCategoria());
            stmt.setString(4, gasto.getData().toString());
            stmt.setInt(5, gasto.getId());
            stmt.executeUpdate();
        }
    }

    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM gastos WHERE id=?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public List<Gasto> listarTodos() throws SQLException {
        return listarComFiltro(null, null, null);
    }

    public List<Gasto> listarComFiltro(String categoria, Integer mes, Integer ano) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM gastos WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (categoria != null && !categoria.isBlank() && !categoria.equals("Todas")) {
            sql.append(" AND categoria = ?");
            params.add(categoria);
        }
        if (mes != null && mes > 0) {
            sql.append(" AND strftime('%m', data) = ?");
            params.add(String.format("%02d", mes));
        }
        if (ano != null && ano > 0) {
            sql.append(" AND strftime('%Y', data) = ?");
            params.add(String.valueOf(ano));
        }

        sql.append(" ORDER BY data DESC");

        List<Gasto> gastos = new ArrayList<>();
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                gastos.add(new Gasto(
                        rs.getInt("id"),
                        rs.getString("descricao"),
                        rs.getDouble("valor"),
                        rs.getString("categoria"),
                        LocalDate.parse(rs.getString("data"))
                ));
            }
        }
        return gastos;
    }

    public double calcularTotal(String categoria, Integer mes, Integer ano) throws SQLException {
        return listarComFiltro(categoria, mes, ano)
                .stream()
                .mapToDouble(Gasto::getValor)
                .sum();
    }
}
