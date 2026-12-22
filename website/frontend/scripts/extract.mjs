import { mkdir, writeFile } from 'node:fs/promises';
import { extname, posix } from 'node:path';
import { launchBrowser, fullPageScreenshot } from './browser.mjs';
import { origin, pages, sourceUrl, widths } from './source-pages.mjs';

const missing = '[DE COMPLETAT]';
const issues = [];
const folders = ['content', 'public/images', 'reference'];
await Promise.all(folders.map((folder) => mkdir(folder, { recursive: true })));

const properties = [
  'display', 'visibility', 'position', 'flexDirection', 'flexWrap', 'justifyContent',
  'alignItems', 'gap', 'gridTemplateColumns', 'color', 'backgroundColor',
  'backgroundImage', 'fontFamily', 'fontSize', 'fontWeight', 'lineHeight',
  'letterSpacing', 'textAlign', 'textDecoration', 'width', 'height', 'maxWidth',
  'margin', 'padding', 'border', 'borderRadius', 'boxShadow', 'opacity',
  'objectFit', 'transition', 'animation', 'transform', 'overflow',
];
const selectors = [
  'body', '#top', 'header', '#logo', '#logo img', '#menu', '#menu .navbar-toggler',
  '#menu .navbar-collapse', '#menu li.av a', '#menu li.av a:hover', '.container',
  '#content', '#content h1', '#content h2', '#content h3', '#content p',
  '#content ul', '.breadcrumb', '.breadcrumb a', '.btn-primary',
  '.list-group-item', '.list-group-item.active', '.img-thumbnail', '#content h2 a',
  '.carousel', '.carousel-item', '.carousel-item img', '.carousel-control-next',
  '.carousel-indicators', '.carousel-indicators button', '.con', '.cont',
  '.con .text', '.con .image', '.con img', '.cont .text', '.cont .image', '.cont img',
  '.images', '.images img', '#locationSelect', '#schedule', '.image-container',
  '.image-container img', '.card', '.card-body', '.location', '.info-row',
  '.media-row', '.media-row img', '.media-row iframe', 'fieldset', 'legend',
  '.form-control', '.col-form-label', 'footer', 'footer .container', 'footer h5',
  'footer ul', 'footer a', 'footer hr', 'footer p',
];

function writeJson(file, data) {
  return writeFile(file, JSON.stringify(data, null, 2) + '\n', 'utf8');
}

async function open(page, url) {
  for (let attempt = 0; attempt < 2; attempt++) {
    try {
      const response = await page.goto(url, { waitUntil: 'domcontentloaded', timeout: 25000 });
      if (!response?.ok()) throw new Error(`HTTP ${response?.status() ?? '?'}`);
      await page.locator('#content').waitFor({ state: 'attached', timeout: 6000 });
      return;
    } catch (error) {
      if (attempt === 1) throw error;
    }
  }
}

