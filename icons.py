"""Generates the resource pack: 36 unique 64x64 ability icons. Run: python3 icons.py"""
import json, math, os, random
from PIL import Image, ImageDraw, ImageFilter, ImageChops

GOLD=(236,190,80); LIGHT=(255,232,160); BRONZE=(186,122,62); DARK=(110,68,34); BLACK=(24,16,14)
BONE=(222,212,188); STONE=(128,122,116); MARBLE=(210,204,192)
PUR=(168,82,230); LPUR=(214,160,255); BLUE=(58,150,224); AQUA=(140,226,240); RED=(196,42,34); ORANGE=(250,140,30)
GODS={'hades':(46,22,58),'zeus':(22,38,62),'poseidon':(10,48,56),'ares':(62,18,16),'athena':(52,46,26),'apollo':(68,40,12)}
NAMES={'hades':'soul_reaper soul_chains underworld_army deaths_grasp shadow_teleport eternal_death',
 'zeus':'divine_lightning thunderstorm sky_judgment wind_of_olympus thunder_spear wrath_of_olympus',
 'poseidon':'tidal_crush trident_storm ocean_prison seaquake leviathan_summon wrath_of_the_deep',
 'ares':'blood_rage war_cry divine_cleave army_of_war berserker_charge god_of_war',
 'athena':'divine_counter spear_of_wisdom tactical_trap golden_guardians war_strategy divine_conquest',
 'apollo':'solar_arrow sunburst solar_rain light_dash solar_prison supernova'}

def P(d,pts,c): d.polygon(pts,fill=c)
def L(d,pts,c,w=3): d.line(pts,fill=c,width=w,joint='curve')
def C(d,x,y,r,c=None,o=None,w=1): d.ellipse([x-r,y-r,x+r,y+r],fill=c,outline=o,width=w)
def rays(d,x,y,r0,r1,n,c,w=3):
    for i in range(n):
        a=math.tau*i/n; L(d,[(x+math.cos(a)*r0,y+math.sin(a)*r0),(x+math.cos(a)*r1,y+math.sin(a)*r1)],c,w)
def flames(d,c,y=52,h=22,xs=(14,23,32,41,50)):
    for i,x in enumerate(xs): P(d,[(x-7,y),(x-2,y-h*.5),(x+(i%2)*4-2,y-h-(i%2)*5),(x+4,y-h*.45),(x+7,y)],c)
def bolt(d,x,y,s,c):
    P(d,[(x+4*s,y-22*s),(x-10*s,y+3*s),(x-1*s,y+2*s),(x-6*s,y+22*s),(x+11*s,y-5*s),(x+2*s,y-4*s),(x+10*s,y-22*s)],c)
def arrow(d,a,b,c=GOLD,w=3):
    L(d,[a,b],c,w); an=math.atan2(b[1]-a[1],b[0]-a[0])
    P(d,[(b[0]+math.cos(an)*6,b[1]+math.sin(an)*6),(b[0]+math.cos(an+2.4)*8,b[1]+math.sin(an+2.4)*8),(b[0]+math.cos(an-2.4)*8,b[1]+math.sin(an-2.4)*8)],LIGHT)
    for k in (0,5):
        px,py=a[0]+math.cos(an)*k,a[1]+math.sin(an)*k
        for s in (2.5,-2.5): L(d,[(px,py),(px+math.cos(an+s)*7,py+math.sin(an+s)*7)],c,2)
def skull(d,x,y,s,c=BONE):
    d.ellipse([x-13*s,y-15*s,x+13*s,y+7*s],fill=c); d.rectangle([x-8*s,y+2*s,x+8*s,y+14*s],fill=c)
    for dx in (-6,6): C(d,x+dx*s,y-3*s,4*s,BLACK)
    P(d,[(x,y+2*s),(x-2*s,y+7*s),(x+2*s,y+7*s)],BLACK)
    for dx in (-4,0,4): L(d,[(x+dx*s,y+9*s),(x+dx*s,y+14*s)],BLACK,1)
