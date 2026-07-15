package Test;

import java.util.*;

class Patient {
    private int id;
    private String name;
    private int age;
    private String gender;
    private String contact;
    private String diagnosis;

    public Patient(int id, String name, int age, String gender, String contact) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
        this.diagnosis = "暂无诊断";
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getContact() { return contact; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    @Override
    public String toString() {
        return "患者 [ID: " + id + ", 姓名: " + name + ", 年龄: " + age + ", 性别: " + gender + ", 联系: " + contact + ", 诊断: " + diagnosis + "]";
    }
}

class Doctor {
    private int id;
    private String name;
    private String department;
    private String phone;

    public Doctor(int id, String name, String department, String phone) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.phone = phone;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return "医生 [ID: " + id + ", 姓名: " + name + ", 科室: " + department + ", 电话: " + phone + "]";
    }
}

class Appointment {
    private int id;
    private Patient patient;
    private Doctor doctor;
    private String date;
    private String time;
    private String status;

    public Appointment(int id, Patient patient, Doctor doctor, String date, String time) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.status = "待就诊";
    }

    public int getId() { return id; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "预约 [ID: " + id + ", 患者: " + patient.getName() + ", 医生: " + doctor.getName() + ", 科室: " + doctor.getDepartment() + ", 时间: " + date + " " + time + ", 状态: " + status + "]";
    }
}

class Bill {
    private int id;
    private Patient patient;
    private double amount;
    private boolean paid;

    public Bill(int id, Patient patient, double amount) {
        this.id = id;
        this.patient = patient;
        this.amount = amount;
        this.paid = false;
    }

    public int getId() { return id; }
    public Patient getPatient() { return patient; }
    public double getAmount() { return amount; }
    public boolean isPaid() { return paid; }
    public void pay() { this.paid = true; }

    @Override
    public String toString() {
        return "账单 [ID: " + id + ", 患者: " + patient.getName() + ", 金额: ￥" + amount + ", 已支付: " + (paid ? "是" : "否") + "]";
    }
}

public class HospitalManagementSystem {
    private static List<Patient> patients = new ArrayList<>();
    private static List<Doctor> doctors = new ArrayList<>();
    private static List<Appointment> appointments = new ArrayList<>();
    private static List<Bill> bills = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        initializeData();
        boolean running = true;

        while (running) {
            showMainMenu();
            int choice = readInt();

            switch (choice) {
                case 1:
                    registerPatient();
                    break;
                case 2:
                    viewPatients();
                    break;
                case 3:
                    viewDoctors();
                    break;
                case 4:
                    createAppointment();
                    break;
                case 5:
                    viewAppointments();
                    break;
                case 6:
                    diagnosePatient();
                    break;
                case 7:
                    createBill();
                    break;
                case 8:
                    viewBills();
                    break;
                case 0:
                    running = false;
                    System.out.println("感谢使用医院管理系统，再见！");
                    break;
                default:
                    System.out.println("无效选择，请重新输入。");
            }
        }

