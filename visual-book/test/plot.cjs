// Native Clerk plot contract. Run from visual-book with jsdom and @napi-rs/canvas.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const {JSDOM} = require('jsdom');
const {createCanvas} = require('@napi-rs/canvas');

const dom = new JSDOM('<main><div></div><div></div></main>', {runScripts:'outside-only'});
const w = dom.window, frames = new Map(), observed = new Set();
let serial = 0, visibility;
w.requestAnimationFrame = fn => { frames.set(++serial, fn); return serial; };
w.cancelAnimationFrame = i => frames.delete(i);
w.IntersectionObserver = class {
  constructor(fn) { visibility = (target, isIntersecting) => fn([{target, isIntersecting}]); }
  observe(node) { observed.add(node); }
  unobserve(node) { observed.delete(node); }
};
w.HTMLCanvasElement.prototype.getContext = function() {
  this.pixels ||= createCanvas(this.width, this.height);
  return this.pixels.getContext('2d');
};
w.HTMLCanvasElement.prototype.setPointerCapture = () => {};
const source = ['physics','plate','space','phase','clerk-plot']
  .map(k=>fs.readFileSync('resources/web/' + k + '.js','utf8')).join('\n;\n');
const mount = vm.runInContext('(function(){\n'+source+'\nreturn mountPlot;})()',dom.getInternalVMContext());
const [a,b] = w.document.querySelectorAll('main>div');
const models = fs.readFileSync('resources/models.txt','utf8').trimEnd().split('\n').map(line=>{
  const [name,,s,t,,p] = line.split('|');
  return [name.split(' ')[0], [s,t,p].filter(Boolean).map(v=>Number(v.split(' ').at(-1)))];
});
const canvas = host => host.querySelector('canvas');
const read = host => host.querySelector('.sp-nums').textContent;
const tick = t => {
  const cbs = [...frames.values()];
  frames.clear();
  cbs.forEach(cb=>cb(t));
};
const action = (host,name) => host.querySelector('[data-action="'+name+'"]').click();

async function test() {
  mount(a,'double',[2.18,1.82]);
  mount(b,'rigid',[2,.055]);
  assert.equal(observed.size,2);
  assert.equal(frames.size,0);
  assert.equal(canvas(b).pixels,undefined);
  visibility(a,true);
  visibility(b,true);
  const double = canvas(a), rigid = canvas(b);
  assert.equal(frames.size,2);
  action(a,'play');
  const atRest = read(a), motion = read(b);
  tick(100);tick(180);
  assert.equal(read(a),atRest);
  assert.notEqual(read(b),motion);
  const before = read(b);
  action(a,'step');
  assert.notEqual(read(a),atRest);
  mount(a,'double',[.35,.2]);
  assert.equal(canvas(a),double);
  assert.equal(canvas(b),rigid);
  assert.equal(read(b),before);
  action(a,'start');
  assert.equal(a.querySelector('input').value,'0');
  const seek = a.querySelector('input');
  seek.value=8500; seek.dispatchEvent(new w.Event('input'));
  mount(a,'double',[1,.1]);
  assert.equal(seek.value,'8500');
  action(b,'play');
  mount(a,'rigid',[2,.055]);
  action(a,'start'); action(b,'start');
  const snapshot = host => canvas(host).pixels.toBuffer('image/png');
  const original = snapshot(b);
  assert.deepEqual(snapshot(a),original);
  for(const type of ['pointerdown','pointermove','pointerup'])
    rigid.dispatchEvent(new w.MouseEvent(type,{clientX:type==='pointerdown'?0:150}));
  assert.notDeepEqual(snapshot(b),original);
  action(a,'start');
  assert.deepEqual(snapshot(a),original);
  action(b,'view');
  assert.deepEqual(snapshot(b),original);
  visibility(b,false);
  action(b,'play');
  assert.equal(frames.size,0);
  assert.equal(canvas(b).width,1);
  for(const [key,params] of models) {
    mount(a,key,params);
    assert.equal(canvas(a).dataset.sicmPlot,key);
    assert.equal(a.querySelectorAll('canvas').length,1);
    assert.equal(a.querySelectorAll('.sp-nums b').length,3);
    assert.doesNotMatch(read(a),/undefined|NaN|Infinity/);
  }
  assert.equal(models.length,63);
  assert.equal(w.document.querySelectorAll('#sicm-clerk-plot-style').length,1);
  visibility(b,true);
  assert.equal(frames.size,1);
  a.remove(); b.remove();
  await Promise.resolve();
  assert.equal(observed.size,0);
  assert.equal(frames.size,0);
  console.log('63 Clerk plots OK. Per-cell clocks, camera, reactivity, visibility and disposal verified.');
}
test().catch(e=>{console.error(e);process.exitCode=1;}).finally(()=>w.close());

