import { CATALOG, LANGUAGES, stringsFor } from './catalog.js';
import { el, fmtDate, openModal, closeModal, safeUrl } from './dom.js';

function languageChips(selectedLang, onChange) {
  return el('div', { className: 'chip-row', style: 'justify-content:center;' },
    LANGUAGES.map((l) =>
      el('button', {
        type: 'button',
        className: `chip${l.code === selectedLang ? ' active' : ''}`,
        onClick: () => onChange(l.code),
      }, l.nativeLabel)
    )
  );
}

export function renderAuthView(ctx) {
  const s = stringsFor(ctx.state.language);
  const errorBox = ctx.state.authError
    ? el('div', { className: 'alert alert-error', style: 'width:100%; text-align:left;' }, ctx.state.authError)
    : null;

  return el('div', { className: 'auth-page' },
    el('img', { src: './assets/hero-spotlight.jpg', alt: '', className: 'auth-bg' }),
    el('div', { className: 'auth-scrim' }),
    el('div', { className: 'auth-card' },
      languageChips(ctx.state.language, ctx.setLanguage),
      el('img', { src: './assets/castivo-logo.png', alt: 'CASTIVO golden emblem logo', className: 'auth-logo' }),
      el('p', { className: 'auth-tagline' }, s.tagline),
      el('p', { className: 'auth-sub' }, `${s.subtitle} • Web App & Installable PWA`),
      el('div', { className: 'feature-stack' },
        el('div', { className: 'feature-row' }, el('span', { className: 'feature-icon' }, '🎬'), 'Verified Casting Calls across Film, OTT, TV & Ads'),
        el('div', { className: 'feature-row' }, el('span', { className: 'feature-icon' }, '✨'), 'Smart Skill, Language & City Talent Matching'),
        el('div', { className: 'feature-row' }, el('span', { className: 'feature-icon' }, '🎓'), 'Acting Academy • ₹50 for 30 Days • 12 Live Classes'),
        el('div', { className: 'feature-row' }, el('span', { className: 'feature-icon' }, '🛡️'), 'Direct Install on Android Chrome — No Play Store Needed'),
      ),
      errorBox,
      el('button', {
        type: 'button',
        className: 'btn btn-gold btn-full',
        disabled: ctx.state.authLoading,
        onClick: ctx.signIn,
      }, ctx.state.authLoading ? 'Signing in…' : `✓ ${s.signInButton}`),
      ctx.canInstall()
        ? el('button', {
          type: 'button',
          className: 'btn btn-outline btn-full',
          style: 'margin-top:10px;',
          onClick: ctx.promptInstall,
        }, '📲 Add CASTIVO to Home Screen')
        : null,
      el('p', { className: 'disclaimer-text' }, s.disclaimer),
    )
  );
}

