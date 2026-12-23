# The interface's frames: the names the engine asks for, in a plain layout of my own.
FONT = 'Font "MasterFont",0.011,'
def simple(name, body, **box):
    place = 'Width %s, Height %s, Anchor %s,%s,%s,' % (box.get('w', 0.1), box.get('h', 0.02), box.get('at', 'BOTTOMLEFT'), box.get('x', 0), box.get('y', 0))
    return 'Frame "SIMPLEFRAME" "%s" {\n DecorateFileNames,\n %s\n%s}\n' % (name, place, body)
def string(name, x=0, y=0, at='TOPLEFT', text='', just='JUSTIFYLEFT'):
    return ' String "%s" {\n  Anchor %s,%s,%s,\n  Height 0.013,\n  FontJustificationH %s,\n  FontJustificationV JUSTIFYMIDDLE,\n  FontColor 1.0 1.0 1.0 1.0,\n  %s\n%s }\n' % (name, at, x, y, just, FONT, '  Text "%s",\n' % text if text else '')
def picture(name, file, w, h, at='TOPLEFT', x=0, y=0):
    return ' Texture "%s" {\n  File "%s",\n  Width %s, Height %s,\n  AlphaMode "ALPHAKEY",\n  Anchor %s,%s,%s,\n }\n' % (name, file, w, h, at, x, y)
def bar(name, x, y, w=0.1, h=0.012):
    return ' Frame "SIMPLESTATUSBAR" "%s" {\n  DecorateFileNames,\n  Width %s, Height %s,\n  Anchor TOPLEFT,%s,%s,\n  BarTexture "SimpleBar",\n }\n' % (name, w, h, x, y)
def backdrop(name, extra='SetAllPoints,'):
    return ' Frame "BACKDROP" "%s" {\n  DecorateFileNames,\n  %s\n  BackdropTileBackground,\n  BackdropBackground "ToolTipBackground",\n  BackdropCornerFlags "UL|UR|BL|BR|T|L|B|R",\n  BackdropCornerSize 0.008,\n  BackdropBackgroundSize 0.036,\n  BackdropBackgroundInsets 0.0025 0.0025 0.0025 0.0025,\n  BackdropEdgeFile "ToolTipBorder",\n  BackdropBlendAll,\n }\n' % (name, extra)
def text(name, value='', extra='SetAllPoints,', just='JUSTIFYCENTER'):
    return ' Frame "TEXT" "%s" {\n  DecorateFileNames,\n  %s\n  FrameFont "MasterFont", 0.011, "",\n  FontJustificationH %s,\n  FontJustificationV JUSTIFYMIDDLE,\n  FontFlags "FIXEDSIZE",\n  FontColor 1.0 1.0 1.0 1.0,\n%s }\n' % (name, extra, just, '  Text "%s",\n' % value if value else '')
def button(name, value, parent, y, w=0.16, h=0.024, label=None):
    label = label or name + 'Text'
    return (' Frame "GLUETEXTBUTTON" "%s" {\n  Width %s, Height %s,\n  SetPoint TOP, "%s", TOP, 0.0, %s,\n  ControlStyle "AUTOTRACK|HIGHLIGHTONMOUSEOVER",\n  ButtonText "%s",\n  ControlBackdrop "%sBack",\n %s ButtonPushedTextOffset 0.0 0.0,\n %s }\n'
            % (name, w, h, parent, y, label, name, backdrop(name + 'Back'), text(label, value)))
def frame(name, body, extra='', kind='FRAME'):
    return 'Frame "%s" "%s" {\n %s\n%s}\n' % (kind, name, extra, body)

FDF = '''StringList {
 GOLD "Gold", LUMBER "Lumber", FOOD "Food", LEVEL "Level", KEY_ESC "ESC",
}
'''
FDF = 'StringList {\n' + ''.join(' %s "%s",\n' % (k, v) for k, v in dict(
    COLON_DAMAGE='Damage:', COLON_ARMOR='Armor:', COLON_LEVEL='Level', INFOPANEL_LEVEL='Level %d', INFOPANEL_LEVEL_CLASS='Level %d %s', UPKEEP_NONE='No Upkeep', UPKEEP_LOW='Low Upkeep', UPKEEP_HIGH='High Upkeep').items()) + '}\n'
FDF += simple('ConsoleUI', ' SetAllPoints,\n Frame "SIMPLEFRAME" "ConsoleBottomBar" {\n  SetAllPoints,\n }\n'
              + picture('ConsoleTexture01', 'ConsoleTexture01', 0.256, 0.165, 'BOTTOMLEFT') + picture('ConsoleTexture02', 'ConsoleTexture01', 0.256, 0.14, 'BOTTOMLEFT', 0.256) + picture('ConsoleTexture03', 'ConsoleTexture01', 0.288, 0.165, 'BOTTOMRIGHT'), w=0.8, h=0.6)
FDF += simple('ResourceBarFrame', string('ResourceBarGoldText', 0.02, -0.004) + string('ResourceBarLumberText', 0.08, -0.004) + string('ResourceBarSupplyText', 0.14, -0.004) + string('ResourceBarUpkeepText', 0.2, -0.004), w=0.3, h=0.02, at='TOPRIGHT')
def upper(name, x, value):
    return ' Frame "SIMPLEBUTTON" "%s" {\n  DecorateFileNames,\n  Width 0.08, Height 0.02,\n  Anchor TOPLEFT,%s,0.0,\n  NormalTexture "%sNormal",\n  PushedTexture "%sPushed",\n  DisabledTexture "%sDisabled",\n  NormalText "%sText" "%s",\n  UseHighlight "%sHighlight",\n }\n' % (name, x, name, name, name, name, value, name)
