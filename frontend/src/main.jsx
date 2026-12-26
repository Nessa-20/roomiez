import React, { useState, useEffect, useRef } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Routes, Route, Link, NavLink, Navigate, useNavigate, useLocation } from 'react-router-dom';
import { api, errorText } from './api';
import './style.css';
import {LiveBell, Chat, Score, Discuss, Withdraw, useLive} from './social';
const pretty = s => String(s ?? '').toLowerCase().replaceAll('_', ' ').replace(/^./, c => c.toUpperCase());
const money = n => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(n);
const criteria = [['cleanliness', 'Cleanliness', [1, 2, 3, 4, 5]], ['sleep', 'Sleep schedule', ['EARLY', 'NORMAL', 'NIGHT_OWL']], ['food', 'Food', ['VEG', 'NON_VEG', 'ANY']], ['smoking', 'Smoking', ['YES', 'NO']], ['drinking', 'Drinking', ['YES', 'NO']], ['workFromHome', 'Work from home', ['YES', 'NO']], ['guests', 'Guests', ['RARELY', 'SOMETIMES', 'OFTEN']], ['pets', 'Pets', ['YES', 'NO']]];
const defaults = { fullName: '', age: 18, type: 'NEED_ROOM', occupation: 'STUDENT', location: { id: '' }, budgetMin: 5000, budgetMax: 15000, moveInDate: '', bio: '', cleanliness: 3, sleep: 'NORMAL', food: 'ANY', smoking: 'NO', drinking: 'NO', workFromHome: 'NO', guests: 'SOMETIMES', pets: 'NO', ...Object.fromEntries(criteria.map(([k]) => [k + 'Importance', 'PREFERENCE'])) };
function ErrorBox({ message }) { return message ? <p className="error" role="alert">
      {message}
    </p> : null; }
function Loading() { return <div className="panel" aria-label="Loading" aria-busy="true">
      <div className="skeleton"/>
      <div className="skeleton short"/>
      <div className="skeleton"/>
    </div>; }
function Avatar({ name }) { return <div className="avatar">
      {name.trim().split(/\s+/).slice(0, 2).map(x => x[0]).join('')}
    </div>; }
function CozyArt() { return <div className="cozy-art" aria-hidden="true">
      <div className="art-sun"/>
      <div className="art-house">⌂</div>
      <div className="art-plant">✳</div>
      <div className="art-heart">♡</div>
      <span>Good things grow together.</span>
    </div>; }
function Landing({ token }) { return <div className="landing">
      <section className="hero editorial">
        <div className="hero-copy">
          <span className="eyebrow">✳ &nbsp; MADE FOR SHARED LIVING</span>
          <h1>Home is a<br /> <em>feeling.</em></h1>
          <p>Find your space. Find your people. Meet roommates who fit your budget, your routines and your little everyday rituals.</p>
          <Link className="button" to={token ? "/discover" : "/register"}>Find my people <span>↗</span></Link>
          <Link className="quiet" to={token ? "/discover" : "/login"}>
            {token ? "Go to Discover" : "I already have an account"}
          </Link>
        </div>
        <div className="hero-visual">
          <div className="interior-photo"/>
          <div className="photo-caption">01 / THE ART OF LIVING TOGETHER</div>
          <div className="floating-ticket">
            <span>♡</span>
            <div>
              <b>More than a room.</b>
              <small>A place to belong.</small>
            </div>
          </div>
          <div className="seal">GOOD<br />TOGETHER<br />✳</div>
        </div>
      </section>
      <div className="ticker" aria-label="Matching features">
        <div>
          {Array.from({ length: 4 }, (_, i) => <span key={i}>SHARED SPACES ✳ REAL COMPATIBILITY ✳ MUTUAL CONNECTIONS ✳ </span>)}
        </div>
      </div>
      <section className="story">
        <div>
          <span className="eyebrow">THE ROOMIEZ WAY / 01</span>
          <h2>Less searching.<br /><em>More belonging.</em></h2>
        </div>
        <p>Because sharing a home is about more than splitting the rent. Find a shared rhythm before you share a key.</p>
      </section>
      <section className="features editorial-features">
        {[['01', 'Tell us about you', 'Your budget, location and lifestyle.', '⌂'], ['02', 'Find your fit', 'See exactly why you match.', '✳'], ['03', 'Make it mutual', 'Connect only when both say yes.', '♡']].map(([n, t, d, icon]) => <article className="panel" key={n}>
          <span className="eyebrow">/ {n}</span>
          <div className="feature-icon">
            {icon}
          </div>
          <h2>
            {t}
          </h2>
          <p>
            {d}
          </p>
        </article>)}
      </section>
      <section className="closing">
        <h2>Your next chapter<br />starts at home.</h2>
        <Link className="button" to={token ? "/discover" : "/register"}>Get started ↗</Link>
      </section>
    </div>; }
