import {api, catalog, field, run} from './common.js';

let generation = 0;
async function render(task) {
    const version = ++generation;
    const table = field('matrix');
    table.replaceChildren();
    const [stands, types, marks] = await Promise.all([
        catalog(), api('/api/checks/types'), api('/api/checks?task=' + encodeURIComponent(task))
    ]);
    if (version !== generation) return;
    table.createCaption();
    table.caption.textContent = 'Задача ' + task;
    const header = table.createTHead().insertRow();
    for (const title of ['Стенд', ...types.map(t => t.title)]) {
        header.appendChild(document.createElement('th')).textContent = title;
    }
    const body = table.createTBody();
    for (const stand of stands.filter(s => !s.retired)) {
        const row = body.insertRow();
        row.insertCell().textContent = stand.name;
        for (const type of types) {
            const cell = row.insertCell();
            const box = document.createElement('input');
            box.type = 'checkbox';
            box.setAttribute('aria-label', stand.name + ' · ' + type.title);
            cell.append(box);
            const mark = marks.find(m => m.stand_id === stand.id && m.check_id === type.id);
            box.checked = Boolean(mark);
            if (mark) cell.append(mark.engineer + ' · ' + new Date(mark.marked_at).toLocaleString('ru-RU'));
            box.onchange = () => run(async () => {
                const done = box.checked;
                box.checked = !done;
                const engineer = field('engineer').value.trim();
                if (!engineer) throw Error('Введите имя инженера');
                box.disabled = true;
                try {
                    await api('/api/checks/' + stand.id + '/' + type.id, 'PUT', {task, engineer, done});
                    if (generation === version) await render(task);
                } finally {
                    box.disabled = false;
                }
            });
        }
    }
}

field('filter').onsubmit = event => {
    event.preventDefault();
    const task = field('task').value.trim();
    if (task) run(() => render(task));
};
