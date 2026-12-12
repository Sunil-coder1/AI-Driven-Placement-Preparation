import { useEffect, useMemo, useState } from 'react'
import ReactMarkdown from 'react-markdown'
import {
  Activity,
  AlertCircle,
  ArrowRight,
  ArrowUpRight,
  Award,
  Bell,
  BrainCircuit,
  BriefcaseBusiness,
  CheckCircle2,
  ChevronRight,
  Clock3,
  FileText,
  Gauge,
  GraduationCap,
  LayoutDashboard,
  LogOut,
  Menu,
  RefreshCw,
  ScanSearch,
  ShieldCheck,
  Sparkles,
  Target,
  TrendingUp,
  Upload,
  X,
} from 'lucide-react'
function ResetPasswordPage() {
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const submit = async (e) => {
    e.preventDefault()

    setMessage('')
    setError('')

    if (password.length < 6) {
      setError('Password must be at least 6 characters long.')
      return
    }

    if (password !== confirmPassword) {
      setError('Passwords do not match.')
      return
    }

    const params = new URLSearchParams(window.location.search)
    const token = params.get('token')

    if (!token) {
      setError('Invalid password reset link.')
      return
    }

    setBusy(true)

    try {
      const response = await fetch('/api/students/reset-password', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          token,
          password,
        }),
      })

      const responseText = await response.text()

      let data = {}

      try {
        data = responseText
          ? JSON.parse(responseText)
          : {}
      } catch {
        data = {}
      }

      if (!response.ok) {
        throw new Error(
          data.error ||
          data.message ||
          responseText ||
          'Unable to reset password.'
        )
      }

      setMessage(
        'Password reset successfully. You can now sign in with your new password.'
      )

      setPassword('')
      setConfirmPassword('')
    } catch (err) {
      setError(
        err.message ||
        'Unable to reset password.'
      )
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-glow auth-glow-one" />
      <div className="auth-glow auth-glow-two" />

      <div className="login-card">
        <span className="eyebrow">
          PASSWORD RESET
        </span>

        <h2>
          Create a new password
        </h2>

        <p>
          Enter a new password for your AI Placement Preparation account.
        </p>

        <form onSubmit={submit}>
          <label>New password</label>

          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="Enter new password"
            minLength={6}
            required
          />

          <label>Confirm new password</label>

          <input
            type="password"
            value={confirmPassword}
            onChange={(e) => setConfirmPassword(e.target.value)}
            placeholder="Confirm new password"
            minLength={6}
            required
          />

          <button
            className="primary-btn full"
            disabled={busy}
          >
            {busy ? 'Resetting password…' : 'Reset Password'}
            <ArrowRight size={17} />
          </button>
        </form>

        {error && (
          <div className="error-box">
            <AlertCircle size={16} />
            {error}
          </div>
        )}

        {message && (
          <div className="success-box">
            <CheckCircle2 size={16} />
            {message}
          </div>
        )}

        <div className="secure-note">
          <ShieldCheck size={15} />
          Secure password reset
        </div>
      </div>
    </div>
  )
}

const NAV_ITEMS = [
  { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { id: 'resume', label: 'Resume Analysis', icon: FileText },
  { id: 'jobs', label: 'Job Matching', icon: BriefcaseBusiness },
  { id: 'aptitude', label: 'Aptitude Assessment', icon: GraduationCap },
  { id: 'skills', label: 'Skill Gap Analysis', icon: Target },
  { id: 'career', label: 'Career Guidance', icon: BrainCircuit },
  { id: 'performance', label: 'Performance Tracking', icon: TrendingUp },
]

function scoreFromObject(obj) {
  const candidates = [
    obj?.atsScore,
    obj?.matchScore,
    obj?.score,
    obj?.percentage,
    obj?.similarityScore,
  ]

  for (const value of candidates) {
    const n = Number(value)

    if (Number.isFinite(n)) {
      return Math.round(n <= 1 ? n * 100 : n)
    }
  }

  return null
}

function listFromObject(obj, keys) {
  for (const key of keys) {
    if (Array.isArray(obj?.[key])) {
      return obj[key]
    }

    if (typeof obj?.[key] === 'string') {
      return obj[key]
        .split(',')
        .map((x) => x.trim())
        .filter(Boolean)
    }
  }

  return []
}

function apiHeaders(token, json = false) {
  const headers = {}

  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  if (json) {
    headers['Content-Type'] = 'application/json'
  }

  return headers
}

function formatDate(value) {
  if (!value) {
    return ''
  }

  try {
    return new Date(value).toLocaleString()
  } catch {
    return value
  }
}

function App() {

  if (window.location.pathname === '/reset-password') {
    return <ResetPasswordPage />
  }

  const [email, setEmail] = useState(
    localStorage.getItem('studentEmail') || ''
  )

  const [token, setToken] = useState(
    sessionStorage.getItem('jwtToken') || ''
  )

  const [skillGap, setSkillGap] = useState(null)

  const [activePage, setActivePage] = useState('dashboard')
  const [mobileNav, setMobileNav] = useState(false)
  const [showCreateAccount, setShowCreateAccount] = useState(false)

  const login = (newToken, userEmail) => {
    sessionStorage.setItem('jwtToken', newToken)
    localStorage.setItem('studentEmail', userEmail)

    setToken(newToken)
    setEmail(userEmail)
    setShowCreateAccount(false)
  }

  useEffect(() => {
    const params =
      new URLSearchParams(window.location.search)

    const googleToken =
      params.get('googleToken')

    const googleEmail =
      params.get('email')

    if (googleToken && googleEmail) {
      login(
        googleToken,
        googleEmail
      )

      window.history.replaceState(
        {},
        document.title,
        '/'
      )
    }
  }, [])

  const logout = () => {
    sessionStorage.removeItem('jwtToken')
    localStorage.removeItem('studentEmail')

    setToken('')
    setEmail('')
    setActivePage('dashboard')
    setShowCreateAccount(false)
  }

  const authenticated = Boolean(token)

  if (!authenticated) {

    if (showCreateAccount) {
      return (
        <CreateAccountPage
          onBackToLogin={() =>
            setShowCreateAccount(false)
          }
        />
      )
    }

    return (
      <LoginPage
        onLogin={login}
        onCreateAccount={() =>
          setShowCreateAccount(true)
        }
        onForgotPassword={async (email) => {

          if (!email.trim()) {
            alert(
              'Please enter your email address first.'
            )
            return
          }

          try {

            const response = await fetch(
              `/api/students/forgot-password?email=${encodeURIComponent(email)}`,
              {
                method: 'POST',
              }
            )

            const message =
              await response.text()

            if (!response.ok) {
              throw new Error(
                message ||
                'Unable to send password reset email.'
              )
            }

            setMessage(message)
            setError('')

          } catch (error) {

            setError(
              error.message ||
              'Unable to send password reset email.'
            )

            setMessage('')
          }
        }}
      />
    )
  }

  return (
    <AppShell
      email={email}
      activePage={activePage}
      setActivePage={setActivePage}
      mobileNav={mobileNav}
      setMobileNav={setMobileNav}
      logout={logout}
    >

      {activePage === 'dashboard' && (
        <Dashboard
          key={email}
          setActivePage={setActivePage}
        />
      )}

      {activePage === 'resume' && (
        <ResumeAnalysis token={token} />
      )}

      {activePage === 'jobs' && (
  <JobMatching token={token} />
)}

      {activePage === 'aptitude' && (
        <AptitudeAssessment token={token} />
      )}

      {activePage === 'skills' && (
        <SkillGap
          token={token}
          setActivePage={setActivePage}
          skillGap={skillGap}
          setSkillGap={setSkillGap}
        />
      )}

      {activePage === 'career' && (
        <CareerGuidance
          token={token}
          skillGap={skillGap}
        />
      )}

      {activePage === 'performance' && (
        <PerformanceTracking token={token} />
      )}

    </AppShell>
  )
}

function LoginPage({ onLogin, onCreateAccount, onForgotPassword }) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [forgotBusy, setForgotBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()

    setBusy(true)
    setError('')
    setMessage('')

    try {
      const response = await fetch('/api/students/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          email,
          password,
        }),
      })

      const responseText = await response.text()

      let data = {}

      try {
        data = responseText
          ? JSON.parse(responseText)
          : {}
      } catch {
        throw new Error(
          `Server returned an invalid response (HTTP ${response.status}).`
        )
      }

      if (!response.ok) {
        throw new Error(
          data.error ||
          data.message ||
          'Invalid email or password.'
        )
      }

      if (!data.token) {
        throw new Error(
          'Login response did not contain a JWT token.'
        )
      }

      onLogin(data.token, email)

    } catch (err) {
      setError(
        err.message ||
        'Unable to connect to backend.'
      )
    } finally {
      setBusy(false)
    }
  }

  const handleGoogleLogin = () => {
  window.location.href =
    'http://localhost:8080/oauth2/authorization/google?prompt=select_account'
}

  return (
    <div className="auth-page">
      <div className="auth-glow auth-glow-one" />
      <div className="auth-glow auth-glow-two" />

      <div className="auth-layout">
        <section className="auth-intro">
          <div className="brand-lockup">
            <div className="logo-mark">
              <Sparkles size={21} />
            </div>

            <div>
              <strong>AI Placement</strong>
              <span>Career Intelligence Platform</span>
            </div>
          </div>

          <span className="eyebrow">
            SMARTER PLACEMENT PREPARATION
          </span>

          <h1>
            AI-DRIVEN
            <br />
            PLACEMENT
            <br />
            <span>PREPARATION</span>
          </h1>

          <p>
            One guided workspace for resume analysis, job matching,
            aptitude practice, skill-gap discovery, personalized
            career guidance, and performance tracking.
          </p>

          <div className="auth-points">
            <div>
              <CheckCircle2 size={16} />
              Resume & ATS Analysis
            </div>

            <div>
              <CheckCircle2 size={16} />
              Semantic Job Matching
            </div>

            <div>
              <CheckCircle2 size={16} />
              Personalized Career Roadmap
            </div>
          </div>
        </section>

        <section className="login-card">
          <span className="eyebrow">
            WELCOME BACK
          </span>

          <h2>
            Sign in to your workspace
          </h2>

          <p>
            Continue your placement preparation journey.
          </p>

          <form onSubmit={submit}>
            <label>Email address</label>

            <input
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              type="email"
              placeholder="you@example.com"
              required
            />

            <label>Password</label>

            <input
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              type="password"
              placeholder="Enter your password"
              required
            />

            <div className="forgot-password-row">
              <button
                type="button"
                className="forgot-password-btn"
                onClick={async () => {
                  setForgotBusy(true)
                  setError('')
                  setMessage('')

                  try {
                    await onForgotPassword(email)
                  } finally {
                    setForgotBusy(false)
                  }
                }}
                disabled={forgotBusy}
              >
                {forgotBusy ? 'Sending...' : 'Forgot Password?'}
              </button>
            </div>

            <button
              type="submit"
              className="primary-btn full"
              disabled={busy}
            >
              {busy ? 'Signing in…' : 'Sign In'}
              <ArrowRight size={17} />
            </button>
          </form>

          <div className="google-divider">
            <span>OR</span>
          </div>

          <button
            type="button"
            className="google-login-btn"
            onClick={handleGoogleLogin}
          >
            <span className="google-icon">
              G
            </span>

            Continue with Google
          </button>

          {error && (
            <div className="error-box">
              <AlertCircle size={16} />
              {error}
            </div>
          )}

          {message && (
            <div className="success-box">
              <CheckCircle2 size={16} />
              {message}
            </div>
          )}

          <div className="secure-note">
            <ShieldCheck size={15} />
            Secure student authentication
          </div>

          <div className="create-account-divider">
            <span>New to AI Placement?</span>
          </div>

          <button
            type="button"
            className="secondary-btn full"
            onClick={onCreateAccount}
          >
            Create New Account
            <ArrowRight size={17} />
          </button>
        </section>
      </div>
    </div>
  )
}