function Auth({ register, onLogin }) { const nav = useNavigate(); const [data, setData] = useState({ email: '', phone: '', password: '' }); const [error, setError] = useState(''); const [busy, setBusy] = useState(false); async function submit(e) { e.preventDefault(); setBusy(true); setError(''); try {
    const { data: r } = await api.post('/auth/' + (register ? 'register' : 'login'), data);
    onLogin(r.token);
    nav(register ? '/onboarding' : '/dashboard', { replace: true });
}
catch (e) {
    setError(errorText(e));
}
finally {
    setBusy(false);
} } return <section className="auth-layout">
      <div className="auth-visual">
        <span>THE GOOD KIND OF COMPANY.</span>
        <h2>Make room<br />for more.</h2>
      </div>
      <div className="panel narrow">
        <span className="eyebrow">WELCOME HOME</span>
        <h1>
          {register ? 'Make yourself at home.' : 'Good to see you.'}
        </h1>
        <form onSubmit={submit}>
          <label>Email<input required type="email" value={data.email} onChange={e => setData({ ...data, email: e.target.value })}/></label>
          {register && <label>Phone<input required pattern="[0-9]{10}" inputMode="numeric" value={data.phone} onChange={e => setData({ ...data, phone: e.target.value })}/></label>}
          <label>Password<input required type="password" minLength={register ? 8 : undefined} maxLength={72} value={data.password} onChange={e => setData({ ...data, password: e.target.value })}/></label>
          <ErrorBox message={error}/>
          <button disabled={busy}>
            {busy ? 'Please wait…' : register ? 'Create account' : 'Sign in'}
          </button>
        </form>
        <p>
          {register ? 'Already registered?' : 'New here?'} 
          <Link to={register ? '/login' : '/register'}>
            {register ? 'Sign in' : 'Create an account'}
          </Link>
        </p>
        {!register && <small>Demo: demo1@roomiez.example / Demo@123</small>}
      </div>
    </section>; }
