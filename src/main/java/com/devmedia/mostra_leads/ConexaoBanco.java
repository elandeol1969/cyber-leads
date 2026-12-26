package com.devmedia.mostra_leads;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConexaoBanco {

  private static final Logger logger = LoggerFactory.getLogger(ConexaoBanco.class);
  private final String databaseUrl;

  public ConexaoBanco() {
    this(System.getenv("DATABASE_URL"));
  }

  ConexaoBanco(String databaseUrl) {
    this.databaseUrl = databaseUrl;
  }

  public boolean testaConexao() {
    try (Connection connection = conectar()) {
      return true;
    } catch (SQLException e) {
      logger.error("Não foi possível conectar ao banco de dados. SQLState: {}", e.getSQLState());
      return false;
    } catch (IllegalStateException e) {
      logger.error(e.getMessage());
      return false;
    }
  }

  public Connection conectar() throws SQLException {
    if (databaseUrl == null || databaseUrl.isBlank()) {
      throw new IllegalStateException("A variável de ambiente DATABASE_URL não foi definida.");
    }

    return DriverManager.getConnection(databaseUrl);
  }
}
