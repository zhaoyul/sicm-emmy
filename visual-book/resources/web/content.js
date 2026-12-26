// Parse a local Org file as inert data. Never run Scheme or source blocks from the reader.
function parseModels(s){return Object.fromEntries(s.trim().split('\n').map(line=>{
  let [key,eq,...r]=line.split('|'),[id,...title]=key.split(' '),comp=r.splice(2,1)[0].split(' ').map(Number);
  let fields=r.map(t=>{let a=t.split(' ');return {nums:a.splice(-4).map(Number),label:a.join(' ')}});
  return [id,{id,title:title.join(' '),eq,comp,fields}]
}))}
function guide(s){
  return s.trim().split('\n').map(line=>{
    const [h,key,question,note]=line.split('|'),i=h.indexOf(' ');
    return {id:h.slice(0,i),title:h.slice(i+1),key,question,note,body:'',figs:[],ex:[],code:0}
  });
}
function secondEdition(items){
  const by=Object.fromEntries(items.map(m=>[m.id,m])),out=[];
  const add=(n,id,label)=>out.push({...by[id],num:n,title:label||by[id].title});
  const branch=(n,source)=>{for(const q of items)if(q.id===source||q.id.startsWith(source+'.'))add(n+q.id.slice(source.length),q.id)};
  const seq=(ch,x,y,src=ch,delta=0)=>{for(let j=x;j<=y;j++)branch(ch+'.'+j,src+'.'+(j+delta))};
  add('0','0');add('1','1');['1.2','1.3','1.1'].forEach((s,j)=>add('1.'+(j+1),s));
  seq(1,4,7);add('1.8','1.8');for(let j of [1,2,3])add('1.8.'+j,'1.8.'+j);
  add('1.8.4','S1');add('1.8.5','1.8.4');seq(1,9,12);
  add('2','2');seq(2,1,5);add('2.6','2.8');add('2.7','2.7');branch('2.8','2.9');add('2.9','2.12');seq(2,10,11);
  add('2.11.3','S2');add('2.12','2.13','非奇异坐标与四元数');add('2.12.1','S3');seq(2,13,14,2,1);
  add('3','3');seq(3,1,5);add('3.6','3.6');for(let j of [1,2,3])add('3.6.'+j,'3.6.'+j);
  add('3.6.4','S4');add('3.6.5','3.6.4');seq(3,7,11);
  add('4','4');seq(4,1,6);add('4.7','S5');add('4.8','S6');
  add('5','5');add('5.1','5.1');add('5.2','5.2');add('5.2.1','5.2.3');add('5.2.2','5.2.4','正则条件的抽象');
  add('5.3','5.3');branch('5.4','5.6');branch('5.5','5.4');add('5.6','5.5');add('5.7','S7');add('5.8','S8');
  add('6','5.7','正则演化');branch('6.1','5.8');branch('6.2','5.7');seq(6,3,6,5,6);add('6.7','S9');
  add('7','6');seq(7,1,4,6);add('7.5','S10');add('7.6','6.5');add('8','8');add('9','7');
  return out
}
const safe=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const mathRx=/\\\[([\s\S]*?)\\\]|\\\(([\s\S]*?)\\\)|\$\$([\s\S]*?)\$\$|\$([^$\n]+)\$|(\\begin\{(?:align\*|multline\*|pmatrix|bmatrix)\}[\s\S]*?\\end\{(?:align\*|multline\*|pmatrix|bmatrix)\})/g;
function paragraph(s){
  let chunks=[];
  s=s.replace(mathRx,(_,d,l,dd,ll,env)=>{
    // A line integral with two consecutive lower limits has its destination first.
    let raw=(d??l??dd??ll??env).trim()
      .replace(/\\int_(\{(?:[^{}]|\{[^{}]*\})*\})_(?=\{)/g,'\\int^$1_');
    let style=l||ll?'inline':'display';
    chunks.push('<span class="math '+style+'">'+safe(raw)+'</span>');
    return '\u0001'+(chunks.length-1)+'\u0001'
  });
  return safe(s).replace(/\*([^*\n]{1,75})\*/g,'<strong>$1</strong>')
    .replace(/(?:=|~)([^=~\n]{1,55})(?:=|~)/g,(full,v)=>/^\S.*\S$/.test(v)&&!/[.+()]/.test(v)&&full[0]===full.at(-1)?'<code>'+v+'</code>':full)
    .replace(/\[fn:(\d+)\]/g,'<sup>[$1]</sup>').replace(/\u0001(\d+)\u0001/g,(_,i)=>chunks[+i]);
}
const omittedFigures=[
 ['1.10.2','1_10','圆轮在斜面上无滑滚动, 路程与转角相互约束.'],
 ['3.6.1','3_13','驱动频率接近两倍固有频率时的频闪截面.'],
 ['3.6.1','3_14','高频驱动下, 倒置平衡点附近的规则岛.'],
 ['3.7','3_24','规则轨迹之间的距离随时间变化.'],
 ['5.3','5_02','相空间区域在正则平面上的投影.'],
 ['6.4.1','6_11','加大驱动后相邻共振区的分界发生变化.']
];
function importOrg(raw,items){
  let ids=Object.fromEntries(items.map(item=>[item.id,item])),sections=[],part=null,chapter=-1;
  const lines=raw.replace(/\r/g,'').replace(/#\+BEGIN_SRC latex[ \t]*\n([\s\S]*?)#\+END_SRC/gi,'\n$1\n')
    .replace(/^(.*\S.*?)#\+BEGIN_SRC scheme (.+?)#\+END_SRC(.*)$/gm,'$1\n#+BEGIN_SRC scheme\n$2\n#+END_SRC\n$3')
    .replace(/希望这些内容对你有帮助! 如果你有任何问题或需要进一步的解释,\s*请随时告诉我\.\s*😊/g,'')
    .split('\n');
  for(let j=0;j<lines.length;j++){
    let s=lines[j],key=s.match(/^\*+\s+(\d+\.\d+(?:\.\d+)?)\s/);
    if(/^\* /.test(s)||key){
      const id=key?key[1]:String(++chapter);
      if(!ids[id])throw Error('无法匹配目录 '+id);
      part={id,lines:[]};sections.push(part)
    }else if(part)part.lines.push(s)
  }
  const missing=items.filter(it=>!it.id.startsWith('S')&&!sections.some(s=>s.id===it.id));
  if(missing.length||sections.length!==128)throw Error('需要六章版 Org 译稿. 缺少 '+missing.slice(0,3).map(m=>m.id).join(', '));
  let counter=0,images=0,exercises=0,primary=0;
  for(const part of sections){
    const item=ids[part.id],out=[],ls=part.lines;item.ex=[];item.figs=[];item.code=0;
    let buf=[],caption='',quote=false;
    function flush(){if(!buf.length)return;
      const txt=buf.join('\n').trim();buf=[];
      if(!txt)return;
      if(/^\[fn:\d+/.test(txt)){
        let m=txt.match(/^\[fn:(\d+)\]?:?\s*([\s\S]*)/);out.push('<aside class="foot"><b>注 '+m[1]+'</b> '+paragraph(m[2])+'</aside>')
      }else out.push('<p'+(quote?' class="quote"':'')+'>'+paragraph(txt)+'</p>')
    }
    function figure(name,caption){
      let id=name.replace('Figure_','').replace('.png','').replace('_0','.').replace('_','.');
      if(item.figs.some(f=>f.name===name))return;
      item.figs.push({id,name,caption});images++;
      out.push('<figure id="fig-'+id+'"><button class="image" data-image="'+name+'"><img loading="lazy" data-file="'+name+'" alt="图 '+id+'"></button><figcaption>'+paragraph(caption||'图 '+id)+'</figcaption></figure>')
    }
    for(let j=0;j<ls.length;j++){
      let s=ls[j].trim(),m;
      if(!s){flush();continue}
      if(s.startsWith('#+')||s.startsWith('**')||s.startsWith('[fn:')||s.startsWith('[[')||s.startsWith(': '))flush();
      if((m=s.match(/^#\+BEGIN_SRC\s+scheme/i))){
        let code=[];while(++j<ls.length&&!/^#\+END_SRC/i.test(ls[j]))code.push(ls[j]);
        counter++;item.code++;
        out.push('<details class="scheme" id="code-'+counter+'"><summary>Scheme · '+String(counter).padStart(3,'0')+'　'+safe(code[0]?.trim().slice(0,54)||'例程')+'</summary><pre>'+safe(code.join('\n'))+'</pre></details>');
      }else if((m=s.match(/^\*+ 练习\s+(\d+\.\d+)[:：]?\s*(.*)$/))){
        const title=m[2]||'练习 '+m[1];item.ex.push({id:m[1],title});exercises++;
        out.push('<h3 class="exercise" id="ex-'+m[1]+'">练习 '+m[1]+(m[2]?'　'+paragraph(m[2]):'')+'</h3><div data-ex="'+m[1]+'"></div>')
      }else if((m=s.match(/^\*+\s+(.*)/)))out.push('<h3>'+paragraph(m[1])+'</h3>');
      else if((m=s.match(/^#\+CAPTION:\s*(.*)/i)))caption=m[1];
      else if((m=s.match(/^\[\[(?:file:)?(?:\.\/)?sicm_images\/(Figure_\d+_\d+\.png)\]\]/))){figure(m[1],caption);caption='';primary++}
      else if(/^#\+BEGIN_QUOTE/i.test(s))quote=true;
      else if(/^#\+END_QUOTE/i.test(s))quote=false;
      else if(s.startsWith('#+'))continue;
      else if(/^: /.test(s)){let a=[s.slice(2)];while(/^: /.test(ls[j+1]))a.push(ls[++j].slice(2));out.push('<pre class="result">'+safe(a.join('\n'))+'</pre>')}
      else {if(buf[0]?.startsWith('[fn:'))flush();buf.push(s)}
    }
    flush();
    for(const [id,num,desc] of omittedFigures)if(id===part.id&&!raw.includes('sicm_images/Figure_'+num+'.png'))figure('Figure_'+num+'.png','图 '+num.replace('_0','.').replace('_','.')+'　'+desc);
    item.body=out.join('\n'); item.search=part.lines.join('\n').toLowerCase()
  }
  return {sections:sections.length,images,exercises,counter,primary}
}
