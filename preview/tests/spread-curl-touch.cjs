// Run against preview/server.py with puppeteer-core and @sparticuz/chromium installed.
const assert = require('assert');
const puppeteer = require('puppeteer-core');
const chromium = require('@sparticuz/chromium').default;
(async () => {
  const browser = await puppeteer.launch({ args: chromium.args, executablePath: await chromium.executablePath(), headless: true });
  try {
    const page = await browser.newPage(), errors = [];
    page.on('pageerror', e => errors.push(e.message));
    await page.setViewport({ width: 1024, height: 900, hasTouch: true });
    await page.goto(process.env.PREVIEW_URL || 'http://127.0.0.1:8001/', { waitUntil: 'domcontentloaded' });
    await page.evaluate(() => localStorage.clear());
    await page.reload({ waitUntil: 'domcontentloaded' });
    await page.click('.tab');
    await page.waitForFunction(() => document.querySelector('.tab.is-active') && !document.querySelector('.page-curl-layer'));
    const r = await page.$eval('.binder > .page--right', e => e.getBoundingClientRect().toJSON());
    const x = r.left + r.width * .75, y = r.top + 5, cdp = await page.createCDPSession();
    await cdp.send('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: [{ x, y }] });
    await cdp.send('Input.dispatchTouchEvent', { type: 'touchMove', touchPoints: [{ x: x - 65, y }] });
    await page.waitForSelector('.page-curl-layer');
    await cdp.send('Input.dispatchTouchEvent', { type: 'touchEnd', touchPoints: [] });
    await page.waitForFunction(() => !document.querySelector('.page-curl-layer'));
    assert.equal(await page.$eval('.binder > .page--left .page-number', e => e.textContent), '03');
    assert.deepEqual(errors, []);
    console.log('finger drag animates the spread and advances');
  } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; });
