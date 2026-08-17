
package dataAccess;

import database.DBConnection;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserData {
    public User login(String username, String password){
        User user = null;
        
        String sql = "select * from users where username = ? and password = ?";
        
        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            int index = 0;
            ps.setString(++index, username);
            ps.setString(++index, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setFullname(rs.getString("fullname"));
                user.setRole(rs.getString("role"));
                }
            }
        } catch (SQLException e){
            System.err.println("Loi truy van dang nhap");
            e.printStackTrace();
        }
        return user;
    }
}
