const byId = id => document.getElementById(id);
const viewer = byId('viewer');
const myProfile = byId('my-profile');
const search = byId('search');
const people = byId('people');
const createDialog = byId('create-dialog');
const photoDialog = byId('photo-dialog');
const message = byId('message');

let users = [];
let viewerId = localStorage.getItem('jv.profile');
let selectedId;
let busy = false;

async function request(path, { method = 'GET', body } = {}) {
  const headers = {};
  if (viewerId) headers['X-User-Id'] = viewerId;
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const response = await fetch('/api' + path, { method, headers, body: JSON.stringify(body) });
  const result = response.headers.get('content-type')?.includes('json') ? await response.json() : null;
  if (!response.ok) {
    const error = new Error(result?.detail || 'Сервер вернул ошибку ' + response.status);
    error.status = response.status;
    throw error;
  }
  return result;
}

function notify(text, error = false) {
  message.textContent = text;
  message.hidden = !text;
  message.classList.toggle('error', error);
}

function showFormError(form, text) {
  const error = form.querySelector('.form-error');
  error.textContent = text;
  error.hidden = !text;
}

async function run(action, form) {
  if (busy) return;
  busy = true;
  viewer.disabled = myProfile.disabled = true;
  document.querySelectorAll('main button, dialog button').forEach(button => { button.disabled = true; });
  notify('');
  if (form) showFormError(form, '');
  try {
    await action();
  } catch (error) {
    const text = error instanceof TypeError ? 'Не удалось связаться с сервером.' : error.message;
    if (form?.closest('dialog').open) showFormError(form, text);
    else notify(text, true);
  } finally {
    busy = false;
    viewer.disabled = myProfile.disabled = users.length === 0;
    document.querySelectorAll('main button, dialog button').forEach(button => { button.disabled = false; });
  }
}

function initials(name) {
  return name.trim().split(/\s+/).slice(0, 2).map(part => [...part][0]).join('').toLocaleUpperCase('ru');
}

function node(tag, text, className) {
  const element = document.createElement(tag);
  element.textContent = text;
  if (className) element.className = className;
  return element;
}

function selectProfile(id) {
  return run(async () => {
    selectedId = id;
    renderDirectory();
    await loadProfile();
  });
}

function renderDirectory() {
  const query = search.value.trim().toLocaleLowerCase('ru');
  const matches = users.filter(user => user.name.toLocaleLowerCase('ru').includes(query));
  byId('count').textContent = query ? matches.length + ' / ' + users.length : users.length;
  people.replaceChildren();
  if (!matches.length) {
    people.append(node('li', users.length ? 'Никого не нашли.' : 'Профилей пока нет.', 'muted'));
  }
  for (const user of matches) {
    const item = node('li', '');
    const button = node('button', '', 'person');
    button.type = 'button';
    button.disabled = busy;
    if (user.id === selectedId) button.setAttribute('aria-current', 'true');
    const icon = node('span', initials(user.name), 'avatar');
    icon.setAttribute('aria-hidden', 'true');
    const label = node('span', user.name, 'person-name');
    if (user.id === viewerId) label.append(node('small', 'Вы'));
    button.append(icon, label);
    button.addEventListener('click', () => selectProfile(user.id));
    item.append(button);
    people.append(item);
  }
}

function setViewer(id) {
  viewerId = id;
  selectedId = id;
  if (id) localStorage.setItem('jv.profile', id);
  else localStorage.removeItem('jv.profile');
}

async function loadUsers() {
  users = await request('/users');
  if (!users.some(user => user.id === viewerId)) setViewer(users[0]?.id);
  if (!users.some(user => user.id === selectedId)) selectedId = viewerId;
  viewer.replaceChildren(...users.map(user => new Option(user.name, user.id)));
  if (!users.length) viewer.add(new Option('Нет профилей', ''));
  viewer.value = viewerId || '';
  renderDirectory();
  await loadProfile();
}

function renderLinks(id, ids) {
  const list = byId(id);
  list.replaceChildren();
  for (const linkId of ids) {
    const user = users.find(candidate => candidate.id === linkId);
    if (!user) continue;
    const link = node('button', user.name);
    link.type = 'button';
    link.disabled = busy;
    link.addEventListener('click', () => selectProfile(user.id));
    const item = node('li', '');
    item.append(link);
    list.append(item);
  }
  if (!list.children.length) list.append(node('li', 'Пока нет', 'muted'));
}

function albumNote(text) {
  const note = byId('album-note');
  note.textContent = text;
  note.hidden = !text;
}

