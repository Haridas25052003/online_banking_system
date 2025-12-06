package bankingApplication.banking_system;

import java.sql.Connection;
import java.sql.DriverManager;
public class DBConnection {

		
		final static String url = "jdbc:mysql://localhost:3306/banking_db?useSSL=false&serverTimezone=UTC";

		
		final static String user="root";
		final static String password="root123";
		
		//Connection con=null;
	    public static Connection getConnection() {
		
		try {
			
			Class.forName("com.mysql.cj.jdbc.Driver");
			return DriverManager.getConnection(url,user,password);
		}
		catch(Exception e) {
			e.printStackTrace();
			return null;
			
		}
	    }
		

	}


