// Run against preview/server.py with puppeteer-core and @sparticuz/chromium installed.
const assert = require('assert');
const puppeteer = require('puppeteer-core');
const chromium = require('@sparticuz/chromium').default;

(async () => {
  const browser = await puppeteer.launch({ args: chromium.args, executablePath: await chromium.executablePath(), headless: true });
  try {
    for (const width of [800, 1024, 1440]) {
      const page = await browser.newPage(), errors = [];
      page.on('pageerror', e => errors.push(e.message));
      await page.setViewport({ width, height: 900 });
      await page.emulateMediaFeatures([{ name: 'prefers-reduced-motion', value: 'reduce' }]);
      await page.goto(process.env.PREVIEW_URL || 'http://127.0.0.1:8001/', { waitUntil: 'domcontentloaded' });
      await page.evaluate(() => localStorage.clear());
      await page.reload({ waitUntil: 'domcontentloaded' });
      await page.click('.tab');
      const depth = () => page.$eval('.binder', e => [parseFloat(e.style.getPropertyValue('--thickness-left')), parseFloat(e.style.getPropertyValue('--thickness-right'))]);
      assert.deepEqual(await depth(), [.22, .62]);
      for (let i = 0; i < 4; i++) await page.click('.spread-navigation button:last-child');
      const last = await depth();
      assert(last[0] > .22 && last[1] < .62);
      await page.waitForFunction(() => [...document.querySelectorAll('.book-thickness')].every(e => e.style.maskImage !== ''));
      assert.deepEqual(await page.$$eval('.book-thickness', es => es.map(e => getComputedStyle(e).pointerEvents)), ['none', 'none']);
      assert.deepEqual(errors, []);
      console.log(width, 'page-stack depth and ring masks passed');
      await page.close();
    }
  } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; });
