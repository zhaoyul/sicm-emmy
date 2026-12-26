// Run against a dedicated local course session, with Playwright and Chromium installed.
const {chromium} = require('playwright');
const assert = require('node:assert/strict');

async function check() {
  const port = Number(process.argv[2] || 7781);
  const base = 'http://127.0.0.1:' + port;
  const browser = await chromium.launch({headless: true,
    ...(process.env.EMMY_CHROME ? {executablePath: process.env.EMMY_CHROME} : {})});
  try {
    const page = await browser.newPage({viewport:{width:1120, height:820}});
    page.setDefaultTimeout(18000);
    const errors = [];
    page.on('pageerror', err => { errors.push(err.message); console.error(err.message.slice(0,300)); });
    page.on('console', m => { if(m.type()==='error') console.warn(m.text().slice(0,360)); });
    page.on('requestfailed', r => console.warn(r.url().slice(0,140), r.failure()?.errorText));
    page.on('framenavigated', fr => console.log('Loading', fr.url().slice(0,100)));
    await page.goto(base + '/');
    await page.locator('.em-topic').last().waitFor();
    assert.equal(await page.locator('.em-topic').count(), 12);
    await page.locator('.em-chart svg').first().waitFor();
    for (let i=1; i<=12; ++i) {
      const slug = 'e' + String(i).padStart(2,'0');
      await page.goto(base + '/notebooks/emmy_course/' + slug);
      await page.locator('.em-quiz').waitFor();
      const panels = page.locator('.em-controls');
      assert.equal(await panels.count(),3,slug);
      await page.locator('.em-chart svg').first().waitFor();
      await page.locator('.katex').nth(2).waitFor();
      assert.equal(await page.locator('.katex-error').count(),0,slug);
      const code = page.locator('.em-course details pre').first();
      const orig = await code.textContent();
      const other = await panels.nth(1).innerText();
      await panels.first().getByText('对照',{exact:true}).click();
      await page.waitForFunction(s => document.querySelector('.em-course details pre')?.textContent !== s, orig);
      assert.equal(await panels.nth(1).innerText(), other);
      await panels.first().getByText('复位',{exact:true}).click();
      await page.waitForFunction(s => document.querySelector('.em-course details pre')?.textContent === s, orig);
      await page.locator('.em-quiz button').first().click();
      await page.locator('.em-quiz [role=status]').waitFor();
      console.log('OK', slug);
    }
    assert.deepEqual(errors, []);
  } catch (error) {
    const last = browser.contexts()[0]?.pages()[0];
    if (last) console.error((await last.locator('body').innerText()).slice(0,1400));
    throw error;
  } finally {
    await browser.close();
  }
}

check().catch(e => { console.error(e); process.exitCode=1; });
