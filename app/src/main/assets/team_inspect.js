
window.__hlfTeamInspectQuery = function(){
  try {
    if (typeof cc === 'undefined' || !cc.director || !cc.director.getScene) {
      return JSON.stringify({ok:false, code:'no_engine'});
    }
    var scene = cc.director.getScene();
    if (!scene) return JSON.stringify({ok:false, code:'no_scene'});
    function classOf(c) { try { return cc.js.getClassName(c) || ''; } catch(e) { return ''; } }
    function findLayer(node, activeOnly) {
      if (!node) return null;
      if (activeOnly && node.activeInHierarchy === false) return null;
      var comps = node._components || [];
      for (var i=0;i<comps.length;i++) {
        if (classOf(comps[i]) === 'DeckTopCharacterListLayer') return comps[i];
      }
      var children = node.children || [];
      for (var j=0;j<children.length;j++) {
        var r = findLayer(children[j], activeOnly);
        if (r) return r;
      }
      return null;
    }
    var list = findLayer(scene, true) || findLayer(scene, false);
    var win = list ? (list._window || null) : null;
    var deckId = null;
    try { deckId = (win && win._deckId != null) ? win._deckId : null; } catch(e) {}
    var deckName = '';
    try {
      if (win) {
        var cand = win._deckName || win.deckName || win._title || '';
        if (typeof cand === 'string') deckName = String(cand).trim();
      }
    } catch(e) {}
    if (!deckName && win && win.node) {
      try {
        var labels = win.node.getComponentsInChildren(cc.Label) || [];
        for (var li=0; li<labels.length; li++) {
          var s = String(labels[li].string || '').replace(/\s+/g, ' ').trim();
          if (/^(部队|隊伍|队伍|デッキ|编队|編成)\s*\d+/.test(s)) { deckName = s; break; }
        }
        if (!deckName) {
          for (var lj=0; lj<labels.length; lj++) {
            var s2 = String(labels[lj].string || '').replace(/\s+/g, ' ').trim();
            if (/^(部队|隊伍|队伍|デッキ)\s*\S+/.test(s2)) { deckName = s2; break; }
          }
        }
      } catch(e) {}
    }

    // 8 项属性定义：直接接口 + 只读兜底所需方法/效果状态 ID
    var STAT_DEFS = [
      {key:'hp',   baseFn:'getHp',        equipFn:'getHpWithEquip',        ringFn:'getHpWithEquipAndRingAbility',        passiveFn:'getHpWithPassive',        eqValFn:'getHp',        up:10000, down:20000},
      {key:'atk',  baseFn:'getAtkPhysics', equipFn:'getAtkPhysicsWithEquip', ringFn:'getAtkPhysicsWithEquipAndRingAbility', passiveFn:'getAtkPhysicsWithPassive', eqValFn:'getAtkPhysics', up:10001, down:20001},
      {key:'matk', baseFn:'getAtkMagic',  equipFn:'getAtkMagicWithEquip',  ringFn:'getAtkMagicWithEquipAndRingAbility',  passiveFn:'getAtkMagicWithPassive',  eqValFn:'getAtkMagic',  up:10002, down:20002},
      {key:'def',  baseFn:'getDefPhysics',equipFn:'getDefPhysicsWithEquip',ringFn:'getDefPhysicsWithEquipAndRingAbility',passiveFn:'getDefPhysicsWithPassive',eqValFn:'getDefPhysics',up:10003, down:20003},
      {key:'mdef', baseFn:'getDefMagic',  equipFn:'getDefMagicWithEquip',  ringFn:'getDefMagicWithEquipAndRingAbility',  passiveFn:'getDefMagicWithPassive',  eqValFn:'getDefMagic',  up:10004, down:20004},
      {key:'spd',  baseFn:'getSpd',       equipFn:'getSpdWithEquip',       ringFn:null,                                  passiveFn:'getSpdWithPassive',       eqValFn:'getSpd',       up:10005, down:20005},
      {key:'mind', baseFn:'getMind',      equipFn:'getMindWithEquip',      ringFn:'getMindWithEquipAndRingAbility',      passiveFn:'getMindWithPassive',      eqValFn:'getMind',      up:10006, down:20006},
      {key:'crt',  baseFn:'getCritical',  equipFn:'getCriticalWithEquip',  ringFn:'getCriticalWithEquipAndRingAbility',  passiveFn:'getCriticalWithPassive',  eqValFn:'getCritical',  up:10007, down:20007}
    ];
    var WEAPON_STATE = {1:10031,2:10032,3:10033,4:10034,5:10035,6:10036,7:10037,8:10038,9:10039};
    // 日服支持 3 把普通武器 + 1 把爱用武器；爱用武器/觉醒武器的 equipmentType
    // 可能不是 1~9，此时按 weaponType 归入对应武器状态，避免兜底统计漏掉第 4 把。
    function weaponStateId(eq) {
      var et = null;
      try { et = eq.mainMaster.getEquipmentType(); } catch(e) {}
      var stid = WEAPON_STATE[et];
      if (stid) return stid;
      var wt = null;
      try { wt = eq.mainMaster.getWeaponType(); } catch(e) {}
      return WEAPON_STATE[wt] || 0;
    }

    function getMod(name) {
      var wins = [window];
      try {
        var frames = document.querySelectorAll('iframe');
        for (var fi=0; fi<frames.length; fi++) {
          try { if (frames[fi].contentWindow) wins.push(frames[fi].contentWindow); } catch(e) {}
        }
      } catch(e) {}
      for (var wi=0; wi<wins.length; wi++) {
        var w = wins[wi];
        try { if (typeof w.__require === 'function') { var a = w.__require(name); if (a) return a; } } catch(e) {}
        try { if (w.require && typeof w.require === 'function') { var b = w.require(name); if (b) return b; } } catch(e) {}
        try { if (w.cc && typeof w.cc._require === 'function') { var c = w.cc._require(name); if (c) return c; } } catch(e) {}
        try { if (w.cc && typeof w.cc.require === 'function') { var d = w.cc.require(name); if (d) return d; } } catch(e) {}
        try { if (w.cc && w.cc.js && typeof w.cc.js.getClassByName === 'function') { var e = w.cc.js.getClassByName(name); if (e) return e; } } catch(e) {}
        try { if (w[name]) return w[name]; } catch(e) {}
      }
      return null;
    }
    var iconResolverReady = false;
    var iconResolve = null;
    var iconHostBase = '';
    var iconManifest = null;
    var iconLoaderRef = null;
    // 与 game_wiki.js 保持一致：优先用 AssetLoader 的 manifest 把资源相对路径
    // 转成实际的 MD5/远端地址；只拼 host + 原始路径在热更资源上会 404。
    function initIconResolver() {
      if (iconResolverReady) return;
      try {
        var S = getMod('Singleton');
        var SC = getMod('SingletonConst');
        var loader = (S && SC) ? S[SC.ASSET_LOADER] : null;
        if (!loader) {
          var AL = getMod('AssetLoader');
          loader = (AL && (AL.instance || (typeof AL.getInstance === 'function' ? AL.getInstance() : null) || AL._instance)) || AL;
        }
        if (!loader && S) {
          for (var k in S) {
            try {
              var v = S[k];
              if (v && typeof v.getHostUrl === 'function' && (v._manifest || (v._loader && v._loader._manifest) || v._loader)) { loader = v; break; }
            } catch(e) {}
          }
        }
        if (!loader) return;
        var host = '';
        try { host = String(loader.getHostUrl() || ''); } catch(e) {}
        if (!host) { try { host = String(loader._hostUrl || loader.hostUrl || ''); } catch(e) {} }
        host = String(host || '').replace(/\/+$/, '');
        if (!host) return;
        iconHostBase = host;
        iconLoaderRef = loader;
        var webLoader = loader._loader || loader;
        try { iconManifest = loader._manifest || (loader._loader && loader._loader._manifest) || null; } catch(e) { iconManifest = null; }
        var AssetCommonUtils = getMod('AssetCommonUtils');
        function ensurePng(p) {
          return /\.(png|jpg|jpeg|webp)(\?.*)?$/i.test(p) ? p : p + '.png';
        }
        function manifestMeta(clean, fullKey) {
          if (!iconManifest) return null;
          try {
            if (typeof iconManifest.getManifestData === 'function') {
              var m = iconManifest.getManifestData(clean) || iconManifest.getManifestData(fullKey);
              if (m) return m;
            }
          } catch(e) {}
          try {
            if (iconManifest.assets) return iconManifest.assets[clean] || iconManifest.assets[fullKey] || null;
          } catch(e) {}
          return null;
        }
        function convertMeta(meta) {
          if (!meta) return '';
          try {
            if (loader && loader._loader && typeof loader._loader._convertToMD5Asset === 'function') {
              var r1 = loader._loader._convertToMD5Asset(meta);
              if (r1) return String(r1);
            }
          } catch(e) {}
          try {
            if (loader && typeof loader._convertToMD5Asset === 'function') {
              var r2 = loader._convertToMD5Asset(meta);
              if (r2) return String(r2);
            }
          } catch(e) {}
          try {
            if (AssetCommonUtils && typeof AssetCommonUtils.convertMD5Path === 'function') {
              var r3 = AssetCommonUtils.convertMD5Path(meta);
              if (r3) return String(r3);
            }
          } catch(e) {}
          try {
            var name = meta.name || meta.path || meta.url || meta.file || '';
            if (name) return String(name);
          } catch(e) {}
          return '';
        }
        function resolveRel(rel) {
          if (!rel) return '';
          var clean = ensurePng(String(rel).replace(/^\/+/, ''));
          var fullKey = host + '/' + clean;
          var meta = manifestMeta(clean, fullKey);
          if (meta) {
            var md5Rel = convertMeta(meta);
            if (md5Rel && /^https?:\/\//i.test(md5Rel)) return md5Rel;
            if (md5Rel) return host + '/' + String(md5Rel).replace(/^\/+/, '');
          }
          try {
            if (webLoader && typeof webLoader._convertToMD5Path === 'function'
                && typeof webLoader._makeRemoteUrl === 'function') {
              var md5Path = webLoader._convertToMD5Path(fullKey);
              if (md5Path) {
                var u = webLoader._makeRemoteUrl(md5Path);
                if (u && /^https?:\/\//i.test(String(u))) return String(u);
              }
            }
          } catch(e) {}
          try {
            if (loader && typeof loader.getAssetUrl === 'function') {
              var u2 = loader.getAssetUrl(clean) || loader.getAssetUrl(fullKey);
              if (u2 && /^https?:\/\//i.test(String(u2))) return String(u2);
            }
          } catch(e) {}
          return host + '/' + clean;
        }
        iconResolve = resolveRel;
        try {
          var RC = getMod('ResourceConstants');
          initIconResolver._prefix = (RC && RC.ICON && RC.ICON.CHARACTER) ? String(RC.ICON.CHARACTER) : 'image/character/icon/';
        } catch(e) {
          initIconResolver._prefix = 'image/character/icon/';
        }
        iconResolverReady = true;
      } catch(e) {}
    }
    function validCharId(v) {
      if (v === undefined || v === null) return '';
      var s = String(v).trim();
      if (!s || s === '0' || s === 'null' || s === 'undefined' || s === 'NaN') return '';
      return s;
    }
    function getCharacterId(c) {
      var v = '';
      try { v = validCharId(c.userData && c.userData.getCharacterId && c.userData.getCharacterId()); } catch(e) {}
      if (v) return v;
      try { v = validCharId(c.mainMaster && c.mainMaster.getCharacterId && c.mainMaster.getCharacterId()); } catch(e) {}
      if (v) return v;
      try { v = validCharId(c.mainMaster && c.mainMaster.characterId); } catch(e) {}
      if (v) return v;
      try { v = validCharId(c.userData && c.userData.characterId); } catch(e) {}
      if (v) return v;
      try { v = validCharId(c.characterId); } catch(e) {}
      if (v) return v;
      // 兜底：直接用角色名去 Master 表匹配 characterId（编队模型个别对象没有 userData）
      try {
        var nm = '';
        try { nm = String(c.mainMaster && c.mainMaster.getName ? c.mainMaster.getName() : '').trim(); } catch(e) {}
        if (!nm) { try { nm = String(c.getName ? c.getName() : '').trim(); } catch(e) {} }
        if (nm) {
          var S = getMod('Singleton');
          var SC = getMod('SingletonConst');
          var dao = (S && SC) ? S[SC.DAO] : null;
          var masters = dao && dao.CharacterMainMasters ? dao.CharacterMainMasters : [];
          for (var i=0; i<masters.length; i++) {
            var cm = masters[i];
            if (!cm) continue;
            var n2 = '';
            try { n2 = String(cm.getName ? cm.getName() : '').trim(); } catch(e) {}
            if (n2 && n2 === nm) {
              var cid = validCharId(cm.getCharacterId ? cm.getCharacterId() : cm.characterId);
              if (cid) return cid;
            }
          }
        }
      } catch(e) {}
      return '';
    }
    function resolveCharacterIconUrls(charId) {
      var out = [];
      if (!charId) return out;
      initIconResolver();
      if (!iconResolve) return out;
      var prefixes = [];
      try { if (initIconResolver._prefix) prefixes.push(initIconResolver._prefix); } catch(e) {}
      prefixes.push('image/character/icon/');
      prefixes.push('character/icon/');
      for (var pi=0; pi<prefixes.length; pi++) {
        var p = String(prefixes[pi] || '').replace(/^\/+/, '');
        if (p && p.charAt(p.length - 1) !== '/') p += '/';
        var rel = p + charId + '.png';
        var u = '';
        try { u = iconResolve(rel); } catch(e) {}
        if (u && /^https?:\/\//i.test(u) && out.indexOf(u) < 0) out.push(u);
      }
      // 最后补一个非 MD5 的原始地址；若 manifest 解析有误，Java 端还会按顺序尝试它。
      try {
        var plain = iconHostBase + '/image/character/icon/' + charId + '.png';
        if (/^https?:\/\//i.test(plain) && out.indexOf(plain) < 0) out.push(plain);
      } catch(e) {}
      return out;
    }

    function numberOrNull(v) {
      return (typeof v === 'number' && isFinite(v)) ? v : null;
    }
    function callNumber(obj, fn) {
      try { return numberOrNull(obj[fn]()); } catch(e) { return null; }
    }
    // 重建“静态被动状态”列表：逐个被动模型调用游戏自身的转换方法；
    // 含回合成长被动的模型在编队页无法初始化，会被跳过，不影响其它被动。
    function buildFallbackStates(c) {
      var states = [];
      try {
        var summon = c.summonPassivesStatesFlat || [];
        for (var si=0; si<summon.length; si++) { if (summon[si]) states.push(summon[si]); }
      } catch(e) {}
      var passives = {};
      try { passives = c._data.getDeckCharactersPassives() || {}; } catch(e) { passives = {}; }
      var ownCd = '';
      try { ownCd = String(c.userData.getCharacterCd()); } catch(e) { ownCd = ''; }
      for (var cd in passives) {
        if (!Object.prototype.hasOwnProperty.call(passives, cd)) continue;
        var targets = (String(cd) === ownCd) ? [0, 13] : [13];   // SELF=0, MINE_PARTY=13
        var models = passives[cd] || [];
        for (var m=0; m<models.length; m++) {
          try {
            var groups = c._createCharacterPassiveStates([models[m]], targets) || [];
            for (var g=0; g<groups.length; g++) {
              var arr = groups[g] || [];
              for (var s=0; s<arr.length; s++) { if (arr[s]) states.push(arr[s]); }
            }
          } catch(e) {
            // 这个被动模型含“随回合成长”的战斗状态，编队页没有回合数；静态面板不计入。
          }
        }
      }
      return states;
    }
    function fallbackStat(c, states, def, eqsOverride) {
      if (typeof c._getPassiveStatus !== 'function') return null;
      var base = callNumber(c, def.baseFn);
      var withEquip = callNumber(c, def.equipFn);
      if (base === null || withEquip === null) return null;
      var ringRaw = 0;
      if (def.ringFn) {
        var withRing = callNumber(c, def.ringFn);
        if (withRing !== null) ringRaw = withRing - withEquip;
      }
      var eqSum = 0;
      var eqs = eqsOverride || c.equipments || [];
      for (var i=0; i<eqs.length; i++) {
        var eq = eqs[i];
        var stid = weaponStateId(eq);
        var rawEq = callNumber(eq, def.eqValFn);
        if (rawEq === null) continue;
        // 与游戏源码一致：除 CRT 外，装备数值先乘装备条件系数；CRT 直接用原值。
        var condVal = rawEq;
        if (def.key !== 'crt') {
          try { condVal = c._getEquipConditionStatus(eq, rawEq); } catch(e) { condVal = rawEq; }
        }
        if (stid) {
          try { eqSum += c._getPassiveStatus(condVal, states, stid, undefined); }
          catch(e) { eqSum += condVal; }
        } else {
          eqSum += condVal;
        }
      }
      var t = base + eqSum + ringRaw;
      try { return numberOrNull(c._getPassiveStatus(t, states, def.up, def.down)); } catch(e) { return null; }
    }
    function fallbackFinal(c, eqsOverride) {
      var states = buildFallbackStates(c);
      var vals = {};
      for (var i=0; i<STAT_DEFS.length; i++) {
        var def = STAT_DEFS[i];
        vals[def.key] = fallbackStat(c, states, def, eqsOverride);
      }
      return vals;
    }
    function fallbackEquipSum(c, states, def, eqs) {
      var eqSum = 0;
      eqs = eqs || [];
      for (var i=0; i<eqs.length; i++) {
        var eq = eqs[i];
        var stid = weaponStateId(eq);
        var rawEq = callNumber(eq, def.eqValFn);
        if (rawEq === null) continue;
        var condVal = rawEq;
        if (def.key !== 'crt') {
          try { condVal = c._getEquipConditionStatus(eq, rawEq); } catch(e) { condVal = rawEq; }
        }
        if (stid) {
          try { eqSum += c._getPassiveStatus(condVal, states, stid, undefined); }
          catch(e) { eqSum += condVal; }
        } else {
          eqSum += condVal;
        }
      }
      return eqSum;
    }

    function buildRow(c, slot, name, freshEquips) {
      var row = {slot:slot, name:name || '', final:{}, base:{}};
      try {
        var cid = getCharacterId(c);
        var purl = resolveCharacterIconUrls(cid);
        row.characterId = cid;
        row.iconUrl = purl.length ? purl[0] : '';
        if (purl.length) row.iconUrls = purl;
      } catch(e) {}
      var missing = [];
      var needFallback = false;
      var statesCache = null;
      for (var k=0; k<STAT_DEFS.length; k++) {
        var def = STAT_DEFS[k];
        var bv = callNumber(c, def.equipFn);
        var fv = callNumber(c, def.passiveFn);
        if (bv === null && freshEquips && typeof c._getPassiveStatus === 'function') {
          try {
            var b0 = callNumber(c, def.baseFn);
            if (b0 !== null) {
              if (!statesCache) statesCache = buildFallbackStates(c);
              bv = b0 + fallbackEquipSum(c, statesCache, def, freshEquips);
            }
          } catch(e) {}
        }
        row.base[def.key] = bv;
        row.final[def.key] = fv;
        if (bv === null) missing.push('base.' + def.key);
        if (fv === null) { missing.push('final.' + def.key); needFallback = true; }
      }
      if (needFallback) {
        try {
          var fbVals = fallbackFinal(c, freshEquips);
          var used = false;
          for (var f=0; f<STAT_DEFS.length; f++) {
            var fk = STAT_DEFS[f].key;
            if (row.final[fk] === null && fbVals[fk] !== null) {
              row.final[fk] = fbVals[fk];
              used = true;
            }
          }
          if (used) row.finalFallback = true;
        } catch(e) {
          row.fallbackError = String(e && e.stack || e);
        }
      }
      if (missing.length) row.missing = missing;
      return row;
    }

    function readModelDeck() {
      var DU = getMod('DeckUtils');
      if (!DU || typeof DU.getDeck !== 'function') return null;
      var mainDeckId = 0;
      try {
        var S = getMod('Singleton');
        var SC = getMod('SingletonConst');
        var UU = getMod('UserUtils');
        var dao = (S && SC) ? S[SC.DAO] : null;
        var basic = (UU && typeof UU.getUserBasicData === 'function') ? UU.getUserBasicData()
            : (dao && dao.UserBasicData ? dao.UserBasicData : null);
        if (basic && typeof basic.getMainDeckId === 'function') {
          mainDeckId = Number(basic.getMainDeckId()) || 0;
        }
      } catch(e) {}
      var chosenId = 0;
      if (deckId !== null && deckId !== undefined) chosenId = Number(deckId) || 0;
      if (!chosenId) {
        var getters = ['getCurrentDeckId', 'getSelectDeckId', 'getSelectedDeckId', 'getEditingDeckId'];
        for (var gi=0; gi<getters.length; gi++) {
          try {
            if (typeof DU[getters[gi]] === 'function') {
              var idv = Number(DU[getters[gi]]());
              if (idv) { chosenId = idv; break; }
            }
          } catch(e) {}
        }
      }
      if (!chosenId && mainDeckId) chosenId = mainDeckId;
      var rawDecks = [];
      try { rawDecks = DU.getDecks ? (DU.getDecks() || []) : []; } catch(e) { rawDecks = []; }
      var deckIds = [];
      var questIds = [];
      var GC = getMod('GameConst');
      var questType = GC && GC.DECK_TYPE ? GC.DECK_TYPE.QUEST : null;
      for (var i=0; i<rawDecks.length; i++) {
        var d = rawDecks[i];
        if (!d) continue;
        var did = 0;
        try { did = Number(typeof d.getDeckId === 'function' ? d.getDeckId() : (d.id || 0)) || 0; } catch(e) {}
        if (!did) continue;
        deckIds.push(did);
        var dtype = null;
        try { if (typeof d.getType === 'function') dtype = d.getType(); } catch(e) {}
        if (questType === null || dtype === questType) questIds.push(did);
        if (!chosenId && mainDeckId && did === mainDeckId) chosenId = did;
      }
      if (!chosenId && questIds.length) chosenId = questIds[0];
      if (!chosenId && deckIds.length) chosenId = deckIds[0];
      if (!chosenId) return null;
      var tryIds = [chosenId];
      var preferred = questIds.length ? questIds : deckIds;
      for (var j=0; j<preferred.length; j++) {
        if (tryIds.indexOf(preferred[j]) < 0) tryIds.push(preferred[j]);
      }
      for (var ti=0; ti<tryIds.length; ti++) {
        var id = tryIds[ti];
        var dm = null;
        try { dm = DU.getDeck(id); } catch(e) { dm = null; }
        if (!dm) continue;
        var chars = [];
        try { chars = (typeof dm.getCharacters === 'function' ? (dm.getCharacters() || []) : []).filter(Boolean); } catch(e) { chars = []; }
        if (!chars.length) continue;
        var realId = id;
        try { if (typeof dm.getDeckId === 'function') { var rd = Number(dm.getDeckId()); if (rd) realId = rd; } } catch(e) {}
        var realName = '';
        try { if (typeof dm.getDeckName === 'function') realName = String(dm.getDeckName() || '').trim(); } catch(e) {}
        try {
          chars.sort(function(a, b) {
            var pa = 0, pb = 0;
            try { pa = Number(a.getPosition ? a.getPosition() : 0) || 0; } catch(e) {}
            try { pb = Number(b.getPosition ? b.getPosition() : 0) || 0; } catch(e) {}
            if (pa > 0 && pb > 0 && pa !== pb) return pa - pb;
            return 0;
          });
        } catch(e) {}
        return {deckId: realId, deckName: realName, deckModel: dm, chars: chars};
      }
      return null;
    }

    function buildModelRows(info) {
      var rows = [];
      for (var i=0; i<info.chars.length; i++) {
        var c = info.chars[i];
        var nm = '';
        try { nm = String(c.mainMaster && c.mainMaster.getName ? c.mainMaster.getName() : '').trim(); } catch(e) {}
        if (!nm) { try { nm = String(c.getName ? c.getName() : '').trim(); } catch(e) {} }
        var equips = null;
        try {
          // 优先使用角色当前完整装备列表（含日服第 4 把爱用武器）；
          // 编队模型的 getEquipments(cd) 可能不含全部装备位，只作兜底。
          if (c.equipments && c.equipments.length) {
            equips = c.equipments;
          } else {
            var cd = c.userData && c.userData.getCharacterCd ? c.userData.getCharacterCd() : null;
            if (cd != null && info.deckModel && typeof info.deckModel.getEquipments === 'function') {
              equips = info.deckModel.getEquipments(cd) || null;
            }
          }
        } catch(e) { equips = null; }
        rows.push(buildRow(c, i + 1, nm, equips));
      }
      return {
        ok: true,
        source: 'model',
        deckId: info.deckId,
        deckName: info.deckName || deckName || '',
        count: rows.length,
        units: rows
      };
    }

    try {
      var modelInfo = readModelDeck();
      if (modelInfo) {
        var modelPayload = buildModelRows(modelInfo);
        if (modelPayload && modelPayload.units && modelPayload.units.length) {
          return JSON.stringify(modelPayload);
        }
      }
    } catch(e) {}

    if (!list) return JSON.stringify({ok:false, code:'not_deck_page'});
    var units = list._deckUnits || [];
    var rows = [];
    for (var u=0; u<units.length; u++) {
      var du = units[u];
      var c = du && du._character;
      var name = '';
      try { name = String(du.unitName && du.unitName.string || '').trim(); } catch(e) {}
      if (!name && c) {
        try { name = String(c.mainMaster && c.mainMaster.getName ? c.mainMaster.getName() : '').trim(); } catch(e) {}
      }
      if (!c) {
        if (name) rows.push({slot:u+1, name:name, empty:true});
        continue;
      }
      rows.push(buildRow(c, u + 1, name, null));
    }
    return JSON.stringify({ok:true, deckId:deckId, deckName:deckName, count:rows.length, units:rows});
  } catch(e) {
    return JSON.stringify({ok:false, code:'js_error', message:String(e && e.stack || e)});
  }
};
