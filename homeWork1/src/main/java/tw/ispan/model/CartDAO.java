package tw.ispan.model;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.query.Query;

public class CartDAO {
	
	private Session session;
	
	public CartDAO(Session session) {
		this.session = session;
	}
	

	public int updateOrCreateItem(String username, int productId, int addQuantity) {
	    
	    if (addQuantity <= 0) {
	        throw new IllegalArgumentException("新增數量必須是正整數。");
	    }

	    //取得Users
	    String userHql = "FROM Users u WHERE u.username = :user"; 
	    Users user = session.createQuery(userHql, Users.class)
	                        .setParameter("user", username)
	                        .uniqueResult();
	    
	    if (user == null) {
	        throw new IllegalArgumentException("找不到使用者名稱: " + username);
	    }
	    
	    //取得Product
	    String productHql = "FROM Product p WHERE p.id = :productId";
	    Product product = session.createQuery(productHql, Product.class)
	                             .setParameter("productId", productId)
	                             .uniqueResult();
	    
	    if (product == null) {
	        throw new IllegalArgumentException("找不到產品ID: " + productId);
	    }
	    
	    
	    //查詢購物車中是否有商品
	    String hqlCheck = "FROM Cart WHERE customer = :userObject AND product = :productObject"; 
	    
	    Cart existingItem = session.createQuery(hqlCheck, Cart.class)
	                               .setParameter("userObject", user) 
	                               .setParameter("productObject", product)
	                               .uniqueResult();
	    
	    //處理更新或新增
	    if (existingItem != null) {
	        int newCount = existingItem.getCountNum() + addQuantity; 
	        
	        existingItem.setCountNum(newCount);
	        session.merge(existingItem);
	        
	        return newCount; // 回傳新的總數量
	    } else {
	        Cart newItem = new Cart();
	        
	        newItem.setCustomer(user); 
	        newItem.setProduct(product);
	        newItem.setCountNum(addQuantity); 
	        
	        session.persist(newItem);
	        return addQuantity; 
	    }
	}
		
	public List<Cart> getCartItemsByUsername(String username) {
	    
	    // 透過username找到Users實體物件
	    String userHql = "FROM Users u WHERE u.username = :user"; 
	    Users user = session.createQuery(userHql, Users.class)
	                        .setParameter("user", username)
	                        .uniqueResult();
	    
	    if (user == null) {
	        // 如果使用者不存在，返回空清單
	        return new ArrayList<>(); 
	    }
	    
	    // 透過Users實體物件查詢Cart項目
	    String hql = "FROM Cart WHERE customer = :userObject"; 
	    
	    Query<Cart> query = session.createQuery(hql, Cart.class);
	    query.setParameter("userObject", user);
	    
	    return query.getResultList();
	}
	
	public boolean updateCartItemCount(int cartItemId, int newCount) {
	    
	    //確保數量大於零
	    if (newCount <= 0) {
	        //數量為0或更少，刪除項目
	        return deleteCartItem(cartItemId); 
	    }
	    
	    //透過ID載入Cart
	    Cart item = session.get(Cart.class, cartItemId);
	    
	    if (item != null) {
	        //更新數量並合併
	        item.setCountNum(newCount);
	        session.merge(item);
	        return true;
	    }
	    return false;
	}


	//刪除購物車項目(用於updateCartItemCount傳入數量<=0的情況)
	public boolean deleteCartItem(int cartItemId) {
	    Cart item = session.get(Cart.class, cartItemId);
	    if (item != null) {
	        session.remove(item);
	        return true;
	    }
	    return false;
	}
	
}
