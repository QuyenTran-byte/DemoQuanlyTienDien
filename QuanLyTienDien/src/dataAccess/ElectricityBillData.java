
package dataAccess;

import database.DBConnection;
import model.ElectricityBill;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ElectricityBillData {
    // tao hoa don tien dien
    public boolean insert(ElectricityBill bill){
        String sql = "insert into electricity_bills (consumption_id, total_amount, is_paid) values (?, ?, ?)";
        try{
            Connection con  = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            
            int index = 0;
            ps.setInt(++index,bill.getConsumptionId());
            ps.setDouble(++index, bill.getTotalAmount());
            ps.setBoolean(++index, bill.isIsPaid());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }
    
    // cap nhat trang thai thanh toan(da thanh toan/ chua thanh toan)
    public boolean updatePay(int billId, boolean isPaid){
        String sql = "update electricity_bills set is_paid = ? where id = ?";
        try{
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            
            ps.setBoolean(1, isPaid);
            ps.setInt(2, billId);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }
    
    // lay du lieu tong hop hien thi trong JTable
    public List<Object[]> getBillDetailList(){
        List<Object[]> list = new ArrayList<>();
        
        String sql = "SELECT b.id AS bill_id, h.id AS household_id, h.owner_name, " +
                    "c.month_year, c.old_index, c.new_index, c.kwh_used, " +
                    "b.total_amount, b.is_paid " +
                    "FROM electricity_bills b " +
                    "JOIN power_consumptions c ON b.consumption_id = c.id " +
                    "JOIN households h ON c.household_id = h.id " +
                    "ORDER BY b.id DESC";
        
        try{
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()){
                Object[] row = new Object[]{
                    rs.getInt("bill_id"),
                    rs.getString("household_id"),
                    rs.getString("owner_name"),
                    rs.getString("month_year"),
                    rs.getInt("kwh_used"),
                    String.format("%,.0f VND", rs.getDouble("total_amount")),
                    rs.getBoolean("is_paid") ? "Đã thanh toán" : "Chưa thanh toán"
                };
                list.add(row);
            }
        } catch (SQLException e){
            System.err.println("Loi truy van danh sach hoa don");
            e.printStackTrace();
        }
        return list;
    }
    
}
