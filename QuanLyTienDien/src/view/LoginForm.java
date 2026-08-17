package view;

import dataAccess.UserData;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class LoginForm extends JFrame {
    
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnCancel;
    
    public LoginForm(){
        initComponents();
    }
    
    private void initComponents(){
        setTitle("Login - Quan ly tien dien");
        setSize(420, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // can giua man hinh
        setResizable(false);
        
        //panel chinh dung gridBagLayout
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8 ,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        //tieu de form
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0, 102, 204));
        
        JLabel lblUsername = new JLabel("Tên dăng nhập: ");
        txtUsername = new JTextField(15);
        
        JLabel lblPassword = new JLabel("Mật khẩu: ");
        txtPassword = new JPasswordField(15);
        
        btnLogin = new JButton("Đăng nhập");
        btnCancel = new JButton("Thoát");
        
        //mau sac nut dang nhap
        btnLogin.setBackground(new Color(0, 102, 204));
        btnLogin.setForeground(Color.BLACK);
        btnLogin.setFocusPainted(false);
        
        //dua cac thanh phan vao panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(lblUsername, gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(txtUsername, gbc);
        
        gbc.gridx = 0; gbc.gridy =2;
        panel.add(lblPassword, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(txtPassword, gbc);
        
        //panel phu chua 2 nut bam
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnCancel);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        add(panel);
        
        //dang ky su kien nut dang nhap va nut thoat
        btnLogin.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                handleLogin();
            }
        });
        
        btnCancel.addActionListener(e -> System.exit(0));
        
        //nhan phim enter ban phim de kich hoat dang nhap
        getRootPane().setDefaultButton(btnLogin);
        
    }
    
    //logic xu ly khi bam nut dang nhap
    private void handleLogin(){
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        
        //neu de trong
        if (username.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(this,
                        "Vui long nhap day du thong tin Ten dang nhap va mat khau!",
                        "Canh bao",
                        JOptionPane.WARNING_MESSAGE);
            return;
        }

    //kiem tra ten dang nhap va mat khau dung chua
        //goi userData kiem tra CSDL
        UserData userData = new UserData();
        User user = userData.login(username, password);
        
        //phan hoi ket qua
        if (user != null){
            JOptionPane.showMessageDialog(this,
                    "Dang nhap thanh cong!" + user.getFullname(),
                    "Thong bao",
                    JOptionPane.INFORMATION_MESSAGE);
            this.dispose(); // dong form dang nhap
            
            //sau nay se mo Main form tai day
            new MainFrame(user).setVisible(true); // mo MainFrame chính
        }
        else{
            JOptionPane.showMessageDialog(this,
                    "Ten dang nhap hoac mat khau khong chinh xac!",
                    "Loi dang nhap",
                    JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }
    
    public static void main(String[] args) {
        //thiet ke gia dien theo chuan he dieu hanh
        try{
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
        } catch(Exception ignored){}
        
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
            
        });
    }
       
}
