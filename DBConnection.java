
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String url = "jdbc:mysql://localhost:3306/quanlytiendien?useUnicode=true&characterEncoding=UTF-8";
    private static final String user = "root";
    private static final String password = "";
    
    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            System.err.println("Lỗi: Không tìm thấy Driver JDBC MySQL!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Lỗi: Kết nối CSDL thất bại!");
            e.printStackTrace();
        }
        return con;
    }
    
    public static void closeConnection(Connection con){
        if(con != null){
            try{
                con.close();
            } catch(SQLException e){
                e.printStackTrace();
            }
        }
    }
}
