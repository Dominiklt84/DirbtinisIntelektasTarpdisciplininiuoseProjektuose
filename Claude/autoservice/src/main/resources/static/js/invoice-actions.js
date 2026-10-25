import { state, getById, form, field, options, carName, money, request, goPage } from './core.js';
import { openModal, closeModal, toast, refreshData } from './ui.js';

// Invoice creation and payment registration.
export function openInvoiceModal() { const eligible = state.orders.filter(o => o.status === 'COMPLETED' && !state.invoices.some(i => i.orderId === o.id)); if (!eligible.length) {
    toast('Nėra užbaigtų užsakymų be sąskaitos.', true);
    return;
} openModal('Išrašyti sąskaitą', 'Sąskaita kuriama tik užbaigtam remonto užsakymui.', form(field('Užsakymas', 'orderId', 'select', '', options(eligible, o => `#OS-${String(o.id).padStart(4, '0')} · ${carName(o.vehicle)} · ${money(o.totalPrice)}`), true, true), 'Išrašyti sąskaitą'), async (d) => { await request(`/invoices/order/${Number(d.orderId)}`, { method: 'POST' }); toast('Sąskaita išrašyta.'); }); }

export function createInvoice(orderId) { closeModal(); request(`/invoices/order/${orderId}`, { method: 'POST' }).then(() => { toast('Sąskaita išrašyta.'); refreshData().then(() => goPage('invoices')); }).catch(e => toast(e.message, true)); }

export function registerPayment(id) { const inv = getById(state.invoices, id); openModal('Registruoti mokėjimą', `Sąskaita #INV-${String(id).padStart(4, '0')} · likutis ${money(inv.remainingAmount)}.`, form(field('Suma (€)', 'amount', 'number', Number(inv.remainingAmount || 0), null, true, false, `min="0.01" max="${Number(inv.remainingAmount || 0)}" step="0.01"`) + field('Mokėjimo būdas', 'paymentMethod', 'select', 'CARD', [{ value: 'CARD', label: 'Banko kortelė' }, { value: 'CASH', label: 'Grynieji pinigai' }, { value: 'TRANSFER', label: 'Bankinis pavedimas' }, { value: 'OTHER', label: 'Kita' }], true, true), 'Registruoti mokėjimą'), async (d) => { await request(`/invoices/${id}/payments`, { method: 'POST', body: { amount: Number(d.amount), paymentMethod: d.paymentMethod } }); toast('Mokėjimas užregistruotas.'); }); }

export async function payInvoiceFull(id) { openModal('Apmokėti visą sąskaitą', 'Likusi suma bus apmokėta vienu mokėjimu.', form(field('Mokėjimo būdas', 'method', 'select', 'CARD', [{ value: 'CARD', label: 'Banko kortelė' }, { value: 'CASH', label: 'Grynieji pinigai' }, { value: 'TRANSFER', label: 'Bankinis pavedimas' }, { value: 'OTHER', label: 'Kita' }], true, true), 'Apmokėti visą'), async (d) => { await request(`/invoices/${id}/pay-in-full?method=${encodeURIComponent(d.method)}`, { method: 'POST' }); toast('Sąskaita apmokėta.'); }); }
