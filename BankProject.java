import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class BankProject extends JFrame {
	private CardLayout cardLayout;
	private JPanel mainPanel;
	private Connection conn;
	private int currentUserId = -1;

	public BankProject() {
		setTitle("Banking System");
		setSize(600, 400);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		// Setup DB
		setupDatabase();

		cardLayout = new CardLayout();
		mainPanel = new JPanel(cardLayout);

		mainPanel.add(signupPanel(), "Signup");
		mainPanel.add(loginPanel(), "Login");
		mainPanel.add(homePanel(), "Home");

		add(mainPanel);
		cardLayout.show(mainPanel, "Login");
	}

	private void setupDatabase() {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/himanshu", "root", "nani4");
			Statement stmt = conn.createStatement();
			stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTO_INCREMENT, name VARCHAR(100), accno VARCHAR(100) UNIQUE, password VARCHAR(100), balance DECIMAL(10, 2) DEFAULT 0)");
			stmt.close();
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
			System.exit(1);
		}
	}

	private JPanel signupPanel() {
		JPanel panel = new JPanel(null);
		JLabel nameLabel=new JLabel("Name");
		nameLabel.setBounds( 120,50,100,20);
		JTextField nameField = new JTextField();
		nameField.setBounds( 220,50,250,30);
		JLabel accNoLabel=new JLabel("Account No.");
		accNoLabel.setBounds( 120,100,100,20);
		JTextField accNoField = new JTextField();
		accNoField.setBounds( 220,100,250,30);
		JLabel passLabel=new JLabel("Set Password");
		passLabel.setBounds( 120,150,100,20);
		JPasswordField passField = new JPasswordField();
		passField.setBounds( 220,150,250,30);
		JButton signupBtn = new JButton("Sign Up");
		signupBtn.setBounds( 200,230,200,30);
		JButton toLoginBtn = new JButton("Go to Login");
		toLoginBtn.setBounds( 480,320,100,20);

		panel.add(nameLabel); panel.add(nameField);
		panel.add(accNoLabel); panel.add(accNoField);
		panel.add(passLabel); panel.add(passField);
		panel.add(signupBtn); panel.add(toLoginBtn);

		signupBtn.addActionListener(e -> {
			String name = nameField.getText();
			String accno = accNoField.getText();
			String pass = new String(passField.getPassword());
			if (name.isEmpty() || accno.isEmpty() || pass.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Fill all fields.");
				return;
			}
			try {
				PreparedStatement ps = conn.prepareStatement("INSERT INTO users (name, accno, password) VALUES (?, ?, ?)");
				ps.setString(1, name);
				ps.setString(2, accno);
				ps.setString(3, pass);
				ps.executeUpdate();
				ps.close();
				JOptionPane.showMessageDialog(this, "Signup successful! Please login.");
				cardLayout.show(mainPanel, "Login");
			} catch (SQLException ex) {
				JOptionPane.showMessageDialog(this, "Account number already exists.");
			}
		});

		toLoginBtn.addActionListener(e -> cardLayout.show(mainPanel, "Login"));
		return panel;
	}

	private JPanel loginPanel() {
		JPanel panel = new JPanel(null);
		JLabel accNoLabel = new JLabel("Account No:");
		accNoLabel.setBounds(100, 70, 100, 30);
		JTextField accNoField = new JTextField();
		accNoField.setBounds(200, 70, 250, 30);
		JLabel passLabel = new JLabel("Password:");
		passLabel.setBounds(100, 120, 100, 30);
		JPasswordField passField = new JPasswordField();
		passField.setBounds(200, 120, 250, 30);
		JButton loginBtn = new JButton("Login");
		loginBtn.setBounds(180, 200, 200, 30);
		JButton toSignupBtn = new JButton("Go to Signup");
		toSignupBtn.setBounds(450, 320, 120, 25);

		panel.add(accNoLabel); panel.add(accNoField);
		panel.add(passLabel); panel.add(passField);
		panel.add(loginBtn); panel.add(toSignupBtn);
		

		loginBtn.addActionListener(e -> {
			String accno = accNoField.getText();
			String pass = new String(passField.getPassword());
			try {
				PreparedStatement ps = conn.prepareStatement("SELECT id FROM users WHERE accno=? AND password=?");
				ps.setString(1, accno);
				ps.setString(2, pass);
				ResultSet rs = ps.executeQuery();
				if (rs.next()) {
					currentUserId = rs.getInt("id");
					cardLayout.show(mainPanel, "Home");
				} else {
					JOptionPane.showMessageDialog(this, "Invalid credentials.");
				}
				rs.close(); ps.close();
			} catch (SQLException ex) {
				JOptionPane.showMessageDialog(this, "Login error.");
			}
		});

		toSignupBtn.addActionListener(e -> cardLayout.show(mainPanel, "Signup"));
		return panel;
	}

	private JPanel homePanel() {
		JPanel panel = new JPanel(null);
		panel.setBackground(Color.LIGHT_GRAY);
		// panel.setBorder(BorderFactory.createTitledBorder("Welcome to Your Account"));
		JButton logoutBtn = new JButton("Logout");
		logoutBtn.setBounds(500, 10, 80,20);
		// logoutBtn.setBackground(Color.RED);
		JLabel nameLabel = new JLabel("Name:");
		nameLabel.setBounds(150, 50, 100, 20);
		JLabel name = new JLabel();
		name.setBounds(250, 50, 200, 20);

		JLabel accNoLabel = new JLabel("Account No:");
		accNoLabel.setBounds(150, 80, 100, 20);
		JLabel accNo = new JLabel();
		accNo.setBounds(250, 80, 200, 20);

		JLabel balanceLabel = new JLabel("Balance:");
		balanceLabel.setBounds(150, 140, 100, 20);
		balanceLabel.setFont(new Font("Arial", Font.BOLD, 14));
		JLabel balance = new JLabel();
		balance.setBounds(250, 140, 200, 20);
		balance.setFont(new Font("Arial", Font.BOLD, 20));

		JLabel amountLabel = new JLabel("Amount:");
		amountLabel.setBounds(250, 200, 100, 20);
		JTextField amountField = new JTextField();
		amountField.setBounds(200, 220, 150, 30);

		JButton depositBtn = new JButton("Deposit");
		depositBtn.setBounds(150, 270, 100, 30);
		JButton withdrawBtn = new JButton("Withdraw");
		withdrawBtn.setBounds(300, 270, 100, 30);

		panel.add(nameLabel); panel.add(name);
		panel.add(accNoLabel); panel.add(accNo);
		panel.add(balanceLabel); panel.add(balance);
		panel.add(amountLabel); panel.add(amountField);
		panel.add(depositBtn); panel.add(withdrawBtn);
		panel.add(logoutBtn);

		// Update user info when shown
		panel.addComponentListener(new ComponentAdapter() {
			public void componentShown(ComponentEvent e) {
				try {
					PreparedStatement ps = conn.prepareStatement("SELECT name, accno, balance FROM users WHERE id=?");
		 			ps.setInt(1, currentUserId);
					ResultSet rs = ps.executeQuery();
					if (rs.next()) {
						name.setText(rs.getString("name"));
						accNo.setText(rs.getString("accno"));
						balance.setText(String.valueOf(rs.getDouble("balance")));
					}
					rs.close(); ps.close();
				} catch (SQLException ex) {
					name.setText(""); accNo.setText(""); balance.setText("");
				}
			}
		});

		depositBtn.addActionListener(e -> {
			try {
				double amt = Double.parseDouble(amountField.getText());
				if (amt > 0) {
					PreparedStatement ps = conn.prepareStatement("UPDATE users SET balance = balance + ? WHERE id=?");
					ps.setDouble(1, amt);
					ps.setInt(2, currentUserId);
					ps.executeUpdate();
					ps.close();
					balance.setText(String.valueOf(Double.parseDouble(balance.getText()) + amt));
					JOptionPane.showMessageDialog(this, "Deposited: " + amt);
				} else {
					JOptionPane.showMessageDialog(this, "Enter a valid amount.");
				}
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Enter a valid amount.");
			}
		});

		withdrawBtn.addActionListener(e -> {
			try {
				double amt = Double.parseDouble(amountField.getText());
				double currentBalance = Double.parseDouble(balance.getText());
				if (amt > 0 && amt <= currentBalance) {
					PreparedStatement ps = conn.prepareStatement("UPDATE users SET balance = balance - ? WHERE id=?");
					ps.setDouble(1, amt);
					ps.setInt(2, currentUserId);
					ps.executeUpdate();
					ps.close();
					balance.setText(String.valueOf(currentBalance - amt));
					JOptionPane.showMessageDialog(this, "Withdrawn: " + amt);
				} else {
					JOptionPane.showMessageDialog(this, "Invalid or insufficient funds.");
				}
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, "Enter a valid amount.");
			}
		});

		logoutBtn.addActionListener(e -> {
			currentUserId = -1;
			cardLayout.show(mainPanel, "Login");
		});

		return panel;
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			new BankProject().setVisible(true);
		});
	}
}
