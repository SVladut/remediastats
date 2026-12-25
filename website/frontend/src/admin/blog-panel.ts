import { articleUrl, BlogService, cleanArticle, readArticleImage, type Article, type BlogContent } from '../services/blog';
import { dateKey, formatDate } from '../services/dates';
import { createUuid } from '../services/ids';

const dashboard = document.querySelector('#dashboard')!;
const message = document.querySelector<HTMLElement>('#admin-status')!;
const articleList = document.querySelector<HTMLElement>('#article-list')!;
const shareIcon = document.querySelector<HTMLTemplateElement>('#facebook-share-icon')!;
const categoryList = document.querySelector('#category-list')!;
const articleStatus = document.querySelector('#articles-status')!;
const categoryStatus = document.querySelector('#categories-status')!;
const categoryFilter = document.querySelector<HTMLSelectElement>('#article-category')!;
const search = document.querySelector<HTMLInputElement>('#article-search')!;
const statusFilter = document.querySelector<HTMLSelectElement>('#article-status')!;
const dialog = document.querySelector<HTMLDialogElement>('#editor-dialog')!;
const form = document.querySelector<HTMLFormElement>('#article-form')!;
const editor = document.querySelector<HTMLElement>('#article-editor')!;
const editorStatus = document.querySelector('#editor-status')!;
const imagePreview = document.querySelector<HTMLImageElement>('#image-preview')!;
const tags = document.querySelector('#article-tags')!;
const preview = document.querySelector<HTMLDialogElement>('#preview-dialog')!;
const withdrawButton = document.querySelector<HTMLButtonElement>('#withdraw-article')!;
const importFile = document.querySelector<HTMLInputElement>('#import-file')!;
let content: BlogContent = { articles: [], categories: [] };
let active: Article | undefined;
let image = '';
let imageRead = 0;
let readingImage = false;
let selection: Range | undefined;
let refreshId = 0;
let working = false;

function textElement(tag: string, value: string, className = '') {
  const element = document.createElement(tag);
  element.textContent = value;
  if (className) element.className = className;
  return element;
}

function action(label: string, callback: () => void, disabled = false) {
  const button = document.createElement('button');
  button.type = 'button';
  button.className = 'admin-action';
  button.textContent = label;
  button.disabled = disabled;
  button.addEventListener('click',callback);
  return button;
}

function facebookShare(article: Article) {
  const share = document.createElement(article.status === 'published' ? 'a' : 'button');
  share.className = 'admin-action facebook-share';
  share.append(shareIcon.content.cloneNode(true), 'Distribuie pe Facebook');

  if (share instanceof HTMLAnchorElement) {
    const publicUrl = new URL(articleUrl(article), articleList.dataset.publicSite || window.location.origin);
    const shareUrl = new URL('https://www.facebook.com/sharer/sharer.php');
    shareUrl.searchParams.set('u', publicUrl.href);
    share.href = shareUrl.href;
    share.target = '_blank';
    share.rel = 'noopener noreferrer';
  } else {
    share.type = 'button';
    share.disabled = true;
    share.title = 'Publică articolul pentru a-l putea distribui.';
  }

  return share;
}

