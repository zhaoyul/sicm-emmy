"""离线组装个人版. 输入只读. 不发起任何网络连接."""
from pathlib import Path
from argparse import ArgumentParser
import json, re, base64

ROOT = Path(__file__).resolve().parents[1]

def encoded(path):
    return base64.b64encode(path.read_bytes()).decode('ascii')

def katex_bits(k):
    """仅使用本地的 KaTeX 发行版, 并嵌入 woff2 字体."""
    css = (k / 'katex.min.css').read_text()
    def font(match):
        path = k / 'fonts' / match[1]
        return 'src:url(data:font/woff2;base64,'+encoded(path)+') format("woff2")'
    css = re.sub(r'src:url\(["\']?fonts/([a-zA-Z0-9_-]+\.woff2)["\']?\)[^;}]*',font,css)
    assert 'url(fonts/' not in css and 'data:font/woff2' in css
    js = (k/'katex.min.js').read_text().replace('</script',r'<\/script')
    return '<style>'+css+'</style><script>'+js+'</script>'

def main():
    p = ArgumentParser(description=__doc__)
    p.add_argument('org',type=Path,help='六章版的 sicm.org, 同级目录有 sicm_images')
    p.add_argument('--katex',type=Path,help='KaTeX 的 dist 目录')
    p.add_argument('--emmy',type=Path,help='可选的本地 Emmy-Lab 单文件演示')
    p.add_argument('--out',type=Path,default=ROOT/'build'/'SICM-local.html')
    args = p.parse_args()
    source = args.org.expanduser()
    out = args.out.expanduser().resolve()
    if out == (ROOT/'index.html').resolve() or out.suffix.lower()!='.html':
        raise SystemExit('请为私人离线版指定独立的 HTML 文件.')
    page = (ROOT/'index.html').read_text()
    pat = r'(<script id="payload" type="application/json">)(.*?)(</script>)'
    payload = json.loads(re.search(pat,page,flags=re.S)[2])
    org = source.read_text(encoding='utf-8-sig')
    figs = {path.name:'data:image/png;base64,'+encoded(path)
            for path in sorted((source.parent/'sicm_images').glob('Figure_*.png'))
            if re.fullmatch(r'Figure_\d+_\d+\.png',path.name)}
    if len(figs)!=98 or len(re.findall(r'^\*+ \d+\.\d+(?:\.\d+)? ',org,re.M))!=118:
        raise SystemExit('需要包含 118 个编号小节和 98 张配图的六章译稿.')
    payload.update(org=org,images=figs)
    if args.emmy: payload['emmy']=args.emmy.expanduser().read_text()
    if args.katex:
        k=args.katex.expanduser()
        page=page.replace('<!--KATEX-->',katex_bits(k))
        lic=next((path for path in [k/'LICENSE',k.parent/'LICENSE'] if path.exists()),None)
        if not lic: raise SystemExit('KaTeX 目录未找到 LICENSE.')
        payload['katexLicense']=lic.read_text()
    data=json.dumps(payload,ensure_ascii=False,separators=(',',':')).replace('<',r'\u003c')
    page=re.sub(pat,lambda m:m[1]+data+m[3],page,flags=re.S,count=1)
    assert page.count('data:image/png;base64,')>=len(figs)
    out.parent.mkdir(parents=True,exist_ok=True)
    out.write_text(page,encoding='utf-8')
    print(out.name,'配图',len(figs),'字节',out.stat().st_size)

if __name__=='__main__':main()