def helmet(d,c,crest,slit=BLACK):
    d.pieslice([10,4,54,44],180,360,fill=crest)
    d.ellipse([16,14,48,48],fill=c); P(d,[(16,30),(48,30),(47,52),(38,56),(32,44),(26,56),(17,52)],c)
    P(d,[(20,29),(31,32),(31,36),(22,35)],slit); P(d,[(44,29),(33,32),(33,36),(42,35)],slit)
    L(d,[(32,16),(32,42)],LIGHT,2); L(d,[(32,44),(32,54)],slit,2)
def owl(d,x,y,s):
    d.ellipse([x-14*s,y-10*s,x+14*s,y+20*s],fill=GOLD)
    P(d,[(x-15*s,y-20*s),(x-2*s,y-12*s),(x-14*s,y-4*s)],GOLD); P(d,[(x+15*s,y-20*s),(x+2*s,y-12*s),(x+14*s,y-4*s)],GOLD)
    d.ellipse([x-15*s,y-16*s,x+15*s,y+4*s],fill=GOLD)
    for dx in (-7,7): C(d,x+dx*s,y-6*s,6*s,LIGHT); C(d,x+dx*s,y-6*s,3*s,BLACK)
    P(d,[(x-3*s,y-1*s),(x+3*s,y-1*s),(x,y+5*s)],DARK)
    for dy in (9,14): L(d,[(x-6*s,y+dy*s),(x,y+(dy+3)*s),(x+6*s,y+dy*s)],DARK,1)
def spear(d,a,b,shaft,tip):
    L(d,[a,b],shaft,3); an=math.atan2(b[1]-a[1],b[0]-a[0])
    q=lambda f,s:(b[0]+math.cos(an)*f-math.sin(an)*s,b[1]+math.sin(an)*f+math.cos(an)*s)
    P(d,[q(10,0),q(-1,5),q(-6,0),q(-1,-5)],tip)
def axe(d,a,b,c):
    L(d,[a,b],DARK,4); an=math.atan2(b[1]-a[1],b[0]-a[0])
    q=lambda f,s:(b[0]+math.cos(an)*f-math.sin(an)*s,b[1]+math.sin(an)*f+math.cos(an)*s)
    for s in (1,-1): P(d,[q(-3,2*s),q(-12,13*s),q(-3,16*s),q(6,12*s),q(2,2*s)],c)
def trident(d,c):
    L(d,[(32,22),(32,56)],c,4); L(d,[(19,10),(19,26),(32,31),(45,26),(45,10)],c,4); L(d,[(32,8),(32,28)],c,4)
    for x,y in ((19,10),(32,7),(45,10)): P(d,[(x,y-5),(x-5,y+4),(x+5,y+4)],LIGHT)
def wave(d,y,c,foam):
    P(d,[(8,54),(10,y+12),(20,y-4),(34,y-10),(47,y-4),(50,y+8),(43,y+9),(41,y+2),(32,y+4),(29,y+15),(40,y+22),(56,y+19),(54,54)],c)
    L(d,[(10,y+12),(20,y-4),(34,y-10),(47,y-4),(50,y+8),(43,y+9)],foam,3)
def cloud(d,y,c):
    for x,dy,r in ((20,3,9),(31,-3,12),(43,2,10)): C(d,x,y+dy,r,c)
    d.rectangle([18,y+2,45,y+12],fill=c)
def sun(d,r,n,outer,c=GOLD,core=LIGHT):
    rays(d,32,32,r+2,outer,n,c,3); C(d,32,32,r,c); C(d,32,32,r*.55,core)
def chain(d,a,b,n,c):
    for i in range(n):
        t=i/(n-1); x=a[0]+(b[0]-a[0])*t; y=a[1]+(b[1]-a[1])*t
        d.ellipse([x-(6 if i%2 else 4),y-(4 if i%2 else 6),x+(6 if i%2 else 4),y+(4 if i%2 else 6)],outline=c,width=3)

I={}
def icon(f): I[f.__name__]=f; return f
@icon
def soul_reaper(d):
    L(d,[(20,56),(38,12)],BRONZE,4); P(d,[(38,10),(24,9),(14,16),(9,28),(19,19),(28,17),(37,18)],GOLD)
    for x,y in ((48,24),(46,44),(12,42)): C(d,x,y,4,LPUR); L(d,[(x,y),(x-2,y+6),(x+2,y+11)],PUR,2)