export function renderOnboardingView(ctx) {
  const s = stringsFor(ctx.state.language);
  const fullNameInput = el('input', { className: 'input', type: 'text', value: ctx.state.user?.displayName || '', placeholder: 'Enter your full name', required: true });
  const phoneInput = el('input', { className: 'input', type: 'tel', placeholder: '+91 9876543210' });
  const roleSelect = el('select', { className: 'select' },
    el('option', { value: 'TALENT' }, `${s.talentRole} — ${s.talentRoleDesc}`),
    el('option', { value: 'RECRUITER' }, `${s.recruiterRole} — ${s.recruiterRoleDesc}`),
  );
  const stateSelect = el('select', { className: 'select' },
    CATALOG.indianStates.map((st) => el('option', { value: st }, st))
  );
  const districtInput = el('input', { className: 'input', type: 'text', placeholder: 'e.g. Kolkata / Suburban' });
  const cityInput = el('input', { className: 'input', type: 'text', placeholder: 'e.g. Mumbai / Kolkata', required: true });
  const minorCheck = el('input', { type: 'checkbox' });
  const guardianCheck = el('input', { type: 'checkbox' });
  const termsCheck = el('input', { type: 'checkbox', required: true });

  const form = el('form', {
    className: 'card card-gold form-grid',
    onSubmit: async (e) => {
      e.preventDefault();
      if (!termsCheck.checked) return ctx.toast('Please accept the Terms & Privacy Policy.');
      if (minorCheck.checked && !guardianCheck.checked) {
        return ctx.toast('Guardian consent is required for minor accounts.');
      }
      await ctx.completeOnboarding({
        fullName: fullNameInput.value,
        phone: phoneInput.value,
        role: roleSelect.value,
        preferredLanguage: ctx.state.language,
        state: stateSelect.value,
        district: districtInput.value,
        city: cityInput.value,
        minorAccount: minorCheck.checked,
        guardianConsent: guardianCheck.checked,
        termsAccepted: termsCheck.checked,
      });
    },
  },
  el('div', { className: 'row', style: 'justify-content:center;' },
    el('img', { src: './assets/castivo-emblem.png', alt: 'CASTIVO', className: 'brand-emblem' }),
    el('span', { className: 'brand-word gold-text' }, 'CASTIVO'),
  ),
  el('h1', { className: 'display-title', style: 'font-size:24px; text-align:center;' }, 'Complete Your Castivo Profile'),
  languageChips(ctx.state.language, ctx.setLanguage),
  el('div', { className: 'field' }, el('label', {}, 'Full Name *'), fullNameInput),
  el('div', { className: 'form-2col' },
    el('div', { className: 'field' }, el('label', {}, 'Indian Mobile Number'), phoneInput),
    el('div', { className: 'field' }, el('label', {}, s.chooseRole), roleSelect),
  ),
  el('div', { className: 'form-2col' },
    el('div', { className: 'field' }, el('label', {}, 'State *'), stateSelect),
    el('div', { className: 'field' }, el('label', {}, 'District'), districtInput),
  ),
  el('div', { className: 'field' }, el('label', {}, 'City *'), cityInput),
  el('label', { className: 'checkbox-row' }, minorCheck, 'This account is for a minor (under 18 years old)'),
  el('label', { className: 'checkbox-row' }, guardianCheck, 'Verified parent/guardian consents to Castivo minor protection rules'),
  el('label', { className: 'checkbox-row' }, termsCheck, 'I agree to the Castivo Terms of Use, Privacy Policy & Community Safety Guidelines'),
  el('button', { type: 'submit', className: 'btn btn-gold btn-full' }, s.continueText),
  );

  return el('div', { className: 'auth-page' },
    el('div', { style: 'width:100%; max-width:560px; position:relative; z-index:2;' }, form)
  );
}

