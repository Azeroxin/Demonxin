package hospital;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class HospitalManagementUI extends JFrame {
    private HospitalManagementSystem system = new HospitalManagementSystem();
    private DefaultTableModel patientModel;
    private DefaultTableModel doctorModel;
    private DefaultTableModel appointmentModel;
    private DefaultTableModel billModel;

    public HospitalManagementUI() {
        setTitle("医院管理系统");
        setSize(960, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initComponents();
        refreshAllTables();
    }

    private void initComponents() {
        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("患者管理", createPatientPanel());
        tabbedPane.addTab("预约管理", createAppointmentPanel());
        tabbedPane.addTab("账单管理", createBillPanel());
        tabbedPane.addTab("医生列表", createDoctorPanel());

        setContentPane(tabbedPane);
    }

    private JPanel createPatientPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        JTextField nameField = new JTextField();
        JTextField ageField = new JTextField();
        JComboBox<String> genderCombo = new JComboBox<>(new String[] {"男", "女"});
        JTextField contactField = new JTextField();

        formPanel.add(new JLabel("姓名:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("年龄:"));
        formPanel.add(ageField);
        formPanel.add(new JLabel("性别:"));
        formPanel.add(genderCombo);
        formPanel.add(new JLabel("联系电话:"));
        formPanel.add(contactField);

        JButton registerButton = new JButton("挂号");
        JLabel infoLabel = new JLabel(" ");
        registerButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            int age;
            try {
                age = Integer.parseInt(ageField.getText().trim());
            } catch (NumberFormatException ex) {
                infoLabel.setText("请输入有效年龄。");
                return;
            }
            String gender = (String) genderCombo.getSelectedItem();
            String contact = contactField.getText().trim();
            if (name.isEmpty() || contact.isEmpty()) {
                infoLabel.setText("请填写完整信息。");
                return;
            }
            system.registerPatient(name, age, gender, contact);
            infoLabel.setText("挂号成功：" + name);
            nameField.setText("");
            ageField.setText("");
            contactField.setText("");
            refreshPatientTable();
        });

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(registerButton, BorderLayout.SOUTH);

        patientModel = new DefaultTableModel(new Object[] {"ID", "姓名", "年龄", "性别", "联系电话", "诊断"}, 0);
        JTable table = new JTable(patientModel);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(infoLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createAppointmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel appointmentForm = new JPanel(new GridLayout(0, 2, 10, 10));
        JTextField patientIdField = new JTextField();
        JTextField dateField = new JTextField();
        JTextField timeField = new JTextField();
        JComboBox<String> doctorCombo = new JComboBox<>();
        for (Doctor doctor : system.getDoctors()) {
            doctorCombo.addItem(doctor.getId() + " - " + doctor.getName());
        }
        appointmentForm.add(new JLabel("患者ID:"));
        appointmentForm.add(patientIdField);
        appointmentForm.add(new JLabel("医生:"));
        appointmentForm.add(doctorCombo);
        appointmentForm.add(new JLabel("日期(yyyy-MM-dd):"));
        appointmentForm.add(dateField);
        appointmentForm.add(new JLabel("时间(HH:mm):"));
        appointmentForm.add(timeField);

        JButton createButton = new JButton("创建预约");
        JLabel infoLabel = new JLabel(" ");
        createButton.addActionListener(e -> {
            int patientId;
            try {
                patientId = Integer.parseInt(patientIdField.getText().trim());
            } catch (NumberFormatException ex) {
                infoLabel.setText("请输入有效患者ID。");
                return;
            }
            String doctorValue = (String) doctorCombo.getSelectedItem();
            int doctorId = Integer.parseInt(doctorValue.split(" - ")[0]);
            String date = dateField.getText().trim();
            String time = timeField.getText().trim();
            if (date.isEmpty() || time.isEmpty()) {
                infoLabel.setText("请填写日期和时间。");
                return;
            }
            Appointment appointment = system.createAppointment(patientId, doctorId, date, time);
            if (appointment == null) {
                infoLabel.setText("创建失败：请检查患者ID或医生ID。");
                return;
            }
            infoLabel.setText("预约成功：" + appointment.getId());
            refreshAppointmentTable();
        });

        appointmentModel = new DefaultTableModel(new Object[] {"ID", "患者", "医生", "科室", "日期", "时间", "状态"}, 0);
        JTable table = new JTable(appointmentModel);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(appointmentForm, BorderLayout.NORTH);
        panel.add(createButton, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);
        panel.add(infoLabel, BorderLayout.PAGE_END);
        return panel;
    }

    private JPanel createBillPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel billForm = new JPanel(new GridLayout(0, 2, 10, 10));
        JTextField patientIdField = new JTextField();
        JTextField amountField = new JTextField();
        JButton createBillButton = new JButton("生成账单");
        JLabel infoLabel = new JLabel(" ");

        billForm.add(new JLabel("患者ID:"));
        billForm.add(patientIdField);
        billForm.add(new JLabel("金额:"));
        billForm.add(amountField);

        createBillButton.addActionListener(e -> {
            int patientId;
            double amount;
            try {
                patientId = Integer.parseInt(patientIdField.getText().trim());
                amount = Double.parseDouble(amountField.getText().trim());
            } catch (NumberFormatException ex) {
                infoLabel.setText("请输入有效患者ID和金额。");
                return;
            }
            Bill bill = system.createBill(patientId, amount);
            if (bill == null) {
                infoLabel.setText("生成账单失败：请检查患者ID。");
                return;
            }
            infoLabel.setText("账单创建成功：" + bill.getId());
            refreshBillTable();
        });

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.add(billForm, BorderLayout.CENTER);
        top.add(createBillButton, BorderLayout.SOUTH);

        billModel = new DefaultTableModel(new Object[] {"ID", "患者", "金额", "已支付"}, 0);
        JTable table = new JTable(billModel);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(infoLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createDoctorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        doctorModel = new DefaultTableModel(new Object[] {"ID", "姓名", "科室", "电话"}, 0);
        JTable table = new JTable(doctorModel);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void refreshAllTables() {
        refreshPatientTable();
        refreshDoctorTable();
        refreshAppointmentTable();
        refreshBillTable();
    }

    private void refreshPatientTable() {
        patientModel.setRowCount(0);
        for (Patient patient : system.getPatients()) {
            patientModel.addRow(new Object[] {
                    patient.getId(), patient.getName(), patient.getAge(), patient.getGender(), patient.getContact(), patient.getDiagnosis()
            });
        }
    }

    private void refreshDoctorTable() {
        doctorModel.setRowCount(0);
        for (Doctor doctor : system.getDoctors()) {
            doctorModel.addRow(new Object[] {doctor.getId(), doctor.getName(), doctor.getDepartment(), doctor.getPhone()});
        }
    }

    private void refreshAppointmentTable() {
        appointmentModel.setRowCount(0);
        for (Appointment appointment : system.getAppointments()) {
            appointmentModel.addRow(new Object[] {
                    appointment.getId(), appointment.getPatient().getName(), appointment.getDoctor().getName(), appointment.getDoctor().getDepartment(), appointment.getDate(), appointment.getTime(), appointment.getStatus()
            });
        }
    }

    private void refreshBillTable() {
        billModel.setRowCount(0);
        for (Bill bill : system.getBills()) {
            billModel.addRow(new Object[] {bill.getId(), bill.getPatient().getName(), bill.getAmount(), bill.isPaid() ? "是" : "否"});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HospitalManagementUI().setVisible(true));
    }
}
