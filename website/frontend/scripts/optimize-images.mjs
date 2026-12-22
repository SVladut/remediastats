import { mkdir, readFile, writeFile } from 'node:fs/promises';
import { dirname } from 'node:path';
import sharp from 'sharp';

const sources = JSON.parse(await readFile('content/images.json', 'utf8'));
const images = {};
const batch = Object.entries(sources).filter(([, record]) => record.display);
for (let index = 0; index < batch.length; index += 5) {
  await Promise.all(batch.slice(index, index + 5).map(async ([url, { display, originalFile }]) => {
    // The old article thumbnails include wide transparent side borders.
    const source = `public${display.endsWith('-1140x380.webp') && originalFile ? originalFile : display}`;
    const { width, height } = await sharp(source).metadata();
    const widths = [...new Set([240, 400, 720, 1040, 1440].map((size) => Math.min(size, width)))];
    const stem = display.replace('/images/', '/images/optimized/');
    const variants = [];
    for (const size of widths) {
      const path = `${stem}-${size}.webp`;
      await mkdir(dirname(`public${path}`), { recursive: true });
      await sharp(source).resize({ width: size }).webp({ quality: 87 }).toFile(`public${path}`);
      variants.push({ path, width: size });
    }
    images[url] = { width, height, variants };
  }));
}
await writeFile('src/data/image-variants.json', JSON.stringify(images) + '\n');
