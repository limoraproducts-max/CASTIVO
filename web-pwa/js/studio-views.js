import { CATALOG, LANGUAGES, stringsFor } from './catalog.js';
import { el, fmtDate, fmtInr, safeUrl } from './dom.js';

export function renderAcademyView(ctx) {
  const enr = ctx.state.enrollment;
  const studentName = ctx.state.account?.fullName || ctx.state.user?.displayName || 'Castivo Student';
  const orderRefIn = el('input', { className: 'input', value: enr?.paymentOrderRef || '', placeholder: 'UPI / Payment Reference ID (optional)' });

  return el('div', { className: 'stack' },
    el('div', { className: 'row' },
      el('button', { type: 'button', className: 'icon-btn', onClick: () => ctx.navigate('home') }, '←'),
      el('h1', { className: 'display-title', style: 'font-size:22px;' }, 'Castivo Acting Academy'),
    ),
    el('section', { className: 'hero-card' },
      el('img', { src: './assets/academy-banner.jpg', alt: 'Castivo Acting Academy' }),
      el('div', { className: 'hero-content' },
        el('span', { className: 'badge badge-gold', style: 'width:fit-content;' }, 'ONLY ₹50 • 30 DAYS'),
        el('h1', {}, 'Beginner Acting Course'),
        el('p', {}, '4-week structured curriculum, 12 live online classes, practical assignments & verified digital certificate.'),
      ),
    ),
    el('div', { className: 'card card-gold form-grid' },
      el('div', { className: 'row-between' },
        el('strong', { style: 'color:#FFF;' }, 'Enrollment Status'),
        el('span', { className: `badge ${enr?.status === 'ACTIVE' ? 'badge-emerald' : 'badge-gold'}` }, enr?.status || 'NOT ENROLLED'),
      ),
      el('p', { className: 'muted small', style: 'margin:0;' }, 'Fee: ₹50 for 30 days. Payment activation is verified server/admin-side for safety (never auto-unlocked client-side).'),
      el('div', { className: 'field' }, el('label', {}, 'Payment Order / UPI Reference'), orderRefIn),
      el('button', {
        type: 'button',
        className: 'btn btn-gold btn-full',
        onClick: () => ctx.requestEnrollment(orderRefIn.value),
      }, enr ? 'Update Payment Reference' : 'Request Enrollment (₹50)'),
    ),
    CATALOG.academySyllabus.map((w) =>
      el('div', { className: 'card stack' },
        el('div', { className: 'row-between' },
          el('span', { className: 'badge badge-gold' }, `WEEK ${w.weekNumber}`),
          el('span', { className: 'muted small' }, '3 Live Classes'),
        ),
        el('h3', { style: 'margin:0; color:#FFF; font-size:17px;' }, w.title),
        el('div', { className: 'chip-row' }, w.topics.map((t) => el('span', { className: 'badge badge-muted' }, t))),
        el('div', { className: 'muted small' }, w.liveClasses.map((lc) => el('div', { style: 'margin-top:3px;' }, `• ${lc}`))),
        el('div', { className: 'alert alert-gold', style: 'margin:4px 0 0;' }, `Assignment: ${w.assignment}`),
      )
    ),
    el('div', { className: 'certificate-box stack' },
      el('img', { src: './assets/castivo-emblem.png', alt: 'CASTIVO', style: 'width:54px; height:54px; margin:0 auto; object-fit:contain;' }),
      el('div', { className: 'gold-text', style: 'letter-spacing:2.5px; font-size:12px; font-weight:700;' }, 'CERTIFICATE OF COMPLETION PREVIEW'),
      el('h3', { className: 'display-title', style: 'font-size:22px; color:#FFF;' }, studentName),
      el('p', { className: 'muted small', style: 'margin:0;' }, 'Castivo Acting Academy — Beginner Acting Course (30 Days)'),
      el('span', { className: 'subtle small' }, enr?.certificateId ? `Certificate ID: ${enr.certificateId}` : 'Issued after completing 12 live classes & trainer assessment'),
    ),
  );
}