FDF += ''.join('Texture "%s%s" {\n File "ButtonFile",\n}\n' % (n, s) for n in ('UpperButtonBarQuestsButton', 'UpperButtonBarMenuButton', 'UpperButtonBarAlliesButton', 'UpperButtonBarChatButton') for s in ('Normal', 'Pushed', 'Disabled', 'Highlight'))
FDF += ''.join('String "%sText" {\n FontColor 1.0 0.8 0.1 1.0,\n %s\n}\n' % (n, FONT) for n in ('UpperButtonBarQuestsButton', 'UpperButtonBarMenuButton', 'UpperButtonBarAlliesButton', 'UpperButtonBarChatButton'))
FDF += simple('UpperButtonBarFrame', upper('UpperButtonBarQuestsButton', 0.0, 'Quests') + upper('UpperButtonBarMenuButton', 0.085, 'Menu') + upper('UpperButtonBarAlliesButton', 0.17, 'Allies') + upper('UpperButtonBarChatButton', 0.255, 'Log'), w=0.35, h=0.02, at='TOPLEFT')
FDF += simple('SimpleInfoPanelUnitDetail', string('SimpleNameValue', 0.0, -0.005) + string('SimpleClassValue', 0.0, -0.02) + string('SimpleBuildingActionLabel', 0.0, -0.034) + bar('SimpleHeroLevelBar', 0.0, -0.02) + bar('SimpleProgressIndicator', 0.0, -0.02) + bar('SimpleBuildTimeIndicator', 0.0, -0.05), w=0.18, h=0.112, at='TOPLEFT')
FDF += simple('SimpleInfoPanelBuildingDetail', string('SimpleBuildingNameValue', 0.0, -0.005) + string('SimpleBuildingDescriptionValue', 0.0, -0.02) + string('SimpleBuildingActionLabel', 0.0, -0.034) + bar('SimpleBuildTimeIndicator', 0.06, -0.05) + picture('SimpleBuildQueueBackdrop', 'SimpleBar', 0.18, 0.08, 'BOTTOMLEFT'), w=0.18, h=0.112, at='TOPLEFT')
FDF += simple('SimpleInfoPanelItemDetail', string('SimpleItemNameValue', 0.0, -0.005) + string('SimpleItemDescriptionValue', 0.0, -0.02), w=0.18, h=0.112, at='TOPLEFT')
FDF += simple('SimpleInfoPanelDestructableDetail', string('SimpleDestructableNameValue', 0.0, -0.005), w=0.18, h=0.112, at='TOPLEFT')
FDF += simple('SimpleInfoPanelCargoDetail', string('SimpleHoldNameValue', 0.0, -0.005) + string('SimpleHoldDescriptionValue', 0.0, -0.02), w=0.18, h=0.112, at='TOPLEFT')
def info(name):
    return simple(name, picture('InfoPanelIconBackdrop', 'SimpleBar', 0.03, 0.03) + string('InfoPanelIconLevel', 0.02, -0.02) + string('InfoPanelIconLabel', 0.034, -0.002, text='Info') + string('InfoPanelIconValue', 0.034, -0.015), w=0.1, h=0.03, at='TOPLEFT')
for name in ('SimpleInfoPanelIconDamage', 'SimpleInfoPanelIconArmor', 'SimpleInfoPanelIconRank', 'SimpleInfoPanelIconFood', 'SimpleInfoPanelIconGold'):
    FDF += info(name)
FDF += simple('SimpleInfoPanelIconHero', picture('InfoPanelIconHeroIcon', 'SimpleBar', 0.03, 0.03) + ''.join(string('InfoPanelIconHero%sLabel' % n, 0.034, -0.02 * i, text=n) + string('InfoPanelIconHero%sValue' % n, 0.07, -0.02 * i) for i, n in enumerate(('Strength', 'Agility', 'Intellect'))), w=0.1, h=0.0625, at='TOPLEFT')

# ---- the windows
def at(parent, x, y, w, h, point='TOPLEFT'):
    return 'Width %s, Height %s,\n  SetPoint %s, "%s", %s, %s, %s,' % (w, h, point, parent, point, float(x), float(y))
def glue(name, where):
    return ' Frame "GLUEBUTTON" "%s" {\n  %s\n  ControlBackdrop "%sBack",\n %s }\n' % (name, where, name, backdrop(name + 'Back'))
def scrollbar(name, where):
    return (' Frame "SCROLLBAR" "%s" {\n  %s\n  SliderLayoutVertical,\n  SliderMinValue 0.0,\n  SliderMaxValue 100.0,\n  SliderInitialValue 100.0,\n  SliderStepSize 1.0,\n  ControlBackdrop "%sBack",\n  ScrollBarIncButtonFrame "%sInc",\n  ScrollBarDecButtonFrame "%sDec",\n  SliderThumbButtonFrame "%sThumb",\n%s%s%s%s }\n'
            % (name, where, name, name, name, name, backdrop(name + 'Back'), glue(name + 'Inc', 'Width 0.012, Height 0.012,'), glue(name + 'Dec', 'Width 0.012, Height 0.012,'), glue(name + 'Thumb', 'Width 0.012, Height 0.012,')))
def area(name, where):
    return ' Frame "TEXTAREA" "%s" {\n  DecorateFileNames,\n  %s\n  FrameFont "MasterFont", 0.011, "",\n  TextAreaLineHeight 0.011,\n  TextAreaLineGap 0.001,\n  TextAreaInset 0.005,\n  TextAreaMaxLines 100.0,\n  TextAreaScrollBar "%sBar",\n%s }\n' % (name, where, name, scrollbar(name + 'Bar', 'Width 0.012,'))
