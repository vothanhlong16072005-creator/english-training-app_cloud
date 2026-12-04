import React, { useState } from "react";
import { GoogleLogin } from "@react-oauth/google";
import { saveToken, saveUser } from "./authUtils";
import { api } from "./apiClient";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";
import { AudioLines, CheckCircle2, Eye, EyeOff, AlertCircle } from "lucide-react";

const Register = () => {
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [isGoogleLoading, setIsGoogleLoading] = useState(false);
  const { t } = useTranslation();

  const handleRegister = async (e) => {
    e.preventDefault();
    setError("");

    if (password !== confirmPassword) {
      setError(t("register.errorPasswordsDoNotMatch"));
      return;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
      setError(t("register.errorGeneric"));
      return;
    }

    setIsLoading(true);

    try {
      const res = await api.post("/api/auth/register", { username, email, password }, false);

      if (!res.ok) {
        const errorData = await res.json().catch(() => ({}));
        const errorMsg = errorData.message || t("register.errorUsernameExists");
        throw new Error(errorMsg);
      }

      const loginRes = await api.post("/api/auth/login", { username, password }, false);

      if (!loginRes.ok) {
        window.location.href = "/login?registered=true";
        return;
      }

      const loginData = await loginRes.json();

      if (loginData.token) {
        saveToken(loginData.token);
      }

      saveUser({
        userId: loginData.userId,
        username: loginData.username,
        email: loginData.email || email,
        role: loginData.role,
        avatarUrl: loginData.avatarUrl || null,
        coverUrl: loginData.coverUrl || null,
        bio: loginData.bio || null,
        dailyGoal: loginData.dailyGoal || 10,
      });

      window.location.href = "/";
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  };

  const handleGoogleSuccess = async (credentialResponse) => {
    setIsGoogleLoading(true);
    setError("");
    try {
      const res = await api.post(
        "/api/auth/google",
        { token: credentialResponse.credential },
        false
      );

      if (!res.ok) {
        throw new Error(t("login.errorGoogle"));
      }

      const data = await res.json();

      if (data.token) {
        saveToken(data.token);
      }

      saveUser({
        userId: data.userId,
        username: data.username,
        email: data.email || null,
        role: data.role,
        avatarUrl: data.avatarUrl || null,
        coverUrl: data.coverUrl || null,
        bio: data.bio || null,
        dailyGoal: data.dailyGoal || 10,
      });
      window.location.href = "/";
    } catch (err) {
      setError(err.message);
    } finally {
      setIsGoogleLoading(false);
    }
  };

  return (
    <div className="min-h-[calc(100vh-4rem)] bg-[var(--page-bg)] flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-4xl grid grid-cols-1 md:grid-cols-12 editorial-card rounded-2xl overflow-hidden shadow-lg">
        {/* Left Editorial Brand Panel */}
        <div className="hidden md:flex md:col-span-5 bg-[var(--banner-surface)] text-[var(--banner-text)] p-8 flex-col justify-between border-r border-[var(--banner-border)]">
          <div className="space-y-4">
            <div className="w-10 h-10 rounded-xl bg-[var(--cta-ink)] text-[var(--cta-ink-text)] flex items-center justify-center">
              <AudioLines className="w-5 h-5" />
            </div>
            <h2 className="text-2xl font-extrabold tracking-tight leading-snug">
              {t("hero.headline")}
            </h2>
            <p className="text-sm font-medium text-[var(--banner-text-muted)] leading-relaxed">
              {t("hero.subheadline")}
            </p>
          </div>

          <ul className="space-y-2.5 text-xs font-bold">
            <li className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 shrink-0" />
              <span>Free Cloud Progress & Speaking History</span>
            </li>
            <li className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 shrink-0" />
              <span>Personal Flashcard Vocabulary Deck</span>
            </li>
            <li className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 shrink-0" />
              <span>Instant Google OAuth2 Support</span>
            </li>
          </ul>
        </div>

        {/* Right Register Form Panel */}
        <div className="md:col-span-7 bg-[var(--surface-bg)] p-8 sm:p-10">
          <div className="mb-6">
            <h1 className="text-2xl font-extrabold tracking-tight text-[var(--text-primary)]">
              {t("register.title")}
            </h1>
            <p className="mt-1.5 text-sm text-[var(--text-secondary)]">
              {t("register.subtitle")}
            </p>
          </div>

          <form className="space-y-4" onSubmit={handleRegister}>
            {error && (
              <div className="rounded-xl bg-[var(--status-danger-bg)] border border-[var(--status-danger)]/25 px-4 py-3 flex items-center gap-2.5 text-sm text-[var(--status-danger)] font-medium">
                <AlertCircle className="w-4 h-4 shrink-0" />
                <span>{error}</span>
              </div>
            )}

            <div>
              <label
                htmlFor="username"
                className="block text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)] mb-1.5"
              >
                {t("register.username")}
              </label>
              <input
                id="username"
                name="username"
                type="text"
                required
                className="w-full rounded-lg border border-[var(--border-strong)] bg-[var(--surface-bg-muted)] py-2.5 px-3.5 text-sm text-[var(--text-primary)] placeholder:text-[var(--text-muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
                placeholder={t("register.usernamePlaceholder")}
                value={username}
                onChange={(e) => setUsername(e.target.value)}
              />
            </div>

            <div>
              <label
                htmlFor="email"
                className="block text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)] mb-1.5"
              >
                {t("register.email")}
              </label>
              <input
                id="email"
                name="email"
                type="email"
                required
                className="w-full rounded-lg border border-[var(--border-strong)] bg-[var(--surface-bg-muted)] py-2.5 px-3.5 text-sm text-[var(--text-primary)] placeholder:text-[var(--text-muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
                placeholder={t("register.emailPlaceholder")}
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label
                  htmlFor="password"
                  className="block text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)] mb-1.5"
                >
                  {t("register.password")}
                </label>
                <div className="relative">
                  <input
                    id="password"
                    name="password"
                    type={showPassword ? "text" : "password"}
                    required
                    className="w-full rounded-lg border border-[var(--border-strong)] bg-[var(--surface-bg-muted)] py-2.5 pl-3.5 pr-9 text-sm text-[var(--text-primary)] placeholder:text-[var(--text-muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
                    placeholder="••••••••"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword(!showPassword)}
                    aria-label={showPassword ? "Hide password" : "Show password"}
                    className="absolute right-2.5 top-1/2 -translate-y-1/2 text-[var(--text-muted)] hover:text-[var(--text-primary)]"
                  >
                    {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                  </button>
                </div>
              </div>

              <div>
                <label
                  htmlFor="confirmPassword"
                  className="block text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)] mb-1.5"
                >
                  {t("register.confirmPassword")}
                </label>
                <input
                  id="confirmPassword"
                  name="confirmPassword"
                  type={showPassword ? "text" : "password"}
                  required
                  className="w-full rounded-lg border border-[var(--border-strong)] bg-[var(--surface-bg-muted)] py-2.5 px-3.5 text-sm text-[var(--text-primary)] placeholder:text-[var(--text-muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
                  placeholder={t("register.confirmPasswordPlaceholder")}
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={isLoading}
              className="w-full rounded-xl bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] px-4 py-2.5 text-sm font-bold text-white shadow-xs disabled:opacity-60 disabled:cursor-not-allowed mt-2"
            >
              {isLoading ? t("register.loading") : t("register.submit")}
            </button>
          </form>

          <div className="relative my-6">
            <div className="absolute inset-0 flex items-center">
              <div className="w-full border-t border-[var(--border-color)]" />
            </div>
            <div className="relative flex justify-center text-xs font-semibold uppercase tracking-wider">
              <span className="bg-[var(--surface-bg)] px-3 text-[var(--text-muted)]">
                {t("login.or")}
              </span>
            </div>
          </div>

          <div
            className={`flex justify-center transition-opacity ${
              isGoogleLoading ? "opacity-50 pointer-events-none" : ""
            }`}
          >
            <GoogleLogin
              onSuccess={handleGoogleSuccess}
              onError={() => setError(t("login.errorGoogleRetry"))}
              width="360"
              text="signup_with"
              shape="rectangular"
              logo_alignment="left"
            />
          </div>

          {isGoogleLoading && (
            <p className="text-center text-xs text-[var(--text-muted)] mt-3">
              {t("login.processing")}
            </p>
          )}

          <p className="mt-6 text-center text-sm text-[var(--text-secondary)]">
            {t("register.alreadyHaveAccount")}{" "}
            <Link
              to="/login"
              className="font-bold text-[var(--accent-primary)] hover:underline"
            >
              {t("register.loginNow")}
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
};

export default Register;
