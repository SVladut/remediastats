import { chromium } from 'playwright';
import { existsSync } from 'node:fs';

export async function launchBrowser() {
  if (process.env.PLAYWRIGHT_EXECUTABLE) {
    return chromium.launch({ executablePath: process.env.PLAYWRIGHT_EXECUTABLE });
  }
  if (existsSync(chromium.executablePath())) return chromium.launch();
  if (process.platform === 'win32') {
    const edge = 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe';
    if (existsSync(edge)) return chromium.launch({ executablePath: edge });
  }
  return chromium.launch();
}

export async function fullPageScreenshot(page, path, { maps = false } = {}) {
  const viewport = page.viewportSize();
  try {
    if (maps && viewport) {
      // Chromium only paints Google Maps frames inside the viewport.
      const height = await page.evaluate(() => document.documentElement.scrollHeight);
      await page.setViewportSize({ width: viewport.width, height });
      const frames = await page.locator('iframe[src*="google.com/maps/embed"]').all();
      await Promise.all(frames.map(async (frame) => {
        await frame.contentFrame().locator('.gm-style').first().waitFor({ timeout: 6000 }).catch(() => {});
      }));
      await page.waitForTimeout(750);
    }
    await page.screenshot({ path, fullPage: true, animations: 'disabled', timeout: 25000 });
  } finally {
    if (maps && viewport) await page.setViewportSize(viewport);
  }
}
