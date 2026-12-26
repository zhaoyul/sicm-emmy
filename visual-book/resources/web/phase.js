function phaseArt(k,a,b,c,u,o,i){
  let t=u*o.T;
  if(o.lanes){
    let [xl,xh,yl,yh,xn,yn]=k==='henon'?[-.62,.92,-.64,.64,'y','pᵧ']:k==='strobe'?[-PI,PI,-5,5,'θ','ω']:k==='tangle'?[-PI,PI,-PI,PI,'q−π','p']:[-PI,PI,-PI,PI,'q','p'];
    let F=xy(H,xl,xh,yl,yh,xn,yn),nn=0;
    legend(k==='tangle'?[['不稳定流形',C],['稳定流形',O]]:[[k==='henon'?'正向过零':k==='map'?'标准映射':'每周期一次',C],['不同颜色对应不同初态',D]]);
    F.clip(()=>o.lanes.forEach((lane,j)=>{
      let col=k==='tangle'?(j<2?C:O):palette[j%7],m=max(1,floor(lane.length*(.22+.78*u)));
      ctx.fillStyle=col;ctx.globalAlpha=k==='tangle'?.47:.88;
      for(let q=0;q<m;q++){let s=lane[q],[x,y]=F(...s);if(s[1]>=yl&&s[1]<=yh&&s[0]>=xl&&s[0]<=xh){ctx.fillRect(x,y,1.85,1.85);nn++}}
      ctx.globalAlpha=1;if(lane[m-1])F.mark(...lane[m-1],col,2.6)
    }));
    return ['图内采样点',nn,k==='tangle'?'延拓次数':'轨迹条数',k==='tangle'?b:o.lanes.length,k==='henon'?'能量':k==='strobe'?'驱动周期':'K',k==='strobe'?TAU/b:a]
  }
  if(k==='cloud'){
    legend([['初始轮廓',O],['当前相点',C],['角度展开',D]]);
    let F=xy(H,-4,4,-2.8,2.8,'q','p');
    let ps=o.s[i];F.line([0,16,288,272,0].map(j=>o.s[0][j]),O,1.5,[5,5]);
    F.clip(()=>{for(let j=0;j<17;j++){
      F.line(range(17,m=>ps[17*j+m]),C+'60',1);F.line(range(17,m=>ps[17*m+j]),B+'60',1);
      for(let m=0;m<17;m++)dot(F(...ps[17*m+j]),2.2,j===8||m===8?Y:C)
    }});
    return ['相点数',ps.length,'理论面积',b*b,'单步行列式',1]
  }
  if(k==='diverge'||k==='rotation'){
    let d=k==='diverge',s=o.s[i],F=xy(A,-PI,PI,-PI,PI,'q','p');
    legend([['相点',C],[d?'距离的常用对数比':'平均转数',O]]);
    for(let j=0;j<=i;j++)dot(F(...o.s[j]),2.2,C);
    F.mark(s[0],s[1]);curvePanel(R,o.s,t,o.T,[d?3:2],[O],i,d?'log₁₀':'ρ','step');
    return d?['迭代数',i+1,'当前距离',s[4],'有限步指数',log(s[4]/1e-9)/(i+1)]:['迭代数',i+1,'平均转数',s[2],'与黄金分割比差',s[2]-(sqrt(5)-1)/2]
  }
  if(k==='three'){
    const F=xy(H,-2.1,2.1,-1.06,1.06,'x','y');
    legend([['可达区域',C],['阴影禁区',B],['零速度线',O]]);
    if(!o.bg){
      o.bg=[];
      for(let j=0;j<328;j+=3)for(let m=0;m<748;m+=3){
        let x=m/748*4.2-2.1,y=1.06-j/328*2.12,d=jacobi(x,y,a)-b;
        if(d<0||d<.014)o.bg.push([78+m,76+j,abs(d)<.014?O:'#375680'])
      }
    }
    for(let [x,y,col] of o.bg){ctx.fillStyle=col;ctx.fillRect(x,y,3,3)}
    ball(F(-a,0),14,C);ball(F(1-a,0),9,C);
    let x=4*u-2,d=jacobi(x,0,a)-b;F.mark(x,0,d<0?O:C,6);
    return ['扫描 x',x,'允许速度平方',d<0?'不可达':d,'C',b]
  }
  if(['islands','resonance','overlap','higher','drive'].includes(k)){
    const N=k==='islands'?a:1,eps=k==='islands'?b:k==='drive'?c:a,multi=['overlap','higher'].includes(k);
    let centers=multi?[-b/2,b/2]:[k==='resonance'?b:0],m=multi?3.35:k==='drive'?3:3.15;
    let F=xy(H,-PI,PI,-m,m,'q','p'),widths=[];
    legend([[multi?'共振 1':'共振岛',C],[multi?'共振 2':'分界线',O]]);
    centers.forEach((p,l)=>{
      let v=k==='higher'&&l===1?eps**2:eps,col=l?O:C; widths.push(2*sqrt(v));
      for(let j=1;j<=12;j++)for(let d of [-1,1]){
        let pts=series(520,z=>{let q=TAU*z-PI,y=2*v*(j/6-1+cos(N*q));return y<0?null:[q,p+d*sqrt(y)]});
        F.line(pts,j===12?(multi?col:O):col+'88',j===12?2.5:1.2)
      }
      for(let j=0;j<N;j++){
        let q=wrap(j*TAU/N);F.mark(q,p,col,4);F.mark(wrap(q+PI/N),p,Y,3)
      }
      if(k!=='drive'){
        const th=u*TAU,ang=2*M.asin(.65*sin(th))/N;F.mark(ang,p+1.3*sqrt(v)*cos(th),W,4)
      }
    });
    if(k==='drive'){
      o.s.forEach(([q,p])=>dot(F(wrap(q),p),1.2,B));let [q,p]=o.s[i];F.mark(wrap(q),p,Y,6);
      return ['相对角',wrap(q),'相对转速',p,'初始状态',.5*sq(a-b)<2*c?'锁定':.5*sq(a-b)>2*c?'滑移':'临界']
    }
    return multi?['半宽 1',widths[0],'半宽 2',widths[1],'重叠参数',(widths[0]+widths[1])/b]:['岛数',N,'共振半宽',widths[0],'共振中心',centers[0]]
  }
  return null
}
function transformArt(k,a,b,c,u,o,i){
  if(['canonical','fixed','scale','stretch','swap','generator','saddle'].includes(k)){
    let z=1,mat=[1,0,0,1],tag='变换后',hint='det M',v=1;
    if(k==='canonical')mat=[a**u,0,u*b,a**-u];
    if(k==='scale'){mat=[a**u,0,0,a**-u];z=b}
    if(k==='generator'){mat=[1,0,-a*u,1];z=b}
    if(k==='stretch'){mat=[exp(a*u),0,0,exp(-a*u)];z=b}
    if(k==='swap'){let f=u*PI/2;mat=[cos(f),sin(f)/a,-sin(f)*a,cos(f)];z=b}
    if(k==='fixed'){let K=a*(b?-1:1);mat=[1+u*u*K,u,u*K,1];hint='末态矩阵迹';v=2+K;tag='局部扰动'}
    if(k==='saddle'){let r=sqrt(abs(a)),t=u*2.8,y=a>0?cos(r*t):M.cosh(r*t),s=r?(a>0?sin(r*t):M.sinh(r*t))/r:t;
      mat=[y,s,-a*s,y];z=b;hint='曲率';v=a;tag='切向流'}
    let [U,V,X,Y0]=mat,fn=([x,y])=>[U*x+V*y,X*x+Y0*y],h=max(1.4,1.1*max((abs(U)*z+abs(V)),(abs(X)*z+abs(Y0))));
    legend([['初始网格',D],[tag,C],[k==='scale'?'仅缩放位置的反例':'基向量',O]]);
    [A,R].forEach((rect,j)=>{
      let f=j?fn:v=>v,F=xy(rect,-h,h,-h,h,'q','p');
      for(let n=-5;n<=5;n++){
        let p=n/5; for(let l of [[[-z,p],[z,p]],[[z*p,-1],[z*p,1]]])F.line(l.map(f),j?C:D,n%5===0?2.3:1.1)
      }
      if(k==='scale'&&j)F.line([[-z,-1],[z,-1],[z,1],[-z,1],[-z,-1]].map(([x,y])=>[x*a**u,y]),O,2,[6,4]);
      F.line(series(90,r=>f([z*cos(r*TAU),sin(r*TAU)])),B,1.8);
      arrow(F(0,0),F(...f([z,0])),O);arrow(F(0,0),F(...f([0,1])),Y)
    });
    return ['行列式',U*Y0-V*X,'面积',4*z,hint==='det M'?'变换进度':hint,hint==='det M'?fmt(100*u)+'%':v]
  }
  if(['gauge','loop','hj','phase','bracket'].includes(k)){
    let h=k==='hj',br=k==='bracket',p=k==='phase',l=k==='loop',m=p?a:1,
        w=h||br?b:p?sqrt(b/a):1,amp=h?sqrt(2*a/w):p||br?1:b,
        z=u*TAU,q=amp*cos(z),v=-m*w*amp*sin(z),lambda=h||p||br?0:a,
        base=s=>[amp*cos(s),-m*w*amp*sin(s)],trans=s=>{let [x,y]=base(s);return [x,y+lambda*x]},
        scale=max(amp,m*w*amp+amp*abs(lambda))*1.1,F=xy(A,-scale,scale,-scale,scale,'q','p');
    legend([['原始相轨迹',C],[h?'角变量':br?'观测量与导数':p?'动量':'变换后',O]]);
    F.line(series(190,s=>base(s*TAU)),C,2.5);F.mark(q,v);
    if(!p&&!br&&!h){F.line(series(190,s=>trans(s*TAU)),O,2.5);F.mark(...trans(z),O)}
    if(h){let Q=xy(R,0,TAU,0,2.25,'φ','J');Q.graph(()=>a,O);Q.mark(z,a,O);
      return ['作用量',a,'能量',a*w,'围成面积',TAU*a]}
    if(l){
      let I=s=>b*b*(s/2-sin(2*s)/4),J=s=>I(s)-.5*a*sq(b*sin(s)),Q=xy(R,0,TAU,-.7*b*b,4*b*b,'φ','积分');
      Q.graph(I,C);Q.graph(J,O);Q.mark(z,I(z));Q.mark(z,J(z),O);
      return ['原积分',I(z),'新积分',J(z),'整圈积分',PI*b*b]
    }
    let f=s=>{let [x,y]=base(s);return br?(a===1?[x,y]:a===2?[y,-w*w*x]:[x*y,y*y-w*w*x*x]):[x,y+lambda*x]};
    let ps=series(240,r=>f(r*TAU));curvePanel(R,ps,z,TAU,[0,1],[C,O],M.round(u*240),br?'F, dF/dt':'q, P');
    return br?['观测量',f(z)[0],'泊松括号',f(z)[1],'相位',z]:['位置',q,'动量',v+lambda*q,p?'总能量':'动量差',p?b/2:lambda*q]
  }
  return null
}
function chart(k,a,b,c,u,o,i){
  let t=u*o.T;
  if(k==='legendre'){
    const F=xy(A,-4,4,-5,9,'v','L'),J=xy(R,-2,2,-.5,4.5,'p','H'),v=a/b,h=.5*a*v;
    legend([['拉格朗日量',C],['切线',O],['哈密顿量',B]]);
    F.graph(x=>.5*b*x*x,C);F.graph(x=>a*x-h,O);F.mark(v,h,O);F.mark(8*u-4,.5*b*sq(8*u-4),C);
    J.graph(x=>.5*x*x/b,B);J.mark(a,h,B);return ['切点 v',v,'动量 p',a,'H',h]
  }
  if(['integrator','flow','split'].includes(k)){
    const s=o.s[i],m=max(1.6*b,...o.s.map(v=>hypot(v[0],v[1])))*1.06,F=xy(A,-m,m,-m,m,'q','p'),E=(s,n)=>.5*(sq(s[n])+sq(s[n+1]));
    legend([[k==='integrator'?'显式欧拉':'先漂移',O],['先踢',B],['对称分裂',C],['精确解',W]]);
    for(let j of [0,2,4,6]){
      let col=[O,B,C,W][j/2];
      F.line(o.s.map(q=>q.slice(j,j+2)),col,1.8);F.mark(s[j],s[j+1],col,4)
    }
    let J=xy(R,0,o.T,0,.5*m*m,'t','H');
    for(let j of [0,2,4,6])J.line(o.s.map((q,r)=>[a*r,E(q,j)]),[O,B,C,W][j/2],1.65);
    J.mark(i*a,E(s,0),O);
    return ['橙线能量',E(s,0),'蓝线能量',E(s,2),'对称法能量',E(s,4)]
  }
  if(k==='extended'){
    let s=o.s[i];legend([['系统能量 H',C],['时间动量',O],['扩展能量',B]]);
    curvePanel(H,o.s.map(v=>[v[3],v[2],v[3]+v[2]]),t,o.T,[0,1,2],[C,O,B],i,'H');
    return ['H',s[3],'时间动量',s[2],'扩展能量',s[2]+s[3]]
  }
  if(k==='kapitza'){
    let [q,p]=o.s[i],V=z=>-cos(z)+.25*sq(a*b*sin(z)),F=xy(A,0,TAU,-1.2,1.25+.25*sq(a*b),'θ','V');
    legend([['平均有效势',C],['真实快方程的角度',O]]);F.graph(V);F.mark(wrap(q-PI)+PI,V(q));
    curvePanel(R,o.s.map(([x])=>[wrap(x-PI)]),t,o.T,[0],[O],i,'θ−π');
    return ['顶部曲率',.5*sq(a*b)-1,'当前偏转',wrap(q-PI),'平均势判断',a*b>sqrt(2)?'局部稳定':'未稳定']
  }
  const specs={
    residual:[TAU,x=>[cos(a*x),(b-a*a)*cos(a*x)],['试探位置','残差']],
    jet:[TAU,x=>[b*cos(a*x),-a*b*sin(a*x),-a*a*b*cos(a*x)],['位置','速度','加速度']],
    lie:[b,x=>[cos(x),taylor(x,a)],['精确解','李级数']],
    rotor:[12,x=>[o.s[M.round(x/12*900)][1],a+b*(cos(a*x)-1)/a,a],['数值动量','一阶近似','无扰动量']],
    secular:[b,x=>[cos(x*sqrt(1+a)),cos(x)-a*x*sin(x)/2,cos((1+a/2)*x)],['精确解','直接展开','修正频率']],
    beats:[60,x=>[cos(b*x)+cos((a+b)*x),2*cos(a*x/2),-2*cos(a*x/2)],['合成波','上包络','下包络']],
    compose:[PI,x=>[sin(b*x)**a,x**a*sin(b*x)],['函数复合','函数乘积']]
  };
  const [T,f,names]=specs[k],S=o.chart||(o.chart=series(720,x=>f(x*T))),j=M.round(u*720),z=S[j];
  legend(names.map((name,i)=>[name,palette[i]]));curvePanel(H,S,u*T,T,range(names.length,i=>i),palette,j,k==='compose'?'y':k==='rotor'?'p':'f',k==='rotor'?'fit':'');
  return [names[0],z[0],names[1],z[1],names[2]||'差值',z[2]??z[1]-z[0]]
}
function draw(canvas,key,params,u,o){
  ctx=canvas.getContext('2d');ctx.setTransform(canvas.width/880,0,0,canvas.height/456,0,0);
  ctx.fillStyle='#101f32';ctx.fillRect(0,0,880,456);
  ctx.lineJoin='round';ctx.lineCap='round';
  for(let x=16;x<880;x+=24)for(let y=58;y<456;y+=24){ctx.fillStyle='#2c4054';ctx.fillRect(x,y,1.1,1.1)}
  let v=[key,...params.slice(0,2),params[2],u,o,o.s?M.round(u*(o.s.length-1)):0];
  return plane(...v)||space(...v)||phaseArt(...v)||transformArt(...v)||chart(...v)
}
