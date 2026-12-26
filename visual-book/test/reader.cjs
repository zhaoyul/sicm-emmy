// Optional full DOM + CPU raster test. Pass only locally built, trusted pages.
const fs = require('node:fs'), path = require('node:path'), assert = require('node:assert/strict');
const {JSDOM, VirtualConsole} = require('jsdom');
const {createCanvas} = require('@napi-rs/canvas');
const file = process.argv[2] || 'index.html';
const html = fs.readFileSync(file, 'utf8');
const errors = [], pending = [];
const log = new VirtualConsole().on('jsdomError', e => errors.push(String(e.detail?.stack || e)));
const dom = new JSDOM(html, {
  url: 'https://reader.invalid/', runScripts: 'dangerously', virtualConsole: log,
  beforeParse(w) {
    w.HTMLCanvasElement.prototype.getContext = function(){
      this.pixels ||= createCanvas(this.width, this.height);
      return this.pixels.getContext('2d');
    };
    w.HTMLDialogElement.prototype.showModal = function(){this.open=true};
    w.HTMLDialogElement.prototype.close = function(){this.open=false};
    w.Element.prototype.scrollIntoView = w.scrollTo = () => {};
    w.requestAnimationFrame = cb => pending.push(cb);
  }
});
const w = dom.window, d = w.document, el = id => d.getElementById(id);
const click = id => el(id).click();
const page = JSON.parse(el('payload').textContent);
const privateBook = !!page.org;
assert.deepEqual(errors, []);
assert.ok(el('heading').textContent.includes('经典力学'));
click('play');
click('find');
el('search').value = '自由刚体';
el('search').dispatchEvent(new w.Event('input'));
assert.ok(el('hits').querySelector('.hit').textContent.includes('刚体'));
click('close');
const visit = (id, ed=1) => w.go(id,ed,true);
let sections=0, images=0, scheme=0, exercises=0, formula=0;
for(const rec of page.guide.split('\n')){
  const id=rec.split(' ')[0];
  visit(id);
  const article = el('text');
  assert.ok(article.textContent.trim().length>0,id);
  if (privateBook && !id.startsWith('S')) {
    images+=article.querySelectorAll('img[data-file]').length;
    for(const im of article.querySelectorAll('img[data-file]')) assert.match(im.src,/^data:image\/png;base64,iVBOR/);
    scheme+=article.querySelectorAll('details.scheme').length;
    exercises+=article.querySelectorAll('h3.exercise').length;
    formula+=article.querySelectorAll('.math').length;
    if(page.katexLicense)assert.equal(article.querySelectorAll('.math.raw').length,0,id);
  }
  d.querySelector('[data-tab="code"]').click();
  assert.match(el('result').textContent,/^=> /,id);
  click('compare');click('step');click('reset');
  assert.match(el('result').textContent,/^=> /,id);
  sections++;
}
assert.equal(sections,138);
if(privateBook)assert.deepEqual([images,scheme,exercises,formula],[98,228,120,3117]);
for(const it of w.secondEdition(w.guide(page.guide))){
  visit(it.num,2);
  assert.equal(d.title.split(' ')[2],it.num);
  sections++;
}
assert.equal(sections,273);
click('exercises');assert.equal(d.querySelectorAll('[data-to-ex]').length,123);
d.querySelector('[data-to-ex="5.9"]').click();
assert.equal(el('modal').open,false);
if(privateBook){
  w.exercise('1.1');
  assert.ok(el('ex-1.1'));
}
visit('2.9.1');
click('bookmark');assert.ok(el('bookmark').textContent.includes('已收藏'));
visit('0');click('glossary');
while(pending.length){
  const fn=pending.shift(); if(fn.name!=='loop')fn();
}
const thumbs=[...d.querySelectorAll('.gallery canvas')];
assert.equal(thumbs.length,63);
for(const cn of thumbs) assert.ok(cn.pixels,cn.id);
if(process.env.PLATES){
  fs.mkdirSync(process.env.PLATES,{recursive:true});
  fs.writeFileSync(path.join(process.env.PLATES,'first.png'),el('plot').pixels.toBuffer('image/png'));
  for(let j=0; j<thumbs.length; j+=12){
    const sheet=createCanvas(1620,4*280),pen=sheet.getContext('2d');
    thumbs.slice(j,j+12).forEach((c,i)=>pen.drawImage(c.pixels,i%3*540,Math.floor(i/3)*280));
    fs.writeFileSync(path.join(process.env.PLATES,'sheet'+j+'.png'),sheet.toBuffer('image/png'));
  }
}
assert.deepEqual(errors,[]);
console.log({privateBook,sections,images,scheme,exercises,formula,canvases:thumbs.length});
dom.window.close();