function renderPhotos(photos, ownProfile, target) {
  const list = byId('photos');
  list.replaceChildren();
  albumNote(!photos.length ? 'Фотографий пока нет.' : ownProfile ? '' : 'Оценивать фотографии могут друзья.');
  for (const [index, photo] of photos.entries()) {
    const item = node('li', '', 'photo');
    const path = '/users/' + target + '/photos/' + (index + 1) + '/rating';
    item.append(node('h3', photo.name), node('p', `Лайки: ${photo.likesCount} · Дизлайки: ${photo.dislikesCount}`, 'muted'));
    if (!ownProfile) {
      const votes = node('div', '', 'photo-votes');
      for (const [like, label] of [[true, 'Лайк'], [false, 'Дизлайк']]) {
        const button = node('button', label);
        button.type = 'button';
        button.disabled = busy;
        button.setAttribute('aria-label', label + ' — ' + photo.name);
        button.addEventListener('click', () => run(async () => {
          await request(path, { method: 'PUT', body: { like } });
          await loadProfile();
          notify('Оценка сохранена.');
        }));
        votes.append(button);
      }
      item.append(votes);
    }
    list.append(item);
  }
}

async function loadProfile() {
  const profile = byId('profile');
  const album = byId('album');
  const relations = byId('relations');
  const target = users.find(user => user.id === selectedId);
  profile.hidden = album.hidden = relations.hidden = true;
  if (!target || !viewerId) {
    notify('Создайте первый профиль, чтобы начать.');
    return;
  }

  const ownProfile = target.id === viewerId;
  const path = '/users/' + target.id;
  const links = await request('/me/relations');
  const blocked = links.blockedUsers.includes(target.id);
  const follows = links.subscriptions.includes(target.id);
  let details;
  try {
    details = await request(path);
  } catch (error) {
    if (error.status !== 403) throw error;
  }

  byId('avatar').textContent = initials(target.name);
  byId('name').textContent = target.name;
  byId('summary').textContent = details
    ? [ownProfile ? 'Ваш профиль' : follows ? 'Вы подписаны' : '', details.gender, 'Возраст: ' + details.age, details.zodiacSign].filter(Boolean).join(' · ')
    : blocked ? 'Вы заблокировали этого пользователя.' : 'Профиль недоступен из-за блокировки.';
  byId('follow').hidden = ownProfile || !details || follows;
  byId('block').hidden = ownProfile || (!details && !blocked);
  byId('block').textContent = blocked ? 'Разблокировать' : 'Заблокировать';
  byId('block').dataset.blocked = String(blocked);
  profile.hidden = false;

  if (ownProfile) {
    renderLinks('subscriptions', links.subscriptions);
    renderLinks('blocked', links.blockedUsers);
    relations.hidden = false;
  }
  if (!details) return;
  byId('add-photo').hidden = !ownProfile;
  byId('photos').replaceChildren();
  if (ownProfile || follows) {
    renderPhotos(await request(path + '/photos'), ownProfile, target.id);
  } else {
    albumNote('Подпишитесь, чтобы увидеть фотографии.');
  }
  album.hidden = false;
}

viewer.addEventListener('change', () => run(async () => {
  setViewer(viewer.value);
  renderDirectory();
  await loadProfile();
}));

myProfile.addEventListener('click', () => selectProfile(viewerId));
search.addEventListener('input', renderDirectory);
byId('follow').addEventListener('click', () => run(async () => {
  const result = await request('/me/subscriptions/' + selectedId, { method: 'POST' });
  await loadProfile();
  notify(result.friends ? 'Вы теперь друзья.' : 'Подписка оформлена.');
}));
byId('block').addEventListener('click', () => run(async () => {
  const blocked = byId('block').dataset.blocked === 'true';
  await request('/me/blocks/' + selectedId, { method: blocked ? 'DELETE' : 'POST' });
  await loadProfile();
  notify(blocked ? 'Блокировка снята.' : 'Пользователь заблокирован.');
}));

function openForm(dialog) {
  const form = dialog.querySelector('form');
  form.reset();
  showFormError(form, '');
  dialog.showModal();
}

byId('create').addEventListener('click', () => openForm(createDialog));
byId('add-photo').addEventListener('click', () => openForm(photoDialog));
for (const dialog of [createDialog, photoDialog]) {
  dialog.querySelector('.cancel').addEventListener('click', () => dialog.close());
  dialog.addEventListener('cancel', event => { if (busy) event.preventDefault(); });
}

const signs = ['Овен', 'Телец', 'Близнецы', 'Рак', 'Лев', 'Дева', 'Весы', 'Скорпион', 'Стрелец', 'Козерог', 'Водолей', 'Рыбы'];
byId('zodiac').append(...signs.map(sign => new Option(sign, sign)));

byId('create-form').addEventListener('submit', event => {
  event.preventDefault();
  const form = event.currentTarget;
  const body = Object.fromEntries(new FormData(form));
  body.age = Number(body.age);
  run(async () => {
    const user = await request('/users', { method: 'POST', body });
    createDialog.close();
    setViewer(user.id);
    search.value = '';
    await loadUsers();
    notify('Профиль создан.');
  }, form);
});

byId('photo-form').addEventListener('submit', event => {
  event.preventDefault();
  const form = event.currentTarget;
  const body = Object.fromEntries(new FormData(form));
  run(async () => {
    await request('/me/photos', { method: 'POST', body });
    photoDialog.close();
    await loadProfile();
    notify('Фотография добавлена.');
  }, form);
});

run(loadUsers);