def check(name, where):
    return ' Frame "GLUECHECKBOX" "%s" {\n  %s\n  ControlBackdrop "%sBack",\n  CheckBoxCheckHighlight "%sTick",\n%s%s }\n' % (name, where, name, name, backdrop(name + 'Back'), highlight(name + 'Tick'))
def highlight(name):
    return ' Frame "HIGHLIGHT" "%s" {\n  DecorateFileNames,\n  HighlightType "FILETEXTURE",\n  HighlightAlphaFile "SimpleBar",\n  HighlightAlphaMode "ADD",\n }\n' % name
def popup(name, where):
    return (' Frame "POPUPMENU" "%s" {\n  %s\n  PopupButtonInset 0.01,\n  ControlBackdrop "%sBack",\n  PopupTitleFrame "%sTitle",\n  PopupArrowFrame "%sArrow",\n  PopupMenuFrame "%sMenu",\n%s%s%s Frame "MENU" "%sMenu" {\n  DecorateFileNames,\n  FrameFont "MasterFont", 0.011, "",\n  ControlBackdrop "%sMenuBack",\n  MenuItemHeight 0.014,\n  MenuBorder 0.009,\n  MenuTextHighlightColor 0.99 0.827 0.0705 1.0,\n%s }\n }\n'
            % (name, where, name, name, name, name, backdrop(name + 'Back'), button(name + 'Title', '', name, 0.0)[0:], glue(name + 'Arrow', 'Width 0.011, Height 0.011,'), name, name, backdrop(name + 'MenuBack')))
def window(name, w, h, body):
    return frame(name, body, 'Width %s, Height %s,\n DecorateFileNames,\n DialogBackdrop "%sBack",\n' % (w, h, name), 'DIALOG').replace('{\n', '{\n', 1).replace(body, backdrop(name + 'Back') + body)
def box(name, where, body=''):
    return ' Frame "FRAME" "%s" {\n  %s\n%s }\n' % (name, where, body)
FDF += frame('EscMenuBackdrop', '', 'Width 0.3, Height 0.4,\n DecorateFileNames,\n BackdropTileBackground,\n BackdropBackground "ToolTipBackground",\n BackdropCornerFlags "UL|UR|BL|BR|T|L|B|R",\n BackdropCornerSize 0.008,\n BackdropBackgroundSize 0.036,\n BackdropBackgroundInsets 0.0025 0.0025 0.0025 0.0025,\n BackdropEdgeFile "ToolTipBorder",\n BackdropBlendAll,', 'BACKDROP')
def panel(name, buttons):
    return ' Frame "FRAME" "%s" {\n  Width 0.26, Height 0.36,\n  SetPoint TOP, "EscMenuMainPanel", TOP, 0.0, -0.03,\n%s }\n' % (name, ''.join(button(n, t, name, -0.03 * i) for i, (n, t) in enumerate(buttons)))
FDF += frame('EscMenuMainPanel', panel('MainPanel', [('PauseButton', 'Pause'), ('SaveGameButton', 'Save'), ('LoadGameButton', 'Load'), ('OptionsButton', 'Options'), ('HelpButton', 'Help'), ('TipsButton', 'Tips'), ('EndGameButton', 'End Game'), ('ReturnButton', 'Return')])
             + panel('EndGamePanel', [('EndGameTitleButton', 'End'), ('PreviousButton', 'Previous'), ('QuitButton', 'Quit'), ('RestartButton', 'Restart'), ('ExitButton', 'Exit')]) + panel('ConfirmQuitPanel', [('ConfirmQuitCancelButton', 'Cancel'), ('ConfirmQuitQuitButton', 'Quit')])
             + panel('HelpPanel', [('HelpOKButton', 'OK')]).replace(' }\n', area('HelpTextArea', at('HelpPanel', 0.02, -0.1, 0.2, 0.2)) + ' }\n', 0) + panel('TipsPanel', [('TipsOKButton', 'OK'), ('TipsBackButton', 'Back'), ('TipsNextButton', 'Next')])
             + ' Frame "FRAME" "TextAreas" {\n  SetAllPoints,\n' + area('HelpTextArea', at('EscMenuMainPanel', 0.02, -0.1, 0.2, 0.2)) + area('TipsTextArea', at('EscMenuMainPanel', 0.02, -0.1, 0.2, 0.2)) + ' }\n', 'Width 0.3, Height 0.4,')
FDF += frame('CinematicPanel', backdrop('CinematicTopBorder', 'Height 0.02,\n  SetPoint TOPLEFT, "CinematicPanel", TOPLEFT, 0, 0,\n  SetPoint TOPRIGHT, "CinematicPanel", TOPRIGHT, 0, 0,') + backdrop('CinematicBottomBorder', 'Height 0.13,\n  SetPoint BOTTOMLEFT, "CinematicPanel", BOTTOMLEFT, 0, 0,\n  SetPoint BOTTOMRIGHT, "CinematicPanel", BOTTOMRIGHT, 0, 0,')
             + ' Frame "FRAME" "CinematicScenePanel" {\n  SetAllPoints,\n Frame "SPRITE" "CinematicPortrait" {\n  Width 0.1, Height 0.1,\n  SetPoint BOTTOMLEFT, "CinematicPanel", BOTTOMLEFT, 0.05, 0.01,\n }\n' + backdrop('CinematicPortraitCover', 'Width 0.1, Height 0.1,\n  SetPoint BOTTOMLEFT, "CinematicPanel", BOTTOMLEFT, 0.05, 0.01,')
             + text('CinematicSpeakerText', '', 'Width 0.4, Height 0.02,\n  SetPoint BOTTOMLEFT, "CinematicPanel", BOTTOMLEFT, 0.2, 0.09,') + text('CinematicDialogueText', '', 'Width 0.4, Height 0.06,\n  SetPoint BOTTOMLEFT, "CinematicPanel", BOTTOMLEFT, 0.2, 0.02,') + ' }\n', 'SetAllPoints,')
