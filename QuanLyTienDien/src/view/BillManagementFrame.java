
package view;

import dataAccess.ElectricityBillData;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BillManagementFrame extends JFrame {
    
    private JTable tblBills;
    private DefaultTableModel tableModel;
    private JComboBox cbFilter;
    private JTextField txtSearch;
    private JButton btnPay, btnUnpay, btnRefresh, btnSearch;
    
    private ElectricityBillData billDAO = new ElectricityBillData();
    private List<Object[]> allBillsList = new ArrayList<>();
    
    public BillManagementFrame() {
        setTitle("QUẢN LÝ HÓA ĐƠN & THANH TOÁN TIỀN ĐIỆN");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Đóng cửa sổ này không làm tắt MainFrame

        initComponents();
        loadBillData();
    }
    
    private void initComponents(){
        setLayout(new BorderLayout(10, 10));
        
        // 1. Tiêu đề
        JLabel lblTitle = new JLabel("DANH SÁCH HÓA ĐƠN & TRẠNG THÁI THANH TOÁN", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0, 102, 204));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(lblTitle, BorderLayout.NORTH);
        
        // 2. Thanh lọc và Tìm kiếm (NORTH của Center)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBorder(BorderFactory.createTitledBorder("Bộ lọc danh sách"));

        topPanel.add(new JLabel("Trạng thái:"));
        cbFilter = new JComboBox<>(new String[]{"Tất cả", "Chưa thanh toán", "Đã thanh toán"});
        topPanel.add(cbFilter);

        topPanel.add(new JLabel("Mã hộ / Tên chủ hộ:"));
        txtSearch = new JTextField(15);
        topPanel.add(txtSearch);

        btnSearch = new JButton("Tìm kiếm");
        btnRefresh = new JButton("Làm mới");
        topPanel.add(btnSearch);
        topPanel.add(btnRefresh);
        
        // 3. Bảng JTable danh sách Hóa đơn
        String[] columns = {"Mã Hóa Đơn", "Mã Hộ", "Chủ Hộ", "Tháng/Năm", "Số kWh", "Tổng Tiền", "Trạng Thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho sửa trực tiếp trên ô
            }
        };
        
        tblBills = new JTable(tableModel);
        tblBills.setRowHeight(25);
        
        // Căn giữa văn bản cho cột Trạng Thái và Mã Hóa Đơn
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblBills.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblBills.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        
        JScrollPane scrollPane = new JScrollPane(tblBills);
        
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // 4. Thanh nút chức năng Thu tiền (SOUTH)
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));

        btnPay = new JButton("Xác nhận ĐÃ THU TIỀN");
        btnPay.setBackground(new Color(40, 167, 69)); // Màu xanh lá
        btnPay.setForeground(Color.black);
        btnPay.setFont(new Font("Arial", Font.BOLD, 12));
        
        btnUnpay = new JButton("Chuyển về CHƯA THANH TOÁN");
        btnUnpay.setBackground(new Color(220, 53, 69)); // Màu đỏ
        btnUnpay.setForeground(Color.black);
        
        bottomPanel.add(btnPay);
        bottomPanel.add(btnUnpay);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Gắn sự kiện
        initEvents();
    }
    
    // Đổ dữ liệu từ ElectricityBillDAO lên JTable
    private void loadBillData() {
        allBillsList = billDAO.getBillDetailList();
        applyFilterAndSearch();
    }
    
    private void applyFilterAndSearch(){
        tableModel.setRowCount(0);
        String selectedFilter = (String) cbFilter.getSelectedItem();
        String keyword = txtSearch.getText().trim().toLowerCase();
        
        for (Object[] row : allBillsList){
            String householdId = row[1].toString().toLowerCase();
            String ownerName = row[2].toString().toLowerCase();
            String status = row[6].toString();
            
            // Kiểm tra trạng thái
            boolean matchesStatus = selectedFilter.equals("Tất cả") || status.equalsIgnoreCase(selectedFilter);

            // Kiểm tra từ khóa tìm kiếm
            boolean matchesKeyword = keyword.isEmpty() || householdId.contains(keyword) || ownerName.contains(keyword);

            if (matchesStatus && matchesKeyword) {
                tableModel.addRow(row);
            }
        }
    }
    
    private void initEvents(){
        // Sự kiện đổi Lọc trạng thái
        cbFilter.addActionListener(e -> applyFilterAndSearch());
        
        // Sự kiện bấm Tìm kiếm
        btnSearch.addActionListener(e -> applyFilterAndSearch());
        
        // Sự kiện Làm mới
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cbFilter.setSelectedIndex(0);
            loadBillData();
        });
        
        // Sự kiện nút Xác nhận ĐÃ THU TIỀN
        btnPay.addActionListener(e -> updateStatus(true));
        
        // Sự kiện nút Chuyển về CHƯA THANH TOÁN
        btnUnpay.addActionListener(e -> updateStatus(false));
    }
    
    private void updateStatus(boolean isPaid){
        int selectedRow = tblBills.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng chọn một hóa đơn từ danh sách!", 
                "Cảnh báo", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int billId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        String ownerName = tableModel.getValueAt(selectedRow, 2).toString();
        String statusText = isPaid ? "ĐÃ THU TIỀN" : "CHƯA THANH TOÁN";
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận đổi trạng thái hóa đơn #" + billId + " của hộ [" + ownerName + "] thành: " + statusText + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (billDAO.updatePay(billId, isPaid)) {
                JOptionPane.showMessageDialog(this, "Cập nhật trạng thái hóa đơn thành công!");
                loadBillData(); // Nạp lại bảng dữ liệu mới nhất
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BillManagementFrame().setVisible(true));
    }
}