function CreateAccountPage({ onBackToLogin }) {
const [email, setEmail] = useState('')
const [password, setPassword] = useState('')
const [confirmPassword, setConfirmPassword] = useState('')

  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const submit = async (e) => {
    e.preventDefault()

    setError('')
    setSuccess('')

    if (password !== confirmPassword) {
      setError('Passwords do not match.')
      return
    }

    if (password.length < 6) {
      setError('Password must contain at least 6 characters.')
      return
    }

    setBusy(true)

    try {
      const response = await fetch('/api/students/register', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
  email,
  password,
  role: 'STUDENT',
}),
      })

      const responseText = await response.text()

      let data = {}

      try {
        data = responseText
          ? JSON.parse(responseText)
          : {}
      } catch {
        throw new Error(
          `Server returned an invalid response (HTTP ${response.status}).`
        )
      }

      if (!response.ok) {
        throw new Error(
          data.error ||
          data.message ||
          `Registration failed (HTTP ${response.status}).`
        )
      }

      setSuccess(
        'Account created successfully. You can now sign in.'
      )

      setEmail('')
      setPassword('')
      setConfirmPassword('')
    } catch (err) {
      setError(
        err.message ||
        'Unable to create account.'
      )
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-glow auth-glow-one" />
      <div className="auth-glow auth-glow-two" />

      <div className="auth-layout">
        <section className="auth-intro">
          <div className="brand-lockup">
            <div className="logo-mark">
              <Sparkles size={21} />
            </div>

            <div>
              <strong>AI Placement</strong>
              <span>Career Intelligence Platform</span>
            </div>
          </div>

          <span className="eyebrow">
            CREATE YOUR ACCOUNT
          </span>

          <h1>
            START YOUR
            <br />
            <span>PLACEMENT</span>
            <br />
            JOURNEY
          </h1>

          <p>
            Create your student account and access resume analysis,
            job matching, aptitude assessment, skill-gap analysis,
            career guidance, and performance tracking.
          </p>

          <div className="auth-points">
            <div>
              <CheckCircle2 size={16} />
              Personalized Placement Workspace
            </div>

            <div>
              <CheckCircle2 size={16} />
              Secure Student Login
            </div>

            <div>
              <CheckCircle2 size={16} />
              Track Your Preparation Progress
            </div>
          </div>
        </section>

        <section className="login-card">
          <span className="eyebrow">
            NEW ACCOUNT
          </span>

          <h2>
            Create your account
          </h2>

          <p>
            Enter your student details to get started.
          </p>

          <form onSubmit={submit}>
  <label>Email address</label>

  <input
    value={email}
    onChange={(e) => setEmail(e.target.value)}
    type="email"
    placeholder="you@example.com"
    required
  />

  <label>Password</label>

  <input
    value={password}
    onChange={(e) => setPassword(e.target.value)}
    type="password"
    placeholder="Create a password"
    required
  />

  <label>Confirm password</label>

  <input
    value={confirmPassword}
    onChange={(e) =>
      setConfirmPassword(e.target.value)
    }
    type="password"
    placeholder="Confirm your password"
    required
  />

  <button
    className="primary-btn full"
    disabled={busy}
  >
    {busy
      ? 'Creating Account…'
      : 'Create Account'}
    <ArrowRight size={17} />
  </button>
</form>

          {error && (
            <div className="error-box">
              <AlertCircle size={16} />
              {error}
            </div>
          )}

          {success && (
            <div className="success-box">
              <CheckCircle2 size={17} />
              {success}
            </div>
          )}

          <div className="secure-note">
            <ShieldCheck size={15} />
            Your account uses secure authentication
          </div>

          <button
            type="button"
            className="secondary-btn full"
            onClick={onBackToLogin}
          >
            <ArrowRight
              size={17}
              style={{
                transform: 'rotate(180deg)',
              }}
            />
            Back to Sign In
          </button>
        </section>
      </div>
    </div>
  )
}

function AppShell({
  email,
  activePage,
  setActivePage,
  mobileNav,
  setMobileNav,
  logout,
  children,
}) {
  const current =
    NAV_ITEMS.find(
      (item) => item.id === activePage
    ) || NAV_ITEMS[0]

  const CurrentIcon = current.icon

  return (
    <div className="app-shell">
      <aside
        className={`sidebar ${
          mobileNav ? 'open' : ''
        }`}
      >
        <div>
          <div className="sidebar-brand">
            <div className="logo-mark small">
              <Sparkles size={17} />
            </div>

            <div>
              <strong>AI Placement</strong>
              <span>Placement Intelligence</span>
            </div>

            <button
              className="mobile-close"
              onClick={() => setMobileNav(false)}
            >
              <X size={18} />
            </button>
          </div>

          <div className="nav-title">
            PLACEMENT WORKSPACE
          </div>

          <nav className="nav-list">
            {NAV_ITEMS.map((item) => {
              const Icon = item.icon

              return (
                <button
                  key={item.id}
                  className={`nav-link ${
                    activePage === item.id
                      ? 'active'
                      : ''
                  }`}
                  onClick={() => {
                    setActivePage(item.id)
                    setMobileNav(false)
                  }}
                >
                  <Icon size={18} />
                  <span>{item.label}</span>
                </button>
              )
            })}
          </nav>
        </div>

        <div className="sidebar-bottom">
          <div className="mini-tip">
            <Sparkles size={16} />

            <div>
              <strong>Placement-ready</strong>
              <span>
                Work on one improvement at a time.
              </span>
            </div>
          </div>

          <button
            className="logout-btn"
            onClick={logout}
          >
            <LogOut size={17} />
            Sign out
          </button>
        </div>
      </aside>

      {mobileNav && (
        <div
          className="overlay"
          onClick={() => setMobileNav(false)}
        />
      )}

      <main className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <button
              className="mobile-menu"
              onClick={() => setMobileNav(true)}
            >
              <Menu size={20} />
            </button>

            <div>
              <span>
                AI-DRIVEN PLACEMENT PREPARATION
              </span>

              <strong>
                <CurrentIcon size={16} />
                {current.label}
              </strong>
            </div>
          </div>

          <div className="topbar-right">
  <button
    className="icon-btn"
    type="button"
    title="Notifications"
    aria-label="Notifications"
    onClick={() => {
      alert('No new notifications.')
    }}
  >
    <Bell size={18} />
  </button>

            
<div
  className="user-pill"
  role="button"
  tabIndex={0}
  title="View student profile"
  onClick={() => {
    alert(
      `Student Profile\n\nName: Student\nEmail: ${email}`
    )
  }}
  onKeyDown={(event) => {
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault()
      alert(
        `Student Profile\n\nName: Student\nEmail: ${email}`
      )
    }
  }}
  style={{ cursor: 'pointer' }}
>
  <div className="avatar">
    {email.charAt(0).toUpperCase()}
  </div>

  <div>
    <strong>Student</strong>
    <span>{email}</span>
  </div>
</div>

          </div>
        </header>

        <div className="page-content">
          {children}
        </div>
      </main>
    </div>
  )
}

