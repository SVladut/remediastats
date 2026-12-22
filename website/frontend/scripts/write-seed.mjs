import { mkdir, readFile, writeFile } from 'node:fs/promises';

const load = async path => JSON.parse(await readFile(path,'utf8'));
const listing = await load('content/blog.json');
const topics = await load('content/topics.json');
const images = await load('src/data/image-variants.json');
const slugs = ['lacrimi-artificiale','dieta-in-artroza','fasceita-necrozanta','holter-de-tensiune','acid-uric'];
const articles = await Promise.all(listing.cards.map(async (card,index) => {
  const source = await load('content/' + slugs[index] + '.json');
  return {
    id: card.id, slug: source.key, title: card.title, excerpt: card.excerpt,
    body: source.body, image: images[card.image.src].variants.at(-1).path, alt: card.image.alt || card.title,
    categoryIds: [topics.dieta.includes(card.id) ? 'dieta' : 'sanatate'],
    author: card.author, date: card.date.split('/').reverse().join('-'), status: 'published',
  };
}));
await mkdir('.build',{ recursive:true });
await writeFile('.build/blog.json',JSON.stringify({
  version: 1, articles,
  categories: [{ id:'sanatate',name:'Sănătate' },{ id:'dieta',name:'Dietă' }],
}));
