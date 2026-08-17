
package dataAccess;
import database.DBConnection;
import model.Household;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HouseholdData {
    // lay toan bo danh sach ho gia dinh
    public List<Household> getAll(){
        List<Household> list = new ArrayList<>();
        String sql = "select * from households";
        
        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
            
            while (rs.next()){
                Household h = new Household(
                            rs.getString("id"),
                            rs.getString("owner_name"),
                            rs.getString("phone"),
                            rs.getString("address"));
                list.add(h);
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
        return list;
    }
    
    // them ho gia dinh moi
    public boolean insert(Household h){
        String sql = "insert into households (id, owner_name, phone, address) values (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            int index = 0;
            ps.setString(++index, h.getId());
            ps.setString(++index, h.getOwnerName());
            ps.setString(++index, h.getPhone());
            ps.setString(++index, h.getAddress());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }
    
    // cap nhat thong tin ho gia dinh
    public boolean update(Household h){
        String sql = "update households set owner_name = ?, phone = ?, address = ? where id = ?";
        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            int index = 0;
            ps.setString(++index, h.getOwnerName().trim());
            ps.setString(++index, h.getPhone().trim());
            ps.setString(++index, h.getAddress().trim());
            ps.setString(++index, h.getId().trim());
            
            int rowsAffected = ps.executeUpdate();
            
            if (rowsAffected == 0) {
                System.err.println("Canh bao: Khong tim thay ma ho '" + h.getId() + "' trong CSDL đe sua!");
                return false;
            }
            
            return true; //sua thanh cong
        } catch (SQLException e){
            System.err.println("Lỗi sql khi sua ho gia dinh");
            e.printStackTrace();
        }
        return false;
    }
    
    // xoa ho gia dinh
    public boolean delete(String id){
        String sql = "delete from households where id = ?";
        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }
    
    // tim kiem theo ma ho gia dinh
    public List<Household> search(String keyword){
        List<Household> list = new ArrayList<>();
        
        //neu tu khoa rong , tra ve toan bo danh sach
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }  
        
        String sql = "select * from households WHERE LOWER(id) LIKE LOWER(?) OR LOWER(owner_name) LIKE LOWER(?)";
        
        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            
            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    list.add(new Household(
                        rs.getString("id"),
                        rs.getString("owner_name"),
                        rs.getString("phone"),
                        rs.getString("address")));
                }
            }
        } catch(SQLException e){
            System.err.println("Loi tim kiem ho gia dinh");
            e.printStackTrace();
        }
        return list;
    }
   
}