@icon
def soul_chains(d):
    chain(d,(14,14),(50,50),6,BRONZE); chain(d,(50,14),(14,50),6,GOLD); C(d,32,32,6,PUR); C(d,32,32,3,LPUR)
@icon
def underworld_army(d):
    helmet(d,BRONZE,PUR); C(d,25,32,2,LPUR); C(d,39,32,2,LPUR); P(d,[(27,42),(37,42),(35,50),(29,50)],BONE)
@icon
def deaths_grasp(d):
    P(d,[(8,54),(14,42),(24,46),(32,40),(42,47),(52,43),(56,54)],STONE)
    for pts in ([(26,44),(18,34),(14,22),(17,17)],[(29,42),(25,26),(25,12),(29,9)],[(34,42),(35,25),(38,11),(42,12)],[(38,43),(44,30),(50,20),(49,15)],[(38,46),(47,40),(52,33)]):
        L(d,pts,BONE,4)
        for x,y in pts[1:-1]: C(d,x,y,3,BONE)
    L(d,[(20,54),(26,48),(32,54)],PUR,2)
@icon
def shadow_teleport(d):
    for i,(r,c) in enumerate(((22,DARK),(18,PUR),(12,(90,30,140)),(7,BLACK))): d.ellipse([32-r*.8,32-r,32+r*.8,32+r],fill=c)
    for k in range(3):
        L(d,[(32+math.cos(k*2.1+t/4)*t*1.1,32+math.sin(k*2.1+t/4)*t*1.4) for t in range(2,15)],LPUR,2)
@icon
def eternal_death(d):
    flames(d,PUR,56,30); flames(d,LPUR,56,16,(20,32,44)); skull(d,32,32,1.15)
    for x in (25,39): C(d,x,29,2,LPUR)
    L(d,[(19,18),(24,8),(28,16),(32,6),(36,16),(40,8),(45,18)],GOLD,3)
@icon
def divine_lightning(d): bolt(d,32,32,1.2,GOLD); bolt(d,32,32,.7,LIGHT)
@icon
def thunderstorm(d):
    cloud(d,21,BRONZE); L(d,[(18,28),(46,28)],DARK,2); bolt(d,30,44,.55,LIGHT)
    for x in (13,19,45,51): L(d,[(x,39),(x-4,50)],AQUA,2)
@icon
def sky_judgment(d):
    for x,h in ((16,16),(32,8),(48,20)):
        d.rectangle([x-4,h,x+4,50],fill=GOLD); d.rectangle([x-1,h,x+1,50],fill=LIGHT)
        L(d,[(x-6,h),(x+3,h+9),(x-3,h+17),(x+5,h+26)],AQUA,2)
    d.rectangle([8,50,56,55],fill=MARBLE)
@icon
def wind_of_olympus(d):
    for off,c in ((0,MARBLE),(math.pi*2/3,AQUA),(math.pi*4/3,GOLD)):
        L(d,[(32+math.cos(off+t/7)*(3+t),32+math.sin(off+t/7)*(3+t)) for t in range(0,21)],c,4)
@icon
def thunder_spear(d):
    spear(d,(12,54),(44,18),GOLD,LIGHT); bolt(d,20,22,.45,AQUA); bolt(d,45,43,.45,AQUA)
@icon
def wrath_of_olympus(d):
    C(d,32,32,23,BRONZE); C(d,32,32,23,None,GOLD,3); C(d,32,32,18,DARK)
    rays(d,32,32,19,22,16,LIGHT,2); bolt(d,32,32,.95,LIGHT)
@icon
def tidal_crush(d): wave(d,22,BLUE,AQUA); L(d,[(14,46),(26,40),(36,47),(50,42)],AQUA,2)
@icon
def trident_storm(d):
    trident(d,GOLD)
    for x,y in ((10,44),(54,44),(13,30),(51,30)): L(d,[(x,y),(x,y+8)],AQUA,2); C(d,x,y,2,AQUA)
