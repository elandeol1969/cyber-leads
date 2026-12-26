package com.devmedia.mostra_leads;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class CadastroLeadRepositoryTests {

  private static final String SQL =
      "INSERT INTO \"Leads\" (nome, email, telefone, assunto, mensagem, data_cadastro) "
      + "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";

  @Test
  void gravaDadosComParametrosEFechaRecursos() throws SQLException {
    ConexaoBanco banco = mock(ConexaoBanco.class);
    Connection connection = mock(Connection.class);
    PreparedStatement statement = mock(PreparedStatement.class);
    when(banco.conectar()).thenReturn(connection);
    when(connection.prepareStatement(SQL)).thenReturn(statement);
    when(statement.executeUpdate()).thenReturn(1);

    new LeadRepository(banco).cadastraLead("Ana", "ana@example.com", "21999999999", "Horário", "Olá!");

    verify(statement).setString(1, "Ana");
    verify(statement).setString(2, "ana@example.com");
    verify(statement).setString(3, "21999999999");
    verify(statement).setString(4, "Horário");
    verify(statement).setString(5, "Olá!");
    verify(statement).close();
    verify(connection).close();
  }

  @Test
  void naoConfirmaCadastroQuandoBancoFalha() throws SQLException {
    ConexaoBanco banco = mock(ConexaoBanco.class);
    Connection connection = mock(Connection.class);
    PreparedStatement statement = mock(PreparedStatement.class);
    when(banco.conectar()).thenReturn(connection);
    when(connection.prepareStatement(SQL)).thenReturn(statement);
    when(statement.executeUpdate()).thenThrow(new SQLException("falha", "23505"));

    assertThrows(IllegalStateException.class,
        () -> new LeadRepository(banco).cadastraLead("Ana", "ana@example.com", "21999999999", "Horário", "Olá!"));
    verify(statement).close();
    verify(connection).close();
  }
}
