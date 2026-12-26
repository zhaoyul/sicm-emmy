// This file shares a closure with the four numerical/drawing modules.
// No reader document, global player, or per-frame JVM traffic is needed.
const plotCells = new Map();
const rotatable = new Set('rigid polhode config helix orbit3 euler quaternion top axes wheel torus'.split(' '));
const plotObserver = typeof IntersectionObserver === 'function'
  ? new IntersectionObserver(entries => {
      for (const entry of entries) plotCells.get(entry.target)?.visible(entry.isIntersecting);
    })
  : null;

function sweepPlots() {
  for (const [host, cell] of plotCells) {
    if (!host.isConnected || !host.contains(cell.root)) cell.dispose();
  }
}

const plotRemoval = typeof MutationObserver === 'function'
  ? new MutationObserver(records => {
      // Changes to numerical readouts only remove text nodes.
      if (records.some(r => Array.from(r.removedNodes).some(n => n.nodeType === 1))) sweepPlots();
    })
  : null;

function installPlotStyle() {
  if (document.getElementById('sicm-clerk-plot-style')) return;
  const style = document.createElement('style');
  style.id = 'sicm-clerk-plot-style';
  style.textContent = `
.sicm-plot {background:#101f32;border-radius:10px;overflow:hidden;color:#183443;
  border:1px solid #d9e3e5;font:14px/1.4 system-ui,"PingFang SC",sans-serif;min-width:0;width:100%}
.sicm-plot canvas {display:block;width:100%;height:auto;aspect-ratio:880/456;background:#101f32}
.sicm-plot canvas[data-orbit] {touch-action:none;cursor:grab}
.sicm-plot canvas[data-orbit]:active {cursor:grabbing}
.sicm-plot .sp-bar {display:flex;align-items:center;gap:5px;padding:7px 12px;background:#fff}
.sicm-plot button,.sicm-plot select {color:#24525c;border:0;background:#eef5f4;cursor:pointer;
  border-radius:6px;font:inherit;font-size:13px;padding:0 8px;min-height:32px;white-space:nowrap}
.sicm-plot button:hover,.sicm-plot select:hover {background:#dbece9}
.sicm-plot button:first-child {color:white;background:#0b746c;min-width:50px}
.sicm-plot button:first-child:hover {background:#095c56}
.sicm-plot .sp-bar input {min-width:24px;width:auto;flex:1 1 0;accent-color:#08786d;margin:0 6px;cursor:pointer}
.sicm-plot .sp-time {min-width:55px;display:block;text-align:center;font:12px ui-monospace,monospace;color:#335863}
.sicm-plot .sp-nums {display:grid;grid-template-columns:repeat(3,minmax(0,1fr));padding:9px 0;
  background:#f6f9fa;border-top:1px solid #e6eeee}
.sicm-plot .sp-nums>div {display:flex;gap:2px 10px;align-items:baseline;justify-content:center;
  flex-wrap:wrap;text-align:center;padding:0 5px}
.sicm-plot .sp-nums>div+div {border-left:1px solid #d7e3e4}
.sicm-plot .sp-nums span {font-size:12px;color:#56707b}
.sicm-plot .sp-nums b {font:600 15px/1.4 ui-monospace,monospace;color:#0b6661}
.sicm-plot [hidden] {display:none}
@media(max-width:560px){
  .sicm-plot .sp-bar {padding:6px;gap:3px;flex-wrap:wrap}
  .sicm-plot button,.sicm-plot select {font-size:12px;padding:0 5px}
  .sicm-plot .sp-bar input {order:-1;flex-basis:100%;margin:5px}
  .sicm-plot .sp-time {margin-left:auto}
  .sicm-plot .sp-nums>div {display:grid;align-content:space-between}
  .sicm-plot .sp-nums b {font-size:13px}
}
@media print{.sicm-plot .sp-bar{display:none}.sicm-plot{break-inside:avoid}}`;
  document.head.appendChild(style);
}