        scanner.close();
    }

    private static void initializeData() {
        doctors.add(new Doctor(101, "李医生", "内科", "010-12345678"));
        doctors.add(new Doctor(102, "王医生", "外科", "010-87654321"));
        doctors.add(new Doctor(103, "张医生", "儿科", "010-11223344"));

        patients.add(new Patient(1, "张三", 28, "男", "13800138001"));
        patients.add(new Patient(2, "李四", 35, "女", "13800138002"));
    }

    private static void showMainMenu() {
        System.out.println("\n===== 医院管理系统 =====");
        System.out.println("1. 患者挂号");
        System.out.println("2. 查看患者");
        System.out.println("3. 查看医生");
        System.out.println("4. 创建预约");
        System.out.println("5. 查看预约");
        System.out.println("6. 医生诊断");
        System.out.println("7. 生成账单");
        System.out.println("8. 查看账单");
        System.out.println("0. 退出系统");
        System.out.print("请选择: ");
    }

    private static int readInt() {
        while (!scanner.hasNextInt()) {
            System.out.print("请输入数字: ");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    private static void registerPatient() {
        System.out.print("请输入姓名: ");
        String name = scanner.nextLine();
        System.out.print("请输入年龄: ");
        int age = readInt();
        System.out.print("请输入性别: ");
        String gender = scanner.nextLine();
        System.out.print("请输入联系电话: ");
        String contact = scanner.nextLine();

        int id = patients.size() + 1;
        Patient patient = new Patient(id, name, age, gender, contact);
        patients.add(patient);
        System.out.println("挂号成功，患者ID: " + id);
    }

    private static void viewPatients() {
        System.out.println("\n=== 患者列表 ===");
        if (patients.isEmpty()) {
            System.out.println("当前没有患者信息。");
            return;
        }
        for (Patient patient : patients) {
            System.out.println(patient);
        }
    }

    private static void viewDoctors() {
        System.out.println("\n=== 医生列表 ===");
        for (Doctor doctor : doctors) {
            System.out.println(doctor);
        }
    }

    private static void createAppointment() {
        System.out.print("请输入患者ID: ");
        int patientId = readInt();
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            System.out.println("未找到该患者。");
            return;
        }

        System.out.print("请输入医生ID: ");
        int doctorId = readInt();
        Doctor doctor = findDoctorById(doctorId);
        if (doctor == null) {
            System.out.println("未找到该医生。");
            return;
        }

        System.out.print("请输入预约日期 (yyyy-MM-dd): ");
        String date = scanner.nextLine();
        System.out.print("请输入预约时间 (HH:mm): ");
        String time = scanner.nextLine();

        int appointmentId = appointments.size() + 1;
        Appointment appointment = new Appointment(appointmentId, patient, doctor, date, time);
        appointments.add(appointment);
        System.out.println("预约创建成功，预约ID: " + appointmentId);
    }

    private static void viewAppointments() {
        System.out.println("\n=== 预约列表 ===");
        if (appointments.isEmpty()) {
            System.out.println("当前没有预约信息。");
            return;
        }
        for (Appointment appointment : appointments) {
            System.out.println(appointment);
        }
    }

    private static void diagnosePatient() {
        System.out.print("请输入患者ID: ");
        int patientId = readInt();
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            System.out.println("未找到该患者。");
            return;
        }

        System.out.print("请输入诊断结果: ");
        String diagnosis = scanner.nextLine();
        patient.setDiagnosis(diagnosis);
        System.out.println("诊断已保存。");
    }

    private static void createBill() {
        System.out.print("请输入患者ID: ");
        int patientId = readInt();
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            System.out.println("未找到该患者。");
            return;
        }

        System.out.print("请输入金额: ");
        double amount = readDouble();
        int billId = bills.size() + 1;
        Bill bill = new Bill(billId, patient, amount);
        bills.add(bill);
        System.out.println("账单已生成，账单ID: " + billId);
    }

    private static void viewBills() {
        System.out.println("\n=== 账单列表 ===");
        if (bills.isEmpty()) {
            System.out.println("当前没有账单信息。");
            return;
        }
        for (Bill bill : bills) {
            System.out.println(bill);
        }
    }

    private static Patient findPatientById(int id) {
        for (Patient patient : patients) {
            if (patient.getId() == id) {
                return patient;
            }
        }
        return null;
    }

    private static Doctor findDoctorById(int id) {
        for (Doctor doctor : doctors) {
            if (doctor.getId() == id) {
                return doctor;
            }
        }
        return null;
    }

    private static double readDouble() {
        while (!scanner.hasNextDouble()) {
            System.out.print("请输入数字格式的金额: ");
            scanner.next();
        }
        double value = scanner.nextDouble();
        scanner.nextLine();
        return value;
    }
}
