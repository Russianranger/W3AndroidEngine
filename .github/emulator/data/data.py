"""Makes the placeholder game data and the test map: data.py <out folder> <repository> [font file]"""
import os, shutil, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from formats import blp, ini, mdx, slk, w3e, w3i, wpm

OUT = sys.argv[1]
shutil.rmtree(OUT, ignore_errors=True)
TILES = 64

def put(path, data):
    file = os.path.join(OUT, *path.split('\\'))
    os.makedirs(os.path.dirname(file), exist_ok=True)
    with open(file, 'wb') as f:
        f.write(data if isinstance(data, bytes) else data.replace('\n', '\r\n').encode('utf-8'))

# ---- pictures and models
def texture(path, *args, **kwargs):
    put(path, blp(*args, **kwargs))

GROUND = [('Ldrt', 'Dirt', (112, 84, 56)), ('Lgrs', 'Grass', (62, 104, 48))]
for _, name, color in GROUND:
    texture('TerrainArt\\Test\\%s.blp' % name, color, 256)
texture('TerrainArt\\Test\\Blight.blp', (70, 50, 80), 256)
texture('ReplaceableTextures\\Cliff\\Cliff0.blp', (100, 90, 80), 256)
for i, color in enumerate([(255, 3, 3), (0, 66, 255), (28, 230, 185), (84, 0, 129), (255, 252, 0), (254, 138, 14),
                           (32, 192, 0), (229, 91, 176), (149, 150, 151), (126, 191, 241), (16, 98, 70), (78, 42, 4)] + [(60, 60, 60)] * 16):
    texture('ReplaceableTextures\\TeamColor\\TeamColor%02d.blp' % i, color, 16)
    texture('ReplaceableTextures\\TeamGlow\\TeamGlow%02d.blp' % i, color, 16)
texture('Textures\\Black32.blp', (0, 0, 0), 32)
texture('Textures\\white.blp', (255, 255, 255), 32)
texture('Textures\\Metal.blp', (150, 150, 160), 64)
texture('Textures\\Cloth.blp', (160, 120, 70), 64)
texture('Textures\\Leaf.blp', (30, 90, 30), 64)
for name in ('gold', 'neutralbuilding', 'hero', 'gold-entangled', 'gold-haunted'):
    texture('UI\\MiniMap\\minimap-%s.blp' % name, (255, 220, 0), 16)
for name in ('SelectionCircleSmall', 'SelectionCircleMed', 'SelectionCircleLarge'):
    texture('ReplaceableTextures\\Selection\\%s.blp' % name, (255, 255, 255), 64, border=(255, 255, 255), alpha=120)
for name in ('Shadow', 'ShadowFlyer', 'ShadowHouse'):
    texture('ReplaceableTextures\\Shadows\\%s.blp' % name, (0, 0, 0), 32, alpha=90)
ICONS = {'Move': (60, 160, 60), 'Stop': (190, 50, 40), 'HoldPosition': (150, 150, 60), 'Attack': (200, 90, 20), 'Patrol': (60, 90, 190),
         'Cancel': (140, 20, 20), 'BasicStruct': (120, 90, 50), 'Skillz': (200, 60, 200), 'RallyPoint': (60, 190, 190), 'Footman': (90, 110, 200),
         'Peasant': (200, 170, 90), 'HeroPaladin': (230, 200, 60), 'TownHall': (110, 110, 190), 'Bolt': (90, 200, 240), 'Potion': (220, 40, 60),
         'Grunt': (60, 130, 40), 'Repair': (170, 140, 60), 'Gather': (170, 170, 60), 'Box': (120, 120, 120)}