async function rendered(page, kind) {
  return page.evaluate(({ kind, missing }) => {
    const root = document.querySelector('#content');
    const pick = (node) => node?.innerText.trim() || missing;
    const absolute = (url) => new URL(url, document.baseURI).href;
    const image = (node) => node ? { src: absolute(node.getAttribute('src')), alt: node.alt } : null;
    const html = (elements) => Array.from(elements, (element) => {
      const clone = element.cloneNode(true);
      clone.querySelectorAll('script, style, title, meta').forEach((node) => node.remove());
      clone.querySelectorAll('a[href], img[src]').forEach((node) => {
        const attribute = node.tagName === 'A' ? 'href' : 'src';
        node.setAttribute(attribute, absolute(node.getAttribute(attribute)));
      });
      return clone.outerHTML;
    }).join('\n');

    const model = {
      title: pick(root.querySelector('h1')),
      documentTitle: document.title,
      description: document.querySelector('meta[name=description]')?.content || '',
      visibleText: root.innerText.trim(),
      images: Array.from(document.images, image).filter(Boolean),
      icon: document.querySelector('link[rel=icon]')?.href,
      links: Array.from(root.querySelectorAll('a[href]'), (link) => ({ href: link.href, text: link.innerText.trim() })),
      breadcrumbs: Array.from(document.querySelectorAll('.breadcrumb li'), (crumb) => crumb.innerText.trim()).filter(Boolean),
      footer: {
        text: document.querySelector('footer')?.innerText.trim(),
        copyright: document.querySelector('footer p')?.innerText.replace(/\s+/g, ' ').trim(),
        author: document.querySelector('footer p a')?.href,
      },
    };
    if (kind === 'home') {
      const sections = root.querySelectorAll('.con, .cont');
      const galleries = root.querySelectorAll('.images');
      const posts = Array.from(root.querySelectorAll('.image-container a'), (link) => ({ ...image(link.querySelector('img')), href: link.href }));
      const head = root.querySelector('.con h1');
      const network = Array.from(root.querySelectorAll('h1')).find((heading) => heading.textContent.includes('Rețele'));
      const schedule = root.querySelector('#locationSelect');
      return {
        ...model,
        slides: Array.from(root.querySelectorAll('.carousel-item img'), image),
        about: {
          title: pick(head),
          body: html(sections[0].querySelectorAll('.text p')),
          image: image(sections[0].querySelector('img')),
          values: html([sections[0].nextElementSibling, sections[0].nextElementSibling.nextElementSibling]),
          gallery: Array.from(galleries[0].querySelectorAll('img'), image),
        },
        schedule: { title: pick(schedule.previousElementSibling.previousElementSibling), label: pick(schedule.previousElementSibling), options: [] },
        network: { title: pick(network), body: html([network.nextElementSibling]) },
        medicine: {
          title: pick(sections[1].querySelector('h1')),
          body: html(sections[1].querySelectorAll('.text p')),
          image: image(sections[1].querySelector('img')),
          gallery: Array.from(galleries[1].querySelectorAll('img'), image),
        },
        posts: { title: pick(posts.length ? root.querySelector('.image-container').parentElement.previousElementSibling : null), items: posts },
      };
    }
    if (kind === 'contact') {
      const form = root.querySelector('form');
      return {
        ...model,
        form: {
          title: pick(form.querySelector('legend')),
          labels: Array.from(form.querySelectorAll('label'), pick),
          submit: pick(form.querySelector('button[type=submit]')),
        },
      };
    }
    if (kind === 'blog') {
      const cards = Array.from(root.querySelectorAll('h2 a'), (link) => {
        const card = link.closest('.mb-3');
        const labels = card.querySelectorAll('.list-inline-item');
        return {
          id: new URL(link.href).searchParams.get('article_id'),
          title: pick(link),
          image: image(card.querySelector('img')),
          author: pick(labels[0].querySelector('a')),
          authorLabel: labels[0].firstChild.textContent.trim(),
          date: pick(labels[1]),
          excerpt: pick(card.querySelector('p')),
          readMore: pick(card.querySelector('.btn')),
        };
      });
      return { ...model, cards };
    }
    if (kind === 'article') {
      const feature = root.querySelector(':scope > img');
      const byline = feature?.nextElementSibling;
      const body = byline?.nextElementSibling;
      return {
        ...model,
        image: image(feature),
        author: pick(byline?.querySelector('a')),
        authorLabel: byline?.firstChild?.textContent.trim() || missing,
        date: byline?.innerText.match(/\d{2}\/\d{2}\/\d{4}/)?.[0] || missing,
        body: body ? html(body.children) : `<p>${missing}</p>`,
        bodyText: pick(body),
      };
    }
    const body = Array.from(root.children).filter((node) => !['H1', 'SCRIPT', 'STYLE'].includes(node.tagName));
    return { ...model, body: html(body), bodyText: body.map((node) => node.innerText).join('\n').trim() };
  }, { kind, missing });
}

async function locations(page, kind) {
  if (kind === 'home') {
    const select = page.locator('#locationSelect');
    const options = await select.locator('option').evaluateAll((nodes) => nodes.map(({ value, text }) => ({ id: value, name: text })));
    for (const option of options) {
      await select.selectOption(option.id);
      option.lines = (await page.locator('#schedule').innerText()).trim().split('\n');
    }
    await select.selectOption(options[0].id);
    return options;
  }
  const result = [];
  for (const id of ['loc1', 'loc2', 'loc3', 'loc4']) {
    const link = page.locator(`footer a[href$="#${id}"]`);
    const href = await link.getAttribute('href');
    await link.click();
    await page.waitForURL((url) => url.hash === `#${id}`, { waitUntil: 'domcontentloaded' });
    const block = page.locator(`#${id}`);
    await block.waitFor();
    const record = await block.evaluate((node) => {
      const [phone, address] = node.querySelector('.contact').innerText.trim().split('\n').slice(1);
      const photo = node.querySelector('img');
      return {
        name: node.querySelector('h2').innerText.trim(),
        program: node.querySelector('.program').innerText.trim().split('\n'),
        contact: node.querySelector('.contact').innerText.trim().split('\n'),
        phone,
        address,
        image: { src: photo.src, alt: photo.alt },
        map: node.querySelector('iframe').src,
      };
    });
    result.push({ id, href, ...record });
  }
  return result;
}

