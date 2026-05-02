import { defineConfig } from '@playwright/test';

/**
 * ╔══════════════════════════════════════════════════════════╗
 * ║   PLAYWRIGHT CONFIG — BOOKINGYA ATDD                     ║
 * ╠══════════════════════════════════════════════════════════╣
 * ║  Los tests de Playwright son de tipo API (REST).         ║
 * ║  No se necesita un navegador para la lógica de negocio,  ║
 * ║  pero se habilita un reporter HTML para evidencia visual. ║
 * ╚══════════════════════════════════════════════════════════╝
 */
export default defineConfig({
  testDir: './tests',
  timeout: 30_000,
  retries: 0,
  reporter: [
    ['list'],
    ['html', { outputFolder: 'playwright-report', open: 'never' }],
  ],
  use: {
    baseURL: 'http://localhost:8080',
    extraHTTPHeaders: {
      'Content-Type': 'application/json',
      'Accept':       'application/json',
    },
  },
  // Solo proyecto API — no necesita browsers para los tests de negocio
  projects: [
    {
      name: 'bookingya-api',
      use: {},
    },
  ],
});
