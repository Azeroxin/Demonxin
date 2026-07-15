package hospital;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class HospitalManagementSystemTest {
    private HospitalManagementSystem system;

    @BeforeEach
    void setUp() {
        system = new HospitalManagementSystem();
    }

    @Test
    void testRegisterPatient() {
        Patient patient = system.registerPatient("王五", 30, "男", "13800138003");
        assertNotNull(patient);
        assertEquals("王五", patient.getName());
        assertEquals(3, patient.getId());
    }

    @Test
    void testCreateAppointment() {
        Appointment appointment = system.createAppointment(1, 101, "2026-07-15", "10:30");
        assertNotNull(appointment);
        assertEquals(1, appointment.getPatient().getId());
        assertEquals(101, appointment.getDoctor().getId());
        assertEquals("待就诊", appointment.getStatus());
    }

    @Test
    void testDiagnosePatient() {
        boolean success = system.diagnosePatient(1, "感冒");
        assertTrue(success);
        assertEquals("感冒", system.getPatients().get(0).getDiagnosis());
    }

    @Test
    void testCreateBillAndPay() {
        Bill bill = system.createBill(1, 250.0);
        assertNotNull(bill);
        assertEquals(250.0, bill.getAmount());
        assertFalse(bill.isPaid());
        boolean paid = system.payBill(bill.getId());
        assertTrue(paid);
        assertTrue(system.getBills().get(0).isPaid());
    }

    @Test
    void testInvalidAppointment() {
        Appointment appointment = system.createAppointment(999, 101, "2026-07-15", "10:30");
        assertNull(appointment);
    }
}
