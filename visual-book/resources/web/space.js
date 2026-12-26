function space(k,a,b,c,u,o,i){
  let t=u*o.T;
  if(k==='rigid'||k==='polhode'){
    let s=o.s[i],L=hypot(...s.slice(0,3)),q=s.slice(3,7),turn=v=>quaternion(q,v),n=s.slice(0,3).map(x=>x/L),J=turn(n);
    let F=projection(224,228,108),Q=projection(654,231,147);
    legend([['体轴 1',C],['体轴 2',O],['体轴 3',B],['空间角动量',Y],['拖动转动视角',D]]);
    brick(F,turn);arrow(F([0,0,0]),F(J.map(x=>1.55*x)),Y,2.8);
    globe(Q);let g=v=>Q(v.slice(0,3).map(x=>x/L));path(o.s.map(g),O+'72',1.4);path(o.s.slice(0,i+1).map(g),O,2.6);
    arrow(Q([0,0,0]),Q(n),C);ball(Q(n),7,O);
    label('空间中的姿态',224,427,D,16,'center');label('体坐标中的角动量',654,427,D,16,'center');
    return ['角动量模长',L,'转动动能',s[7],'中间轴分量',s[1]]
  }
  if(k==='torus'||k==='helix'){
    let helix=k==='helix',F=projection(440,236,helix?89:145),T=helix?TAU*2:TAU*b;
    legend([[helix?'螺旋轨道':'环面绕线',C],['当前位置',O],['拖动转动视角',D]]);
    let f=helix?x=>F([a*cos(x),a*sin(x),b*(x-T/2)]):toroid(F,x=>[x,a*x]);
    if(helix){F.axes(1.6);for(let j=-2;j<=2;j++)F.wire(x=>[a*cos(x),a*sin(x),b*j*PI])}
    let ps=series(helix?300:3000,r=>f(T*r));path(ps,C+'33',1.2);path(ps.slice(0,floor(u*(ps.length-1))+1),C,2);ball(f(u*T),9,O);
    return helix?['转角',T*u,'路程',T*u*hypot(a,b),'高度',b*T*(u-.5)]:['外圈数',u*b,'内圈数',a*u*b,'距起点',hypot(...f(T*u).map((x,i)=>(x-f(0)[i])/(145*zoom)))]
  }
  if(['euler','axes','top','quaternion'].includes(k)){
    let F=projection(350,233,133),q=u*TAU,ang=a*rad,S=b*rad,turn,info;
    if(k==='axes'){
      turn=v=>rot(rot(v,ang*u,0),S*u);
      let alt=v=>rot(rot(v,S*u),ang*u,0),v=[1,.62,.24],w=turn(v),z=alt(v);
      legend([['先 x 后 z',C],['先 z 后 x',O]]);brick(F,turn);
      for(let f of [turn,alt]){let p=F(f(v));path([F([0,0,0]),p],f===turn?C:O,2,null,[6,4]);ball(p,7,f===turn?C:O)}
      info=['x 转角',u*a,'z 转角',u*b,'端点差',hypot(...w.map((x,i)=>x-z[i]))]
    }else if(k==='quaternion'){
      let h=q*b/2,Q=[cos(h),sin(ang)*sin(h),0,cos(ang)*sin(h)];
      turn=v=>quaternion(Q,v);legend([['姿态',C],['四元数半角',O]]);brick(F,turn);
      path(series(90,s=>[706+85*cos(s*TAU),228-85*sin(s*TAU)]),'#63889b',1.4);
      arrow([706,228],[706+85*cos(h),228-85*sin(h)],O,3);
      info=['转数',u*b,'实部 w',Q[0],'模长',hypot(...Q)]
    }else{
      let top=k==='top',phi=top?24*u/a:q,theta=top?S:ang,psi=top?a*24*u:b*q;
      turn=v=>rot(rot(rot(v,psi),theta,0),phi);
      legend([['轴线',C],['端点轨迹',O],['拖动转动视角',D]]);
      F.wire(x=>rot(rot([0,0,1.23],theta,0),x),O);
      if(top){
        const H=p=>F(turn(p)),apex=H([0,0,-.95]);
        for(let j=0;j<28;j++){let r=j*TAU/28,s=(j+1)*TAU/28;
          let pts=[apex,...[r,s].map(x=>H([.82*cos(x),.82*sin(x),.31]))];
          path([...pts,apex],C+'61',.6,j%6?'#287b7e':'#d48656')}
        path([apex,H([0,0,1.23])],C,4);ball(H([0,0,1.23]),6,Y)
      }else brick(F,turn);
      info=['进动角',wrap(phi),'章动角',theta,top?'进动速率':'自转角',top?1/a:wrap(psi)]
    }
    if(k!=='quaternion')for(let j=0;j<3;j++){label(info[2*j],651,148+80*j,D,16);label(fmt(info[2*j+1]),651,179+80*j,[C,O,B][j],24)}
    return info
  }
  if(k==='roll'||k==='wheel'){
    const flat=k==='wheel',theta=a*rad;
    if(flat){
      const R=2/a,scale=168/(1.42+R),view=projection(434,243,scale);
      const F=([x,y,z])=>view([x,y,z-R]);
      let n=min(3,floor(u*4)),r=4*u-n;
      const corners=[[-1,-1],[1,-1],[1,1],[-1,1],[-1,-1]],q=corners[n].map((x,j)=>x+(corners[n+1][j]-x)*r);
      const turn=v=>{v=rot(v,b);for(let j=0;j<=n;j++)v=rot(v,(j===0||j===3?1:-1)*a*(j===n?r:1),j%2?0:1);return v};
      const gr=F([q[0],q[1],0]),p=F([q[0],q[1],R]);
      legend([['质心闭合路线',C],['球面标记',O],['图中路线按边长缩放',D]]);
      path(corners.map(v=>F([...v,0])),C,2);path([gr,p],D);dot(gr,4,Y);
      for(let j=0;j<7;j++)path(series(80,x=>{let v=turn(rot([cos(TAU*x),0,sin(TAU*x)],j*PI/7));return F([q[0]+v[0]*R,q[1]+v[1]*R,R*(1+v[2])])}),'#4c7b92',1);
      let v=turn([1,0,0]);ball(F([q[0]+v[0]*R,q[1]+v[1]*R,R*(1+v[2])]),7,O);
      return ['累计路程',4*a*u,'标记 x',v[0],'标记 z',v[2]]
    }
    let acc=G*sin(theta)/(1+b),s=5*u*u,h=sqrt(10/acc)*u,rr=41,L=450,start=[180,220-215*sin(theta)],at=d=>[start[0]+d*cos(theta),start[1]+d*sin(theta)],p=at(L*u*u);
    p[0]+=rr*sin(theta);p[1]-=rr*cos(theta);
    legend([['斜面上无滑滚动',C],['轮缘标记',O]]);
    path([at(-40),at(L+90),[at(-40)[0],at(L+90)[1]],at(-40)],D,2,'#284354');
    dot(p,rr,C+'28',true);dot(p,4,W);let b0=[p[0]+rr*cos(s*90/rr),p[1]+rr*sin(s*90/rr)];path([p,b0],O,3);ball(b0,6,O);
    return ['加速度',acc,'路程',s,'耗时',h]
  }
  if(k==='inertia'||k==='tensor'){
    let tensor=k==='tensor',r=tensor?1:a,F=xy([230,77,410,330],-2.8,2.8,-2.25,2.25,'x','y');
    if(tensor){
      const ang=a*rad,x=cos(ang),y=sin(ang),L=hypot(x,b*y),v=t*TAU/12;
      legend([['角速度 ω',C],['角动量 Iω',O],['固定动能椭圆',B]]);
      F.line(series(180,t=>[2*cos(t*TAU),2*sin(t*TAU)/sqrt(b)]),B);F.mark(2*cos(v),2*sin(v)/sqrt(b),B,3);
      arrow(F(0,0),F(x*1.75,y*1.75),C,3);arrow(F(0,0),F(x*2/L,y*b*2/L),O,3);
      return ['惯量比',b,'角动量模长',L,'夹角 °',M.acos(clamp((x*x+b*y*y)/L,-1,1))/rad]
    }
    legend([['两个单位质量',C],['质心',O],['转轴',W]]);
    let pts=[-a-b,a-b].map(v=>{F.line(series(121,u=>[v*cos(TAU*u),v*sin(TAU*u)]),'#658494',1.4);return F(v*cos(t),v*sin(t))});
    path(pts,C,3);pts.forEach(p=>ball(p,11,C));F.mark(-b*cos(t),-b*sin(t),O);F.mark(0,0,W,3);
    return ['质心惯量',2*a*a,'平移增量',2*b*b,'总惯量',2*(a*a+b*b)]
  }
  return null
}
