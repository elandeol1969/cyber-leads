package com.devmedia.mostra_leads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class LeadRepositoryTests {

  private static final String CONSULTA =
      "SELECT id, nome, email, telefone, data_cadastro FROM \"Leads\" WHERE 1=1";

  @Test
  void rejeitaVariavelAusenteOuVazia() {
    assertThrows(IllegalStateException.class, () -> new ConexaoBanco(null).conectar());
    assertThrows(IllegalStateException.class, () -> new ConexaoBanco("  ").conectar());
    assertFalse(new ConexaoBanco(null).testaConexao());
  }

  @Test
  void retornaLeadsEFechaRecursos() throws SQLException {
    ConexaoBanco banco = mock(ConexaoBanco.class);
    Connection connection = mock(Connection.class);
    PreparedStatement statement = mock(PreparedStatement.class);
    ResultSet resultado = mock(ResultSet.class);
    when(banco.conectar()).thenReturn(connection);
    when(connection.prepareStatement(CONSULTA)).thenReturn(statement);
    when(statement.executeQuery()).thenReturn(resultado);
    when(resultado.next()).thenReturn(true, false);
    when(resultado.getString("nome")).thenReturn("Ana");
    when(resultado.getString("email")).thenReturn("ana@example.com");
    when(resultado.getString("telefone")).thenReturn("123");
    when(resultado.getTimestamp("data_cadastro")).thenReturn(Timestamp.valueOf("2026-12-15 10:15:00"));

    ArrayList<Lead> leads = new LeadRepository(banco).listaLeads();

    assertEquals(1, leads.size());
    assertEquals("Ana", leads.get(0).nome);
    assertEquals("ana@example.com", leads.get(0).email);
    assertEquals("123", leads.get(0).telefone);
    verify(resultado).close();
    verify(statement).close();
    verify(connection).close();
  }

  @Test
  void naoConfundeErroDeConsultaComListaVazia() throws SQLException {
    ConexaoBanco banco = mock(ConexaoBanco.class);
    Connection connection = mock(Connection.class);
    PreparedStatement statement = mock(PreparedStatement.class);
    when(banco.conectar()).thenReturn(connection);
    when(connection.prepareStatement(CONSULTA)).thenReturn(statement);
    when(statement.executeQuery())
        .thenThrow(new SQLException("detalhe privado", "42P01"));

    IllegalStateException erro = assertThrows(
        IllegalStateException.class, () -> new LeadRepository(banco).listaLeads());

    assertTrue(erro.getMessage().contains("SQLState"));
    assertFalse(erro.getMessage().contains("detalhe privado"));
    verify(statement).close();
    verify(connection).close();
  }

  @Test
  void consultaDatasComLimitesInclusivosEParametros() throws SQLException {
    ConexaoBanco banco = mock(ConexaoBanco.class);
    Connection connection = mock(Connection.class);
    PreparedStatement statement = mock(PreparedStatement.class);
    ResultSet resultado = mock(ResultSet.class);
    when(banco.conectar()).thenReturn(connection);
    when(connection.prepareStatement(CONSULTA + " AND data_cadastro >= ? AND data_cadastro < ?"))
        .thenReturn(statement);
    when(statement.executeQuery()).thenReturn(resultado);

    new LeadRepository(banco).listaLeads(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 15));

    verify(statement).setTimestamp(1, Timestamp.valueOf("2026-12-15 00:00:00"));
    verify(statement).setTimestamp(2, Timestamp.valueOf("2026-12-16 00:00:00"));
    verify(resultado).close();
    verify(statement).close();
    verify(connection).close();
  }

  @Test
  void consultaSomenteUmaData() throws SQLException {
    ConexaoBanco banco = mock(ConexaoBanco.class);
    Connection connection = mock(Connection.class);
    PreparedStatement inicio = mock(PreparedStatement.class);
    PreparedStatement fim = mock(PreparedStatement.class);
    when(banco.conectar()).thenReturn(connection);
    when(connection.prepareStatement(CONSULTA + " AND data_cadastro >= ?")).thenReturn(inicio);
    when(connection.prepareStatement(CONSULTA + " AND data_cadastro < ?")).thenReturn(fim);
    when(inicio.executeQuery()).thenReturn(mock(ResultSet.class));
    when(fim.executeQuery()).thenReturn(mock(ResultSet.class));
    LeadRepository repositorio = new LeadRepository(banco);

    repositorio.listaLeads(LocalDate.of(2026, 12, 15), null);
    repositorio.listaLeads(null, LocalDate.of(2026, 12, 15));

    verify(inicio).setTimestamp(1, Timestamp.valueOf("2026-12-15 00:00:00"));
    verify(fim).setTimestamp(1, Timestamp.valueOf("2026-12-16 00:00:00"));
  }
}
