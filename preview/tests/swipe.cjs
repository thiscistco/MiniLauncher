// Swipe in the page's upper margin, outside the ink grid and header controls.
module.exports = async function swipe(page, forward) {
  const rect = await page.$eval(forward ? '.page--right' : '.page--left', e => e.getBoundingClientRect().toJSON());
  const x = rect.left + rect.width * (forward ? .75 : .25), y = rect.top + 5;
  await page.mouse.move(x, y);
  await page.mouse.down();
  await page.mouse.move(x + (forward ? -60 : 60), y, { steps: 5 });
  await page.mouse.up();
};
