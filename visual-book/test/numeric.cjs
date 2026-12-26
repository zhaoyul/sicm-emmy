// Built-in Node modules only. Check each kernel before it reaches the DOM.
const fs = require('node:fs'), vm = require('node:vm'), assert = require('node:assert/strict');
const read = name => fs.readFileSync('resources/' + name, 'utf8').trimEnd();
const src = ['physics','plate','space','phase','content','cells'].map(s=>read('web/'+s+'.js')).join('\n;\n');
const lib = {};
vm.runInNewContext(src,lib);
const models = lib.parseModels(read('models.txt'));
const topics = lib.guide(read('guide.txt'));
const edition = lib.secondEdition(topics);
const codes = Object.fromEntries(read('cells.txt').split('\n').map(s=>s.split('|')).map(([k,title,code])=>[k,code]));
assert.equal(new Set(edition.map(e=>e.num)).size,135);
assert.equal(Object.keys(models).length,63);
assert.equal(topics.length,138);
for (const q of [...topics,...edition]) {
  assert.ok(q.note && q.question && models[q.key] && codes[q.key],q.id);
}
const canvas = {width:880,height:456};
const ctx = new Proxy({
  measureText:s=>({width:s.length*10}),
  createRadialGradient:()=>({addColorStop(){}})
},{get:(obj,k)=>obj[k]||((...args)=>{
  if(args.some(x=>typeof x==='number'&&!Number.isFinite(x))) throw Error('invalid '+k)
})});
canvas.getContext=()=>ctx;
const jvm = fs.existsSync('build/values.json') ? JSON.parse(fs.readFileSync('build/values.json','utf8')) : null;
let frames = 0;
for(const m of Object.values(models)){
  for(const mode of [3,0,1,4]){
    const v = m.fields.map(({nums},j)=>mode===4 ? (m.comp[j]??nums[3]) : nums[mode]);
    const o = lib.prepare(m.id,v);
    for(const u of [0,.376,1]){
      const r = lib.draw(canvas,m.id,v,u,o);
      assert.equal(r.length,6,m.id);
      assert.ok(r.every(x=>typeof x==='string'||Number.isFinite(x)),m.id);
      frames++;
    }
    const val = lib.calculate(codes[m.id],v);
    assert.ok(Number.isFinite(val),m.id);
    if(jvm && mode===3)assert.ok(Math.abs(jvm[m.id]-val)<1e-9*Math.max(1,Math.abs(val)),m.id);
  }
}
assert.throws(()=>lib.calculate('(eval (+ a b))',[1,2]));
assert.throws(()=>lib.calculate('(/ 1 0)',[1,2]));
const energy=lib.prepare('double',[2.18,1.82]).s.map(lib.doubleEnergy);
assert.ok(Math.max(...energy)-Math.min(...energy)<1e-5);
for(const e of [0,.35,.82])for(const a of [0,.4,1,3,5]){
  const [x,y,r,vx,vy,L]=lib.kepler(a,e);
  assert.ok(Math.abs(x*vy-y*vx-L)<1e-10);
  assert.ok(Math.abs((vx*vx+vy*vy)/2-1/r+.5)<1e-10);
}
console.log({frames,sections:topics.length+edition.length,comparedWithJvm:jvm?Object.keys(jvm).length:0});
