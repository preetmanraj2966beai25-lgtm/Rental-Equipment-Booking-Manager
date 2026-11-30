package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
	static String url = "jdbc:mysql://localhost:3306/rental_equipment_db";
    static String userName = "root";
    static String password = "";
    
    public static Connection dbconnect() throws SQLException{
    	return DriverManager.getConnection(
    			url, userName, password);
    }
}