function listArticles() {
  const phrase = search.value.trim().toLocaleLowerCase('ro');
  const matches = content.articles.filter(article =>
    (!statusFilter.value || article.status === statusFilter.value) &&
    (!categoryFilter.value || article.categoryIds.includes(categoryFilter.value)) &&
    (article.title + ' ' + article.author).toLocaleLowerCase('ro').includes(phrase)
  );
  articleStatus.textContent = matches.length ? (matches.length === 1 ? '1 articol' : matches.length + ' articole') : 'Nu există articole pentru filtrele selectate.';
  articleList.replaceChildren(...matches.map(article => {
    const row = document.createElement('article');
    row.className = 'admin-article';
    const thumbnail = new Image();
    thumbnail.src = article.image;
    thumbnail.alt = '';
    thumbnail.loading = 'lazy';
    const info = document.createElement('div');
    const names = article.categoryIds.map(id => content.categories.find(category => category.id === id)?.name).filter(Boolean);
    info.append(
      textElement('h2', article.title),
      textElement('p', article.author + ' · ' + formatDate(article.date)),
      textElement('p', names.join(', ') || 'Fără categorie')
    );
    const state = textElement('span',article.status === 'published' ? 'Publicat' : 'Ciornă','article-state');
    state.dataset.state = article.status;
    const buttons = document.createElement('div');
    buttons.className = 'row-actions';
    buttons.append(
      action('Vizualizează', () => previewArticle(article)),
      action('Editează', () => openEditor(article)),
      facebookShare(article),
      action('Șterge', () => {
        if (window.confirm('Ștergi articolul „' + article.title + '”?')) {
          void run(() => BlogService.remove(article.id),'Articolul a fost șters.');
        }
      })
    );
    row.append(thumbnail, info, state, buttons);
    return row;
  }));
}

function listCategories() {
  categoryStatus.textContent = content.categories.length ? '' : 'Nu există categorii. Adaugă una pentru a crea articole.';
  categoryList.replaceChildren(...content.categories.map((category,index) => {
    const row = document.createElement('div');
    row.className = 'category-row';
    const count = content.articles.filter(article => article.categoryIds.includes(category.id)).length;
    const info = document.createElement('div');
    info.append(textElement('h2',category.name),textElement('p',count === 1 ? '1 articol' : count + ' articole'));
    const buttons = document.createElement('div');
    buttons.className = 'row-actions';
    const up = action('↑', () => void run(() => BlogService.moveCategory(category.id,-1),'Ordinea categoriilor a fost actualizată.'),index === 0);
    up.setAttribute('aria-label','Mută mai sus categoria ' + category.name);
    const down = action('↓', () => void run(() => BlogService.moveCategory(category.id,1),'Ordinea categoriilor a fost actualizată.'),index === content.categories.length - 1);
    down.setAttribute('aria-label','Mută mai jos categoria ' + category.name);
    buttons.append(up,down,action('Redenumește', () => {
      const name = window.prompt('Noul nume al categoriei',category.name);
      if (name !== null) void run(() => BlogService.saveCategory({ id: category.id, name },false),'Categoria a fost redenumită.');
    }),action('Șterge', () => {
      const question = count ? 'Ștergi categoria „' + category.name + '”? Articolele asociate vor rămâne.' : 'Ștergi categoria „' + category.name + '”?';
      if (window.confirm(question)) void run(() => BlogService.removeCategory(category.id),'Categoria a fost ștearsă.');
    }));
    row.append(info,buttons);
    return row;
  }));
}

export async function refreshBlog() {
  const call = ++refreshId;
  articleStatus.textContent = 'Se încarcă articolele…';
  categoryStatus.textContent = 'Se încarcă categoriile…';
  try {
    const data = await BlogService.readAdmin();
    if (call !== refreshId) return;
    content = data;
    const selected = categoryFilter.value;
    categoryFilter.replaceChildren(new Option('Toate',''),...content.categories.map(item => new Option(item.name,item.id)));
    categoryFilter.value = content.categories.some(item => item.id === selected) ? selected : '';
    listArticles();
    listCategories();
  } catch {
    if (call !== refreshId) return;
    articleStatus.textContent = 'Articolele nu au putut fi încărcate.';
    categoryStatus.textContent = 'Categoriile nu au putut fi încărcate.';
  }
}

async function run(operation: () => Promise<unknown>, success: string) {
  if (working) return false;
  working = true;
  dashboard.setAttribute('aria-busy','true');
  try {
    await operation();
    await refreshBlog();
    message.textContent = success;
    return true;
  } catch (error) {
    message.textContent = error instanceof Error ? error.message : 'Operațiunea nu a putut fi finalizată.';
    return false;
  } finally {
    working = false;
    dashboard.removeAttribute('aria-busy');
  }
}