function ProfileForm({ edit }) { const nav = useNavigate(); const [p, setP] = useState(defaults); const [locations, setLocations] = useState([]); const [step, setStep] = useState(0); const [loading, setLoading] = useState(true); const [error, setError] = useState(''); const [busy, setBusy] = useState(false); useEffect(() => { let active = true; async function load() { try {
    const l = await api.get('/locations');
    if (active)
        setLocations(l.data);
    if (edit) {
        const r = await api.get('/profile/me');
        if (active)
            setP(r.data);
    }
}
catch (e) {
    if (active) {
        if (edit && e.response?.status === 404)
            nav('/onboarding');
        else
            setError(errorText(e));
    }
}
finally {
    if (active)
        setLoading(false);
} } load(); return () => { active = false; }; }, [edit, nav]); const change = (k, v) => setP(old => ({ ...old, [k]: v })); const field = (k, label, type = 'text', attrs = {}) => <label>
      {label}
      <input required type={type} value={p[k]} {...attrs} onChange={e => change(k, type === 'number' ? Number(e.target.value) : e.target.value)}/>
    </label>; const select = (k, label, options) => <label>
      {label}
      <select value={p[k]} onChange={e => change(k, k === 'cleanliness' ? Number(e.target.value) : e.target.value)}>
        {options.map(v => <option key={v} value={v}>
          {pretty(v)}
        </option>)}
      </select>
    </label>; async function submit(e) { e.preventDefault(); setError(''); if ((edit || step === 1) && p.budgetMax < p.budgetMin) {
    setError('Maximum budget must be at least minimum budget.');
    return;
} if (!edit && step < 3) {
    setStep(step + 1);
    return;
} setBusy(true); try {
    const { budgetValid, id, ...body } = p;
    await api.put('/profile/me', { ...body, location: { id: Number(p.location.id) } });
    nav('/profile', { replace: true, state: { notice: edit ? 'Profile updated!' : 'Your profile is ready!', celebrate: !edit } });
}
catch (e) {
    setError(errorText(e));
}
finally {
    setBusy(false);
} } if (loading)
    return <Loading />; const groups = [...new Set(locations.map(l => l.city + ' · ' + l.zone))]; return <section className="panel form-panel">
      <span className="eyebrow">
        {edit ? 'YOUR SPACE' : `STEP ${step + 1} OF 4`}
      </span>
      <h1>
        {edit ? 'Edit profile' : ['Tell us about yourself', 'Where feels like home?', 'Your everyday rhythm', 'A little more about you'][step]}
      </h1>
      {!edit && <div className="progress">
        <i style={{ width: `${(step + 1) * 25}%` }}/>
      </div>}
      <form onSubmit={submit}>
        {(edit || step === 0) && <div className="fields">
          {field('fullName', 'Full name', 'text', { maxLength: 100 })}
          {field('age', 'Age', 'number', { min: 18, max: 100 })}
          {select('type', 'I am looking for', ['NEED_ROOM', 'HAVE_ROOM'])}
          {select('occupation', 'Occupation', ['STUDENT', 'PROFESSIONAL', 'FRESHER'])}
        </div>}
        {(edit || step === 1) && <div className="fields">
          <label>Area / station<select required value={p.location.id} onChange={e => change('location', { id: e.target.value })}>
              <option value="">Choose an area</option>
              {groups.map(g => <optgroup key={g} label={g}>
                {locations.filter(l => l.city + ' · ' + l.zone === g).map(l => <option key={l.id} value={l.id}>
                  {l.area}
                </option>)}
              </optgroup>)}
            </select></label>
          {field('budgetMin', 'Minimum monthly budget (₹)', 'number', { min: 0 })}
          {field('budgetMax', 'Maximum monthly budget (₹)', 'number', { min: 1 })}
          {field('moveInDate', 'Move-in date', 'date')}
        </div>}
        {(edit || step === 2) && <div className="lifestyle">
          {criteria.map(([k, label, options]) => <div className="criterion" key={k}>
            <div className="choice-label">
              {label}
            </div>
            <div className="choice-row" role="group" aria-label={label}>
              {options.map(v => <button key={v} type="button" aria-pressed={p[k] === v} className={p[k] === v ? "chosen" : "secondary"} onClick={() => change(k, v)}>
                {pretty(v)}
              </button>)}
            </div>
            <label className="toggle"><input type="checkbox" checked={p[k + 'Importance'] === 'DEALBREAKER'} onChange={e => change(k + 'Importance', e.target.checked ? 'DEALBREAKER' : 'PREFERENCE')}/> Dealbreaker</label>
          </div>)}
        </div>}
        {(edit || step === 3) && <label>Short bio<textarea required maxLength={500} rows={5} value={p.bio} onChange={e => change('bio', e.target.value)}/><small>{p.bio.length}/500</small></label>}
        <ErrorBox message={error}/>
        <div className="actions">
          {!edit && step > 0 && <button type="button" className="secondary" onClick={() => setStep(step - 1)}>Back</button>}
          <button disabled={busy || !locations.length}>
            {busy ? 'Saving…' : edit || step === 3 ? 'Save profile' : 'Continue →'}
          </button>
        </div>
      </form>
    </section>; }
