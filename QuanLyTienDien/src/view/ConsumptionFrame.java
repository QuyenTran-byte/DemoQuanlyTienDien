
package view;

import model.Household;
import dataAccess.HouseholdData;
import dataAccess.PowerConsumptionData;
import util.TinhTienDien;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

public class ConsumptionFrame extends JFrame {
    private JComboBox<String> cbHousehold;
    private JTextField txtMonth, txtYear, txtOldIndex, txtNewIndex;
    private JLabel lblKwhResult, lblMoneyResult;
    private JButton btnCalculate, btnSave;
    
    private HouseholdData householdData = new HouseholdData();
    private PowerConsumptionData consumptionData = new PowerConsumptionData();
    private DecimalFormat currencyFormat = new DecimalFormat("#,##0 VNĐ");
    
    public ConsumptionFrame(){
        setTitle("GHI CHỈ SỐ ĐIỆN & TÍNH HÓA ĐƠN");
        setSize(480, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Mã hộ gia đình
        gbc.gridx = 0; gbc.gridy = 0; add(new JLabel("Chọn hộ gia đình:"), gbc);
        cbHousehold = new JComboBox<>();
        loadHouseholdsToCombo();
        gbc.gridx = 1; add(cbHousehold, gbc);
        
        // Tháng / Năm
        gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("Tháng / Năm:"), gbc);
        JPanel pnlDate = new JPanel(new GridLayout(1, 2, 5, 0));
        txtMonth = new JTextField("8");
        txtYear = new JTextField("2026");
        pnlDate.add(txtMonth); pnlDate.add(txtYear);
        gbc.gridx = 1; add(pnlDate, gbc);
        
        // Chỉ số cũ
        gbc.gridx = 0; gbc.gridy = 2; add(new JLabel("Chỉ số điện cũ (kWh):"), gbc);
        txtOldIndex = new JTextField("0");
        txtOldIndex.setEditable(false); 
        txtOldIndex.setBackground(new Color(235, 235, 235));
        gbc.gridx = 1; add(txtOldIndex, gbc);
        
        // Chỉ số mới
        gbc.gridx = 0; gbc.gridy = 3; add(new JLabel("Chỉ số điện mới (kWh):"), gbc);
        txtNewIndex = new JTextField();
        gbc.gridx = 1; add(txtNewIndex, gbc);
        
        // Hiển thị kết quả
        gbc.gridx = 0; gbc.gridy = 4; add(new JLabel("Số kWh tiêu thụ:"), gbc);
        lblKwhResult = new JLabel("0 kWh");
        lblKwhResult.setFont(new Font("Arial", Font.BOLD, 13));
        gbc.gridx = 1; add(lblKwhResult, gbc);

        gbc.gridx = 0; gbc.gridy = 5; add(new JLabel("Tổng tiền (đã có VAT):"), gbc);
        lblMoneyResult = new JLabel("0 VNĐ");
        lblMoneyResult.setFont(new Font("Arial", Font.BOLD, 14));
        lblMoneyResult.setForeground(Color.RED);
        gbc.gridx = 1; add(lblMoneyResult, gbc);
        
        // Nút chức năng
        JPanel pnlButtons = new JPanel(new FlowLayout());
        btnCalculate = new JButton("Tính thử");
        btnSave = new JButton("Lưu & Tạo Hóa Đơn");
        pnlButtons.add(btnCalculate);
        pnlButtons.add(btnSave);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; add(pnlButtons, gbc);
        
        // Sự kiện tính thử
        btnCalculate.addActionListener(e -> calculatePreview());

        // Sự kiện lưu vào CSDL
        btnSave.addActionListener(e -> saveBill());
        
        // ĐÃ THÊM: Sự kiện khi đổi Hộ gia đình thì tự động lấy chỉ số điện cũ
        cbHousehold.addActionListener(e -> updateOldIndexFromDB());

        // Tự động load chỉ số cũ cho hộ gia đình đầu tiên ngay khi mở màn hình
        updateOldIndexFromDB();
    }

    public ConsumptionFrame(String selectedHouseholdId) {
        this(); // Gọi Constructor mặc định để dựng giao diện trước
        
        // Nếu có mã hộ truyền từ MainFrame -> Tự động chọn dòng tương ứng
        if(selectedHouseholdId != null){
            for(int i = 0; i < cbHousehold.getItemCount(); i++){
                String item = cbHousehold.getItemAt(i);
                if (item.startsWith(selectedHouseholdId + " -")){
                    cbHousehold.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    // ĐÃ THÊM: Hàm tự động truy vấn CSDL lấy chỉ số điện mới nhất làm chỉ số cũ
    private void updateOldIndexFromDB() {
        String selected = (String) cbHousehold.getSelectedItem();
        if (selected != null && selected.contains(" - ")) {
            String householdId = selected.split(" - ")[0].trim();
            int lastIndex = consumptionData.getLastIndex(householdId);
            txtOldIndex.setText(String.valueOf(lastIndex));
        }
    }
    
    private void loadHouseholdsToCombo(){
        List<Household> list = householdData.getAll();
        for (Household h : list) {
            cbHousehold.addItem(h.getId() + " - " + h.getOwnerName());
        }
    }
    
    private int calculatePreview(){
        try{
            int oldIdx = Integer.parseInt(txtOldIndex.getText().trim());
            int newIdx = Integer.parseInt(txtNewIndex.getText().trim());
            
            if (newIdx < oldIdx) {
                JOptionPane.showMessageDialog(this, "Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ!");
                return -1;
            }
            
            int kwh = newIdx - oldIdx;
            double total = TinhTienDien.calculateTotal(kwh);

            lblKwhResult.setText(kwh + " kWh");
            lblMoneyResult.setText(currencyFormat.format(total));
            return kwh;
        } catch(NumberFormatException e){
            JOptionPane.showMessageDialog(this, "Chỉ số điện phải là số nguyên hợp lệ");
            return -1;
        }
    }
    
    private void saveBill(){
        if (calculatePreview() < 0) return;

        String selected = (String) cbHousehold.getSelectedItem();
        if (selected == null) return;
        String householdId = selected.split(" - ")[0];
        
        int month = Integer.parseInt(txtMonth.getText().trim());
        int year = Integer.parseInt(txtYear.getText().trim());
        int oldIdx = Integer.parseInt(txtOldIndex.getText().trim());
        int newIdx = Integer.parseInt(txtNewIndex.getText().trim());
        
        if (consumptionData.recordAndCalculate(householdId, month, year, oldIdx, newIdx)) {
            JOptionPane.showMessageDialog(this, "Đã ghi nhận chỉ số điện và tạo hóa đơn thành công!");
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Lưu thất bại! Kiểm tra lại thông tin.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        new ConsumptionFrame().setVisible(true);
    }
}
