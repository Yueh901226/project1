package tw.ispan.action;

import java.util.List;
import java.util.Scanner;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query; 

import tw.ispan.model.Cart;
import tw.ispan.model.CartDAO; 
import tw.ispan.model.Product;
import tw.ispan.util.HibernateUtil;
import tw.ispan.model.Users;
import tw.ispan.model.UsersDAO;

public class homeWork {

    // 清除畫面你好
    public static void clearConsole() {
        for (int i = 0; i < 50; ++i) System.out.println();
    }
    //登入畫面
    public static String loginScreen(Scanner scanner) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.getCurrentSession();
        
        try {
            session.beginTransaction();

            boolean loggedIn = false;
            while (!loggedIn) {
                clearConsole();
                
                System.out.println("==================================================");
                System.out.println("                  ⭐ 系統登入 ⭐                  ");
                System.out.println("==================================================");
    
                System.out.print("使用者名稱 (login) 或 輸入 [new]註冊/[exit]離開:\n");
                String account = scanner.nextLine().trim();
                
                if (account.equalsIgnoreCase("new")) {
                    System.out.print("請輸入新帳號: \n");
                    String newAccount = scanner.nextLine(); 
                    System.out.print("請輸入新密碼: \n");
                    String newPWD = scanner.nextLine(); 
                    
                    UsersDAO usersDAO = new UsersDAO(session);
                    
                    boolean userAccountRepeat = usersDAO.checkAccount(newAccount);
                    System.out.println(userAccountRepeat);
                    if(userAccountRepeat) {
                    	System.out.print("使用者名稱重複(按 Enter 繼續)");
                        scanner.nextLine();
                        continue; 
                    }
                    
                    usersDAO.insertUser(newAccount, newPWD);
                    
                    session.getTransaction().commit(); 
                    session = factory.getCurrentSession();
                    session.beginTransaction(); // 重新開啟交易給下一次操作

                    System.out.print("\n 🎉 帳號已成功註冊，請使用新帳號登入 (按 Enter 繼續)");
                    scanner.nextLine();
                    continue; 
                
                } else if (account.equalsIgnoreCase("exit")) {
                    // --- 退出登入介面 ---
                    System.out.println("應用程式已退出。");
                    session.getTransaction().rollback();
                    HibernateUtil.closeSessionFactory();
                    System.exit(0);
                    
                } else {
                	// --- 登入驗證邏輯 (使用 Bcrypt 驗證) ---
                    System.out.print("請輸入密碼: \n");
                    String PWD = scanner.nextLine();
                    
                    UsersDAO usersDAO = new UsersDAO(session);
                    
                    Users foundUser = usersDAO.checkUser(account, PWD);
                    
                    if (foundUser != null) {
                        System.out.printf("\n ✅ 歡迎，%s！登入成功 (按 Enter 進入主畫面)", account);
                        scanner.nextLine();
                        session.getTransaction().commit(); 
                        return account; // 成功回傳使用者名稱
                        
                    } else {
                        System.out.print("❌ 帳號或密碼錯誤，請重新登入 (按 Enter 繼續)。");
                        scanner.nextLine();
                    }
                }
            }
            return null; // 非預期跳出 while 迴圈
		} catch (Exception e) {
			if (session.getTransaction().isActive()) {
	            session.getTransaction().rollback();
	        }
			e.printStackTrace();
	        return null; // 發生錯誤時回傳 null
		}
    }
    //主選單畫面
    public static String mainMenu(Scanner scanner, String username) {
        clearConsole();
        
        String divider = "--------------------------------------------------";
        String choice = "";
        String displayUsername = (username != null && !username.isEmpty()) ? username : "訪客";
        
        // 使用新的 Session 來避免交易問題
        SessionFactory factory = HibernateUtil.getSessionFactory();
        
        while (!choice.equals("3")) {
            System.out.println("==================================================");
            System.out.println("                🏠 菜單一覽 🏠                  ");
            System.out.println("==================================================");
            System.out.println("  歡迎您，" + displayUsername + "！");
            System.out.println(divider);
            System.out.println("  1. 菜單");
            System.out.println("  2. 查看購物車");
            System.out.println("  3. 登出");
            System.out.println(divider);
            
            System.out.print("  請輸入您的選擇 (1-3): ");
            choice = scanner.nextLine().trim();
            
            clearConsole(); 
            
            // ⭐ 每次執行 case 1 或 2，都需要開啟新的 Session 和交易
            Session menuSession = factory.getCurrentSession();
            
            try {
                menuSession.beginTransaction(); 

                switch (choice) {
                    case "1":
                    	menuScreen(scanner, username, menuSession);
                        menuSession.getTransaction().commit();
                        continue; 
                    case "2":
                    	cartScreen(scanner, username, menuSession);
                        menuSession.getTransaction().commit();
                        continue; 
                    case "3":
                        System.out.println("🚪 您已登出系統。正在返回登入畫面...");
                        try {
                            Thread.sleep(1500); 
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        menuSession.getTransaction().rollback(); // 登出時，回滾本次可能未使用的交易
                        return null; // 登出時回傳 null
                    default:
                        System.out.println("無效的選擇，請輸入 1 到 3 之間的數字。");
                        menuSession.getTransaction().rollback(); // 無效選擇也回滾
                }
            } catch (Exception e) {
                if (menuSession.getTransaction().isActive()) {
                    menuSession.getTransaction().rollback();
                }
                e.printStackTrace();
                System.out.println("\n ❌ 系統執行時發生錯誤。");
            }

            System.out.println("\n(按 ENTER 鍵返回主選單...)");
            scanner.nextLine(); 
        }
        return null; 
    }
    //菜單畫面
    public static void menuScreen(Scanner scanner, String username, Session session) {
        String choice = "";
        
        // ⭐ 內部迴圈：只要使用者不輸入 'R'，就持續執行點餐
        while (!choice.toUpperCase().equals("R")) {
            
            clearConsole();
            
            // --- 顯示菜單 ---
            System.out.println("==================================================");
            System.out.println("                  📋 菜單瀏覽 📋                  ");
            System.out.println("==================================================");
            System.out.println("  [ 1] 茉莉綠茶	25元		[ 6] 奶茶		25元");
            System.out.println("  [ 2] 黃金烏龍	25元		[ 7] 烏龍奶茶		25元	");
            System.out.println("  [ 3] 波霸綠/紅	30元		[ 8] 珍珠奶茶		25元");
            System.out.println("  [ 4] 柚子紅茶	35元		[ 9] 阿華田		25元");
            System.out.println("  [ 5] 冰淇淋紅茶	35元		[10] 紅茶拿鐵		25元");
            System.out.println("  [11] 冰淇淋紅茶拿鐵 25元");
            
            System.out.print("\n請輸入欲加入購物車的產品ID 或 [R] 返回主選單: ");
            choice = scanner.nextLine().trim();
            
            if (choice.toUpperCase().equals("R")) {
                System.out.println("返回主選單...");
                break; 
            } 
            
            try {
            	
                int productId = Integer.parseInt(choice);
                String productHql = "FROM Product p WHERE p.id = :id";
                
                Query<Product> query = session.createQuery(productHql, Product.class);
                Product selectedProduct = query.setParameter("id", productId).uniqueResult();
                
                String productName;
                if (selectedProduct != null) {
                    productName = selectedProduct.getName(); 
                } else {
                    throw new IllegalArgumentException("找不到產品 ID [" + productId + "]。");
                }
                
                System.out.printf("  已選擇 [%s]。請輸入您想購買的數量: ", productName);
                String quantityInput = scanner.nextLine().trim();
                int quantity = Integer.parseInt(quantityInput);
                
                if (quantity <= 0) {
                    throw new IllegalArgumentException("數量必須是正整數。");
                }
                
                CartDAO cartDAO = new CartDAO(session); 
                int newCount = cartDAO.updateOrCreateItem(username, productId, quantity);
                
                System.out.printf("\n ✅ 已將商品 [%s] 加入購物車！目前數量: %d ", productName, newCount); 
                
            } catch (NumberFormatException e) {
                System.out.println("\n ❌ 請輸入有效的數字ID 或 'R'。");
            } catch (IllegalArgumentException e) {
                System.out.println("\n ❌ 錯誤：" + e.getMessage());
            } catch (Exception e) {
                throw new RuntimeException("處理購物車時發生嚴重錯誤。", e);
            }
            System.out.println("\n\n (按 ENTER 鍵繼續點餐...)");
            scanner.nextLine(); 
        }
    }
    //購物車畫面
    public static void cartScreen(Scanner scanner, String username, Session session) {
        String choice = "";
        while (!choice.toUpperCase().equals("R")) {
            clearConsole();
            
            CartDAO cartDAO = new CartDAO(session);
            List<Cart> cartItems = cartDAO.getCartItemsByUsername(username);

            System.out.println("==================================================");
            System.out.println("                 🛒 " + username + " 的購物車 🛒               ");
            System.out.println("==================================================");
            
            if (cartItems.isEmpty()) {
                System.out.println("  您的購物車是空的。");
                System.out.println("--------------------------------------------------");
            } else {
                System.out.printf("  %-4s %-20s %-8s %-8s %n", "編號", "商品名稱", "單價", "數量");
                System.out.println("--------------------------------------------------");
                int totalAmount = 0;
                for (Cart item : cartItems) {
                    String productName = item.getProduct().getName();
                    int price = item.getProduct().getPrice(); 
                    int quantity = item.getCountNum();
                    int subtotal = price * quantity;
                    
                    System.out.printf("  %-4d %-20s %-8d %-8d %n", 
                                      item.getId(), productName, price, quantity);
                    totalAmount += subtotal;
                }
                System.out.println("--------------------------------------------------");
                System.out.printf("  總金額: %d 元%n", totalAmount);
                System.out.println("==================================================");
            }
            
            System.out.print("\n  [M] 修改數量 | [R] 返回: ");
            choice = scanner.nextLine().trim();
            
            try {
                if (choice.toUpperCase().equals("R")) {
                    break; // 退出 while 迴圈，返回 mainMenu
                } else if (choice.toUpperCase().equals("M")) {
                    handleModifyCount(scanner, cartDAO); // 進入修改數量函式
                } else {
                    System.out.println("無效的選擇，請重新輸入。");
                }
            } catch (Exception e) {
                // 讓 mainMenu 處理回滾
                throw new RuntimeException("購物車操作失敗。", e);
            }

            if (!choice.toUpperCase().equals("R")) {
                System.out.println("\n(按 ENTER 鍵繼續...)");
                scanner.nextLine();
            }
        }
    }

    private static void handleModifyCount(Scanner scanner, CartDAO cartDAO) {
        try {
            System.out.print("  請輸入要修改的商品編號 (Cart ID): ");
            int cartItemId = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("  請輸入新的數量 (輸入 0 則刪除): ");
            int newCount = Integer.parseInt(scanner.nextLine().trim());

            boolean success = cartDAO.updateCartItemCount(cartItemId, newCount);
            
            if (success && newCount > 0) {
                System.out.printf("  ✅ 編號 [%d] 的數量已更新為 %d。", cartItemId, newCount);
            } else if (success && newCount <= 0) {
                System.out.printf("  ✅ 編號 [%d] 的商品已從購物車中移除。", cartItemId);
            } else {
                System.out.printf("  ❌ 錯誤：找不到編號 [%d] 的商品。", cartItemId);
            }
        } catch (NumberFormatException e) {
            System.out.println("  ❌ 輸入格式錯誤，請輸入有效的數字。");
        } catch (Exception e) {
            throw new RuntimeException("處理修改數量時發生錯誤。", e);
        }
    }

    // 主程式
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            
            String currentUser = null; //一開始沒有使用者
            
            while (true) { 
                if (currentUser == null) {
                    // 進入登入畫面，成功則回傳使用者名稱
                    currentUser = loginScreen(scanner); 
                    if (currentUser == null) {
                        continue; // 登入失敗或退出，回到迴圈開始
                    }
                }
                
                // 成功登入後，進入主菜單
                String menuResult = mainMenu(scanner, currentUser); 
                
                // 檢查 mainMenu 回傳值 (如果為 null，表示使用者登出)
                if (menuResult == null) {
                    currentUser = null; // 重設狀態，下次迴圈回到 loginScreen
                    clearConsole(); 
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            HibernateUtil.closeSessionFactory();
            System.out.println("應用程式已完全關閉。");
        }
    }
}