function ProfileView() {
    const nav = useNavigate();
    const location = useLocation();
    const [profile, setProfile] = useState(null);
    const [error, setError] = useState('');
    const [notice, setNotice] = useState(location.state?.notice || '');
    const [celebrate, setCelebrate] = useState(!!location.state?.celebrate);
    useEffect(() => {
        let active = true;
        api.get('/profile/me').then(r => { if (active)
            setProfile(r.data); }).catch(e => {
            if (!active)
                return;
            if (e.response?.status === 404)
                nav('/onboarding', { replace: true });
            else
                setError(errorText(e));
        });
        return () => { active = false; };
    }, [nav]);
    useEffect(() => {
        if (location.state?.notice)
            nav('/profile', { replace: true, state: null });
    }, [location.state, nav]);
    if (error)
        return <ErrorBox message={error}/>;
    if (!profile)
        return <Loading />;
    const p = profile;
    const icons = ['✳', '☾', '♨', '♧', '◇', '⌂', '♡', '🐾'];
    const dealbreakers = criteria.filter(([k]) => p[k + 'Importance'] === 'DEALBREAKER');
    return <section className="my-profile">
    
      <span className="eyebrow">YOUR SPACE / YOUR STORY</span>
    
      <h1>Make yourself <em>at home.</em></h1>
    
      {notice && <div className="profile-notice" role="status">
        <span>✓ {notice}</span>
        <button type="button" className="secondary" aria-label="Dismiss notification" onClick={() => { setNotice(''); setCelebrate(false); }}>×</button>
      </div>}
    
      <article className="panel profile-cover">
      
        {celebrate && Array.from({ length: 18 }, (_, i) => <i aria-hidden="true" className="profile-confetti" key={i} style={{ left: (i * 37 % 100) + '%', animationDelay: (i % 5) * .12 + 's', background: ['#936b55', '#a8b69a', '#eac1ae'][i % 3] }}/>)}
      
        <Avatar name={p.fullName}/>
      
        <div>
          <span className="eyebrow">ROOMIEZ / MY PROFILE</span>
          <h2>{p.fullName}, {p.age}</h2>
          <p>{pretty(p.occupation)} · {p.location?.area}, {p.location?.city}</p>
          <span className="chip MATCH">
            {p.type === 'HAVE_ROOM' ? 'Have a room' : 'Looking for a room'}
          </span>
        </div>
    
      </article>
    
      <div className="profile-facts">
        <article className="panel">
          <span className="eyebrow">MONTHLY BUDGET</span>
          <h2>{money(p.budgetMin)} – {money(p.budgetMax)}</h2>
        </article>
        <article className="panel">
          <span className="eyebrow">MOVE-IN DATE</span>
          <h2>
            {p.moveInDate || 'Not specified'}
          </h2>
        </article>
      </div>
    
      <article className="panel profile-bio">
        <span className="eyebrow">ABOUT ME</span>
        <h2>A little about me.</h2>
        <p>
          {p.bio}
        </p>
      </article>
    
      <h2>My everyday rhythm.</h2>
    
      <div className="profile-lifestyle">
        {criteria.map(([k, label], i) => <article className="panel profile-trait" key={k}>
          <span className="trait-icon" aria-hidden="true">
            {icons[i]}
          </span>
          <div>
            <small>
              {label}
            </small>
            <strong>
              {k === 'cleanliness' ? `${p[k]} / 5` : pretty(p[k])}
            </strong>
            <small>
              {p[k + 'Importance'] === 'DEALBREAKER' ? 'Dealbreaker' : 'Preference'}
            </small>
          </div>
        </article>)}
      </div>
    
      <article className="panel profile-deals">
        <h2>My non-negotiables.</h2>
        {dealbreakers.length ? <div className="chips">
          {dealbreakers.map(([k, label]) => <span className="chip DEALBREAKER" key={k}>{label}: {pretty(p[k])}</span>)}
        </div> : <p>No dealbreakers selected.</p>}
      </article>
    
      <div className="profile-buttons">
        <Link className="button secondary" to="/profile/edit">Edit profile</Link>
        <Link className="button" to="/discover">Discover people →</Link>
      </div>
  
    </section>;
}
function Discover() { const nav = useNavigate(); const [items, setItems] = useState(null); const [error, setError] = useState(''); const [motion, setMotion] = useState(''); const [match, setMatch] = useState(null); const start = useRef(null); const timer = useRef(null); useEffect(() => { let active = true; api.get('/discover').then(r => { if (active)
    setItems(r.data); }).catch(e => { if (active) {
    if (e.response?.status === 404)
        nav('/onboarding');
    else
        setError(errorText(e));
} }); return () => { active = false; clearTimeout(timer.current); }; }, [nav]); const item = items?.[0]; async function swipe(action) { if (!item || motion || match)
    return; setError(''); setMotion(action); try {
    const r = await api.post('/swipes', { targetId: item.userId, action });
    timer.current = setTimeout(() => { setItems(old => old.slice(1)); setMotion(''); if (r.data.matched)
        setMatch(item); }, 350);
}
catch (e) {
    setMotion('');
    setError(errorText(e));
} } return <section className="discover">
      <aside className="discover-side">
        <CozyArt />
        <h2>Home starts with the right people.</h2>
        <p>Find a shared rhythm, not just a shared rent.</p>
      </aside>
      <span className="eyebrow">PEOPLE WHO FIT YOUR LIFE</span>
      <h1>Find your people.</h1>
      <ErrorBox message={error}/>
      {!items && !error && <Loading />}
      {items && !item && (
    <div className="panel empty discover-empty">
        <div className="empty-icon">✓</div>

        <h2>You're all caught up!</h2>

        <p>
            Good connections take time.
            Give skipped profiles a second chance.
        </p>

        <div className="empty-actions">
            <Link className="button" to="/skipped">
                ↶ Review skipped profiles
            </Link>

            <Link className="button secondary" to="/matches">
                ♡ View matches
            </Link>
        </div>
    </div>
)}
      {item && <>
        <p>{items.length} suggestions remaining</p>
        <article key={item.userId} className={'panel swipe-card ' + motion} onPointerDown={e => { if (e.target.closest('button,summary,a'))
    return; start.current = e.clientX; }} onPointerUp={e => { if (start.current !== null) {
    const dx = e.clientX - start.current;
    start.current = null;
    if (Math.abs(dx) > 80)
        swipe(dx > 0 ? 'LIKE' : 'SKIP');
} }} onPointerCancel={() => { start.current = null; }}>
          <div className="profile-top">
            <span className="profile-kicker">ROOMIEZ / DISCOVER</span>
            <Avatar name={item.profile.fullName}/>
            <Score score={item.score}/>
          </div>
          <h2 className="person-name">{item.profile.fullName}, {item.profile.age}</h2>
          <p>{pretty(item.profile.occupation)} · {pretty(item.profile.type)}</p>
          <p>⌖ {item.profile.location.area}, {item.profile.location.city}</p>
          <strong>{money(item.profile.budgetMin)} – {money(item.profile.budgetMax)} / month</strong>
          <p>Move in: {item.profile.moveInDate}</p>
          <p>
            {item.profile.bio}
          </p>
          <h3>Why this match?</h3><div className="fit-summary"><span>Overall compatibility</span><strong>{Math.round(item.score)}%</strong></div><div className="progress" role="progressbar" aria-label="Overall compatibility" aria-valuenow={Math.round(item.score)} aria-valuemin={0} aria-valuemax={100}><i style={{width: item.score + '%'}}/></div>
          <div className="chips">
            {item.breakdown.map(b => <span key={b.label} className={'chip ' + b.status} title={`${b.firstValue} / ${b.secondValue}`}>{b.label} · {pretty(b.status)}</span>)}
          </div>
          <details>
            <summary>See score breakdown</summary>
            {item.breakdown.map(b => <div className="breakdown" key={b.label}>
              <span>
                {b.label}
                <small>{String(b.firstValue)} / {String(b.secondValue)}</small>
              </span>
              <strong>{Number(b.points).toFixed(1)} pts</strong>
            </div>)}
          </details>
          {motion === 'LIKE' && <div className="heart-burst">♥</div>}
        </article>
        <div className="swipe-actions">
          <button className="secondary" disabled={!!motion || !!match} onClick={() => swipe('SKIP')}>× Skip</button>
          <button disabled={!!motion || !!match} onClick={() => swipe('LIKE')}>♡ Like</button><Discuss peer={item.userId}/>
        </div>
      </>}
      {match && <div className="overlay">
        <section className="panel modal" role="dialog" aria-modal="true" aria-label="Mutual match">
          {Array.from({ length: 18 }, (_, i) => <i className="confetti" key={i} style={{ left: (i * 37 % 100) + '%', animationDelay: (i % 5) * .12 + 's', background: ['#936b55', '#a8b69a', '#e7d3c0'][i % 3] }}/>)}
          <Avatar name={match.profile.fullName}/>
          <h1>It's a match!</h1>
          <p>You and {match.profile.fullName} liked each other.</p>
          <Link className="button" to="/matches">View contact details</Link>
          <button className="secondary" onClick={() => setMatch(null)}>Keep discovering</button>
        </section>
      </div>}
    </section>; }