function createPlotCell(host) {
  const root = document.createElement('div');
  root.className = 'sicm-plot';
  root.innerHTML = `
    <canvas width="1" height="1" role="img"></canvas>
    <div class="sp-bar">
      <button type="button" data-action="play"></button>
      <button type="button" data-action="step">单步</button>
      <button type="button" data-action="start">归零</button>
      <button type="button" data-action="view" hidden>复位视角</button>
      <input type="range" min="0" max="10000" step="1" aria-label="实验进度">
      <span class="sp-time"></span>
      <select aria-label="播放速度">
        <option value=".25">¼×</option><option value=".5">½×</option>
        <option value="1" selected>1×</option><option value="2">2×</option>
      </select>
    </div>
    <div class="sp-nums">${'<div><span></span><b></b></div>'.repeat(3)}</div>`;
  host.replaceChildren(root);
  const canvas = root.querySelector('canvas'), seek = root.querySelector('input');
  const clock = root.querySelector('.sp-time'), speed = root.querySelector('select');
  const metrics = [...root.querySelectorAll('.sp-nums span, .sp-nums b')];
  const button = name => root.querySelector('[data-action="' + name + '"]');
  const play = button('play'), view = button('view');
  let key, params = [], cache = null, progress = 0, isVisible = !plotObserver;
  let frame = null, last = 0, drag = null, azimuth = -.42, elevation = .38;
  let running = !window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;

  function paint() {
    if (!isVisible || !host.isConnected) return;
    if (!cache) cache = prepare(key, params);
    if (canvas.width === 1) {
      canvas.width = 1760;
      canvas.height = 912;
    }
    // draw() is synchronous. Scope its legacy context and camera to this frame.
    const saved = [ctx, yaw, pitch, zoom];
    let values;
    try {
      yaw = azimuth; pitch = elevation; zoom = 1;
      values = draw(canvas, key, params, progress, cache);
    } finally {
      [ctx, yaw, pitch, zoom] = saved;
    }
    metrics.forEach((el, i) => {
      const value = i % 2 ? fmt(values[i]) : values[i];
      if (el.textContent !== value) el.textContent = value;
    });
    seek.value = Math.round(progress * 10000);
    const time = !cache.s ? Math.round(progress * 100) + '%'
      : ['diverge','rotation'].includes(key) ? '#' + (1 + Math.round(progress * (cache.s.length - 1)))
      : (progress * cache.T).toFixed(2) + ' s';
    clock.textContent = time;
    seek.setAttribute('aria-valuetext', time);
  }

  function tick(now) {
    frame = null;
    if (!host.isConnected) return dispose();
    if (!isVisible || !running) return;
    if (!last || now - last >= 30) {
      if (last && cache) {
        progress += Math.min(80, now - last) * .001 * Number(speed.value) / cache.T;
        if (progress > 1) progress = 0;
      }
      last = now;
      paint();
    }
    frame = requestAnimationFrame(tick);
  }

  function syncPlayer() {
    play.textContent = running ? '暂停' : '播放';
    if (frame !== null) cancelAnimationFrame(frame);
    last = 0;
    frame = isVisible && running ? requestAnimationFrame(tick) : null;
  }

  function pauseAt(t) {
    running = false; progress = t;
    syncPlayer();
    paint();
  }
  play.onclick = () => { running = !running; syncPlayer(); };
  button('start').onclick = () => pauseAt(0);
  button('step').onclick = () => {
    const n = cache?.s ? cache.s.length - 1 : 360;
    pauseAt(progress === 1 ? 0 : Math.min(1, (Math.round(progress * n) + 1) / n));
  };
  seek.oninput = () => pauseAt(Number(seek.value) / 10000);
  canvas.addEventListener('pointerdown', e => {
    if (!rotatable.has(key)) return;
    canvas.setPointerCapture(e.pointerId);
    drag = [e.clientX, e.clientY, azimuth, elevation];
  });
  canvas.addEventListener('pointermove', e => {
    if (!drag) return;
    azimuth = drag[2] + .009 * (e.clientX - drag[0]);
    elevation = drag[3] + .009 * (e.clientY - drag[1]);
    paint();
  });
  for (const name of ['pointercancel', 'lostpointercapture', 'pointerup']) {
    canvas.addEventListener(name, () => { drag = null; });
  }
  canvas.ondblclick = view.onclick = () => { azimuth = -.42; elevation = .38; paint(); };

  function update(nextKey, nextParams) {
    if (key !== nextKey) {
      key = nextKey;
      progress = key === 'double' ? .52 : ['map','tangle'].includes(key) ? .7 : .24;
      azimuth = -.42; elevation = .38; drag = null;
      canvas.dataset.sicmPlot = key;
      canvas.toggleAttribute('data-orbit', rotatable.has(key));
      view.hidden = !rotatable.has(key);
      canvas.setAttribute('aria-label', 'SICM ' + key + (view.hidden ? ' 实验图' : ' 立体图, 可拖动旋转'));
    } else if (params.length === nextParams.length && params.every((v,i) => v === nextParams[i])) return;
    params = Array.from(nextParams);
    cache = null;
    syncPlayer();
    paint();
  }

  function visible(value) {
    isVisible = value;
    syncPlayer();
    if (value) paint();
    else {
      cache = null;
      // Reclaim offscreen backing stores as well as trajectory arrays.
      canvas.width = canvas.height = 1;
    }
  }

  function dispose() {
    if (plotCells.get(host)?.root !== root) return;
    plotObserver?.unobserve(host);
    plotCells.delete(host);
    if (!plotCells.size) plotRemoval?.disconnect();
    visible(false);
    root.remove();
  }
  return {root, update, visible, dispose};
}

function mountPlot(host, key, params) {
  let cell = plotCells.get(host);
  if (!cell || !host.contains(cell.root)) {
    cell?.dispose();
    installPlotStyle();
    cell = createPlotCell(host);
    if (!plotCells.size) plotRemoval?.observe(document.body, {childList:true, subtree:true});
    plotCells.set(host, cell);
    plotObserver?.observe(host);
  }
  cell.update(key, params);
  return cell.dispose;
}

