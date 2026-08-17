
package dataAccess;

import database.DBConnection;
import model.PowerConsumption;
import util.TinhTienDien;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PowerConsumptionData {
    // Ghi nhan chi so dien moi
    public int insert(PowerConsumption pc){
        String sql = "insert into power_consumptions (household_id, moth_year, old_index, new_index) values (?, ?, ?, ?)";
        try{
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            int index = 0;
            ps.setString(++index, pc.getHouseholdId());
            ps.setString(++index, pc.getMonthYear());
            ps.setInt(++index, pc.getOldIndex());
            ps.setInt(++index, pc.getNewIndex());
            
            int affectedRows = ps.executeUpdate();
            
            if (affectedRows > 0){
                try(ResultSet rs = ps.getGeneratedKeys()) {
                    if(rs.next()){
                        return rs.getInt(1); // Tra ve id cua ban ghi vua tao
                    }
                }
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
        return -1;
    }
    
    //kiem tra ho gia dinh ghi so dien thang do chua
    public PowerConsumption getByHoseholdAndMonth(String householdId, String monthYear){
        String sql = "select * from power_consumption where household_id = ? and month_year = ?";
        try{
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, householdId);
            ps.setString(2, monthYear);
            
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return new PowerConsumption(
                        rs.getInt("id"),
                        rs.getString("household_id"),
                        rs.getString("month_year"),
                        rs.getInt("old_index"),
                        rs.getInt("new_index"),
                        rs.getInt("kwh_used"));
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return null; // chua ghi nhan
    }
    
    //tao hoa don
    public boolean recordAndCalculate(String householdId, int month, int year, int oldIndex, int newIndex){
        int kwh = newIndex - oldIndex;
        if (kwh < 0) return false; // Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ
        double totalAmount = TinhTienDien.calculateTotal(kwh);
        
        //Ghép tháng và năm thành dạng chuỗi "8/2026" khớp với cột month_year trong CSDL
        String monthYear = String.format("%02d/%d", month, year);
        
        String sqlConsumption = "insert into power_consumptions (household_id, month_year, old_index, new_index) values (?, ?, ?, ?)";
        String sqlBill = "insert into electricity_bills (consumption_id, total_amount, is_paid) values (?, ?, 0)";
        Connection con = null;
        try{
            con = DBConnection.getConnection();
            con.setAutoCommit(false); //dam bao luu 2 bang thanh cong

            // 1. Lưu chỉ số điện
            int consumptionId = -1;
            try(PreparedStatement ps = con.prepareStatement(sqlConsumption, Statement.RETURN_GENERATED_KEYS)){
                int index = 0;
                ps.setString(++index, householdId);
                ps.setString(++index, monthYear);
                ps.setInt(++index, oldIndex);
                ps.setInt(++index, newIndex);
                
                ps.executeUpdate();
                
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    consumptionId = rs.getInt(1);
                }
            }
            
            //tu dong tao hoa don tien dien
            if (consumptionId != -1) {
                try (PreparedStatement ps = con.prepareStatement(sqlBill)) {
                    ps.setInt(1, consumptionId);
                    ps.setDouble(2, totalAmount);
                    ps.executeUpdate();
                }
            }else {
                System.err.println(" Loi: Khong lay duoc consumption_id vua tao!");
                con.rollback();
                return false;
            }
            
            con.commit(); //xac nhan luu vao csdl
            return true;
        } catch(SQLException e){
            System.err.println("Loi SQL khi tao hoa don tien dien:");
            e.printStackTrace(); // In dòng chữ đỏ báo lỗi chính xác
            if (con != null) {
                try { con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
        return false;
      
    }
    
    //Lấy chỉ số điện mới nhất đã lưu của hộ gia đình
    public int getLastIndex(String householdId){
        String sql = "SELECT new_index FROM power_consumptions WHERE household_id = ? ORDER BY year DESC, month DESC LIMIT 1";
        
        try{
            Connection conn = database.DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, householdId);
            try(ResultSet rs = ps.executeQuery()){
                if (rs.next()) {
                    return rs.getInt("new_index"); // Trả về chỉ số mới của tháng trước
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
        return 0; //Nếu là hộ mới chưa có dữ liệu điện -> Mặc định là 0
    }
}