function SkippedProfiles() {
    const [items, setItems] = useState(null);
    const [error, setError] = useState('');
    const [busy, setBusy] = useState(null);
    const [notice, setNotice] = useState('');
    useEffect(() => {
        api.get('/swipes/skipped')
            .then(r => setItems(r.data))
            .catch(e => setError(errorText(e)));
    }, []);
    async function restore(item) {
        setBusy(item.userId);
        setError('');
        setNotice('');
        try {
            await api.delete('/swipes/skipped/' + item.userId);
            setItems(old => old.filter(p => p.userId !== item.userId));
            setNotice(item.profile.fullName.trim() +
                ' is back in Discover!');
        }
        catch (e) {
            setError(errorText(e));
        }
        finally {
            setBusy(null);
        }
    }
    return (<section className="skipped-page">
      
      <span className="eyebrow">
        EVERYONE DESERVES A SECOND LOOK
      </span>

      
      <h1>A second chance.</h1>

      
      <p>
        Changed your mind? Rediscover people
        you've previously skipped.
      </p>

      
      <ErrorBox message={error}/>

      
      {notice && (<div className="profile-notice" role="status">
          ✓ {notice}
        </div>)}

      
      {!items && !error && <Loading />}

      
      {items?.length === 0 && (<div className="panel empty">
          
        <h2>No skipped profiles.</h2>
          
        <p>Your skipped profiles will appear here.</p>
          
        <Link to="/discover">Discover people →</Link>
        
      </div>)}

      
      {items && (<p>{items.length} skipped profiles</p>)}

      
      <div className="skipped-grid">
        
        {items?.map(item => (<article className="panel skipped-card" key={item.userId}>

            
          <div className="skipped-top">
              
            <Avatar name={item.profile.fullName}/>
              
            <span className="chip MATCH">
                {Math.round(item.score)}% compatible
              </span>
            
          </div>

            
          <h2>
              {item.profile.fullName}, {item.profile.age}
            </h2>

            
          <p>
            {pretty(item.profile.occupation)}
          </p>

            
          <p>⌖ {item.profile.location.area}</p>

            
          <strong>
              {money(item.profile.budgetMin)} –
              {money(item.profile.budgetMax)}
            </strong>

            
          <p>
            {item.profile.bio}
          </p>

            
          <button className="secondary" disabled={busy !== null} onClick={() => restore(item)}>
              
            {busy === item.userId
                ? 'Restoring…'
                : '↶ Restore to Discover'}
            
          </button>

          
        </article>))}
      
      </div>
    
    </section>);
}
function Matches() { const revision=useLive(); const [items, setItems] = useState(null); const [error, setError] = useState(''); useEffect(() => { let active = true; api.get('/matches').then(r => { if (active)
    setItems(r.data); }).catch(e => { if (active)
    setError(errorText(e)); }); return () => { active = false; }; }, [revision]); return <section className="matches-page">
      <span className="eyebrow">BETTER TOGETHER</span>
      <h1>Your matches.</h1>
      <ErrorBox message={error}/>
      {!items && !error && <Loading />}
      {items?.length === 0 && <div className="panel empty">
        <h2>No mutual matches yet.</h2>
        <p>Good connections take time.</p>
        <Link to="/discover">Discover people →</Link>
      </div>}
      <div className="features">
        {items?.map(m => <article className="panel" key={m.matchId}>
          <Avatar name={m.profile.fullName}/><Score score={m.score}/>
          <h2>{m.profile.fullName}, {m.profile.age}</h2>
          <p>{m.profile.location.area}, {m.profile.location.city}</p>
          <span className="chip MATCH">Mutual match · Contact unlocked</span>
          <div className="contact-actions"><Link className="button" to={`/messages?peer=${m.userId}&mode=MATCH`}>Chat</Link><Withdraw peer={m.userId} mutual onDone={()=>setItems(old=>old.filter(x=>x.userId!==m.userId))}/>
            <a className="button secondary" href={'mailto:' + m.email}>✉ {m.email}</a>
            <a className="button secondary" href={'tel:' + m.phone}>☎ {m.phone}</a>
          </div>
        </article>)}
      </div>
    </section>; }