FDF += frame('Leaderboard', backdrop('LeaderboardBackdrop') + text('LeaderboardTitle', '', 'Width 0.1, Height 0.02,\n  SetPoint TOP, "Leaderboard", TOP, 0.0, 0.0,') + ' Frame "FRAME" "LeaderboardListContainer" {\n  SetAllPoints,\n }\n', 'Width 0.1, Height 0.1,')
FDF += frame('TimerDialog', backdrop('TimerDialogBackdrop') + text('TimerDialogValue') + text('TimerDialogTitle'), 'Width 0.1, Height 0.03,')
FDF += frame('Multiboard', backdrop('MultiboardTitleBackdrop') + text('MultiboardTitle') + backdrop('MultiboardBackdrop') + ' Frame "FRAME" "MultiboardListContainer" {\n  SetAllPoints,\n }\n', 'Width 0.1, Height 0.03,')
FDF += frame('ScriptDialog', backdrop('ScriptDialogBackdrop') + text('ScriptDialogText'), 'Width 0.3, Height 0.3,', 'DIALOG')
FDF += button('ScriptDialogButton', '', 'ScriptDialog', 0)[1:]
FDF += frame('DialogWar3', backdrop('DialogBackdrop') + text('DialogText') + backdrop('DialogIcon', 'Width 0.03, Height 0.03,\n  SetPoint TOPLEFT, "DialogWar3", TOPLEFT, 0.0, 0.0,')
             + ''.join(backdrop('DialogButton%sBackdrop' % n, 'Width 0.1, Height 0.03,\n  SetPoint BOTTOM, "DialogWar3", BOTTOM, 0.0, 0.0,') + button('DialogButton' + n, n, 'DialogWar3', -0.1) for n in ('OK', 'No', 'Yes')), 'Width 0.3, Height 0.2,', 'DIALOG')

FDF += window('QuestDialog', 0.48, 0.44, text('QuestTitleValue', '', at('QuestDialog', 0.02, -0.01, 0.4, 0.02)) + text('QuestSubtitleValue', '', at('QuestDialog', 0.02, -0.03, 0.4, 0.02)) + box('QuestMainContainer', at('QuestDialog', 0.02, -0.05, 0.2, 0.15)) + box('QuestOptionalContainer', at('QuestDialog', 0.25, -0.05, 0.2, 0.15))
              + scrollbar('QuestMainListScrollBar', at('QuestDialog', 0.22, -0.05, 0.012, 0.15)) + scrollbar('QuestOptionalListScrollBar', at('QuestDialog', 0.45, -0.05, 0.012, 0.15)) + text('QuestDetailsTitle', '', at('QuestDialog', 0.02, -0.21, 0.4, 0.02))
              + box('QuestItemListContainer', at('QuestDialog', 0.02, -0.23, 0.4, 0.05)) + backdrop('QuestDisplayBackdrop', at('QuestDialog', 0.02, -0.29, 0.44, 0.11)) + area('QuestDisplay', at('QuestDialog', 0.02, -0.29, 0.44, 0.11)) + button('QuestAcceptButton', 'OK', 'QuestDialog', -0.41))
FDF += scrollbar('QuestItemListScrollBar', 'Width 0.012, Height 0.05,')[1:]
FDF += frame('QuestItemListItem', text('QuestItemListItemTitle', '', 'Height 0.012,'), 'Height 0.012,')
FDF += frame('QuestListItem', backdrop('QuestListItemIconContainer', 'Width 0.02, Height 0.02,\n  SetPoint LEFT, "QuestListItem", LEFT, 0.0, 0.0,') + glue('QuestListItemButton', 'SetAllPoints,') + text('QuestListItemComplete') + text('QuestListItemTitle'), 'Width 0.2, Height 0.03,')
for name in ('QuestButtonBackdropTemplate', 'QuestButtonPushedBackdropTemplate', 'QuestButtonDisabledPushedBackdropTemplate'):
    FDF += backdrop(name)[1:]
FDF += highlight('QuestButtonMouseOverHighlightTemplate')[1:]
FDF += window('AllianceDialog', 0.48, 0.4, text('AllianceTitle', 'Allies', at('AllianceDialog', 0.02, -0.01, 0.4, 0.02)) + check('AlliedVictoryCheckBox', at('AllianceDialog', 0.02, -0.34, 0.02, 0.02)) + scrollbar('AllianceDialogScrollBar', at('AllianceDialog', 0.45, -0.05, 0.012, 0.28))
              + button('AllianceAcceptButton', 'OK', 'AllianceDialog', -0.36) + button('AllianceCancelButton', 'Cancel', 'AllianceDialog', -0.33))
FDF += frame('AllianceSlot', backdrop('ColorBackdrop', at('AllianceSlot', 0, 0, 0.02, 0.02)) + text('PlayerNameLabel', '', at('AllianceSlot', 0.03, 0, 0.1, 0.02)) + check('AllyCheckBox', at('AllianceSlot', 0.14, 0, 0.02, 0.02)) + check('VisionCheckBox', at('AllianceSlot', 0.18, 0, 0.02, 0.02)) + check('UnitsCheckBox', at('AllianceSlot', 0.22, 0, 0.02, 0.02))
             + backdrop('GoldBackdrop', at('AllianceSlot', 0.26, 0, 0.05, 0.02)) + text('GoldText', '0', at('AllianceSlot', 0.26, 0, 0.05, 0.02)) + backdrop('LumberBackdrop', at('AllianceSlot', 0.32, 0, 0.05, 0.02)) + text('LumberText', '0', at('AllianceSlot', 0.32, 0, 0.05, 0.02)), 'Width 0.42, Height 0.022,')
