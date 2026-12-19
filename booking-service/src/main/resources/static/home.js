import {api, catalog, field, run} from './common.js';

run(async () => {
    const [stands, checkTypes] = await Promise.all([
        catalog(),
        api('/api/checks/types')
    ]);
    field('total-stands').textContent = stands.length;
    field('active-stands').textContent = stands.filter(stand => !stand.retired).length;
    field('check-types').textContent = checkTypes.length;
    field('message').textContent = 'Данные загружены';
});
