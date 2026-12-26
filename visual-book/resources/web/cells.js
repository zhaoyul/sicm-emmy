// Small, bounded arithmetic subset. No eval, function construction or host interop.
function calculate(src,params){
  const [a,b,c=0]=params,env={a,b,c,pi:Math.PI,rad:Math.PI/180};
  const ops={'+':(...xs)=>xs.reduce((s,x)=>s+x,0),'*':(...xs)=>xs.reduce((s,x)=>s*x,1),
    '-':(x,...xs)=>xs.length?xs.reduce((s,v)=>s-v,x):-x,'/':(x,...xs)=>xs.length?xs.reduce((s,v)=>s/v,x):1/x,sq:x=>x*x};
  for(const n of ['sin','cos','tan','sqrt','pow','exp','log','abs'])ops['Math/'+n]=Math[n];
  const ts=src.match(/[()]|[^\s(),]+/g)||[];
  if(ts.length>240)throw Error('表达式过长');
  let j=0;
  function expr(){
    const tok=ts[j++];
    if(tok==='('){
      const sym=ts[j++];if(!Object.hasOwn(ops,sym))throw Error('未支持的运算符 '+sym);
      let args=[];while(j<ts.length&&ts[j]!==')')args.push(expr());
      if(ts[j++]!==')')throw Error('缺少右括号');
      if((sym==='sq'||sym.startsWith('Math/'))&&args.length!==(sym==='Math/pow'?2:1))throw Error('参数个数不对');
      return ops[sym](...args)
    }
    if(Object.hasOwn(env,tok))return env[tok];
    if(/^[+-]?(?:\d+\.?\d*|\.\d+)(?:[Ee][+-]?\d+)?$/.test(tok))return Number(tok);
    throw Error('请检查 '+(tok||'表达式'))
  }
  const val=expr();if(j!==ts.length||!Number.isFinite(val))throw Error('无法得到有限结果');return val
}
