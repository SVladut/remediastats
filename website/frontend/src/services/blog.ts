import DOMPurify from 'dompurify';
import { api } from './api';

export type Category = { id: string; name: string };
export type Article = {
  id: string;
  slug: string;
  title: string;
  excerpt: string;
  author: string;
  date: string;
  status: 'draft' | 'published';
  body: string;
  image: string;
  alt: string;
  categoryIds: string[];
};
export type BlogContent = { articles: Article[]; categories: Category[] };

const MAX_IMAGE = 5 * 1024 * 1024;

export function cleanArticle(html: string) {
  return DOMPurify.sanitize(html, {
    ALLOWED_TAGS: ['p', 'div', 'br', 'h2', 'h3', 'h4', 'strong', 'b', 'em', 'i', 'ul', 'ol', 'li', 'a', 'blockquote', 'span', 'sub', 'sup', 'hr'],
    ALLOWED_ATTR: ['href', 'title'],
    ALLOW_DATA_ATTR: false,
    ALLOW_ARIA_ATTR: false,
  });
}

function imageAllowed(image: string) {
  const match = /^data:image\/(jpeg|png|webp);base64,([A-Za-z0-9+/]+={0,2})$/.exec(image);
  if (!match) return false;
  const [, type, data] = match;
  const padding = data.endsWith('==') ? 2 : data.endsWith('=') ? 1 : 0;
  if (data.length % 4 !== 0 || data.length / 4 * 3 - padding > MAX_IMAGE) return false;
  const bytes = atob(data.slice(0, 16));
  if (type === 'jpeg') return bytes.startsWith('\xff\xd8\xff');
  if (type === 'png') return bytes.startsWith('\x89PNG\r\n\x1a\n');
  return bytes.startsWith('RIFF') && bytes.slice(8, 12) === 'WEBP';
}

export async function readArticleImage(file: File): Promise<string> {
  if (file.size > MAX_IMAGE) throw new Error('Imaginea poate avea cel mult 5 MB.');
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    throw new Error('Alege o imagine JPG, PNG sau WebP.');
  }
  const image = await new Promise<string>((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result));
    reader.onerror = () => reject(new Error('Imaginea nu a putut fi citită.'));
    reader.readAsDataURL(file);
  });
  if (!imageAllowed(image)) throw new Error('Fișierul nu este o imagine JPG, PNG sau WebP validă.');
  const preview = new Image();
  preview.src = image;
  try {
    await preview.decode();
  } catch {
    throw new Error('Imaginea nu a putut fi deschisă.');
  }
  return image;
}

export function articleUrl(article: Article) {
  return '/blog/' + encodeURIComponent(article.slug);
}

export const BlogService = {
  async read(): Promise<BlogContent> {
    const [articles,categories] = await Promise.all([
      api<Article[]>('/blog/articles'), api<Category[]>('/blog/categories'),
    ]);
    return { articles,categories };
  },
  published(slug: string) {
    return api<Article>('/blog/articles/' + encodeURIComponent(slug));
  },
  readAdmin() {
    return api<BlogContent>('/admin/content');
  },
  async save(article: Article, creating: boolean) {
    let image = article.image;
    if (image.startsWith('data:')) {
      const delimiter = image.indexOf(',');
      const type = image.slice(5,delimiter - ';base64'.length);
      const bytes = Uint8Array.from(atob(image.slice(delimiter + 1)), char => char.charCodeAt(0));
      const file = new Blob([bytes],{ type });
      const upload = new FormData();
      upload.append('file',file,'imagine');
      image = (await api<{url:string}>('/admin/images','POST',upload)).url;
    }
    await api(creating ? '/admin/articles' : '/admin/articles/' + article.id,
      creating ? 'POST' : 'PUT',{ ...article,image });
  },
  async withdraw(id: string) {
    const article = (await this.readAdmin()).articles.find(item => item.id === id);
    if (article) await this.save({ ...article,status:'draft' },false);
  },
  remove(id: string) { return api('/admin/articles/' + id,'DELETE'); },
  saveCategory(category: Category, creating: boolean) {
    return api(creating ? '/admin/categories' : '/admin/categories/' + category.id,
      creating ? 'POST' : 'PUT',category);
  },
  async moveCategory(id: string,direction: -1 | 1) {
    const ids = (await this.readAdmin()).categories.map(category => category.id);
    const index = ids.indexOf(id);
    const next = index + direction;
    if (index < 0 || next < 0 || next >= ids.length) return;
    [ids[index],ids[next]] = [ids[next],ids[index]];
    await api('/admin/categories/order','PUT',{ ids });
  },
  removeCategory(id: string) { return api('/admin/categories/' + id,'DELETE'); },
  async exportJson() {
    return JSON.stringify(await api('/admin/content?portable=true'),null,2);
  },
  async importJson(raw: string) {
    let json;
    try { json = JSON.parse(raw); } catch { throw new Error('Fișierul nu este JSON valid.'); }
    await api('/admin/content','PUT',json);
  },
};