export function renderHomeView(ctx) {
  const s = stringsFor(ctx.state.language);
  const name = ctx.state.account?.fullName || ctx.state.user?.displayName || 'Artist';
  const calls = ctx.state.castingCalls.slice(0, 4);
  const artists = ctx.state.publicArtists.slice(0, 4);

  return el('div', {},
    el('div', { className: 'top-bar' },
      el('button', { className: 'brand-lockup', type: 'button', onClick: () => ctx.navigate('home') },
        el('img', { src: './assets/castivo-emblem.png', alt: 'CASTIVO', className: 'brand-emblem' }),
        el('span', { className: 'brand-word gold-text' }, 'CASTIVO'),
      ),
      el('div', { className: 'row' },
        ctx.canInstall()
          ? el('button', { type: 'button', className: 'btn btn-outline btn-sm', onClick: ctx.promptInstall }, '📲 Install')
          : null,
        el('button', { type: 'button', className: 'icon-btn', 'aria-label': 'Share Castivo web link', onClick: ctx.shareApp }, '↗'),
      )
    ),
    el('section', { className: 'hero-card' },
      el('img', { src: './assets/hero-spotlight.jpg', alt: 'Castivo stage spotlight' }),
      el('div', { className: 'hero-content' },
        el('span', { className: 'badge badge-gold', style: 'width:fit-content;' }, `Welcome, ${name}`),
        el('h1', {}, s.heroTitle),
        el('p', {}, s.heroBody),
        el('div', { className: 'hero-actions' },
          el('button', { className: 'btn btn-gold', type: 'button', onClick: () => { ctx.state.discoverTab = 'castings'; ctx.navigate('discover'); } }, s.findCasting),
          el('button', { className: 'btn btn-outline', type: 'button', onClick: () => { ctx.state.discoverTab = 'talent'; ctx.navigate('discover'); } }, s.exploreTalent),
        ),
      ),
    ),
    el('div', { className: 'section-heading' }, el('h2', {}, s.recommendedForYou)),
    el('div', { className: 'grid-4' },
      el('button', { type: 'button', className: 'studio-tile', onClick: () => ctx.navigate('academy') },
        el('span', { className: 'studio-tile-icon' }, '🎓'),
        el('strong', {}, s.academyHeadline),
        el('span', {}, s.academyOfferBadge),
      ),
      el('button', { type: 'button', className: 'studio-tile', onClick: () => ctx.navigate('audition') },
        el('span', { className: 'studio-tile-icon' }, '🎥'),
        el('strong', {}, s.auditionRoom),
        el('span', {}, 'Scripts & Self-Tapes'),
      ),
      el('button', { type: 'button', className: 'studio-tile', onClick: () => ctx.navigate('matching') },
        el('span', { className: 'studio-tile-icon' }, '✨'),
        el('strong', {}, s.aiMatcher),
        el('span', {}, 'Smart Fit Score'),
      ),
      el('button', { type: 'button', className: 'studio-tile', onClick: () => ctx.navigate('photoshoot') },
        el('span', { className: 'studio-tile-icon' }, '📸'),
        el('strong', {}, s.photoshootMarket),
        el('span', {}, 'Portfolio Packages'),
      ),
    ),
    el('div', { className: 'section-heading' },
      el('h2', {}, s.trendingCastings),
      el('button', { type: 'button', className: 'section-link', onClick: () => { ctx.state.discoverTab = 'castings'; ctx.navigate('discover'); } }, 'See all →'),
    ),
    calls.length
      ? el('div', { className: 'grid-2' }, calls.map((c) => castingCard(ctx, c)))
      : el('div', { className: 'empty-state' },
        el('h3', {}, 'Ready for the First Casting Call'),
        el('p', {}, s.noCastingsYet),
        el('button', { className: 'btn btn-outline btn-sm', type: 'button', onClick: () => ctx.navigate('create') }, s.postCasting),
      ),
    el('div', { className: 'section-heading' },
      el('h2', {}, s.featuredTalent),
      el('button', { type: 'button', className: 'section-link', onClick: () => { ctx.state.discoverTab = 'talent'; ctx.navigate('discover'); } }, 'See all →'),
    ),
    artists.length
      ? el('div', { className: 'grid-2' }, artists.map((a) => artistCard(ctx, a)))
      : el('div', { className: 'empty-state' },
        el('h3', {}, 'Build Your Digital Portfolio'),
        el('p', {}, s.noArtistsYet),
        el('button', { className: 'btn btn-outline btn-sm', type: 'button', onClick: () => ctx.navigate('profile') }, 'Complete Profile'),
      ),
    el('p', { className: 'disclaimer-text' }, s.disclaimer),
  );
}

function castingCard(ctx, c) {
  const s = stringsFor(ctx.state.language);
  const isSaved = ctx.state.bookmarks.some((b) => b.id === c.id || b.castingCallId === c.id);
  const isApplied = ctx.state.myApplications.some((a) => a.castingCallId === c.id);

  return el('div', { className: 'card stack' },
    el('div', { className: 'row-between' },
      el('span', { className: 'badge badge-gold' }, c.category || 'Casting'),
      el('span', { className: `badge ${c.paidType === 'PAID' ? 'badge-emerald' : 'badge-muted'}` }, c.paidType || 'OPEN'),
    ),
    el('div', {},
      el('h3', { style: 'margin:0; color:#FFF; font-size:16.5px;' }, c.roleName || c.projectName),
      el('div', { className: 'muted small' }, `${c.projectName} • ${c.productionCompany || 'Production House'}`),
    ),
    el('p', { style: 'margin:0; font-size:13.5px; color:#DDD6C9;' }, c.roleDescription || ''),
    el('div', { className: 'chip-row small muted' },
      el('span', { className: 'badge badge-muted' }, `📍 ${c.locationCity || 'India'}, ${c.locationState || ''}`),
      c.compensationText ? el('span', { className: 'badge badge-muted' }, `💰 ${c.compensationText}`) : null,
      c.auditionType ? el('span', { className: 'badge badge-muted' }, c.auditionType.replace('_', ' ')) : null,
    ),
    el('div', { className: 'row wrap', style: 'margin-top:4px;' },
      el('button', {
        type: 'button',
        className: 'btn btn-gold btn-sm',
        disabled: isApplied,
        onClick: () => openApplyModal(ctx, c),
      }, isApplied ? '✓ Applied' : s.applyNow),
      el('button', {
        type: 'button',
        className: 'btn btn-outline btn-sm',
        onClick: () => ctx.toggleBookmark(c, isSaved),
      }, isSaved ? `★ ${s.saved}` : `☆ ${s.save}`),
      el('button', {
        type: 'button',
        className: 'btn btn-ghost btn-sm',
        onClick: () => ctx.reportEntity('Casting Call', c.id, 'Fake casting call / Scam'),
      }, 'Report'),
    ),
  );
}

