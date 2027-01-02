
// 华利弗随身管家 · 游戏百科只读数据层
// 直接从游戏内官方 Master / User 数据读取魂友、神器、武器、道具图鉴。
// 不打包任何图鉴数据库或图片；头像/图标仅按需加载并由原生层缓存到应用私有目录。
(function () {
  if (window.__hlfGameWiki && window.__hlfGameWiki.v === 1) return;

  var ATTR_NAMES = { 0: '无', 1: '火', 2: '水', 3: '风', 4: '土', 5: '光', 6: '暗' };
  var RARITY_LABELS = { 1: 'N', 2: 'R', 3: 'SR', 4: 'SSR', 5: 'UR' };
  var STATUS_TYPE_LABELS = { 1: '物理', 2: '魔法', 3: '辅助', 4: '回复' };
  var WEAPON_TYPE_LABELS = {
    1: '剑', 2: '斧槌', 3: '特殊剑', 4: '武具', 5: '枪矛',
    6: '杖', 7: '弓', 8: '枪炮', 9: '魔具'
  };
  var RACE_LABELS = { 1: '人类', 2: '神生种', 3: '星生种', 4: '人造种', 5: '神器' };

  function getMod(name) {
    var wins = [window];
    try {
      var frames = document.querySelectorAll('iframe');
      for (var fi = 0; fi < frames.length; fi++) {
        try { if (frames[fi].contentWindow) wins.push(frames[fi].contentWindow); } catch (e) {}
      }
    } catch (e) {}
    for (var wi = 0; wi < wins.length; wi++) {
      var w = wins[wi];
      try { if (typeof w.__require === 'function') { var a = w.__require(name); if (a) return a; } } catch (e) {}
      try { if (w.require && typeof w.require === 'function') { var b = w.require(name); if (b) return b; } } catch (e) {}
      try { if (w.cc && typeof w.cc._require === 'function') { var c = w.cc._require(name); if (c) return c; } } catch (e) {}
      try { if (w.cc && typeof w.cc.require === 'function') { var d = w.cc.require(name); if (d) return d; } } catch (e) {}
      try { if (w.cc && w.cc.js && typeof w.cc.js.getClassByName === 'function') { var e = w.cc.js.getClassByName(name); if (e) return e; } } catch (e) {}
      try { if (w[name]) return w[name]; } catch (e) {}
    }
    return null;
  }

  function safeCall(obj, fnName, fallback) {
    try {
      if (obj && typeof obj[fnName] === 'function') {
        var v = obj[fnName]();
        return v !== undefined && v !== null ? v : fallback;
      }
    } catch (e) {}
    return fallback;
  }

  function fail(message, code) {
    return JSON.stringify({ ok: false, code: code || 'wiki_error', message: String(message || '读取游戏百科失败') });
  }

  // 台服官方译名精确匹配（内置双服助手同款官方双服对齐词库）
  function zhLookup(value) {
    if (value === undefined || value === null) return null;
    var raw = String(value);
    var trimmed = raw.trim();
    if (!trimmed) return null;
    var dict = window.__HLF_OFFICIAL_ZH__;
    if (!dict || typeof dict !== 'object') return null;
    if (typeof dict[trimmed] === 'string' && dict[trimmed]) return dict[trimmed];
    if (typeof dict[raw] === 'string' && dict[raw]) return dict[raw];
    return null;
  }

  function zhText(value) {
    var hit = zhLookup(value);
    return hit !== null ? hit : String(value === undefined || value === null ? '' : value);
  }

  function getCore() {
    var cc = window.cc || getMod('cc');
    if (!cc || !cc.director || typeof cc.director.getScene !== 'function') {
      return { ok: false, message: '游戏引擎尚未就绪，请先进入游戏主页后再试' };
    }
    var scene = null;
    try { scene = cc.director.getScene(); } catch (e) {}
    if (!scene) return { ok: false, message: '游戏场景尚未加载完成，请先进入游戏主页后再试' };
    var S = getMod('Singleton');
    var SC = getMod('SingletonConst');
    var dao = S && SC && SC.DAO ? S[SC.DAO] : null;
    if (!dao && S) dao = S.dao || S.DAO || null;
    if (!dao) return { ok: false, message: '游戏数据尚未加载完成，请先进入游戏主页后再试' };
    if (!Array.isArray(dao.CharacterMainMasters) && !Array.isArray(dao.SummonMainMasters)
        && !Array.isArray(dao.EquipmentMainMasters) && !Array.isArray(dao.ItemMainMasters)) {
      return { ok: false, message: '游戏图鉴数据尚未加载完成，请回到主页稍候再试' };
    }
    return {
      ok: true, cc: cc, scene: scene, S: S, SC: SC, dao: dao,
      GameConst: getMod('GameConst'),
      ResourceConstants: getMod('ResourceConstants')
    };
  }

  function makeAssetResolver(ctx) {
    var host = '';
    var loader = null;
    var webLoader = null;
    var manifest = null;
    try {
      loader = ctx.S && ctx.SC ? ctx.S[ctx.SC.ASSET_LOADER] : null;
      if (!loader) {
        var AL = getMod('AssetLoader');
        loader = (AL && (AL.instance || (typeof AL.getInstance === 'function' ? AL.getInstance() : null))) || AL || null;
      }
      if (!loader && ctx.S) {
        var keys = Object.keys(ctx.S);
        for (var i = 0; i < keys.length; i++) {
          try {
            var v = ctx.S[keys[i]];
            if (v && typeof v.getHostUrl === 'function' && (v._manifest || (v._loader && v._loader._manifest))) {
              loader = v; break;
            }
          } catch (e) {}
        }
      }
      if (loader) {
        host = typeof loader.getHostUrl === 'function' ? String(loader.getHostUrl() || '') : '';
        if (!host) host = String(loader._hostUrl || loader.hostUrl || '');
        webLoader = loader._loader || loader;
        manifest = loader._manifest || (loader._loader && loader._loader._manifest) || null;
      }
    } catch (e) {}
    host = String(host || '').replace(/\/+$/, '');
    var AssetCommonUtils = getMod('AssetCommonUtils');
    function ensurePng(p) {
      return /\.(png|jpg|jpeg|webp)(\?.*)?$/i.test(p) ? p : p + '.png';
    }
    function manifestMeta(clean, fullKey) {
      if (!manifest) return null;
      try {
        if (typeof manifest.getManifestData === 'function') {
          var m = manifest.getManifestData(clean) || manifest.getManifestData(fullKey);
          if (m) return m;
        }
      } catch (e) {}
      try {
        if (manifest.assets) return manifest.assets[clean] || manifest.assets[fullKey] || null;
      } catch (e) {}
      return null;
    }
    function convertMeta(meta) {
      if (!meta) return '';
      try {
        if (loader && loader._loader && typeof loader._loader._convertToMD5Asset === 'function') {
          var r1 = loader._loader._convertToMD5Asset(meta);
          if (r1) return String(r1);
        }
      } catch (e) {}
      try {
        if (loader && typeof loader._convertToMD5Asset === 'function') {
          var r2 = loader._convertToMD5Asset(meta);
          if (r2) return String(r2);
        }
      } catch (e) {}
      try {
        if (AssetCommonUtils && typeof AssetCommonUtils.convertMD5Path === 'function') {
          var r3 = AssetCommonUtils.convertMD5Path(meta);
          if (r3) return String(r3);
        }
      } catch (e) {}
      try {
        var name = meta.name || meta.path || meta.url || meta.file || '';
        if (name) return String(name);
      } catch (e) {}
      return '';
    }
    function resolve(relCandidates) {
      if (!host) return '';
      var candidates = Array.isArray(relCandidates) ? relCandidates : [relCandidates];
      for (var ci = 0; ci < candidates.length; ci++) {
        var rel = candidates[ci];
        if (!rel) continue;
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
        } catch (e) {}
        try {
          if (loader && typeof loader.getAssetUrl === 'function') {
            var u2 = loader.getAssetUrl(clean) || loader.getAssetUrl(fullKey);
            if (u2 && /^https?:\/\//i.test(String(u2))) return String(u2);
          }
        } catch (e) {}
        if (manifest && manifest.assets && !meta && candidates.length > 1) continue;
        return host + '/' + clean;
      }
      return '';
    }
    return { resolve: resolve, host: host };
  }

  function buildOwned(dao) {
    var chars = {};
    var hasCharacters = Array.isArray(dao.UserCharacters);
    for (var i = 0; i < (dao.UserCharacters || []).length; i++) {
      var uc = dao.UserCharacters[i];
      var cid = Number(safeCall(uc, 'getCharacterId', 0));
      if (cid) chars[cid] = {
        level: Number(safeCall(uc, 'getLevel', 1) || 1),
        exceedLimit: Number(safeCall(uc, 'getExceedLimit', 0) || 0)
      };
    }
    var summons = {};
    var hasSummons = Array.isArray(dao.UserSummons);
    for (var j = 0; j < (dao.UserSummons || []).length; j++) {
      var us = dao.UserSummons[j];
      var sid = Number(safeCall(us, 'getSummonId', 0));
      if (sid) summons[sid] = {
        level: Number(safeCall(us, 'getLevel', 1) || 1),
        exceedLimit: Number(safeCall(us, 'getExceedLimit', 0) || 0)
      };
    }
    var equips = {};
    var hasEquips = Array.isArray(dao.UserEquipments);
    for (var k = 0; k < (dao.UserEquipments || []).length; k++) {
      var ue = dao.UserEquipments[k];
      var eid = Number(safeCall(ue, 'getEquipmentId', 0));
      if (eid) equips[eid] = (equips[eid] || 0) + 1;
    }
    var items = {};
    var hasItems = Array.isArray(dao.UserItems);
    for (var m = 0; m < (dao.UserItems || []).length; m++) {
      var ui = dao.UserItems[m];
      var cnt = Number(safeCall(ui, 'getCount', 0));
      if (cnt <= 0) continue;
      var key = Number(safeCall(ui, 'getItemType', 0)) + ':' + Number(safeCall(ui, 'getItemId', 0));
      items[key] = (items[key] || 0) + cnt;
    }
    return {
      chars: chars, summons: summons, equips: equips, items: items,
      hasCharacters: hasCharacters, hasSummons: hasSummons,
      hasEquips: hasEquips, hasItems: hasItems
    };
  }

  function makeReleaseChecker() {
    var DTU = getMod('DateTimeUtils');
    var now = null;
    try { now = DTU && typeof DTU.getCurrentDate === 'function' ? DTU.getCurrentDate() : null; } catch (e) {}
    return function (m) {
      try {
        if (DTU && now && typeof DTU.isDateInRange === 'function'
            && typeof m.getReleaseStartDate === 'function' && typeof m.getReleaseEndDate === 'function') {
          return DTU.isDateInRange(now, m.getReleaseStartDate(), m.getReleaseEndDate());
        }
      } catch (e) {}
      return true;
    };
  }

  function iconPrefix(ctx, key, fallback) {
    try {
      var RC = ctx.ResourceConstants || getMod('ResourceConstants');
      if (RC && RC.ICON && RC.ICON[key]) return String(RC.ICON[key]);
    } catch (e) {}
    return fallback;
  }

  function stripPng(p) {
    return String(p || '').replace(/^\/+/, '');
  }

  function getList(kind) {
    try {
      var ctx = getCore();
      if (!ctx.ok) return fail(ctx.message, 'not_ready');
      var dao = ctx.dao;
      var resolver = makeAssetResolver(ctx);
      var owned = buildOwned(dao);
      var inRelease = makeReleaseChecker();
      var list = [];

      if (kind === 'character') {
        var charPrefix = iconPrefix(ctx, 'CHARACTER', 'image/character/icon/');
        var chars = dao.CharacterMainMasters || [];
        for (var i = 0; i < chars.length; i++) {
          var cm = chars[i];
          if (!cm || !inRelease(cm)) continue;
          var cid = Number(safeCall(cm, 'getCharacterId', 0));
          if (!cid) continue;
          var crarity = Number(safeCall(cm, 'getRarity', 0));
          var cattr = Number(safeCall(cm, 'getAttribute', 0));
          var cwt1 = Number(safeCall(cm, 'getWeaponType1', 0));
          var cwt2 = Number(safeCall(cm, 'getWeaponType2', 0));
          var cwts = [];
          if (cwt1 > 0) cwts.push(cwt1);
          if (cwt2 > 0 && cwt2 !== cwt1) cwts.push(cwt2);
          var cwlabel = [];
          for (var wi = 0; wi < cwts.length; wi++) {
            if (WEAPON_TYPE_LABELS[cwts[wi]]) cwlabel.push(WEAPON_TYPE_LABELS[cwts[wi]]);
          }
          var cstatus = Number(safeCall(cm, 'getStatusType', 0));
          var cOwn = owned.chars[cid] || null;
          var cnameRaw = String(safeCall(cm, 'getName', '') || ('魂友 #' + cid));
          var cnameZh = zhText(cnameRaw);
          list.push({
            id: cid,
            name: cnameZh,
            jpName: cnameZh !== cnameRaw ? cnameRaw : '',
            rarity: crarity,
            rarityLabel: RARITY_LABELS[crarity] || ('R' + crarity),
            attrCode: cattr,
            attr: ATTR_NAMES[cattr] || '无',
            weaponLabel: cwlabel.join(' / '),
            statusTypeLabel: STATUS_TYPE_LABELS[cstatus] || '',
            owned: owned.hasCharacters ? Boolean(cOwn) : false,
            level: cOwn ? cOwn.level : 0,
            exceedLimit: cOwn ? cOwn.exceedLimit : 0,
            iconPath: resolver.resolve(charPrefix + cid + '.png')
          });
        }
      } else if (kind === 'summon') {
        var summonPrefix = iconPrefix(ctx, 'SUMMON', 'image/summon/icon/');
        var summons = dao.SummonMainMasters || [];
        for (var j = 0; j < summons.length; j++) {
          var sm = summons[j];
          if (!sm || !inRelease(sm)) continue;
          var sid = Number(safeCall(sm, 'getSummonId', 0));
          if (!sid) continue;
          var srarity = Number(safeCall(sm, 'getRarity', 0));
          var sattr = Number(safeCall(sm, 'getAttribute', 0));
          var sOwn = owned.summons[sid] || null;
          var snameRaw = String(safeCall(sm, 'getName', '') || ('神器 #' + sid));
          var snameZh = zhText(snameRaw);
          list.push({
            id: sid,
            name: snameZh,
            jpName: snameZh !== snameRaw ? snameRaw : '',
            rarity: srarity,
            rarityLabel: RARITY_LABELS[srarity] || ('R' + srarity),
            attrCode: sattr,
            attr: ATTR_NAMES[sattr] || '无',
            owned: owned.hasSummons ? Boolean(sOwn) : false,
            level: sOwn ? sOwn.level : 0,
            exceedLimit: sOwn ? sOwn.exceedLimit : 0,
            iconPath: resolver.resolve(summonPrefix + sid + '.png')
          });
        }
      } else if (kind === 'equipment') {
        var equipPrefix = iconPrefix(ctx, 'EQUIPMENT', 'image/equipment/icon/');
        var equips = dao.EquipmentMainMasters || [];
        for (var k = 0; k < equips.length; k++) {
          var em = equips[k];
          if (!em) continue;
          var eid = Number(safeCall(em, 'getEquipmentId', 0));
          if (!eid) continue;
          var erarity = Number(safeCall(em, 'getRarity', 0));
          var eattr = Number(safeCall(em, 'getAttribute', 0));
          var ewt = Number(safeCall(em, 'getWeaponType', 0));
          var etype = Number(safeCall(em, 'getEquipmentType', 1));
          var iconName = safeCall(em, 'getIconName', '') || String(eid);
          if (!/\.(png|jpg|jpeg|webp)(\?.*)?$/i.test(iconName)) iconName = iconName + '.png';
          var ecount = owned.hasEquips ? Number(owned.equips[eid] || 0) : 0;
          var enameRaw = String(safeCall(em, 'getName', '') || ('武器 #' + eid));
          var enameZh = zhText(enameRaw);
          list.push({
            id: eid,
            name: enameZh,
            jpName: enameZh !== enameRaw ? enameRaw : '',
            rarity: erarity,
            rarityLabel: RARITY_LABELS[erarity] || ('R' + erarity),
            attrCode: eattr,
            attr: ATTR_NAMES[eattr] || '无',
            weaponLabel: WEAPON_TYPE_LABELS[ewt] || '',
            isAwake: Boolean(ctx.GameConst && ctx.GameConst.EQUIPMENT_TYPE
              && etype === ctx.GameConst.EQUIPMENT_TYPE.AWAKE),
            owned: owned.hasEquips ? ecount > 0 : false,
            ownedCount: ecount,
            iconPath: resolver.resolve(equipPrefix + iconName)
          });
        }
      } else if (kind === 'item') {
        var itemPrefix = iconPrefix(ctx, 'ITEM', 'image/item/icon/');
        var IT = (ctx.GameConst && ctx.GameConst.ITEM_TYPE) || {};
        var skipTypes = [];
        if (IT.RING_ABILITY != null) skipTypes.push(Number(IT.RING_ABILITY));
        if (IT.CHARACTER_RING_ABILITY != null) skipTypes.push(Number(IT.CHARACTER_RING_ABILITY));
        if (IT.SUMMON_RING_ABILITY != null) skipTypes.push(Number(IT.SUMMON_RING_ABILITY));
        var items = dao.ItemMainMasters || [];
        for (var m = 0; m < items.length; m++) {
          var im = items[m];
          if (!im) continue;
          var iid = Number(safeCall(im, 'getItemId', 0));
          var itype = Number(safeCall(im, 'getItemType', 0));
          if (!iid) continue;
          if (skipTypes.indexOf(itype) >= 0) continue;
          var iname = String(safeCall(im, 'getName', '') || '');
          if (!iname) continue;
          var idesc = String(safeCall(im, 'getDescription', '') || safeCall(im, 'getText', '') || '');
          var inameZh = zhText(iname);
          var idescZh = zhLookup(idesc);
          var iicon = safeCall(im, 'getIconName', '') || '';
          if (iicon && !/\.(png|jpg|jpeg|webp)(\?.*)?$/i.test(iicon)) iicon += '.png';
          var icount = owned.hasItems ? Number(owned.items[itype + ':' + iid] || 0) : -1;
          list.push({
            id: iid,
            itemType: itype,
            name: inameZh,
            jpName: inameZh !== iname ? iname : '',
            description: idescZh || '',
            count: icount,
            owned: icount > 0,
            iconPath: iicon ? resolver.resolve(itemPrefix + iicon) : ''
          });
        }
        list.sort(function (a, b) {
          return Number((b.count || 0) > 0) - Number((a.count || 0) > 0)
            || (b.count || 0) - (a.count || 0) || (a.id || 0) - (b.id || 0);
        });
      } else {
        return fail('未知的图鉴类型', 'bad_kind');
      }

      if (kind === 'character' || kind === 'summon' || kind === 'equipment') {
        list.sort(function (a, b) {
          return Number(b.owned) - Number(a.owned)
            || (b.rarity || 0) - (a.rarity || 0)
            || (b.level || 0) - (a.level || 0)
            || (b.id || 0) - (a.id || 0);
        });
      }
      return JSON.stringify({ ok: true, kind: kind, total: list.length, list: list });
    } catch (e) {
      return fail((e && e.message) || e, 'list_error');
    }
  }

  function buildWikiIdx(dao) {
    if (window.__hlfWikiIdx && window.__hlfWikiIdx.daoRef === dao) return window.__hlfWikiIdx;
    function mapTop(rows, idFn, levelFn) {
      var map = {};
      for (var i = 0; i < (rows || []).length; i++) {
        var r = rows[i];
        var id = Number(safeCall(r, idFn, 0));
        if (!id) continue;
        var prev = map[id];
        if (!prev || Number(safeCall(r, levelFn, 0)) > Number(safeCall(prev, levelFn, 0))) map[id] = r;
      }
      return map;
    }
    function mapById(rows, idFn) {
      var map = {};
      for (var i = 0; i < (rows || []).length; i++) {
        var id = Number(safeCall(rows[i], idFn, 0));
        if (id) map[id] = rows[i];
      }
      return map;
    }
    var eqGroup = {};
    for (var g = 0; g < (dao.EquipmentAbilityGroupMasters || []).length; g++) {
      var row = dao.EquipmentAbilityGroupMasters[g];
      var gid = Number(safeCall(row, 'getAbilityGroupId', 0));
      if (!gid) continue;
      if (!eqGroup[gid]) eqGroup[gid] = [];
      eqGroup[gid].push(row);
    }
    var idx = {
      daoRef: dao,
      abilityMainById: mapById(dao.AbilityMainMasters, 'getAbilityId'),
      abilityTopEffById: mapTop(dao.AbilityEffectMasters, 'getAbilityId', 'getLevel'),
      skillMainById: mapById(dao.SkillMainMasters, 'getSkillId'),
      skillTopEffById: mapTop(dao.SkillEffectMasters, 'getSkillId', 'getLevel'),
      fieldTopById: mapTop(dao.SummonFieldEffectMasters, 'getFieldEffectId', 'getLevel'),
      eqAbGroupById: eqGroup
    };
    try { window.__hlfWikiIdx = idx; } catch (e) {}
    return idx;
  }

  function formatSkillDesc(raw, effMaster, attackRange, AbilityMasterUtils) {
    if (!raw) return '';
    var text = String(raw);
    if (text.indexOf('{') >= 0 && AbilityMasterUtils
        && typeof AbilityMasterUtils.getTextFormatValueMap === 'function' && effMaster) {
      try {
        var map = AbilityMasterUtils.getTextFormatValueMap(text, effMaster, attackRange || 1);
        if (map && typeof map === 'object') {
          var keys = Object.keys(map);
          for (var i = 0; i < keys.length; i++) {
            var k = keys[i];
            if (map[k] !== undefined && map[k] !== null) {
              text = text.split('{' + k + '}').join(String(map[k]));
            }
          }
        }
      } catch (e) {}
    }
    var rangeMap = { 1: '近距離', 2: '中距離', 3: '遠距離' };
    text = text
      .replace(/\{attackType\.\d+\}/g, '攻撃')
      .replace(/\{attackRange\}/g, rangeMap[attackRange] || '近距離')
      .replace(/\{category\}/g, 'スキル')
      .replace(/\{target\.\d+\}/g, '敵')
      .replace(/\{[a-zA-Z0-9_.]+\}/g, '');
    return text.replace(/\/{2,}/g, '/').replace(/^\/|\/$/g, '').trim();
  }

  function statsOf(model) {
    if (!model) return null;
    return {
      level: Number(safeCall(model.userData, 'getLevel', 1) || 1),
      hp: Number(safeCall(model, 'getHp', 0) || 0),
      atk: Number(safeCall(model, 'getAtkPhysics', 0) || 0),
      matk: Number(safeCall(model, 'getAtkMagic', 0) || 0),
      def: Number(safeCall(model, 'getDefPhysics', 0) || 0),
      mdef: Number(safeCall(model, 'getDefMagic', 0) || 0),
      spd: Number(safeCall(model, 'getSpd', 0) || 0),
      mind: Number(safeCall(model, 'getMind', 0) || 0),
      crt: Number(safeCall(model, 'getCritical', 0) || 0),
      total: Number(safeCall(model, 'getTotalStatus', 0) || 0)
    };
  }

  function findMaster(utilsName, getter, dao, arrName, id, idGetter) {
    var U = getMod(utilsName);
    if (U && typeof U[getter] === 'function') {
      try {
        var m = U[getter](id);
        if (m) return m;
      } catch (e) {}
    }
    var rows = dao[arrName] || [];
    for (var i = 0; i < rows.length; i++) {
      if (Number(safeCall(rows[i], idGetter, 0)) === id) return rows[i];
    }
    return null;
  }

  function getDetail(kind, id) {
    try {
      var ctx = getCore();
      if (!ctx.ok) return fail(ctx.message, 'not_ready');
      var dao = ctx.dao;
      var numId = Number(id || 0);
      if (!numId) return fail('缺少条目编号', 'bad_id');
      var resolver = makeAssetResolver(ctx);
      var idx = buildWikiIdx(dao);
      var AbilityMasterUtils = getMod('AbilityMasterUtils');
      var inRelease = makeReleaseChecker();

      function getAbilityText(abId, attackRange) {
        if (!abId) return null;
        var am = idx.abilityMainById[abId];
        if (!am) return null;
        var eff = idx.abilityTopEffById[abId] || null;
        var raw = (eff && (safeCall(eff, 'getDescription', '') || safeCall(eff, 'getText', '')))
          || safeCall(am, 'getDescription', '') || '';
        return {
          name: String(safeCall(am, 'getName', '') || ('能力 #' + abId)),
          description: formatSkillDesc(raw, eff, attackRange || 1, AbilityMasterUtils)
        };
      }
      function getSkillText(skId, attackRange) {
        if (!skId) return null;
        var sm = idx.skillMainById[skId];
        if (!sm) return null;
        var eff = idx.skillTopEffById[skId] || null;
        var raw = (eff && (safeCall(eff, 'getDescription', '') || safeCall(eff, 'getText', '')))
          || safeCall(sm, 'getDescription', '') || '';
        return {
          name: String(safeCall(sm, 'getName', '') || ('技能 #' + skId)),
          description: formatSkillDesc(raw, eff, attackRange || 1, AbilityMasterUtils)
        };
      }
      function resolveAnySkill(sid, range) {
        var n = Number(sid || 0);
        if (!n) return null;
        return getAbilityText(n, range) || getSkillText(n, range);
      }
      function pushSkill(arr, kindLabel, obj) {
        if (!obj || !obj.name) return;
        var nm = zhText(String(obj.name).trim());
        var ds = zhText(String(obj.description || '').trim());
        for (var i = 0; i < arr.length; i++) {
          if (arr[i].name === nm && arr[i].description === ds) return;
        }
        arr.push({ kind: kindLabel, name: nm, rawName: String(obj.name).trim(), description: ds });
      }
      function collectProfiles(bio, rows, idGetter, fallbackTitle, bioTitle) {
        var profiles = [];
        if (bio) profiles.push({ title: bioTitle, text: zhText(bio) });
        for (var i = 0; i < (rows || []).length && profiles.length < 4; i++) {
          var t = rows[i];
          if (Number(safeCall(t, idGetter, 0)) !== numId) continue;
          var txt = String(safeCall(t, 'getText', '') || '').trim();
          if (!txt) continue;
          var rawTitle = String(safeCall(t, 'getTitle', fallbackTitle) || fallbackTitle);
          var rawTitleClean = /獲得|入手/.test(rawTitle) ? '获得台词' : /プロフィール/.test(rawTitle) ? bioTitle : rawTitle;
          var title = zhText(rawTitleClean);
          profiles.push({ title: title, text: zhText(txt) });
        }
        return profiles;
      }
      function readIllustrator(mm, bio) {
        var raw = safeCall(mm, 'getIllustrator', '') || safeCall(mm, 'getIllustratorName', '');
        if (!raw && mm && mm._data) raw = mm._data.illustrator || mm._data.illustratorName || mm._data.illust || '';
        if (!raw && bio) {
          var m = String(bio).match(/(?:イラスト|Illustrator|絵師|原画|画师)[：:\s]+([^\n\r]+)/i);
          if (m) raw = m[1];
        }
        return String(raw || '').trim();
      }

      if (kind === 'character') {
        var mmC = findMaster('CharacterMasterUtils', 'getMainMaster', dao, 'CharacterMainMasters', numId, 'getCharacterId');
        if (!mmC) return fail('未找到该魂友数据', 'not_found');
        var CharacterUtils = getMod('CharacterUtils');
        var ownedModelC = null;
        try {
          if (CharacterUtils && typeof CharacterUtils.getCharacterByCharacterId === 'function') {
            ownedModelC = CharacterUtils.getCharacterByCharacterId(numId);
          }
        } catch (e) {}
        var modelC = ownedModelC;
        if (!modelC) {
          try {
            if (CharacterUtils && typeof CharacterUtils.getMaxStatusCharacterModel === 'function') {
              modelC = CharacterUtils.getMaxStatusCharacterModel(numId);
            }
          } catch (e) {}
        }
        var range = Number(safeCall(mmC, 'getNature', 1) || 1);
        var skillsC = [];
        var ownedMapC = buildOwned(dao);
        var cOwnInfo = ownedMapC.chars[numId] || null;
        pushSkill(skillsC, '普通攻击', resolveAnySkill(safeCall(mmC, 'getNormalAbilityId', 0), range));
        var burstFns = ['getBurstAbilityId', 'getBurstSkillId', 'getCraveAbilityId', 'getCraveSkillId',
          'getBraveAbilityId', 'getBraveSkillId', 'getSpecialAbilityId', 'getSpAbilityId',
          'getUltimateAbilityId', 'getFinishAbilityId'];
        for (var bi = 0; bi < burstFns.length; bi++) {
          pushSkill(skillsC, '神绊技能', resolveAnySkill(safeCall(mmC, burstFns[bi], 0), range));
        }
        var activeFns = ['getAbility1Id', 'getAbility2Id', 'getAbility3Id',
          'getActiveAbility1Id', 'getActiveAbility2Id', 'getActiveAbility3Id',
          'getCommandAbility1Id', 'getCommandAbility2Id', 'getCommandAbility3Id',
          'getSkill1Id', 'getSkill2Id', 'getSkill3Id'];
        for (var ai = 0; ai < activeFns.length; ai++) {
          pushSkill(skillsC, '主动技', resolveAnySkill(safeCall(mmC, activeFns[ai], 0), range));
        }
        var sgId = Number(safeCall(mmC, 'getSkillGroupId', 0));
        if (sgId) {
          var sgs = dao.CharacterSkillGroupMasters || [];
          for (var si = 0; si < sgs.length; si++) {
            var sg = sgs[si];
            if (Number(safeCall(sg, 'getSkillGroupId', 0)) !== sgId) continue;
            pushSkill(skillsC, '主动技', resolveAnySkill(
              safeCall(sg, 'getSkillId', 0) || safeCall(sg, 'getAbilityId', 0), range));
          }
        }
        var abgId = Number(safeCall(mmC, 'getAbilityGroupId', 0));
        if (abgId) {
          var abGroups = dao.CharacterAbilityGroupMasters || dao.AbilityGroupMasters || [];
          for (var gi = 0; gi < abGroups.length; gi++) {
            var ag = abGroups[gi];
            if (Number(safeCall(ag, 'getAbilityGroupId', 0)) !== abgId) continue;
            var aid = safeCall(ag, 'getAbilityId', 0) || safeCall(ag, 'getSkillId', 0);
            var abType = Number(safeCall(ag, 'getAbilityType', 0) || safeCall(ag, 'getType', 0));
            var cat = String(safeCall(ag, 'getCategory', '') || '');
            pushSkill(skillsC, (abType === 2 || /burst|crave/i.test(cat)) ? '神绊技能' : '主动技',
              resolveAnySkill(aid, range));
          }
        }
        for (var ti = 0; ti < 2; ti++) {
          var rowsT = dao[ti === 0 ? 'CharacterAbilityMasters' : 'CharacterSkillMasters'] || [];
          for (var ri = 0; ri < rowsT.length; ri++) {
            var rowT = rowsT[ri];
            if (Number(safeCall(rowT, 'getCharacterId', 0)) !== numId) continue;
            pushSkill(skillsC, '主动技', resolveAnySkill(
              safeCall(rowT, 'getAbilityId', 0) || safeCall(rowT, 'getSkillId', 0), range));
          }
        }
        try {
          var pModelsC = (modelC && modelC.passiveModels) || [];
          for (var pi = 0; pi < pModelsC.length; pi++) {
            var pm = pModelsC[pi];
            var pn = safeCall(pm, 'getName', '') || (pm.mainMaster && safeCall(pm.mainMaster, 'getName', ''));
            var pd = safeCall(pm, 'getDescription', '')
              || (pm.effectMaster && safeCall(pm.effectMaster, 'getDescription', ''))
              || (pm.mainMaster && safeCall(pm.mainMaster, 'getDescription', ''));
            pushSkill(skillsC, '被动', {
              name: pn,
              description: formatSkillDesc(pd, pm.effectMaster, range, AbilityMasterUtils)
            });
          }
        } catch (e) {}
        var bioCRaw = String(safeCall(mmC, 'getText', '') || '').trim();
        var profilesC = collectProfiles(bioCRaw, dao.CharacterTextMasters, 'getCharacterId', '角色台词', '角色简介');
        var descC = zhText(bioCRaw);
        // 日服 Master 只有日文。优先套用内置中文 Wiki 的角色简介/技能文本（按 gameId 精确对应），
        // 这样日服详情不用等联网机翻，也不会因为翻译接口超时一直停在日文。
        try {
          var zhTextDb = window.__HLF_WIKI_ZH_TEXT__;
          var cEntry = (zhTextDb && zhTextDb.c) ? zhTextDb.c[String(numId)] : null;
          if (cEntry) {
            if (cEntry.d) {
              descC = cEntry.d;
              if (profilesC.length > 0 && profilesC[0] && profilesC[0].title === '角色简介') {
                profilesC[0].text = cEntry.d;
              } else {
                profilesC.unshift({ title: '角色简介', text: cEntry.d });
              }
            }
            var passiveIdx = 0;
            for (var ski = 0; ski < skillsC.length; ski++) {
              var sk = skillsC[ski];
              if (!sk) continue;
              if (sk.kind === '普通攻击' && cEntry.n) {
                sk.description = cEntry.n;
              } else if (sk.kind === '被动') {
                if (cEntry.p && passiveIdx < cEntry.p.length && cEntry.p[passiveIdx]) {
                  sk.description = cEntry.p[passiveIdx];
                }
                passiveIdx++;
              } else if (cEntry.s) {
                var hitZh = cEntry.s[sk.name];
                if (!hitZh && sk.rawName) hitZh = cEntry.s[sk.rawName];
                if (hitZh) sk.description = hitZh;
              }
            }
          }
        } catch (e) {}
        var cnameDetailRaw = String(safeCall(mmC, 'getName', '') || ('魂友 #' + numId));
        var attrC = Number(safeCall(mmC, 'getAttribute', 0));
        var statusC = Number(safeCall(mmC, 'getStatusType', 0));
        var raceC = Number(safeCall(mmC, 'getRace', 0));
        var cwt1D = Number(safeCall(mmC, 'getWeaponType1', 0));
        var cwt2D = Number(safeCall(mmC, 'getWeaponType2', 0));
        var cwtLabelsD = [];
        if (WEAPON_TYPE_LABELS[cwt1D]) cwtLabelsD.push(WEAPON_TYPE_LABELS[cwt1D]);
        if (cwt2D > 0 && cwt2D !== cwt1D && WEAPON_TYPE_LABELS[cwt2D]) {
          cwtLabelsD.push(WEAPON_TYPE_LABELS[cwt2D]);
        }
        return JSON.stringify({
          ok: true, kind: 'character', id: numId,
          name: zhText(cnameDetailRaw),
          jpName: zhText(cnameDetailRaw) !== cnameDetailRaw ? cnameDetailRaw : '',
          rarityLabel: RARITY_LABELS[Number(safeCall(mmC, 'getRarity', 0))] || '',
          attr: ATTR_NAMES[attrC] || '无',
          weaponLabel: cwtLabelsD.join(' / '),
          statusTypeLabel: STATUS_TYPE_LABELS[statusC] || '',
          raceLabel: RACE_LABELS[raceC] || '',
          voiceActor: String(safeCall(mmC, 'getVoiceActor', '') || '').trim(),
          illustrator: readIllustrator(mmC, bioCRaw),
          owned: Boolean(ownedModelC || cOwnInfo),
          ownedLevel: cOwnInfo ? cOwnInfo.level : 0,
          ownedCount: 0,
          iconPath: resolver.resolve(iconPrefix(ctx, 'CHARACTER', 'image/character/icon/') + numId + '.png'),
          stats: statsOf(modelC),
          isMaxPreview: !ownedModelC && Boolean(modelC),
          skills: skillsC,
          profiles: profilesC,
          description: descC
        });
      }

      if (kind === 'summon') {
        var mmS = findMaster('SummonMasterUtils', 'getMainMaster', dao, 'SummonMainMasters', numId, 'getSummonId');
        if (!mmS) return fail('未找到该神器数据', 'not_found');
        var SummonUtils = getMod('SummonUtils');
        var ownedModelS = null;
        try {
          if (SummonUtils && typeof SummonUtils.getSummonBySummonId === 'function') {
            ownedModelS = SummonUtils.getSummonBySummonId(numId);
          }
        } catch (e) {}
        var modelS = ownedModelS;
        if (!modelS) {
          try {
            if (SummonUtils && typeof SummonUtils.getMaxStatusSummonModel === 'function') {
              modelS = SummonUtils.getMaxStatusSummonModel(numId);
            }
          } catch (e) {}
        }
        var skillsS = [];
        var mainSk = getSkillText(safeCall(mmS, 'getSkillId', 0), 1);
        pushSkill(skillsS, '召唤技', mainSk);
        try {
          var pModelsS = (modelS && modelS.passiveModels) || [];
          for (var pj = 0; pj < pModelsS.length; pj++) {
            var pms = pModelsS[pj];
            var pns = safeCall(pms, 'getName', '') || (pms.mainMaster && safeCall(pms.mainMaster, 'getName', ''));
            var pds = safeCall(pms, 'getDescription', '')
              || (pms.effectMaster && safeCall(pms.effectMaster, 'getDescription', ''));
            pushSkill(skillsS, '被动', {
              name: pns,
              description: formatSkillDesc(pds, pms.effectMaster, 1, AbilityMasterUtils)
            });
          }
        } catch (e) {}
        var fieldId = Number(safeCall(mmS, 'getFieldEffectId', 0));
        var feModel = modelS && modelS.fieldEffectModel;
        var fm = (feModel && feModel.effectMaster) || (fieldId ? idx.fieldTopById[fieldId] : null);
        if (fieldId || feModel) {
          var feName = safeCall(feModel, 'getName', '') || safeCall(fm, 'getName', '') || '场地效果';
          var feDesc = '';
          try {
            if (feModel) {
              feDesc = formatSkillDesc(safeCall(feModel, 'getDescription', ''), null, 1, AbilityMasterUtils);
            }
          } catch (e) {}
          if (!feDesc && fm) {
            var feSkId = Number(safeCall(fm, 'getSkillId', 0));
            var feSk = getSkillText(feSkId, 1);
            if (feSk && feSk.description) feDesc = feSk.description;
          }
          var combo = fm ? formatSkillDesc(safeCall(fm, 'getComboDescription', ''), null, 1, AbilityMasterUtils) : '';
          if (combo && combo !== feDesc) feDesc = feDesc ? (feDesc + '\n连携效果：' + combo) : ('连携效果：' + combo);
          pushSkill(skillsS, '场地效果', { name: feName, description: feDesc });
        }
        var bioSRaw = String(safeCall(mmS, 'getText', '') || '').trim();
        var attrS = Number(safeCall(mmS, 'getAttribute', 0));
        var ownedMapS = buildOwned(dao);
        var sOwnInfo = ownedMapS.summons[numId] || null;
        var snameDetailRaw = String(safeCall(mmS, 'getName', '') || ('神器 #' + numId));
        return JSON.stringify({
          ok: true, kind: 'summon', id: numId,
          name: zhText(snameDetailRaw),
          jpName: zhText(snameDetailRaw) !== snameDetailRaw ? snameDetailRaw : '',
          rarityLabel: RARITY_LABELS[Number(safeCall(mmS, 'getRarity', 0))] || '',
          attr: ATTR_NAMES[attrS] || '无',
          voiceActor: String(safeCall(mmS, 'getVoiceActor', '') || '').trim(),
          illustrator: readIllustrator(mmS, bioSRaw),
          owned: Boolean(ownedModelS || sOwnInfo),
          ownedLevel: sOwnInfo ? sOwnInfo.level : 0,
          ownedCount: 0,
          iconPath: resolver.resolve(iconPrefix(ctx, 'SUMMON', 'image/summon/icon/') + numId + '.png'),
          stats: statsOf(modelS),
          isMaxPreview: !ownedModelS && Boolean(modelS),
          skills: skillsS,
          profiles: collectProfiles(bioSRaw, dao.SummonTextMasters, 'getSummonId', '神器台词', '神器简介'),
          description: zhText(bioSRaw)
        });
      }

      if (kind === 'equipment') {
        var mmE = findMaster('EquipmentMasterUtils', 'getMainMaster', dao, 'EquipmentMainMasters', numId, 'getEquipmentId');
        if (!mmE) return fail('未找到该武器数据', 'not_found');
        var EquipmentUtils = getMod('EquipmentUtils');
        var eqModel = null;
        try {
          if (EquipmentUtils && typeof EquipmentUtils.getUserEquipmentById === 'function') {
            var ue = EquipmentUtils.getUserEquipmentById(numId);
            if (ue && typeof EquipmentUtils.getEquipment === 'function') {
              eqModel = EquipmentUtils.getEquipment(ue.getEquipmentCd());
            }
          }
        } catch (e) {}
        var maxEq = null;
        try {
          if (EquipmentUtils && typeof EquipmentUtils.getMaxStatusEquipmentModel === 'function') {
            maxEq = EquipmentUtils.getMaxStatusEquipmentModel(numId);
          }
        } catch (e) {}
        var skillsE = [];
        var eqAbgId = Number(safeCall(mmE, 'getAbilityGroupId', 0));
        if (eqAbgId && idx.eqAbGroupById[eqAbgId]) {
          var group = idx.eqAbGroupById[eqAbgId].slice();
          group.sort(function (a, b) {
            return Number(safeCall(b, 'getEvolutionCount', 0)) - Number(safeCall(a, 'getEvolutionCount', 0));
          });
          if (group.length > 0) {
            var topAbId = Number(safeCall(group[0], 'getAbilityId', 0));
            var baseAbId = Number(safeCall(group[group.length - 1], 'getAbilityId', 0));
            pushSkill(skillsE, '武器技能（满进化）', resolveAnySkill(topAbId, 1));
            if (baseAbId && baseAbId !== topAbId) {
              pushSkill(skillsE, '武器技能（初始）', resolveAnySkill(baseAbId, 1));
            }
          }
        }
        var eDirectFns = ['getAbility1Id', 'getAbility2Id', 'getSkillId', 'getPassiveId'];
        for (var ei = 0; ei < eDirectFns.length; ei++) {
          pushSkill(skillsE, '武器技能', resolveAnySkill(safeCall(mmE, eDirectFns[ei], 0), 1));
        }
        var attrE = Number(safeCall(mmE, 'getAttribute', 0));
        var ewtE = Number(safeCall(mmE, 'getWeaponType', 0));
        var iconNameE = safeCall(mmE, 'getIconName', '') || String(numId);
        if (!/\.(png|jpg|jpeg|webp)(\?.*)?$/i.test(iconNameE)) iconNameE += '.png';
        var ownedMapE = buildOwned(dao);
        var ecountE = ownedMapE.hasEquips ? Number(ownedMapE.equips[numId] || 0) : 0;
        var descE = String(safeCall(mmE, 'getDescription', '') || safeCall(mmE, 'getText', '') || '').trim();
        var enameDetailRaw = String(safeCall(mmE, 'getName', '') || ('武器 #' + numId));
        return JSON.stringify({
          ok: true, kind: 'equipment', id: numId,
          name: zhText(enameDetailRaw),
          jpName: zhText(enameDetailRaw) !== enameDetailRaw ? enameDetailRaw : '',
          rarityLabel: RARITY_LABELS[Number(safeCall(mmE, 'getRarity', 0))] || '',
          attr: ATTR_NAMES[attrE] || '无',
          weaponLabel: WEAPON_TYPE_LABELS[ewtE] || '',
          owned: ecountE > 0,
          ownedCount: ecountE,
          ownedLevel: 0,
          iconPath: resolver.resolve(iconPrefix(ctx, 'EQUIPMENT', 'image/equipment/icon/') + iconNameE),
          stats: statsOf(eqModel || maxEq),
          isMaxPreview: !eqModel && Boolean(maxEq),
          skills: skillsE,
          profiles: [],
          description: zhText(descE)
        });
      }

      if (kind === 'item') {
        var imD = null;
        var rowsI = dao.ItemMainMasters || [];
        for (var ii = 0; ii < rowsI.length; ii++) {
          if (Number(safeCall(rowsI[ii], 'getItemId', 0)) === numId) { imD = rowsI[ii]; break; }
        }
        if (!imD) return fail('未找到该道具数据', 'not_found');
        var ownedMapI = buildOwned(dao);
        var itypeI = Number(safeCall(imD, 'getItemType', 0));
        var countI = ownedMapI.hasItems ? Number(ownedMapI.items[itypeI + ':' + numId] || 0) : -1;
        var iconNameI = safeCall(imD, 'getIconName', '') || '';
        if (iconNameI && !/\.(png|jpg|jpeg|webp)(\?.*)?$/i.test(iconNameI)) iconNameI += '.png';
        var descI = String(safeCall(imD, 'getDescription', '') || safeCall(imD, 'getText', '') || '').trim();
        var inameDetailRaw = String(safeCall(imD, 'getName', '') || ('道具 #' + numId));
        return JSON.stringify({
          ok: true, kind: 'item', id: numId,
          name: zhText(inameDetailRaw),
          jpName: zhText(inameDetailRaw) !== inameDetailRaw ? inameDetailRaw : '',
          rarityLabel: '', attr: '', weaponLabel: '',
          owned: countI > 0, ownedCount: countI, ownedLevel: 0,
          iconPath: iconNameI ? resolver.resolve(iconPrefix(ctx, 'ITEM', 'image/item/icon/') + iconNameI) : '',
          stats: null, isMaxPreview: false, skills: [], profiles: [],
          description: zhText(descI)
        });
      }

      return fail('不支持的百科详情类型', 'bad_kind');
    } catch (e) {
      return fail((e && e.message) || e, 'detail_error');
    }
  }

  function getClassName(comp) {
    if (!comp) return '';
    try {
      if (window.cc && window.cc.js && typeof window.cc.js.getClassName === 'function') {
        var n = window.cc.js.getClassName(comp);
        if (n) return String(n);
      }
    } catch (e) {}
    try { if (comp.__classname__) return String(comp.__classname__); } catch (e) {}
    try { if (comp.constructor && comp.constructor.__classname__) return String(comp.constructor.__classname__); } catch (e) {}
    try {
      if (typeof comp.name === 'string') {
        var m = comp.name.match(/<([^>]+)>/);
        if (m) return m[1];
      }
    } catch (e) {}
    return '';
  }

  function locateTarget() {
    try {
      var ctx = getCore();
      if (!ctx.ok) return fail('请先进入游戏主页后再点定位', 'not_ready');
      var found = [];
      var popupRe = /^(?:Simple)?(?:Character|Summon|Equipment)Detail(?:Popup2?|View)$|^Unit(?:Character|Summon|Equipment)FortifyDetailLayer$|^(?:InventoryEquipmentDetailLayer|UnitEquipmentStatusMaxDetailPopup)$/;
      (function walk(node, isRoot) {
        if (!node) return;
        if (!isRoot && node.active === false) return;
        var comps = node._components || [];
        for (var i = 0; i < comps.length; i++) {
          var comp = comps[i];
          if (comp && comp.enabled === false) continue;
          if (!isRoot && node.activeInHierarchy === false) continue;
          var cn = getClassName(comp);
          if (cn && popupRe.test(cn)) found.push({ name: cn, comp: comp });
        }
        var children = node.children || [];
        for (var j = 0; j < children.length; j++) walk(children[j], false);
      })(ctx.scene, true);

      var popups = [];
      for (var p = 0; p < found.length; p++) {
        if (/Popup/i.test(found[p].name)) popups.push(found[p]);
      }
      var candidates = popups.length ? popups : found;
      var targets = {};
      var count = 0;
      var EquipmentUtils = getMod('EquipmentUtils');
      for (var k = 0; k < candidates.length; k++) {
        var name = candidates[k].name;
        var comp2 = candidates[k].comp;
        var kind = name.indexOf('Equipment') >= 0 ? 'equipment'
          : (name.indexOf('Summon') >= 0 ? 'summon' : 'character');
        var getter = kind === 'equipment' ? 'getEquipmentId'
          : (kind === 'summon' ? 'getSummonId' : 'getCharacterId');
        var model = null;
        try { model = comp2._model || null; } catch (e) {}
        if (!model) { try { model = comp2.basicInformation && comp2.basicInformation._icon && comp2.basicInformation._icon._model; } catch (e) {} }
        if (!model) { try { model = comp2._icon && comp2._icon._model; } catch (e) {} }
        if (kind === 'equipment' && !model) {
          try {
            var cd = comp2._equipmentCd || comp2._selectedCd;
            if (cd && EquipmentUtils && typeof EquipmentUtils.getEquipment === 'function') {
              model = EquipmentUtils.getEquipment(cd);
            }
          } catch (e) {}
        }
        var id = 0;
        try { id = Number(safeCall(model && model.userData, getter, 0) || safeCall(model, getter, 0)
          || safeCall(model && model.mainMaster, getter, 0) || 0); } catch (e) {}
        if (id > 0) {
          var key = kind + ':' + id;
          if (!targets[key]) { targets[key] = { kind: kind, id: id }; count++; }
        }
      }
      if (count !== 1) {
        return JSON.stringify({
          ok: false, code: 'no_unique_target',
          message: '请在游戏里单独打开魂友、神器或武器详情后，再点「定位」'
        });
      }
      var keys = Object.keys(targets);
      var target = targets[keys[0]];
      return JSON.stringify({ ok: true, kind: target.kind, id: target.id });
    } catch (e) {
      return fail((e && e.message) || e, 'locate_error');
    }
  }

  window.__hlfGameWiki = {
    v: 1,
    getList: getList,
    getDetail: getDetail,
    locate: locateTarget
  };
})();
