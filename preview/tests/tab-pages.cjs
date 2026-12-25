// Run against preview/server.py with puppeteer-core and @sparticuz/chromium installed.
const assert = require('assert');
const puppeteer = require('puppeteer-core');
const chromium = require('@sparticuz/chromium').default;

(async () => {
  const browser = await puppeteer.launch({ args: chromium.args, executablePath: await chromium.executablePath(), headless: true });
  try {
    for (const width of [800, 1024, 1440]) {
      const page = await browser.newPage();
      const errors = [];
      page.on('pageerror', e => errors.push(e.message));
      await page.setViewport({ width, height: 900 });
      await page.emulateMediaFeatures([{ name: 'prefers-reduced-motion', value: 'reduce' }]);
      const url = process.env.PREVIEW_URL || 'http://127.0.0.1:8001/';
      await page.goto(url, { waitUntil: 'domcontentloaded' });
      await page.evaluate(() => localStorage.clear());
      await page.reload({ waitUntil: 'domcontentloaded' });
      await page.click('.tab');
      await page.waitForSelector('.tab-ink-surface:not([hidden])');
      const counts = () => page.$$eval('.tab-ink-surface', es => es.map(e => e.querySelectorAll('polyline').length));
      async function stroke(side) {
        const r = await page.$$eval('.tab-ink-surface', (es, i) => es[i].getBoundingClientRect().toJSON(), side);
        await page.mouse.move(r.left + r.width * .3, r.top + r.height * .3);
        await page.mouse.down();
        await page.mouse.move(r.left + r.width * .6, r.top + r.height * .4, { steps: 10 });
        await page.mouse.up();
      }
      for (let spread = 0; spread < 5; spread++) {
        assert.deepEqual(await counts(), [0, 0]);
        await stroke(0); await stroke(1);
        assert.deepEqual(await counts(), [1, 1]);
        if (spread < 4) await page.click('.spread-navigation button:last-child');
      }
      assert(await page.$eval('.spread-navigation button:last-child', e => e.disabled));
      for (let spread = 4; spread > 0; spread--) {
        await page.click('.spread-navigation button:first-child');
        assert.deepEqual(await counts(), [1, 1]);
      }
      await page.reload({ waitUntil: 'domcontentloaded' });
      await page.click('.tab');
      assert.deepEqual(await counts(), [1, 1]);
      await page.click('.tab:nth-of-type(2)');
      assert.deepEqual(await counts(), [0, 0]);
      await page.click('.tab-add');
      await page.reload({ waitUntil: 'domcontentloaded' });
      assert.equal(await page.$$eval('.tab[data-custom=true]', es => es.length), 1);
      assert.deepEqual(errors, []);
      console.log(width, 'all ten pages, tab isolation, reload and custom tab passed');
      await page.close();
    }
  } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; });