function openApplyModal(ctx, call) {
  const noteInput = el('textarea', { className: 'textarea', placeholder: 'Introduce yourself, relevant roles, availability...' });
  const linkInput = el('input', { className: 'input', type: 'url', placeholder: 'https://... (Optional self-tape or showreel link)' });
  openModal(`Apply — ${call.roleName}`, [
    el('p', { className: 'muted small', style: 'margin:0;' }, `${call.projectName} • ${call.locationCity || ''}`),
    el('div', { className: 'field' }, el('label', {}, 'Audition Note'), noteInput),
    el('div', { className: 'field' }, el('label', {}, 'Self-Tape / Showreel URL (Optional)'), linkInput),
    el('button', {
      type: 'button',
      className: 'btn btn-gold btn-full',
      onClick: async () => {
        const cleanUrl = linkInput.value.trim() ? safeUrl(linkInput.value) : '';
        if (linkInput.value.trim() && !cleanUrl) return ctx.toast('Please enter a valid https:// link.');
        await ctx.applyToCasting(call, noteInput.value, cleanUrl || '');
        closeModal();
      },
    }, 'Submit One-Click Application'),
  ]);
}

function artistCard(ctx, a) {
  const isSelf = a.userId === ctx.state.user?.uid;
  return el('div', { className: 'card stack' },
    el('div', { className: 'row' },
      el('div', { className: 'avatar' }, (a.displayName || 'A').charAt(0).toUpperCase()),
      el('div', { style: 'flex:1; min-width:0;' },
        el('div', { className: 'row wrap', style: 'gap:6px;' },
          el('strong', { style: 'color:#FFF; font-size:15.5px;' }, a.displayName),
          a.verifiedBadge ? el('span', { className: 'badge badge-emerald' }, '✓ Verified') : null,
        ),
        el('div', { className: 'muted small' }, `${a.category} • ${a.city}, ${a.state}`),
      ),
    ),
    a.headline ? el('p', { style: 'margin:0; font-size:13.5px; color:#E8D19A;' }, a.headline) : null,
    a.bio ? el('p', { style: 'margin:0; font-size:13px; color:#B8B2A6;' }, a.bio) : null,
    el('div', { className: 'chip-row' },
      (a.languages || []).slice(0, 3).map((l) => el('span', { className: 'badge badge-muted' }, l)),
      (a.skills || []).slice(0, 3).map((sk) => el('span', { className: 'badge badge-gold' }, sk)),
    ),
    !isSelf
      ? el('button', {
        type: 'button',
        className: 'btn btn-outline btn-sm',
        onClick: () => ctx.startChat(a.userId, a.displayName, `Hello ${a.displayName}! Reaching out via Castivo.`),
      }, '💬 Message Artist')
      : el('span', { className: 'subtle small' }, 'Your public Castivo portfolio'),
  );
}

