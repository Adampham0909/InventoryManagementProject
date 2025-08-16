package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHelper {
//Replace localhost and yourDBname to exactly information on your computer
			private static final String url = "jdbc:sqlserver://localhost:1433;databaseName=YourDBName;integratedSecurity=true;encrypt=false";
		
		public static Connection getConnection() throws SQLException {
			
			return DriverManager.getConnection(url);
		}
}