FDF += window('ChatDialog', 0.48, 0.4, ''.join(check('Chat%sRadioButton' % n, at('ChatDialog', 0.02, -0.03 - 0.03 * i, 0.02, 0.02)) for i, n in enumerate(('Player', 'Allies', 'Observers', 'Everyone'))) + popup('ChatPlayerMenu', at('ChatDialog', 0.2, -0.03, 0.15, 0.022)) + area('ChatHistoryDisplay', at('ChatDialog', 0.02, -0.16, 0.44, 0.18)) + button('ChatAcceptButton', 'OK', 'ChatDialog', -0.36))
FDF += window('LogDialog', 0.48, 0.4, area('LogArea', at('LogDialog', 0.02, -0.03, 0.44, 0.3)) + button('LogOkButton', 'OK', 'LogDialog', -0.36))
def editbox(name, where):
    return ' Frame "EDITBOX" "%s" {\n  %s\n  EditBorderSize 0.009,\n  ControlBackdrop "%sBack",\n  EditTextFrame "%sText",\n%s%s }\n' % (name, where, name, name, backdrop(name + 'Back'), text(name + 'Text'))
FDF += frame('EscMenuSaveGamePanel', box('EscMenuSaveLoadContainer', 'SetAllPoints,', editbox('SaveGameFileEditBox', at('EscMenuSaveGamePanel', 0.02, -0.03, 0.22, 0.03)) + box('FileListFrame', at('EscMenuSaveGamePanel', 0.02, -0.07, 0.22, 0.2)))
             + box('SaveAndLoad', 'SetAllPoints,') + box('LoadOnly', 'SetAllPoints,', text('LoadGameTitleText', 'Load', at('EscMenuSaveGamePanel', 0.02, 0, 0.2, 0.02)) + button('LoadGameLoadButton', 'Load', 'EscMenuSaveGamePanel', -0.28) + button('LoadGameCancelButton', 'Cancel', 'EscMenuSaveGamePanel', -0.31))
             + box('SaveOnly', 'SetAllPoints,', button('SaveGameSaveButton', 'Save', 'EscMenuSaveGamePanel', -0.28) + button('SaveGameDeleteButton', 'Delete', 'EscMenuSaveGamePanel', -0.31) + button('SaveGameCancelButton', 'Cancel', 'EscMenuSaveGamePanel', -0.34))
             + box('EscMenuOverwriteContainer', 'SetAllPoints,', text('OverwriteMessageText')) + box('OverwriteOnly', 'SetAllPoints,', button('OverwriteOverwriteButton', 'Overwrite', 'EscMenuSaveGamePanel', -0.28) + button('OverwriteCancelButton', 'Cancel', 'EscMenuSaveGamePanel', -0.31))
             + box('EscMenuDeleteContainer', 'SetAllPoints,', text('DeleteMessageText')) + box('DeleteOnly', 'SetAllPoints,', button('DeleteDeleteButton', 'Delete', 'EscMenuSaveGamePanel', -0.28) + button('DeleteCancelButton', 'Cancel', 'EscMenuSaveGamePanel', -0.31)), 'Width 0.26, Height 0.36,')
FDF += text('EscMenuSaveDialogTextTemplate', '', 'Width 0.2, Height 0.02,')[1:]

# ---- the menu's own screens, as bare as the engine lets them be
def sprite(name, where):
    return ' Frame "SPRITE" "%s" {\n  %s\n }\n' % (name, where)
def column(parent, names, kind=None):
    return ''.join((kind or (lambda n, p, y: button(n, n, p, y)))(n, parent, -0.03 * (i + 1)) for i, n in enumerate(names))
def gluebutton(n, p, y):
    return glue(n, at(p, 0.6, y, 0.03, 0.02))
FDF += frame('MainMenuFrame', sprite('WarCraftIIILogo', at('MainMenuFrame', 0.1, 0, 0.1, 0.1)) + box('RealmSelect', at('MainMenuFrame', 0.5, 0, 0.1, 0.1)) + box('RatingsLogo', at('MainMenuFrame', 0.5, 0, 0.1, 0.1))
             + column('MainMenuFrame', ['SinglePlayerButton', 'BattleNetButton', 'LocalAreaNetworkButton', 'OptionsButton', 'CreditsButton', 'ExitButton']) + column('MainMenuFrame', ['RealmButton', 'EditionButton'], gluebutton), 'Width 0.8, Height 0.6,')
FDF += frame('SinglePlayerMenu', column('SinglePlayerMenu', ['CampaignButton', 'LoadSavedButton', 'ViewReplayButton', 'CustomCampaignButton', 'SkirmishButton', 'CancelButton']) + column('SinglePlayerMenu', ['ProfileButton'], gluebutton) + text('ProfileNameText', '', at('SinglePlayerMenu', 0.1, -0.3, 0.2, 0.02))
             + box('ProfilePanel', 'SetAllPoints,', editbox('NewProfileEditBox', at('SinglePlayerMenu', 0.1, -0.1, 0.2, 0.03)) + text('ProfileListText', '', at('SinglePlayerMenu', 0.1, -0.15, 0.2, 0.02)) + box('ProfileListContainer', at('SinglePlayerMenu', 0.1, -0.18, 0.2, 0.2))
                   + column('SinglePlayerMenu', ['AddProfileButton', 'DeleteProfileButton', 'SelectProfileButton'])), 'Width 0.8, Height 0.6,')
