// Screen coordinates 880 × 456. Geometry is sampled in model units before projection.
const C='#62e3c6',O='#ffb06d',B='#89afff',W='#f1f6f4',D='#93a9be',P='#d39bf9',Y='#f4d775';
const palette=[C,O,B,P,Y,'#7bdbff','#fa879d'];
const fmt=v=>typeof v==='string'?v:abs(v)>9999||abs(v)<.0001&&v!==0?v.toExponential(2):(+v.toFixed(4)).toString();
let ctx,yaw=-.42,pitch=.38,zoom=1;
function path(points,color=C,width=2,fill=null,dash=[]){
  if(!points.length)return;
  ctx.beginPath();let moving=true;
  for(const p of points){
    if(!p){moving=true;continue}
    const [x,y]=p;if(!Number.isFinite(x+y))throw new Error('非有限坐标');
    if(moving)ctx.moveTo(x,y);else ctx.lineTo(x,y);moving=false
  }
  if(fill){ctx.fillStyle=fill;ctx.fill()}
  if(width){ctx.strokeStyle=color;ctx.lineWidth=width;ctx.setLineDash(dash);ctx.stroke();ctx.setLineDash([])}
}
function dot([x,y],r,c=C,ring=false){
  ctx.beginPath();ctx.arc(x,y,r,0,TAU);ctx.fillStyle=c;ctx.fill();
  if(ring){ctx.strokeStyle=W;ctx.lineWidth=1.5;ctx.stroke()}
}
function ball([x,y],r,c=C){
  dot([x,y],r+8,c+'14');dot([x,y],r+4,c+'24');
  let g=ctx.createRadialGradient(x-r*.3,y-r*.4,.1,x,y,r);
  g.addColorStop(0,'#ffffff');g.addColorStop(.38,c);g.addColorStop(1,c+'85');dot([x,y],r,g)
}
function label(s,x,y,c=D,size=15,align='left'){
  ctx.fillStyle=c;ctx.font='500 '+size+'px "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Noto Sans CJK SC", sans-serif';ctx.textAlign=align;ctx.fillText(s,x,y)
}
function arrow(p,q,c=C,w=2){
  path([p,q],c,w);let a=atan2(q[1]-p[1],q[0]-p[0]);
  path([q,...[-.46,.46].map(t=>[q[0]-10*cos(a+t),q[1]-10*sin(a+t)])],c,0,c)
}
function legend(entries){
  let x=30;
  for(let [s,c] of entries){dot([x,28],4,c);label(s,x+12,34,c,16);x+=ctx.measureText(s).width+45}
}
function xy(box,xl,xh,yl,yh,xname='q',yname='p',axes=true){
  const [x,y,w,h]=box,F=(u,v)=>[x+w*(u-xl)/(xh-xl),y+h*(yh-v)/(yh-yl)];
  F.clip=fn=>{ctx.save();ctx.beginPath();ctx.rect(x,y,w,h);ctx.clip();fn();ctx.restore()};
  F.line=(ps,col=C,width=2,dash=[])=>F.clip(()=>path(ps.map(p=>p&&F(...p)),col,width,null,dash));
  F.graph=(f,col=C,width=2,dash=[])=>F.line(series(320,t=>{let x=xl+t*(xh-xl);return [x,f(x)]}),col,width,dash);
  F.mark=(u,v,col=C,r=5)=>{if(u>=xl&&u<=xh&&v>=yl&&v<=yh)dot(F(u,v),r,col,true)};
  if(axes){
    for(let i=0;i<=6;i++){
      const u=xl+i*(xh-xl)/6,v=yl+i*(yh-yl)/6;
      path([F(u,yl),F(u,yh)],'#304253',.8);path([F(xl,v),F(xh,v)],'#304253',.8);
      if(i%3===0){
        label(+u.toFixed(2),F(u,0)[0],y+h+22,D,14,'center');
        label(+v.toFixed(2),x-10,F(0,v)[1]+5,D,14,'right')
      }
    }
    if(yl<=0&&yh>=0)path([F(xl,0),F(xh,0)],'#65788c',1.2);
    if(xl<=0&&xh>=0)path([F(0,yl),F(0,yh)],'#65788c',1.2);
    label(xname,x+w+14,y+h+3,W,16);label(yname,x,y-10,W,16)
  }return F
}
const A=[65,77,344,310],R=[494,77,340,310],H=[78,76,748,328],rad=PI/180;
function rot([x,y,z],a,i=2){
  return i===0?[x,y*cos(a)-z*sin(a),y*sin(a)+z*cos(a)]:
    i===1?[x*cos(a)+z*sin(a),y,z*cos(a)-x*sin(a)]:[x*cos(a)-y*sin(a),x*sin(a)+y*cos(a),z]
}
function projection(x,y,r){
  function F(p){let [u,v,w]=rot(rot(p,yaw),pitch,0);return [x+u*r*zoom,y-(w*.82+v*.572)*r*zoom,v*.82-w*.572]}
  F.wire=(fn,c='#365365',w=1)=>path(series(90,t=>F(fn(t*TAU))),c,w);
  F.axes=len=>{for(let i=0;i<3;i++){let q=F(range(3,j=>i===j?len:0));arrow(F([0,0,0]),q,'#6989a0',1.3);label('xyz'[i],q[0]+6,q[1],D)}};
  return F
}
function toroid(F,f){
  const tor=(u,v)=>[(1+.42*cos(v))*cos(u),(1+.42*cos(v))*sin(u),.42*sin(v)];
  for(let i=0;i<28;i++)F.wire(v=>tor(i*TAU/28,v),'#36586a',1.1);
  for(let i=0;i<14;i++)F.wire(u=>tor(u,i*TAU/14),'#457383',1);
  return t=>F(tor(...f(t)));
}
function brick(F,turn){
  let vs=range(8,i=>F(turn([i&1?1:-1,i&2?.62:-.62,i&4?.24:-.24])));
  const faces=[[0,2,3,1],[4,5,7,6],[0,1,5,4],[2,6,7,3],[1,3,7,5],[0,4,6,2]];
  faces.map((ids,i)=>({ps:ids.map(j=>vs[j]),i,z:ids.reduce((s,j)=>s+vs[j][2],0)})).sort((a,b)=>a.z-b.z)
    .forEach(({ps,i})=>path([...ps,ps[0]],'#b4edde',1.2,['#23566b','#238e85','#326680','#2b5875','#bf7849','#b66b48'][i]));
  for(let i=0;i<3;i++){
    let p=F(turn(range(3,j=>j===i?1.38:0)));arrow(F([0,0,0]),p,[C,O,B][i],2.2);label('123'[i],p[0]+6,p[1]-3,W,16)
  }
  ball(vs[7],5,Y)
}
function globe(F){
  for(let j=0;j<9;j++)F.wire(s=>rot([cos(s),0,sin(s)],PI*j/9));
  for(let j=-4;j<=4;j++)F.wire(s=>[cos(s)*sqrt(1-j*j/25),sin(s)*sqrt(1-j*j/25),j/5]);
}
function plane(k,a,b,c,u,o,i){
  let t=u*o.T;
  if(k==='double'||k==='config'||k==='pend'){
    let double=k==='double',single=k==='pend',L=single?140:78,
        cur=o.s?o.s[i]:[a*t,b*t],other=double?o.d[i]:null,origin=[221,220];
    const joints=([q,r])=>{const x=221+L*sin(q),y=220+L*cos(q);return [origin,[x,y],single?[x,y]:[x+L*sin(r),y+L*cos(r)]]};
    let end=s=>joints(s)[2],trail=src=>src.slice(max(0,i-460),i+1).map(end);
    legend(single?[['摆球',C],['相轨迹',O],['分界线',D]]:double?[['轨迹 A',C],['轨迹 B  ·  +0.001 rad',O],['末端间距',B]]:[['杆 1',C],['杆 2',O],['位形环面',B]]);
    path(series(120,r=>[221+L*cos(TAU*r),220+L*sin(TAU*r)]),'#42576b',1,null,[4,6]);
    path([[221,52],[221,407]],'#3d596e',1,null,[3,6]);
    if(o.s){path(o.s.map(end),C+'32',1.2);path(trail(o.s),C,2.2)}
    if(double){path(trail(o.d),O,1.5);path(joints(other),O,2);ball(end(other),8,O)}
    let ps=joints(cur);path(ps,W,3.2);dot(origin,5,'#162437',true);ball(ps[1],11,C);if(!single)ball(ps[2],13,double?C:O);
    if(double){
      let dist=j=>hypot(...end(o.s[j]).map((x,k)=>(x-end(o.d[j])[k])/L));
      let F=xy(R,0,16,0,4,'t','Δr');
      F.line(o.s.map((s,j)=>[j/75,dist(j)]),B+'65',1);
      F.line(o.s.slice(0,i+1).map((s,j)=>[j/75,dist(j)]),B,2);F.mark(t,dist(i),B);
      return ['末端距离',dist(i),'机械能',doubleEnergy(cur),'能量漂移',doubleEnergy(cur)-doubleEnergy(o.s[0])]
    }
    if(single){
      let [q,v]=cur,m=max(7,2*sqrt(G/c)+.5,...o.s.map(x=>abs(x[1])+.4)),F=xy(R,-PI,PI,-m,m,'θ','ω');
      for(let d of [-1,1])F.graph(z=>d*2*sqrt(G/c)*cos(z/2),D,1,[5,5]);
      F.line(o.s.map(([x,y],j)=>j&&abs(wrap(x)-wrap(o.s[j-1][0]))>PI?null:[wrap(x),y]),O);F.mark(wrap(q),v,O);
      let T=.5*sq(c*v),V=G*c*(1-cos(q));return ['动能',T,'势能',V,'总能量',T+V]
    }
    let f=toroid(projection(637,233,135),t=>[a*t,b*t]);path(series(340,r=>f(r*t)),B,2);ball(f(t),8,O);
    return ['第一角',wrap(a*t),'第二角',wrap(b*t),'自由度',2]
  }
  if(['action','quadrature','variation','free'].includes(k)){
    let T=k==='quadrature'||k==='variation'?1:b,F=xy(A,0,T,k==='free'?-2.2:-1.1,2.2,'t','q');
    if(k==='variation'){
      const [f,d,ds]=variation(a,b),g=x=>sin(PI*x)+b*f(x);
      legend([['原路径',D],['变分后',C],['局部扰动 η',O]]);
      F.graph(x=>sin(PI*x),D);F.graph(g,C,3);F.mark(u,g(u));let J=xy(R,0,1,-.1,1.1,'t','η');
      J.graph(f,O);J.mark(u,f(u),O);return ['一阶变分',d,'实际 ΔS',ds,'线性预测',d*b]
    }
    let free=k==='free',q=t=>free?a*t/T:t/T+a*sin(PI*t/T),S=x=>free?x*x/(2*T):action(x,T);
    legend([['参考路径',D],['试探路径',C],['作用量',O]]);
    for(let j=-3;j<=3;j++)F.graph(t=>free?j*.5*t/T:t/T+.23*j*sin(PI*t/T),'#40556a',1);
    F.graph(q,C,2.6);F.mark(T*u,q(T*u));
    if(k==='quadrature'){const ps=series(b,r=>[r,q(r)]);F.line(ps,O,1.5);ps.forEach(p=>F.mark(...p,O,2.8))}
    let n=free?2:1,J=xy(R,-n,n,0,S(n)*1.1,free?'q₁':'a','S');
    J.graph(S,O,2.7);J.mark(a,S(a),O,6);
    if(k==='quadrature'){let z=discreteAction(a,b);J.mark(a,z,C);return ['连续作用量',S(a),'离散作用量',z,'绝对误差',abs(S(a)-z)]}
    return [free?'末端位置':'扰动振幅',a,'作用量',S(a),free?'末动量':'一阶导数',free?a/T:a*PI*PI/(2*T)]
  }
  if(['kepler','polar','rotating','orbit3','central','spin'].includes(k))return orbit(k,a,b,c,u,o,i);
  return null
}
function orbit(k,a,b,c,u,o,i){
  let central=k==='central',spinny=k==='spin',rotating=k==='rotating',e=central?b:a,t=u*(spinny?o.T:TAU),arg=['kepler','polar'].includes(k)?b:0;
  let pos=t=>kepler(t,e,arg),[x,y,r,v,w,h]=pos(t);
  if(k==='orbit3'){
    let F=projection(454,233,143),f=t=>F(rot([...pos(t).slice(0,2),0],b,0));
    legend([['轨道平面',C],['角动量',O],['拖动旋转',D]]);F.axes(1.34);
    for(let j=0;j<12;j++)path([F([0,0,0]),f(j*TAU/12)],'#36596d',1);
    path(series(200,z=>f(z*TAU)),C,2);arrow(F([0,0,0]),F(rot([0,0,1.25],b,0)),O,3);
    ball(F([0,0,0]),13,Y);ball(f(t),10,C);return ['距离 r',r,'角动量',h,'倾角',b]
  }
  let P0=([x,y])=>[232+126*(x+e*cos(arg)),229-126*(y+e*sin(arg))],Q=P0([0,0]),V=P0([x,y]);
  legend([[spinny?'长轴朝向':rotating?'惯性系':'轨道',C],[central?'有效势':spinny?'自转速率':rotating?'共转系':k==='polar'?'切向分量':'等时扇面',O]]);
  path(series(200,r=>P0(pos(r*TAU))),'#598597',1.8);
  if(!central&&!spinny&&!rotating)for(let j=0;j<12;j++){
    let pts=series(22,z=>P0(pos((j+z)*TAU/12)));path([Q,...pts,Q],O+'66',.8,j%2?O+'15':O+'2d')
  }
  path([Q,V],D,1.4);ball(Q,12,Y);ball(V,8,C);
  if(spinny){
    let [q,p]=o.s[i];path([-1,1].map(d=>[V[0]+d*22*cos(q),V[1]-d*22*sin(q)]),C,6);
    curvePanel(R,o.s,t,o.T,[1],[O],i,'ω');
    return ['公转角',atan2(y,x),'自转速率',p,'长轴偏角',wrap(2*(q-atan2(y,x)))/2]
  }
  if(rotating){
    let f=s=>rot([...pos(s).slice(0,2),0],-b*s),F=xy(R,-1.95,1.95,-1.95,1.95,'X','Y');
    F.line(series(280,z=>f(TAU*z)),O,2);F.mark(...f(t).slice(0,2),O);
    return ['距离 r',r,'共转角',wrap(atan2(y,x)-b*t),'新能量',-.5-b*h]
  }
  if(central){
    let l=sq(a)/(1-b*b),U=s=>.5*sq(a/s)-1/s,X=xy(R,.25*a*a,l*(1+e)*1.2,-.6/sq(a),.35/sq(a),'r','V');
    X.graph(U,O);X.graph(()=>-.5/l,C);X.mark(l*r,U(l*r),O);
    return ['距离 r',l*r,'近心距',l*(1-e),'远心距',l*(1+e)]
  }
  let vr=(x*v+y*w)/r,vt=h/r,sc=58/max(1,hypot(v,w));
  let U=[V[0]+sc*vr*x/r,V[1]-sc*vr*y/r],Z=[V[0]+sc*v,V[1]-sc*w];
  arrow(V,U,B);arrow(U,Z,O);arrow(V,Z,C);
  let F=xy(R,0,TAU,0,max(2,sqrt((1+e)/(1-e))+.1),'M','r, |v|');
  F.graph(s=>pos(s)[2],C);F.graph(s=>hypot(...pos(s).slice(3,5)),O);F.mark(t,r);F.mark(t,hypot(v,w),O);
  return k==='polar'?['径向速度',vr,'横向速度',vt,'速率',hypot(v,w)]:['距离 r',r,'角动量',h,'比能',.5*(v*v+w*w)-1/r]
}
function curvePanel(box,ss,t,T,idx,colors,i,tag,mode=''){
  let lo=Infinity,hi=-Infinity;
  for(const s of ss)for(const j of idx){lo=min(lo,s[j]);hi=max(hi,s[j])}
  const discrete=mode==='step',x0=discrete?1:0,x1=discrete?ss.length:T;
  const mid=mode?(lo+hi)/2:0,dx=max(.012,abs(hi-mid),abs(lo-mid))*1.08;
  let F=xy(box,x0,x1,mid-dx,mid+dx,discrete?'n':'t',tag);
  idx.forEach((j,v)=>{
    F.line(ss.map((p,k)=>[x0+k*(x1-x0)/(ss.length-1),p[j]]),colors[v],1.9);
    F.mark(discrete?i+1:t,ss[i][j],colors[v],4)
  });
  return F
}