export function renderDiscoverView(ctx) {
  const s = stringsFor(ctx.state.language);
  const tab = ctx.state.discoverTab || 'castings';
  const searchVal = ctx.state.searchQuery || '';
  const searchInput = el('input', {
    className: 'input',
    type: 'search',
    value: searchVal,
    placeholder: 'Search by role, city, language, or skill…',
    onInput: (e) => {
      ctx.state.searchQuery = e.target.value;
      ctx.render();
    },
  });
  const q = searchVal.trim().toLowerCase();

  let body;
  if (tab === 'castings') {
    const filtered = ctx.state.castingCalls.filter((c) =>
      !q || [c.projectName, c.roleName, c.category, c.locationCity, c.locationState, ...(c.languages || [])].join(' ').toLowerCase().includes(q)
    );
    body = filtered.length
      ? el('div', { className: 'grid-2' }, filtered.map((c) => castingCard(ctx, c)))
      : el('div', { className: 'empty-state' }, el('h3', {}, 'No matching casting calls'), el('p', {}, s.noCastingsYet));
  } else if (tab === 'talent') {
    const filtered = ctx.state.publicArtists.filter((a) =>
      !q || [a.displayName, a.category, a.city, a.state, ...(a.skills || []), ...(a.languages || [])].join(' ').toLowerCase().includes(q)
    );
    body = filtered.length
      ? el('div', { className: 'grid-2' }, filtered.map((a) => artistCard(ctx, a)))
      : el('div', { className: 'empty-state' }, el('h3', {}, 'No matching talent'), el('p', {}, s.noArtistsYet));
  } else {
    const filtered = ctx.state.talentPosts.filter((p) =>
      !q || [p.title, p.authorName, p.postType, p.caption].join(' ').toLowerCase().includes(q)
    );
    body = filtered.length
      ? el('div', { className: 'grid-2' }, filtered.map((p) =>
        el('div', { className: 'card stack' },
          el('div', { className: 'row-between' },
            el('div', { className: 'row' },
              el('div', { className: 'avatar' }, (p.authorName || 'C').charAt(0).toUpperCase()),
              el('div', {},
                el('strong', { style: 'color:#FFF;' }, p.authorName),
                el('div', { className: 'muted small' }, `${p.authorCategory || 'Artist'} • ${fmtDate(p.createdAt)}`),
              ),
            ),
            el('span', { className: 'badge badge-gold' }, p.postType),
          ),
          el('h3', { style: 'margin:0; color:#FFF; font-size:16px;' }, p.title),
          p.caption ? el('p', { style: 'margin:0; color:#DDD6C9; font-size:13.5px;' }, p.caption) : null,
          p.mediaLabel ? el('span', { className: 'badge badge-muted', style: 'width:fit-content;' }, `🎞 ${p.mediaLabel}`) : null,
          el('div', { className: 'row' },
            el('button', { type: 'button', className: 'btn btn-outline btn-sm', onClick: () => ctx.likePost(p.id) }, `❤ ${p.likeCount || 0}`),
            el('button', { type: 'button', className: 'btn btn-ghost btn-sm', onClick: () => ctx.reportEntity('Talent Post', p.id, 'Spam or misleading post') }, 'Report'),
          ),
        )
      ))
      : el('div', { className: 'empty-state' },
        el('h3', {}, 'No Talent Feed Posts Yet'),
        el('p', {}, 'Share your acting reels, monologues, dance clips, or photoshoot BTS.'),
        el('button', { className: 'btn btn-gold btn-sm', type: 'button', onClick: () => ctx.navigate('create') }, 'Create First Post'),
      );
  }

  return el('div', {},
    el('div', { className: 'row-between', style: 'margin-bottom:14px;' },
      el('h1', { className: 'display-title', style: 'font-size:24px;' }, s.navDiscover),
      el('button', { type: 'button', className: 'btn btn-gold btn-sm', onClick: () => ctx.navigate('create') }, '+ Create'),
    ),
    el('div', { className: 'tab-bar' },
      el('button', { type: 'button', className: `tab-btn${tab === 'castings' ? ' active' : ''}`, onClick: () => { ctx.state.discoverTab = 'castings'; ctx.render(); } }, 'Castings'),
      el('button', { type: 'button', className: `tab-btn${tab === 'talent' ? ' active' : ''}`, onClick: () => { ctx.state.discoverTab = 'talent'; ctx.render(); } }, 'Talent'),
      el('button', { type: 'button', className: `tab-btn${tab === 'feed' ? ' active' : ''}`, onClick: () => { ctx.state.discoverTab = 'feed'; ctx.render(); } }, 'Feed'),
    ),
    el('div', { style: 'margin-bottom:16px;' }, searchInput),
    body,
  );
}