FDF += frame('Skirmish', column('Skirmish', ['MapInfoButton', 'AdvancedOptionsButton', 'PlayGameButton', 'CancelButton']) + box('MapInfoPanel', 'SetAllPoints,', box('MapInfoPaneContainer', at('Skirmish', 0.5, -0.1, 0.25, 0.4))) + box('AdvancedOptionsPanel', 'SetAllPoints,', box('AdvancedOptionsPaneContainer', at('Skirmish', 0.5, -0.1, 0.25, 0.4)))
             + box('TeamSetupContainer', at('Skirmish', 0.1, -0.1, 0.35, 0.3)) + box('MapListContainer', at('Skirmish', 0.1, -0.4, 0.35, 0.15)) + text('ProfileListText', '', at('Skirmish', 0.1, -0.05, 0.2, 0.02)), 'Width 0.8, Height 0.6,')
FDF += frame('CampaignMenu', sprite('SlidingDoors', at('CampaignMenu', 0, 0, 0.1, 0.1)) + sprite('WarCraftIIILogo', at('CampaignMenu', 0.1, 0, 0.1, 0.1)) + column('CampaignMenu', ['BackButton']) + box('MissionSelectFrame', 'SetAllPoints,', text('MissionName', '', at('CampaignMenu', 0.1, -0.05, 0.2, 0.02)) + text('MissionNameHeader', '', at('CampaignMenu', 0.1, -0.03, 0.2, 0.02)))
             + box('CampaignSelectFrame', 'SetAllPoints,') + popup('DifficultySelect', at('CampaignMenu', 0.5, -0.03, 0.15, 0.022)), 'Width 0.8, Height 0.6,')
FDF += frame('Loading', sprite('LoadingBackground', 'SetAllPoints,') + sprite('LoadingBar', at('Loading', 0.2, -0.5, 0.4, 0.04)) + text('LoadingBarText', '', at('Loading', 0.2, -0.5, 0.4, 0.04))
             + box('LoadingCustomPanel', 'SetAllPoints,', text('LoadingTitleText', '', at('Loading', 0.1, -0.1, 0.6, 0.03)) + text('LoadingSubtitleText', '', at('Loading', 0.1, -0.14, 0.6, 0.03)) + text('LoadingText', '', at('Loading', 0.1, -0.18, 0.6, 0.2)))
             + box('LoadingMeleePanel', 'SetAllPoints,', backdrop('MinimapImage', at('Loading', 0.1, -0.1, 0.1, 0.1)) + text('LoadingMeleeMapName', '', at('Loading', 0.3, -0.1, 0.3, 0.03)) + text('LoadingMeleeGameTypeValue', '', at('Loading', 0.3, -0.14, 0.3, 0.03)) + box('LoadingMeleePlayerContainer', at('Loading', 0.1, -0.25, 0.6, 0.2))), 'Width 0.8, Height 0.6,')
FDF += frame('LoadingPlayerSlot', text('LoadingPlayerSlotName', '', at('LoadingPlayerSlot', 0, 0, 0.15, 0.02)) + text('LoadingPlayerSlotRace', '', at('LoadingPlayerSlot', 0.16, 0, 0.1, 0.02)) + text('LoadingPlayerSlotLevel', '', at('LoadingPlayerSlot', 0.27, 0, 0.1, 0.02)), 'Width 0.4, Height 0.02,')
FDF += frame('AdvancedOptionsPane', ''.join(check(n, at('AdvancedOptionsPane', 0.02, -0.03 * i, 0.02, 0.02)) for i, n in enumerate(('LockTeamsCheckBox', 'TeamsTogetherCheckBox', 'AdvSharedControlCheckBox', 'RandomRacesCheckBox', 'RandomHeroCheckBox'))) + text('ObserversLabel', '', at('AdvancedOptionsPane', 0.02, -0.2, 0.1, 0.02)) + ''.join(popup(n, at('AdvancedOptionsPane', 0.02, -0.23 - 0.03 * i, 0.15, 0.022)) for i, n in enumerate(('ObserversMenu', 'MapVisibilityMenu'))), 'Width 0.25, Height 0.4,')
FDF += frame('MapInfoPane', backdrop('MaxPlayersIcon', at('MapInfoPane', 0, 0, 0.02, 0.02)) + backdrop('MinimapImage', at('MapInfoPane', 0.02, -0.03, 0.1, 0.1)) + backdrop('AuthIcon', at('MapInfoPane', 0.2, 0, 0.02, 0.02)) + ''.join(text(n, '', at('MapInfoPane', 0.02, -0.14 - 0.02 * i, 0.2, 0.02)) for i, n in enumerate(('MaxPlayersValue', 'SuggestedPlayersValue', 'MapSizeValue', 'MapDescValue', 'MapNameValue', 'MapTilesetValue', 'SuggestedPlayersLabel', 'MapSizeLabel', 'MapTilesetLabel', 'MapDescLabel'))), 'Width 0.25, Height 0.4,')
FDF += frame('PlayerSlot', ''.join(popup(n, at('PlayerSlot', 0.09 * i, 0, 0.08, 0.02)) for i, n in enumerate(('NameMenu', 'RaceMenu', 'HandicapMenu'))) + glue('TeamButton', at('PlayerSlot', 0.28, 0, 0.03, 0.02)) + glue('ColorButton', at('PlayerSlot', 0.32, 0, 0.03, 0.02)) + text('DownloadValue', '', at('PlayerSlot', 0.36, 0, 0.02, 0.02)), 'Width 0.38, Height 0.022,', 'SIMPLEFRAME')
FDF += backdrop('ColorButtonValue', 'Width 0.015, Height 0.015,')[1:] + text('TeamButtonTitle', '', 'Width 0.02, Height 0.02,')[1:] + backdrop('TeamButtonArrow', 'Width 0.01, Height 0.01,')[1:] + backdrop('ColorButtonArrow', 'Width 0.01, Height 0.01,')[1:]
FDF += 'Frame "MENU" "StandardPopupMenuMenuTemplate" {\n DecorateFileNames,\n FrameFont "MasterFont", 0.011, "",\n ControlBackdrop "StandardMenuBack",\n MenuItemHeight 0.014,\n MenuBorder 0.009,\n MenuTextHighlightColor 0.99 0.827 0.0705 1.0,\n%s}\n' % backdrop('StandardMenuBack')
FDF += frame('BattleNetConnectDialog', text('ConnectInfoText') + column('BattleNetConnectDialog', ['ConnectButton']), 'Width 0.3, Height 0.2,')
KINDS = {'StringFrame': lambda n, w: text(n, '', w), 'EditBoxFrame': editbox, 'GlueButtonFrame': lambda n, w: button(n, n, PARENT[0], -0.1), 'GlueTextButtonFrame': lambda n, w: button(n, n, PARENT[0], -0.1), 'SpriteFrame': sprite, 'BackdropFrame': lambda n, w: backdrop(n, w),
         'SimpleFrame': box, 'TextAreaFrame': area, 'ScrollBarFrame': scrollbar, 'CheckBoxFrame': check, '': lambda n, w: area(n, w) if n.endswith('TextArea') else box(n, w)}