function field(name: string) {
  return form.elements.namedItem(name) as HTMLInputElement;
}

function setImage(value: string) {
  image = value;
  imagePreview.hidden = !value;
  if (value) imagePreview.src = value;
  else imagePreview.removeAttribute('src');
  imagePreview.alt = field('alt').value;
}

function openEditor(article?: Article) {
  form.reset();
  selection = undefined;
  active = article;
  readingImage = false;
  imageRead++;
  document.querySelector('#editor-title')!.textContent = article ? 'Editează articolul' : 'Articol nou';
  field('title').value = article?.title ?? '';
  field('author').value = article?.author ?? '';
  field('date').value = article?.date ?? dateKey();
  field('alt').value = article?.alt ?? '';
  field('image').required = !article;
  setImage(article?.image ?? '');
  editor.innerHTML = cleanArticle(article?.body ?? '');
  tags.replaceChildren(...content.categories.map(category => {
    const label = document.createElement('label');
    const checkbox = document.createElement('input');
    checkbox.type = 'checkbox';
    checkbox.name = 'category';
    checkbox.value = category.id;
    checkbox.checked = article?.categoryIds.includes(category.id) ?? false;
    label.append(checkbox,category.name);
    return label;
  }));
  editorStatus.textContent = content.categories.length ? '' : 'Adaugă mai întâi o categorie.';
  withdrawButton.hidden = article?.status !== 'published';
  dialog.showModal();
}

function previewArticle(article: Pick<Article,'title'|'author'|'date'|'image'|'alt'|'body'>) {
  const body = textElement('div','','article-body');
  body.innerHTML = cleanArticle(article.body);
  const blocks = [textElement('h3',article.title || 'Articol fără titlu'), textElement('p',[article.author,formatDate(article.date)].filter(Boolean).join(' · '))];
  if (article.image) {
    const img = new Image();
    img.src = article.image;
    img.alt = article.alt;
    blocks.push(img);
  }
  blocks.push(body);
  document.querySelector('#article-preview')!.replaceChildren(...blocks);
  preview.showModal();
}

function collect(status: Article['status']): Article {
  const id = active?.id ?? createUuid();
  const slug = active?.slug ?? (field('title').value.toLowerCase().normalize('NFD').replace(/\p{M}/gu,'').replace(/[^a-z0-9]+/g,'-').replace(/^-|-$/g,'').slice(0,100) || 'articol') + '-' + id.slice(0,8);
  const body = cleanArticle(editor.innerHTML);
  return {
    id,slug,status,body,image, title: field('title').value, alt: field('alt').value,
    excerpt: active && cleanArticle(active.body) === body ? active.excerpt : '',
    author: field('author').value, date: field('date').value,
    categoryIds: Array.from(form.querySelectorAll<HTMLInputElement>('[name=category]:checked'),item => item.value),
  };
}

document.querySelector('#new-article')!.addEventListener('click',() => openEditor());
document.querySelector('[data-close-editor]')!.addEventListener('click',() => dialog.close());
document.querySelector('#preview-article')!.addEventListener('click',() => previewArticle(collect('draft')));
document.querySelector('#article-filters')!.addEventListener('input',listArticles);

field('image').addEventListener('change',async () => {
  const file = field('image').files?.[0];
  const attempt = ++imageRead;
  if (!file) return;
  readingImage = true;
  editorStatus.textContent = 'Se încarcă imaginea…';
  try {
    const value = await readArticleImage(file);
    if (imageRead !== attempt) return;
    setImage(value);
    editorStatus.textContent = '';
  } catch (error) {
    if (imageRead !== attempt) return;
    field('image').value = '';
    editorStatus.textContent = error instanceof Error ? error.message : 'Imaginea nu a putut fi încărcată.';
  } finally {
    if (imageRead === attempt) readingImage = false;
  }
});
field('alt').addEventListener('input',() => { imagePreview.alt = field('alt').value; });

