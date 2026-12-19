import {api, catalog, field, run} from './common.js';

const stand = field('stand');
const base = () => '/api/stands/' + stand.value;
const date = id => new Date(field(id).value).toISOString();
const local = timestamp => new Date(timestamp).toLocaleString('ru-RU');
const engineer = id => {
    const name = field(id).value.trim();
    if (!name) throw Error('Введите имя инженера');
    return name;
};

function row(text, label, url) {
    const item = document.createElement('li');
    item.textContent = text;
    if (url) {
        const button = document.createElement('button');
        button.textContent = label;
        button.onclick = () => run(async () => { await api(url, 'DELETE'); await refresh(); });
        item.append(button);
    }
    return item;
}

async function refresh() {
    const path = base();
    const [history, queue] = await Promise.all([api(path + '/bookings'), api(path + '/queue')]);
    if (path !== base()) return;
    field('history').replaceChildren(...history.map(b => row(
        b.engineer + ' · ' + local(b.starts_at) + ' — ' + local(b.ends_at) + ' · ' + b.status,
        b.status === 'Активна' ? 'Освободить' : 'Отменить',
        ['Активна', 'Запланирована'].includes(b.status) && path + '/bookings/' + b.id)));
    field('queue').replaceChildren(...queue.map(q => row(q.engineer + ' · ' + q.minutes + ' мин',
        'Снять заявку', path + '/queue/' + q.id)));
}

function submit(form, endpoint, data) {
    field(form).onsubmit = event => {
        event.preventDefault();
        run(async () => {
            if (!stand.value) throw Error('Выберите стенд');
            await api(base() + endpoint, 'POST', data());
            await refresh();
        });
    };
}

submit('booking', '/bookings', () => ({engineer: engineer('engineer'), start: date('start'), end: date('end')}));
submit('waiting', '/queue', () => ({engineer: engineer('queue-engineer'), minutes: Number(field('minutes').value)}));
stand.onchange = () => run(refresh);
field('stats').onclick = () => run(async () => {
    if (!field('start').value || !field('end').value) throw Error('Выберите период');
    const names = new Map(Array.from(stand.options, option => [option.value, option.text]));
    const query = new URLSearchParams({stands: [...names.keys()].join(','), start: date('start'), end: date('end')});
    const result = await api('/api/statistics?' + query);
    field('ranking').replaceChildren(...result.map(r => row(names.get(String(r.stand_id)) + ' · ' + r.utilization + '%')));
});
run(async () => {
    for (const s of await catalog()) if (!s.retired) stand.add(new Option(s.name, s.id));
    if (stand.value) await refresh();
});
