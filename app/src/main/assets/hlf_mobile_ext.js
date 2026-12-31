(function () {
  if (window.__hlfMobileExt) return;
  function scene() {
    try { return cc.director.getScene(); } catch (e) { return null; }
  }
  function walk(root, fn) {
    if (!root) return null;
    const q = [root];
    while (q.length) {
      const n = q.shift();
      if (!n) continue;
      try { if (fn(n)) return n; } catch (e) {}
      if (n.children) for (const c of n.children) q.push(c);
    }
    return null;
  }
  function findActive(name) {
    const s = scene();
    if (!s) return null;
    return walk(s, n => n.name === name && n.activeInHierarchy);
  }
  function findSummonWindow() {
    return findActive('RaidSummonWindow') || findActive('EventRaidEventSummonWindow') || findActive('EventRaidSummonWindow');
  }
  function compOfName(n, name) {
    if (!n) return null;
    try { return n.getComponent(name) || null; } catch (e) { return null; }
  }
  function tapComponent(comp) {
    if (!comp) return 'no_comp';
    if (comp._N$interactable === false) return 'disabled';
    try { const f = comp.getTapEventFunc(); if (typeof f === 'function') { f(); return 'ok'; } } catch (e) {}
    try { if (typeof comp._tapEventFunc === 'function') { comp._tapEventFunc(); return 'ok'; } } catch (e) {}
    return 'fail';
  }
  function labelStrings(node) {
    const out = [];
    walk(node, x => {
      if (!x || !x.activeInHierarchy) return false;
      for (const c of x._components || []) {
        if (c && c.string !== undefined) out.push(String(c.string));
      }
      return false;
    });
    return out;
  }
  function summonState() {
    const win = findSummonWindow();
    if (!win) return { open: false };
    let selectedTab = '';
    const tabs = ['FireTab', 'WaterTab', 'WindTab', 'ThunderTab', 'LightTab', 'DarkTab', 'NoneTab'];
    const tabStates = {};
    for (const t of tabs) {
      let n = null;
      walk(win, x => { if (!n && x.name === t) { n = x; return true; } return false; });
      if (!n) continue;
      let tb = null;
      try { tb = n.getComponent('ToggleButton'); } catch (e) {}
      tabStates[t] = {
        active: !!n.activeInHierarchy,
        selected: !!(tb && tb._isOnToggle),
        interactable: !!(tb && tb._N$interactable !== false)
      };
      if (tb && tb._isOnToggle) selectedTab = t;
    }
    const items = [];
    let idx = 0;
    walk(win, n => {
      if (n.name !== 'RaidSummonListItem' || !n.activeInHierarchy) return false;
      let title = '', diff = '', ap = '', remain = '', total = '', sel = false;
      walk(n, x => {
        if (!x) return false;
        if (x.name === 'TitleName') {
          for (const c of x._components || []) if (c && c.string !== undefined) title = String(c.string);
        }
        if (x.name === 'DifficultySmallSprite') {
          try { const sp = x.getComponent(cc.Sprite); if (sp && sp.spriteFrame && sp.spriteFrame.name) diff = sp.spriteFrame.name; } catch (e) {}
        }
        if (x.name === 'CostAp') {
          walk(x, y => {
            for (const c of y._components || []) {
              if (c && c.string !== undefined && /^\d+$/.test(String(c.string).trim())) ap = String(c.string).trim();
            }
            return false;
          });
        }
        if (x.name === 'CostItemRemainCount') {
          for (const c of x._components || []) if (c && c.string !== undefined) remain = String(c.string);
        }
        if (x.name === 'CostItemTotalCount') {
          for (const c of x._components || []) if (c && c.string !== undefined) total = String(c.string);
        }
        if (x.name === 'SelectPartsNode' && x.activeInHierarchy) sel = true;
        return false;
      });
      items.push({ index: idx++, title: title, difficulty: diff, ap: ap, remain: remain, total: total, selected: sel });
      return false;
    });
    const btn = walk(win, n => n.name === 'SummonButton' ? n : false);
    let btnState = { exists: false, interactable: false };
    if (btn) {
      const cb = compOfName(btn, 'CommonButton');
      btnState = { exists: true, interactable: !!(cb && cb._N$interactable !== false) };
    }
    let sortie = false, cancel = false;
    const pop = findActive('RaidStageDetailPopup');
    if (pop) {
      const sb = walk(pop, n => n.name === 'SortieButton' ? n : false);
      const cb = walk(pop, n => n.name === 'CancelButton' ? n : false);
      if (sb) { const x = compOfName(sb, 'CommonButton'); sortie = !!(x && x._N$interactable !== false); }
      if (cb) { const x = compOfName(cb, 'CommonButton'); cancel = !!(x && x._N$interactable !== false); }
    }
    return { open: true, selectedTab: selectedTab, tabs: tabStates, items: items, summonButton: btnState, confirm: { open: !!pop, sortie: sortie, cancel: cancel } };
  }
  function confirmState() {
    const pop = findActive('RaidStageDetailPopup');
    if (!pop) return { open: false };
    let title = '', difficulty = '', ap = '';
    walk(pop, n => {
      if (!n) return false;
      if (n.name === 'RaidBattleName') { for (const c of n._components || []) if (c && c.string !== undefined) title = String(c.string); }
      if (n.name === 'DifficultyLabel') { for (const c of n._components || []) if (c && c.string !== undefined) difficulty = String(c.string); }
      if (n.name === 'ApCostValue') { for (const c of n._components || []) if (c && c.string !== undefined) ap = String(c.string).replace(/\D/g, ''); }
      return false;
    });
    let sortie = false, cancel = false;
    const sb = walk(pop, n => n.name === 'SortieButton' ? n : false);
    const cb = walk(pop, n => n.name === 'CancelButton' ? n : false);
    if (sb) { const x = compOfName(sb, 'CommonButton'); sortie = !!(x && x._N$interactable !== false); }
    if (cb) { const x = compOfName(cb, 'CommonButton'); cancel = !!(x && x._N$interactable !== false); }
    return { open: true, title: title, difficulty: String(difficulty || '').trim(), ap: ap, sortie: sortie, cancel: cancel };
  }
  function summonTab(tabName) {
    const win = findSummonWindow();
    if (!win) return 'no_win';
    let name = String(tabName || '').trim();
    if (name && !name.endsWith('Tab')) name += 'Tab';
    const tab = walk(win, n => n.name === name ? n : false);
    if (!tab || !tab.activeInHierarchy) return 'no_tab';
    let tb = null;
    try { tb = tab.getComponent('ToggleButton'); } catch (e) {}
    if (!tb) return 'no_comp';
    if (tb._isOnToggle) return 'already';
    return tapComponent(tb);
  }
  function summonItem(titleSub, diffTarget, apTarget) {
    const win = findSummonWindow();
    if (!win) return 'no_win';
    const hits = [];
    walk(win, n => {
      if (n.name !== 'RaidSummonListItem' || !n.activeInHierarchy) return false;
      let title = '', diff = '', ap = '';
      walk(n, x => {
        if (x.name === 'TitleName') { for (const c of x._components || []) if (c && c.string !== undefined) title = String(c.string); }
        if (x.name === 'DifficultySmallSprite') { try { const sp = x.getComponent(cc.Sprite); if (sp && sp.spriteFrame && sp.spriteFrame.name) diff = sp.spriteFrame.name; } catch (e) {} }
        if (x.name === 'CostAp') {
          walk(x, y => {
            for (const c of y._components || []) if (c && c.string !== undefined && /^\d+$/.test(String(c.string).trim())) ap = String(c.string).trim();
            return false;
          });
        }
        return false;
      });
      if (title.indexOf(String(titleSub || '')) >= 0 && diff === String(diffTarget || '') && (!apTarget || ap === String(apTarget))) hits.push(n);
      return false;
    });
    if (!hits.length) return 'no_match';
    if (hits.length > 1) return 'multi:' + hits.length;
    const it = hits[0];
    let how = '';
    try {
      const comp = it.getComponent('RaidSummonListItem');
      if (comp && comp.button) {
        const f = comp.button.getTapEventFunc();
        if (typeof f === 'function') { f(); how = 'item.button'; }
        if (!how && typeof comp.button._tapEventFunc === 'function') { comp.button._tapEventFunc(); how = 'item._tapEventFunc'; }
      }
    } catch (e) {}
    if (!how) {
      const bg = walk(it, n => n.name === 'BackGround' ? n : false);
      if (bg) { const cb = compOfName(bg, 'CommonButton'); if (cb) { try { const f = cb.getTapEventFunc(); if (typeof f === 'function') { f(); how = 'bg'; } } catch (e) {} } }
    }
    return how ? 'ok:' + how : 'no_tap';
  }
  function tapSummonBtn() {
    const win = findSummonWindow();
    if (!win) return 'no_win';
    const btn = walk(win, n => n.name === 'SummonButton' ? n : false);
    if (!btn) return 'no_btn';
    return tapComponent(compOfName(btn, 'CommonButton'));
  }
  function tapConfirm() {
    const pop = findActive('RaidStageDetailPopup');
    if (!pop) return 'no_popup';
    const btn = walk(pop, n => n.name === 'SortieButton' ? n : false);
    if (!btn) return 'no_btn';
    return tapComponent(compOfName(btn, 'CommonButton'));
  }
  function cancelConfirm() {
    const pop = findActive('RaidStageDetailPopup');
    if (!pop) return 'no_popup';
    const btn = walk(pop, n => n.name === 'CancelButton' ? n : false);
    if (!btn) return 'no_btn';
    return tapComponent(compOfName(btn, 'CommonButton'));
  }
  window.__hlfMobileExt = {
    summonState: summonState,
    confirmState: confirmState,
    summonTab: summonTab,
    summonItem: summonItem,
    tapSummonButton: tapSummonBtn,
    tapConfirm: tapConfirm,
    cancelConfirm: cancelConfirm
  };
})();
