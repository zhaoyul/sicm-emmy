// Run with node test/lab.mjs. This uses the actual inline scripts, not a copy.
// The canvas spy checks numerical draw calls, not browser layout or pixel output.
import {readFileSync} from 'node:fs';
import vm from 'node:vm';
const html=readFileSync(new URL('../src/microworlds/lab.html',import.meta.url),'utf8');
const js=Array.from(html.matchAll(/<script id="(models|renderer)">([\s\S]+?)<\/script>/g),x=>x[2]).join('\n');
const ids=Array.from(html.matchAll(/ id="([a-z-]+)"/g),x=>x[1]);
const fixture="const elements={}, ticks=[];\nlet operations=0;\nconst fakeContext=new Proxy({}, {get:(_,name)=>(...args)=>{\n  if(args.some(x=>typeof x==='number'&&!Number.isFinite(x)))throw Error(\"Non-finite \"+String(name));\n  operations++;\n}});\nfunction element(){\n  const classes=new Set();\n  return {children:[],textContent:'',classList:{toggle(n,b){b?classes.add(n):classes.delete(n)},contains:n=>classes.has(n)},\n    set id(k){elements[k]=this},setAttribute(k,v){this[k]=v},addEventListener(k,f){this[k]=f},\n    append(...xs){this.children.push(...xs);this.firstChild=this.children[0];this.lastChild=this.children[this.children.length-1]},\n    replaceChildren(){this.children=[]},getContext(){return fakeContext},\n    getBoundingClientRect(){return {width:810,height:440,left:0,top:0}},setPointerCapture(){}\n  }\n}\nconst document={hidden:false,createElement:element,getElementById:i=>elements[i]};\nfor(const name of ids)elements[name]=element();\nconst location={hash:''}, window={devicePixelRatio:1,matchMedia:()=>({matches:false})};\nclass ResizeObserver{observe(){}}\nfunction requestAnimationFrame(cb){ticks.push(cb)}\n";
const tests=`
const sample=id=>Object.fromEntries(scenes.find(s=>s.id===id).controls.map(([k,,,,,v])=>[k,v]));
const results=[];
const check=(name,result)=>{if(!result)throw Error(name);results.push(name)};
const close=(a,b,eps=1e-8)=>Math.abs(a-b)<eps;
check("ten distinct scenes",scenes.length===10&&new Set(scenes.map(s=>s.id)).size===10);
for(const s of scenes) for(const [k,,min,max,step,v] of s.controls)
  check(s.id+"."+k,min<=v&&v<=max&&step>0);
for(const id of Object.keys(M.flow)){
  const p=sample(id), E=M.energies[id];
  let y=M.init(id,p), e0=E(p,y), err=0;
  for(let i=0;i<3600;i++){
    y=M.advance(id,p,y,1/240);
    err=Math.max(err,Math.abs(E(p,y)-e0));
    if(id==='ellipsoid' && !close(M.dot(y.slice(0,3),M.Q(p,y)),1,1e-11))throw Error("constraint drift");
  }
  check(id+" max |ΔE| = "+err.toExponential(2),err<2e-5);
}
{
let p={mu:1,radial:0,v:1},y=M.init("gravity",p);
for(let i=0;i<1500;i++)y=M.advance("gravity",p,y,M.tau/1500);
check("circular orbit",close(y[0],1)&&close(y[1],0));
p=sample('well');
check("well height",M.V(p,0)===4&&M.V(p,2)===0);
check("dual chain",close(M.dualSin([Math.PI/3,2])[1],1));
check("Taylor center",close(M.taylor(.2,.2,5),Math.sin(.2)));
check("Taylor convergence",Math.abs(M.taylor(1,0,11)-Math.sin(1))<1e-9);
check("rule 30 first row",M.stepRow([0,0,1,0,0]).join('')==='01110');
check("rule 30 second row",M.stepRow([0,1,1,1,0]).join('')==='11001');
p=sample('knot');
check("knot closure",M.knot(0,p).every((x,i)=>close(x,M.knot(M.tau,p)[i])));
check("winding",M.gcd(4,6)===2);
p=sample("klein");
check("Klein seam",M.surface.klein(0,.7,p).every((x,i)=>close(x,M.surface.klein(M.tau,-.7,p)[i])));
p=sample('torus');
check("outer equator",M.flow.torus(p,[0,0,.2,0])[3]===0);
}
for(const s of scenes){
  select(s.id);
  if(id!==s.id)throw Error("bad scene");
  $('step').onclick();paint();
  if(!paused)throw Error('step');
  $('play').onclick();
  for(const [k] of s.controls){
    const a=inputs[k];
    for(const edge of [a.max,a.min]){
      a.value=edge;a.oninput();evolve(.05);paint();
      if(state.some(z=>!Number.isFinite(z)))throw Error(id+' '+k);
    }
  }
  $('reset').onclick();W=337;H=345;paint();
  canvas.onpointerdown({clientX:405,clientY:100,pointerId:1});
  canvas.onpointermove({clientX:320,clientY:200,pointerId:1});
  canvas.onpointerup();
  canvas.wheel({deltaY:35,preventDefault(){}});paint();resize();
  if(!$('stats').children.every(x=>x.lastChild.textContent.length>0))throw Error('metrics absent');
  if(s.id==='rule'){
    const n=rows.length;$('step').onclick();if(rows.length!==n+1)throw Error('rule step');
  }
  check('controls: '+s.id,true);
}
if(operations<1000)throw Error('no rendering calls');
select('taylor');const probe0=p.x;for(let i=0;i<60;i++)evolve(1/60);
check('Taylor scan at 60 Hz',p.x>probe0+1);
select('gravity');canvas.onpointerdown({clientX:400,clientY:180,pointerId:1});
canvas.onpointerup();check('launch drag',!paused&&p.radial<0);
select('pendulum');evolve(.1);const before=t;
$('play').onclick();frame(100);check('pause freezes time',before===t);
$('step').onclick();check('paused step advances',t>before&&paused);
select('torus');canvas.onpointerdown({clientX:0,clientY:0,pointerId:1});
const a0=yaw;canvas.onpointermove({clientX:100,clientY:10,pointerId:1});
canvas.onpointerup();check('camera drag',yaw!==a0);
select('rule');const seed=seeds.slice();
canvas.onpointerdown({clientX:405,clientY:90,pointerId:1});
check('rule seed toggles',seed.some((x,i)=>x!==seeds[i]));

results;
`;
const passed=vm.runInNewContext([fixture,js,tests].join('\n'),{ids},{timeout:20000});
console.log(passed.filter(s=>s.includes('Δ')).join('\n'));
console.log(passed.length+' checks passed.');