@icon
def ocean_prison(d):
    C(d,32,32,17,BLUE); d.arc([20,20,42,42],180,280,fill=AQUA,width=3)
    d.ellipse([7,26,57,40],outline=BRONZE,width=3); d.ellipse([22,7,42,57],outline=GOLD,width=3); C(d,39,42,2,AQUA)
@icon
def seaquake(d):
    P(d,[(10,18),(30,10),(27,28),(34,36),(26,55),(10,48)],STONE); P(d,[(36,10),(54,18),(54,48),(33,55),(41,36),(34,27)],STONE)
    L(d,[(33,10),(30,28),(37,36),(29,56)],AQUA,4)
    for a,b in (((29,28),(16,32)),((38,36),(50,30)),((33,20),(44,19))): L(d,[a,b],BLUE,2)
@icon
def leviathan_summon(d):
    L(d,[(12,52),(20,38),(32,46),(44,40),(42,24),(30,20),(30,14)],(54,160,130),8)
    P(d,[(24,8),(42,8),(52,16),(38,18),(48,24),(30,24),(22,18)],(54,160,130)); C(d,34,14,3,LIGHT); C(d,34,14,1,BLACK)
    for x,y in ((17,37),(32,40),(47,33)): P(d,[(x-3,y),(x+2,y-8),(x+4,y+1)],GOLD)
    wave_y=52; L(d,[(8,wave_y),(18,wave_y-4),(28,wave_y+2),(40,wave_y-3),(56,wave_y)],AQUA,3)
@icon
def wrath_of_the_deep(d):
    for y in (10,48): L(d,[(8+i*8,y+(4 if i%2 else -2)) for i in range(7)],BLUE,5)
    P(d,[(7,32),(19,19),(32,16),(45,19),(57,32),(45,45),(32,48),(19,45)],(36,110,110))
    P(d,[(12,32),(32,20),(52,32),(32,44)],GOLD); P(d,[(32,21),(37,32),(32,43),(27,32)],BLACK); C(d,25,27,2,LIGHT)
@icon
def blood_rage(d): helmet(d,RED,(120,20,18),LIGHT)
@icon
def war_cry(d):
    P(d,[(9,40),(14,46),(30,44),(44,36),(50,50),(56,14),(40,20),(28,32),(14,34)],BRONZE)
    d.ellipse([45,12,58,50],fill=GOLD); d.ellipse([48,18,55,44],fill=BLACK)
    for x in (18,28): L(d,[(x,33),(x+3,45)],GOLD,2)
    for r in (8,14): d.arc([14-r,30-r,14+r,30+r],190,290,fill=LIGHT,width=2)
@icon
def divine_cleave(d):
    axe(d,(16,56),(38,20),MARBLE); C(d,38,20,4,GOLD); L(d,[(8,26),(14,13),(28,7)],LIGHT,3)
@icon
def army_of_war(d):
    for x in (10,54): spear(d,(x,56),(x,14),DARK,MARBLE)
    helmet(d,GOLD,RED)
@icon
def berserker_charge(d):
    for y in (20,32,44): L(d,[(7,y),(19,y)],ORANGE,2)
    C(d,42,16,6,BRONZE); L(d,[(36,10),(46,8),(52,14)],RED,4)
    P(d,[(34,21),(44,25),(33,39),(25,35)],BRONZE)
    L(d,[(29,36),(34,46),(28,56)],BRONZE,5); L(d,[(27,36),(19,43),(10,45)],BRONZE,5)
    L(d,[(38,25),(46,33),(54,30)],BRONZE,4); C(d,51,31,8,GOLD); C(d,51,31,3,RED)
@icon
def god_of_war(d):
    flames(d,RED,57,34); flames(d,ORANGE,57,18,(18,32,46))
    axe(d,(14,54),(46,18),MARBLE); spear(d,(52,54),(16,14),GOLD,LIGHT); C(d,32,35,7,GOLD); C(d,32,35,3,RED)
