/* TukiWatch · Discover + Add Stream interactive demo logic.
   Data comes from window.TUKI_DEMO_DATA in discover-catalog.js (pinned Streamlink 8.6.3 docs). */
(function () {
  'use strict';

  const DATA = window.TUKI_DEMO_DATA;
  const plugins = DATA.plugins;
  const presets = DATA.presets;
  const presetByKey = Object.fromEntries(presets.map(p => [p.key, p]));
  const presetOrder = Object.fromEntries(presets.map((p, i) => [p.key, i]));
  const pluginById = Object.fromEntries(plugins.map(p => [p.id, p]));

  // Only these quick-preset keys map to an actual built-in Streamlink 8.6.3 plugin.
  // youtu-be shares the youtube plugin; instagram, trovo and custom do not map to built-ins.
  const PRESET_TO_PLUGIN = {
    twitch: 'twitch', youtube: 'youtube', 'youtu-be': 'youtube', tiktok: 'tiktok', kick: 'kick',
    facebook: 'facebook', instagram: null, bigo: 'bigo', dailymotion: 'dailymotion', vimeo: 'vimeo',
    steam: 'steam', bilibili: 'bilibili', huya: 'huya', picarto: 'picarto', trovo: null,
    vk: 'vk', dlive: 'dlive', goodgame: 'goodgame', abematv: 'abematv', aloula: 'aloula',
    custom: null,
  };

  // Mirrors stream_engine.py extract_platform_from_url() for the demo preview card.
  const PY_PLATFORM_DOMAINS = {
    'twitch.tv': 'twitch', 'youtube.com': 'youtube', 'youtu.be': 'youtube', 'kick.com': 'kick',
    'facebook.com': 'facebook', 'instagram.com': 'instagram', 'tiktok.com': 'tiktok', 'bigo.tv': 'bigo',
    'dailymotion.com': 'dailymotion', 'vimeo.com': 'vimeo', 'steamcommunity.com': 'steam',
    'bilibili.com': 'bilibili', 'huya.com': 'huya', 'picarto.tv': 'picarto', 'trovo.live': 'trovo',
    'vk.com': 'vk', 'dlive.tv': 'dlive', 'goodgame.ru': 'goodgame', 'abema.tv': 'abematv', 'aloula.sa': 'aloula',
  };

  const FILTERS = [
    { key: 'all', label: 'All', heading: 'All supported sites', test: () => true },
    { key: 'live', label: 'Live', heading: 'Live sites', test: p => p.types.includes('live') },
    { key: 'vod', label: 'VOD', heading: 'VOD sites', test: p => p.types.includes('vod') },
    { key: 'nosignin', label: 'No sign-in', heading: 'No sign-in required', test: p => !p.account },
    { key: 'regional', label: 'Regional', heading: 'Regional sites', test: p => !!p.region },
    { key: 'browser', label: 'Browser req.', heading: 'Browser-required sites', test: p => !!p.browser },
  ];
  const filterByKey = Object.fromEntries(FILTERS.map(f => [f.key, f]));

  const $ = id => document.getElementById(id);
  const els = {
    discoverSearch: $('discoverSearch'), discoverClear: $('discoverClear'), discoverChips: $('discoverChips'),
    resultHeading: $('resultHeading'), resultCount: $('resultCount'), discoverList: $('discoverList'),
    sheetScrim: $('sheetScrim'), siteSheet: $('siteSheet'), discoverBack: $('discoverBack'),
    addInput: $('addInput'), addClear: $('addClear'), addCaption: $('addCaption'), addFieldHelp: $('addFieldHelp'),
    addConstraint: $('addConstraint'), targetUrlCard: $('targetUrlCard'), targetUrlText: $('targetUrlText'),
    previewBtn: $('previewBtn'), previewSpinner: $('previewSpinner'), previewBtnLabel: $('previewBtnLabel'),
    saveBtn: $('saveBtn'), statusLine: $('statusLine'), previewArea: $('previewArea'),
    platIcon: $('platIcon'), platLabel: $('platLabel'), platName: $('platName'), changePill: $('changePill'),
    openPickerBtn: $('openPickerBtn'), openDiscoverBtn: $('openDiscoverBtn'),
    pickerScrim: $('pickerScrim'), pickerDialog: $('pickerDialog'), pickerSearch: $('pickerSearch'),
    pickerClear: $('pickerClear'), pickerList: $('pickerList'), pickerCancel: $('pickerCancel'),
    pickerDiscoverLink: $('pickerDiscoverLink'), demoSnackbar: $('demoSnackbar'),
    inspectorTitle: $('inspectorTitle'), selectionSummary: $('selectionSummary'),
    discoverColumn: $('discoverColumn'), addColumn: $('addColumn'), discoverPhone: $('discoverPhone'), addPhone: $('addPhone'),
    resetDemo: $('resetDemo'), addScroll: $('addScroll'), discoverApp: $('discoverApp'), addApp: $('addApp'),
  };

  let previewTimer = null;
  let snackbarTimer = null;
  let flashTimers = { discover: null, add: null };

  const DEFAULT_STATE = () => ({
    filter: 'all', query: '', sheetSiteId: null,
    presetKey: 'twitch', siteId: 'twitch', mode: 'preset', input: 'ninja',
    savedUrl: null, preview: null, statusMessage: null, resolving: false,
    pickerOpen: false, pickerQuery: '', scenario: 'twitch',
  });
  let state = DEFAULT_STATE();

  /* ---------------- Helpers ---------------- */
  function esc(value) {
    return String(value ?? '').replace(/[&<>"']/g, ch => ({
      '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;',
    })[ch]);
  }

  function hexToRgb(hex) {
    const h = hex.replace('#', '');
    const full = h.length === 3 ? h.split('').map(c => c + c).join('') : h;
    const n = parseInt(full, 16);
    return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
  }

  function mixHex(hex, target, amount) {
    const [r1, g1, b1] = hexToRgb(hex);
    const [r2, g2, b2] = hexToRgb(target);
    const toHex = v => Math.round(v).toString(16).padStart(2, '0');
    return '#' + toHex(r1 + (r2 - r1) * amount) + toHex(g1 + (g2 - g1) * amount) + toHex(b1 + (b2 - b1) * amount);
  }

  function accentStyle(hex) {
    const [r, g, b] = hexToRgb(hex);
    const lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
    const ink = lum < 0.34 ? mixHex(hex, '#FFFFFF', 0.55) : hex;
    return `--accent-bg:rgba(${r},${g},${b},0.15);--accent-border:rgba(${r},${g},${b},0.30);--accent-ink:${ink};`;
  }

  function initials(name) {
    const cleaned = String(name).replace(/[()]/g, ' ').trim();
    const glyph = /[0-9A-Za-z\u00C0-\u024F\u4E00-\u9FFF]/;
    const words = cleaned.split(/[\s/]+/).filter(w => [...w].some(ch => glyph.test(ch)));
    if (words.length >= 2) {
      const a = [...words[0]].find(ch => glyph.test(ch)) || '';
      const b = [...words[1]].find(ch => glyph.test(ch)) || '';
      return (a + b).toUpperCase() || '?';
    }
    const letters = [...(words[0] || cleaned)].filter(ch => glyph.test(ch));
    return (letters.slice(0, 2).join('') || '?').toUpperCase();
  }

  function monogramHTML(accent, name, extraClass) {
    return `<span class="monogram ${extraClass || ''}" style="${accentStyle(accent)}">${esc(initials(name))}</span>`;
  }

  function accentForPreset(key) {
    return DATA.accentByPreset[key] || '#B18CFF';
  }

  function typesPills(p) {
    const out = [];
    if (p.types.includes('live')) out.push('<span class="pill pill-live">Live</span>');
    if (p.types.includes('vod')) out.push('<span class="pill pill-vod">VOD</span>');
    return out.join('');
  }

  function typesInline(p) {
    return p.types.map(t => `<span class="type-${t}">${t === 'live' ? 'Live' : 'VOD'}</span>`).join(' + ');
  }

  function sampleUrlForSite(site) {
    const first = site.urls[0];
    return 'https://' + first + (first.includes('/') ? '' : '/');
  }

  function flashPhone(which) {
    const phone = which === 'discover' ? els.discoverPhone : els.addPhone;
    if (!phone) return;
    phone.classList.remove('is-flash');
    // restart animation
    void phone.offsetWidth;
    phone.classList.add('is-flash');
    clearTimeout(flashTimers[which]);
    flashTimers[which] = setTimeout(() => phone.classList.remove('is-flash'), 900);
  }

  function scrollColumnIntoViewIfNeeded(el) {
    const rect = el.getBoundingClientRect();
    if (rect.top < 0 || rect.bottom > window.innerHeight) {
      el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }

  function extractPlatformFromUrl(url) {
    try {
      let domain = new URL(url).host.toLowerCase().replace(/^www\./, '');
      for (const [suffix, platform] of Object.entries(PY_PLATFORM_DOMAINS)) {
        if (domain.includes(suffix)) return platform;
      }
      const name = domain.split('.')[0];
      return name || 'unknown';
    } catch (e) {
      return 'unknown';
    }
  }

  /* ---------------- Discover rendering ---------------- */
  function matchesQuery(p, query) {
    if (!query) return true;
    const haystack = [p.name, p.id, ...p.urls, p.description, p.region || '', ...p.types].join(' ').toLowerCase();
    return query.split(/\s+/).filter(Boolean).every(token => haystack.includes(token));
  }

  function rowHTML(p, extraClass) {
    const badges = [];
    if (p.browser) badges.push('<span class="mini-badge">Browser</span>');
    if (p.account) badges.push('<span class="mini-badge">Sign-in</span>');
    const domainMeta = p.urls[0] + (p.urls.length > 1 ? ` +${p.urls.length - 1}` : '');
    const metaTitle = `${p.urls.join(', ')} · ${p.types.join(' + ')}${p.region ? ' · ' + p.region : ''}`;
    return `<button class="site-row ${extraClass || ''}" data-id="${esc(p.id)}" type="button" title="${esc(metaTitle)}">
      ${monogramHTML(p.accent, p.name)}
      <span class="site-main">
        <span class="site-name-line"><span class="site-name">${esc(p.name)}</span>${badges.join('')}</span>
        <span class="site-meta">
          <span class="site-domain">${esc(domainMeta)}</span>
          <span class="sep">·</span>${typesInline(p)}
          ${p.region ? `<span class="sep">·</span><span class="site-region">${esc(p.region)}</span>` : ''}
        </span>
      </span>
      <svg class="icon site-chevron" aria-hidden="true"><use href="#i-chevron"></use></svg>
    </button>`;
  }

  function renderDiscover() {
    const query = state.query.trim().toLowerCase();
    const filter = filterByKey[state.filter] || FILTERS[0];
    const filtered = plugins.filter(p => filter.test(p) && matchesQuery(p, query));

    els.discoverSearch.value = state.query;
    els.discoverClear.hidden = state.query.length === 0;

    els.discoverChips.innerHTML = FILTERS.map(f => {
      const count = plugins.filter(f.test).length;
      const selected = state.filter === f.key;
      return `<button class="filter-chip ${selected ? 'is-selected' : ''}" data-filter="${f.key}" type="button" aria-pressed="${selected}">${esc(f.label)}<span class="chip-count">${count}</span></button>`;
    }).join('');

    if (query) {
      els.resultHeading.textContent = `Matches for “${state.query.trim()}”`;
      els.resultCount.textContent = `${filtered.length} of ${plugins.length} sites`;
    } else if (state.filter !== 'all') {
      els.resultHeading.textContent = filter.heading;
      els.resultCount.textContent = `${filtered.length} of ${plugins.length} sites`;
    } else {
      els.resultHeading.textContent = 'All supported sites';
      els.resultCount.textContent = `${plugins.length} sites`;
    }

    if (filtered.length === 0) {
      els.discoverList.innerHTML = `<div class="empty-state">
        <div class="empty-icon"><svg class="icon"><use href="#i-search"></use></svg></div>
        <h4>No matching sites</h4>
        <p>Nothing in the Streamlink 8.6.3 catalog matches this search and filter. Try a site name, plugin id or domain like <code>twitch.tv</code>.</p>
        <button class="btn primary" id="clearDiscoverFilters" type="button">Clear search &amp; filters</button>
      </div>`;
      return;
    }

    const isDefaultView = !query && state.filter === 'all';
    if (isDefaultView) {
      const quick = plugins
        .filter(p => p.curatedPreset)
        .sort((a, b) => (presetOrder[a.curatedPreset] ?? 99) - (presetOrder[b.curatedPreset] ?? 99));
      const rest = plugins
        .filter(p => !p.curatedPreset)
        .sort((a, b) => a.name.localeCompare(b.name, 'en', { sensitivity: 'base' }));
      els.discoverList.innerHTML = `
        <div class="list-section">
          <div class="list-section-head"><span>Quick setup</span><span>${quick.length} with channel templates</span></div>
          ${quick.map(p => rowHTML(p)).join('')}
        </div>
        <div class="list-section">
          <div class="list-section-head"><span>All supported sites</span><span>${rest.length} more · A–Z</span></div>
          ${rest.map(p => rowHTML(p)).join('')}
        </div>`;
    } else {
      const sorted = [...filtered].sort((a, b) => a.name.localeCompare(b.name, 'en', { sensitivity: 'base' }));
      const label = query ? `Matches · ${sorted.length}` : `${filter.label} · ${sorted.length}`;
      els.discoverList.innerHTML = `
        <div class="list-section">
          <div class="list-section-head"><span>${esc(label)}</span><span>${sorted.length} of ${plugins.length}</span></div>
          ${sorted.map(p => rowHTML(p)).join('')}
        </div>`;
    }
  }

  function openSheet(id) {
    const site = pluginById[id];
    if (!site) return;
    state.sheetSiteId = id;
    renderSheet(site);
    els.sheetScrim.classList.add('is-open');
    els.siteSheet.classList.add('is-open');
    els.siteSheet.setAttribute('aria-hidden', 'false');
    els.siteSheet.scrollTop = 0;
  }

  function closeSheet() {
    state.sheetSiteId = null;
    els.sheetScrim.classList.remove('is-open');
    els.siteSheet.classList.remove('is-open');
    els.siteSheet.setAttribute('aria-hidden', 'true');
  }

  function renderSheet(site) {
    const pills = [];
    if (site.curatedPreset) pills.push('<span class="pill pill-quick">Quick setup preset</span>');
    pills.push(typesPills(site));
    if (site.region) pills.push(`<span class="pill">${esc(site.region)}</span>`);
    if (site.browser) pills.push('<span class="pill pill-warn">Browser required</span>');
    if (site.account) pills.push('<span class="pill pill-warn">Sign-in</span>');

    const callouts = [];
    if (site.browser) {
      callouts.push(`<div class="sheet-callout warn"><svg class="icon" aria-hidden="true"><use href="#i-warn"></use></svg><div><strong>Browser required</strong>${esc(site.browser)}</div></div>`);
    }
    if (site.account) {
      callouts.push(`<div class="sheet-callout warn"><svg class="icon" aria-hidden="true"><use href="#i-warn"></use></svg><div><strong>Account / sign-in</strong>${esc(site.account)}</div></div>`);
    }
    if (site.region) {
      callouts.push(`<div class="sheet-callout info"><svg class="icon" aria-hidden="true"><use href="#i-globe"></use></svg><div><strong>Region</strong>${esc(site.region)}</div></div>`);
    }

    let handoff;
    if (site.curatedPreset) {
      const preset = presetByKey[site.curatedPreset];
      handoff = `<strong>In Add Stream · quick preset</strong>Opens preset mode with template <code>${esc(preset.urlTemplate)}</code>. The existing identifier field, Target URL card and preview behavior stay unchanged.`;
    } else {
      handoff = `<strong>In Add Stream · URL-only</strong>No template is invented. Add shows <code>${esc(site.name)} page URL</code>; paste a page link from one of the supported domains and Preview resolves it with Streamlink's <code>${esc(site.id)}</code> plugin.`;
    }

    const notesHTML = site.notes.length
      ? `<div class="sheet-section"><h4>Streamlink notes</h4><ul class="notes-list">${site.notes.map(n => `<li>${esc(n)}</li>`).join('')}</ul></div>`
      : '';
    const argsHTML = site.arguments.length
      ? `<div class="sheet-section"><h4>Streamlink CLI plugin options</h4><div class="token-wrap">${site.arguments.map(a => `<span class="token">${esc(a)}</span>`).join('')}</div><p class="sheet-meta-line" style="margin-top:5px">Reference only — TukiWatch does not expose plugin options UI in v1.</p></div>`
      : '';
    const metaHTML = site.metadata.length
      ? `<div class="sheet-section"><h4>Streamlink metadata fields</h4><p class="sheet-meta-line">${esc(site.metadata.join(', '))}</p></div>`
      : '';

    els.siteSheet.innerHTML = `
      <div class="sheet-handle"></div>
      <div class="sheet-head">
        ${monogramHTML(site.accent, site.name, 'mono-lg')}
        <div class="sheet-head-text">
          <h3>${esc(site.name)}</h3>
          <p class="plugin-id">Streamlink plugin id · <code>${esc(site.id)}</code></p>
        </div>
        <button class="icon-btn" id="sheetClose" type="button" aria-label="Close site details">
          <svg class="icon"><use href="#i-close"></use></svg>
        </button>
      </div>
      <p class="sheet-desc">${esc(site.description)}</p>
      <div class="tag-row">${pills.join('')}</div>
      ${callouts.join('')}
      <div class="sheet-section">
        <h4>Supported URL${site.urls.length > 1 ? 's' : ''}</h4>
        <div class="domain-chips">${site.urls.map(u => `<span class="domain-chip">${esc(u)}</span>`).join('')}</div>
      </div>
      ${notesHTML}
      ${argsHTML}
      ${metaHTML}
      <div class="handoff-box">${handoff}</div>
      <div class="sheet-actions">
        <button class="btn primary full" id="useSiteBtn" data-id="${esc(site.id)}" type="button">Use this site in Add Stream →</button>
        <button class="btn ghost full" id="closeSheetBtn" type="button">Back to results</button>
      </div>`;
  }

  /* ---------------- Add Stream rendering ---------------- */
  function contextSiteForAdd() {
    if (state.mode === 'urltail') return pluginById[state.siteId] || null;
    if (state.mode === 'preset') {
      const pid = PRESET_TO_PLUGIN[state.presetKey];
      return pid ? pluginById[pid] : null;
    }
    return null;
  }

  function computeAddView() {
    const preset = state.mode === 'preset' ? presetByKey[state.presetKey] : null;
    const site = state.mode === 'urltail' ? pluginById[state.siteId] : contextSiteForAdd();
    const trimmed = state.input.trim();
    let resolvedUrl = '';
    let helper = '';
    let helperClass = '';
    let targetVisible = false;

    if (state.mode === 'preset' && preset) {
      if (trimmed) {
        if (trimmed.startsWith('http://') || trimmed.startsWith('https://')) {
          resolvedUrl = trimmed;
        } else if (preset.key === 'youtube' && !trimmed.startsWith('@') && !trimmed.includes('/') && !trimmed.includes('?')) {
          resolvedUrl = preset.urlTemplate.replace('{identifier}', '@' + trimmed);
        } else {
          resolvedUrl = preset.urlTemplate.replace('{identifier}', trimmed.replace(/^@/, ''));
        }
      }
      targetVisible = resolvedUrl !== '' && preset.key !== 'custom';
      if (preset.key === 'custom') {
        helper = 'Direct stream URL (HLS/DASH) or a page URL. The engine resolves it through Streamlink.';
      }
    } else if (state.mode === 'urltail' && site) {
      const domains = site.urls.join(', ');
      if (!trimmed) {
        helper = `Paste the full page URL from one of: ${domains}.`;
      } else if (trimmed.startsWith('http://') || trimmed.startsWith('https://')) {
        resolvedUrl = trimmed;
        let host = null;
        try { host = new URL(trimmed).host.toLowerCase(); } catch (e) { host = null; }
        const matched = host ? site.urls.find(d => {
          const base = d.split('/')[0].toLowerCase();
          return host === base || host.endsWith('.' + base);
        }) : null;
        if (matched) {
          helper = `Host matches ${matched}. Streamlink resolves this page with the ${site.id} plugin.`;
          helperClass = 'is-good';
        } else if (host) {
          helper = `Host ${host} is not listed for ${site.name}. You can still preview it, or choose Custom URL.`;
          helperClass = 'is-warn';
        } else {
          helper = `Supported domains: ${domains}.`;
        }
      } else {
        resolvedUrl = '';
        helper = `Enter a full URL starting with https:// (or http://). Supported domains: ${domains}.`;
        helperClass = 'is-error';
      }
      targetVisible = false;
    }
    return { preset, site, trimmed, resolvedUrl, helper, helperClass, targetVisible };
  }

  function constraintHTML(site) {
    if (!site) return '';
    const out = [];
    if (site.browser) {
      out.push(`<div class="callout warn"><svg class="icon" aria-hidden="true"><use href="#i-warn"></use></svg><div><strong>Browser required</strong>${esc(site.browser)}</div></div>`);
    }
    if (site.account) {
      out.push(`<div class="callout warn"><svg class="icon" aria-hidden="true"><use href="#i-warn"></use></svg><div><strong>Sign-in</strong>${esc(site.account)}</div></div>`);
    }
    if (site.region) {
      out.push(`<div class="callout info"><svg class="icon" aria-hidden="true"><use href="#i-globe"></use></svg><div><strong>Region</strong>${esc(site.region)}</div></div>`);
    }
    return out.join('');
  }

  function renderAdd() {
    const view = computeAddView();
    const preset = view.preset;
    const site = view.site;
    const contextSite = contextSiteForAdd();

    // Selector card header row
    if (state.mode === 'preset' && preset) {
      const accent = accentForPreset(preset.key);
      els.platIcon.className = 'platform-dot';
      els.platIcon.style.cssText = `--dot:${accent};`;
      els.platIcon.textContent = '';
      els.platLabel.textContent = 'Platform';
      els.platName.textContent = preset.name;
      els.changePill.textContent = 'Change (20) ▾';
    } else if (state.mode === 'urltail' && site) {
      els.platIcon.className = 'monogram mono-sm';
      els.platIcon.style.cssText = accentStyle(site.accent);
      els.platIcon.textContent = initials(site.name);
      els.platLabel.textContent = 'Site · URL-only';
      els.platName.textContent = site.name;
      els.changePill.textContent = 'Change ▾';
    }

    // Constraint callouts from catalog metadata
    els.addConstraint.innerHTML = constraintHTML(contextSite);

    // Input caption / placeholder
    let caption, placeholder;
    if (state.mode === 'preset' && preset) {
      caption = preset.key === 'custom' ? 'Stream URL' : `${preset.name} Channel / Identifier`;
      placeholder = preset.placeholder;
    } else if (state.mode === 'urltail' && site) {
      caption = `${site.name} page URL`;
      placeholder = `Paste a link from ${site.urls[0]}`;
    } else {
      caption = 'Stream URL';
      placeholder = '';
    }
    els.addCaption.textContent = caption;
    els.addInput.placeholder = placeholder;
    if (els.addInput.value !== state.input) els.addInput.value = state.input;
    els.addClear.hidden = state.input.length === 0;

    // Helper line (URL-only mode + custom hint)
    if (view.helper) {
      els.addFieldHelp.hidden = false;
      els.addFieldHelp.textContent = view.helper;
      els.addFieldHelp.className = 'field-help ' + view.helperClass;
    } else {
      els.addFieldHelp.hidden = true;
      els.addFieldHelp.textContent = '';
      els.addFieldHelp.className = 'field-help';
    }

    // Target URL card
    els.targetUrlCard.hidden = !view.targetVisible;
    els.targetUrlText.textContent = view.resolvedUrl;

    // Action buttons
    const disabled = !view.resolvedUrl || state.resolving;
    els.previewBtn.disabled = disabled;
    els.saveBtn.disabled = disabled;
    els.previewBtnLabel.textContent = state.resolving ? 'Resolving…' : 'Preview Stream';
    els.previewSpinner.hidden = !state.resolving;
    const isSaved = !!view.resolvedUrl && state.savedUrl === view.resolvedUrl;
    els.saveBtn.textContent = isSaved ? '★ Saved' : '+ Add';

    // Status line
    if (state.statusMessage) {
      els.statusLine.hidden = false;
      els.statusLine.textContent = state.statusMessage;
    } else {
      els.statusLine.hidden = true;
      els.statusLine.textContent = '';
    }

    // Preview result (simulated shape of EngineResult → StreamMetadataCard)
    if (!state.preview) {
      els.previewArea.innerHTML = '';
    } else {
      const p = state.preview;
      const fullSaved = state.savedUrl === p.originalUrl;
      const details = [p.category, p.streamTypes.join(' + ')].filter(Boolean).join(' · ');
      const catalogSite = contextSiteForAdd();
      const platformCaveat = catalogSite && catalogSite.id !== p.platform
        ? ` The platform tag <code>${esc(p.platform)}</code> mirrors today's URL-derived <code>EngineResult.platform</code>; the catalog plugin id is <code>${esc(catalogSite.id)}</code>.`
        : '';
      els.previewArea.innerHTML = `
        <p class="preview-heading">Preview Result</p>
        <p class="preview-note">Simulated result for this demo — the app calls <code>resolveDetails(url, "{}", "all")</code> and renders <code>StreamMetadataCard</code> / <code>StreamErrorCard</code>.${platformCaveat}</p>
        <div class="metadata-card">
          <div class="meta-top">
            <span class="status-pill live">LIVE</span>
            <span class="platform-tag">${esc(p.platform)}</span>
          </div>
          <p class="meta-title">${esc(p.title)}</p>
          <p class="meta-sub">by ${esc(p.author)}</p>
          <p class="meta-details">${esc(details)}</p>
        </div>
        <div class="preview-actions">
          <button class="btn primary" id="previewSaveBtn" type="button">${fullSaved ? '★ Saved in My List' : '+ Save to My List'}</button>
          ${p.directPlayable ? '<button class="btn outline" id="playNowBtn" type="button">Play Now</button>' : ''}
        </div>`;
    }

    renderInspector(view);
  }

  function buildSimulatedPreview(view) {
    const siteOrPreset = view.site || (view.preset ? pluginById[PRESET_TO_PLUGIN[view.preset.key]] : null);
    const siteName = siteOrPreset ? siteOrPreset.name : (view.preset ? view.preset.name : 'Custom URL');
    let author = 'demo_author';
    try {
      const parsed = new URL(view.resolvedUrl);
      const segs = parsed.pathname.split('/').filter(Boolean);
      if (segs.length) author = decodeURIComponent(segs[segs.length - 1]).replace(/^@/, '');
      else author = 'demo_channel';
    } catch (e) { /* keep demo_author */ }
    return {
      status: 'online',
      originalUrl: view.resolvedUrl,
      platform: extractPlatformFromUrl(view.resolvedUrl),
      title: `Demo preview · ${siteName}`,
      author,
      category: 'Demo category',
      streamTypes: ['HLS'],
      viewerCount: null,
      directPlayable: true,
    };
  }

  /* ---------------- Inspector ---------------- */
  function renderInspector(view) {
    if (!view) view = computeAddView();
    const mode = state.mode;

    if (mode === 'preset' && view.preset) {
      const preset = view.preset;
      const site = contextSiteForAdd();
      if (preset.key === 'custom') {
        els.inspectorTitle.textContent = 'Custom URL · direct';
        els.selectionSummary.innerHTML = inspectorCard({
          name: 'Custom URL',
          id: 'custom',
          mode: 'Quick preset · raw URL',
          rows: [
            ['Template', 'None — raw input used as the target URL'],
            ['Input demo', `<code>${esc(state.input)}</code> (real app starts empty)`],
            ['Target card', 'Hidden (same as today)'],
            ['Constraint', 'None'],
            ['Behavior', 'Existing engine resolves the URL; no Discover site is selected.'],
          ],
        });
        return;
      }
      els.inspectorTitle.textContent = `${preset.name} · quick preset`;
      const rows = [];
      rows.push(['Template', `<code>${esc(preset.urlTemplate)}</code>`]);
      if (site) {
        rows.push(['Catalog plugin', `<code>${esc(site.id)}</code> · ${site.curatedPreset === preset.key ? 'matched built-in' : 'shared by youtu.be template'}`]);
        rows.push(['Domains', esc(site.urls.join(', '))]);
        rows.push(['Types', site.types.join(' + ')]);
        const constraints = [];
        if (site.browser) constraints.push(`Browser required — ${esc(site.browser)}`);
        if (site.account) constraints.push(`Sign-in — ${esc(site.account)}`);
        if (site.region) constraints.push(`Region — ${esc(site.region)}`);
        rows.push(['Constraints', constraints.length ? constraints.join('<br>') : 'None listed']);
        rows.push(['Handoff', `Active tab ADD, preset key <code>${esc(preset.key)}</code>, template mode unchanged.`]);
      } else {
        rows.push(['Catalog plugin', `<code>${esc(preset.key)}</code> is not a built-in Streamlink 8.6.3 plugin. It stays as an app quick preset (legacy/unmapped).`]);
        rows.push(['Domains', 'From existing preset template only']);
        rows.push(['Constraints', 'None in catalog']);
        rows.push(['Handoff', `Active tab ADD, preset key <code>${esc(preset.key)}</code>; no Discover metadata.`]);
      }
      rows.push(['Target card', view.targetVisible ? 'Shown — existing behavior' : 'Hidden']);
      els.selectionSummary.innerHTML = inspectorCard({
        name: preset.name,
        id: site ? site.id : preset.key,
        mode: site ? 'Quick preset · template mode' : 'Quick preset only',
        rows,
      });
      return;
    }

    if (mode === 'urltail' && view.site) {
      const site = view.site;
      els.inspectorTitle.textContent = `${site.name} · URL-only`;
      const constraints = [];
      if (site.browser) constraints.push(`Browser required — ${esc(site.browser)}`);
      if (site.account) constraints.push(`Sign-in — ${esc(site.account)}`);
      if (site.region) constraints.push(`Region — ${esc(site.region)}`);
      if (!constraints.length) constraints.push('None listed');
      const rows = [
        ['Mode', 'Catalog site · not one of the 20 quick presets'],
        ['Template', 'None — Add shows a URL-only page field'],
        ['Domains', esc(site.urls.join(', '))],
        ['Types', site.types.join(' + ')],
        ['Constraints', constraints.join('<br>')],
        ['Input demo', `<code>${esc(state.input)}</code> (real app starts empty)`],
        ['Handoff', `Closes Discover, sets <code>activeTab = ADD</code>, passes site id <code>${esc(site.id)}</code>, clears previous <code>previewResult</code>.`],
        ['Preview', 'Existing <code>resolveDetails(url)</code> flow; <code>Target URL</code> card hidden.'],
      ];
      const modeLabel = site.types.includes('live') && site.types.includes('vod')
        ? 'Catalog site · URL-only'
        : (site.types.includes('vod') ? 'Catalog site · VOD-only' : 'Catalog site · Live-only');
      els.selectionSummary.innerHTML = inspectorCard({
        name: site.name, id: site.id, mode: modeLabel, rows,
      });
      return;
    }

    els.inspectorTitle.textContent = 'No site selected';
    els.selectionSummary.innerHTML = '<p class="small-note">Choose a site in Discover.</p>';
  }

  function inspectorCard({ name, id, mode, rows }) {
    return `
      <div class="sel-title"><span class="sel-name">${esc(name)}</span><code class="sel-id">${esc(id)}</code></div>
      <div class="tag-row" style="margin-top:7px"><span class="pill pill-quick">${esc(mode)}</span></div>
      <dl class="sel-list">
        ${rows.map(([label, value]) => `<div class="sel-row"><dt>${esc(label)}</dt><dd>${value}</dd></div>`).join('')}
      </dl>`;
  }

  /* ---------------- Actions ---------------- */
  function resetComputedState() {
    clearTimeout(previewTimer);
    state.preview = null;
    state.savedUrl = null;
    state.statusMessage = null;
    state.resolving = false;
  }

  function hideSnackbar() {
    clearTimeout(snackbarTimer);
    els.demoSnackbar.hidden = true;
  }

  function showSnackbar(text) {
    els.demoSnackbar.textContent = text;
    els.demoSnackbar.hidden = false;
    clearTimeout(snackbarTimer);
    snackbarTimer = setTimeout(() => { els.demoSnackbar.hidden = true; }, 2200);
  }

  function useSiteInAdd(id) {
    const site = pluginById[id];
    if (!site) return;
    state.siteId = id;
    if (site.curatedPreset) {
      state.mode = 'preset';
      state.presetKey = site.curatedPreset;
      state.input = presetByKey[site.curatedPreset].sample || '';
    } else {
      state.mode = 'urltail';
      state.presetKey = null;
      state.input = sampleUrlForSite(site);
    }
    state.scenario = null;
    markScenario(null);
    resetComputedState();
    hideSnackbar();
    closeSheet();
    els.addInput.value = state.input;
    renderAdd();
    flashPhone('add');
    scrollColumnIntoViewIfNeeded(els.addColumn);
    els.addScroll.scrollTop = 0;
  }

  function selectPresetFromPicker(key) {
    const preset = presetByKey[key];
    if (!preset) return;
    state.mode = 'preset';
    state.presetKey = key;
    state.siteId = PRESET_TO_PLUGIN[key] || null;
    state.input = preset.sample || '';
    state.scenario = null;
    markScenario(null);
    resetComputedState();
    hideSnackbar();
    closePicker();
    els.addInput.value = state.input;
    renderAdd();
    flashPhone('add');
    els.addScroll.scrollTop = 0;
  }

  function onPreviewClick() {
    const view = computeAddView();
    if (!view.resolvedUrl || state.resolving) return;
    state.resolving = true;
    state.statusMessage = null;
    renderAdd();
    clearTimeout(previewTimer);
    previewTimer = setTimeout(() => {
      state.resolving = false;
      state.preview = buildSimulatedPreview(view);
      renderAdd();
    }, 620);
  }

  function saveCurrent() {
    const view = computeAddView();
    if (!view.resolvedUrl || state.resolving) return;
    state.savedUrl = view.resolvedUrl;
    state.statusMessage = 'Saved to My List (demo)';
    renderAdd();
    showSnackbar('Saved to My List');
  }

  /* ---------------- Picker ---------------- */
  function openPicker() {
    state.pickerOpen = true;
    state.pickerQuery = '';
    els.pickerSearch.value = '';
    renderPicker();
    els.pickerDialog.hidden = false;
    els.pickerScrim.hidden = false;
    setTimeout(() => els.pickerSearch.focus(), 0);
  }

  function closePicker() {
    state.pickerOpen = false;
    els.pickerDialog.hidden = true;
    els.pickerScrim.hidden = true;
  }

  function renderPicker() {
    const q = state.pickerQuery.trim().toLowerCase();
    const list = presets.filter(p => !q || p.name.toLowerCase().includes(q) || p.key.toLowerCase().includes(q));
    els.pickerClear.hidden = state.pickerQuery.length === 0;
    els.pickerSearch.value = state.pickerQuery;
    if (!list.length) {
      els.pickerList.innerHTML = `<div class="picker-empty">No presets match “${esc(state.pickerQuery)}”.</div>`;
      return;
    }
    els.pickerList.innerHTML = list.map(p => {
      const selected = state.mode === 'preset' && state.presetKey === p.key;
      const accent = accentForPreset(p.key);
      return `<button class="picker-row ${selected ? 'is-selected' : ''}" data-preset="${esc(p.key)}" type="button">
        <span class="picker-dot" style="--dot:${accent}"></span>
        <span class="picker-text">
          <span class="picker-name">${esc(p.name)}</span>
          <span class="picker-placeholder">${esc(p.placeholder)}</span>
        </span>
        ${selected ? '<span class="picker-check">✓</span>' : ''}
      </button>`;
    }).join('');
  }

  function focusDiscover() {
    closePicker();
    closeSheet();
    state.query = '';
    state.filter = 'all';
    els.discoverSearch.value = '';
    renderDiscover();
    els.discoverList.scrollTop = 0;
    markScenario(null);
    flashPhone('discover');
    scrollColumnIntoViewIfNeeded(els.discoverColumn);
  }

  function focusDiscoverOnSite(id, flash) {
    state.query = '';
    state.filter = 'all';
    els.discoverSearch.value = '';
    closeSheet();
    closePicker();
    renderDiscover();
    const row = els.discoverList.querySelector(`.site-row[data-id="${id}"]`);
    if (row) {
      row.scrollIntoView({ block: 'center', behavior: 'smooth' });
      if (flash !== false) {
        row.classList.remove('flash');
        void row.offsetWidth;
        row.classList.add('flash');
      }
    }
  }

  function focusAdd() {
    closeSheet();
    closePicker();
    flashPhone('add');
    scrollColumnIntoViewIfNeeded(els.addColumn);
  }

  /* ---------------- Scenarios ---------------- */
  function markScenario(name) {
    document.querySelectorAll('.scenario-btn[data-scenario]').forEach(btn => {
      const active = btn.dataset.scenario === name;
      btn.classList.toggle('is-active', active);
      btn.classList.toggle('is-default', active && name === 'twitch');
      btn.setAttribute('aria-pressed', active ? 'true' : 'false');
    });
  }

  function applyScenario(name) {
    clearTimeout(previewTimer);
    hideSnackbar();
    closePicker();
    closeSheet();
    state = DEFAULT_STATE();
    state.scenario = name;
    els.addInput.value = state.input;
    els.discoverSearch.value = '';
    els.pickerSearch.value = '';
    els.addScroll.scrollTop = 0;

    if (name === 'twitch') {
      state.presetKey = 'twitch'; state.siteId = 'twitch'; state.mode = 'preset'; state.input = 'ninja';
    } else if (name === 'ard') {
      state.mode = 'urltail'; state.presetKey = null; state.siteId = 'ard_mediathek';
      state.input = sampleUrlForSite(pluginById['ard_mediathek']);
    } else if (name === 'kick') {
      state.mode = 'preset'; state.presetKey = 'kick'; state.siteId = 'kick'; state.input = 'xqc';
    } else if (name === 'clubbingtv') {
      state.mode = 'urltail'; state.presetKey = null; state.siteId = 'clubbingtv';
      state.input = sampleUrlForSite(pluginById['clubbingtv']);
    } else if (name === 'googledrive') {
      state.mode = 'urltail'; state.presetKey = null; state.siteId = 'googledrive';
      state.input = sampleUrlForSite(pluginById['googledrive']);
    } else if (name === 'picker') {
      state.presetKey = 'twitch'; state.siteId = 'twitch'; state.mode = 'preset'; state.input = 'ninja';
    }

    els.addInput.value = state.input;
    markScenario(name);
    renderAdd();

    if (name === 'picker') {
      renderDiscover();
      els.discoverList.scrollTop = 0;
      openPicker();
    } else if (name === 'ard' || name === 'kick' || name === 'clubbingtv' || name === 'googledrive') {
      focusDiscoverOnSite(state.siteId, true);
    } else {
      renderDiscover();
      els.discoverList.scrollTop = 0;
    }
    els.addScroll.scrollTop = 0;
  }

  /* ---------------- Events ---------------- */
  // Discover search + clear
  els.discoverSearch.addEventListener('input', e => {
    state.query = e.target.value;
    renderDiscover();
  });
  els.discoverClear.addEventListener('click', () => {
    state.query = '';
    els.discoverSearch.value = '';
    renderDiscover();
    els.discoverSearch.focus();
  });

  // Chips
  els.discoverChips.addEventListener('click', e => {
    const chip = e.target.closest('.filter-chip');
    if (!chip) return;
    state.filter = chip.dataset.filter;
    renderDiscover();
  });

  // List rows + empty-state clear
  els.discoverList.addEventListener('click', e => {
    if (e.target.closest('#clearDiscoverFilters')) {
      state.query = '';
      state.filter = 'all';
      els.discoverSearch.value = '';
      renderDiscover();
      return;
    }
    const row = e.target.closest('.site-row');
    if (row) openSheet(row.dataset.id);
  });

  // Sheet actions
  els.sheetScrim.addEventListener('click', closeSheet);
  els.siteSheet.addEventListener('click', e => {
    if (e.target.closest('#sheetClose') || e.target.closest('#closeSheetBtn')) {
      closeSheet();
      return;
    }
    const useBtn = e.target.closest('#useSiteBtn');
    if (useBtn) useSiteInAdd(useBtn.dataset.id);
  });

  els.discoverBack.addEventListener('click', () => {
    if (state.sheetSiteId) closeSheet();
    else focusAdd();
  });

  // Open Discover from Add card
  els.openDiscoverBtn.addEventListener('click', focusDiscover);
  els.openPickerBtn.addEventListener('click', openPicker);

  // Add input
  els.addInput.addEventListener('input', e => {
    state.input = e.target.value;
    resetComputedState();
    renderAdd();
  });
  els.addClear.addEventListener('click', () => {
    state.input = '';
    resetComputedState();
    els.addInput.value = '';
    renderAdd();
    els.addInput.focus();
  });
  els.previewBtn.addEventListener('click', onPreviewClick);
  els.saveBtn.addEventListener('click', saveCurrent);
  els.previewArea.addEventListener('click', e => {
    if (e.target.closest('#previewSaveBtn')) {
      saveCurrent();
      return;
    }
    if (e.target.closest('#playNowBtn')) {
      state.statusMessage = 'Demo: the PLAYER overlay would open with this resolved URL.';
      renderAdd();
    }
  });

  // Picker modal
  els.pickerScrim.addEventListener('click', closePicker);
  els.pickerCancel.addEventListener('click', closePicker);
  els.pickerSearch.addEventListener('input', e => {
    state.pickerQuery = e.target.value;
    renderPicker();
  });
  els.pickerClear.addEventListener('click', () => {
    state.pickerQuery = '';
    els.pickerSearch.value = '';
    renderPicker();
    els.pickerSearch.focus();
  });
  els.pickerList.addEventListener('click', e => {
    const row = e.target.closest('.picker-row');
    if (row) selectPresetFromPicker(row.dataset.preset);
  });
  els.pickerDiscoverLink.addEventListener('click', () => {
    closePicker();
    focusDiscover();
  });

  // Scenario buttons + reset
  document.querySelectorAll('.scenario-btn[data-scenario]').forEach(btn => {
    btn.addEventListener('click', () => applyScenario(btn.dataset.scenario));
  });
  els.resetDemo.addEventListener('click', () => applyScenario('twitch'));

  // Escape key closes topmost overlay
  document.addEventListener('keydown', e => {
    if (e.key !== 'Escape') return;
    if (state.pickerOpen) closePicker();
    else if (state.sheetSiteId) closeSheet();
  });

  /* ---------------- Init ---------------- */
  renderDiscover();
  renderAdd();
  markScenario('twitch');
})();
