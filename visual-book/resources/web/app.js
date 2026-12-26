'use strict';
const $=id=>document.getElementById(id), ui=$, data=JSON.parse($('payload').textContent);
let book=guide(data.guide),stats=null,models=parseModels(data.models);
const parseList=s=>s.trim().split('\n').map(s=>s.split('|'));
const cells=Object.fromEntries(parseList(data.cells).map(([k,...r])=>[k,r]));
const exercises=parseList(data.exercises).map(([id,sec,title,hint])=>({id,sec,title,hint}));
const general=new Set(['0','1','2','3','4','5','6','7','8','9']);
const fixedGaps=new Set(['1.37','5.9','5.26']);
const spatial=new Set('rigid polhode config helix orbit3 euler quaternion top axes wheel torus'.split(' '));
const extras={double:'double',helix:'frenet',pend:'pendulum',jet:'dual',torus:'torus',lie:'taylor',compose:'algebra',config:'torus',phase:'oscillator',residual:'oscillator',variation:'dual',legendre:'dual',gauge:'views',action:'well'};
let volume=1,chapters=[],entry=null,model=null,params=[],tab='read',storeKey='sicm-vis.1',record={seen:{},stars:{},font:18};
try{record={...record,...JSON.parse(localStorage.getItem(storeKey)||'{}')}}catch{}
function save(){try{localStorage.setItem(storeKey,JSON.stringify(record))}catch{}}
let linked=false,receiving=false;
let running=true,tour=false,compare=false,progress=.19,cache=null,last=0,stepTimer=0,disclosed={},lastCode='';
let narrow=()=>window.innerWidth<=1000;
const link2='https://mitp-content-server.mit.edu/books/content/sectbyfn/books_pres_0/9579/sicm_edition_2.zip/';
function loadBook(obj){
  let next=guide(obj.guide);
  stats=obj.org?importOrg(obj.org,next):null;
  if(stats&&Object.keys(obj.images||{}).length){
    let absent=next.flatMap(t=>t.figs).filter(f=>!obj.images[f.name]);
    if(absent.length)throw Error('缺少 '+absent.length+' 张配图, 请一起选择 sicm_images 目录中的 PNG.')
  }
  book=next;Object.assign(data,obj)
}
function setVolume(ed){volume=ed;chapters=volume===1?book.map(x=>({...x,num:x.id})):secondEdition(book);
  $('v1').setAttribute('aria-pressed',ed===1);$('v2').setAttribute('aria-pressed',ed===2)}