for name, color in ICONS.items():
    texture('ReplaceableTextures\\CommandButtons\\BTN%s.blp' % name, color, 64, border=(20, 20, 20))
    texture('ReplaceableTextures\\CommandButtonsDisabled\\DISBTN%s.blp' % name, tuple(c // 3 for c in color), 64, border=(20, 20, 20))
UI = {'Console': (45, 40, 60), 'ToolTipBack': (10, 10, 20), 'Border': (170, 140, 60), 'Button': (40, 50, 110), 'Bar': (40, 160, 60), 'Dark': (15, 15, 25)}
for name, color in UI.items():
    texture('UI\\Test\\%s.blp' % name, color, 32)

SEQUENCES = [('Stand', 1000, True), ('Walk', 800, True), ('Attack', 700, False), ('Death', 1000, False), ('Decay Flesh', 1000, False),
             ('Decay Bone', 1000, False), ('Spell', 800, False), ('Stand Work', 800, True), ('Birth', 1000, False), ('Portrait', 1000, True)]
SPOTS = [('Origin Ref ', 0), ('Overhead Ref ', 110), ('Chest Ref ', 60), ('Head Ref ', 90), ('Hand Right Ref ', 50), ('Weapon Ref ', 50), ('Foot Ref ', 0)]
def unit(path, width, height, skin):
    model = mdx(path.split('\\')[-1], [(-width, -width, 0, width, width, height * 0.75, 0), (-width * 0.5, -width * 0.5, height * 0.75, width * 0.5, width * 0.5, height, 1),
                                       (width, -width * 0.2, height * 0.45, width * 1.6, width * 0.2, height * 0.55, 1)], [1, skin], SEQUENCES, SPOTS)
    put(path + '.mdx', model)
    put(path + '_Portrait.mdx', model)
unit('Units\\Test\\Soldier', 22, 90, 'Textures\\Metal.blp')
unit('Units\\Test\\Worker', 18, 75, 'Textures\\Cloth.blp')
unit('Units\\Test\\Hero', 30, 120, 'Textures\\white.blp')
unit('Units\\Test\\Brute', 26, 95, 'Textures\\Leaf.blp')
unit('Buildings\\Test\\Hall', 150, 220, 'Textures\\Metal.blp')
put('Doodads\\Test\\Tree.mdx', mdx('Tree', [(-12, -12, 0, 12, 12, 90, 0), (-45, -45, 90, 45, 45, 220, 1)], ['Textures\\Cloth.blp', 'Textures\\Leaf.blp'], SEQUENCES[:4]))
put('Doodads\\Test\\Crate.mdx', mdx('Crate', [(-30, -30, 0, 30, 30, 60, 0)], ['Textures\\Cloth.blp'], SEQUENCES[:4]))
put('Objects\\Test\\Chest.mdx', mdx('Chest', [(-16, -16, 0, 16, 16, 24, 0)], ['Textures\\Cloth.blp'], SEQUENCES[:4]))
ARROW = [(0, -0.003 * (i + 1), 0, 0.0022 * (i + 1), -0.003 * i, 0.001, 0) for i in range(9)] + [(0.004, -0.036, 0, 0.009, -0.027, 0.001, 0)]
put('UI\\Feedback\\Cursor\\HumanCursor.mdx', mdx('Cursor', ARROW, ['Textures\\Gold.blp'], [(n, 1000, True) for n in ('Normal', 'Select', 'Target', 'Target Select', 'Invalid Target', 'Hold Item') + tuple('Scroll ' + d for d in ('Left', 'Right', 'Up', 'Down', 'Up Left', 'Up Right', 'Down Left', 'Down Right'))]))
texture('Textures\\Gold.blp', (255, 215, 20), 16)
texture('UI\\Test\\Clear.blp', (0, 0, 0), 16, alpha=0)
for path in ('UI\\Feedback\\Confirmation\\Confirmation', 'UI\\Feedback\\Target\\Target', 'UI\\Feedback\\Autocast\\UI-ModalButtonOn',
             'UI\\Feedback\\Cooldown\\UI-Cooldown-Indicator', 'UI\\Feedback\\RallyPoint\\RallyPoint', 'UI\\Feedback\\WaypointFlags\\WaypointFlag', 'UI\\Test\\Clock', 'UI\\Test\\Ping'):
    put(path + '.mdx', mdx(path.split('\\')[-1], [(0, 0, 0, 20, 20, 2, 0)], ['Textures\\white.blp'], [('Stand', 1000, True), ('Birth', 500, False), ('Death', 500, False)]))
CLIFFS = {'AAAB': 1, 'AAAC': 1, 'AABA': 1, 'AABB': 2, 'AABC': 0, 'AACA': 1, 'AACB': 0, 'AACC': 1, 'ABAA': 1, 'ABAB': 1, 'ABAC': 0, 'ABBA': 2, 'ABBB': 1, 'ABBC': 0, 'ABCA': 0,
          'ABCB': 0, 'ABCC': 0, 'ACAA': 1, 'ACAB': 0, 'ACAC': 1, 'ACBA': 0, 'ACBB': 0, 'ACBC': 0, 'ACCA': 1, 'ACCB': 0, 'ACCC': 1, 'BAAA': 1, 'BAAB': 1, 'BAAC': 0, 'BABA': 1,
          'BABB': 1, 'BABC': 0, 'BACA': 0, 'BACB': 0, 'BACC': 0, 'BBAA': 1, 'BBAB': 1, 'BBAC': 0, 'BBBA': 1, 'BBCA': 0, 'BCAA': 0, 'BCAB': 0, 'BCAC': 0, 'BCBA': 0, 'BCCA': 0}
import re
java = open(sys.argv[2] + '/core/src/com/etheller/warsmash/viewer5/handlers/w3x/Variations.java').read()
cliff = mdx('Cliff', [(-128, 0, 0, 0, 128, 128, 0)], ['Textures\\Cloth.blp'], [('Stand', 1000, True)])
for which, name, most in re.findall(r'(cliffVariations|cityCliffVariations)\.put\("(\w+)", (\d+)\)', java):
    kind = 'CityCliffs' if which.startswith('city') else 'Cliffs'
    for i in range(int(most) + 1):
        for kind in ('Cliffs', 'CityCliffs'):
            put('Doodads\\Terrain\\%s\\%s%s%d.mdx' % (kind, kind, name, i), cliff)

# ---- terrain tables
put('TerrainArt\\Terrain.slk', slk([dict(tileID=i, dir='TerrainArt\\Test', file=n, comment=n, name=n, buildable=1, footprints=0, walkable=1, flyable=1, blightPri=1, convertTo='', InBeta=1)
                                    for i, n, _ in GROUND], 'tileID'))
put('TerrainArt\\CliffTypes.slk', slk([dict(cliffID='CLdi', cliffModelDir='Cliffs', rampModelDir='CliffTrans', texDir='ReplaceableTextures\\Cliff', texFile='Cliff0', name='Dirt cliff',
                                            groundTile='Ldrt', upperTile='', cliffClass='c1', oldID=0)], 'cliffID'))
put('TerrainArt\\Water.slk', slk([dict(waterID='LSha', height=-0.7, texFile='', numTex=0, texRate=0)], 'waterID'))
put('TerrainArt\\Weather.slk', slk([dict(effectID='RAhr', name='Rain')], 'effectID'))
put('Splats\\UberSplatData.slk', slk([dict(Name='HMED', comment='Medium', Dir='ReplaceableTextures\\Shadows', file='ShadowHouse', BlendMode=0, Scale=110, BirthTime=1, PauseTime=5, Decay=1)], 'Name'))
put('Splats\\SplatData.slk', slk([dict(Name='FSTP', comment='Step', Dir='ReplaceableTextures\\Shadows', file='Shadow')], 'Name'))
put('Splats\\SpawnData.slk', slk([dict(Name='NONE', Model='')], 'Name'))
put('Splats\\LightningData.slk', slk([dict(Name='CLPB', comment='Chain', Dir='Textures', file='white', AvgSegLen=128, Width=20, R=1, G=1, B=1, A=1, NoiseScale=0.05, TexCoordScale=0.5, Duration=1, version=0)], 'Name'))

# ---- units
HUGE = 10
def u(id, name, model, icon, **values):
    row = dict(id=id, name=name, model=model, icon=icon, race='human', prio=4, type='', isbldg=0, hp=42000, mana=0, spd=270, collision=31, attack=1, damage=12, range=90, cool=1.35,
               abil='', heroabil='', sight=1400, level=2, scale=1.4, gold=135, food=2, targ='ground', hero=0, builds='', trains='', buttonx=0, buttony=0, items='')
    row.update(values)
    return row
UNITS = [u('hfoo', 'Test Soldier', 'Units\\Test\\Soldier', 'Footman', type='standon'),
         u('hpea', 'Test Worker', 'Units\\Test\\Worker', 'Peasant', type='peon', hp=220, damage=5, spd=190, collision=16, prio=2, abil='Ahar,Ahrp', builds='htow', food=1, scale=1.2),
         u('Hpal', 'Test Hero', 'Units\\Test\\Hero', 'HeroPaladin', hp=90000, mana=0, prio=9, hero=1, level=5, abil='AInv', heroabil='AHtb,AHds', scale=1.8, spd=290, damage=2),
         u('htow', 'Test Hall', 'Buildings\\Test\\Hall', 'TownHall', isbldg=1, type='townhall,mechanical', hp=1500, spd=0, attack=0, collision=144, abil='Argd,Argl', trains='hpea,hfoo,Hpal', scale=4.0, food=0, prio=1, targ='structure'),
         u('ogru', 'Test Brute', 'Units\\Test\\Brute', 'Grunt', race='orc', hp=70000, damage=18, type='standon')]
def cells(*names, **renamed):
    return names, renamed
put('Units\\UnitData.slk', slk([dict(unitID=x['id'], sort='a1', comment=x['name'], race=x['race'], prio=x['prio'], threat=1, type=x['type'], valid=1, deathType=0 if x['isbldg'] else 3, death=3,
                                     canSleep=0, cargoSize=1, movetp='' if x['isbldg'] else 'foot', moveHeight=0, moveFloor=0, launchX=0, launchY=0, launchZ=60, impactZ=60, turnRate=0.6, propWin=60, orientInterp=4,
                                     formation=0, castpt=0.3, castbsw=0.5, targType=x['targ'], pathTex='_', fatLOS=0, points=100, nbmmIcon=0, canFlee=1, requireWaterRadius=0, InBeta=1, version=1, buffType='_', buffRadius='-', nameCount=1 if x['hero'] else 0)
                                for x in UNITS], 'unitID'))
put('Units\\UnitBalance.slk', slk([dict(unitBalanceID=x['id'], sortBalance='a1', level=x['level'], goldcost=x['gold'], lumbercost=0, goldRep=x['gold'], lumberRep=0, fmade=12 if x['isbldg'] else 0, fused=x['food'],
                                        bountydice=1, bountysides=3, bountyplus=10, stockMax=3, stockRegen=30, stockStart=0, HP=x['hp'], realHP=x['hp'], regenHP=0.25, regenType='always', manaN=x['mana'], realM=x['mana'], mana0=x['mana'], regenMana=0.01,
                                        **{'def': 2, 'defUp': 2}, defType='large', spd=x['spd'], bldtm=20, reptm=20, sight=x['sight'], nsight=800, STR=22 if x['hero'] else '-', INT=17 if x['hero'] else '-', AGI=13 if x['hero'] else '-',
                                        STRplus=2.7 if x['hero'] else '-', INTplus=1.8 if x['hero'] else '-', AGIplus=1.5 if x['hero'] else '-', Primary='STR' if x['hero'] else '_', collision=x['collision'],
                                        upgrades='', tilesets='*', nbrandom=0, isbldg=x['isbldg'], preventPlace='_', requirePlace='_', InBeta=1, maxSpd=0, minSpd=0)
                                   for x in UNITS], 'unitBalanceID'))
put('Units\\UnitAbilities.slk', slk([dict(unitAbilID=x['id'], sortAbil='a1', auto='_', abilList=x['abil'] or '_', heroAbilList=x['heroabil'] or '_', InBeta=1) for x in UNITS], 'unitAbilID'))
put('Units\\UnitWeapons.slk', slk([dict(unitWeapID=x['id'], sortWeap='a1', weapsOn=x['attack'], acquire=500, minRange='-', castpt=0.3, castbsw=0.5, launchX=0, launchY=0, launchZ=60, launchSwimZ=0, impactZ=60, impactSwimZ=0,
                                        weapType1='metalmediumslice', targs1='ground,structure,debris,item,ward,tree', showUI1=1, rangeN1=x['range'], RngTst='-', RngBuff1=250, atkType1='normal', weapTp1='normal', cool1=x['cool'], mincool1='-', dice1=1, sides1=2, dmgplus1=x['damage'],
                                        dmgUp1='-', mindmg1=x['damage'] + 1, avgdmg1=x['damage'] + 1.5, maxdmg1=x['damage'] + 2, dmgpt1=0.5, backSw1=0.5, Farea1='-', Harea1='-', Qarea1='-', Hfact1='-', Qfact1='-', splashTargs1='_', targCount1=1, damageLoss1=0, spillDist1=0, spillRadius1=0,
                                        weapType2='_', targs2='_', showUI2=1, rangeN2='-', atkType2='normal', weapTp2='_', cool2=1, dice2='-', sides2='-', dmgplus2='-', dmgpt2=0, backSw2=0, targCount2=1, InBeta=1) for x in UNITS], 'unitWeapID'))
put('Units\\UnitUI.slk', slk([dict(unitUIID=x['id'], file=x['model'], fileVerFlags=0, unitSound='', tilesets='*', tilesetSpecific=0, name=x['name'], unitClass='HUnit01', special=0, campaign=0, inEditor=1, hiddenInEditor=0, hostilePal='-', dropItems=1,
                                  nbmmIcon=0, useClickHelper=0, hideHeroBar=0, hideHeroMinimap=0, hideHeroDeathMsg=0, hideOnMinimap=0, blend=0.15, scale=x['scale'], scaleBull=1, maxPitch=10, maxRoll=10, elevPts='', elevRad=20, fogRad=0, walk=x['spd'] or 200, run=x['spd'] or 200,
                                  selZ=0, weap1='metal', weap2='_', teamColor=-1, customTeamColor=0, armor='Metal', modelScale=1, red=255, green=255, blue=255, uberSplat='HMED' if x['isbldg'] else '_', unitShadow='_' if x['isbldg'] else 'Shadow',
                                  buildingShadow='_', shadowW=140, shadowH=140, shadowX=50, shadowY=50, shadowOnWater=1, selCircOnWater=0, occH=0, InBeta=1) for x in UNITS], 'unitUIID'))
func, strings = {}, {}
for x in UNITS:
    func[x['id']] = {'Art': 'ReplaceableTextures\\CommandButtons\\BTN%s.blp' % x['icon'], 'Buttonpos': '%d,%d' % (UNITS.index(x) % 4, 0)}
    if x['trains']: func[x['id']]['Trains'] = x['trains']
    if x['builds']: func[x['id']]['Builds'] = x['builds']
    strings[x['id']] = {'Name': x['name'], 'Tip': 'Train ' + x['name'], 'Ubertip': '"A made-up unit."', 'Hotkey': x['name'][5]}
    if x['hero']: strings[x['id']]['Propernames'] = 'Tester'
for race in ('Campaign', 'Human', 'Neutral', 'NightElf', 'Orc', 'Undead'):
    put('Units\\%sUnitFunc.txt' % race, ini(func if race == 'Human' else {}))
    put('Units\\%sUnitStrings.txt' % race, ini(strings if race == 'Human' else {}))
    put('Units\\%sUpgradeFunc.txt' % race, ini({}))
    put('Units\\%sUpgradeStrings.txt' % race, ini({}))
# ---- abilities, items and the like
def a(alias, code, name, icon, x, y, levels=1, hero=0, **data):
    return dict(alias=alias, code=code, name=name, icon=icon, x=x, y=y, levels=levels, hero=hero, data=data)
ABILITIES = [a('AInv', 'AInv', 'Inventory', 'Box', 0, 0, DataA=6, DataB=1, DataC=1, DataD=1, DataE=1), a('Ahar', 'Ahar', 'Gather', 'Gather', 3, 1, DataA=1, DataB=10, DataC=10, Cool=1, Rng=100, targs='tree'),
             a('Ahrp', 'Ahrp', 'Repair', 'Repair', 1, 1, DataA=1, DataB=1, Rng=100), a('Argd', 'Argd', 'Return gold', 'Box', 0, 2), a('Argl', 'Argl', 'Return lumber', 'Box', 0, 2),
             a('AHtb', 'AHtb', 'Test Bolt', 'Bolt', 0, 2, 3, 1, DataA=100, Cost=75, Cool=9, Rng=600, targs='ground,enemies,organic'),
             a('AHds', 'AHds', 'Test Shield', 'Skillz', 1, 2, 3, 1, Cost=25, Cool=35, Dur=15, HeroDur=15),
             a('AIh1', 'AIhe', 'Heal', 'Potion', 0, 0, DataA=250, Cool=1), a('Amov', 'Amov', 'Move', 'Move', 0, 0), a('Aatk', 'Aatk', 'Attack', 'Attack', 3, 0)]
rows = []
for x in ABILITIES:
    row = dict(alias=x['alias'], code=x['code'], comments=x['name'], version=0, useInEditor=1, hero=x['hero'], item=0, sort='a1', race='human', checkDep=1, levels=x['levels'], reqLevel=0, levelSkip=2, priority=100)
    for level in range(1, x['levels'] + 1):
        row.update({'targs%d' % level: x['data'].get('targs', '_'), 'Cast%d' % level: 0, 'Dur%d' % level: x['data'].get('Dur', 0), 'HeroDur%d' % level: x['data'].get('HeroDur', 0), 'Cool%d' % level: x['data'].get('Cool', 0),
                    'Cost%d' % level: x['data'].get('Cost', 0), 'Area%d' % level: 0, 'Rng%d' % level: x['data'].get('Rng', 0), 'BuffID%d' % level: '', 'EfctID%d' % level: '', 'UnitID%d' % level: ''})
        for letter in 'ABCDEFGHI':
            row['Data%s%d' % (letter, level)] = x['data'].get('Data' + letter, 0)
    rows.append(row)
put('Units\\AbilityData.slk', slk(rows, 'alias'))
func, strings = {}, {}
for x in ABILITIES:
    func[x['alias']] = {'Art': 'ReplaceableTextures\\CommandButtons\\BTN%s.blp' % x['icon'], 'Buttonpos': '%d,%d' % (x['x'], x['y']), 'Order': {'AHtb': 'thunderbolt', 'AHds': 'divineshield', 'Ahar': 'harvest', 'Ahrp': 'repair'}.get(x['alias'], ''),
                        'Researchart': 'ReplaceableTextures\\CommandButtons\\BTN%s.blp' % x['icon'], 'Researchbuttonpos': '%d,%d' % (x['x'], 0)}
    strings[x['alias']] = {'Name': x['name'], 'Tip': ','.join([x['name']] * x['levels']), 'Ubertip': ','.join(['"A made-up ability."'] * x['levels']), 'Hotkey': x['name'][-1].upper(), 'Researchtip': 'Learn ' + x['name'], 'Researchubertip': '"Learn it."', 'Researchhotkey': x['name'][-1].upper()}
for race in ('Campaign', 'Common', 'Human', 'Neutral', 'NightElf', 'Orc', 'Undead', 'Item'):
    put('Units\\%sAbilityFunc.txt' % race, ini(func if race == 'Common' else {}))
    put('Units\\%sAbilityStrings.txt' % race, ini(strings if race == 'Common' else {}))
put('Units\\AbilityBuffData.slk', slk([dict(alias='BHds', code='BHds', comments='Shield', isEffect=0, version=0, useInEditor=1, sort='a', race='human')], 'alias'))
put('Units\\UpgradeData.slk', slk([dict(upgradeid='Rhme', comments='Swords', **{'class': 'melee'}, race='human', used=1, maxlevel=3, inherit=0, goldbase=100, goldmod=50, lumberbase=50, lumbermod=50, timebase=60, timemod=15)], 'upgradeid'))
put('Units\\ItemData.slk', slk([dict(itemID=i, comment=n, scriptname=n, version=0, **{'class': 'Permanent'}, Level=1, oldLevel=1, abilList=ab, cooldownID=ab, ignoreCD=0, uses=1, prio=1, usable=1, perishable=1, droppable=1, pawnable=1, sellable=1, pickRandom=1, powerup=0, drop=0,
                                     stockMax=1, stockRegen=30, stockStart=0, goldcost=100, lumbercost=0, HP=75, morph=0, armor='Wood', file='Objects\\Test\\Chest.mdx', scale=1, selSize=0, colorR=255, colorG=255, colorB=255, InBeta=1)
                                for i, n, ab in (('phea', 'Test Potion', 'AIh1'), ('ckng', 'Test Crown', '_'))], 'itemID'))
put('Units\\ItemFunc.txt', ini({'phea': {'Art': 'ReplaceableTextures\\CommandButtons\\BTNPotion.blp', 'Buttonpos': '0,0'}, 'ckng': {'Art': 'ReplaceableTextures\\CommandButtons\\BTNHeroPaladin.blp', 'Buttonpos': '1,0'}}))
put('Units\\ItemStrings.txt', ini({'phea': {'Name': 'Test Potion', 'Tip': 'Test Potion', 'Ubertip': '"Heals."', 'Description': 'Heals.'}, 'ckng': {'Name': 'Test Crown', 'Tip': 'Test Crown', 'Ubertip': '"Shines."', 'Description': 'Shines.'}}))
put('Units\\DestructableData.slk', slk([dict(DestructableID=i, category='D', tilesets='*', tilesetSpecific=0, dir='Doodads\\Test', file='Doodads\\Test\\' + f, lightweight=1, fatLOS=0, texID=0, texFile='_', comment=n, Name=n, useClickHelper=0, onCliffs=1, onWater=0, canPlaceDead=0, walkable=0, cliffHeight=0,
                                             targType=t, armor='Wood', numVar=1, HP=hp, occH=0, flyH=0, fixedRot=-1, selSize=0, minScale=1, maxScale=1, canPlaceRandScale=0, maxPitch=0, maxRoll=0, radius=0, fogRadius=0, fogVis=0, pathTex='_', pathTexDeath='_', deathSnd='_', shadow='_', showInMM=1,
                                             useMMColor=1, MMRed=20, MMGreen=60, MMBlue=20, InBeta=1, buildTime=60, repairTime=60, goldRep=0, lumberRep=0, selcircsize=0, portraitmodel='', colorR=255, colorG=255, colorB=255)
                                        for i, n, f, t, hp in (('LTlt', 'Test Tree', 'Tree', 'tree', 50), ('LTcr', 'Test Crate', 'Crate', 'debris', 80))], 'DestructableID'))
put('Doodads\\Doodads.slk', slk([dict(doodID='LOcg', category='O', tilesets='*', dir='Doodads\\Test', file='Crate', comment='Crate', Name='Crate', numVar=1, defScale=1, minScale=1, maxScale=1, visRadius=50, pathTex='none', InBeta=1)], 'doodID'))
for name, key in (('Units\\UnitMetaData', 'ID'), ('Units\\DestructableMetaData', 'ID'), ('Doodads\\DoodadMetaData', 'ID'), ('Units\\AbilityMetaData', 'ID'), ('Units\\AbilityBuffMetaData', 'ID'), ('Units\\UpgradeMetaData', 'ID'), ('Units\\UpgradeEffectMetaData', 'ID')):
    put(name + '.slk', slk([dict(ID='xxxx', field='none', slk='UnitData', index=-1, category='none', displayName='None', sort='a', type='int')], key))
# ---- sounds: tables without any
for name in ('UnitAckSounds', 'UnitCombatSounds', 'AnimSounds', 'UISounds', 'AmbienceSounds', 'AbilitySounds', 'AmbientMusic', 'DialogSounds', 'AnimLookups', 'PortraitAnims'):
    put('UI\\SoundInfo\\%s.slk' % name, slk([dict(SoundName='None', FileNames='', DirectoryBase='', Volume=100, Pitch=1, PitchVariance=0, Priority=10, Channel=0, Flags='', MinDistance=600, MaxDistance=10000, DistanceCutoff=3000, InBeta=1, version=0)], 'SoundName'))
put('UI\\SoundInfo\\MiscData.txt', ini({}))
# ---- constants
MISC = {'Misc': {}, 'Light': {'Direction': '0.3,-0.3,-0.7'}, 'TerrainZFog': {}, 'FontHeights': {},
        'SelectionCircle': dict(NumSizes=3, ScaleFactor=72.0, ImageWalkableZOffset=6, ColorFriend='255,0,255,0', ColorNeutral='255,255,255,0', ColorEnemy='255,255,0,0', Size00=100, Size01=180, Size02=300,
                                Texture00='ReplaceableTextures\\Selection\\SelectionCircleSmall.blp', Texture01='ReplaceableTextures\\Selection\\SelectionCircleMed.blp', Texture02='ReplaceableTextures\\Selection\\SelectionCircleLarge.blp',
                                TextureDotted00='ReplaceableTextures\\Selection\\SelectionCircleSmall.blp', TextureDotted01='ReplaceableTextures\\Selection\\SelectionCircleMed.blp', TextureDotted02='ReplaceableTextures\\Selection\\SelectionCircleLarge.blp')}
MISC['Camera'] = {}
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'misc.py')).read())
put('UI\\MiscData.txt', ini(MISC)); put('Units\\MiscData.txt', ini({'Misc': {}})); put('Units\\MiscGame.txt', ini({'Misc': GAME})); put('UI\\MiscUI.txt', ini({'Hotkeys': {}}))
put('Units\\UnitGlobalStrings.txt', ini({'Categories': {k: k for k in ('Giant', 'Undead', 'Summoned', 'Mechanical', 'Peon', 'Sapper', 'TownHall', 'Ancient', 'Neutral', 'Ward', 'StandOn', 'Tauren')}}))
put('UI\\WorldEditStrings.txt', ini({'WorldEditStrings': {}})); put('UI\\WorldEditGameStrings.txt', ini({'WorldEditStrings': {}}))
put('UI\\WorldEditData.txt', ini({'TileSets': {'L': 'WESTRING_LOCALE_LORDAERON_SUMMER,TerrainArt\\Test\\Blight'}}))
COMMANDS = {'CmdMove': ('Move', 0, 0, 'M'), 'CmdStop': ('Stop', 1, 0, 'S'), 'CmdHoldPos': ('HoldPosition', 2, 0, 'H'), 'CmdAttack': ('Attack', 3, 0, 'A'), 'CmdPatrol': ('Patrol', 0, 1, 'P'), 'CmdCancel': ('Cancel', 3, 2, 'ESC'),
            'CmdBuild': ('BasicStruct', 0, 2, 'B'), 'CmdBuildHuman': ('BasicStruct', 0, 2, 'B'), 'CmdSelectSkill': ('Skillz', 3, 1, 'O'), 'CmdRally': ('RallyPoint', 3, 1, 'Y'), 'CmdCancelBuild': ('Cancel', 3, 2, 'ESC'), 'CmdCancelTrain': ('Cancel', 3, 2, 'ESC'),
            'CmdAttackGround': ('Attack', 3, 1, 'G'), 'CmdCancelRevive': ('Cancel', 3, 2, 'ESC')}
put('Units\\CommandFunc.txt', ini({k: {'Art': 'ReplaceableTextures\\CommandButtons\\BTN%s.blp' % i, 'Buttonpos': '%d,%d' % (x, y)} for k, (i, x, y, _) in COMMANDS.items()}))
put('Units\\CommandStrings.txt', ini({**{'Errors': {k: k for k in ('Nogold', 'Nolumber', 'Nofood', 'Nomana', 'Cooldownover', 'Cantplace', 'Notenoughrange', 'Outofbounds', 'Targetunit', 'Canttargetloc', 'Targetenemy')}}, **{k: {'Tip': i, 'Ubertip': '"%s."' % i, 'Hotkey': h} for k, (i, _, _, h) in COMMANDS.items()}}))
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'frames.py')).read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'map.py')).read())
put('Units\\Human\\Footman\\Footman.mdx', mdx('Footman', [(-20, -20, 0, 20, 20, 80, 0)], ['Textures\\Metal.blp'], SEQUENCES, SPOTS))
if len(sys.argv) > 3:
    put('Fonts\\Test.ttf', open(sys.argv[3], 'rb').read())
print(sum(len(f) for _, _, f in os.walk(OUT)), 'files')
