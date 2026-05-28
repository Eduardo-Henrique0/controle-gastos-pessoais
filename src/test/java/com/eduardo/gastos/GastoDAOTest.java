package com.eduardo.gastos;

import com.eduardo.gastos.dao.GastoDAO;
import com.eduardo.gastos.model.Gasto;
import com.eduardo.gastos.util.DatabaseConnection;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários do GastoDAO.
 * Autor: Eduardo Henrique Dos Santos
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GastoDAOTest {

    private static GastoDAO dao;

    @BeforeAll
    static void setup() throws SQLException {
        // Usa banco em memória para testes
        System.setProperty("DB_URL", "jdbc:sqlite::memory:");
        dao = new GastoDAO();
        // Criar tabela manualmente no banco de teste
        Connection conn = DatabaseConnection.getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS gastos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        descricao TEXT NOT NULL,
                        valor REAL NOT NULL,
                        categoria TEXT NOT NULL,
                        data TEXT NOT NULL
                    )
                    """);
        }
    }

    @AfterAll
    static void teardown() {
        DatabaseConnection.fechar();
    }

    @Test
    @Order(1)
    void deveSalvarGasto() throws SQLException {
        Gasto g = new Gasto("Almoço", 25.50, "Alimentação", LocalDate.of(2026, 5, 1));
        dao.salvar(g);
        List<Gasto> lista = dao.listarTodos();
        assertFalse(lista.isEmpty());
        assertEquals("Almoço", lista.get(0).getDescricao());
    }

    @Test
    @Order(2)
    void deveListarTodos() throws SQLException {
        dao.salvar(new Gasto("Uber", 18.00, "Transporte", LocalDate.of(2026, 5, 2)));
        List<Gasto> lista = dao.listarTodos();
        assertTrue(lista.size() >= 2);
    }

    @Test
    @Order(3)
    void deveFiltrarPorCategoria() throws SQLException {
        List<Gasto> lista = dao.listarComFiltro("Alimentação", null, null);
        assertTrue(lista.stream().allMatch(g -> g.getCategoria().equals("Alimentação")));
    }

    @Test
    @Order(4)
    void deveFiltrarPorMesEAno() throws SQLException {
        List<Gasto> lista = dao.listarComFiltro(null, 5, 2026);
        assertFalse(lista.isEmpty());
        lista.forEach(g -> assertEquals(5, g.getData().getMonthValue()));
    }

    @Test
    @Order(5)
    void deveCalcularTotal() throws SQLException {
        double total = dao.calcularTotal(null, null, null);
        assertTrue(total > 0);
    }

    @Test
    @Order(6)
    void deveDeletarGasto() throws SQLException {
        List<Gasto> antes = dao.listarTodos();
        int id = antes.get(0).getId();
        dao.deletar(id);
        List<Gasto> depois = dao.listarTodos();
        assertEquals(antes.size() - 1, depois.size());
    }

    @Test
    @Order(7)
    void deveAtualizarGasto() throws SQLException {
        List<Gasto> lista = dao.listarTodos();
        assertFalse(lista.isEmpty());
        Gasto g = lista.get(0);
        g.setDescricao("Jantar atualizado");
        g.setValor(50.00);
        dao.atualizar(g);
        List<Gasto> atualizada = dao.listarTodos();
        Gasto atualizado = atualizada.stream().filter(x -> x.getId() == g.getId()).findFirst().orElseThrow();
        assertEquals("Jantar atualizado", atualizado.getDescricao());
        assertEquals(50.00, atualizado.getValor());
    }
}
