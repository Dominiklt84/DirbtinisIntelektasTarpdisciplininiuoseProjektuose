import { $, uiState, toggleSidebar, goPage, loadData } from './core.js';
import { renderPage } from './views.js';
import { closeModal } from './ui.js';
import { openClientModal, editClient, openVehicleModal, updateMileage, showVehicleOrders } from './client-actions.js';
import { openAppointmentModal, changeAppointmentStatus } from './appointment-actions.js';
import { openOrderModal, changeOrderStatus, openOrderActions, assignOrderEmployee, changeOrderStatusFromModal } from './order-actions.js';
import { openPartModal, restockPart, openServiceModal, editService, openEmployeeModal, deactivate } from './catalog-actions.js';
import { openInvoiceModal, registerPayment, payInvoiceFull, createInvoice } from './invoice-actions.js';
import { showHelp } from './help.js';

// Global navigation events, keyboard shortcuts and app startup.
$('#mainNav').addEventListener('click', e => { const button = e.target.closest('[data-page]'); if (button)
    goPage(button.dataset.page); });
$('#globalSearch').addEventListener('input', e => {
    const value = e.target.value.trim();
    if (uiState.currentPage === 'dashboard') {
        if (!value) return;
        const pageMap = { orders: ['#os', 'užsak', 'remont'], appointments: ['vizit', 'kalend'], clients: ['klient'], vehicles: ['auto', 'vin', 'valstybin'], inventory: ['sandėl', 'detal', 'sku'], services: ['paslaug'], employees: ['darbuot', 'komand'], invoices: ['sąskait', 'mokėj'] };
        const match = Object.entries(pageMap).find(([, terms]) => terms.some(t => value.toLocaleLowerCase('lt').includes(t)));
        if (match) goPage(match[0]);
        return;
    }
    uiState.tableSearch = value;
    renderPage();
});
document.addEventListener('keydown', e => { if (e.key === 'Escape') {
    closeModal();
    toggleSidebar(false);
} if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
    e.preventDefault();
    $('#globalSearch').focus();
} });

Object.assign(window, {
    toggleSidebar, goPage, closeModal, showHelp,
    openClientModal, editClient, openVehicleModal, updateMileage, showVehicleOrders,
    openAppointmentModal, changeAppointmentStatus, openOrderModal, changeOrderStatus,
    openOrderActions, assignOrderEmployee, changeOrderStatusFromModal,
    openPartModal, restockPart, openServiceModal, editService, openEmployeeModal,
    deactivate, openInvoiceModal, registerPayment, payInvoiceFull, createInvoice
});

loadData();