PARENT = ['']
for title, parts in [('BattleNetMainFrame', [('BattleNetMainBackground', 'SpriteFrame'), ('ChangePasswordPanel', ''), ('ChangeEmailPanel', ''), ('PasswordRecoveryPanel', ''), ('EmailBindPanel', ''), ('TOSPanel', ''), ('TOSTextArea', ''), ('NewAccountPanel', ''), ('NAAccountName', 'EditBoxFrame'), ('NAPassword', 'EditBoxFrame'), ('NARepeatPassword', 'EditBoxFrame'), ('CancelBackdrop', ''), ('CancelButton', 'GlueButtonFrame'), ('OKBackdrop', ''), ('OKButton', 'GlueButtonFrame'), ('LoginPanel', ''), ('AccountName', 'EditBoxFrame'), ('Password', 'EditBoxFrame'), ('PasswordRecoveryButton', 'GlueButtonFrame'), ('SelectedRealmValue', 'StringFrame'), ('ChangeEmailButton', 'GlueButtonFrame'), ('ChangePasswordButton', 'GlueButtonFrame'), ('NewAccountButton', 'GlueButtonFrame'), ('TOSButton', 'GlueButtonFrame'), ('LogonButton', 'GlueButtonFrame')]), ('BattleNetChatPanel', [('AdFrame', 'BackdropFrame'), ('LogoFrame', 'BackdropFrame'), ('StandardGameButton', 'GlueButtonFrame'), ('QuickStandardGameButton', 'GlueButtonFrame'), ('StandardTeamGameButton', 'GlueButtonFrame'), ('CustomGameButton', 'GlueButtonFrame'), ('TournamentButton', 'GlueButtonFrame'), ('LadderButton', 'GlueButtonFrame'), ('ProfileButton', 'GlueButtonFrame'), ('ChatPanel', ''), ('ChatChannelNameLabel', 'StringFrame'), ('ChatChannelButton', 'GlueTextButtonFrame'), ('ChatTextArea', 'TextAreaFrame'), ('BattleNetChatEditBox', 'EditBoxFrame'), ('ChatQuitBattleNetButtonContainer', 'SimpleFrame'), ('ChannelPanel', ''), ('BackButton', 'GlueButtonFrame'), ('ChannelNameField', 'EditBoxFrame'), ('JoinChannelButton', 'GlueButtonFrame'), ('WelcomePanel', ''), ('WelcomeNewItemCount', 'StringFrame'), ('NewsBoxContainer', 'SimpleFrame'), ('WelcomeMOTDText', 'StringFrame'), ('UpcomingTournamentPanel', ''), ('EnterChatButton', 'GlueButtonFrame'), ('WelcomeQuitBattleNetButtonContainer', 'SimpleFrame'), ('QuitBattleNetButton', 'GlueButtonFrame'), ('NewAccountPanelNCS', '')]), ('BattleNetCustomJoinPanel', [('CancelButton', 'GlueButtonFrame'), ('CreateGameButton', 'GlueButtonFrame'), ('LoadGameButton', 'GlueButtonFrame'), ('JoinGameListContainer', 'SimpleFrame'), ('JoinGameListLabel', 'StringFrame'), ('JoinGameNameEditBox', 'EditBoxFrame'), ('JoinGameButton', 'GlueButtonFrame')]), ('BattleNetCustomCreatePanel', [('CreateGameNameEditBox', 'EditBoxFrame'), ('CancelButton', 'GlueButtonFrame'), ('CreateGameButton', 'GlueButtonFrame'), ('MapListLabel', 'StringFrame'), ('CreateGameSpeedValue', 'StringFrame'), ('CreateGameSpeedSlider', 'ScrollBarFrame'), ('PublicGameRadio', 'CheckBoxFrame'), ('PrivateGameRadio', 'CheckBoxFrame'), ('MapInfoPaneContainer', 'SimpleFrame')]), ('GameChatroom', [('TeamSetupContainer', 'SimpleFrame'), ('MapInfoPaneContainer', 'SimpleFrame'), ('GameNameValue', 'StringFrame'), ('StartGameButton', 'GlueButtonFrame'), ('CancelButton', 'GlueButtonFrame'), ('ChatTextArea', 'TextAreaFrame'), ('ChatEditBox', 'EditBoxFrame')])]:
    PARENT[0] = title
    FDF += frame(title, ''.join(KINDS[kind](name, at(title, 0.1, -0.1, 0.2, 0.03)) for name, kind in parts), 'Width 0.8, Height 0.6,')
