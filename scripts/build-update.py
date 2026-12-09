#!/usr/bin/env python3
"""Generate byte-exact signed APK patches and release manifest. No APK is modified."""
import argparse, gzip, hashlib, json, pathlib, struct, tempfile, subprocess, zipfile
BLOCK=128
LIMIT=128*1024*1024
def sha(data): return hashlib.sha256(data).hexdigest()
def patch(old,new):
    # Match old aligned blocks at any new offset. Extend contiguous matches.
    index={}
    for i in range(0,len(old)-BLOCK+1,BLOCK):
        index.setdefault(old[i:i+BLOCK],i)
    output=bytearray(b'WPD1'+struct.pack('>Q',len(new)))
    pos=0; literals=0
    def literal(a,b):
        if b>a: output.extend(b'\x01'+struct.pack('>I',b-a)+new[a:b])
    while pos+BLOCK<=len(new):
        offset=index.get(new[pos:pos+BLOCK])
        if offset is None:
            pos+=1
            continue
        literal(literals,pos)
        count=BLOCK
        while pos+count+BLOCK<=len(new) and offset+count+BLOCK<=len(old) and new[pos+count:pos+count+BLOCK]==old[offset+count:offset+count+BLOCK]:
            count+=BLOCK
        while pos+count<len(new) and offset+count<len(old) and new[pos+count]==old[offset+count]:
            count+=1
        output.extend(b'\x00'+struct.pack('>IQ',count,offset))
        pos+=count; literals=pos
    literal(literals,len(new))
    return gzip.compress(output,compresslevel=9,mtime=0)
def restore(old,encoded):
    raw=gzip.decompress(encoded); assert raw[:4]==b'WPD1'
    size=struct.unpack_from('>Q',raw,4)[0]; p=12; result=bytearray()
    while p<len(raw):
        op,n=struct.unpack_from('>BI',raw,p); p+=5
        if op==0:
            off=struct.unpack_from('>Q',raw,p)[0]; p+=8; result+=old[off:off+n]
        elif op==1: result+=raw[p:p+n]; p+=n
        else: raise ValueError('invalid opcode')
    assert len(result)==size
    return bytes(result)
def main():
    p=argparse.ArgumentParser();p.add_argument('--dist',required=True);p.add_argument('--version',required=True);p.add_argument('--code',type=int,required=True);p.add_argument('--previous');p.add_argument('--apks');a=p.parse_args()
    d=pathlib.Path(a.dist)
    if a.apks:
        with zipfile.ZipFile(a.apks) as z:
            splits=[n for n in z.namelist() if n.startswith('splits/') and n.endswith('.apk')]
            expected={}
            import re
            for n in splits:
                match=re.fullmatch(r'splits/(base|editor)-master(?:_[0-9]+)?\.apk',n)
                if not match: raise SystemExit(f'Unexpected split: {n}')
                name=f'wp-{match.group(1)}.apk'
                if name in expected: raise SystemExit(f'Multiple variants for {name}: {splits}')
                expected[name]=n
            if set(expected)!={'wp-base.apk','wp-editor.apk'}: raise SystemExit(f'Unexpected split set: {splits}')
            for name,n in expected.items(): (d/name).write_bytes(z.read(n))
    files={'universal':f'WordPixel-{a.version}.apk','base':'wp-base.apk','editor':'wp-editor.apk'}
    previous=pathlib.Path(a.previous) if a.previous else None
    previous_manifest=None
    if previous and (previous/'update-manifest.json').exists():
        previous_manifest=json.loads((previous/'update-manifest.json').read_text())
    result={'schema':1,'package':'io.github.devalisina.wordpixel','version':a.version,'code':a.code,'components':[]}
    for role,name in files.items():
        f=d/name
        if not f.exists(): continue
        data=f.read_bytes(); assert 0<len(data)<=LIMIT
        entry={'role':role,'name':name,'size':len(data),'sha256':sha(data),'patches':[]}
        if previous_manifest:
            for prev in previous_manifest.get('components',[]):
                if prev['role']!=role: continue
                oldfile=previous/prev['name']
                if not oldfile.exists(): continue
                old=oldfile.read_bytes()
                if sha(old)!=prev['sha256'] or len(old)>LIMIT: continue
                delta=patch(old,data)
                if len(delta)>=len(data): continue
                assert restore(old,delta)==data
                patchname=f"wp-{role}-from-{previous_manifest['code']}.wpd"
                (d/patchname).write_bytes(delta)
                entry['patches'].append({'name':patchname,'size':len(delta),'sha256':sha(delta),'fromSha256':sha(old),'fromCode':previous_manifest['code']})
        result['components'].append(entry)
    assert {c['role'] for c in result['components']}=={'universal','base','editor'}
    (d/'update-manifest.json').write_text(json.dumps(result,separators=(',',':'))+'\n')
    for c in result['components']: print(c['role'],c['size'],[(x['fromCode'],x['size']) for x in c['patches']])
if __name__=='__main__': main()