document.addEventListener('selectionchange',() => {
  const value = window.getSelection();
  if (value?.rangeCount && editor.contains(value.anchorNode) && editor.contains(value.focusNode)) selection = value.getRangeAt(0).cloneRange();
});
const toolbar = document.querySelector('.editor-toolbar')!;
toolbar.addEventListener('pointerdown',event => {
  if ((event.target as Element).closest('button')) event.preventDefault();
});
toolbar.addEventListener('click',event => {
  const button = (event.target as Element).closest<HTMLButtonElement>('button[data-format]');
  if (!button) return;
  const command = button.dataset.format!;
  let value = button.dataset.value;
  if (command === 'createLink') {
    if (!selection || selection.collapsed) {
      editorStatus.textContent = 'Selectează textul care va deveni link.';
      return;
    }
    const input = window.prompt('Adresa linkului, cu https://');
    if (!input) return;
    try {
      const url = new URL(input);
      if (url.protocol !== 'https:' && url.protocol !== 'http:') throw new Error();
      value = url.href;
    } catch {
      editorStatus.textContent = 'Introdu o adresă web validă.';
      return;
    }
  }
  editor.focus();
  if (selection) {
    window.getSelection()?.removeAllRanges();
    window.getSelection()?.addRange(selection);
  }
  document.execCommand(command,false,value);
  editorStatus.textContent = '';
});
editor.addEventListener('paste',event => {
  event.preventDefault();
  document.execCommand('insertText',false,event.clipboardData?.getData('text/plain') || '');
});
editor.addEventListener('drop',event => event.preventDefault());

form.addEventListener('submit',async event => {
  event.preventDefault();
  if (working) return;
  if (readingImage) {
    editorStatus.textContent = 'Așteaptă încărcarea imaginii.';
    return;
  }
  const status = (event.submitter as HTMLButtonElement)?.value === 'published' ? 'published' : 'draft';
  const article = collect(status);
  if (active?.status === 'published' && status === 'draft' && !window.confirm('Salvezi articolul ca ciornă? Va fi retras din blog.')) return;
  editorStatus.textContent = 'Se salvează articolul…';
  const saved = await run(() => BlogService.save(article,!active),status === 'draft' ? 'Ciorna a fost salvată.' : 'Articolul a fost publicat.');
  if (saved) dialog.close();
  else editorStatus.textContent = message.textContent;
});
withdrawButton.addEventListener('click',async () => {
  const id = active?.id;
  if (id && await run(() => BlogService.withdraw(id),'Articolul a fost retras și este acum o ciornă.')) dialog.close();
});

document.querySelector<HTMLFormElement>('#new-category')!.addEventListener('submit',async event => {
  event.preventDefault();
  const categoryForm = event.target as HTMLFormElement;
  const name = String(new FormData(categoryForm).get('name'));
  if (await run(() => BlogService.saveCategory({ id: createUuid(), name },true),'Categoria a fost adăugată.')) categoryForm.reset();
});

document.querySelector('#export-content')!.addEventListener('click',async () => {
  try {
    const file = new Blob([await BlogService.exportJson()],{ type:'application/json' });
    const url = URL.createObjectURL(file);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'remedia-continut-' + dateKey() + '.json';
    link.click();
    setTimeout(() => URL.revokeObjectURL(url),1000);
    message.textContent = 'Exportul include categoriile, articolele și imaginile lor.';
  } catch {
    message.textContent = 'Exportul nu a putut fi creat.';
  }
});
document.querySelector('#import-content')!.addEventListener('click',() => importFile.click());
importFile.addEventListener('change',async () => {
  const file = importFile.files?.[0];
  importFile.value = '';
  if (!file || !window.confirm('Importul înlocuiește categoriile și articolele site-ului. Continui?')) return;
  await run(async () => BlogService.importJson(await file.text()),'Conținutul a fost importat.');
});
