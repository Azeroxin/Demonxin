package hospital;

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
        return String.format("患者[ID:%d, 姓名:%s, 年龄:%d, 性别:%s, 联系:%s, 诊断:%s]",
                id, name, age, gender, contact, diagnosis);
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
        return String.format("医生[ID:%d, 姓名:%s, 科室:%s, 电话:%s]",
                id, name, department, phone);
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
        return String.format("预约[ID:%d, 患者:%s, 医生:%s, 科室:%s, 时间:%s %s, 状态:%s]",
                id, patient.getName(), doctor.getName(), doctor.getDepartment(), date, time, status);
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
    public void setPaid(boolean paid) { this.paid = paid; }

    @Override
    public String toString() {
        return String.format("账单[ID:%d, 患者:%s, 金额:￥%.2f, 已支付:%s]",
                id, patient.getName(), amount, paid ? "是" : "否");
    }
}

public class HospitalManagementSystem {
    private List<Patient> patients = new ArrayList<>();
    private List<Doctor> doctors = new ArrayList<>();
    private List<Appointment> appointments = new ArrayList<>();
    private List<Bill> bills = new ArrayList<>();

    public HospitalManagementSystem() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        doctors.add(new Doctor(101, "李医生", "内科", "010-12345678"));
        doctors.add(new Doctor(102, "王医生", "外科", "010-87654321"));
        doctors.add(new Doctor(103, "张医生", "儿科", "010-11223344"));

        patients.add(new Patient(1, "张三", 28, "男", "13800138001"));
        patients.add(new Patient(2, "李四", 35, "女", "13800138002"));
    }

    public Patient registerPatient(String name, int age, String gender, String contact) {
        Patient patient = new Patient(patients.size() + 1, name, age, gender, contact);
        patients.add(patient);
        return patient;
    }

    public List<Patient> getPatients() {
        return Collections.unmodifiableList(patients);
    }

    public List<Doctor> getDoctors() {
        return Collections.unmodifiableList(doctors);
    }

    public Appointment createAppointment(int patientId, int doctorId, String date, String time) {
        Patient patient = findPatientById(patientId);
        Doctor doctor = findDoctorById(doctorId);
        if (patient == null || doctor == null) {
            return null;
        }
        Appointment appointment = new Appointment(appointments.size() + 1, patient, doctor, date, time);
        appointments.add(appointment);
        return appointment;
    }

    public List<Appointment> getAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    public boolean diagnosePatient(int patientId, String diagnosis) {
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            return false;
        }
        patient.setDiagnosis(diagnosis);
        return true;
    }

    public Bill createBill(int patientId, double amount) {
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            return null;
        }
        Bill bill = new Bill(bills.size() + 1, patient, amount);
        bills.add(bill);
        return bill;
    }

    public List<Bill> getBills() {
        return Collections.unmodifiableList(bills);
    }

    public boolean payBill(int billId) {
        for (Bill bill : bills) {
            if (bill.getId() == billId) {
                bill.setPaid(true);
                return true;
            }
        }
        return false;
    }

    private Patient findPatientById(int id) {
        for (Patient patient : patients) {
            if (patient.getId() == id) {
                return patient;
            }
        }
        return null;
    }

    private Doctor findDoctorById(int id) {
        for (Doctor doctor : doctors) {
            if (doctor.getId() == id) {
                return doctor;
            }
        }
        return null;
    }
}
