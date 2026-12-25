// Run against preview/server.py with puppeteer-core and @sparticuz/chromium installed.
const assert = require('assert');
const puppeteer = require('puppeteer-core');
const chromium = require('@sparticuz/chromium').default;

(async () => {
  const browser = await puppeteer.launch({ args: chromium.args, executablePath: await chromium.executablePath(), headless: true });
  try {
    const page = await browser.newPage(), errors = [];
    page.on('pageerror', e => errors.push(e.message));
    page.on('dialog', dialog => dialog.accept('4'));
    await page.setViewport({ width: 1024, height: 900 });
    await page.emulateMediaFeatures([{ name: 'prefers-reduced-motion', value: 'reduce' }]);
    await page.goto(process.env.PREVIEW_URL || 'http://127.0.0.1:8001/', { waitUntil: 'domcontentloaded' });
    await page.evaluate(() => localStorage.clear());
    await page.reload({ waitUntil: 'domcontentloaded' });
    await page.click('.tab');
    await page.waitForSelector('.tab-ink-surface:not([hidden])');
    await page.evaluate(() => insertPreviewPageObject(1));
    assert.equal(await page.$$eval('.tab-ink-surface', es => es[1].querySelectorAll('td').length), 16);
    await page.evaluate(() => insertPreviewPageObject(2));
    const count = () => page.$$eval('.tab-ink-surface', es => es[1].querySelectorAll('.tab-page-object').length);
    assert.equal(await count(), 2);
    await page.click('.spread-navigation button:last-child');
    assert.equal(await count(), 0);
    await page.click('.spread-navigation button:first-child');
    assert.equal(await count(), 2);
    await page.reload({ waitUntil: 'domcontentloaded' });
    await page.click('.tab');
    assert.equal(await count(), 2);
    assert.deepEqual(errors, []);
    console.log('table/graph per-page persistence passed');
  } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; });