function Dashboard({ setActivePage }) {
  const email =
    localStorage.getItem('studentEmail') || ''

  const storageKey = (key) =>
    email
      ? `${email}_${key}`
      : key

  const [resumeDone] = useState(
    Boolean(
      localStorage.getItem(
        storageKey('resumeUploaded')
      )
    )
  )

  const [aptitudeScores] = useState(() =>
    JSON.parse(
      localStorage.getItem(
        storageKey('aptitudeHistory')
      ) || '[]'
    )
  )

  const lastAptitude =
    aptitudeScores[0]?.score ?? null

  const atsScore =
    localStorage.getItem(
      storageKey('lastATSScore')
    )

  const careerDone =
    localStorage.getItem(
      storageKey('careerDone')
    )

  const steps = [
    resumeDone,
    Boolean(atsScore),
    Boolean(careerDone),
    Boolean(lastAptitude),
  ]

  const progress = Math.round(
    (steps.filter(Boolean).length /
      steps.length) *
      100
  )

  const alerts = []

  if (!resumeDone) {
    alerts.push(
      'Upload your latest resume to begin.'
    )
  }

  if (!atsScore) {
    alerts.push(
      'Run an ATS analysis against a target job.'
    )
  }

  if (!careerDone) {
    alerts.push(
      'Generate your personalized career guidance.'
    )
  }

  return (
    <>
      <section className="hero-panel">
        <div>
          <span className="eyebrow">
            PERSONALIZED PLACEMENT WORKSPACE
          </span>

          <h1>
            Prepare smarter.
            <br />
            <span>
              Move closer to your goal.
            </span>
          </h1>

          <p>
            Complete each step in your placement journey
            and use the insights to decide what to work on next.
          </p>

          <button
            className="primary-btn"
            onClick={() =>
              setActivePage('resume')
            }
          >
            Continue Preparation
            <ArrowRight size={17} />
          </button>
        </div>

        <div className="hero-orb">
          <div className="orb-ring ring-a" />
          <div className="orb-ring ring-b" />

          <div className="orb-core">
            <BrainCircuit size={43} />
          </div>
        </div>
      </section>

      <section className="metric-grid">
        <Metric
          icon={Gauge}
          label="Placement Progress"
          value={`${progress}%`}
          sub="Module completion"
          tone="purple"
        />

        <Metric
          icon={FileText}
          label="Resume"
          value={
            resumeDone
              ? 'Ready'
              : 'Pending'
          }
          sub="Upload & analyze"
          tone="blue"
        />

        <Metric
          icon={ScanSearch}
          label="Latest ATS Score"
          value={
            atsScore
              ? `${atsScore}%`
              : '—'
          }
          sub="Target-job match"
          tone="green"
        />

        <Metric
          icon={GraduationCap}
          label="Latest Aptitude"
          value={
            lastAptitude == null
              ? '—'
              : `${lastAptitude}%`
          }
          sub="Practice performance"
          tone="orange"
        />
      </section>

      <section className="section-head">
        <div>
          <span className="eyebrow">
            PLACEMENT JOURNEY
          </span>

          <h2>
            Everything you need, in one place
          </h2>
        </div>
      </section>

      <div className="module-grid">
        <ModuleCard
          icon={FileText}
          title="Resume Analysis"
          desc="Upload your resume, review ATS score, strengths, and improvement tips."
          onClick={() =>
            setActivePage('resume')
          }
          tone="purple"
        />

        <ModuleCard
          icon={BriefcaseBusiness}
          title="Job Matching"
          desc="Explore roles, recommendations, required skills, and profile alignment."
          onClick={() =>
            setActivePage('jobs')
          }
          tone="blue"
        />

        <ModuleCard
          icon={GraduationCap}
          title="Aptitude Assessment"
          desc="Take timed practice tests and get instant evaluation with history."
          onClick={() =>
            setActivePage('aptitude')
          }
          tone="orange"
        />

        <ModuleCard
          icon={Target}
          title="Skill Gap Analysis"
          desc="See current skills, required skills, and the gaps to close."
          onClick={() =>
            setActivePage('skills')
          }
          tone="pink"
        />

        <ModuleCard
          icon={BrainCircuit}
          title="Career Guidance"
          desc="Get career paths, recommended roles, learning resources, and a roadmap."
          onClick={() =>
            setActivePage('career')
          }
          tone="green"
        />

        <ModuleCard
          icon={TrendingUp}
          title="Performance Tracking"
          desc="Follow your improvement trend, assessment history, and achievements."
          onClick={() =>
            setActivePage('performance')
          }
          tone="violet"
        />
      </div>

      <div className="two-col">
        <section className="card-panel">
          <div className="card-panel-title">
            <div>
              <span className="eyebrow">
                ALERTS
              </span>

              <h3>
                What should you do next?
              </h3>
            </div>

            <Bell size={18} />
          </div>

          {alerts.length ? (
            alerts.map((item, i) => (
              <div
                className="alert-item"
                key={i}
              >
                <AlertCircle size={16} />
                <span>{item}</span>
              </div>
            ))
          ) : (
            <div className="success-box">
              <CheckCircle2 size={17} />
              Your current preparation modules are in good shape.
            </div>
          )}
        </section>

        <section className="card-panel">
          <div className="card-panel-title">
            <div>
              <span className="eyebrow">
                RECENT ACTIVITY
              </span>

              <h3>
                Your preparation journey
              </h3>
            </div>

            <Activity size={18} />
          </div>

          <ActivityRow
            icon={FileText}
            text={
              resumeDone
                ? 'Resume uploaded'
                : 'Resume upload pending'
            }
          />

          <ActivityRow
            icon={ScanSearch}
            text={
              atsScore
                ? 'ATS analysis completed'
                : 'ATS analysis not completed'
            }
          />

          <ActivityRow
            icon={BrainCircuit}
            text={
              careerDone
                ? 'AI career guidance generated'
                : 'Career guidance pending'
            }
          />
        </section>
      </div>
    </>
  )
}

function Metric({
  icon: Icon,
  label,
  value,
  sub,
  tone,
}) {
  return (
    <div className="metric-card">
      <div className={`metric-icon ${tone}`}>
        <Icon size={19} />
      </div>

      <div>
        <span>{label}</span>
        <strong>{value}</strong>
        <small>{sub}</small>
      </div>
    </div>
  )
}

function ModuleCard({
  icon: Icon,
  title,
  desc,
  onClick,
  tone,
}) {
  return (
    <button
      className="module-card"
      onClick={onClick}
    >
      <div className={`module-icon ${tone}`}>
        <Icon size={22} />
      </div>

      <div>
        <h3>{title}</h3>
        <p>{desc}</p>
      </div>

      <ChevronRight size={17} />
    </button>
  )
}

