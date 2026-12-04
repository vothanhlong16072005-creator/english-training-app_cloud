import React, { useState } from "react";
import { GoogleLogin } from "@react-oauth/google";
import { saveToken, saveUser } from "./authUtils";
import { api } from "./apiClient";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";
import { AudioLines, CheckCircle2, Eye, EyeOff, AlertCircle, Sparkles } from "lucide-react";

const persistAuthPayload = (data) => {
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
};

const Login = () => {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [isGoogleLoading, setIsGoogleLoading] = useState(false);
  const { t } = useTranslation();

  const handleLogin = async (e) => {
    e.preventDefault();
    setError("");
    setIsLoading(true);

    try {
      const res = await api.post("/api/auth/login", { username, password }, false);

      if (!res.ok) {
        throw new Error(t("login.errorCredentials"));
      }

      const data = await res.json();
      persistAuthPayload(data);
      window.location.href = "/";
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  };

  const handleDemoLogin = async () => {
    setUsername("demo_student");
    setPassword("Demo@2026");
    setError("");
    setIsLoading(true);
    try {
      const res = await api.post(
        "/api/auth/login",
        { username: "demo_student", password: "Demo@2026" },
        false
      );
      if (!res.ok) {
        throw new Error(t("login.errorCredentials"));
      }
      const data = await res.json();
      persistAuthPayload(data);
      window.location.href = "/account";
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
      persistAuthPayload(data);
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
              <span>Faster-Whisper AI Pronunciation Scoring</span>
            </li>
            <li className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 shrink-0" />
              <span>Cloud-Synced Personal Flashcard Deck</span>
            </li>
            <li className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 shrink-0" />
              <span>YouTube Shadowing & Dictation Studio</span>
            </li>
          </ul>
        </div>

        {/* Right Form Panel */}
        <div className="md:col-span-7 bg-[var(--surface-bg)] p-8 sm:p-10">
          <div className="mb-6">
            <h1 className="text-2xl font-extrabold tracking-tight text-[var(--text-primary)]">
              {t("login.title")}
            </h1>
            <p className="mt-1.5 text-sm text-[var(--text-secondary)]">
              {t("login.subtitle")}
            </p>
          </div>

          <form className="space-y-5" onSubmit={handleLogin}>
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
                {t("login.username")}
              </label>
              <input
                id="username"
                name="username"
                type="text"
                required
                className="w-full rounded-lg border border-[var(--border-strong)] bg-[var(--surface-bg-muted)] py-2.5 px-3.5 text-sm text-[var(--text-primary)] placeholder:text-[var(--text-muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
                placeholder={t("login.usernamePlaceholder")}
                value={username}
                onChange={(e) => setUsername(e.target.value)}
              />
            </div>

            <div>
              <label
                htmlFor="password"
                className="block text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)] mb-1.5"
              >
                {t("login.password")}
              </label>
              <div className="relative">
                <input
                  id="password"
                  name="password"
                  type={showPassword ? "text" : "password"}
                  required
                  className="w-full rounded-lg border border-[var(--border-strong)] bg-[var(--surface-bg-muted)] py-2.5 pl-3.5 pr-10 text-sm text-[var(--text-primary)] placeholder:text-[var(--text-muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
                  placeholder="••••••••"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  aria-label={showPassword ? "Hide password" : "Show password"}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-[var(--text-muted)] hover:text-[var(--text-primary)]"
                >
                  {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
              </div>
            </div>

            <button
              type="submit"
              disabled={isLoading}
              className="w-full rounded-xl bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] px-4 py-2.5 text-sm font-bold text-white shadow-xs disabled:opacity-60 disabled:cursor-not-allowed cursor-pointer"
            >
              {isLoading ? t("login.loading") : t("login.submit")}
            </button>

            {/* Instant Demo Student Quick Access */}
            <button
              type="button"
              onClick={handleDemoLogin}
              disabled={isLoading}
              className="w-full rounded-xl border border-[var(--banner-border)]/40 bg-[var(--accent-soft)] hover:bg-[var(--banner-surface)]/30 px-4 py-2.5 text-xs font-bold text-[var(--accent-primary)] flex items-center justify-center gap-2 transition-colors disabled:opacity-60 cursor-pointer"
            >
              <Sparkles className="w-3.5 h-3.5" />
              <span>{t("login.demoBtn")}</span>
            </button>
          </form>

          {/* Divider */}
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
              text="signin_with"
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
            {t("login.noAccount")}{" "}
            <Link
              to="/register"
              className="font-bold text-[var(--accent-primary)] hover:underline"
            >
              {t("login.registerNow")}
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
};

export default Login;