put('UI\\FrameDef\\Test.fdf', FDF)
put('UI\\FrameDef\\FrameDef.toc', 'UI\\FrameDef\\Test.fdf\n')
SKIN = dict(MasterFont='Fonts\\Test.ttf', InfoPanelTextFont='Fonts\\Test.ttf', MessageFont='Fonts\\Test.ttf', TextTagFont='Fonts\\Test.ttf', EscMenuTextFont='Fonts\\Test.ttf', ChatFont='Fonts\\Test.ttf', NameTagFont='Fonts\\Test.ttf', TeamColorTextFont='Fonts\\Test.ttf',
            ConsoleTexture01='UI\\Test\\Console.blp', ConsoleTexture02='UI\\Test\\Console.blp', ConsoleTexture03='UI\\Test\\Console.blp', ConsoleInventoryCoverTexture='UI\\Test\\Console.blp', ToolTipBackground='UI\\Test\\ToolTipBack.blp', ToolTipBorder='UI\\Test\\Border.blp',
            ButtonFile='UI\\Test\\Button.blp', SimpleBar='UI\\Test\\Bar.blp', TimeOfDayIndicator='UI\\Test\\Clock.mdx', Cursor='UI\\Feedback\\Cursor\\HumanCursor.mdx', CommandButtonAutocast='UI\\Feedback\\Autocast\\UI-ModalButtonOn.mdx',
            CommandButtonCooldown='UI\\Feedback\\Cooldown\\UI-Cooldown-Indicator.mdx', MinimapPing='UI\\Test\\Ping.mdx', RallyIndicatorDst='UI\\Feedback\\RallyPoint\\RallyPoint.mdx', WaypointIndicator='UI\\Feedback\\WaypointFlags\\WaypointFlag.mdx')
SKIN.update(CommandButtonDisabledArtPath='ReplaceableTextures\\CommandButtonsDisabled\\', ConsoleInventoryNoCapacity='UI\\Test\\Dark.blp', ConstructingBuilding='None', IdlePeon='ReplaceableTextures\\CommandButtons\\BTNPeasant.blp', ResearchComplete='None',
            MinimapIndicator='UI\\Test\\Ping.mdx', PlacementCursor='UI\\Test\\Ping.mdx', UndiscoveredQuestIcon='UI\\Test\\Dark.blp', LoadingProgressBar='UI\\Test\\Ping.mdx')
SKIN.update({name: 'UI\\Test\\Ping.mdx' for name in ('GlueSpriteLayerBackground', 'GlueSpriteLayerCenter', 'GlueSpriteLayerTopLeft', 'GlueSpriteLayerTopRight', 'MainMenuLogo')})
SKIN.update(GlueMusic='', GlueScreenLoop='None')
for name in ('Gold', 'Lumber', 'Stones', 'Mana', 'Supply'):
    SKIN['ToolTip%sIcon' % name] = 'UI\\Test\\Bar.blp'
for name in ('MiniMapSignalButtonEnabled', 'MiniMapSignalButtonPushed', 'MiniMapSignalButtonDisabled', 'SimpleHpBarConsole', 'SimpleManaBarConsole', 'SimpleXpBarConsole', 'SimpleBuildTimeIndicator', 'SimpleXpBarBorder', 'SimpleBuildTimeIndicatorBorder', 'HeroStatusBarHealth', 'HeroStatusBarMana'):
    SKIN[name] = 'UI\\Test\\Bar.blp'
for kind in ('Magic', 'Normal', 'Pierce', 'Siege', 'Chaos', 'Hero', 'Spells', 'Unknown', 'Small', 'Medium', 'Large', 'Fort', 'Divine', 'None', 'Unarmored'):
    for field in ('InfoPanelIconDamage', 'InfoPanelIconArmor'):
        for end in ('', 'Neutral', '2', 'Upgrade'):
            SKIN[field + kind + end] = 'UI\\Test\\Bar.blp'
for name in ('MiniMapTerrainButton', 'MiniMapAllyButton', 'MiniMapCreepButton', 'MiniMapFormationOnButton', 'MiniMapFormationOffButton', 'MiniMapSignalButton', 'MiniMapFormationButton'):
    for state in ('', 'Inactive', 'Active', 'Off', 'On', 'Medium', 'MediumActive', 'All'):
        for end in ('Enabled', 'Pushed', 'Disabled', 'EnabledPushed'):
            SKIN[name + state + end] = 'UI\\Test\\Button.blp'
for name in ('CommandButtonNumberOverlay', 'SimpleBarBorder', 'SimpleProgressBarConsole', 'SimpleProgressBarBorder', 'SelectedSubgroupHighlight', 'CargoBackdrop', 'CommandButtonActiveHighlight', 'ConsoleInventoryCoverTexture'):
    SKIN[name] = 'UI\\Test\\Clear.blp'
put('UI\\war3skins.txt', ini({'Main': {'Skins': 'Human,Orc,NightElf,Undead'}, 'Default': SKIN, 'Human': {}, 'Orc': {}, 'NightElf': {}, 'Undead': {}}))
put('Fonts\\Test.ttf', b'no font')