@icon
def divine_counter(d):
    C(d,32,32,23,BRONZE); C(d,32,32,23,None,GOLD,3); C(d,32,32,14,None,GOLD,2)
    L(d,[(23,42),(32,21),(41,42)],LIGHT,4)
    for a in range(8): C(d,32+math.cos(a*math.pi/4)*19,32+math.sin(a*math.pi/4)*19,2,LIGHT)
@icon
def spear_of_wisdom(d):
    spear(d,(12,54),(45,18),GOLD,LIGHT)
    for s in (1,-1):
        for k in range(4): L(d,[(24+k*4,42-k*4.4),(24+k*4+(-9 if s>0 else 3),42-k*4.4+(-3 if s>0 else 9))],MARBLE,2)
@icon
def tactical_trap(d):
    P(d,[(8,38),(32,26),(56,38),(32,50)],MARBLE); P(d,[(8,38),(32,50),(32,57),(8,45)],STONE); P(d,[(56,38),(32,50),(32,57),(56,45)],DARK)
    P(d,[(18,37),(32,31),(46,37),(32,43)],GOLD)
    for x,y in ((18,30),(32,24),(46,30)): P(d,[(x-4,y),(x,y-15),(x+4,y)],BRONZE)
@icon
def golden_guardians(d): owl(d,32,30,1.15); d.rectangle([14,54,50,57],fill=MARBLE)
@icon
def war_strategy(d):
    d.rectangle([13,13,51,51],fill=(206,180,128))
    for x in (11,53): d.rounded_rectangle([x-4,9,x+4,55],3,fill=BRONZE)
    L(d,[(20,45),(26,33),(36,36),(43,21)],RED,2); P(d,[(46,17),(38,20),(44,26)],RED)
    for x,y in ((20,21),(28,19),(42,43)): P(d,[(x,y-4),(x-4,y+3),(x+4,y+3)],DARK)
    C(d,20,45,3,BLUE); L(d,[(30,45),(36,51)],RED,2); L(d,[(36,45),(30,51)],RED,2)
@icon
def divine_conquest(d):
    spear(d,(10,56),(48,12),MARBLE,LIGHT); spear(d,(54,56),(16,12),MARBLE,LIGHT); owl(d,32,34,.95)
@icon
def solar_arrow(d):
    C(d,42,22,9,ORANGE); rays(d,42,22,11,17,10,GOLD,2); arrow(d,(11,53),(40,24),MARBLE)
@icon
def sunburst(d):
    for i in range(12):
        a=math.tau*i/12; q=lambda r,o:(32+math.cos(a+o)*r,32+math.sin(a+o)*r)
        P(d,[q(12,-.22),q(25 if i%2==0 else 19,0),q(12,.22)],GOLD)
    C(d,32,32,13,ORANGE); C(d,32,32,13,None,GOLD,3); C(d,32,32,5,LIGHT)
@icon
def solar_rain(d):
    d.pieslice([14,-10,50,22],0,180,fill=ORANGE)
    for x,y in ((18,34),(32,44),(46,32)): arrow(d,(x+3,y-16),(x-3,y+6))
@icon
def light_dash(d):
    P(d,[(22,20),(32,20),(34,38),(52,43),(53,48),(22,48)],GOLD); d.rectangle([20,49,54,53],fill=DARK)
    for y in (26,33): L(d,[(22,y),(33,y+3)],DARK,2)
    for k,e in enumerate(((6,10),(5,21),(8,31))): P(d,[(26,30+k*3),e,(e[0]+12,e[1]+10),(24,36+k*3)],MARBLE); L(d,[(26,30+k*3),e],LIGHT,2)
@icon
def solar_prison(d):
    C(d,32,32,21,None,ORANGE,7); C(d,32,32,21,None,LIGHT,2); rays(d,32,32,23,27,12,GOLD,3)
    for x in (24,32,40): L(d,[(x,15),(x,49)],GOLD,3)
@icon
def supernova(d):
    rays(d,32,32,6,27,8,ORANGE,6); rays(d,32,32,6,22,16,GOLD,2)
    C(d,32,32,16,GOLD); C(d,32,32,16,None,DARK,2); C(d,32,32,11,ORANGE); C(d,32,32,7,LIGHT); rays(d,32,32,12,15,12,DARK,2)

