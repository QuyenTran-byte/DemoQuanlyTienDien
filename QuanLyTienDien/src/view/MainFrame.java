
package view;

import dataAccess.HouseholdData;
import model.Household;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    
    private User currenUser;
    private HouseholdData householdData;
    
    // thanh phan giao dien
    private JTable tblHouseholds;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtOwnerName, txtPhone, txtAddress, txtSearch;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnRecordPower, btnManageBills;
    
    public MainFrame(User user){
        this.currenUser = user;
        this.householdData = new HouseholdData();
        initComponents();
        loadDataToTable(householdData.getAll());
    }
    
    private void initComponents(){
        setTitle("HỆ THỐNG QUẢN LÝ THU TỀN ĐIỆN" + (currenUser != null ? currenUser.getFullname():""));
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        //panel tieu de
        JLabel lblHeader = new JLabel("QUẢN LÝ DANH SÁCH HỘ GIA ĐÌNH", JLabel.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 20));
        lblHeader.setForeground(new Color(0, 102, 204));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        //bang nhap lieu
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thông tin hộ gia đình"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        //cot ma ho
        txtId = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Mã hộ: "), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        inputPanel.add(txtId, gbc);
        
        // cot ten chu ho
        txtOwnerName = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Tên chủ hộ: "), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        inputPanel.add(txtOwnerName, gbc);
        
        //cot so dien thoai
        txtPhone = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Số điện thoại: "), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        inputPanel.add(txtPhone, gbc);
        
        //cot dia chi
        txtAddress = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(new JLabel("Địa chỉ: "), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        inputPanel.add(txtAddress, gbc);
        
        //nut chuc nang
        btnAdd = new JButton("Thêm");
        btnUpdate = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        btnClear = new JButton("Làm mới");
        btnRecordPower = new JButton("Tính tiền điện");
        
        //nut tinh tien dien
        btnRecordPower = new JButton("Ghi chỉ số điện");
        btnRecordPower.setBackground(new Color(0, 153, 76)); // Màu xanh lá tạo điểm nhấn
        btnRecordPower.setForeground(Color.black);
        
        //quan ly hoa don
        btnManageBills = new JButton("Quản lý Hóa đơn");
        btnManageBills.setBackground(new Color(0, 102, 204));
        btnManageBills.setForeground(Color.black);
        
        JPanel btnPanel = new JPanel(new GridLayout(3,2,5,5));
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        btnPanel.add(btnRecordPower);
        btnPanel.add(btnManageBills);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        inputPanel.add(btnPanel, gbc);
        
        // (panel)bang du lieu + tim kiem
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createTitledBorder("Danh sách hộ dân"));
        
        //thanh tim kiem
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(20);
        btnSearch = new JButton("Tìm kiếm");
        searchPanel.add(new JLabel("Từ khóa: "));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        
        //bang JTable
        String[] columns = {"Mã hộ", "Tên chủ hộ", "Số điện thoại", "Địa chỉ"};
        tableModel = new DefaultTableModel(columns, 0){
            @Override
            public boolean isCellEditable(int row, int column){
                return false; //khong cho sua truc tiep tren o cua bang
            }
        };
        tblHouseholds = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tblHouseholds);
        
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // chia bo cuc 2 ben
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, inputPanel, tablePanel);
        splitPane.setDividerLocation(320);
        add(lblHeader, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        
        //gắn sựu kiện
        initEvents();
            
    }
    
    //đổ dữ liệu từ danh sách vào bang
    private void loadDataToTable(List<Household> list){
        tableModel.setRowCount(0);
        for (Household h : list){
            tableModel.addRow(new Object[]{h.getId(), h.getOwnerName(), h.getPhone(), h.getAddress()});
        }
    }
    //xu ly su kien cac nut bam
    private void initEvents(){
        //click vao dong du lieu trong Jtable se day du lie len o nhap
        tblHouseholds.getSelectionModel().addListSelectionListener(e->{
            if (!e.getValueIsAdjusting()){
               int selectedRow = tblHouseholds.getSelectedRow();
               if (selectedRow >= 0) {
                    Object idVal = tableModel.getValueAt(selectedRow, 0);
                    Object nameVal = tableModel.getValueAt(selectedRow, 1);
                    Object phoneVal = tableModel.getValueAt(selectedRow, 2);
                    Object addrVal = tableModel.getValueAt(selectedRow, 3);

                    // Kiểm tra null an toàn trước khi gọi toString()
                    txtId.setText(idVal != null ? idVal.toString() : "");
                    txtId.setEditable(false); // Khóa ô Mã hộ không cho sửa

                    txtOwnerName.setText(nameVal != null ? nameVal.toString() : "");
                    txtPhone.setText(phoneVal != null ? phoneVal.toString() : "");
                    txtAddress.setText(addrVal != null ? addrVal.toString() : "");
                }
            }
        });
        
        //nut them
        btnAdd.addActionListener(e -> {
            if(validateInput()){
                Household h = new Household(txtId.getText().trim(), txtOwnerName.getText().trim(),
                        txtPhone.getText().trim(), txtAddress.getText().trim());
                if (householdData.insert(h)){
                    JOptionPane.showMessageDialog(this, "Thêm hộ gia đình thành công");
                    clearForm();
                    loadDataToTable(householdData.getAll());
                }
                else {
                    JOptionPane.showMessageDialog(this, "Thêm thất bại! Mã hộ có thể đã tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        //nut sua
        btnUpdate.addActionListener(e -> {
            int selectedRow = tblHouseholds.getSelectedRow();
            //chon 1 dong trong đe sua
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Vui lòng chọn 1 hộ gia đình từ bảng danh sách bên phải trước khi bấm Sửa!", 
                    "Cảnh báo", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = tblHouseholds.convertRowIndexToModel(selectedRow);
    
            
            
            String id = tblHouseholds.getModel().getValueAt(modelRow, 0).toString();
            String ownerName = txtOwnerName.getText().trim();
            String phone = txtPhone.getText().trim();
            String address = txtAddress.getText().trim();
            
            if (ownerName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tên chủ hộ không được để trống!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            //tao doi tuong va thuc thi update
            Household h = new Household(id, ownerName, phone, address);
            
            if (householdData.update(h)) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                clearForm();
                loadDataToTable(householdData.getAll());
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        //nut xoa
        btnDelete.addActionListener(e -> {
            String id = txtId.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn hộ cần xóa!");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa hộ: " + id + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (householdData.delete(id)) {
                    JOptionPane.showMessageDialog(this, "Xóa thành công!");
                    clearForm();
                    loadDataToTable(householdData.getAll());
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }      
        });
        
        //nut lam moi
        btnClear.addActionListener(e -> clearForm());
        
        //nut tim kiem
        btnSearch.addActionListener(e -> {
            String keyword = txtSearch.getText().trim();
            List<Household> result = householdData.search(keyword);
            
            //đưa dữ liệu tìm được lên Jtable
            loadDataToTable(result);
            // Thông báo nếu không tìm thấy kết quả nào
            if (result.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Không tìm thấy hộ gia đình nào phù hợp với từ khóa: " + keyword, 
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        //nut ghi chi so
        btnRecordPower.addActionListener(e -> {
            int selectedRow = tblHouseholds.getSelectedRow();
            String selectedHouseholdId = null;
            
            // Nếu người dùng đang chọn 1 dòng trên JTable -> Lấy mã hộ đó
            if (selectedRow >= 0) {
                selectedHouseholdId = tableModel.getValueAt(selectedRow, 0).toString();
            }
            // Mở màn hình ConsumptionFrame (truyền mã hộ nếu có)
            new ConsumptionFrame().setVisible(true);            
        });
        
        //nut in hoa don
        btnManageBills.addActionListener(e -> {
            new BillManagementFrame().setVisible(true);
        });
    }

    private void clearForm() {
        txtId.setText("");
        txtId.setEditable(true);
        txtOwnerName.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        tblHouseholds.clearSelection();
        loadDataToTable(householdData.getAll());
    }

    private boolean validateInput() {
        if (txtId.getText().trim().isEmpty() || txtOwnerName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã hộ và Tên chủ hộ không được để trống!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame(null).setVisible(true));
    }
    
}
