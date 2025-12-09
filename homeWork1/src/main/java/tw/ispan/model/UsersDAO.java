package tw.ispan.model;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Date;

import org.hibernate.Session;
import org.hibernate.query.Query;

public class UsersDAO {
	
	private Session session;
	
	public UsersDAO(Session session) {
		this.session = session;
	}
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	public Users insertUser(String username, String password) {
		
		String hashedPassword = passwordEncoder.encode(password);
		
		Users users = new Users();
		users.setUsername(username);
		users.setPassword(hashedPassword);
		users.setCreateAt(new Date());
		session.persist(users);
		return users;
	}
	

	public Users checkUser(String username,String rawPassword) {
		String hql = "FROM Users WHERE username = :user";
	    Users foundUser = session.createQuery(hql, Users.class)
	                             .setParameter("user", username)
	                             .uniqueResult();
	    
	    if (foundUser != null) {
	        // ⭐ 驗證：將使用者輸入的明文密碼與資料庫中的雜湊密碼進行比對
	        // Bcrypt 會自動從儲存的雜湊字串中提取鹽值並進行重新雜湊比對。
	        if (passwordEncoder.matches(rawPassword, foundUser.getPassword())) {
	            return foundUser; // 密碼正確
	        }
	    }
	    
	    return null; // 找不到使用者或密碼錯誤
	}
	
	public boolean checkAccount(String username) {
	    String hql = "FROM Users WHERE username = :user";
	    
	    Users foundUser = session.createQuery(hql, Users.class)
	                             .setParameter("user", username)
	                             .uniqueResult();
	    return foundUser != null;
	}
	
	public boolean checkAccount(String username, String password) {
		return session.find(Users.class, username) != null;
		
	}
}