export function renderAuditionRoomView(ctx) {
  const titleIn = el('input', { className: 'input', placeholder: 'e.g. Callback Self-Tape Take 1', required: true });
  const scriptSel = el('select', { className: 'select' },
    CATALOG.auditionPracticeScripts.map((sc, i) => el('option', { value: String(i) }, sc.title))
  );
  const linkIn = el('input', { className: 'input', type: 'url', placeholder: 'https://... (Unlisted YouTube / Drive link)' });
  const labelIn = el('input', { className: 'input', placeholder: 'Video label (e.g. 60s portrait framing)' });
  const descIn = el('textarea', { className: 'textarea', placeholder: 'Self-direction notes, tone, camera notes…' });
  const scriptPreview = el('div', { className: 'alert alert-gold', style: 'margin:0; font-style:italic;' }, CATALOG.auditionPracticeScripts[0].script);
  scriptSel.addEventListener('change', () => {
    const pick = CATALOG.auditionPracticeScripts[Number(scriptSel.value)] || CATALOG.auditionPracticeScripts[0];
    scriptPreview.textContent = pick.script;
  });

  return el('div', { className: 'stack' },
    el('div', { className: 'row' },
      el('button', { type: 'button', className: 'icon-btn', onClick: () => ctx.navigate('home') }, '←'),
      el('h1', { className: 'display-title', style: 'font-size:22px;' }, 'Audition Room'),
    ),
    el('section', { className: 'hero-card' },
      el('img', { src: './assets/audition-room.jpg', alt: 'Audition Room' }),
      el('div', { className: 'hero-content' },
        el('h1', {}, 'Practice & Save Self-Tapes'),
        el('p', {}, 'Pick a Hindi, Bengali-tone, or English script and privately log your audition links.'),
      ),
    ),
    el('form', {
      className: 'card form-grid',
      onSubmit: async (e) => {
        e.preventDefault();
        const pick = CATALOG.auditionPracticeScripts[Number(scriptSel.value)] || CATALOG.auditionPracticeScripts[0];
        const cleanLink = linkIn.value.trim() ? safeUrl(linkIn.value) : '';
        if (linkIn.value.trim() && !cleanLink) return ctx.toast('Enter a valid https:// video link.');
        await ctx.saveAudition({
          title: titleIn.value,
          scriptTitle: pick.title,
          dialogueText: pick.script,
          videoLabel: labelIn.value,
          privateLink: cleanLink || '',
          description: descIn.value,
        });
        titleIn.value = ''; linkIn.value = ''; labelIn.value = ''; descIn.value = '';
      },
    },
    el('div', { className: 'field' }, el('label', {}, 'Audition Title *'), titleIn),
    el('div', { className: 'field' }, el('label', {}, 'Practice Script'), scriptSel),
    scriptPreview,
    el('div', { className: 'form-2col' },
      el('div', { className: 'field' }, el('label', {}, 'Private Video URL'), linkIn),
      el('div', { className: 'field' }, el('label', {}, 'Video Label'), labelIn),
    ),
    el('div', { className: 'field' }, el('label', {}, 'Director Notes'), descIn),
    el('button', { type: 'submit', className: 'btn btn-gold btn-full' }, 'Save Audition Record'),
    ),
    el('div', { className: 'section-heading' }, el('h2', {}, 'My Saved Auditions')),
    ctx.state.auditions.length
      ? el('div', { className: 'stack' }, ctx.state.auditions.map((a) =>
        el('div', { className: 'card stack' },
          el('div', { className: 'row-between' },
            el('strong', { style: 'color:#FFF;' }, a.title),
            el('span', { className: 'badge badge-gold' }, a.status),
          ),
          el('div', { className: 'muted small' }, `${a.scriptTitle || ''} • ${fmtDate(a.createdAt)}`),
          a.privateLink && safeUrl(a.privateLink)
            ? el('a', { href: safeUrl(a.privateLink), target: '_blank', rel: 'noopener noreferrer', className: 'small' }, '↗ Open Self-Tape Link')
            : null,
        )
      ))
      : el('div', { className: 'empty-state' }, el('p', {}, 'No saved auditions yet.')),
  );
}