export function renderCreateView(ctx) {
  const mode = ctx.state.createMode || (ctx.state.account?.role === 'RECRUITER' ? 'casting' : 'post');

  const projIn = el('input', { className: 'input', placeholder: 'e.g. Monsoon Echoes (Feature Film)', required: true });
  const compIn = el('input', { className: 'input', value: ctx.state.recruiterProfile?.companyName || '', placeholder: 'Production House / Studio' });
  const roleIn = el('input', { className: 'input', placeholder: 'e.g. Lead Female Actor', required: true });
  const catSel = el('select', { className: 'select' }, CATALOG.castingCategories.map((c) => el('option', { value: c }, c)));
  const descIn = el('textarea', { className: 'textarea', placeholder: 'Character brief, tone, shooting requirements…', required: true });
  const cityIn = el('input', { className: 'input', value: ctx.state.account?.city || 'Mumbai', placeholder: 'City' });
  const stateSel = el('select', { className: 'select' }, CATALOG.indianStates.map((st) => el('option', { value: st }, st)));
  const paidSel = el('select', { className: 'select' },
    el('option', { value: 'PAID' }, 'Paid'),
    el('option', { value: 'UNPAID' }, 'Unpaid / Student'),
    el('option', { value: 'REVENUE_SHARE' }, 'Revenue Share'),
  );
  const compTextIn = el('input', { className: 'input', placeholder: 'e.g. ₹25,000 / shoot day' });
  const langIn = el('input', { className: 'input', placeholder: 'Hindi, Bengali, English' });
  const skillsIn = el('input', { className: 'input', placeholder: 'Drama, Improv, Dance' });
  const audTypeSel = el('select', { className: 'select' },
    el('option', { value: 'SELF_TAPE' }, 'Self-Tape'),
    el('option', { value: 'IN_PERSON' }, 'In-Person'),
    el('option', { value: 'ONLINE_LIVE' }, 'Online Live'),
  );
  const fresherChk = el('input', { type: 'checkbox', checked: true });

  const castingForm = el('form', {
    className: 'card form-grid',
    onSubmit: async (e) => {
      e.preventDefault();
      await ctx.publishCasting({
        projectName: projIn.value,
        productionCompany: compIn.value,
        roleName: roleIn.value,
        category: catSel.value,
        roleDescription: descIn.value,
        locationCity: cityIn.value,
        locationState: stateSel.value,
        paidType: paidSel.value,
        compensationText: compTextIn.value,
        languages: langIn.value,
        requiredSkills: skillsIn.value,
        auditionType: audTypeSel.value,
        fresherFriendly: fresherChk.checked,
      });
    },
  },
  el('div', { className: 'form-2col' },
    el('div', { className: 'field' }, el('label', {}, 'Project Name *'), projIn),
    el('div', { className: 'field' }, el('label', {}, 'Production Company'), compIn),
  ),
  el('div', { className: 'form-2col' },
    el('div', { className: 'field' }, el('label', {}, 'Role Name *'), roleIn),
    el('div', { className: 'field' }, el('label', {}, 'Category'), catSel),
  ),
  el('div', { className: 'field' }, el('label', {}, 'Role Description *'), descIn),
  el('div', { className: 'form-2col' },
    el('div', { className: 'field' }, el('label', {}, 'City'), cityIn),
    el('div', { className: 'field' }, el('label', {}, 'State'), stateSel),
  ),
  el('div', { className: 'form-2col' },
    el('div', { className: 'field' }, el('label', {}, 'Payment Type'), paidSel),
    el('div', { className: 'field' }, el('label', {}, 'Compensation (INR)'), compTextIn),
  ),
  el('div', { className: 'form-2col' },
    el('div', { className: 'field' }, el('label', {}, 'Languages (comma separated)'), langIn),
    el('div', { className: 'field' }, el('label', {}, 'Skills (comma separated)'), skillsIn),
  ),
  el('div', { className: 'field' }, el('label', {}, 'Audition Type'), audTypeSel),
  el('label', { className: 'checkbox-row' }, fresherChk, 'Fresher friendly opportunity'),
  el('button', { type: 'submit', className: 'btn btn-gold btn-full' }, 'Publish Casting Call'),
  );

  const postTypeSel = el('select', { className: 'select' }, CATALOG.postTypes.map((t) => el('option', { value: t }, t)));
  const postTitleIn = el('input', { className: 'input', placeholder: 'e.g. Emotional Hindi Monologue (60s)', required: true });
  const postCaptionIn = el('textarea', { className: 'textarea', placeholder: 'Share context about your performance or portfolio shoot…' });
  const postMediaIn = el('input', { className: 'input', placeholder: 'e.g. YouTube/Drive link or reel title' });

  const postForm = el('form', {
    className: 'card form-grid',
    onSubmit: async (e) => {
      e.preventDefault();
      await ctx.publishPost(postTypeSel.value, postTitleIn.value, postCaptionIn.value, postMediaIn.value);
    },
  },
  el('div', { className: 'field' }, el('label', {}, 'Post Type'), postTypeSel),
  el('div', { className: 'field' }, el('label', {}, 'Title *'), postTitleIn),
  el('div', { className: 'field' }, el('label', {}, 'Caption'), postCaptionIn),
  el('div', { className: 'field' }, el('label', {}, 'Media Label / Link'), postMediaIn),
  el('button', { type: 'submit', className: 'btn btn-gold btn-full' }, 'Share to Talent Feed'),
  );

  return el('div', {},
    el('h1', { className: 'display-title', style: 'font-size:24px; margin-bottom:14px;' }, 'Create on Castivo'),
    el('div', { className: 'tab-bar', style: 'grid-template-columns:1fr 1fr;' },
      el('button', { type: 'button', className: `tab-btn${mode === 'casting' ? ' active' : ''}`, onClick: () => { ctx.state.createMode = 'casting'; ctx.render(); } }, 'Casting Call'),
      el('button', { type: 'button', className: `tab-btn${mode === 'post' ? ' active' : ''}`, onClick: () => { ctx.state.createMode = 'post'; ctx.render(); } }, 'Talent Feed Post'),
    ),
    mode === 'casting' ? castingForm : postForm,
  );
}

