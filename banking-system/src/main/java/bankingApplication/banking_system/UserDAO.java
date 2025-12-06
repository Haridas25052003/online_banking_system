package bankingApplication.banking_system;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
public class UserDAO {
	
	//register method where dynamically user inserting values
	
	public static boolean registerUser(String name, String email, String password) {
	    try {
	        Connection con = DBConnection.getConnection();
	        String query = "INSERT INTO users(name, email, password, balance) VALUES (?, ?, ?, ?)";
	        PreparedStatement ps = con.prepareStatement(query);
	        ps.setString(1, name);
	        ps.setString(2, email);
	        ps.setString(3, password);
	        ps.setDouble(4, 0); // default balance
	        int rows = ps.executeUpdate();
	        return rows > 0;
	    } catch (Exception e) {
	        e.printStackTrace();
	        return false;
	    }
	}
	
	
	//for login 
	
	public static boolean loginUser(String email,String password) {
		try(Connection con=DBConnection.getConnection()){
			
			String sql="select * from users where email=? and password=?";
			
			PreparedStatement ps=con.prepareStatement(sql);
			
			ps.setString(1, email);
			ps.setString(2, password);
			
			ResultSet rs=ps.executeQuery();
			
			return rs.next();//true if user exists
			
		}
		
		catch(Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	
	//add deposit method
	public static boolean deposit(int userId,double amount) {
		try(Connection con=DBConnection.getConnection()){
			
			String update="update users set balance=balance + ? where id= ?";
			
			PreparedStatement ps=con.prepareStatement(update);
			
			ps.setDouble(1, amount);
			ps.setInt(2, userId);
			
			int rows=ps.executeUpdate();
			
			if (rows > 0) {
	            String log = "INSERT INTO transactions(user_id, type, amount) VALUES (?, 'DEPOSIT', ?)";
	            PreparedStatement ps2 = con.prepareStatement(log);
	            ps2.setInt(1, userId);
	            ps2.setDouble(2, amount);
	            ps2.executeUpdate();
	            return true;
	        }
			
			return false;
			
			
			
		}
		catch(Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	
	//for withdraw method 
	
	public static boolean withdraw(int userId,double amount) {
		try(Connection con=DBConnection.getConnection()){
			
			String check = "SELECT balance FROM users WHERE id = ?";
	        PreparedStatement ps1 = con.prepareStatement(check);
	        ps1.setInt(1, userId);
	        ResultSet rs = ps1.executeQuery();

	        if (!rs.next()) return false;

	        double balance = rs.getDouble("balance");

	        if (balance < amount) return false;

	        String update = "UPDATE users SET balance = balance - ? WHERE id = ?";
	        PreparedStatement ps2 = con.prepareStatement(update);
	        ps2.setDouble(1, amount);
	        ps2.setInt(2, userId);

	        int rows = ps2.executeUpdate();

	        if (rows > 0) {
	            String log = "INSERT INTO transactions(user_id, type, amount) VALUES (?, 'WITHDRAW', ?)";
	            PreparedStatement ps3 = con.prepareStatement(log);
	            ps3.setInt(1, userId);
	            ps3.setDouble(2, amount);
	            ps3.executeUpdate();
	            return true;
	        }

	        return false;

			
		}
		catch(Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	
	//transaction method
	public static List<HashMap<String, Object>> getTransactions(int userId) {
	    List<HashMap<String, Object>> list = new ArrayList<>();

	    try (Connection con = DBConnection.getConnection()) {

	        String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY time DESC";
	        PreparedStatement ps = con.prepareStatement(sql);
	        ps.setInt(1, userId);

	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {
	            HashMap<String, Object> row = new HashMap<>();
	            row.put("type", rs.getString("type"));
	            row.put("amount", rs.getDouble("amount"));
	            row.put("time", rs.getTimestamp("time"));
	            list.add(row);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return list;
	}
	
	//for the admin
	
	public static List<User> getAllUsers() {

	    List<User> users = new ArrayList<>();

	    try (Connection con = DBConnection.getConnection()) {

	        String sql = "SELECT id, name, email FROM users";
	        PreparedStatement ps = con.prepareStatement(sql);
	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {
	            User u = new User();
	            u.setId(rs.getInt("id"));
	            u.setName(rs.getString("name"));
	            u.setEmail(rs.getString("email"));
	            users.add(u);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return users;
	}


}