async function computed(page) {
  return page.evaluate(({ selectors, properties }) => {
    const result = {};
    for (const selector of selectors) {
      const element = document.querySelector(selector);
      if (!element) continue;
      const style = getComputedStyle(element);
      const rect = element.getBoundingClientRect();
      result[selector] = {
        box: { x: rect.x, y: rect.y + scrollY, width: rect.width, height: rect.height },
        ...Object.fromEntries(properties.map((property) => [property, style[property]])),
      };
    }
    return result;
  }, { selectors, properties });
}

async function behavior(page) {
  const active = page.locator('.carousel-item.active img');
  const image = () => active.getAttribute('src');
  await page.locator('.carousel').evaluate((node) => window.bootstrap?.Carousel.getInstance(node)?.pause());
  const initial = await image();
  await page.locator('.carousel-control-next').evaluate((button) => button.click());
  await page.waitForFunction((initial) => {
    const activeSlide = document.querySelector('.carousel-item.active img');
    return activeSlide && activeSlide.getAttribute('src') !== initial;
  }, initial);
  const next = await image();
  await page.locator('.carousel-control-prev').evaluate((button) => button.click());
  await page.waitForFunction((next) => {
    const activeSlide = document.querySelector('.carousel-item.active img');
    return activeSlide && activeSlide.getAttribute('src') !== next;
  }, next);
  const previous = await image();
  const configuration = await page.locator('.carousel').evaluate((node) => {
    const carousel = window.bootstrap?.Carousel.getInstance(node);
    return {
      interval: carousel?._config?.interval,
      wrap: carousel?._config?.wrap,
      keyboard: carousel?._config?.keyboard,
      pause: carousel?._config?.pause,
      touch: carousel?._config?.touch,
    };
  });
  return { initial, next, previous, configuration };
}

const browser = await launchBrowser();
const context = await browser.newContext({ locale: 'ro-RO', deviceScaleFactor: 1 });
const failedImages = new Set();
const imageRequests = new Set();
context.on('response', (response) => {
  if (response.request().resourceType() === 'image' && response.url().startsWith(`${origin}/`)) {
    imageRequests.add(response.url());
    if (!response.ok() && response.status() !== 304) failedImages.add(response.url());
  }
});

async function capture(definition) {
  const page = await context.newPage();
  page.setDefaultTimeout(7500);
  await page.setViewportSize({ width: widths[0], height: 900 });
  let model;
  try {
    await open(page, definition.url);
    model = await rendered(page, definition.kind);
    for (const width of widths) {
      await page.setViewportSize({ width, height: 900 });
      await page.evaluate(async () => {
        document.querySelectorAll('#content img, #content iframe').forEach((node) => { node.loading = 'eager'; });
        await Promise.race([
          Promise.allSettled([...Array.from(document.images, (image) => image.decode()), document.fonts.ready]),
          new Promise((resolve) => setTimeout(resolve, 3500)),
        ]);
      });
      if (definition.kind === 'home') {
        await page.evaluate(() => {
          const slider = window.bootstrap?.Carousel.getInstance(document.querySelector('.carousel'));
          slider?.pause();
          slider?.to(0);
        });
        await page.waitForFunction(() => document.querySelector('.carousel-item')?.classList.contains('active'));
      }
      const styles = await computed(page);
      await writeJson(`reference/${definition.key}-${width}.json`, styles);
      await fullPageScreenshot(page, `reference/${definition.key}-${width}.png`, { maps: definition.kind === 'contact' });
    }
    if (definition.kind === 'home') {
      model.schedule.options = await locations(page, 'home');
      const toggle = page.locator('#menu button.navbar-toggler');
      const menu = {};
      if (await toggle.isVisible()) {
        menu.closed = await toggle.getAttribute('aria-expanded');
        await toggle.click();
        await page.waitForFunction(() => document.querySelector('#menu .navbar-collapse')?.classList.contains('show'));
        menu.open = await toggle.getAttribute('aria-expanded');
        menu.links = await page.locator('#menu li.av a').allTextContents();
        await toggle.click();
        menu.reclosed = await toggle.getAttribute('aria-expanded');
      }
      await page.setViewportSize({ width: widths[0], height: 900 });
      model.behavior = { menu, slider: await behavior(page) };
      await writeJson('reference/interactive.json', model.behavior);
    }
    if (definition.kind === 'contact') {
      model.locations = await locations(page, 'contact');
    }
    await writeJson(`content/${definition.key}.json`, { ...definition, ...model });
    const extractedBody = model.body || [model.about?.body, model.about?.values, model.network?.body, model.medicine?.body].filter(Boolean).join('\n');
    if (extractedBody) await writeFile(`content/${definition.key}.html`, extractedBody + '\n', 'utf8');
    console.log(`Extras: ${definition.path}`);
    return model;
  } catch (error) {
    issues.push({ item: definition.path, reason: error.message, marker: missing });
    console.error(`${definition.path}: ${error.message}`);
    const previous = model ?? await rendered(page, definition.kind).catch(() => ({}));
    model = { title: missing, body: `<p>${missing}</p>`, ...previous, extraction: missing };
    await writeJson(`content/${definition.key}.json`, { ...definition, ...model });
    return model;
  } finally {
    await page.close();
  }
}

