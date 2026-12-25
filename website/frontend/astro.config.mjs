import { defineConfig } from 'astro/config';

export default defineConfig({
  site: 'https://www.farmaciaremedia.ro',
  output: 'static',
  trailingSlash: 'never',
  devToolbar: { enabled: false },
  vite: { build: { assetsInlineLimit: 0 } },
  server: { host: true },
});