export function renderSmartMatchingView(ctx) {
  const briefIn = el('textarea', { className: 'textarea', value: ctx.state.matchBrief || '', placeholder: 'Describe your role or career goal (e.g. Hindi/Bengali actor in Kolkata or Mumbai for web series lead, drama skills)…' });
  const results = ctx.state.matchResults || [];

  return el('div', { className: 'stack' },
    el('div', { className: 'row' },
      el('button', { type: 'button', className: 'icon-btn', onClick: () => ctx.navigate('home') }, '←'),
      el('h1', { className: 'display-title', style: 'font-size:22px;' }, 'Smart Talent & Casting Match'),
    ),
    el('div', { className: 'alert alert-gold', style: 'margin:0;' },
      'Matches real public profiles & open casting calls from Firestore transparently by skills, language, city, and category. Never auto-rejects applicants. (Full Gemini cloud AI Logic is available in the Castivo Android app.)'
    ),
    el('div', { className: 'card form-grid' },
      el('div', { className: 'field' }, el('label', {}, 'Role / Career Brief'), briefIn),
      el('div', { className: 'row wrap' },
        el('button', { type: 'button', className: 'btn btn-gold', onClick: () => ctx.runLocalMatch(briefIn.value, 'castings') }, 'Match Casting Calls'),
        el('button', { type: 'button', className: 'btn btn-outline', onClick: () => ctx.runLocalMatch(briefIn.value, 'talent') }, 'Match Talent Profiles'),
      ),
    ),
    results.length
      ? el('div', { className: 'stack' }, results.map((r) =>
        el('div', { className: 'card stack' },
          el('div', { className: 'row-between' },
            el('strong', { style: 'color:#FFF;' }, r.title),
            el('span', { className: 'badge badge-gold' }, `${r.score}% fit`),
          ),
          el('div', { className: 'muted small' }, r.subtitle),
          el('div', { className: 'chip-row' }, r.reasons.map((rs) => el('span', { className: 'badge badge-emerald' }, rs))),
        )
      ))
      : null,
  );
}

export function renderPhotoshootView(ctx) {
  const pkgSel = el('select', { className: 'select' },
    CATALOG.photoshootPackages.map((p, i) => el('option', { value: String(i) }, `${p.title} (${p.priceRangeInr})`))
  );
  const cityIn = el('input', { className: 'input', value: ctx.state.account?.city || 'Mumbai', placeholder: 'City' });
  const dateIn = el('input', { className: 'input', type: 'date' });
  const notesIn = el('textarea', { className: 'textarea', placeholder: 'Styling preferences, shoot goals, time slot…' });

  return el('div', { className: 'stack' },
    el('div', { className: 'row' },
      el('button', { type: 'button', className: 'icon-btn', onClick: () => ctx.navigate('home') }, '←'),
      el('h1', { className: 'display-title', style: 'font-size:22px;' }, 'Photoshoot & Studio Marketplace'),
    ),
    el('section', { className: 'hero-card' },
      el('img', { src: './assets/studio-marketplace.jpg', alt: 'Photoshoot studio' }),
      el('div', { className: 'hero-content' },
        el('h1', {}, 'Portfolio & Styling Packages'),
        el('p', {}, 'Transparent INR packages with photographers, makeup artists, and hairstylists across India.'),
      ),
    ),
    el('div', { className: 'grid-2' }, CATALOG.photoshootPackages.map((p) =>
      el('div', { className: 'card stack' },
        el('span', { className: 'badge badge-gold', style: 'width:fit-content;' }, p.category),
        el('h3', { style: 'margin:0; color:#FFF;' }, p.title),
        el('p', { className: 'muted small', style: 'margin:0;' }, p.deliverables),
        el('strong', { className: 'gold-text' }, p.priceRangeInr),
      )
    )),
    el('form', {
      className: 'card form-grid',
      onSubmit: async (e) => {
        e.preventDefault();
        const pkg = CATALOG.photoshootPackages[Number(pkgSel.value)] || CATALOG.photoshootPackages[0];
        await ctx.createBooking({
          providerName: 'Castivo Verified Studio Partner',
          serviceCategory: pkg.category,
          packageName: pkg.title,
          priceInr: pkg.estimatedPriceInr,
          city: cityIn.value,
          preferredDate: dateIn.value,
          notes: notesIn.value,
        });
      },
    },
    el('h3', { className: 'display-title', style: 'font-size:18px;' }, 'Request Studio Booking'),
    el('div', { className: 'field' }, el('label', {}, 'Package'), pkgSel),
    el('div', { className: 'form-2col' },
      el('div', { className: 'field' }, el('label', {}, 'City'), cityIn),
      el('div', { className: 'field' }, el('label', {}, 'Preferred Date'), dateIn),
    ),
    el('div', { className: 'field' }, el('label', {}, 'Notes'), notesIn),
    el('button', { type: 'submit', className: 'btn btn-gold btn-full' }, 'Send Booking Inquiry'),
    ),
    el('div', { className: 'section-heading' }, el('h2', {}, 'My Bookings')),
    ctx.state.bookings.length
      ? el('div', { className: 'stack' }, ctx.state.bookings.map((b) =>
        el('div', { className: 'card row-between' },
          el('div', {},
            el('strong', { style: 'color:#FFF;' }, b.packageName),
            el('div', { className: 'muted small' }, `${b.city || 'India'} • ${fmtInr(b.priceInr)} • ${b.preferredDate || 'Flexible'}`),
          ),
          el('span', { className: 'badge badge-gold' }, b.status),
        )
      ))
      : el('div', { className: 'empty-state' }, el('p', {}, 'No booking inquiries yet.')),
  );
}