def octagon(m,c=12): return [(m+c,m),(63-m-c,m),(63-m,m+c),(63-m,63-m-c),(63-m-c,63-m),(m+c,63-m),(m,63-m-c),(m,m+c)]

def render(god,slot,name):
    rim={0:(140,96,58),1:BRONZE,2:BRONZE,3:GOLD,4:GOLD,5:LIGHT}[slot]
    img=Image.new('RGBA',(64,64)); d=ImageDraw.Draw(img)
    P(d,octagon(0),BLACK); P(d,octagon(1),rim); P(d,octagon(4),DARK); P(d,octagon(5),GODS[god])
    rnd=random.Random(name)
    for _ in range(140):  # hammered-metal grain
        x,y=rnd.randrange(12,52),rnd.randrange(12,52); r,g,b,a=img.getpixel((x,y)); k=rnd.choice((-8,10))
        img.putpixel((x,y),(max(r+k,0),max(g+k,0),max(b+k,0),a))
    if slot>=1:  # rare: gold corner studs
        for x,y in ((8,8),(55,8),(8,55),(55,55)): C(d,x,y,2,LIGHT if slot>=3 else GOLD)
    if slot>=4:  # legendary: engraved meander along the rim
        for x in range(17,45,7):
            for y in (1,60): L(d,[(x,y+2),(x,y),(x+4,y),(x+4,y+2),(x+2,y+2)],DARK,1)
    layer=Image.new('RGBA',(64,64)); I[name](ImageDraw.Draw(layer))
    layer=layer.resize((52,52),Image.NEAREST); full=Image.new('RGBA',(64,64)); full.paste(layer,(6,6))
    alpha=full.getchannel('A')
    if slot>=2:  # epic and up: magical glow
        glow=Image.new('RGBA',(64,64),{'hades':PUR,'zeus':AQUA,'poseidon':BLUE,'ares':RED,'athena':GOLD,'apollo':ORANGE}[god]+(0,))
        glow.putalpha(alpha.filter(ImageFilter.MaxFilter(5)).filter(ImageFilter.GaussianBlur(3)).point(lambda v:min(255,int(v*(1.3 if slot==5 else .9)))))
        inside=Image.new('L',(64,64)); ImageDraw.Draw(inside).polygon(octagon(5),fill=255)
        glow.putalpha(ImageChops.multiply(glow.getchannel('A'),inside)); img.alpha_composite(glow)
    edge=Image.new('RGBA',(64,64),BLACK+(0,)); edge.putalpha(alpha.filter(ImageFilter.MaxFilter(3))); img.alpha_composite(edge)
    img.alpha_composite(full)
    hi=ImageChops.subtract(alpha,ImageChops.offset(alpha,1,1))  # raised top-left edge
    shine=Image.new('RGBA',(64,64),(255,245,210,0)); shine.putalpha(hi.point(lambda v:v//3)); img.alpha_composite(shine)
    return img

def write(path,obj):
    os.makedirs(os.path.dirname(path),exist_ok=True)
    with open(path,'w') as f: json.dump(obj,f,indent=2)

root='resourcepack'; base=root+'/assets/greekgods'
write(root+'/pack.mcmeta',{"pack":{"min_format":75,"max_format":104,"description":"Greek Gods ability icons"}})
sheet=Image.new('RGBA',(6*72+8,6*72+8),(30,24,20,255))
for row,(god,names) in enumerate(NAMES.items()):
    for slot,n in enumerate(names.split()):
        img=render(god,slot,n); os.makedirs(f'{base}/textures/item/{god}',exist_ok=True); img.save(f'{base}/textures/item/{god}/{n}.png')
        write(f'{base}/models/item/{god}/{n}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"greekgods:item/{god}/{n}"}})
        write(f'{base}/items/{n}.json',{"model":{"type":"minecraft:model","model":f"greekgods:item/{god}/{n}"}})
        sheet.alpha_composite(img,(slot*72+8,row*72+8))
assert len(I)==36
sheet.resize((sheet.width*2,sheet.height*2),Image.NEAREST).save('icon_preview.png')
