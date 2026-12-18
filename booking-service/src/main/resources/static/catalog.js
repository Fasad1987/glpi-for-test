import {catalog, field, run} from './common.js';

let all = [];

const FILTERS = {type: 'type', building: 'building', room: 'room'};
const TEXT_FILTERS = ['cpu', 'ram', 'os'];

function fillSelect(id, values) {
    const select = field(id);
    for (const value of [...new Set(values.filter(Boolean))].sort()) {
        select.add(new Option(value, value));
    }
}

function matches(stand) {
    const q = field('q').value.trim().toLowerCase();
    if (q) {
        const haystack = [stand.name, stand.model, stand.inventoryNumber].join(' ').toLowerCase();
        if (!haystack.includes(q)) return false;
    }
    for (const [id, key] of Object.entries(FILTERS)) {
        const value = field(id).value;
        if (value && stand[key] !== value) return false;
    }
    for (const id of TEXT_FILTERS) {
        const value = field(id).value.trim().toLowerCase();
        if (value && !String(stand[id] ?? '').toLowerCase().includes(value)) return false;
    }
    return true;
}

function render() {
    const body = document.querySelector('#stands tbody');
    const rows = all.filter(matches);
    body.replaceChildren(...rows.map(stand => {
        const tr = document.createElement('tr');
        const cells = [stand.name, stand.model, stand.inventoryNumber, stand.type, stand.cpu,
            stand.ram, stand.os, stand.building, stand.room, stand.retired ? 'Списан' : 'В работе'];
        for (const text of cells) {
            const td = document.createElement('td');
            td.textContent = text ?? '';
            tr.append(td);
        }
        return tr;
    }));
    field('count').textContent = 'Найдено: ' + rows.length + ' из ' + all.length;
}

run(async () => {
    all = await catalog();
    fillSelect('type', all.map(s => s.type));
    fillSelect('building', all.map(s => s.building));
    fillSelect('room', all.map(s => s.room));
    render();
});

field('filters').addEventListener('input', render);
field('filters').addEventListener('change', render);
field('reset').addEventListener('click', () => {
    field('filters').reset();
    render();
});
