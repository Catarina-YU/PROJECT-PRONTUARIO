package database;

import java.io.FileInputStream;
import java.util.Properties;

public class DatabaseConfig {
	private final Properties props = new Properties();
	
	public DatabaseConfig() {
		try {
			props.load(new FileInputStream("config/dbconfig.txt"));
		} catch (Exception e) {
			throw new RuntimeException("Erro ao carregar configurações do banco: " + e.getMessage());
		}
	}
	
	public String getAddress() {
		return props.getProperty("DB_ADDRESS");
	}
	
	public String getPort() {
		return props.getProperty("DB_PORT");
	}
	
	public String getName() {
		return props.getProperty("DB_NAME");
	}
	
	public String getUser() {
		return props.getProperty("DB_USER");
	}
	
	public String getPassword() {
		return props.getProperty("DB_PASSWORD");
	}
}
