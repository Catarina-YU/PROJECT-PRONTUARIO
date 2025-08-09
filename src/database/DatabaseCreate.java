package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseCreate {
	public static void criar() throws Exception {
		DatabaseConfig config = new DatabaseConfig();
		String dbName = config.getName();
		
		String url = "jdbc:mysql://" + config.getAddress() + ":" + config.getPort() + "/";
		Connection conn = DriverManager.getConnection(url,config.getUser(), config.getPassword());
		Statement stmt = conn.createStatement();
		
		stmt.execute("CREATE DATABASE IF NOT EXISTS " + dbName);
		
		stmt.close();
		conn.close();
		
		url = "jdbc:mysql://" + config.getAddress() + ":" + config.getPort() + "/" + dbName;
		conn = DriverManager.getConnection(url, config.getUser(), config.getPassword());
		stmt = conn.createStatement();
		
		stmt.execute("CREATE TABLE IF NOT EXISTS pacientes (" +
		"id BIGINT AUTO_INCREMENT PRIMARY KEY," +
		"nome VARCHAR(255) NOT NULL," +
		"cpf VARCHAR(14) UNIQUE NOT NULL," + 
		"data_nascimento DATETIME NOT NULL)");
		
		stmt.execute("CREATE TABLE IF NOT EXISTS exames (" +
		"id BIGINT AUTO_INCREMENT PRIMARY KEY," +
		"descricao VARCHAR(255) NOT NULL," +
		"data_exame DATE NOT NULL," +
		"paciente_id BIGINT NOT NULL," +
		"FOREIGN KEY (paciente_id) REFERENCES pacientes(id) ON DELETE CASCADE)");
		
		stmt.close();
		conn.close();
	}
}