function go(num,ed=volume,replace=false){
  let s='#'+ed+'/'+num;
  if(window!==parent){openSection(s);return}
  if(location.hash===s){openSection();return}
  if(replace){history.replaceState(null,'',s);openSection()}else location.hash=s;
}
function toOriginal(id){go(id,1)}
function currentIndex(){return chapters.indexOf(entry)}
function toggleSide(hide){document.body.classList.toggle('closed',hide);$('veil').hidden=hide||!narrow()}
function position(j){let target=chapters[currentIndex()+j];if(target)go(target.num)}
function outline(){
  const group=entry.num.startsWith('S')?'S':entry.num.split('.')[0];let html='',seenCount=0;
  for(let item of chapters){
    let cl=item.num.startsWith('S')?'S':item.num.split('.')[0],root=general.has(item.num),open=disclosed[cl]??cl===group;
    let visited=record.seen[volume+'/'+item.num];if(visited)seenCount++;
    if(item.num==='S1')html+='<div class="tocSection"><button class="row top" data-group="S">第二版补充专题　'+(open?'−':'+')+'</button></div>';
    if(!root&&!open)continue;
    let more=root&&chapters.some(q=>q.num.startsWith(item.num+'.'));
    html+='<div class="tocSection"><button data-go="'+item.num+'" class="row '+(root?'top':'sub'+(item.num.split('.').length-1))+(item===entry?' active':'')+(visited?' seen':'')+'"><small>'+item.num+'</small>'+safe(item.title)+(record.stars[volume+'/'+item.num]?' ★':'')+'</button>'+(more?'<button aria-label="展开或收起第 '+cl+' 章" data-group="'+cl+'">'+(open?'−':'+')+'</button>':'')+'</div>'
  }
  $('outline').innerHTML=html;$('ratio').textContent=seenCount+' / '+chapters.length;
  $('progress').style.width=100*seenCount/chapters.length+'%';
  let active=$('outline').querySelector('.active');if(active){let r=active.getBoundingClientRect(),q=$('outline').getBoundingClientRect();
    if(r.bottom>q.bottom-10||r.top<q.top)$('outline').scrollTop+=r.top-q.top-q.height*.35}
}
function openSection(route){
  const [,ed,num]=(typeof route==='string'?route:location.hash).match(/^#([12])\/([\d.S]+)$/)||[null,'1',data.start||'0'];
  if(volume!==+ed||!chapters.length)setVolume(+ed);
  entry=chapters.find(t=>t.num===num)||chapters[0];
  if(narrow())toggleSide(true);
  let group=entry.num.startsWith('S')?'S':entry.num.split('.')[0];
  disclosed={[group]:true};record.seen[volume+'/'+entry.num]=1;record.last=volume+'/'+entry.num;save();
  document.title='SICM · '+entry.num+' '+entry.title;
  $('route').textContent=(volume===1?'SICM  /  ':'第二版  /  ')+(group==='S'?'补充专题':chapters.find(t=>t.num===group)?.title||'')+(entry.num.includes('.')?'  /  '+entry.num:'');
  $('count').textContent=(currentIndex()+1)+' / '+chapters.length;
  $('heading').textContent=entry.num==='0'?'经典力学的结构与解释':entry.title;
  $('lead').textContent=entry.question;
  $('observation').textContent=entry.note;
  for(let [btn,i] of [['prev',-1],['next',1],['back',-1],['forward',1]]){
    let other=chapters[currentIndex()+i];$(btn).disabled=!other;
    if(btn==='back'||btn==='forward')$(btn).textContent=other?(i<0?'← ':'')+other.num+' '+other.title+(i>0?' →':''):''
  }
  if($('modal').open)$('modal').close();
  outline();setModel(entry.key);renderTab('read');window.scrollTo(0,0)
}
function setModel(k){
  model=models[k];compare=false;progress=k==='double'?.52:k==='map'||k==='tangle'?.7:.24;
  params=model.fields.map(f=>f.nums[3]);yaw=-.42;pitch=.38;zoom=1;
  $('labName').textContent=model.title;$('eq').textContent=model.eq;$('plot').setAttribute('aria-label',model.title);
  $('labTag').textContent='实验 '+String(Object.keys(models).indexOf(k)+1).padStart(2,'0')+' / '+Object.keys(models).length;
  $('plot').classList.toggle('drag',spatial.has(k));$('emmy').hidden=!data.emmy||!extras[k];
  $('hint').textContent=spatial.has(k)?'拖动画布旋转视角. 双击复位.':'拖动时间轴可暂停, 逐帧比较读数.';
  $('inputs').innerHTML=model.fields.map(({nums:n,label},i)=>'<label><span class="rangeRow"><span>'+safe(label)+'</span><output id="read'+i+'"></output></span><input type="range" min="'+n[0]+'" max="'+n[1]+'" step="'+n[2]+'" value="'+params[i]+'" data-param="'+i+'" aria-label="'+safe(label)+'"></label>').join('');
  $('compare').textContent='切换对照组';refresh();setRunning(true)
}
function refresh(){
  params.forEach((val,j)=>{$('read'+j).textContent=fmt(val);let r=$('inputs').querySelector('[data-param="'+j+'"]');r.value=val});
  cache=prepare(model.id,params);last=0;paint();if(tab==='code'&&$('expr'))recalc();
  if(linked&&!receiving)parent.postMessage({type:'sicm.scene',id:entry.id,key:model.id,params:params.slice()},'*')
}
function paint(){
  let values=draw($('plot'),model.id,params,progress,cache);
  Array.from($('metrics').children).forEach((el,i)=>{
    let key=values[i*2];if(!el.firstChild||el.firstChild.textContent!==key)el.innerHTML='<span>'+safe(key)+'</span><b></b>';
    el.lastChild.textContent=fmt(values[i*2+1])
  });
  $('seek').value=M.round(progress*10000);
  $('clock').textContent=cache.s?(cache.lanes||['rotation','diverge'].includes(model.id)?'#'+(1+M.round((cache.s.length-1)*progress)):(progress*cache.T).toFixed(2)+'s'):M.round(progress*100)+'%'
}
function setRunning(run){
  running=run;last=0;$('play').setAttribute('aria-label',run?'暂停':'播放');
  $('play').innerHTML='<svg viewBox="0 0 24 24"><path d="'+(run?'M6 5h4v14H6zM14 5h4v14h-4z':'M7 4l13 8-13 8z')+'"/></svg>'
}
function loop(now){
  if(running&&!document.hidden&&!$('modal').open&&$('lab').getBoundingClientRect().bottom>0){
    if(!last)last=now;
    if(now-last>=1000/40){
      progress+=min(.08,(now-last)*.001)*Number($('speed').value)/cache.T;
      if(progress>1){progress=0;if(tour){const keys=Object.keys(models);const next=keys[(keys.indexOf(model.id)+1)%keys.length];toOriginal(book.find(t=>t.key===next).id)}}
      paint();last=now
    }
  }else last=0;
  requestAnimationFrame(loop)
}
function materialize(root){
  for(const img of root.querySelectorAll('img[data-file]')){
    let path=data.images?.[img.dataset.file];
    if(path)img.src=path;else img.replaceWith(document.createTextNode('本地图片未载入 · '+img.alt))
  }
  for(const el of root.querySelectorAll('.math')){
    let tex=el.textContent;el.title=tex;
    if(window.katex){
      try{window.katex.render(tex.replace(/multline\*/g,'aligned'),el,{displayMode:el.classList.contains('display'),throwOnError:true,trust:false,strict:'ignore',maxSize:25})}
      catch{el.textContent=tex;el.classList.add('raw')}
    }
  }
  for(let box of root.querySelectorAll('[data-ex]')){
    let question=exercises.find(x=>x.id===box.dataset.ex);if(question)box.innerHTML=hintBox(question,false)
  }
}
function hintBox(q,showTitle){return '<details class="hintbox"><summary>'+(showTitle?safe(q.id+'  '+q.title):'展开解题提示')+(fixedGaps.has(q.id)?' · 补充':'')+'</summary><p>'+safe(q.hint)+'</p></details>'}
function renderTab(name){
  tab=name;let qs=exercises.filter(x=>x.sec===entry.id);
  const text=$('text');for(let b of $('tabs').querySelectorAll('[data-tab]')){
    b.classList.toggle('active',b.dataset.tab===tab);
    if(b.dataset.tab==='read')b.textContent=entry.body?'译稿正文':'实验讲解';
    if(b.dataset.tab==='fig'){b.hidden=!entry.figs.length;b.textContent='插图 '+entry.figs.length}
    if(b.dataset.tab==='questions'){b.hidden=!qs.length;b.textContent='练习 '+qs.length}
  }
  const star=record.stars[volume+'/'+entry.num];$('bookmark').textContent=star?'★ 已收藏':'☆ 收藏';
  if(name==='read'){
    const pre=volume===2?'<p class="small">第二版主题 '+entry.num+' · '+(entry.id.startsWith('S')?'原创补充实验':'对照译稿 '+entry.id+' 节, 以下图号和习题号保持译稿编号')+'</p>':'';
    text.innerHTML=pre+(entry.body||explain())+(entry.body?qs.filter(q=>fixedGaps.has(q.id)).map(q=>hintBox(q,true)).join(''):'')
  }else if(name==='code')codePanel();
  else if(name==='fig'){
    text.innerHTML=entry.figs.map(f=>'<figure><button class="image" data-image="'+f.name+'"><img data-file="'+f.name+'" alt="图 '+f.id+'"></button><figcaption>'+paragraph(f.caption)+'</figcaption></figure>').join('')
  }else if(name==='questions'){
    text.innerHTML=qs.map(q=>hintBox(q,true)+(entry.ex.some(ex=>ex.id===q.id)?'<button class="small" data-to-ex="'+q.id+'">定位原题 ↗</button>':'')).join('')
  }
  materialize(text)
}
function explain(){
  let [k,eq]=[model.id,model.eq],names=model.fields.map(({label,nums})=>safe(label)+' = '+nums[3]);
  return '<h3>'+safe(model.title)+'</h3><p>'+safe(entry.note)+'</p><pre class="result">'+safe(eq)+'</pre>'+
    '<h3>动手验证</h3><p>以 '+names.join(', ')+' 开始. 在图中暂停, 记下三个读数. 切换对照组后, 时间位置保持不变. 哪些量发生了变化?</p><p>点击下方的计算按钮, 用当前参数求出'+safe(cells[k][0])+'. 你也可以修改表达式再计算.</p>'+
    '<div class="actions"><button class="primary" data-open-code>查看 Clojure 计算</button><button data-lab>回到实验 ↑</button></div>'+
    (entry.id==='0'?'<h3>阅读路径</h3><p>从驻值到双摆, 再到刚体翻转、相空间、正则变换与微扰. 目录按第 1 版编号. 选择第二版对照可沿新版目录阅读. 切换到实验目录可以单独播放模型.</p>':'')+
    '<p class="small">本页为原创可视化导读. <a target="_blank" rel="noopener" href="'+link2+'toc.html">查阅 MIT Press 第二版</a> · <button data-settings>导入本地译稿</button></p>'
}
function codePanel(){
  let [title,expr]=cells[model.id];lastCode=expr;
  $('text').innerHTML='<h3>'+safe(title)+'</h3><p class="small">变量与右侧参数按顺序对应. 改动滑块会重新求值. 此处支持 Clojure 前缀算术子集, 完整符号推导见配套 Clerk 笔记.</p><pre id="bindings"></pre><textarea id="expr" spellcheck="false" rows="3" aria-label="Clojure 算术表达式">'+safe(expr)+'</textarea><div class="actions"><button id="calc" class="primary">重新计算</button><button id="original">还原表达式</button><button id="copy">复制到 REPL</button></div><pre class="result" id="result"></pre><details><summary>运算符与函数</summary><pre>+  -  *  /  sq  pi  rad\nMath/sin  Math/cos  Math/tan  Math/sqrt\nMath/pow  Math/log  Math/exp  Math/abs</pre></details>';
  $('calc').onclick=recalc;$('original').onclick=()=>{$('expr').value=lastCode;recalc()};$('expr').oninput=recalc;
  $('copy').onclick=async()=>{const code='(let ['+bindingCode()+'\n      pi Math/PI rad (/ pi 180.0) sq (fn [x] (* x x))]\n  '+$('expr').value+')';
    try{await navigator.clipboard.writeText(code);$('copy').textContent='已复制'}catch{$('bindings').textContent=code;$('copy').textContent='请在上方选取代码'}}
  recalc()
}
function bindingCode(){return params.map((n,j)=>'abc'[j]+' '+(Number.isInteger(n)?n+'.0':n)).join('  ')}
function recalc(){
  $('bindings').textContent=params.map((n,j)=>'; '+('abc'[j])+' = '+fmt(n)+'    '+model.fields[j].label).join('\n');
  try{$('result').textContent='=> '+Number(calculate($('expr').value,params).toPrecision(12))}
  catch(e){$('result').textContent=e.message}
}