async function extractTopics() {
  const result = {};
  const page = await context.newPage();
  try {
    for (const [topic, id] of Object.entries({ sanatate: '4', dieta: '5' })) {
      await open(page, sourceUrl('cms/blog', { topic_id: id }));
      result[topic] = await page.locator('#content h2 a').evaluateAll((links) => links.map((link) => new URL(link.href).searchParams.get('article_id')));
    }
    await writeJson('content/topics.json', result);
  } catch (error) {
    issues.push({ item: 'Filtrele blogului', reason: error.message, marker: missing });
    await writeJson('content/topics.json', { ...result, extraction: missing });
  } finally {
    await page.close();
  }
}

async function fetchImage(url) {
  const response = await context.request.get(url, { timeout: 15000 });
  try {
    if (response.ok() && response.headers()['content-type']?.startsWith('image/')) return await response.body();
    return null;
  } finally {
    await response.dispose();
  }
}

const originalUrl = (url) => url.replace('/image/cache/', '/image/').replace(/-\d+x\d+(?=\.[a-z]+$)/i, '');
const localAsset = (url) => {
  const name = decodeURIComponent(new URL(url).pathname.replace(/^\/image\//, ''));
  return `/images/${name.split('/').map((part) => part.replaceAll(' ', '-')).join('/')}`;
};

async function download(url) {
  const original = originalUrl(url);
  const result = { source: url, original };
  try {
    const displayed = await fetchImage(url);
    if (!displayed) throw new Error('imaginea afișată nu a putut fi descărcată');
    result.display = localAsset(url);
    await mkdir(posix.dirname(`public${result.display}`), { recursive: true });
    await writeFile(`public${result.display}`, displayed);
    if (original === url) {
      result.originalFile = result.display;
    } else {
      let full = await fetchImage(original);
      if (!full && extname(original) === '.webp') {
        for (const extension of ['.jpg', '.jpeg', '.png']) {
          const alternate = original.replace(/\.webp$/, extension);
          full = await fetchImage(alternate);
          if (full) {
            result.original = alternate;
            break;
          }
        }
      }
      if (!full) {
        issues.push({ item: original, reason: 'Disponibilă numai varianta afișată de sursă.', marker: missing });
      } else {
        result.originalFile = localAsset(result.original);
        await mkdir(posix.dirname(`public${result.originalFile}`), { recursive: true });
        await writeFile(`public${result.originalFile}`, full);
      }
    }
  } catch (error) {
    issues.push({ item: url, reason: error.message, marker: missing });
  }
  return [url, result];
}

try {
  const models = [];
  for (let index = 0; index < pages.length; index += 3) {
    models.push(...await Promise.all(pages.slice(index, index + 3).map(capture)));
  }
  await extractTopics();
  const assets = new Set([
    ...imageRequests,
    ...models.flatMap((model) => [...(model.images || []).map((image) => image.src), model.icon].filter(Boolean)),
  ].filter((url) => url.startsWith(`${origin}/image/`)));
  const manifest = [];
  const urls = [...assets].sort();
  for (let index = 0; index < urls.length; index += 6) {
    manifest.push(...await Promise.all(urls.slice(index, index + 6).map(download)));
  }
  await writeJson('content/images.json', Object.fromEntries(manifest));
  await writeJson('content/extraction.json', { issues, failedImages: [...failedImages], captured: models.length, widths });
  console.log(`${manifest.length} imagini de pe domeniul farmaciei, ${issues.length} marcaje.`);
  if (issues.some((issue) => issue.item.startsWith('/'))) process.exitCode = 1;
} finally {
  await browser.close();
}