export function renderSafetyView(ctx) {
  const typeSel = el('select', { className: 'select' },
    ['Casting Call', 'Profile', 'Talent Post', 'Message'].map((t) => el('option', { value: t }, t))
  );
  const idIn = el('input', { className: 'input', placeholder: 'Listing / Profile ID or Name (optional)' });
  const reasonSel = el('select', { className: 'select' },
    CATALOG.reportReasons.map((r) => el('option', { value: r }, r))
  );
  const detailsIn = el('textarea', { className: 'textarea', placeholder: 'Describe what happened so our trust & safety team can act quickly.' });

  return el('div', { className: 'stack' },
    el('div', { className: 'row' },
      el('button', { type: 'button', className: 'icon-btn', onClick: () => ctx.navigate('profile') }, '←'),
      el('h1', { className: 'display-title', style: 'font-size:22px;' }, 'Safety Center'),
    ),
    el('div', { className: 'alert alert-gold', style: 'margin:0;' }, 'Never pay upfront "registration fees" to strangers for auditions. Castivo protects artists and minors with active moderation.'),
    el('form', {
      className: 'card form-grid',
      onSubmit: async (e) => {
        e.preventDefault();
        await ctx.reportEntity(typeSel.value, idIn.value, reasonSel.value, detailsIn.value);
        idIn.value = ''; detailsIn.value = '';
      },
    },
    el('div', { className: 'form-2col' },
      el('div', { className: 'field' }, el('label', {}, 'Target Type'), typeSel),
      el('div', { className: 'field' }, el('label', {}, 'Reason'), reasonSel),
    ),
    el('div', { className: 'field' }, el('label', {}, 'Target ID / Reference'), idIn),
    el('div', { className: 'field' }, el('label', {}, 'Details'), detailsIn),
    el('button', { type: 'submit', className: 'btn btn-danger btn-full' }, 'Submit Safety Report'),
    ),
    el('div', { className: 'section-heading' }, el('h2', {}, 'My Submitted Reports')),
    ctx.state.myReports.length
      ? el('div', { className: 'stack' }, ctx.state.myReports.map((r) =>
        el('div', { className: 'card row-between' },
          el('div', {},
            el('strong', { style: 'color:#FFF;' }, r.reason),
            el('div', { className: 'muted small' }, `${r.targetType} • ${fmtDate(r.createdAt)}`),
          ),
          el('span', { className: 'badge badge-gold' }, r.status),
        )
      ))
      : el('div', { className: 'empty-state' }, el('p', {}, 'No safety reports submitted.')),
  );
}

