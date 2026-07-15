function $(id) { return document.getElementById(id); }

function showMessage(id, text) {
    const el = $(id);
    el.style.display = 'block';
    el.textContent = text;
    setTimeout(() => { el.style.display = 'none'; }, 3000);
}

async function fetchJson(url) {
    const response = await fetch(url);
    if (!response.ok) {
        throw new Error('网络请求失败: ' + response.status);
    }
    return response.json();
}

function renderDoctors(doctors) {
    const list = $("doctorList");
    list.innerHTML = doctors.map(d => `<div class="list-item">ID:${d.id} ${d.name} (${d.department}) ${d.phone}</div>`).join('');
    const select = $("appointmentDoctor");
    select.innerHTML = doctors.map(d => `<option value="${d.id}">${d.name} - ${d.department}</option>`).join('');
}

function renderPatients(patients) {
    const list = $("patientList");
    list.innerHTML = patients.map(p => `<div class="list-item">ID:${p.id} ${p.name} ${p.age}岁 ${p.gender} ${p.contact} 诊断:${p.diagnosis}</div>`).join('');
}

function renderAppointments(appointments) {
    const list = $("appointmentList");
    list.innerHTML = appointments.map(a => `<div class="list-item">ID:${a.id} 患者:${a.patientName} 医生:${a.doctorName} 科室:${a.department} 时间:${a.date} ${a.time} 状态:${a.status}</div>`).join('');
}

function renderBills(bills) {
    const list = $("billList");
    list.innerHTML = bills.map(b => `<div class="list-item">ID:${b.id} 患者:${b.patientName} 金额:￥${b.amount.toFixed(2)} 已支付:${b.paid ? '是' : '否'}</div>`).join('');
}

async function loadDoctors() {
    const doctors = await fetchJson('/api/doctors');
    renderDoctors(doctors);
}

async function loadPatients() {
    const patients = await fetchJson('/api/patients');
    renderPatients(patients);
}

async function loadAppointments() {
    const appointments = await fetchJson('/api/appointments');
    renderAppointments(appointments);
}

async function loadBills() {
    const bills = await fetchJson('/api/bills');
    renderBills(bills);
}

async function registerPatient() {
    const name = $("patientName").value.trim();
    const age = Number($("patientAge").value);
    const gender = $("patientGender").value;
    const contact = $("patientContact").value.trim();
    if (!name || !age || !contact) {
        showMessage('registerMessage', '请填写完整信息');
        return;
    }
    const response = await fetch(`/api/register?name=${encodeURIComponent(name)}&age=${age}&gender=${encodeURIComponent(gender)}&contact=${encodeURIComponent(contact)}`);
    const patient = await response.json();
    if (!patient || !patient.id) {
        showMessage('registerMessage', '挂号失败');
        return;
    }
    loadPatients();
    showMessage('registerMessage', '挂号成功，患者ID:' + patient.id);
}

async function createAppointment() {
    const patientId = Number($("appointmentPatientId").value);
    const doctorId = Number($("appointmentDoctor").value);
    const date = $("appointmentDate").value;
    const time = $("appointmentTime").value;
    if (!patientId || !doctorId || !date || !time) {
        showMessage('appointmentMessage', '请填写完整预约信息');
        return;
    }
    const response = await fetch(`/api/createAppointment?patientId=${patientId}&doctorId=${doctorId}&date=${encodeURIComponent(date)}&time=${encodeURIComponent(time)}`);
    const appointment = await response.json();
    if (!appointment || !appointment.id) {
        showMessage('appointmentMessage', '预约失败');
        return;
    }
    loadAppointments();
    showMessage('appointmentMessage', '预约成功，预约ID:' + appointment.id);
}

async function createBill() {
    const patientId = Number($("billPatientId").value);
    const amount = Number($("billAmount").value);
    if (!patientId || amount <= 0) {
        showMessage('billMessage', '请输入有效患者ID和金额');
        return;
    }
    const response = await fetch(`/api/createBill?patientId=${patientId}&amount=${amount}`);
    const bill = await response.json();
    if (!bill || !bill.id) {
        showMessage('billMessage', '账单生成失败');
        return;
    }
    loadBills();
    showMessage('billMessage', '账单生成成功，账单ID:' + bill.id);
}

window.onload = () => {
    loadDoctors();
    loadPatients();
    loadAppointments();
    loadBills();
};
