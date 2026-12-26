// Exercise the reader end of the Clerk message protocol without a network server.
const fs = require('node:fs'), assert = require('node:assert/strict');
const {JSDOM, VirtualConsole} = require('jsdom');
const {createCanvas} = require('@napi-rs/canvas');
const errors=[], sent=[];
const dom=new JSDOM('<iframe title="book"></iframe>',{
  url:'https://notebook.invalid/',runScripts:'dangerously',
  virtualConsole:new VirtualConsole().on('jsdomError',e=>errors.push(e.message))
});
const host=dom.window, frame=host.document.querySelector('iframe').contentWindow;
host.postMessage=data=>sent.push(JSON.parse(JSON.stringify(data)));
frame.requestAnimationFrame=frame.scrollTo=()=>{};
frame.HTMLCanvasElement.prototype.getContext=function(){
  this.raster ||= createCanvas(this.width,this.height);
  return this.raster.getContext('2d');
};
frame.document.open();
frame.document.write(fs.readFileSync('index.html','utf8'));
frame.document.close();
const apply=(id,values,source=host)=>frame.dispatchEvent(
  new frame.MessageEvent('message',{data:{type:'sicm.apply',id,values},source}));
const el=id=>frame.document.getElementById(id);
assert.deepEqual(errors,[]);
assert.equal(sent.length,0);
apply('2.9.1',[3,.055],frame);
assert.equal(el('labName').textContent,'双摆与敏感性');
apply('2.9.1',[3,.055]);
assert.equal(el('labName').textContent,'自由刚体翻转');
assert.equal(el('read0').textContent,'3');
assert.equal(sent.length,0);
const slider=el('inputs').querySelector('[data-param="0"]');
slider.value='2';
slider.dispatchEvent(new frame.Event('input',{bubbles:true}));
assert.deepEqual(sent.pop(),{type:'sicm.scene',id:'2.9.1',key:'rigid',params:[2,.055]});
apply('3.9',[.28,38]);
assert.equal(el('read0').textContent,'0.28');
assert.equal(sent.length,0);
el('next').click();
assert.equal(sent.pop().id,'3.10');
assert.deepEqual(errors,[]);
console.log('Reader bridge OK');
dom.window.close();