function ActivityRow({
  icon: Icon,
  text,
}) {
  return (
    <div className="activity-row">
      <div className="activity-icon">
        <Icon size={16} />
      </div>

      <span>{text}</span>

      <Clock3 size={14} />
    </div>
  )
}
const DEFAULT_JOB_PROFILES = [
  {
    id: "default-java",
    name: "Java Developer",
    description: `Job Title: Java Developer

Required Skills:
Java, Object-Oriented Programming, Spring Boot,
Spring Framework, REST APIs, SQL, MySQL, Git,
Debugging, Unit Testing, Communication.

Responsibilities:
Develop Java applications, create REST APIs,
work with databases, debug software, write tests,
and collaborate with development teams.`
  },
  {
    id: "default-fullstack",
    name: "Junior Full Stack Developer",
    description: `Job Title: Junior Full Stack Developer

Required Skills:
JavaScript, React, HTML, CSS, Java, Node.js,
Express.js, REST APIs, SQL, MySQL, Git, GitHub.

Responsibilities:
Build responsive web applications, integrate
frontend and backend services, work with databases,
debug issues, and maintain application code.`
  },
  {
    id: "default-frontend",
    name: "Frontend Developer",
    description: `Job Title: Frontend Developer

Required Skills:
HTML5, CSS3, JavaScript, React, REST APIs,
Responsive Web Design, Git, GitHub, Debugging.

Preferred Skills:
TypeScript, UI Testing, Web Accessibility.

Responsibilities:
Develop reusable UI components, integrate APIs,
build responsive pages, and improve user experience.`
  },
  {
    id: "default-node",
    name: "Node.js Backend Developer",
    description: `Job Title: Node.js Backend Developer

Required Skills:
JavaScript, Node.js, Express.js, REST APIs,
SQL, MySQL, MongoDB, Git, API Testing.

Preferred Skills:
Postman, Authentication, Authorization,
Error Handling, Backend Security.

Responsibilities:
Build backend services, develop APIs, integrate
databases, test endpoints, and debug applications.`
  },
  {
    id: "default-python",
    name: "Python Developer",
    description: `Job Title: Python Developer

Required Skills:
Python, Object-Oriented Programming, Data Structures,
Algorithms, SQL, REST APIs, Git, Unit Testing.

Preferred Skills:
FastAPI, Flask, Pandas, pytest.

Responsibilities:
Develop Python applications, integrate databases,
write tests, debug software, and document code.`
  },
  {
    id: "default-data",
    name: "Data Analyst",
    description: `Job Title: Data Analyst

Required Skills:
SQL, Python, Excel, Data Cleaning, Statistics,
Data Analysis, Data Visualization, Communication.

Preferred Skills:
Pandas, NumPy, Power BI, Tableau.

Responsibilities:
Analyze datasets, identify trends, prepare reports,
validate data quality, and present findings.`
  },
  {
    id: "default-graduate",
    name: "Graduate Software Engineer",
    description: `Job Title: Graduate Software Engineer

Required Skills:
Java or Python or JavaScript, Object-Oriented
Programming, Data Structures, Algorithms, SQL,
Git, Debugging, Problem-Solving, Communication.

Responsibilities:
Develop software, write maintainable code,
fix defects, test applications, and collaborate
with experienced engineers.`
  },
  {
    id: "default-spring",
    name: "Spring Boot Backend Developer",
    description: `Job Title: Spring Boot Backend Developer

Required Skills:
Java, Spring Boot, Spring Framework, Spring Security,
REST APIs, SQL, MySQL, Spring Data JPA, Git.

Preferred Skills:
JUnit, Mockito, Postman, Authentication,
Authorization, Unit Testing.

Responsibilities:
Build backend services, implement business logic,
secure APIs, access databases, and write tests.`
  },
  {
    id: "default-ece",
    name: "Electronics Engineer",
    description: `Job Title: Electronics Engineer

Required Skills:
Analog Electronics, Digital Electronics,
Circuit Analysis, Electronic Components,
Circuit Testing, Troubleshooting,
Technical Documentation, Problem-Solving.

Preferred Skills:
PCB Design, Embedded Systems, Microcontrollers,
Oscilloscopes, Multimeters.

Responsibilities:
Test electronic circuits, troubleshoot hardware,
read schematics, validate prototypes, and document
test results.`
  },
  {
    id: "default-eee",
    name: "Electrical Engineer",
    description: `Job Title: Electrical Engineer

Required Skills:
Electrical Circuits, Electrical Machines,
Power Systems, Electrical Measurements,
Wiring Diagrams, Troubleshooting, Safety.

Preferred Skills:
PLC, Industrial Automation, AutoCAD Electrical,
Motor Control, Power Distribution.

Responsibilities:
Inspect electrical equipment, support maintenance,
diagnose faults, and document inspections.`
  },
  {
    id: "default-mechanical",
    name: "Mechanical Design Engineer",
    description: `Job Title: Mechanical Design Engineer

Required Skills:
Engineering Drawing, CAD, Machine Design,
Materials, Manufacturing Processes,
Measurement, Inspection, Technical Documentation.

Preferred Skills:
AutoCAD, SolidWorks, CATIA, GD&T.

Responsibilities:
Design mechanical components, create 2D drawings
and 3D models, validate prototypes, and maintain
design records.`
  },
  {
    id: "default-civil",
    name: "Civil Site Engineer",
    description: `Job Title: Civil Site Engineer

Required Skills:
Construction Methods, Building Materials,
Engineering Drawings, Quantity Estimation,
Site Supervision, Quality Control, Surveying,
Construction Safety, Communication.

Preferred Skills:
AutoCAD, Revit, Estimation and Costing.

Responsibilities:
Monitor construction work, coordinate site teams,
inspect materials, check progress, and maintain
site records.`
  },
  {
    id: "default-hr",
    name: "HR Executive",
    description: `Job Title: HR Executive

Required Skills:
Recruitment, Resume Screening, Interview Scheduling,
Microsoft Excel, Record Management, Communication,
Confidentiality, Organization.

Preferred Skills:
HR Information Systems, Payroll, Employee Engagement.

Responsibilities:
Coordinate recruitment, maintain employee records,
schedule interviews, and support onboarding.`
  },
  {
    id: "default-accountant",
    name: "Accountant",
    description: `Job Title: Accountant

Required Skills:
Accounting Principles, Journal Entries, General Ledger,
Accounts Payable, Accounts Receivable, Bank Reconciliation,
Microsoft Excel, Financial Reporting, Attention to Detail.

Preferred Skills:
Tally, GST, Payroll Accounting, Accounting Software.

Responsibilities:
Maintain financial records, process invoices,
reconcile accounts, and prepare reports.`
  },
  {
    id: "default-marketing",
    name: "Digital Marketing Executive",
    description: `Job Title: Digital Marketing Executive

Required Skills:
Digital Marketing, SEO, Social Media Marketing,
Content Writing, Keyword Research, Campaign Reporting,
Microsoft Excel, Communication, Analytical Thinking.

Preferred Skills:
Google Analytics, Google Ads, Email Marketing,
Content Management Systems.

Responsibilities:
Coordinate online campaigns, publish content,
research keywords, and monitor marketing results.`
  },
  {
    id: "default-business-analyst",
    name: "Business Analyst",
    description: `Job Title: Business Analyst

Required Skills:
Requirement Gathering, Business Process Analysis,
Documentation, Microsoft Excel, Data Interpretation,
Problem-Solving, Communication, Stakeholder Coordination.

Preferred Skills:
SQL, Power BI, Agile, Scrum, Jira.

Responsibilities:
Gather requirements, document processes,
analyze business needs, and support user testing.`
  },
  {
    id: "default-sales",
    name: "Business Development Executive",
    description: `Job Title: Business Development Executive

Required Skills:
Communication, Sales, Lead Generation,
Customer Relationship Management, Negotiation,
Market Research, Presentation, Follow-Up.

Preferred Skills:
CRM Software, Microsoft Excel, Sales Reporting.

Responsibilities:
Identify prospects, contact customers, maintain
sales records, follow up on leads, and support growth.`
  },
  {
    id: "default-supply-chain",
    name: "Supply Chain Executive",
    description: `Job Title: Supply Chain Executive

Required Skills:
Supply Chain Management, Inventory Management,
Procurement, Logistics, Microsoft Excel,
Record Keeping, Coordination, Problem-Solving.

Preferred Skills:
SAP, ERP Systems, Demand Planning, Inventory Reporting.

Responsibilities:
Track inventory, coordinate suppliers and deliveries,
maintain shipment records, and prepare reports.`
  }
];
function ResumeAnalysis({ token }) {
  console.log('ResumeAnalysis token exists:', Boolean(token))
  const [file, setFile] = useState(null)
  const [resume, setResume] = useState(null)
  const [ats, setAts] = useState(null)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  const [jobDescription, setJobDescription] = useState(() => {
  const email = localStorage.getItem('studentEmail');

  return email
    ? localStorage.getItem(`${email}_jobDescription`) || ''
    : '';
});
const [jobProfiles, setJobProfiles] = useState(() => {
  const email = localStorage.getItem('studentEmail');

  let savedProfiles = [];

  if (email) {
    try {
      const saved = localStorage.getItem(
        `${email}_jobProfiles`
      );

      const parsed = saved ? JSON.parse(saved) : [];

      savedProfiles = Array.isArray(parsed)
        ? parsed.filter(
            (profile) =>
              profile &&
              typeof profile.id === 'string' &&
              typeof profile.name === 'string' &&
              typeof profile.description === 'string'
          )
        : [];
    } catch {
      savedProfiles = [];
    }
  }

  // Avoid duplicate names while preserving existing saved profiles.
  const savedNames = new Set(
    savedProfiles.map(
      (profile) => profile.name.trim().toLowerCase()
    )
  );

  const availableDefaults = DEFAULT_JOB_PROFILES.filter(
    (profile) =>
      !savedNames.has(profile.name.trim().toLowerCase())
  );

  // Show standard templates to everyone, plus their own saved profiles.
  return [...availableDefaults, ...savedProfiles];
});

const [jobProfileName, setJobProfileName] = useState('');
const [selectedJobProfileId, setSelectedJobProfileId] = useState('');
const handleJobProfileChange = (profileId) => {
  setSelectedJobProfileId(profileId);

  const profile = jobProfiles.find(
    (item) => item.id === profileId
  );

  const email = localStorage.getItem('studentEmail');

  if (!profile) {
    setJobProfileName('');
    setJobDescription('');

    if (email) {
      localStorage.setItem(`${email}_jobDescription`, '');
    }

    return;
  }

  setJobProfileName(profile.name);
  setJobDescription(profile.description);

  if (email) {
    localStorage.setItem(
      `${email}_jobDescription`,
      profile.description
    );
  }
};

const handleSaveJobProfile = () => {
  const email = localStorage.getItem('studentEmail');

  if (!email) {
    window.alert('Please log in before saving a job profile.');
    return;
  }

  const name = jobProfileName.trim();
  const description = jobDescription.trim();

  if (!name || !description) {
    window.alert('Enter a profile name and job description.');
    return;
  }

  const isUpdating = Boolean(selectedJobProfileId);
  const id = selectedJobProfileId || String(Date.now());

  const profile = {
    id,
    name,
    description
  };

  const updatedProfiles = isUpdating
    ? jobProfiles.map((item) =>
        item.id === id ? profile : item
      )
    : [...jobProfiles, profile];

  setJobProfiles(updatedProfiles);

  localStorage.setItem(
    `${email}_jobProfiles`,
    JSON.stringify(updatedProfiles)
  );

  localStorage.setItem(
    `${email}_jobDescription`,
    description
  );

  setSelectedJobProfileId(id);

  window.alert(
    isUpdating ? 'Job profile updated.' : 'Job profile saved.'
  );
};

const handleNewJobProfile = () => {
  setSelectedJobProfileId('');
  setJobProfileName('');
  setJobDescription('');

  const email = localStorage.getItem('studentEmail');

  if (email) {
    localStorage.setItem(`${email}_jobDescription`, '');
  }
};

  const upload = async () => {
    if (!file) {
      setMessage(
        'Select a PDF or DOCX resume first.'
      )
      return
    }

    setBusy(true)
    setMessage(
      'Uploading and analyzing your resume…'
    )
    setAts(null)

    try {
      const form = new FormData()
      form.append('file', file)

      const uploadResponse = await fetch(
        '/api/resumes/upload',
        {
          method: 'POST',
          headers: apiHeaders(token),
          body: form,
        }
      )

      const uploadText =
        await uploadResponse.text()

      let resumeData = {}

      try {
        resumeData = uploadText
          ? JSON.parse(uploadText)
          : {}
      } catch {
        throw new Error(
          `Resume upload returned an invalid response (HTTP ${uploadResponse.status}).`
        )
      }

      if (!uploadResponse.ok) {
        throw new Error(
          resumeData.message ||
          resumeData.error ||
          `Resume upload failed (HTTP ${uploadResponse.status}).`
        )
      }

setResume(resumeData)

const email =
  localStorage.getItem('studentEmail') || ''

const resumeKey = email
  ? `${email}_resumeUploaded`
  : 'resumeUploaded'

localStorage.setItem(
  resumeKey,
  'true'
)

setMessage(
  'Resume uploaded. Running ATS analysis…'
)

      const atsResponse = await fetch(
        '/api/ats/analyze',
        {
          method: 'POST',
          headers: apiHeaders(token, true),
          body: JSON.stringify({
            jobDescription,
          }),
        }
      )

      const atsText =
        await atsResponse.text()

      let atsData = {}

      try {
        atsData = atsText
          ? JSON.parse(atsText)
          : {}
      } catch {
        throw new Error(
          `ATS analysis returned an invalid response (HTTP ${atsResponse.status}).`
        )
      }

      if (!atsResponse.ok) {
        throw new Error(
          atsData.message ||
          atsData.error ||
          `ATS analysis failed (HTTP ${atsResponse.status}).`
        )
      }

      setAts(atsData)

      console.log(
        'ATS RESPONSE FROM BACKEND:',
        atsData
      )

      const atsScore =
        scoreFromObject(atsData)

if (atsScore !== null) {
  const email =
    localStorage.getItem('studentEmail') || ''

  const atsKey = email
    ? `${email}_lastATSScore`
    : 'lastATSScore'

  localStorage.setItem(
    atsKey,
    String(atsScore)
  )
}

      setMessage(
        'Resume uploaded and ATS analysis completed successfully.'
      )
    } catch (e) {
      setMessage(
        e.message ||
        'Unable to process resume.'
      )
    } finally {
      setBusy(false)
    }
  }

  const atsScore =
    scoreFromObject(ats)

  const strengths =
    listFromObject(ats, [
      'strengths',
      'keyStrengths',
      'strongPoints',
    ])

  const improvements =
    listFromObject(ats, [
      'improvements',
      'improvementAreas',
      'suggestions',
      'recommendations',
    ])

  return (
    <ModulePage
      title="Resume Analysis"
      subtitle="Upload your resume and review your ATS score, strengths, and improvement feedback."
      icon={FileText}
    >
      <div className="upload-card">
        <div className="upload-zone">
          <Upload size={34} />

          <h3>
            Upload your resume
          </h3>

          <p>
            PDF or DOCX • Your latest resume is recommended.
          </p>
          <div className="job-description-field">
  <label htmlFor="jobDescription">
    Target Job Description (Optional)
  </label>
  <div className="job-profile-controls" style={{ marginBottom: "16px" }}>
  <label htmlFor="jobProfileSelect">
    Saved Job Profiles
  </label>

  <select
    id="jobProfileSelect"
    value={selectedJobProfileId}
    onChange={(e) => handleJobProfileChange(e.target.value)}
    style={{ display: "block", width: "100%", margin: "8px 0" }}
  >
    <option value="">Choose a saved profile</option>

    {jobProfiles.map((profile) => (
      <option key={profile.id} value={profile.id}>
        {profile.name}
      </option>
    ))}
  </select>

  <label htmlFor="jobProfileName">
    Profile Name
  </label>

  <input
    id="jobProfileName"
    type="text"
    value={jobProfileName}
    onChange={(e) => setJobProfileName(e.target.value)}
    placeholder="e.g. Junior Full Stack Developer"
    style={{ display: "block", width: "100%", margin: "8px 0" }}
  />

  <div style={{ display: "flex", gap: "8px", flexWrap: "wrap" }}>
    <button type="button" onClick={handleSaveJobProfile}>
      Save Job Profile
    </button>

    <button type="button" onClick={handleNewJobProfile}>
      New Profile
    </button>
  </div>
</div>

  <textarea
    id="jobDescription"
    value={jobDescription}
        onChange={(e) => {
      const value = e.target.value;

      setJobDescription(value);

      const email = localStorage.getItem('studentEmail');

      if (email) {
        localStorage.setItem(
          `${email}_jobDescription`,
          value
        );
      }
    }}
    placeholder="Paste the job description here to get a job-specific ATS score. Leave empty for general resume analysis."
    rows={6}
  />
</div>

          <input
            id="resumeFile"
            type="file"
            accept=".pdf,.doc,.docx"
            onChange={(e) =>
              setFile(
                e.target.files?.[0] || null
              )
            }
          />

          <label
            htmlFor="resumeFile"
            className="secondary-btn"
          >
            Choose File
          </label>

          {file && (
            <div className="selected-file">
              <FileText size={16} />
              {file.name}
            </div>
          )}
        </div>

        <button
          className="primary-btn"
          onClick={upload}
          disabled={busy}
        >
          {busy
            ? 'Processing…'
            : 'Upload & Analyze Resume'}

          <ArrowRight size={17} />
        </button>

        {message && (
          <div className="status-line">
            {message}
          </div>
        )}
      </div>

      {resume && (
        <div className="result-grid">
          <section className="card-panel">
            <div className="eyebrow">
              RESUME DETAILS
            </div>

            <h3>
              {resume.fileName}
            </h3>

            <div className="detail-list">
              <div>
                <span>Resume ID</span>
                <strong>
                  {resume.id}
                </strong>
              </div>

              <div>
                <span>Uploaded</span>

                <strong>
                  {formatDate(
                    resume.uploadedAt
                  )}
                </strong>
              </div>

              <div>
                <span>Student</span>

                <strong>
                  {resume.studentId}
                </strong>
              </div>
            </div>
          </section>

          <section className="card-panel">
            <div className="eyebrow">
              EXTRACTED PROFILE
            </div>

            <p className="extracted-text">
              {resume.extractedText}
            </p>
          </section>
        </div>
      )}

      {ats && (
        <>
          <section className="card-panel ats-score-panel">
            <div className="eyebrow">
              ATS ANALYSIS
            </div>

<div className="match-layout">
  <div
    className="score-ring"
    style={{
      '--ats-score': `${Math.max(
        0,
        Math.min(100, Number(atsScore) || 0)
      )}%`,
    }}
  >
    <div className="score-ring-inner">
      <strong>
        {atsScore !== null ? `${atsScore}%` : '—'}
      </strong>

      <span>ATS Score</span>
    </div>
  </div>

  <div>
    <h3>
      Resume compatibility analysis
    </h3>

    <p>
      Your resume was analyzed to identify your
      career profile, current strengths, skill gaps,
      and recommended next steps.
    </p>
    
    <div className="ats-breakdown">
      <h4>ATS Score Breakdown</h4>

      {[
        {
          label: 'Skill Match',
          score: ats.skillScore,
          weight: '35%',
        },
        {
          label: 'Semantic Similarity',
          score: ats.semanticScore,
          weight: '30%',
        },
        {
          label: 'Resume Sections',
          score: ats.sectionScore,
          weight: '20%',
        },
        {
          label: 'Resume Quality',
          score: ats.qualityScore,
          weight: '15%',
        },
      ].map((item) => {
        const score = Math.max(
          0,
          Math.min(100, Number(item.score) || 0)
        )

        return (
          <div
            className="ats-breakdown-row"
            key={item.label}
          >
            <div className="ats-breakdown-label">
              <span>{item.label}</span>
              <strong>{score}%</strong>
            </div>

            <div className="ats-breakdown-track">
              <div
                className="ats-breakdown-fill"
                style={{ width: `${score}%` }}
              />
            </div>

            <small>Weight: {item.weight}</small>
          </div>
        )
      })}
    </div>

{ats && (
  <div>
    <p>
      <strong>Matched Skills:</strong>{' '}
      {ats.matchedSkills?.length
        ? ats.matchedSkills.join(', ')
        : 'None detected'}
    </p>

    <p>
      <strong>Skills to Improve:</strong>{' '}
      {ats.missingSkills?.length
        ? ats.missingSkills.join(', ')
        : 'No major skill gaps detected'}
    </p>
  </div>
)}
              </div>
            </div>
          </section>

          <div className="analytics-grid">
            <section className="card-panel">
              <div className="eyebrow">
                STRENGTHS
              </div>

              {strengths.length > 0 ? (
                <div className="achievement-list">
                  {strengths.map(
                    (item, index) => (
                      <div
                        className="achievement active"
                        key={`${item}-${index}`}
                      >
                        <CheckCircle2 size={17} />

                        <div>
                          <strong>
                            {item}
                          </strong>
                        </div>
                      </div>
                    )
                  )}
                </div>
              ) : (
                <p className="muted">
                  Strength information is included
                  in the ATS analysis result.
                </p>
              )}
            </section>

            <section className="card-panel">
              <div className="eyebrow">
                IMPROVEMENT FEEDBACK
              </div>

              {improvements.length > 0 ? (
                <div className="achievement-list">
                  {improvements.map(
                    (item, index) => (
                      <div
                        className="achievement"
                        key={`${item}-${index}`}
                      >
                        <AlertCircle size={17} />

                        <div>
                          <strong>
                            {item}
                          </strong>
                        </div>
                      </div>
                    )
                  )}
                </div>
              ) : (
                <p className="muted">
                  Improvement suggestions are included
                  in the ATS analysis result.
                </p>
              )}
            </section>
          </div>
        </>
      )}
    </ModulePage>
  )
}

