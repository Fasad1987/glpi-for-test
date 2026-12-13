export const field = id => document.getElementById(id);
export async function api(url, method = 'GET', body) {
    const response = await fetch(url, {
        method, headers: {'Content-Type': 'application/json'}, body: JSON.stringify(body)
    });
    if (!response.ok) {
        if (response.status === 409) throw Error('Конфликт. Проверьте период брони или место в очереди.');
        throw Error('Ошибка запроса (' + response.status + ')');
    }
    const text = await response.text();
    return text ? JSON.parse(text) : null;
}

export async function catalog() {
    const stands = [];
    for (let page = 0; ; page++) {
        const result = await api('/api/catalog?page=' + page);
        if (Array.isArray(result)) return result;
        stands.push(...result.content);
        if (result.last || page + 1 >= result.totalPages || !result.content.length) return stands;
    }
}

export function run(action) {
    field('message').textContent = '';
    return action().catch(error => { field('message').textContent = error.message; });
}
