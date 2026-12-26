function modal(title,html,wide=false){
  let d=$('modal');d.classList.toggle('wide',wide);$('modalTitle').textContent=title;$('modalBody').innerHTML=html;
  if(!d.open)d.showModal();d.scrollTop=0
}
function search(q='',kind='all'){
  let title=kind==='ex'?'练习与解题提示':kind==='star'?'收藏的章节':'搜索全书';
  modal(title,'<input type="search" id="search" placeholder="章节、术语、模型、题号或函数名" autocomplete="off"><div id="hits"></div>');
  $('search').value=q;
  function runSearch(){
    const key=$('search').value.trim().toLowerCase(),hits=[];
    if(kind!=='ex')for(let t of chapters){
      if(kind==='star'&&!record.stars[volume+'/'+t.num])continue;
      const body=t.search||'',i=key?body.indexOf(key):-1;
      let blurb=i<0?t.question:body.slice(max(0,i-22),i+56);
      if(i>=0||[t.title,t.num,t.note,t.key,t.question,models[t.key].title].join(' ').toLowerCase().includes(key))
        hits.push('<button class="hit" data-go="'+t.num+'">'+safe(t.num+'  '+t.title)+'<span>'+safe(blurb)+'</span></button>')
    }
    if(kind!=='star')for(let x of exercises){
      if([x.id,x.title,x.hint].join(' ').toLowerCase().includes(key))
        hits.push('<button class="hit" data-to-ex="'+x.id+'">练习 '+safe(x.id+'  '+x.title)+(fixedGaps.has(x.id)?' · 补充':'')+'<span>'+safe(x.hint.slice(0,48))+'</span></button>')
    }
    $('hits').innerHTML='<p class="small">'+hits.length+' 项 · 练习沿用译稿编号</p>'+hits.join('')
  }
  $('search').oninput=runSearch;runSearch();$('search').focus()
}
function showGallery(){
  const listing=Object.values(models);let token=++stepTimer;
  modal('实验目录 · '+listing.length,'<div class="gallery">'+listing.map((m,i)=>{
    let x=book.find(v=>v.key===m.id);
    return '<button data-origin="'+x.id+'"><canvas width="540" height="280" id="thumb'+i+'"></canvas><b>'+safe(m.title)+'</b><small>'+safe(x.id+'  '+x.title)+'</small></button>'
  }).join('')+'</div>',true);
  let i=0;
  function next(){
    if(stepTimer!==token||!$('modal').open||!$('thumb'+i))return;
    const m=listing[i],v=m.fields.map(f=>f.nums[3]);
    draw($('thumb'+i),m.id,v,.68,prepare(m.id,v));i++;if(i<listing.length)requestAnimationFrame(next)
  }
  next()
}
function showSettings(){
  modal('阅读设置','<p><b>正文大小</b>　<output id="pt">'+record.font+' px</output></p><input id="font" aria-label="字号" type="range" min="14" max="24" value="'+record.font+'"><div class="actions"><button id="stars">查看收藏</button><button id="resume">返回上次阅读位置</button><button id="print">打印本节</button></div>'+
    '<p><b>本地译稿</b></p><p class="small">'+(stats?'已载入 '+stats.sections+' 个阅读单元, '+stats.exercises+' 道原题, '+stats.images+' 处插图, '+stats.counter+' 段 Scheme (含脚注).':'当前为独立导读版. 可从本机加入六章版 sicm.org 和 sicm_images 文件夹中的插图. 选择包含这两项的上级目录即可. 只读取指定文件, 不联网.')+'</p>'+
    '<input type="file" id="source" webkitdirectory multiple hidden><input type="file" id="orgOnly" accept=".org" hidden>'+
    '<div class="actions"><button class="primary" id="selectFolder">选择译稿目录</button><button id="selectFile">仅载入 Org</button><button id="exportLocal" '+(stats?'':'disabled')+'>保存含译稿的离线版</button></div><p class="small" id="feedback"></p>'+
    '<p class="small">离线导入时保留原公式. 若未打包 KaTeX, 公式以 TeX 源码显示. 用项目脚本可内嵌公式字体和本地 Emmy 实验. 个人译稿仅在这里读取, 关闭页面后需重新导入或打开已保存的版本.</p>');
  $('font').oninput=e=>{record.font=+e.target.value;save();$('pt').textContent=record.font+' px';document.documentElement.style.setProperty('--read',record.font+'px')};
  $('stars').onclick=()=>search('','star');
  $('resume').onclick=()=>{let [ed,n]=(previous||'1/0').split('/');go(n,+ed)};
  $('selectFolder').onclick=()=>$('source').click();$('selectFile').onclick=()=>$('orgOnly').click();
  $('source').onchange=$('orgOnly').onchange=async ev=>{
    const files=Array.from(ev.target.files),org=files.find(f=>f.name==='sicm.org')||files.find(f=>files.length===1&&/\.org$/i.test(f.name));
    let note=$('feedback');
    try{
      if(!org)throw Error('没有找到 sicm.org. 请重新选择译稿所在目录.');
      let images={};note.textContent='正在解析目录与图片…';
      for(let f of files.filter(f=>/^Figure_\d+_\d+\.png$/.test(f.name)&&/\/sicm_images\//.test(f.webkitRelativePath))){
        if(f.size>8000000)throw Error('单张图片超过 8 MB');
        images[f.name]=await new Promise((yes,no)=>{let reader=new FileReader();reader.onload=()=>yes(reader.result);reader.onerror=no;reader.readAsDataURL(f)})
      }
      loadBook({...data,images,org:await org.text()});setVolume(volume);openSection();showSettings();
      $('feedback').textContent='导入完成. 已读取 '+Object.keys(images).length+' 张图片, 现在可保存本地版本.'
    }catch(e){note.textContent=e.message}
  };
  $('exportLocal').onclick=()=>{
    let html=pageSource.replace(/(<script id="payload"[^>]*>)[\s\S]*?(<\/script>)/,(_,a,b)=>a+JSON.stringify(data).replace(/</g,'\\u003c')+b);
    let url=URL.createObjectURL(new Blob(['<!doctype html>\n'+html],{type:'text/html;charset=utf-8'}));
    download(url,'SICM-local.html');setTimeout(()=>URL.revokeObjectURL(url),15000)
  };
  $('print').onclick=()=>{$('modal').close();window.print()}
}
function about(){
  modal('版本与来源','<p><b>Structure and Interpretation of Classical Mechanics</b></p>'+
    '<p>Gerald Jay Sussman 与 Jack Wisdom 著. 第一版有 Meinhard E. Mayer 参与. 本导读以六章版为主线, 第二版按 MIT Press 的七章目录建立主题对照. 两版节号不能直接互换.</p>'+
    '<p>中文版式与原书内容分开构建. 实验、简化模型和解题提示是独立教学材料. 1.37、5.9、5.26 为译稿缺号的补充提示. 第二版对照按主题定位, 不是第二版中文译文.</p>'+
    '<p>连续非线性运动采用四阶 Runge-Kutta 或速度 Verlet 积分, 开普勒轨道解偏近点角方程, 截面在固定相位或过零处采样. 默认采用无量纲量, 摆与斜面取 g=9.8. 快陀螺、共振宽度和平均势采用相应近似.</p>'+
    '<p><a href="'+link2+'toc.html" target="_blank" rel="noopener">MIT Press 第二版目录</a> · <a href="'+link2+'appendix001.html" target="_blank" rel="noopener">第二版练习索引</a> · <a href="https://github.com/zhaoyul/sicm-emmy/tree/main/visual-book" target="_blank" rel="noopener">项目源码</a></p>'+
    (data.org?'<p class="small">本地 Org 译稿保留原图、页内编号及原书 Scheme. 数学排版使用打包的 KaTeX 时, 授权见本地包.</p>':'')+
    (data.katexLicense?'<details><summary>KaTeX 授权</summary><pre>'+safe(data.katexLicense)+'</pre></details>':''))
}
function exercise(id){
  const q=exercises.find(x=>x.id===id);if(!q)return;
  if(entry.id!==q.sec||volume!==1){go(q.sec,1,true)}else $('modal').close();
  if(entry.ex.some(x=>x.id===id)){
    renderTab('read');requestAnimationFrame(()=>{const el=$('ex-'+id);el?.scrollIntoView({block:'start'})})
  }else{
    renderTab('questions');let box=Array.from($('text').querySelectorAll('details')).find(x=>x.textContent.startsWith(id+' '));
    if(box){box.open=true;box.scrollIntoView({block:'center'})}
  }
}
function download(href,name){let a=document.createElement('a');a.href=href;a.download=name;a.click()}
function bind(){
  $('menu').onclick=()=>toggleSide(!document.body.classList.contains('closed'));$('veil').onclick=()=>toggleSide(true);
  $('v1').onclick=()=>go(entry.id,1);$('v2').onclick=()=>{let t=secondEdition(book).find(x=>x.id===entry.id);go(t?.num||({'2.6':'2.5','5.2.1':'5.2','5.2.2':'5.2.2','9':'9'}[entry.id]||'0'),2)};
  $('prev').onclick=$('back').onclick=()=>position(-1);$('next').onclick=$('forward').onclick=()=>position(1);
  $('find').onclick=()=>search();$('exercises').onclick=()=>search('','ex');$('settings').onclick=showSettings;$('glossary').onclick=showGallery;
  $('about').onclick=about;$('close').onclick=()=>$('modal').close();
  $('modal').onclose=()=>{if(!$('modal').open)$('modalBody').replaceChildren()};
  $('bookmark').onclick=()=>{const k=volume+'/'+entry.num;record.stars[k]=!record.stars[k];save();outline();$('bookmark').textContent=record.stars[k]?'★ 已收藏':'☆ 收藏'};
  $('inputs').oninput=e=>{if(e.target.dataset.param!=null){params[+e.target.dataset.param]=+e.target.value;refresh()}};
  $('compare').onclick=()=>{compare=!compare;params=model.fields.map((f,j)=>compare?model.comp[j]??f.nums[3]:f.nums[3]);$('compare').textContent=compare?'回到默认组':'切换对照组';refresh()};
  $('defaults').onclick=()=>{const r=running;setModel(model.id);setRunning(r)};
  $('play').onclick=()=>setRunning(!running);
  $('step').onclick=()=>{setRunning(false);progress=min(1,progress+(cache.s?1/(cache.s.length-1):1/360));paint()};
  $('seek').oninput=e=>{setRunning(false);progress=Number(e.target.value)/10000;paint()};
  $('reset').onclick=()=>{setRunning(false);progress=0;paint()};
  $('tour').onclick=()=>{tour=!tour;$('tour').textContent=tour?'停止巡演':'自动巡演';$('tour').setAttribute('aria-pressed',tour);if(tour)setRunning(true)};
  $('expand').onclick=()=>{document.body.classList.toggle('focus');$('expand').title=document.body.classList.contains('focus')?'退出放大 (Esc)':'放大实验'};
  $('png').onclick=()=>download($('plot').toDataURL('image/png'),'SICM-'+entry.num+'-'+model.id+'.png');
  $('emmy').onclick=()=>{modal('Emmy · 拓展实验','<iframe title="Emmy" sandbox="allow-scripts allow-downloads"></iframe>',true);
    $('modalBody').querySelector('iframe').srcdoc=data.emmy.replace('data-experiment="coupled"','data-experiment="'+extras[model.id]+'"')};
  document.addEventListener('click',e=>{
    const btn=e.target.closest('button');if(!btn)return;
    let d=btn.dataset;
    if(d.group){disclosed[d.group]=!(disclosed[d.group]??(entry.num.split('.')[0]===d.group||entry.num.startsWith('S')&&d.group==='S'));outline()}
    if(d.go)go(d.go);if(d.origin)toOriginal(d.origin);if(d.toEx)exercise(d.toEx);
    if(d.image&&data.images?.[d.image]){modal('插图 · '+d.image,'<img id="enlarged" alt="原图">',true);$('enlarged').src=data.images[d.image]}
    if(d.tab)renderTab(d.tab);if(d.openCode!=null)renderTab('code');if(d.lab!=null)window.scrollTo(0,0);
    if(d.settings!=null)showSettings()
  });
  document.addEventListener('keydown',e=>{
    if($('modal').open||['INPUT','TEXTAREA','SELECT'].includes(e.target.tagName)||e.metaKey||e.ctrlKey||e.altKey)return;
    if(e.key==='Escape'){document.body.classList.remove('focus');if(narrow())toggleSide(true)}
    if(e.code==='Space'&&e.target.tagName!=='BUTTON'){e.preventDefault();setRunning(!running)}
    if(e.key==='/'){e.preventDefault();search()}
    if(e.key==='ArrowLeft')position(-1);if(e.key==='ArrowRight')position(1)
  });
  let drag=null,ca=$('plot');
  ca.onpointerdown=e=>{if(spatial.has(model.id)){ca.setPointerCapture(e.pointerId);drag=[e.clientX,e.clientY,yaw,pitch]}};
  ca.onpointermove=e=>{if(!drag)return;yaw=drag[2]+.009*(e.clientX-drag[0]);pitch=drag[3]+.009*(e.clientY-drag[1]);paint()};
  ca.onlostpointercapture=ca.onpointerup=ca.onpointercancel=()=>drag=null;
  ca.ondblclick=()=>{yaw=-.42;pitch=.38;paint()};
  window.addEventListener('hashchange',openSection);
  window.addEventListener('message',e=>{
    if(window===parent||e.source!==parent||e.data?.type!=='sicm.apply')return;
    let {id,values}=e.data;
    if(!book.some(q=>q.id===id))return;
    receiving=true;linked=true;
    try{
      if(entry.id!==id)go(id,1,true);
      if(Array.isArray(values)&&values.length===model.fields.length&&values.every(Number.isFinite)){
        const next=values.map((n,i)=>{
          const [lo,hi,step]=model.fields[i].nums;
          return clamp(+((lo+M.round((n-lo)/step)*step).toFixed(9)),lo,hi)
        });
        if(next.some((x,i)=>x!==params[i])){params=next;refresh()}
      }
    }finally{receiving=false}
  })
}
const pageSource=document.documentElement.outerHTML,previous=record.last;
document.documentElement.style.setProperty('--read',record.font+'px');
try{loadBook(data);bind();toggleSide(narrow());openSection();requestAnimationFrame(loop)}
catch(e){$('lead').textContent='无法启动阅读器. '+e.message;throw e}