function JobMatching({ token, jobDescription }) {
  const [matches, setMatches] = useState([])
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [searched, setSearched] = useState(false)

  const findMatches = async () => {
    setBusy(true)
    setError('')

    try {
      const email = localStorage.getItem('studentEmail');

const savedJobDescription = email
  ? localStorage.getItem(`${email}_jobDescription`) || ''
  : '';

const trimmedDescription = savedJobDescription.trim();

const query = trimmedDescription
  ? `?jobDescription=${encodeURIComponent(trimmedDescription)}`
  : '';

const response = await fetch(
  `/api/job-matching/matches${query}`,
  {
    method: 'GET',
    headers: apiHeaders(token),
  }
)

      const responseText =
        await response.text()

      let result = []

      try {
        result = responseText
          ? JSON.parse(responseText)
          : []
      } catch {
        throw new Error(
          `Server returned an invalid response (HTTP ${response.status}).`
        )
      }

      if (!response.ok) {
        throw new Error(
          result?.message ||
          result?.error ||
          `Unable to load job matches (HTTP ${response.status}).`
        )
      }

      if (!Array.isArray(result)) {
        throw new Error(
          'Invalid job matching response from server.'
        )
      }

      setMatches(result)
      setSearched(true)
    } catch (e) {
      setError(
        e.message ||
        'Unable to load job matches.'
      )

      setMatches([])
      setSearched(true)
    } finally {
      setBusy(false)
    }
  }

  const bestMatch =
    matches.length > 0
      ? matches[0]
      : null

  const bestMatchScore =
    bestMatch
      ? Math.max(
          0,
          Math.min(
            100,
            Number(bestMatch.matchScore) || 0
          )
        )
      : 0

  return (
    <ModulePage
      title="Job Matching"
      subtitle="Find job opportunities that match the skills identified from your latest resume."
      icon={BriefcaseBusiness}
    >
      <div className="search-card">
        <div>
          <div className="eyebrow">
            RESUME-BASED JOB MATCHING
          </div>

          <h3>
            Discover suitable job opportunities
          </h3>

          <p className="helper">
            Your latest uploaded resume is compared with available job
            requirements to identify matching skills, skill gaps and suitable
            opportunities.
          </p>
        </div>

        <button
          className="primary-btn"
          onClick={findMatches}
          disabled={busy}
        >
          {busy
            ? 'Analyzing Resume…'
            : 'Find Suitable Jobs'}

          <ArrowRight size={17} />
        </button>
      </div>

      {error && (
        <div className="error-box">
          <AlertCircle size={16} />
          {error}
        </div>
      )}

      {!searched && !error && (
        <div className="card-panel">
          <div className="empty-state">
            <BriefcaseBusiness size={32} />

            <h3>
              Ready to find your best job matches?
            </h3>

            <p>
              Click{' '}
              <strong>
                Find Suitable Jobs
              </strong>{' '}
              to compare your latest resume with
              available job opportunities.
            </p>
          </div>
        </div>
      )}

      {searched &&
        !error &&
        matches.length > 0 && (
          <div className="job-results">

            {bestMatch && (
              <section className="card-panel">
                <div className="eyebrow">
                  BEST MATCH
                </div>

                <div className="match-layout">

                  <div
                    className="score-ring"
                    style={{
                      '--match-score': `${bestMatchScore}%`,
                    }}
                  >
                    <div className="score-ring-inner">
                      <strong>
                        {bestMatchScore}%
                      </strong>

                      <span>
                        Match
                      </span>
                    </div>
                  </div>

                  <div>
                    <h3>
                      {bestMatch.jobTitle}
                    </h3>

                    <p className="job-company">
                      {bestMatch.company}
                    </p>

                    <p className="job-location">
                      {bestMatch.location}
                    </p>

                    <p className="helper">
  This opportunity has the strongest combined match with your
  uploaded resume and selected job profile.
</p>
                  </div>

                </div>
              </section>
            )}

            <section className="card-panel">
              <div className="eyebrow">
                MATCHED JOB OPPORTUNITIES
              </div>

              <div className="job-match-list">
                {matches.map(
                  (job, index) => (
                    <article
                      className="job-match-card"
                      key={job.jobId}
                    >
                      <div className="job-match-header">

                        <div className="job-title-area">
                          <span className="rank-badge">
                            #{index + 1}
                          </span>

                          <div>
                            <h3>
                              {job.jobTitle}
                            </h3>

                            <p className="job-company">
                              {job.company}
                            </p>

                            <p className="job-location">
                              {job.location}
                            </p>
                          </div>
                        </div>

                        <div className="job-score">
                          <strong>
                            {job.matchScore}%
                          </strong>

                          <span>
                            Match
                          </span>
                        </div>

                      </div>

                      <div className="job-skill-section">
                        <div className="skill-heading">
                          <FileText size={16} />

                          <strong>
                            Job Description
                          </strong>
                        </div>

                        <p className="job-description">
                          {job.description}
                        </p>
                      </div>

                      <div className="job-skill-section">
                        <div className="skill-heading">
                          <CheckCircle2 size={16} />

                          <strong>
                            Matching Skills
                          </strong>
                        </div>

                        {job.matchingSkills?.length > 0 ? (
                          <div className="tag-list">
                            {job.matchingSkills.map(
                              (skill) => (
                                <span
                                  key={skill}
                                  className="skill-match"
                                >
                                  {skill}
                                </span>
                              )
                            )}
                          </div>
                        ) : (
                          <p className="helper">
                            No matching skills were identified.
                          </p>
                        )}
                      </div>

                      <div className="job-skill-section">
                        <div className="skill-heading">
                          <AlertCircle size={16} />

                          <strong>
                            Skills to Improve
                          </strong>
                        </div>

                        {job.missingSkills?.length > 0 ? (
                          <div className="tag-list">
                            {job.missingSkills.map(
                              (skill) => (
                                <span
                                  key={skill}
                                  className="skill-missing"
                                >
                                  {skill}
                                </span>
                              )
                            )}
                          </div>
                        ) : (
                          <p className="helper">
                            No major skill gaps were identified for this job.
                          </p>
                        )}
                      </div>

                      <div className="job-footer">
                        <div>
                          <span className="source-label">
                            Source
                          </span>

                          <strong>
                            {job.source}
                          </strong>
                        </div>

                        {job.applyUrl && (
                          <a
                            className="primary-btn"
                            href={job.applyUrl}
                            target="_blank"
                            rel="noopener noreferrer"
                          >
                            View Official Job
                            <ArrowUpRight size={16} />
                          </a>
                        )}
                      </div>
                    </article>
                  )
                )}
              </div>
            </section>

          </div>
        )}

      {searched &&
        !error &&
        matches.length === 0 && (
          <div className="card-panel">
            <div className="empty-state">
              <AlertCircle size={32} />

              <h3>
                No suitable opportunities found
              </h3>

              <p>
                Upload a stronger or more complete resume
                and try again.
              </p>
            </div>
          </div>
        )}
    </ModulePage>
  )
}

