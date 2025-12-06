package bankingApplication.banking_system;

import io.javalin.Javalin;

import java.sql.Connection;
public class MainApp {
	
	public static void main(String[]args) {
		
		Javalin app = Javalin.create().start(9003);
		 // Add CORS headers for all routes
        app.before(ctx -> {
            ctx.header("Access-Control-Allow-Origin", "*"); // allow all origins
            ctx.header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            ctx.header("Access-Control-Allow-Headers", "Content-Type, Authorization");
        });
        
     // Handle preflight OPTIONS requests
        app.options("/*", ctx -> ctx.status(204));

		Connection con=DBConnection.getConnection();
		
		// for the register we used insert query
		app.post("/register", ctx -> {
		    User user = ctx.bodyAsClass(User.class); // read JSON
		    boolean result = UserDAO.registerUser(user.getName(), user.getEmail(), user.getPassword());
		    ctx.result(result ? "User registered successfully ✅" : "Registration failed ❌");
		});

		
		// for the login where checking that user already login
		
		app.post("/login",ctx->{
			
			String email=ctx.formParam("email");
			String password=ctx.formParam("password");
			
			boolean result=UserDAO.loginUser(email,password);
			
			if(result) {
				ctx.result("login successful");
			}
			else {
				ctx.result("invalid email or password");
			}
		});
		
		if(con!=null) {
			System.out.println("database connected successfully");
		}
		
		else {
			System.out.println("database connection failed !");
		}

		//for deposit api
		app.post("/deposit", ctx ->{
			
			int userId=Integer.parseInt(ctx.formParam("userId"));
			
			double amount=Double.parseDouble(ctx.formParam("amount"));
			
			boolean result=UserDAO.deposit(userId, amount);
			
			if(result) {
				ctx.result("deposit successfully ✅");
			}
			else {
				ctx.result("deposit failed ❌");
			}
		});
		
		//api for the withdraw money logic
		
		app.post("/withdraw", ctx->{
			int userId=Integer.parseInt(ctx.formParam("userId"));
			double amount=Double.parseDouble(ctx.formParam("amount"));
			
			boolean result=UserDAO.withdraw(userId, amount);
			
			if(result) {
				ctx.result("withdraw sucessful ✅");
			}
			else {
				ctx.result("insufficient balance / invalid user ❌");
			}
		});
		//for the history
		
		app.get("/history/{id}", ctx -> {

		    int userId = Integer.parseInt(ctx.pathParam("id"));

		    ctx.json(UserDAO.getTransactions(userId));
		});

		//for the admin
		app.get("/admin/users", ctx -> {
		    ctx.json(UserDAO.getAllUsers());
		});
		

		app.get("/health", ctx -> {
		    ctx.result("Backend is running ✅");
		});
	}

}
