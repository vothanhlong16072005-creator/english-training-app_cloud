import { useState } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import { getUser, logout } from "../auth/authUtils";
import { useTheme } from "../theme/ThemeContext";
import { useTranslation } from "react-i18next";
import { Sun, Moon, Languages, LogOut, Menu, X, AudioLines } from "lucide-react";

const Header = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const user = getUser();
  const { isDark, toggleTheme } = useTheme();
  const { t, i18n } = useTranslation();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const isVi = i18n.language === "vi";

  const handleLogout = () => {
    logout();
    setMobileMenuOpen(false);
    navigate("/login");
  };

  const toggleLanguage = () => {
    i18n.changeLanguage(isVi ? "en" : "vi");
  };

  const navLinks = [
    { to: "/", label: t("header.lessons") },
    { to: "/vocabulary", label: t("header.vocabulary") },
    { to: "/account", label: t("header.account") },
  ];

  const isRouteActive = (to) => {
    if (to === "/") {
      return location.pathname === "/" || location.pathname.startsWith("/lesson/");
    }
    return location.pathname.startsWith(to);
  };

  return (
    <header className="sticky top-0 z-50 bg-[var(--surface-bg)]/95 backdrop-blur-md border-b border-[var(--border-color)]">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between gap-4">
        {/* Brand Wordmark */}
        <div className="flex items-center gap-8">
          <Link
            to="/"
            onClick={() => setMobileMenuOpen(false)}
            className="flex items-center gap-2.5 group focus:outline-none focus-visible:ring-2 focus-visible:ring-[var(--accent-primary)] rounded-lg py-1"
            title="EnglishMaster"
          >
            <div className="w-8 h-8 rounded-lg bg-[#FF85B3] border border-[#121117]/15 flex items-center justify-center text-[#121117] transition-transform group-hover:scale-105">
              <AudioLines className="w-4 h-4" strokeWidth={2.2} />
            </div>
            <div className="flex items-baseline gap-2">
              <span className="text-lg font-extrabold tracking-tight text-[var(--text-primary)]">
                {t("header.brand")}
              </span>
              <span className="hidden lg:inline-block text-[11px] font-semibold text-[var(--text-muted)]">
                {t("header.brandSub")}
              </span>
            </div>
          </Link>

          {/* Desktop Navigation */}
          <nav className="hidden md:flex items-center gap-1" aria-label="Main navigation">
            {navLinks.map((link) => {
              const active = isRouteActive(link.to);
              return (
                <Link
                  key={link.to}
                  to={link.to}
                  className={`px-3.5 py-2 rounded-lg text-sm font-semibold transition-colors inline-flex items-center gap-2 ${
                    active
                      ? "bg-[var(--accent-soft)] text-[var(--accent-primary)] font-bold"
                      : "text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--surface-bg-muted)]/60"
                  }`}
                >
                  {active && <span className="w-1.5 h-1.5 rounded-full bg-[var(--accent-primary)]" />}
                  {link.label}
                </Link>
              );
            })}
          </nav>
        </div>

        {/* Right Controls */}
        <div className="flex items-center gap-2 sm:gap-3">
          {/* Language Switch */}
          <button
            type="button"
            onClick={toggleLanguage}
            className="inline-flex items-center gap-1.5 px-2.5 py-1.5 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-color)] text-xs font-bold text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:border-[var(--border-strong)]"
            aria-label={isVi ? "Switch to English" : "Chuyển sang tiếng Việt"}
            title={isVi ? "English" : "Tiếng Việt"}
          >
            <Languages className="w-3.5 h-3.5" strokeWidth={1.75} />
            <span>{isVi ? "VI" : "EN"}</span>
          </button>

          {/* Theme Switch */}
          <button
            type="button"
            onClick={toggleTheme}
            className="inline-flex items-center justify-center w-8 h-8 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-color)] text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:border-[var(--border-strong)]"
            aria-label={isDark ? t("header.lightLabel") : t("header.darkLabel")}
            title={isDark ? t("header.light") : t("header.dark")}
          >
            {isDark ? <Sun className="w-4 h-4" strokeWidth={1.75} /> : <Moon className="w-4 h-4" strokeWidth={1.75} />}
          </button>

          <div className="w-px h-5 bg-[var(--border-color)] hidden sm:block" />

          {/* User Auth Controls */}
          {user ? (
            <div className="hidden sm:flex items-center gap-2.5">
              <Link
                to="/account"
                className="flex items-center gap-2 px-2 py-1 rounded-lg hover:bg-[var(--surface-bg-muted)] transition-colors"
              >
                {user.avatarUrl ? (
                  <img
                    src={user.avatarUrl}
                    alt={user.username}
                    className="w-7 h-7 rounded-full object-cover border border-[var(--border-strong)]"
                  />
                ) : (
                  <div className="w-7 h-7 rounded-full bg-[var(--accent-primary)] flex items-center justify-center text-white text-xs font-bold">
                    {user.username?.charAt(0).toUpperCase()}
                  </div>
                )}
                <span className="text-sm font-semibold text-[var(--text-primary)] max-w-[140px] truncate hidden lg:inline">
                  {user.username}
                </span>
              </Link>

              <button
                type="button"
                onClick={handleLogout}
                className="inline-flex items-center gap-1.5 px-2.5 py-1.5 rounded-lg text-xs font-semibold text-[var(--text-secondary)] hover:text-[var(--status-danger)] hover:bg-[var(--status-danger-bg)]"
                aria-label={t("header.logout")}
                title={t("header.logout")}
              >
                <LogOut className="w-3.5 h-3.5" strokeWidth={1.75} />
                <span className="hidden lg:inline">{t("header.logout")}</span>
              </button>
            </div>
          ) : (
            <div className="hidden sm:flex items-center gap-2">
              <Link
                to="/login"
                className="px-3.5 py-1.5 text-sm font-semibold text-[var(--text-secondary)] hover:text-[var(--text-primary)] rounded-lg hover:bg-[var(--surface-bg-muted)]"
              >
                {t("header.login")}
              </Link>
              <Link
                to="/register"
                className="px-4 py-1.5 text-sm font-semibold text-white bg-[#121117] hover:bg-[#272530] dark:bg-[var(--accent-primary)] dark:hover:bg-[var(--accent-primary-hover)] rounded-lg"
              >
                {t("header.register")}
              </Link>
            </div>
          )}

          {/* Mobile Menu Toggle */}
          <button
            type="button"
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
            className="md:hidden inline-flex items-center justify-center w-9 h-9 rounded-lg border border-[var(--border-color)] text-[var(--text-primary)]"
            aria-label="Toggle navigation menu"
          >
            {mobileMenuOpen ? <X className="w-4 h-4" /> : <Menu className="w-4 h-4" />}
          </button>
        </div>
      </div>

      {/* Mobile Drawer */}
      {mobileMenuOpen && (
        <div className="md:hidden border-t border-[var(--border-color)] bg-[var(--surface-bg)] px-4 py-4 space-y-2">
          {navLinks.map((link) => {
            const active = isRouteActive(link.to);
            return (
              <Link
                key={link.to}
                to={link.to}
                onClick={() => setMobileMenuOpen(false)}
                className={`block px-3.5 py-2.5 rounded-lg text-sm font-semibold ${
                  active
                    ? "bg-[var(--surface-bg-muted)] text-[var(--text-primary)]"
                    : "text-[var(--text-secondary)]"
                }`}
              >
                {link.label}
              </Link>
            );
          })}

          <div className="pt-2 border-t border-[var(--border-color)] flex items-center justify-between gap-2">
            {user ? (
              <>
                <Link
                  to="/account"
                  onClick={() => setMobileMenuOpen(false)}
                  className="text-sm font-semibold text-[var(--text-primary)] truncate"
                >
                  {user.username}
                </Link>
                <button
                  type="button"
                  onClick={handleLogout}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold text-[var(--status-danger)] bg-[var(--status-danger-bg)]"
                >
                  <LogOut className="w-3.5 h-3.5" />
                  {t("header.logout")}
                </button>
              </>
            ) : (
              <div className="flex w-full gap-2">
                <Link
                  to="/login"
                  onClick={() => setMobileMenuOpen(false)}
                  className="flex-1 text-center py-2 text-sm font-semibold border border-[var(--border-strong)] rounded-lg text-[var(--text-primary)]"
                >
                  {t("header.login")}
                </Link>
                <Link
                  to="/register"
                  onClick={() => setMobileMenuOpen(false)}
                  className="flex-1 text-center py-2 text-sm font-semibold bg-[#121117] text-white dark:bg-[var(--accent-primary)] rounded-lg"
                >
                  {t("header.register")}
                </Link>
              </div>
            )}
          </div>
        </div>
      )}
    </header>
  );
};

export default Header;
