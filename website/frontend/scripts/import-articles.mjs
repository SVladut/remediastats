import { mkdir, readFile, writeFile } from 'node:fs/promises';
import { parseFragment, serializeOuter } from 'parse5';
import { articles } from './source-pages.mjs';

function stripSourceAttributes(node) {
  if (node.attrs) {
    node.attrs = node.attrs.filter(({ name }) => ['href', 'id', 'style', 'title', 'alt', 'src'].includes(name));
  }
  node.childNodes?.forEach(stripSourceAttributes);
}

function plainMarkdown(node) {
  if (node.nodeName === '#text') {
    return node.value.replace(/\s+/gu, ' ').replace(/[\\`*_[\]<>!&]/g, '\\$&');
  }
  if (node.tagName === 'strong' || node.tagName === 'b') {
    const text = node.childNodes.map(plainMarkdown).join('');
    return text ? text.replace(/^(\s*)(.*?)(\s*)$/u, '$1**$2**$3') : '';
  }
  return '';
}

function markdownBlock(node) {
  if (!node.tagName) return '';
  const children = node.childNodes || [];
  const simple = children.length && children.every((child) =>
    child.nodeName === '#text' || (
      ['b', 'strong'].includes(child.tagName) &&
      child.childNodes.every((part) => part.nodeName === '#text')
    )
  );
  const text = simple ? children.map(plainMarkdown).join('').trim() : '';
  if (text && !node.attrs.length) {
    if (/^h[2-6]$/.test(node.tagName)) return `${'#'.repeat(Number(node.tagName[1]))} ${text}`;
    if (node.tagName === 'p') return text.replace(/^(#|>|[-+*]\s|\d+\.\s)/, '\\$1');
  }
  return serializeOuter(node).replace(/\r?\n\s*/gu, ' ');
}

await mkdir('src/content/blog', { recursive: true });
for (const { id, slug } of articles) {
  const source = JSON.parse(await readFile(`content/${slug}.json`, 'utf8'));
  const document = parseFragment(source.body);
  document.childNodes.forEach(stripSourceAttributes);
  const frontmatter = {
    title: source.title,
    excerpt: source.bodyText.split('\n').find((line) => line.trim()) || '[DE COMPLETAT]',
    sourceId: id,
    author: source.author,
    authorLabel: source.authorLabel,
    date: source.date,
    image: source.image.src,
    alt: source.image.alt,
  };
  const header = Object.entries(frontmatter).map(([key, value]) => `${key}: ${JSON.stringify(value)}`).join('\n');
  const markdown = document.childNodes.map(markdownBlock).filter(Boolean).join('\n\n');
  await writeFile(`src/content/blog/${slug}.md`, `---\n${header}\n---\n\n${markdown}\n`, 'utf8');
}
