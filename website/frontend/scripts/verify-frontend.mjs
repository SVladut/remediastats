import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { launchBrowser } from './browser.mjs';

const base = process.env.REMEDIA_TEST_BASE;
const password = process.env.REMEDIA_TEST_PASSWORD;
assert.ok(base && password,'Rulează node scripts/check.mjs din rădăcina proiectului.');

const browser = await launchBrowser();
try {
  const context = await browser.newContext();
  // Simulate HTTP access from a second device, where randomUUID is unavailable.
  await context.addInitScript(() => {
    Object.defineProperty(crypto,'randomUUID',{ value:undefined });
  });
  await context.route('https://www.google.com/**',route => route.abort());
  const admin = await context.newPage();
  const site = await context.newPage();
  admin.setDefaultTimeout(12000);
  site.setDefaultTimeout(12000);

  await admin.goto(base + '/admin');
  assert.match(await admin.locator('meta[name=robots]').getAttribute('content'),/noindex/);
  assert.equal((await admin.request.get(base + '/api/v1/admin/content')).status(),401);
  await admin.getByLabel('Parolă',{exact:true}).fill(password);
  await admin.getByRole('button',{name:'Intră în panou'}).click();
  await admin.locator('#stats-results').waitFor();
  await admin.reload();
  await admin.locator('#stats-results').waitFor();

  await site.goto(base);
  await site.getByRole('button',{name:'Refuză'}).click();
  await site.locator('.cookie-banner').waitFor({state:'hidden'});
  assert.equal(await site.locator('a[href="/admin"]').count(),0);
  assert.equal(await site.evaluate(() => localStorage.getItem('remedia-analytics-visitor')),null);
  await site.getByRole('button',{name:'Preferințe cookie-uri'}).click();
  const [view] = await Promise.all([
    site.waitForResponse(response => response.url().endsWith('/analytics/events')),
    site.getByRole('button',{name:'Acceptă statisticile'}).click(),
  ]);
  assert.equal(view.status(),204,await view.text());
  await site.locator('#locatie').selectOption({ label: 'Ungureni' });
  const ungureni = site.locator('[data-schedule=loc5]:visible');
  assert.equal(await ungureni.locator('.map-link').getAttribute('href'),'/farmacii#ungureni');
  await site.evaluate(() => window.addEventListener('click',event => {
    if (event.target.closest('a[href^="tel:"]')) event.preventDefault();
  }));
  const [call] = await Promise.all([
    site.waitForResponse(response => response.url().endsWith('/analytics/events')),
    ungureni.locator('a[href="tel:0785552755"]').click(),
  ]);
  assert.equal(call.status(),204,await call.text());
  await admin.locator('#stats-range').selectOption('today');
  await admin.locator('[data-metric=callers]').getByText('1',{exact:true}).waitFor();
  await admin.locator('#stats-pharmacies tr[data-id=loc5] td').first().getByText('1',{exact:true}).waitFor();
  for (const width of [390,768,1440]) {
    await admin.setViewportSize({width,height:900});
    assert.ok(await admin.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
  }

  await site.goto(base + '/farmacii#formular');
  await site.locator('#nume').fill('Contact de verificare');
  await site.locator('#email').fill('verificare@example.org');
  await site.locator('#mesaj').fill('Acesta este un mesaj de verificare.');
  await site.locator('.contact-form button[type=submit]').click();
  await site.getByText('Mesajul a fost înregistrat.').waitFor();
  await admin.getByRole('button',{name:'Mesaje',exact:true}).click();
  await admin.getByText('Contact de verificare').waitFor();
  admin.once('dialog',dialog => dialog.accept());
  await admin.getByRole('button',{name:'Șterge mesajul de la Contact de verificare'}).click();
  await admin.getByText('Nu există mesaje.').waitFor();

  await admin.getByRole('button',{name:'Categorii',exact:true}).click();
  await admin.getByLabel('Categorie nouă').fill('Noutăți');
  await admin.getByRole('button',{name:'Adaugă',exact:true}).click();
  const category = admin.locator('.category-row').filter({hasText:'Noutăți'});
  await category.getByRole('button',{name:'Mută mai sus categoria Noutăți'}).click();
  await admin.getByText('Ordinea categoriilor a fost actualizată.').waitFor();

  await admin.getByRole('button',{name:'Articole',exact:true}).click();
  await admin.getByText('5 articole',{exact:true}).waitFor();
  await admin.getByRole('button',{name:'Articol nou'}).click();
  const editor = admin.locator('#editor-dialog');
  await editor.getByLabel('Titlu',{exact:true}).fill('Articol de verificare');
  await editor.getByLabel('Autor',{exact:true}).fill('Redacția Remedia');
  await editor.getByRole('checkbox',{name:'Noutăți'}).check();
  await editor.locator('input[type=file]').setInputFiles('public/images/echipa-remedia.webp');
  await editor.locator('#image-preview').waitFor();
  await editor.getByLabel('Text alternativ').fill('Echipa Remedia');
  await editor.getByRole('textbox',{name:'Textul articolului'}).fill('Acesta este textul articolului de verificare.');
  await editor.getByRole('button',{name:'Previzualizează'}).click();
  const preview = admin.locator('#preview-dialog');
  await preview.getByRole('heading',{name:'Articol de verificare'}).waitFor();
  await preview.getByRole('button',{name:'Închide'}).click();
  await editor.getByRole('button',{name:'Salvează ciorna'}).click();
  try { await editor.waitFor({state:'hidden'}); }
  catch (error) { throw new Error(await editor.locator('#editor-status').innerText(),{cause:error}); }
  const row = admin.locator('.admin-article').filter({hasText:'Articol de verificare'});
  await admin.getByLabel('Stare',{exact:true}).selectOption('draft');
  await row.waitFor();

  await site.goto(base + '/blog');
  await site.getByRole('link',{name:'Dietă',exact:true}).click();
  assert.equal(await site.locator('.blog-card').count(),1);
  await row.getByRole('button',{name:'Editează'}).click();
  await editor.getByRole('button',{name:'Publică',exact:true}).click();
  await editor.waitFor({state:'hidden'});
  await site.reload();
  await site.getByRole('link',{name:'Noutăți',exact:true}).click();
  const publicLink = site.getByRole('link',{name:'Articol de verificare',exact:true});
  const href = await publicLink.getAttribute('href');
  await publicLink.click();
  await site.getByRole('heading',{name:'Articol de verificare'}).waitFor();
  const html = await (await site.request.get(base + href)).text();
  assert.match(html,/<title>Articol de verificare \| Farmacia Remedia<\/title>/);
  assert.ok(html.includes('Acesta este textul articolului de verificare.'));
  assert.ok((await (await site.request.get(base + '/sitemap.xml')).text()).includes(href));

  await admin.getByLabel('Stare',{exact:true}).selectOption('published');
  await row.getByRole('button',{name:'Editează'}).click();
  await editor.getByLabel('Titlu',{exact:true}).fill('Articol modificat');
  await editor.getByRole('button',{name:'Publică',exact:true}).click();
  await editor.waitFor({state:'hidden'});
  await site.reload();
  await site.getByRole('heading',{name:'Articol modificat'}).waitFor();
  const edited = admin.locator('.admin-article').filter({hasText:'Articol modificat'});
  await edited.getByRole('button',{name:'Editează'}).click();
  await editor.getByRole('button',{name:'Retrage'}).click();
  await editor.waitFor({state:'hidden'});
  assert.equal((await site.request.get(base + href)).status(),404);
  assert.ok(!(await (await site.request.get(base + '/sitemap.xml')).text()).includes(href));

  await admin.getByLabel('Stare',{exact:true}).selectOption('draft');
  const downloadWait = admin.waitForEvent('download');
  await admin.getByRole('button',{name:'Exportă JSON'}).click();
  const exported = await (await downloadWait).path();
  const portable = JSON.parse(await readFile(exported,'utf8'));
  assert.ok(portable.articles.every(article => article.image.startsWith('data:image/')));
  admin.once('dialog',dialog => dialog.accept());
  await edited.getByRole('button',{name:'Șterge'}).click();
  await edited.waitFor({state:'detached'});
  admin.once('dialog',dialog => dialog.accept());
  await admin.locator('#import-file').setInputFiles(exported);
  await edited.waitFor();
  await admin.getByRole('button',{name:'Delogare'}).click();
  await admin.getByRole('heading',{name:'Autentificare'}).waitFor();
  assert.equal((await admin.request.get(base + '/api/v1/admin/content')).status(),401);
  console.log('Playwright: sesiune, consimțământ, statistici, contact, categorii, blog, SEO și import/export verificate.');
} finally {
  await browser.close();
}