function AptitudeAssessment({ token }) {
  const [started, setStarted] = useState(false)
  const [questions, setQuestions] = useState([])
  const [domain, setDomain] = useState('')
  const [loadingQuestions, setLoadingQuestions] =
    useState(false)
  const [index, setIndex] = useState(0)
  const [answers, setAnswers] = useState({})
  const [finished, setFinished] = useState(false)
  const [timeLeft, setTimeLeft] = useState(30)
  const [history, setHistory] = useState([])

useEffect(() => {
  const loadHistory = async () => {
    try {
      const response = await fetch(
        '/api/aptitude/history',
        {
          headers: apiHeaders(token),
        }
      )

      if (!response.ok) {
        throw new Error('Failed to load aptitude history')
      }

      const data = await response.json()
      setHistory(Array.isArray(data) ? data : [])
    } catch (error) {
      console.error('APTITUDE HISTORY ERROR:', error)
    }
  }

  if (token) {
    loadHistory()
  }
}, [token])

  const [questionLimit, setQuestionLimit] =
    useState(10)

  
useEffect(() => {
  if (!started || finished || questions.length === 0) {
    return
  }

  if (timeLeft <= 0) {
    if (index < questions.length - 1) {
      setIndex(prev => prev + 1)
      setTimeLeft(30)
    } else {
      setFinished(true)
    }

    return
  }

  const timer = setTimeout(() => {
    setTimeLeft(prev => prev - 1)
  }, 1000)

  return () => clearTimeout(timer)
}, [
  started,
  finished,
  questions.length,
  index,
  timeLeft,
])

  const start = async () => {
    console.log(
      'APTITUDE START CLICKED'
    )

    setLoadingQuestions(true)

    try {
      const response = await fetch(
        `/api/aptitude/questions?limit=${questionLimit}`,
        {
          headers: apiHeaders(token),
        }
      )

      console.log(
        'APTITUDE HTTP STATUS:',
        response.status
      )

      const responseText =
        await response.text()

      let result = {}

      try {
        result = responseText
          ? JSON.parse(responseText)
          : {}
      } catch {
        throw new Error(
          `Server returned an invalid response (HTTP ${response.status}).`
        )
      }

      if (!response.ok) {
        throw new Error(
          result.message ||
          result.error ||
          'Could not load personalized questions'
        )
      }

      console.log(
        'APTITUDE RESPONSE:',
        result
      )

      const receivedQuestions =
        Array.isArray(result.questions)
          ? result.questions
          : []

      if (receivedQuestions.length === 0) {
        throw new Error(
          'No personalized questions are available. Please complete an ATS analysis first.'
        )
      }

      setQuestions(
        receivedQuestions
      )

      setDomain(
        result.domain ||
        'General / Mixed'
      )

      setStarted(true)
      setFinished(false)
      setIndex(0)
      setAnswers({})
      setTimeLeft(30)

    } catch (error) {
      console.error(
        'APTITUDE FETCH ERROR:',
        error
      )

      alert(
        error.message ||
        'Could not load aptitude questions.'
      )

    } finally {
      setLoadingQuestions(false)
    }
  }

  const finish = async () => {
    const correct =
      questions.reduce(
        (n, q, i) =>
          n +
          (answers[i] === q.answer
            ? 1
            : 0),
        0
      )

    const score = Math.round(
      (correct / questions.length) * 100
    )

    try {
      const response =
        await fetch(
          '/api/aptitude/results',
          {
            method: 'POST',
            headers: apiHeaders(
              token,
              true
            ),
            body: JSON.stringify({
              score,
              correct,
              total: questions.length,
              questions: questions.map(
                q => q.q
              ),
            }),
          }
        )

      if (!response.ok) {
        throw new Error(
          'Failed to save aptitude result'
        )
      }

      const result =
        await response.json()

      const email =
        localStorage.getItem(
          'studentEmail'
        ) || ''

      const aptitudeKey = email
        ? `${email}_aptitudeHistory`
        : 'aptitudeHistory'

      const history =
        JSON.parse(
          localStorage.getItem(
            aptitudeKey
          ) || '[]'
        )

      history.unshift({
        score: result.score,
        completedAt:
          result.completedAt,
        correct: result.correct,
        total: result.total,
      })

      localStorage.setItem(
        aptitudeKey,
        JSON.stringify(
          history.slice(0, 10)
        )
      )

      setHistory(prev => [
  {
    score: result.score,
    completedAt: result.completedAt,
    correct: result.correct,
    total: result.total,
  },
  ...prev.filter(
    item => item.completedAt !== result.completedAt
  ),
])

setFinished(true)

    } catch (error) {
      console.error(
        'APTITUDE SAVE ERROR:',
        error
      )

      alert(
        'Could not save the aptitude result. Please try again.'
      )
    }
  }

  const current = questions[index]

  if (
    started &&
    !loadingQuestions &&
    questions.length === 0
  ) {
    return (
      <ModulePage
        title="Aptitude Assessment"
        subtitle="Unable to load personalized questions."
        icon={GraduationCap}
      >
        <div className="error-box">
          No personalized questions are available.
          Please complete an ATS analysis first.
        </div>
      </ModulePage>
    )
  }

  const email =
    localStorage.getItem(
      'studentEmail'
    ) || ''

  const aptitudeKey = email
    ? `${email}_aptitudeHistory`
    : 'aptitudeHistory'


useEffect(() => {
  const loadHistory = async () => {
    try {
      const response = await fetch(
        '/api/aptitude/history',
        {
          headers: apiHeaders(token),
        }
      )

      if (!response.ok) {
        throw new Error('Failed to load aptitude history')
      }

      const data = await response.json()
      setHistory(Array.isArray(data) ? data : [])
    } catch (error) {
      console.error('APTITUDE HISTORY ERROR:', error)
    }
  }

  if (token) {
    loadHistory()
  }
}, [token])

  if (!started) {
    return (
      <ModulePage
        title="Aptitude Assessment"
        subtitle="Take a short placement-style aptitude assessment with instant evaluation and history."
        icon={GraduationCap}
      >
        <div className="assessment-intro">
          <div className="assessment-icon">
            <GraduationCap size={34} />
          </div>

          <h2>
            Placement Readiness Assessment
          </h2>

          <p>
            Practice quantitative ability, logical reasoning,
            verbal ability, and technical reasoning personalized
            to your profile.
          </p>

          <div className="assessment-meta">
            <span>
              Personalized
            </span>

            <span>
              30 sec / question
            </span>

            <span>
              Instant result
            </span>
          </div>

<div className="question-limit-section">
  <div className="eyebrow">
    NUMBER OF QUESTIONS
  </div>

  <p className="helper">
    Choose how many personalized questions you want
    to answer in this assessment.
  </p>

  <select
  className="question-limit-select"
  value={questionLimit}
  onChange={(e) =>
    setQuestionLimit(
      Number(e.target.value)
    )
  }
>
  <option value={5}>
    5 Questions
  </option>

  <option value={10}>
    10 Questions
  </option>
</select>
</div>

          <button
            className="primary-btn"
            onClick={start}
            disabled={loadingQuestions}
          >
            {loadingQuestions
              ? 'Loading Questions...'
              : `Start ${questionLimit}-Question Assessment`}

            {!loadingQuestions && (
              <ArrowRight size={17} />
            )}
          </button>
        </div>

        <HistoryPanel
          history={history}
        />
      </ModulePage>
    )
  }

  if (finished) {
    const latest = history[0]

    return (
      <ModulePage
        title="Aptitude Assessment"
        subtitle="Your latest assessment result is ready."
        icon={GraduationCap}
      >
        <div className="result-banner">
          <CheckCircle2 size={30} />

          <div>
            <span className="eyebrow">
              ASSESSMENT COMPLETE
            </span>

            <h2>
              {latest?.score ?? 0}%
            </h2>

            <p>
              {latest?.correct ?? 0} correct out of{' '}
              {latest?.total ??
                questions.length}{' '}
              questions.
            </p>
          </div>
        </div>

        <button
          className="secondary-btn"
          onClick={() => {
            setStarted(false)
            setFinished(false)
            setQuestions([])
            setAnswers({})
            setIndex(0)
            setTimeLeft(30)
          }}
        >
          <RefreshCw size={16} />
          Take Another Test
        </button>

        <HistoryPanel
          history={history}
        />
      </ModulePage>
    )
  }

  return (
    <ModulePage
      title="Aptitude Assessment"
      subtitle={`Question ${index + 1} of ${questions.length} • ${current.section}`}
      icon={GraduationCap}
    >
      <div className="question-card">
        <div className="progress-bar">
          <span
            style={{
              width: `${
                ((index + 1) /
                  questions.length) *
                100
              }%`,
            }}
          />
        </div>

        <div className="question-meta">
          <span>
            {current.section}
          </span>

          <span>
  <Clock3 size={14} />

  00:
  {String(timeLeft).padStart(2, '0')}
</span>
        </div>

        <h2>
          {current.q}
        </h2>

        <div className="options">
  {current.options.map(
    (opt, i) => {
      const cleanOption = String(opt)
  .replace(/^\s*(?:[a-dA-D][.)]|[a-dA-D]:|\([a-dA-D]\))\s*/, '')
  .trim();

      return (
        <button
          className={`option ${
            answers[index] === i
              ? 'selected'
              : ''
          }`}
          key={`${index}-${i}`}
          onClick={() =>
            setAnswers({
              ...answers,
              [index]: i,
            })
          }
        >
          <span>
            {String.fromCharCode(
              65 + i
            )}
          </span>

          {cleanOption}
        </button>
      );
    }
  )}
</div>

        <div className="question-actions">
          <button
            className="secondary-btn"
            disabled={index === 0}
            onClick={() =>
              setIndex(index - 1)
            }
          >
            Back
          </button>

          {index ===
          questions.length - 1 ? (
            <button
              className="primary-btn"
              disabled={
                answers[index] == null
              }
              onClick={finish}
            >
              Finish Test
              <CheckCircle2 size={17} />
            </button>
          ) : (
            <button
              className="primary-btn"
              disabled={
                answers[index] == null
              }
              onClick={() => {
  setIndex(index + 1)
  setTimeLeft(30)
}}
            >
              Next Question
              <ChevronRight size={17} />
            </button>
          )}
        </div>
      </div>
    </ModulePage>
  )
}

