
package project_workers;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // بيانات الاتصال بقاعدة البيانات
    // XE هو الاسم الافتراضي لقاعدة بيانات أوراكل 10g Express
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String USER = "system";
   private static final String PASSWORD = "12345678";

    // دالة لفتح الاتصال
    public static Connection getConnection() {
        Connection con = null;
        try {
            // 1. استدعاء تعريف أوراكل (ضروري للنسخ القديمة)
            Class.forName("oracle.jdbc.driver.OracleDriver");

            // 2. محاولة فتح الاتصال
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ تم الاتصال بقاعدة البيانات بنجاح!");

        } catch (ClassNotFoundException e) {
            System.err.println("❌ خطأ: ملف ojdbc14.jar غير مضاف للمكتبة!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ خطأ في الاتصال بقاعدة البيانات (تأكد من اسم المستخدم والباسورد أو اسم الـ XE)");
            e.printStackTrace();
        }
        return con;
    }
    
    // دالة التجربة (Main) عشان نتأكد إن الكود شغال دلوقتي
    public static void main(String[] args) {
        getConnection();
    }
}