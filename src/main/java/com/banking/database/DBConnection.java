package com.banking.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
	
	static String url = "jdbc:mysql://localhost:3306/BankingManagement";
	static String username = "root";
	static String password = "Krishna12$";
	
	
	//calling the driverManger get connection
	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(url,username, password);
		
	}
	
	
	

}