export function renderProfileView(ctx) {
  const s = stringsFor(ctx.state.language);
  const acc = ctx.state.account || {};
  const artist = ctx.state.artistProfile || {};
  const recruiter = ctx.state.recruiterProfile || {};

  const aName = el('input', { className: 'input', value: artist.displayName || acc.fullName || '' });
  const aHeadline = el('input', { className: 'input', value: artist.headline || '', placeholder: 'e.g. Bilingual Film Actor | Theatre Trained' });
  const aCat = el('select', { className: 'select' },
    CATALOG.talentCategories.map((c) => el('option', { value: c, selected: c === artist.category }, c))
  );
  const aCity = el('input', { className: 'input', value: artist.city || acc.city || 'Mumbai' });
  const aState = el('select', { className: 'select' },
    CATALOG.indianStates.map((st) => el('option', { value: st, selected: st === (artist.state || acc.state) }, st))
  );
  const aLangs = el('input', { className: 'input', value: (artist.languages || []).join(', '), placeholder: 'English, Hindi, Bengali' });
  const aSkills = el('input', { className: 'input', value: (artist.skills || []).join(', '), placeholder: 'Acting, Voiceover, Dance' });
  const aBio = el('textarea', { className: 'textarea', value: artist.bio || '', placeholder: 'Your story, credits & training…' });
  const aPublic = el('input', { type: 'checkbox', checked: artist.publicProfile !== false });

  const rComp = el('input', { className: 'input', value: recruiter.companyName || '', placeholder: 'Production House / Brand' });
  const rCat = el('select', { className: 'select' },
    CATALOG.recruiterCategories.map((c) => el('option', { value: c, selected: c === recruiter.category }, c))
  );
  const rCity = el('input', { className: 'input', value: recruiter.city || acc.city || 'Mumbai' });
  const rAbout = el('textarea', { className: 'textarea', value: recruiter.about || '', placeholder: 'Recent projects & casting focus' });

  const vType = el('select', { className: 'select' },
    CATALOG.verificationTypes.map((t) => el('option', { value: t }, t.replace('_', ' ')))
  );
  const vOrg = el('input', { className: 'input', placeholder: 'Organization / Credit Reference' });
  const vRef = el('input', { className: 'input', placeholder: 'IMDb / Portfolio / Studio Website' });

  return el('div', { className: 'stack' },
    el('div', { className: 'card card-gold row-between' },
      el('div', { className: 'row' },
        el('div', { className: 'avatar', style: 'width:54px; height:54px; font-size:22px;' }, (acc.fullName || 'C').charAt(0).toUpperCase()),
        el('div', {},
          el('strong', { style: 'color:#FFF; font-size:18px;' }, acc.fullName || ctx.state.user?.displayName || 'Castivo Member'),
          el('div', { className: 'gold-text small', style: 'font-weight:700;' }, `${acc.castivoId || 'CST-MEMBER'} • ${acc.role || 'TALENT'}`),
          el('div', { className: 'muted small' }, ctx.state.user?.email || ''),
        ),
      ),
      el('button', { type: 'button', className: 'btn btn-ghost btn-sm', onClick: ctx.signOut }, 'Sign Out'),
    ),

    ctx.state.isAdmin
      ? el('button', { type: 'button', className: 'btn btn-gold btn-full', onClick: () => ctx.navigate('admin') }, `🛡️ ${s.adminPanel}`)
      : null,

    el('div', { className: 'card stack' },
      el('strong', { style: 'color:#FFF;' }, 'Language (English / हिन्दी / বাংলা)'),
      el('div', { className: 'chip-row' },
        LANGUAGES.map((l) => el('button', {
          type: 'button',
          className: `chip${l.code === ctx.state.language ? ' active' : ''}`,
          onClick: () => ctx.setLanguage(l.code),
        }, l.nativeLabel))
      ),
    ),

    el('form', {
      className: 'card form-grid',
      onSubmit: async (e) => {
        e.preventDefault();
        await ctx.saveArtistProfile({
          displayName: aName.value,
          headline: aHeadline.value,
          category: aCat.value,
          city: aCity.value,
          state: aState.value,
          languages: aLangs.value,
          skills: aSkills.value,
          bio: aBio.value,
          publicProfile: aPublic.checked,
          hideSensitiveInfo: true,
        });
      },
    },
    el('div', { className: 'row-between' },
      el('h3', { className: 'display-title', style: 'font-size:18px;' }, 'Artist Portfolio'),
      el('span', { className: 'badge badge-gold' }, `${artist.profileCompleteness || 0}% complete`),
    ),
    el('div', { className: 'form-2col' },
      el('div', { className: 'field' }, el('label', {}, 'Display Name'), aName),
      el('div', { className: 'field' }, el('label', {}, 'Category'), aCat),
    ),
    el('div', { className: 'field' }, el('label', {}, 'Professional Headline'), aHeadline),
    el('div', { className: 'form-2col' },
      el('div', { className: 'field' }, el('label', {}, 'City'), aCity),
      el('div', { className: 'field' }, el('label', {}, 'State'), aState),
    ),
    el('div', { className: 'form-2col' },
      el('div', { className: 'field' }, el('label', {}, 'Languages'), aLangs),
      el('div', { className: 'field' }, el('label', {}, 'Skills'), aSkills),
    ),
    el('div', { className: 'field' }, el('label', {}, 'Bio'), aBio),
    el('label', { className: 'checkbox-row' }, aPublic, 'Show my portfolio publicly in Castivo Talent Discovery'),
    el('button', { type: 'submit', className: 'btn btn-gold btn-full' }, 'Save Artist Portfolio'),
    ),

    el('form', {
      className: 'card form-grid',
      onSubmit: async (e) => {
        e.preventDefault();
        await ctx.saveRecruiterProfile({
          companyName: rComp.value,
          category: rCat.value,
          city: rCity.value,
          state: acc.state || 'Maharashtra',
          about: rAbout.value,
        });
      },
    },
    el('h3', { className: 'display-title', style: 'font-size:18px;' }, 'Recruiter / Production Profile'),
    el('div', { className: 'form-2col' },
      el('div', { className: 'field' }, el('label', {}, 'Company / Name'), rComp),
      el('div', { className: 'field' }, el('label', {}, 'Category'), rCat),
    ),
    el('div', { className: 'field' }, el('label', {}, 'City'), rCity),
    el('div', { className: 'field' }, el('label', {}, 'About'), rAbout),
    el('button', { type: 'submit', className: 'btn btn-outline btn-full' }, 'Save Recruiter Profile'),
    ),

    el('div', { className: 'card stack' },
      el('h3', { className: 'display-title', style: 'font-size:18px;' }, `My Applications (${ctx.state.myApplications.length})`),
      ctx.state.myApplications.length
        ? ctx.state.myApplications.map((ap) =>
          el('div', { className: 'row-between', style: 'border-top:1px solid rgba(255,255,255,0.08); padding-top:8px;' },
            el('div', {},
              el('strong', { style: 'color:#FFF; font-size:14px;' }, ap.roleName),
              el('div', { className: 'muted small' }, ap.projectName),
            ),
            el('span', { className: 'badge badge-gold' }, ap.status),
          )
        )
        : el('div', { className: 'muted small' }, 'No applications submitted yet.'),
    ),

    ctx.state.recruiterApplications.length
      ? el('div', { className: 'card stack' },
        el('h3', { className: 'display-title', style: 'font-size:18px;' }, 'Incoming Applicants'),
        ctx.state.recruiterApplications.map((ap) =>
          el('div', { className: 'stack', style: 'border-top:1px solid rgba(255,255,255,0.08); padding-top:10px;' },
            el('div', { className: 'row-between' },
              el('strong', { style: 'color:#FFF;' }, `${ap.applicantName} → ${ap.roleName}`),
              el('span', { className: 'badge badge-gold' }, ap.status),
            ),
            el('div', { className: 'row wrap' },
              ['SHORTLISTED', 'AUDITION_INVITED', 'SELECTED', 'REJECTED'].map((st) =>
                el('button', {
                  type: 'button',
                  className: 'btn btn-ghost btn-sm',
                  onClick: () => ctx.updateAppStatus(ap.id, st),
                }, st.replace('_', ' '))
              )
            ),
          )
        ),
      )
      : null,

    el('form', {
      className: 'card form-grid',
      onSubmit: async (e) => {
        e.preventDefault();
        await ctx.submitVerification({
          requestedType: vType.value,
          organizationName: vOrg.value,
          documentReference: vRef.value,
          notes: 'Submitted via Castivo Web PWA',
        });
        vOrg.value = ''; vRef.value = '';
      },
    },
    el('h3', { className: 'display-title', style: 'font-size:18px;' }, 'Request Verified Badge'),
    el('div', { className: 'form-2col' },
      el('div', { className: 'field' }, el('label', {}, 'Verification Type'), vType),
      el('div', { className: 'field' }, el('label', {}, 'Organization'), vOrg),
    ),
    el('div', { className: 'field' }, el('label', {}, 'Credit / Reference URL'), vRef),
    el('button', { type: 'submit', className: 'btn btn-outline btn-full' }, 'Submit Verification Request'),
    ),

    el('div', { className: 'row wrap' },
      el('button', { type: 'button', className: 'btn btn-ghost', onClick: () => ctx.navigate('safety') }, `🛡️ ${s.safetyCenter}`),
      el('button', { type: 'button', className: 'btn btn-ghost', onClick: ctx.shareApp }, '↗ Share Web Link'),
      el('button', { type: 'button', className: 'btn btn-danger', onClick: ctx.requestDeletion }, 'Request Account Deletion'),
    ),
    el('p', { className: 'disclaimer-text' }, s.disclaimer),
  );
}

