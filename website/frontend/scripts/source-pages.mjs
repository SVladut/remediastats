export const origin = 'https://farmaciaremedia.ro';

export function sourceUrl(route, parameters = {}) {
  const url = new URL('/index.php', origin);
  url.search = new URLSearchParams({ language: 'ro-ro', route, ...parameters });
  return url.href;
}

export const articles = [
  { id: '7', slug: 'lacrimi-artificiale' },
  { id: '6', slug: 'dieta-in-artroza' },
  { id: '5', slug: 'fasceita-necrozanta' },
  { id: '4', slug: 'holter-de-tensiune' },
  { id: '3', slug: 'acid-uric' },
];

export const pages = [
  { key: 'acasa', path: '/', kind: 'home', url: origin + '/' },
  { key: 'despre-noi', path: '/despre-noi', kind: 'information', url: sourceUrl('information/information', { information_id: '1' }) },
  { key: 'farmacii', path: '/farmacii', kind: 'contact', url: sourceUrl('information/contact') },
  { key: 'blog', path: '/blog', kind: 'blog', url: sourceUrl('cms/blog') },
  ...articles.map(({ id, slug }) => ({ key: slug, path: `/blog/${slug}`, kind: 'article', url: sourceUrl('cms/blog.info', { article_id: id }) })),
  { key: 'confidentialitate', path: '/confidentialitate', kind: 'information', url: sourceUrl('information/information', { information_id: '3' }) },
  { key: 'termeni', path: '/termeni', kind: 'information', url: sourceUrl('information/information', { information_id: '2' }) },
];

export const widths = [1440, 768, 390];
