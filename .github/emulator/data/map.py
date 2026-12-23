# The test map: a soldiers' squad, a worker, a hero with items and a hall of the player, two enemies, an ally, a tree and a crate.
MAP = 'Maps\\Test\\Test.w3x'
SCRIPT = '''globals
    unit udg_hero = null
    unit array udg_soldiers
endglobals

function config takes nothing returns nothing
    call SetPlayers(3)
    call SetTeams(3)
    call SetGamePlacement(ConvertPlacement(2))
    call DefineStartLocation(0, -512.0, -512.0)
    call DefineStartLocation(1, 1024.0, 1024.0)
    call DefineStartLocation(2, -1024.0, 1024.0)
    call SetPlayerStartLocation(Player(0), 0)
    call SetPlayerColor(Player(0), ConvertPlayerColor(0))
    call SetPlayerRacePreference(Player(0), ConvertRacePref(1))
    call SetPlayerRaceSelectable(Player(0), false)
    call SetPlayerController(Player(0), ConvertMapControl(0))
    call SetPlayerTeam(Player(0), 0)
    call SetPlayerStartLocation(Player(1), 1)
    call SetPlayerColor(Player(1), ConvertPlayerColor(1))
    call SetPlayerRacePreference(Player(1), ConvertRacePref(2))
    call SetPlayerController(Player(1), ConvertMapControl(1))
    call SetPlayerTeam(Player(1), 1)
    call SetPlayerStartLocation(Player(2), 2)
    call SetPlayerColor(Player(2), ConvertPlayerColor(2))
    call SetPlayerRacePreference(Player(2), ConvertRacePref(1))
    call SetPlayerController(Player(2), ConvertMapControl(1))
    call SetPlayerTeam(Player(2), 0)
endfunction

function Ally takes integer a, integer b returns nothing
    call SetPlayerAlliance(Player(a), Player(b), ConvertAllianceType(0), true)
    call SetPlayerAlliance(Player(a), Player(b), ConvertAllianceType(1), true)
    call SetPlayerAlliance(Player(a), Player(b), ConvertAllianceType(5), true)
endfunction

function main takes nothing returns nothing
    call SetCameraBounds(-3500.0, -3500.0, 3500.0, 3500.0, -3500.0, 3500.0, 3500.0, -3500.0)
    call Ally(0, 2)
    call Ally(2, 0)
    call SetPlayerState(Player(0), ConvertPlayerState(1), 5000)
    call SetPlayerState(Player(0), ConvertPlayerState(2), 5000)
    set udg_soldiers[0] = CreateUnit(Player(0), 'hfoo', -300.0, -200.0, 90.0)
    set udg_soldiers[1] = CreateUnit(Player(0), 'hfoo', -150.0, -200.0, 90.0)
    set udg_soldiers[2] = CreateUnit(Player(0), 'hfoo', 0.0, -200.0, 90.0)
    call CreateUnit(Player(0), 'hpea', 250.0, -200.0, 90.0)
    set udg_hero = CreateUnit(Player(0), 'Hpal', -450.0, 0.0, 90.0)
    call UnitAddItem(udg_hero, CreateItem('phea', -450.0, 0.0))
    call UnitAddItem(udg_hero, CreateItem('ckng', -450.0, 0.0))
    call CreateUnit(Player(0), 'htow', -1200.0, -900.0, 270.0)
    call CreateUnit(Player(1), 'ogru', 300.0, 500.0, 270.0)
    call CreateUnit(Player(1), 'ogru', 2200.0, 2200.0, 270.0)
    call CreateUnit(Player(2), 'hfoo', -600.0, 500.0, 270.0)
    call CreateDestructable('LTlt', 600.0, 0.0, 270.0, 1.0, 0)
    call CreateDestructable('LTcr', 500.0, -350.0, 270.0, 1.0, 0)
    call SetCameraPosition(0.0, 0.0)
endfunction
'''
put(MAP + '\\war3map.j', SCRIPT)
put(MAP + '\\war3map.w3e', w3e(TILES))
put(MAP + '\\war3map.w3i', w3i('Test', TILES, [(0, 1, 'Player 1', -512.0, -512.0), (1, 2, 'Player 2', 1024.0, 1024.0), (2, 2, 'Player 3', -1024.0, 1024.0)]))
put(MAP + '\\war3map.wpm', wpm(TILES))
put(MAP + '\\war3map.shd', bytes(TILES * TILES * 16))
put(MAP + '\\war3map.wts', '')
import struct as _s
put(MAP + '\\war3map.doo', b'W3do' + _s.pack('<IIIII', 8, 11, 0, 0, 0))
put(MAP + '\\war3mapUnits.doo', b'W3do' + _s.pack('<III', 8, 11, 0))
texture(MAP + '\\war3mapMap.blp', (70, 90, 50), 64)
# common.j: only what the map above calls; the engine makes the handle types itself.
TYPES = '''agent handle, event agent, player agent, widget agent, unit widget, destructable widget, item widget, ability agent, buff ability, force agent, group agent, trigger agent, triggercondition agent, triggeraction handle,
timer agent, location agent, region agent, rect agent, boolexpr agent, sound agent, conditionfunc boolexpr, filterfunc boolexpr, unitpool handle, itempool handle, race handle, alliancetype handle, racepreference handle,
gamestate handle, igamestate gamestate, fgamestate gamestate, playerstate handle, playerscore handle, playergameresult handle, unitstate handle, aidifficulty handle, eventid handle, gameevent eventid, playerevent eventid,
playerunitevent eventid, unitevent eventid, limitop eventid, widgetevent eventid, dialogevent eventid, unittype handle, gamespeed handle, gamedifficulty handle, gametype handle, mapflag handle, mapvisibility handle,
mapsetting handle, mapdensity handle, mapcontrol handle, playerslotstate handle, volumegroup handle, camerafield handle, camerasetup handle, playercolor handle, placement handle, startlocprio handle, raritycontrol handle,
blendmode handle, texmapflags handle, effect agent, effecttype handle, weathereffect handle, terraindeformation handle, fogstate handle, fogmodifier agent, dialog agent, button agent, quest agent, questitem agent,
defeatcondition agent, timerdialog agent, leaderboard agent, multiboard agent, multiboarditem agent, trackable agent, gamecache agent, version handle, itemtype handle, texttag handle, attacktype handle, damagetype handle,
weapontype handle, soundtype handle, lightning handle, pathingtype handle, image handle, ubersplat handle, hashtable agent'''
NATIVES = '''constant native ConvertPlacement takes integer i returns placement
constant native ConvertPlayerColor takes integer i returns playercolor
constant native ConvertRacePref takes integer i returns racepreference
constant native ConvertMapControl takes integer i returns mapcontrol
constant native ConvertAllianceType takes integer i returns alliancetype
constant native ConvertPlayerState takes integer i returns playerstate
constant native ConvertItemType takes integer i returns itemtype
native SetMapName takes string name returns nothing
native SetMapDescription takes string description returns nothing
native SetPlayers takes integer playercount returns nothing
native SetTeams takes integer teamcount returns nothing
native SetGamePlacement takes placement whichPlacementType returns nothing
native DefineStartLocation takes integer whichStartLoc, real x, real y returns nothing
native SetPlayerStartLocation takes player whichPlayer, integer startLocIndex returns nothing
native SetPlayerColor takes player whichPlayer, playercolor color returns nothing
native SetPlayerRacePreference takes player whichPlayer, racepreference whichRacePreference returns nothing
native SetPlayerRaceSelectable takes player whichPlayer, boolean value returns nothing
native SetPlayerController takes player whichPlayer, mapcontrol controlType returns nothing
native SetPlayerTeam takes player whichPlayer, integer whichTeam returns nothing
native SetPlayerAlliance takes player sourcePlayer, player otherPlayer, alliancetype whichAllianceSetting, boolean value returns nothing
native SetPlayerState takes player whichPlayer, playerstate whichPlayerState, integer value returns nothing
constant native Player takes integer number returns player
native CreateUnit takes player id, integer unitid, real x, real y, real face returns unit
native CreateItem takes integer itemid, real x, real y returns item
native UnitAddItem takes unit whichUnit, item whichItem returns boolean
native CreateDestructable takes integer objectid, real x, real y, real face, real scale, integer variation returns destructable
native SetCameraBounds takes real x1, real y1, real x2, real y2, real x3, real y3, real x4, real y4 returns nothing
native SetCameraPosition takes real x, real y returns nothing
native SetHeroLevel takes unit whichHero, integer level, boolean showEyeCandy returns nothing
'''
put('Scripts\\common.j', ''.join('type %s extends %s\n' % tuple(t.split()) for t in TYPES.replace('\n', ' ').split(',')) + NATIVES + '''globals
    constant boolean FALSE = false
    constant boolean TRUE = true
    constant itemtype ITEM_TYPE_UNKNOWN = ConvertItemType(7)
endglobals
''')
put('Scripts\\Blizzard.j', '''globals
    constant real bj_UNIT_FACING = 270.0
endglobals

function InitBlizzard takes nothing returns nothing
endfunction
''')
put('Scripts\\common.ai', '\n')
