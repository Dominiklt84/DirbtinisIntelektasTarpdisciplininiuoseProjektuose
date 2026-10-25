import { $, uiState, loadData, updateNavCounts, esc } from './core.js';
import { renderPage } from './views.js';

// Owns modal lifecycle, notifications and post-save refresh behavior.
let modalSubmit = null;

export function openModal(title, subtitle, content, submit) {
    $('#modalTitle').textContent = title;
    $('#modalSubtitle').textContent = subtitle || 'Užpildykite laukus ir išsaugokite.';
    $('#modalBody').innerHTML = content;
    modalSubmit = submit;
    $('#modalBackdrop').classList.add('open');
    const formEl = $('#editorForm');
    if (formEl)
        formEl.addEventListener('submit', async (e) => { e.preventDefault(); if (!modalSubmit)
            return; const data = Object.fromEntries(new FormData(formEl).entries()); const submitBtn = $('button[type="submit"]', formEl); submitBtn.disabled = true; submitBtn.textContent = 'Saugoma…'; try {
            await modalSubmit(data);
            closeModal();
            await refreshData();
        }
        catch (error) {
            toast(error.message || 'Nepavyko išsaugoti įrašo.', true);
            submitBtn.disabled = false;
            submitBtn.textContent = 'Išsaugoti';
        } });
    setTimeout(() => { const first = $('input,select,textarea', $('#modalBody')); if (first)
        first.focus(); }, 50);
}

export function closeModal() { $('#modalBackdrop').classList.remove('open'); modalSubmit = null; }

export function toast(message, error = false) { const item = document.createElement('div'); item.className = 'toast' + (error ? ' error' : ''); item.innerHTML = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">${error ? '<path d="m6 6 12 12M18 6 6 18"/>' : '<path d="m5 12 4 4L19 6"/>'}</svg><div>${esc(message)}</div>`; $('#toastStack').appendChild(item); setTimeout(() => item.remove(), 4300); }

export async function refreshData() { if (!uiState.demoMode) {
    await loadData();
    return;
} updateNavCounts(); renderPage(); }
