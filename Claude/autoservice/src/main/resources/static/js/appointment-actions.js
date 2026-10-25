import { $, state, dateOffset, options, fullName, field, form, request, carName, plate, esc } from './core.js';
import { openModal, toast, refreshData } from './ui.js';
import { renderPage } from './views.js';

// Appointment booking and status changes.
export function openAppointmentModal() { const clients = state.clients.filter(c => c.active !== false); if (!clients.length) {
    toast('Pirmiausia pridėkite klientą.', true);
    return;
} openModal('Registruoti vizitą', 'Pasirinkite klientą, automobilį, datą ir vizito tikslą.', form(field('Klientas', 'clientId', 'select', '', options(clients, fullName), true) + field('Automobilis', 'vehicleId', 'select', '', [], false) + field('Data', 'appointmentDate', 'date', dateOffset(1), null, true) + field('Laikas', 'appointmentTime', 'time', '09:00', null, true) + field('Vizito tikslas', 'notes', 'textarea', '', null, false, true), 'Registruoti vizitą'), async (d) => { const p = { appointmentDate: d.appointmentDate, appointmentTime: d.appointmentTime, status: 'SCHEDULED', notes: d.notes.trim() || null }; await request(`/appointments/client/${Number(d.clientId)}${d.vehicleId ? '?vehicleId=' + Number(d.vehicleId) : ''}`, { method: 'POST', body: p }); toast('Vizitas užregistruotas.'); }); const clientSelect = $('#f_clientId'), vehicleSelect = $('#f_vehicleId'); if (clientSelect && vehicleSelect) {
    const update = () => { const cars = state.vehicles.filter(v => v.client?.id === Number(clientSelect.value)); vehicleSelect.innerHTML = `<option value="">Nepriskirti automobilio</option>${cars.map(v => `<option value="${v.id}">${esc(carName(v))} · ${esc(plate(v))}</option>`).join('')}`; };
    clientSelect.addEventListener('change', update);
    update();
} }

export async function changeAppointmentStatus(id, status) { if (!status)
    return; try {
    await request(`/appointments/${id}/status?status=${encodeURIComponent(status)}`, { method: 'PATCH' });
    toast('Vizito būsena atnaujinta.');
    await refreshData();
}
catch (e) {
    toast(e.message, true);
    renderPage();
} }
