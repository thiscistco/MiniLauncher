// Run against preview/server.py with puppeteer-core and @sparticuz/chromium installed.
const assert = require('assert');
const swipe = require('./swipe.cjs');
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
      const depth = () => page.$eval('.binder', e => [parseFloat(e.style.getPropertyValue('--thickness-left')), parseFloat(e.style.getPropertyValue('--thickness-right'))]);
      assert.deepEqual(await depth(), [.22, .62]);
      let previous = .2;
      for (let tab = 0; tab < 5; tab++) {
        await (await page.$$('.tabs .tab'))[tab].click();
        for (let spread = 0; spread < 5; spread++) {
          const [left, right] = await depth();
          const expected = .22 + .4 * (tab * 5 + spread) / 24;
          assert(Math.abs(left - expected) < .00001, `${tab}/${spread}: ${left} != ${expected}`);
          assert(Math.abs(left + right - .84) < .00001);
          assert(left > previous); previous = left;
          if (spread < 4) await swipe(page, true);
        }
      }
      assert.equal(await page.$$('.spread-navigation').then(v => v.length), 0);
      assert.deepEqual(await page.$$eval('.tab-ink-surface', es => es.map(e => getComputedStyle(e).outlineStyle)), ['none','none']);
      await page.waitForFunction(() => [...document.querySelectorAll('.book-thickness')].every(e => e.style.maskImage !== ''));
      assert.deepEqual(await page.$$eval('.book-thickness', es => es.map(e => getComputedStyle(e).pointerEvents)), ['none', 'none']);
      assert.deepEqual(errors, []);
      console.log(width, 'all tab/spread depths, clean page and ring masks passed');
      await page.close();
    }
  } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; });
