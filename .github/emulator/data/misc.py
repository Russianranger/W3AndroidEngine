# Gameplay constants: round numbers of my own, enough for units to walk, fight and gather.
GAME = dict(AttackHalfAngle=0.5, MaxCollisionRadius=200, DecayTime=2, CallForHelp=600, CreepCallForHelp=600, AICallForHelp=1200, GuardDistance=600, MaxGuardDistance=1000, GuardReturnTime=5,
            BoneDecayTime=88, DissipateTime=3, StructureDecayTime=20, BulletDeathTime=5, CloseEnoughRange=100, Dawn=6, Dusk=18, DayHours=24, DayLength=480, BuildingAngle=270, RootAngle=335,
            FogFlashTime=10, DyingRevealRadius=400, FoggedAttackRevealRadius=400, CanDeactivateDivineShield=1, DefenseArmor=0.06, EtherealDamageBonus='1,1,1,1,1,1,1,1', EtherealHealBonus=1.66,
            GrantHeroXP='100,120,160,220,300', GrantNormalXP=25, HeroFactorXP='80,70,60,50,0', NeedHeroXP=200, UpkeepUsage='50,80,10000', UpkeepGoldTax='0,0.3,0.6', UpkeepLumberTax='0,0,0',
            AbilSaleAggroRange=700, ItemSaleAggroRange=700, UnitSaleAggroRange=700, AgiAttackSpeedBonus=0.02, AgiDefenseBase=-2, AgiDefenseBonus=0.3, AgiMoveBonus=0, AttackNotifyDelay=30, AttackNotifyRange=1250,
            AwakenBaseFactor=0.8, AwakenBaseLumberFactor=0, AwakenLevelFactor=0.4, AwakenLumberLevelFactor=0, AwakenMaxFactor=2, ChanceToMiss=0.25, ConstructionRefundRate=0.75, DropItemRange=100,
            FollowItemRange=200, FollowRange=300, FrostAttackSpeedDecrease=0.25, FrostMoveSpeedDecrease=0.3, GiveItemRange=100, HeroAwakenLifeFactor=0.5, HeroAwakenManaFactor=0, HeroAwakenManaStart=1,
            HeroReviveLifeFactor=1, HeroReviveManaFactor=0, HeroReviveManaStart=1, IntManaBonus=15, IntRegenBonus=0.05, MaxBldgSpeed=400, MaxUnitSpeed=400, MinBldgSpeed=25, MinUnitSpeed=150, MissDamageReduction=0.5,
            NeutralBuildingPollPeriod=0.5, PawnItemRange=300, PawnItemRate=0.5, PickupItemRange=150, RallyZOffset=0, ReactionDelay=0.25, ResearchRefundRate=1, ReviveBaseFactor=0.4, ReviveBaseLumberFactor=0,
            ReviveLevelFactor=0.1, ReviveLumberLevelFactor=0, ReviveMaxFactor=4, ReviveMaxTimeFactor=2, ReviveRefundRate=1, ReviveTimeFactor=0.65, ScaledAnimTime=190, SpellCastRangeBuffer=300, StrAttackBonus=1,
            StrHitPointBonus=25, StrRegenBonus=0.05, StructureFollowRange=300, SummonedKillFactor=0.5, TrainRefundRate=1, UpgradeRefundRate=0.75, FoodCeiling=100, GlobalExperience=0, HeroAbilityLevelSkip=2, HeroExpRange=1200,
            MaxHeroLevel=10, MaxUnitLevel=20, MaxLevelHeroesDrainExp=1, BuildingKillsGiveExp=1, GrantHeroXPFormulaA=1, GrantHeroXPFormulaB=0, GrantHeroXPFormulaC=100, GrantNormalXPFormulaA=1, GrantNormalXPFormulaB=5, GrantNormalXPFormulaC=5,
            NeedHeroXPFormulaA=1, NeedHeroXPFormulaB=100, NeedHeroXPFormulaC=0, RelativeUpgradeCost=0, TradingIncLarge=1000, TradingIncSmall=100, DisplayEnemyInventory=1, DisplayBuildingStatus=1, MagicImmunesResistDamage=1)
for kind in ('Normal', 'Pierce', 'Siege', 'Magic', 'Chaos', 'Hero', 'Spells', 'Unknown'):
    GAME['DamageBonus' + kind] = '1,1,1,1,1,1,1,1'
MISC['Misc'].update(GAME)
MISC['Misc'].update(dict(GoldTextColor='255,255,220,0', GoldTextVelocity='0,0.03,0', GoldTextLifetime=2, GoldTextFadeStart=1, LumberTextColor='255,0,200,80', LumberTextVelocity='0,0.03,0', LumberTextLifetime=2, LumberTextFadeStart=1,
                         BountyTextColor='255,255,220,0', BountyTextVelocity='0,0.03,0', BountyTextLifetime=3, BountyTextFadeStart=2, MissTextColor='255,255,0,0', MissTextVelocity='0,0.03,0', MissTextLifetime=3, MissTextFadeStart=1,
                         CriticalStrikeTextColor='255,255,0,0', CriticalStrikeTextVelocity='0,0.04,0', CriticalStrikeTextLifetime=5, CriticalStrikeTextFadeStart=2, ShadowStrikeTextColor='255,160,255,0', ShadowStrikeTextVelocity='0,0.04,0',
                         ShadowStrikeTextLifetime=5, ShadowStrikeTextFadeStart=2, ManaBurnTextColor='255,82,82,255', ManaBurnTextVelocity='0,0.04,0', ManaBurnTextLifetime=5, ManaBurnTextFadeStart=2, BashTextColor='255,0,0,255', BashTextVelocity='0,0.04,0',
                         BashTextLifetime=5, BashTextFadeStart=2, HumanGoldMineTextHeight=0))
MISC['Camera'].update(dict(FOV='70,70,70', AOA='304,304,335,335', AOAInterior='304,304,335', Rotation='90,90,90', Distance='1650,1650,1000,1650', DistanceMin='1650', DistanceMax='1650', FarZ='5000,5000,5000', NearZ='100', Height='0,0,0', ListenerDistance=0, ListenerAOA=304))
MISC['Listener'] = dict(ListenerDistance='1650', ListenerAOA='304')
MISC['Camera'].update(dict(FOV='70,70,70,70,70,70', AOA='304,304,304,304,304,304', Rotation=','.join(['90'] * 18), Distance='1650,1650,1650,1650,1650,1650', FarZ='5000,5000,5000,5000,5000,5000', NearZ='100,100,100,100,100,100', Height='0,0,0,0,0,0'))
MISC['Listener'] = dict(ListenerDistance='1650,1650,1650,1650,1650,1650', ListenerAOA='304,304,304,304,304,304')
MISC['CameraRates'] = dict(AOA=60, FOV=60, Rotation=180, Distance=2000, Forward=3000, Strafe=3000)