export function renderAdminView(ctx) {
  if (!ctx.state.isAdmin) {
    return el('div', { className: 'empty-state' },
      el('h3', {}, 'Restricted Access'),
      el('p', {}, 'Only the authorized Castivo Super Admin owner account can access this console.'),
      el('button', { type: 'button', className: 'btn btn-gold btn-sm', onClick: () => ctx.navigate('home') }, 'Return Home'),
    );
  }
  return el('div', { className: 'stack' },
    el('div', { className: 'row' },
      el('button', { type: 'button', className: 'icon-btn', onClick: () => ctx.navigate('profile') }, '←'),
      el('h1', { className: 'display-title', style: 'font-size:22px;' }, 'Super Admin Console'),
    ),
    el('div', { className: 'grid-4' },
      el('div', { className: 'card' }, el('div', { className: 'muted small' }, 'Users'), el('strong', { className: 'gold-text', style: 'font-size:24px;' }, String(ctx.state.adminUsers.length))),
      el('div', { className: 'card' }, el('div', { className: 'muted small' }, 'Verifications'), el('strong', { className: 'gold-text', style: 'font-size:24px;' }, String(ctx.state.adminVerifications.length))),
      el('div', { className: 'card' }, el('div', { className: 'muted small' }, 'Reports'), el('strong', { className: 'gold-text', style: 'font-size:24px;' }, String(ctx.state.adminReports.length))),
      el('div', { className: 'card' }, el('div', { className: 'muted small' }, 'Castings'), el('strong', { className: 'gold-text', style: 'font-size:24px;' }, String(ctx.state.castingCalls.length))),
    ),
    el('div', { className: 'section-heading' }, el('h2', {}, 'Verification Queue')),
    ctx.state.adminVerifications.length
      ? el('div', { className: 'stack' }, ctx.state.adminVerifications.map((v) =>
        el('div', { className: 'card stack' },
          el('div', { className: 'row-between' },
            el('strong', { style: 'color:#FFF;' }, `${v.userName} (${v.requestedType})`),
            el('span', { className: 'badge badge-gold' }, v.status),
          ),
          el('div', { className: 'muted small' }, `${v.organizationName || ''} • ${v.documentReference || ''}`),
          el('div', { className: 'row' },
            el('button', { type: 'button', className: 'btn btn-gold btn-sm', onClick: () => ctx.adminReview(v.id, v.userId, true) }, 'Approve'),
            el('button', { type: 'button', className: 'btn btn-danger btn-sm', onClick: () => ctx.adminReview(v.id, v.userId, false) }, 'Reject'),
          ),
        )
      ))
      : el('div', { className: 'empty-state' }, el('p', {}, 'No verification requests yet.')),
    el('div', { className: 'section-heading' }, el('h2', {}, 'Safety Reports')),
    ctx.state.adminReports.length
      ? el('div', { className: 'stack' }, ctx.state.adminReports.map((r) =>
        el('div', { className: 'card stack' },
          el('div', { className: 'row-between' },
            el('strong', { style: 'color:#FFF;' }, r.reason),
            el('span', { className: 'badge badge-gold' }, r.status),
          ),
          el('div', { className: 'muted small' }, `${r.targetType} • ${r.details || ''}`),
          el('div', { className: 'row' },
            el('button', { type: 'button', className: 'btn btn-outline btn-sm', onClick: () => ctx.adminResolve(r.id, 'REVIEWED') }, 'Mark Reviewed'),
            el('button', { type: 'button', className: 'btn btn-gold btn-sm', onClick: () => ctx.adminResolve(r.id, 'RESOLVED') }, 'Resolve'),
          ),
        )
      ))
      : el('div', { className: 'empty-state' }, el('p', {}, 'No safety reports yet.')),
  );
}
