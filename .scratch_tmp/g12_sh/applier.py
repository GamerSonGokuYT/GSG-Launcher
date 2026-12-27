#!/usr/bin/env python3
# applier.py <proje_koku> <paket_dizini> <ozellik_adi>  : yeni dosyalari kopyalar, parcali yamalari uygular. Idempotent. Yedek: .gsg-backup/<ozellik>/
import sys,os,json,shutil
root,pk,name=sys.argv[1:4]
bk=os.path.join(root,'.gsg-backup',name)
def backup(r):
    s=os.path.join(root,r)
    if os.path.exists(s):
        d=os.path.join(bk,r)
        if not os.path.exists(d): os.makedirs(os.path.dirname(d),exist_ok=True); shutil.copy2(s,d)
    else:
        os.makedirs(bk,exist_ok=True); open(os.path.join(bk,'_new_files.txt'),'a').write(r+'\n')
bad=0
fd=os.path.join(pk,'files')
for dp,dn,fn in os.walk(fd):
    for f in fn:
        s=os.path.join(dp,f); r=os.path.relpath(s,fd); d=os.path.join(root,r)
        if os.path.exists(d) and open(d,'rb').read()==open(s,'rb').read(): continue
        if os.path.exists(d): print('  uyari: mevcut dosya ustune yazildi:',r)
        backup(r); os.makedirs(os.path.dirname(d),exist_ok=True); shutil.copy2(s,d); print('  yeni:',r)
pj=os.path.join(pk,'patches.json')
if os.path.exists(pj):
    for r,chunks in json.load(open(pj,encoding='utf8')).items():
        p=os.path.join(root,r)
        if not os.path.exists(p): print('  HATA dosya yok:',r); bad+=1; continue
        t=open(p,encoding='utf8').read(); n=t; applied=0; skipped=0
        for old,new in chunks:
            if new in n and (old not in n or old==new or old in new): skipped+=1; continue
            if n.count(old)==1: n=n.replace(old,new,1); applied+=1
            elif new in n: skipped+=1
            else: print('  HATA anchor bulunamadi/benzersiz degil:',r,repr(old[:70])); bad+=1; break
        else:
            if n!=t: backup(r); open(p,'w',encoding='utf8').write(n); print('  duzenlendi:',r,f'({applied} parca)')
sys.exit(1 if bad else 0)