export function renderMessagesView(ctx) {
  const activeId = ctx.state.activeConversationId;
  if (activeId) {
    const thread = ctx.state.conversations.find((c) => c.id === activeId);
    const peerId = (thread?.participantIds || []).find((id) => id !== ctx.state.user?.uid) || '';
    const msgIn = el('input', { className: 'input', placeholder: 'Write a message…', style: 'flex:1;' });

    return el('div', { className: 'stack' },
      el('div', { className: 'row' },
        el('button', { type: 'button', className: 'icon-btn', onClick: () => ctx.closeConversation() }, '←'),
        el('div', {},
          el('strong', { style: 'color:#FFF; font-size:17px;' }, thread?.title || 'Castivo Chat'),
          el('div', { className: 'muted small' }, 'Direct Message • Real-time Firestore'),
        ),
      ),
      el('div', { className: 'card' },
        el('div', { className: 'chat-messages' },
          ctx.state.activeMessages.length
            ? ctx.state.activeMessages.map((m) => {
              const mine = m.senderId === ctx.state.user?.uid;
              return el('div', { className: `bubble ${mine ? 'bubble-me' : 'bubble-peer'}` },
                el('div', {}, m.text),
                el('div', { className: 'bubble-meta' }, `${mine ? 'You' : (m.senderName || 'Member')} • ${fmtDate(m.createdAt)}`),
              );
            })
            : el('div', { className: 'muted small', style: 'text-align:center; padding:24px;' }, 'No messages yet. Say hello!'),
        ),
        el('form', {
          className: 'row',
          style: 'margin-top:10px;',
          onSubmit: async (e) => {
            e.preventDefault();
            if (!msgIn.value.trim() || !peerId) return;
            await ctx.sendMessage(peerId, thread?.title || 'Castivo Chat', msgIn.value);
            msgIn.value = '';
          },
        },
        msgIn,
        el('button', { type: 'submit', className: 'btn btn-gold btn-sm' }, 'Send'),
        ),
      ),
    );
  }

  return el('div', {},
    el('h1', { className: 'display-title', style: 'font-size:24px; margin-bottom:14px;' }, 'Messages'),
    ctx.state.conversations.length
      ? el('div', { className: 'stack' }, ctx.state.conversations.map((t) =>
        el('button', {
          type: 'button',
          className: 'card row',
          style: 'text-align:left; cursor:pointer; width:100%;',
          onClick: () => ctx.openConversation(t.id),
        },
        el('div', { className: 'avatar' }, (t.title || 'C').charAt(0).toUpperCase()),
        el('div', { style: 'flex:1; min-width:0;' },
          el('strong', { style: 'color:#FFF;' }, t.title || 'Castivo Chat'),
          el('div', { className: 'muted small', style: 'white-space:nowrap; overflow:hidden; text-overflow:ellipsis;' }, t.lastMessage || ''),
        ),
        el('span', { className: 'subtle small' }, fmtDate(t.updatedAt)),
        )
      ))
      : el('div', { className: 'empty-state' },
        el('h3', {}, 'No Conversations Yet'),
        el('p', {}, 'Connect with artists or casting directors from the Discover tab to start chatting.'),
        el('button', { className: 'btn btn-outline btn-sm', type: 'button', onClick: () => { ctx.state.discoverTab = 'talent'; ctx.navigate('discover'); } }, 'Browse Talent'),
      ),
  );
}
