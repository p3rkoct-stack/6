"""Synthesizes each god's cast, impact and theme sounds (mono Ogg Vorbis). Run: python3 sounds.py"""
import json, os, subprocess, wave
import numpy as np
R=44100; base='resourcepack/assets/greekgods'; rng=np.random.default_rng(7)
# root note, scale steps, noise colour (smoothing: higher is darker), wobble Hz
GODS={'hades':(55,[0,1,5,7,8],300,3),'zeus':(98,[0,4,7,11,14],4,17),'poseidon':(65,[0,3,5,7,10],120,1.3),
      'ares':(73,[0,1,3,7,8],25,7),'athena':(110,[0,2,4,7,9],60,4),'apollo':(131,[0,4,7,9,12],12,6)}
def t(s): return np.arange(int(R*s))/R
def noise(s,k): x=np.convolve(rng.standard_normal(len(t(s))),np.ones(k)/k,'same'); return x/np.abs(x).max()
def tone(f,x): return np.sin(2*np.pi*f*x)+.4*np.sin(4*np.pi*f*1.003*x)+.2*np.sin(6*np.pi*f*x)
def cast(f,sc,k,w):
    x=t(1.4); ramp=(x/1.4)**2
    sweep=np.sin(2*np.pi*(f*x+f*x*x*.7))*(1+.5*np.sin(2*np.pi*w*x))
    return (sweep+noise(1.4,k)*.7+tone(f*4,x)*.25)*ramp*np.minimum(1,(1.4-x)*12)
def impact(f,sc,k,w):
    x=t(1.8)
    boom=np.sin(2*np.pi*(f*.5*x+25*(1-np.exp(-x*8))/8))*np.exp(-x*2.5)
    return boom*1.6+noise(1.8,k)*np.exp(-x*5)+tone(f*2*2**(sc[2]/12),x)*np.exp(-x*3)*.3
def theme(f,sc,k,w):
    x=t(12); out=tone(f,x)*.3*(1+.3*np.sin(2*np.pi*x/6))+noise(12,k)*.08
    for i in range(16):  # war drum and melody, 80 bpm
        a=int(i*.75*R); n=t(.75); m=slice(a,a+len(n))
        out[m]+=np.sin(2*np.pi*(45*n+30*(1-np.exp(-n*20))/20))*np.exp(-n*7)*(1.0 if i%4==0 else .5)
        out[m]+=tone(f*4*2**(sc[(i*3+i//5)%len(sc)]/12),n)*np.exp(-n*4)*np.minimum(1,n*50)*.18
    fade=np.minimum(1,np.minimum(x,12-x)*4)
    return out*fade
events={}
os.makedirs('/tmp/snd',exist_ok=True)
for god,p in GODS.items():
    os.makedirs(f'{base}/sounds/{god}',exist_ok=True)
    for name,fn in (('cast',cast),('impact',impact),('theme',theme)):
        a=fn(*p); a=(a/np.abs(a).max()*.85*32767).astype('<i2'); wav=f'/tmp/snd/{god}_{name}.wav'
        with wave.open(wav,'wb') as f: f.setnchannels(1); f.setsampwidth(2); f.setframerate(R); f.writeframes(a.tobytes())
        subprocess.run(['ffmpeg','-y','-loglevel','error','-i',wav,'-c:a','libvorbis','-q:a','2',f'{base}/sounds/{god}/{name}.ogg'],check=True)
        events[f'{god}.{name}']={"sounds":[{"name":f"greekgods:{god}/{name}","stream":name=='theme'}]}
with open(base+'/sounds.json','w') as f: json.dump(events,f,indent=2)

# relic weapon textures (32x32)
from PIL import Image, ImageDraw, ImageFilter
GOLD=(236,190,80); LIGHT=(255,232,160); BRONZE=(186,122,62); DARK=(94,56,30); MARBLE=(214,208,196)
def relic(god,d):
    L=lambda p,c,w=2: d.line(p,fill=c,width=w)
    if god=='hades': L([(6,29),(21,6)],DARK,3); d.polygon([(22,4),(12,3),(5,9),(2,17),(10,11),(21,10)],fill=(168,82,230))
    if god=='zeus': d.polygon([(22,1),(10,17),(16,16),(8,31),(25,11),(18,12),(28,1)],fill=GOLD); L([(23,4),(14,15)],LIGHT,1)
    if god=='poseidon':
        L([(5,28),(21,12)],GOLD,3); L([(14,9),(23,18)],GOLD,3)
        for a,b in (((14,9),(20,3)),((21,12),(28,4)),((23,18),(29,12))): L([a,b],(90,200,230),2)
    if god=='ares': L([(7,29),(22,8)],DARK,3); d.polygon([(19,7),(12,2),(8,12),(16,14)],fill=(200,44,36)); d.polygon([(23,11),(30,8),(29,20),(21,16)],fill=MARBLE)
    if god=='athena':
        d.ellipse([3,3,28,28],fill=BRONZE,outline=GOLD,width=3)
        for x in (11,20): d.ellipse([x-4,9,x+4,17],fill=LIGHT); d.ellipse([x-1,12,x+1,14],fill=DARK)
        d.polygon([(14,17),(17,17),(16,22)],fill=DARK)
    if god=='apollo': d.arc([2,2,30,30],120,330,fill=GOLD,width=3); L([(8,28),(28,8)],LIGHT,1); L([(5,5),(18,18)],MARBLE,1); d.ellipse([3,3,8,8],fill=(250,140,30))
for god in GODS:
    img=Image.new('RGBA',(32,32)); relic(god,ImageDraw.Draw(img))
    edge=Image.new('RGBA',(32,32),(24,16,14,0)); edge.putalpha(img.getchannel('A').filter(ImageFilter.MaxFilter(3))); edge.alpha_composite(img)
    os.makedirs(base+'/textures/item/relic',exist_ok=True); edge.save(f'{base}/textures/item/relic/{god}.png')
    for path,obj in ((f'{base}/models/item/relic/{god}.json',{"parent":"minecraft:item/handheld","textures":{"layer0":f"greekgods:item/relic/{god}"}}),
                     (f'{base}/items/relic_{god}.json',{"model":{"type":"minecraft:model","model":f"greekgods:item/relic/{god}"}})):
        os.makedirs(os.path.dirname(path),exist_ok=True)
        with open(path,'w') as f: json.dump(obj,f)
