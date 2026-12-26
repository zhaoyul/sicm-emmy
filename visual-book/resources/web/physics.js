// Pure numerical kernels. Angles are radians. Time and mass are normalized unless marked.
const M=Math, {sin,cos,atan2,hypot,sqrt,exp,abs,min,max,floor,PI,log,pow}=M, TAU=2*PI, G=9.8;
const range=(n,f)=>Array.from({length:n},(_,i)=>f(i)), series=(n,f)=>range(n+1,i=>f(i/n,i));
const sq=x=>x*x, clamp=(x,l,h)=>max(l,min(x,h)), wrap=x=>x-TAU*floor((x+PI)/TAU);
const plus=(s,h,k)=>s.map((x,i)=>x+h*k[i]);
function rk(s,t,h,f){
  const a=f(s,t),b=f(plus(s,h/2,a),t+h/2),c=f(plus(s,h/2,b),t+h/2),d=f(plus(s,h,c),t+h);
  return s.map((x,i)=>x+h*(a[i]+2*b[i]+2*c[i]+d[i])/6);
}
function trajectory(initial,f,T,n=900,sub=3,report=s=>s){
  let s=initial,dt=T/n/sub;
  return series(n,(r,i)=>{
    if(i)for(let j=0;j<sub;j++)s=rk(s,((i-1)*sub+j)*dt,dt,f);
    return report(s,T*r);
  });
}
function doubleRate([a,b,u,v]){
  let s=sin(a-b),c=cos(a-b),A=-2*G*sin(a)-s*v*v,B=-G*sin(b)+s*u*u;
  return [u,v,(A-c*B)/(2-c*c),(2*B-c*A)/(2-c*c)];
}
function doubleEnergy([a,b,u,v]){return u*u+.5*v*v+u*v*cos(a-b)+G*(3-2*cos(a)-cos(b))}
function kepler(M0,e,alpha=0){
  let E=M0;
  for(let i=0;i<9;i++)E-=(E-e*sin(E)-M0)/(1-e*cos(E));
  const x=cos(E)-e,k=sqrt(1-e*e),y=k*sin(E),r=1-e*cos(E),vx=-sin(E)/r,vy=k*cos(E)/r;
  return [x*cos(alpha)-y*sin(alpha),x*sin(alpha)+y*cos(alpha),r,vx*cos(alpha)-vy*sin(alpha),vx*sin(alpha)+vy*cos(alpha),k];
}
function quaternion([w,x,y,z],[i,j,k]){
  let a=2*(y*k-z*j),b=2*(z*i-x*k),c=2*(x*j-y*i);
  return [i+w*a+y*c-z*b,j+w*b+z*a-x*c,k+w*c+x*b-y*a];
}
function rigidRate([a,b,c,w,x,y,z]){
  // Principal moments 1, 1.6, 2.2.
  return [-.6*b*c,1.2*c*a/1.6,-.6*a*b/2.2,-(x*a+y*b+z*c)/2,(w*a+y*c-z*b)/2,(w*b+z*a-x*c)/2,(w*c+x*b-y*a)/2];
}
function rigidMotion(axis,delta){
  let v=[delta,delta*.5,delta*.8];v[axis-1]=3;
  return trajectory([...v,1,0,0,0],rigidRate,22,1100,4,([x,y,z,...q])=>{
    let norm=hypot(...q);return [x,1.6*y,2.2*z,...q.map(a=>a/norm),(x*x+1.6*y*y+2.2*z*z)/2]
  });
}
function maps(k,n){
  const lanes=range(n,i=>{
    let x=.12+2.83*((i*.61803398875)%1),p=TAU*((i+.5)/n-.5);
    return range(570,()=>{p=wrap(p+k*sin(x));x=wrap(x+p);return [x,p]})
  });
  return lanes;
}
function manifolds(k,n){
  const lambda=1+k/2+sqrt(k+k*k/4);
  return range(4,i=>{
    const back=i>=2, sign=i%2?1:-1, slope=1-(back?lambda:1/lambda), pts=[];
    for(let j=0;j<4000;j++){
      let x=sign*.032*(j/3999),p=slope*x;
      for(let step=0;step<=n;step++){
        if(step>=n-4)pts.push([wrap(x-PI),wrap(p)]);
        if(back){x-=p;p-=k*sin(x)}else{p+=k*sin(x);x+=p}
      }
    }
    return pts;
  })
}
function strobe(A,omega,n){
  const h=TAU/omega/n, g=range(n+1,j=>1+A*cos(j*TAU/n));
  return range(16,k=>{
    let q=.16+.182*k,p=.03;
    return range(390,()=>{
      for(let j=0;j<n;j++){p-=.5*h*g[j]*sin(q);q+=h*p;p-=.5*h*g[j+1]*sin(q)}
      q=wrap(q);return [q,p]
    })
  })
}
function henon(E,N){
  // Velocity Verlet and interpolated positive crossings of x=0.
  const h=.014;
  return range(N,k=>{
    const u=sqrt(2*E)*(-.93+1.86*(k+.28)/N);
    let x=0,y=0,p=sqrt(2*E-u*u),v=u,pts=[];
    for(let j=0;j<110000;j++){
      const old=x,b=y,c=v;
      p-=.5*h*x*(1+2*y);v-=.5*h*(y+x*x-y*y);
      x+=h*p;y+=h*v;
      p-=.5*h*x*(1+2*y);v-=.5*h*(y+x*x-y*y);
      if(old<0&&x>=0&&p>0){const z=old/(old-x);pts.push([b+z*(y-b),c+z*(v-c)])}
    }
    return pts;
  })
}
function iterateMap(key,k,b){
  let x=key==='rotation'?0:b,y=x+1e-9,p=key==='rotation'?b:.29,v=p;
  return range(key==='rotation'?820:100,i=>{
    p+=k*sin(x);v+=k*sin(y);x+=p;y+=v;
    const d=max(1e-16,hypot(wrap(x-y),wrap(p-v)));
    return [wrap(x),wrap(p),x/TAU/(i+1),log(d/1e-9)/M.LN10,d]
  })
}
function discrete(h,b,mode){
  let x=b,p=0,y=b,v=0,z=b,w=0;
  return range(max(12,M.round(12/h))+1,i=>{
    if(i){
      const x0=x;
      x+=h*p;p-=h*(mode==='integrator'?x0:x);
      v-=h*y;y+=h*v;
      w-=.5*h*z;z+=h*w;w-=.5*h*z;
    }
    return [x,p,y,v,z,w,b*cos(i*h),-b*sin(i*h)];
  })
}
function extended(a,b){
  return trajectory([1,0,-.5],([q,p],t)=>[p,-(1+a*sin(b*t))*q,-.5*q*q*a*b*cos(b*t)],14,820,3,([q,p,pt],t)=>[q,p,pt,.5*(p*p+(1+a*sin(b*t))*q*q)])
}
function driven(a,b,c){
  return trajectory([PI+c,0],([q,p],t)=>[p,-(1+a*b*b*cos(b*t))*sin(q)],12,1200,8);
}
function pendulum(q,p,length){
  return trajectory([q,p],([x,v])=>[v,-G/length*sin(x)],12,960,4);
}
function spin(e,v,sigma){
  return trajectory([.22,v],([q,p],t)=>{
    let [x,y,r]=kepler(t,e);return [p,-1.5*sigma*sin(2*(q-atan2(y,x)))/(r*r*r)]
  },TAU*6,1500,4);
}
function cloud(x0,w){
  let points=range(17*17,i=>[x0+w*((i%17)/16-.5),w*(floor(i/17)/16-.5)]);
  const h=.025;
  return range(401,i=>{
    if(i)for(let j=0;j<2;j++)for(const s of points){
      s[1]-=.5*h*sin(s[0]);s[0]+=h*s[1];s[1]-=.5*h*sin(s[0])
    }
    return points.map(s=>s.slice())
  });
}
function prepare(k,[a,b,c]){
  const o={T:12};
  switch(k){
    case 'double': o.s=trajectory([a,b,0,0],doubleRate,16,1200,6);o.d=trajectory([a+.001,b,0,0],doubleRate,16,1200,6);o.T=16;break;
    case 'rigid':case 'polhode':o.s=rigidMotion(a,b);o.T=22;break;
    case 'pend':o.s=pendulum(a,b,c);break;
    case 'spin':o.s=spin(a,b,c);o.T=TAU*6;break;
    case 'strobe':o.lanes=strobe(a,b,c);break;
    case 'henon':o.lanes=henon(a,b);break;
    case 'map':o.lanes=maps(a,b);break;
    case 'tangle':o.lanes=manifolds(a,b);break;
    case 'cloud':o.s=cloud(a,b);o.T=20;break;
    case 'rotation':case 'diverge':o.s=iterateMap(k,a,b);break;
    case 'integrator':case 'flow':case 'split':o.s=discrete(a,b,k);o.T=a*(o.s.length-1);break;
    case 'extended':o.s=extended(a,b);o.T=14;break;
    case 'kapitza':o.s=driven(a,b,c);break;
    case 'rotor':o.s=trajectory([0,a],([q,p])=>[p,-b*sin(q)],12);break;
    case 'drive':o.s=trajectory([0,a-b],([q,p])=>[p,-c*sin(q)],20);o.T=20;break;
  }
  return o
}
function taylor(t,n){let y=1,u=1;for(let i=2;i<=n;i+=2){u*=-t*t/(i*(i-1));y+=u}return y}
function action(a,T){return (1+.5*sq(a*PI))/(2*T)}
function discreteAction(a,N){
  let S=0,last=0;
  for(let i=1;i<=N;i++){let q=i/N+a*sin(PI*i/N); S+=.5*N*sq(q-last); last=q}return S
}
function variation(center,eps){
  const f=x=>x*(1-x)*exp(-34*sq(x-center))*4, q=x=>sin(PI*x), n=240;
  let first=0,second=0;
  for(let i=0;i<n;i++){
    let t=i/n,d=f(t+1/n)-f(t);first+=n*d*(q(t+1/n)-q(t));second+=n*d*d;
  }
  return [f,first,eps*first+.5*eps*eps*second]
}
function jacobi(x,y,mu){return x*x+y*y+2*(1-mu)/max(.0001,hypot(x+mu,y))+2*mu/max(.0001,hypot(x-1+mu,y))}
