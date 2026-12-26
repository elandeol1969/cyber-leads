package com.devmedia.mostra_leads;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LeadRepository {

  private static final Logger logger = LoggerFactory.getLogger(LeadRepository.class);
  private final ConexaoBanco conexaoBanco;

  public LeadRepository() {
    this(new ConexaoBanco());
  }

  LeadRepository(ConexaoBanco conexaoBanco) {
    this.conexaoBanco = conexaoBanco;
  }

  public void cadastraLead(String nome, String email, String telefone, String assunto, String mensagem) {
    String sql = "INSERT INTO \"Leads\" (nome, email, telefone, assunto, mensagem, data_cadastro) "
        + "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
    try (Connection connection = conexaoBanco.conectar();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, nome);
      statement.setString(2, email);
      statement.setString(3, telefone);
      statement.setString(4, assunto);
      statement.setString(5, mensagem);
      if (statement.executeUpdate() != 1) {
        throw new IllegalStateException("Não foi possível cadastrar o lead.");
      }
    } catch (SQLException e) {
      logger.error("Não foi possível cadastrar o lead. SQLState: {}", e.getSQLState());
      throw new IllegalStateException("Não foi possível cadastrar o lead. Verifique o SQLState no log.", e);
    }
  }

  public ArrayList<Lead> listaLeads() {
    return listaLeads(null, null);
  }

  public ArrayList<Lead> listaLeads(LocalDate dataInicio, LocalDate dataFim) {
    ArrayList<Lead> leads = new ArrayList<>();
    StringBuilder sql = new StringBuilder(
        "SELECT id, nome, email, telefone, data_cadastro FROM \"Leads\" WHERE 1=1");
    if (dataInicio != null) {
      sql.append(" AND data_cadastro >= ?");
    }
    if (dataFim != null) {
      sql.append(" AND data_cadastro < ?");
    }

    try (Connection connection = conexaoBanco.conectar();
         PreparedStatement statement = connection.prepareStatement(sql.toString())) {
      int indice = 1;
      if (dataInicio != null) {
        statement.setTimestamp(indice++, Timestamp.valueOf(dataInicio.atStartOfDay()));
      }
      if (dataFim != null) {
        statement.setTimestamp(indice, Timestamp.valueOf(dataFim.plusDays(1).atStartOfDay()));
      }
      try (ResultSet resultado = statement.executeQuery()) {
        while (resultado.next()) {
          Lead lead = new Lead();

          lead.id = resultado.getInt("id");
          lead.nome = resultado.getString("nome");
          lead.email = resultado.getString("email");
          lead.telefone = resultado.getString("telefone");
          lead.data_cadastro = resultado.getTimestamp("data_cadastro").toLocalDateTime();

          leads.add(lead);
        }
      }
    } catch (SQLException e) {
      logger.error("Não foi possível consultar os leads. SQLState: {}", e.getSQLState());
      throw new IllegalStateException("Não foi possível consultar os leads. Verifique o SQLState no log.");
    }

    return leads;
  }
}