function HistoryPanel({ history }) {
  return (
    <section className="card-panel">
      <div className="eyebrow">
        TEST HISTORY
      </div>

      {history.length ? (
        history.map((h, i) => (
          <div
            className="history-row"
            key={`${h.completedAt}-${i}`}
          >
            <div>
              <strong>
                Assessment {history.length - i}
              </strong>

              <span>
                {formatDate(
                  h.completedAt
                )}
              </span>
            </div>

            <strong>
              {h.score}%
            </strong>
          </div>
        ))
      ) : (
        <p className="muted">
          No completed tests yet.
        </p>
      )}
    </section>
  )
}

function SkillGap({
  token,
  setActivePage,
  skillGap,
  setSkillGap,
}) {
  const [analysis, setAnalysis] =
    useState(null)

  const [busy, setBusy] =
    useState(false)

  const load = async () => {
    setBusy(true)

    try {
      const response =
        await fetch(
          '/api/ats/skill-gap',
          {
            headers: apiHeaders(token),
          }
        )

      const data =
        await response.json()

      if (!response.ok) {
        throw new Error(
          data.message ||
          'Unable to load skill gap analysis'
        )
      }

      setAnalysis(data)
setSkillGap(data)
    } catch (e) {
      setAnalysis({
        error: e.message,
      })
    } finally {
      setBusy(false)
    }
  }

  const missingSkills =
  skillGap?.missingSkills || []

  const recommendations =
    analysis?.recommendations || []

  return (
    <ModulePage
      title="Skill Gap Analysis"
      subtitle="Understand what skills you already have and what you need to learn next."
      icon={Target}
    >
      <div className="skill-intro">
        <div>
          <span className="eyebrow">
            SKILL PROFILE
          </span>

          <h2>
            Close the gap between your current
            profile and your target role.
          </h2>

          <p>
            Your skill gaps are generated from your
            latest ATS resume analysis.
          </p>
        </div>

        <button
          className="primary-btn"
          onClick={load}
          disabled={busy}
        >
          {busy
            ? 'Loading…'
            : 'Analyze Skill Gap'}

          <RefreshCw size={16} />
        </button>
      </div>

      {analysis?.error && (
        <div className="error-box">
          <AlertCircle size={16} />
          {analysis.error}
        </div>
      )}

      <div className="skill-columns">
        <section className="card-panel">
          <div className="eyebrow">
            SKILL GAPS
          </div>

          <div className="gap-list">
            {missingSkills.length > 0 ? (
              missingSkills.map(
                (skill) => (
                  <div key={skill}>
                    <Target size={15} />

                    <div>
                      <strong>
                        {skill}
                      </strong>

                      <span>
                        Skill identified as missing from your resume
                      </span>
                    </div>

                    <span className="severity medium">
                      Priority
                    </span>
                  </div>
                )
              )
            ) : (
              <p className="muted">
                Run ATS analysis first, then
                analyze your skill gap.
              </p>
            )}
          </div>
        </section>

        <section className="card-panel">
          <div className="eyebrow">
            RECOMMENDATIONS
          </div>

          <div className="gap-list">
            {recommendations.length > 0 ? (
              recommendations.map(
                (
                  recommendation,
                  index
                ) => (
                  <div key={index}>
                    <ArrowRight size={15} />

                    <div>
                      <strong>
                        Learn & Practice
                      </strong>

                      <span>
                        {recommendation}
                      </span>
                    </div>
                  </div>
                )
              )
            ) : (
              <p className="muted">
                Recommendations will appear after
                skill-gap analysis.
              </p>
            )}
          </div>
        </section>
      </div>

      <div className="card-panel">
        <div className="eyebrow">
          NEXT STEP
        </div>

        <p className="muted">
          Follow the recommendations above and use
          Career Guidance for your personalized learning
          roadmap.
        </p>

        <button
          className="secondary-btn"
          onClick={() =>
            setActivePage('career')
          }
        >
          Open Career Guidance
          <ArrowRight size={16} />
        </button>
      </div>
    </ModulePage>
  )
}

function CareerGuidance({
  token,
  skillGap,
}) {
  const [data, setData] =
    useState(null)

  const [history, setHistory] =
    useState([])

    const [latestSkillGap, setLatestSkillGap] =
  useState(skillGap || null)

    const missingSkills =
  latestSkillGap?.missingSkills || []
  const aiRoadmap = (() => {
  const guidance = data?.guidance || ''

  const start = guidance.search(/Learning Roadmap/i)

  if (start === -1) {
    return ''
  }

  const roadmapStart = guidance.indexOf('\n', start)

  if (roadmapStart === -1) {
    return ''
  }

  const endMatch = guidance.slice(roadmapStart + 1).search(
    /###?\s*Recommended Projects/i
  )

  const roadmapEnd =
    endMatch === -1
      ? guidance.length
      : roadmapStart + 1 + endMatch

  return guidance
    .slice(roadmapStart + 1, roadmapEnd)
    .trim()
})()
  const [busy, setBusy] =
    useState(false)
const loadSkillGap = async () => {
  try {
    const response = await fetch(
      '/api/ats/skill-gap',
      {
        headers: apiHeaders(token),
      }
    )

    const result = await response.json()

    if (response.ok) {
      setLatestSkillGap(result)
    }
  } catch (e) {
    console.log(
      'Unable to load skill gap:',
      e.message
    )
  }
}
useEffect(() => {
  loadSkillGap()
}, [token])

  const generate = async () => {
  setBusy(true)

  try {
    // Check the actual backend/database resume status
const resumeResponse = await fetch(
  '/api/resumes/status',
  {
    headers: apiHeaders(token),
  }
)

const resumeExists = await resumeResponse.json()

if (!resumeResponse.ok || !resumeExists) {
  setData({
    error:
      'Please upload and analyze your resume first to generate personalized career guidance.'
  })
  return
}

    // Load the latest skill-gap analysis
    await loadSkillGap()

    // Generate personalized career guidance
    const email =
  localStorage.getItem('studentEmail') || '';

const savedJobDescription = email
  ? localStorage.getItem(`${email}_jobDescription`) || ''
  : '';

const query = savedJobDescription.trim()
  ? `?jobDescription=${encodeURIComponent(
      savedJobDescription.trim()
    )}`
  : '';

const response = await fetch(
  `/api/career-guidance/ai${query}`,
  {
    headers: apiHeaders(token),
  }
)

    const result = await response.json()

    if (!response.ok) {
      throw new Error(
        result.message ||
        'Career guidance failed'
      )
    }

    setData(result)

    console.log(
      'CAREER GUIDANCE RESPONSE:',
      result
    )

const careerKey = email
  ? `${email}_careerDone`
  : 'careerDone'

localStorage.setItem(
  careerKey,
  'true'
)

loadHistory()

  } catch (e) {
    setData({
      error: e.message
    })
  } finally {
    setBusy(false)
  }
}

  const loadHistory = async () => {
    try {
      const response =
        await fetch(
          '/api/career-guidance/history',
          {
            headers: apiHeaders(token),
          }
        )

      const result =
        await response.json()

      if (response.ok) {
        setHistory(result)
      }
    } catch {}
  }

  useMemo(() => {
    loadHistory()
  }, [])

  return (
    <ModulePage
      title="AI Career Guidance"
      subtitle="Personalized career paths, skill gaps, learning resources, and a practical roadmap."
      icon={BrainCircuit}
    >
      <div className="career-hero">
        <div className="career-hero-icon">
          <BrainCircuit size={30} />
        </div>

        <div>
          <span className="eyebrow">
            PERSONALIZED AI GUIDANCE
          </span>

          <h2>
            Your next career step should be clear.
          </h2>

          <p>
            Generate guidance using your latest resume
            and ATS analysis.
          </p>
        </div>

        <button
          className="primary-btn"
          onClick={generate}
          disabled={busy}
        >
          {busy
            ? 'Generating…'
            : 'Generate Guidance'}

          <Sparkles size={16} />
        </button>
      </div>

      {data?.error && (
        <div className="error-box">
          <AlertCircle size={16} />
          {data.error}
        </div>
      )}

      {data?.guidance && (
  <div className="guidance-card">
    <div className="guidance-header">
      <div>
        <span className="eyebrow">
          AI-GENERATED CAREER PLAN
        </span>

        <h2>
          Personalized Career Guidance
        </h2>
      </div>

      <CheckCircle2 size={22} />
    </div>

    <div className="guidance-text">
      <ReactMarkdown>
        {data.guidance}
      </ReactMarkdown>
    </div>
  </div>
)}
<section className="career-roadmap">
  <div className="career-roadmap-header">
    <div>
      <span className="eyebrow">
        PERSONALIZED ROADMAP
      </span>

      <h2>
        Your Career Roadmap
      </h2>
    </div>

    <TrendingUp size={22} />
  </div>

  <div className="roadmap-list">

  <div className="roadmap-step">
    <div className="roadmap-number">1</div>

    <div className="roadmap-content">
      <h3>Learning Roadmap</h3>

      {aiRoadmap ? (
        <ReactMarkdown>
          {aiRoadmap}
        </ReactMarkdown>
      ) : (
        <p>
          Generate Career Guidance to create a personalized
          learning roadmap based on your latest resume and
          skill gaps.
        </p>
      )}

      <span className="roadmap-status">
        {aiRoadmap
          ? 'AI Personalized'
          : 'Awaiting AI Guidance'}
      </span>
    </div>
  </div>

    <div className="roadmap-step">
      <div className="roadmap-number">2</div>

      <div className="roadmap-content">
        <h3>Skills to Improve</h3>

        <p>
          {missingSkills.length > 0
            ? `Focus on ${missingSkills.join(', ')} based on your latest skill-gap analysis.`
            : 'Run Skill Gap Analysis to identify the skills you need to improve.'}
        </p>

        <span className="roadmap-status">
          {missingSkills.length > 0
            ? `${missingSkills.length} Skills Identified`
            : 'Awaiting Analysis'}
        </span>
      </div>
    </div>

    <div className="roadmap-step">
      <div className="roadmap-number">3</div>

      <div className="roadmap-content">
        <h3>Recommended Learning</h3>

        <p>
          {skillGap?.recommendations?.length > 0
            ? skillGap.recommendations.join(' ')
            : 'Complete the Skill Gap Analysis to receive personalized learning recommendations.'}
        </p>

        <span className="roadmap-status">
          {skillGap?.recommendations?.length > 0
            ? 'AI Recommended'
            : 'Awaiting Analysis'}
        </span>
      </div>
    </div>

    <div className="roadmap-step">
      <div className="roadmap-number">4</div>

      <div className="roadmap-content">
        <h3>Career Development</h3>

        <p>
          Your learning path should prioritize the skills
          identified from your latest resume and skill-gap analysis.
        </p>

        <span className="roadmap-status">
          Personalized Learning
        </span>
      </div>
    </div>

    <div className="roadmap-step">
      <div className="roadmap-number">5</div>

      <div className="roadmap-content">
        <h3>Practical Project</h3>

        <p>
          Build practical projects that demonstrate your
          current skills and the new skills identified in
          your personalized learning plan.
        </p>

        <span className="roadmap-status">
          Portfolio
        </span>
      </div>
    </div>

    <div className="roadmap-step">
      <div className="roadmap-number">6</div>

      <div className="roadmap-content">
        <h3>DSA & Aptitude</h3>

        <p>
          {(() => {
            const aptitudeHistory =
              JSON.parse(
                localStorage.getItem('aptitudeHistory') || '[]'
              )

            const latestScore =
              aptitudeHistory[0]?.score

            return latestScore != null
              ? `Your latest aptitude score is ${latestScore}%. Keep practicing DSA, logical reasoning, quantitative aptitude, and coding problems to improve your placement readiness.`
              : 'Start an aptitude assessment and practice DSA, logical reasoning, quantitative aptitude, and coding problems.'
          })()}
        </p>

        <span className="roadmap-status">
          {(() => {
            const aptitudeHistory =
              JSON.parse(
                localStorage.getItem('aptitudeHistory') || '[]'
              )

            const latestScore =
              aptitudeHistory[0]?.score

            return latestScore != null
              ? `Latest Score: ${latestScore}%`
              : 'Assessment Pending'
          })()}
        </span>
      </div>
    </div>

    <div className="roadmap-step">
      <div className="roadmap-number">7</div>

      <div className="roadmap-content">
        <h3>Resume & ATS Improvement</h3>

        <p>
          {localStorage.getItem('lastATSScore')
            ? `Your latest ATS score is ${localStorage.getItem('lastATSScore')}%. Review the ATS feedback, improve relevant keywords, strengthen project descriptions, and keep your resume targeted to the role.`
            : 'Run an ATS analysis to receive your resume score and personalized improvement suggestions.'}
        </p>

        <span className="roadmap-status">
          {localStorage.getItem('lastATSScore')
            ? `ATS Score: ${localStorage.getItem('lastATSScore')}%`
            : 'ATS Analysis Pending'}
        </span>
      </div>
    </div>

    <div className="roadmap-step">
      <div className="roadmap-number">8</div>

      <div className="roadmap-content">
        <h3>Job Matching</h3>

        <p>
          Review your latest job matches and focus on
          improving the skills required by the roles that
          best match your profile.
        </p>

        <span className="roadmap-status">
          Career Opportunities
        </span>
      </div>
    </div>

    <div className="roadmap-step">
      <div className="roadmap-number">9</div>

      <div className="roadmap-content">
        <h3>Placement Applications</h3>

        <p>
          Review your ATS score, aptitude performance,
          skill gaps, career guidance, and job matches
          before applying to suitable placement opportunities.
        </p>

        <span className="roadmap-status">
          Career Goal
        </span>
      </div>
    </div>

  </div>
</section>

      <section className="card-panel">
        <div className="card-panel-title">
          <div>
            <span className="eyebrow">
              GUIDANCE HISTORY
            </span>

            <h3>
              Previous recommendations
            </h3>
          </div>

          <Clock3 size={18} />
        </div>

        {history.length ? (
          history.map((item) => (
            <div
              className="history-row"
              key={item.id}
            >
              <div>
                <strong>
                  Career guidance #{item.id}
                </strong>

                <span>
                  {formatDate(
                    item.generatedAt
                  )}
                </span>
              </div>

              <span className="pill">
                Saved
              </span>
            </div>
          ))
        ) : (
          <p className="muted">
            No saved guidance history yet.
          </p>
        )}
      </section>
    </ModulePage>
  )
}

