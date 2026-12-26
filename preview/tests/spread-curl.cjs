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
      await page.goto(process.env.PREVIEW_URL || 'http://127.0.0.1:8001/', { waitUntil: 'domcontentloaded' });
      await page.evaluate(() => localStorage.clear());
      await page.reload({ waitUntil: 'domcontentloaded' });
      await page.click('.tab');
      await page.waitForFunction(() => document.querySelector('.tab.is-active') && !document.querySelector('.page-curl-layer'));
      const corners = await page.$$eval('.binder-paper', es => es.map(e => {
        const s=getComputedStyle(e); return [s.borderTopLeftRadius,s.borderTopRightRadius,s.borderBottomLeftRadius,s.borderBottomRightRadius];
      }));
      assert.equal(corners[0][0],corners[1][1]);assert.equal(corners[0][2],corners[1][3]);
      const surface=await page.$eval('.tab-ink-surface', e=>e.getBoundingClientRect().toJSON());
      await page.mouse.move(surface.left+surface.width*.3,surface.top+surface.height*.3);
      await page.mouse.down();await page.mouse.move(surface.left+surface.width*.5,surface.top+surface.height*.4,{steps:5});await page.mouse.up();
      const number=()=>page.$eval('.binder > .page--left .page-number',e=>e.textContent);
      const count=()=>page.$eval('.binder > .page--left .tab-ink-surface',e=>e.querySelectorAll('polyline').length);
      async function start(forward, distance) {
        const rect=await page.$eval(forward?'.binder > .page--right':'.binder > .page--left',e=>e.getBoundingClientRect().toJSON());
        const x=rect.left+rect.width*(forward?.75:.25),y=rect.top+5;
        await page.mouse.move(x,y);await page.mouse.down();await page.mouse.move(x+(forward?-distance:distance),y,{steps:6});
        await page.waitForSelector('.page-curl-layer');
        assert.equal(await page.$$eval('.page-turn-tab',es=>es.length),0,'ordinary spread must not move a divider tab');
        assert.equal(await page.$eval('.spread-stationary .page-number',e=>e.textContent),forward?'01':'04');
        assert.notEqual(await page.$eval('.page-curl-front',e=>getComputedStyle(e).clipPath),'none');
      }
      await start(true,20); await page.mouse.up();
      await page.waitForFunction(()=>!document.querySelector('.page-curl-layer'));
      assert.equal(await number(),'01');assert.equal(await count(),1);
      await start(true,75); await page.mouse.up();
      await page.waitForFunction(()=>!document.querySelector('.page-curl-layer'));
      assert.equal(await number(),'03');assert.equal(await count(),0);
      await start(false,75); await page.mouse.up();
      await page.waitForFunction(()=>!document.querySelector('.page-curl-layer'));
      assert.equal(await number(),'01');assert.equal(await count(),1);
      assert.deepEqual(errors, []);
      console.log(width,'spread curl follows swipe, cancels, returns and preserves ink; corners match');
      await page.close();
    }
  } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode=1; });