function Dashboard() {
    const revision=useLive();
    const nav = useNavigate();
    const [data, setData] = useState(null);
    const [error, setError] = useState('');
    useEffect(() => {
        let active = true;
        api.get('/dashboard').then(r => { if (active) setData(r.data); }).catch(e => {
            if (!active) return;
            if (e.response?.status === 404) nav('/onboarding', { replace: true });
            else setError(errorText(e));
        });
        return () => { active = false; };
    }, [nav, revision]);
    if (error) return <ErrorBox message={error}/>;
    if (!data) return <Loading/>;
    const stats = [
        ['✳', 'Discover', data.discoverCount, '/discover'],
        ['♡', 'Likes sent', data.likesSentCount, '/likes?tab=sent'],
        ['♥', 'Likes received', data.likesReceivedCount, '/likes?tab=received'],
        ['⌂', 'Mutual matches', data.matchesCount, '/matches'],
        ['↶', 'Skipped profiles', data.skippedCount, '/skipped']
    ];
    return <section className="v4-page dashboard-page">
        <div className="dashboard-hero"><div><span className="eyebrow">YOUR ROOMIEZ SPACE</span>
        <h1>Welcome home, <em>{data.fullName.split(' ')[0]}.</em></h1>
        <p>A little closer to finding your people.</p><Link className="button" to="/discover">Explore people ↗</Link></div><div className="dashboard-art" aria-hidden="true"/></div>
        <h2>Your journey.</h2><div className="stats-grid">{stats.map(([icon, label, count, path]) => <Link className="panel stat-card" key={label} to={path}><span className="stat-icon">{icon}</span><strong>{count}</strong><span>{label} ↗</span></Link>)}</div>
        <div className="panel dashboard-note"><h2>Good things grow together.</h2><p>Contact details are shared only after a mutual like.</p><Link className="button" to="/profile">
    View your profile →
</Link></div>
    </section>;
}
function Likes() {
    const liveRevision=useLive();
    const location = useLocation();
    const tab = new URLSearchParams(location.search).get('tab') === 'sent' ? 'sent' : 'received';
    const [result, setResult] = useState(null);
    const items = result?.tab === tab ? result.items : null;
    const [error, setError] = useState('');
    const [busy, setBusy] = useState(null);
    const [match, setMatch] = useState(null);
    const [revision, setRevision] = useState(0);
    useEffect(() => {
        let active = true;
        setError('');
        api.get('/likes/' + tab).then(r => { if (active) setResult({tab, items:r.data}); }).catch(e => { if (active) setError(errorText(e)); });
        return () => { active = false; };
    }, [tab, revision, liveRevision]);
    async function likeBack(item) {
        if (busy !== null) return;
        setBusy(item.userId); setError('');
        try {
            const r = await api.post('/swipes', { targetId: item.userId, action: 'LIKE' });
            if (r.data.matched) setMatch(item);
            setRevision(n => n + 1);
        } catch (e) { setError(errorText(e)); }
        finally { setBusy(null); }
    }
    return <section className="v4-page dashboard-page"><span className="eyebrow">CONNECTIONS IN BLOOM</span><h1>Little sparks.</h1><p>See who caught your eye and who noticed you.</p>
        <div className="likes-tabs">{['received','sent'].map(t => <Link key={t} className={'button ' + (tab === t ? '' : 'secondary')} aria-current={tab === t ? 'page' : undefined} to={'/likes?tab=' + t}>{t === 'received' ? '♥ Likes received' : '♡ Likes sent'}</Link>)}</div>
        <ErrorBox message={error}/>{!items && !error && <Loading/>}
        {items?.length === 0 && <div className="panel empty"><h2>No {tab === 'sent' ? 'sent' : 'received'} likes yet.</h2><p>Every connection starts somewhere.</p><Link to="/discover">Discover people →</Link></div>}
        <div className="skipped-grid">{items?.map(item => <article className="panel skipped-card" key={item.userId}><div className="skipped-top"><Avatar name={item.profile.fullName}/><Score score={item.score}/></div><h2>{item.profile.fullName}, {item.profile.age}</h2><p>{pretty(item.profile.occupation)} · {pretty(item.profile.type)}</p><p>⌖ {item.profile.location.area}</p><strong>{money(item.profile.budgetMin)} – {money(item.profile.budgetMax)}</strong><p>{item.profile.bio}</p>
        {item.mutual ? <Link className="button secondary match-view-btn" to="/matches">
    View match →
</Link> : tab === 'sent' ? <span className="chip">Awaiting a mutual like</span> : item.canLikeBack ? <button disabled={busy !== null} onClick={() => likeBack(item)}>{busy === item.userId ? 'Connecting…' : '♥ Like back'}</button> : <Link className="button secondary" to="/skipped">Review skipped profiles</Link>}
        {(tab === 'sent' || item.mutual) && <Withdraw peer={item.userId} mutual={item.mutual} onDone={()=>setResult(old=>old?.tab===tab?{...old,items:old.items.filter(x=>x.userId!==item.userId)}:old)}/>} {!item.mutual && <Discuss peer={item.userId}/>}
        </article>)}</div>
        {match && <div className="overlay"><section className="panel modal" role="dialog" aria-modal="true" aria-label="Mutual match">{Array.from({length:18},(_,i)=><i className="confetti" key={i} style={{left:(i*37%100)+'%',animationDelay:(i%5)*.12+'s',background:['#936b55','#a8b69a','#e7d3c0'][i%3]}}/>)}<Avatar name={match.profile.fullName}/><h1>It's a match!</h1><p>You and {match.profile.fullName} liked each other.</p><Link className="button" to="/matches">View contact details</Link><button className="secondary" onClick={()=>setMatch(null)}>Close</button></section></div>}
    </section>;
}

function App() {
    const [token, setToken] = useState(() => sessionStorage.getItem('roomiezToken'));
    const nav = useNavigate();
    function login(t) { sessionStorage.setItem('roomiezToken', t); setToken(t); }
    function logout() { sessionStorage.removeItem('roomiezToken'); setToken(null); nav('/'); }
    const guard = el => token ? el : <Navigate to="/login" replace/>;
    return <>
      <header>
        <Link className="brand" to="/">roomiez<span>.</span></Link>
        {token ? <>
          <nav>
            <NavLink to="/dashboard">Home</NavLink>
            <NavLink to="/discover">Discover</NavLink>
            <NavLink to="/likes">Likes</NavLink>
            <NavLink to="/skipped">Skipped</NavLink>
            <NavLink to="/matches">Matches</NavLink>
            <NavLink to="/profile">My profile</NavLink><NavLink to="/messages">Messages</NavLink>
          </nav>
          <LiveBell token={token}/><button className="secondary" onClick={logout}>Sign out</button>
        </> : <Link className="quiet" to="/login">Sign in ↗</Link>}
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Landing token={token}/>}/>
          <Route path="/login" element={token
            ? <Navigate to="/dashboard" replace/>
            : <Auth key="login" onLogin={login}/>}/>
          <Route path="/register" element={token
            ? <Navigate to="/dashboard" replace/>
            : <Auth key="register" register onLogin={login}/>}/>
          <Route path="/onboarding" element={guard(<ProfileForm key="new"/>)}/>
          <Route path="/profile" element={guard(<ProfileView />)}/>
          <Route path="/profile/edit" element={guard(<ProfileForm key="edit" edit/>)}/>
          <Route path="/dashboard" element={guard(<Dashboard />)}/>
          <Route path="/likes" element={guard(<Likes />)}/>
          <Route path="/discover" element={guard(<Discover />)}/>
          <Route path="/skipped" element={guard(<SkippedProfiles />)}/>
          <Route path="/matches" element={guard(<Matches />)}/><Route path="/messages" element={guard(<Chat />)}/>
          <Route path="*" element={<Navigate to="/" replace/>}/>
        </Routes>
      </main>
      <footer>roomiez. · Find your space. Find your people.</footer>
    </>;
}
createRoot(document.getElementById('root')).render(<BrowserRouter>
      <App />
    </BrowserRouter>);