function PerformanceTracking({ token }) {
  const email =
    localStorage.getItem('studentEmail') || ''

  const storageKey = (key) =>
    email
      ? `${email}_${key}`
      : key

  const [aptitudeHistory, setAptitudeHistory] = useState([])


useEffect(() => {
  const loadAptitudeHistory = async () => {
    try {
      const response = await fetch(
        '/api/aptitude/history',
        {
          headers: apiHeaders(token),
        }
      )

      if (!response.ok) {
        throw new Error('Failed to load aptitude history')
      }

      const data = await response.json()
      setAptitudeHistory(data)

    } catch (error) {
      console.error(
        'APTITUDE HISTORY ERROR:',
        error
      )
    }
  }

  if (token) {
    loadAptitudeHistory()
  }
}, [token])

const apt = aptitudeHistory

console.log('APTITUDE HISTORY COUNT:', apt.length, apt)

  const ats = Number(
  localStorage.getItem(
    storageKey('lastATSScore')
  ) || 0
)

const resume = Boolean(
  localStorage.getItem(
    storageKey('resumeUploaded')
  )
)

const career = Boolean(
  localStorage.getItem(
    storageKey('careerDone')
  )
)

  const activities = [
    resume,
    ats > 0,
    career,
    apt.length > 0,
  ]

  const completion =
    Math.round(
      (activities.filter(Boolean).length /
        activities.length) *
        100
    )

  
const aptitudeAvg =
  apt.length > 0
    ? Math.round(
        (
          apt.reduce(
            (total, item) =>
              total + Number(item.correct || 0),
            0
          ) /
          apt.reduce(
            (total, item) =>
              total + Number(item.total || 0),
            0
          )
        ) * 100
      )
    : 0

  const readiness =
    Math.round(
      [
        resume ? 100 : 0,
        ats,
        career ? 100 : 0,
        aptitudeAvg,
      ].reduce(
        (a, b) => a + b,
        0
      ) / 4
    )

  return (
    <ModulePage
      title="Performance Tracking"
      subtitle="Monitor preparation progress, improvement trends, assessment history, and achievements."
      icon={TrendingUp}
    >
      <div className="performance-summary">
        <PerformanceGauge
          value={readiness}
          label="Placement Readiness"
        />

        <div className="performance-metrics">
          <div>
            <span>Progress</span>
            <strong>
              {completion}%
            </strong>
          </div>

          <div>
            <span>ATS</span>
            <strong>
              {ats || '—'}%
            </strong>
          </div>

          <div>
            <span>Aptitude Avg.</span>
            <strong>
              {aptitudeAvg || '—'}%
            </strong>
          </div>

          <div>
            <span>Assessments</span>
            <strong>
              {apt.length}
            </strong>
          </div>
        </div>
      </div>

      <div className="analytics-grid">
        <section className="card-panel">
          <div className="eyebrow">
            PROGRESS DASHBOARD
          </div>

          <h3>
            Module completion
          </h3>

          <ProgressBar
            label="Resume Analysis"
            value={
              resume ? 100 : 0
            }
          />

          <ProgressBar
            label="ATS Analysis"
            value={ats}
          />

          <ProgressBar
            label="Aptitude Assessment"
            value={aptitudeAvg}
          />

          <ProgressBar
            label="Career Guidance"
            value={
              career ? 100 : 0
            }
          />
        </section>

        <section className="card-panel">
          <div className="eyebrow">
            ACHIEVEMENTS
          </div>

          <div className="achievement-list">
            <Achievement
              active={resume}
              title="Resume Ready"
              text="Uploaded a resume"
            />

            <Achievement
              active={ats > 0}
              title="ATS Checked"
              text="Completed a target-job analysis"
            />

            <Achievement
              active={apt.length > 0}
              title="Assessment Starter"
              text="Completed an aptitude test"
            />

            <Achievement
              active={career}
              title="Career Guided"
              text="Generated a personalized roadmap"
            />
          </div>
        </section>
      </div>
    </ModulePage>
  )
}

function PerformanceGauge({
  value,
  label,
}) {
  return (
    <div className="gauge-wrap">
      <div className="gauge">
        <div>
          <strong>
            {value}%
          </strong>

          <span>
            {label}
          </span>
        </div>
      </div>
    </div>
  )
}

function ProgressBar({
  label,
  value,
}) {
  return (
    <div className="progress-row">
      <div>
        <span>{label}</span>

        <strong>
          {value}%
        </strong>
      </div>

      <div className="progress-track">
        <span
          style={{
            width: `${Math.min(
              100,
              value
            )}%`,
          }}
        />
      </div>
    </div>
  )
}

function Achievement({
  active,
  title,
  text,
}) {
  return (
    <div
      className={`achievement ${
        active ? 'active' : ''
      }`}
    >
      <Award size={17} />

      <div>
        <strong>{title}</strong>
        <span>{text}</span>
      </div>

      {active && (
        <CheckCircle2 size={16} />
      )}
    </div>
  )
}

function ModulePage({
  title,
  subtitle,
  icon: Icon,
  children,
}) {
  return (
    <div className="module-page">
      <div className="page-heading">
        <div className="heading-icon">
          <Icon size={27} />
        </div>

        <div>
          <span className="eyebrow">
            AI-DRIVEN PLACEMENT PREPARATION
          </span>

          <h1>{title}</h1>

          <p>{subtitle}</p>
        </div>
      </div>

      {children}
    </div>
  )
}
export default App
