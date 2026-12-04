import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { AudioLines, Cloud, Database, Cpu } from "lucide-react";

const Footer = () => {
  const { t } = useTranslation();

  return (
    <footer className="w-full bg-[var(--surface-bg)] border-t border-[var(--border-color)] mt-20">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 py-12">
        <div className="grid grid-cols-1 md:grid-cols-12 gap-10">
          {/* Brand & Summary */}
          <div className="md:col-span-5 space-y-3">
            <Link to="/" className="inline-flex items-center gap-2.5">
              <div className="w-8 h-8 rounded-lg bg-[#121117] dark:bg-[#FF85B3] flex items-center justify-center text-white dark:text-[#121117]">
                <AudioLines className="w-4 h-4" strokeWidth={2.2} />
              </div>
              <span className="text-lg font-extrabold tracking-tight text-[var(--text-primary)]">
                {t("header.brand")}
              </span>
            </Link>
            <p className="text-[var(--text-secondary)] text-sm leading-relaxed max-w-sm">
              {t("footer.tagline")}
            </p>
          </div>

          {/* Platform Links (Only real working routes) */}
          <div className="md:col-span-3 space-y-3">
            <h4 className="text-xs font-bold uppercase tracking-wider text-[var(--text-primary)]">
              {t("footer.platform")}
            </h4>
            <ul className="space-y-2.5 text-sm">
              <li>
                <Link to="/" className="text-[var(--text-secondary)] hover:text-[var(--text-primary)]">
                  {t("footer.lessons")}
                </Link>
              </li>
              <li>
                <Link to="/vocabulary" className="text-[var(--text-secondary)] hover:text-[var(--text-primary)]">
                  {t("footer.vocabulary")}
                </Link>
              </li>
              <li>
                <Link to="/account" className="text-[var(--text-secondary)] hover:text-[var(--text-primary)]">
                  {t("footer.account")}
                </Link>
              </li>
              <li>
                <Link to="/history" className="text-[var(--text-secondary)] hover:text-[var(--text-primary)]">
                  {t("footer.history")}
                </Link>
              </li>
            </ul>
          </div>

          {/* Cloud Infrastructure Specs */}
          <div className="md:col-span-4 space-y-3">
            <h4 className="text-xs font-bold uppercase tracking-wider text-[var(--text-primary)]">
              {t("footer.architecture")}
            </h4>
            <div className="grid grid-cols-1 gap-2 text-xs text-[var(--text-secondary)]">
              <div className="flex items-center gap-2 px-3 py-2 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-color)]">
                <Cloud className="w-3.5 h-3.5 text-[var(--accent-primary)] shrink-0" />
                <span>Render Blueprint PaaS • GitHub Actions CI/CD</span>
              </div>
              <div className="flex items-center gap-2 px-3 py-2 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-color)]">
                <Database className="w-3.5 h-3.5 text-[var(--status-success)] shrink-0" />
                <span>PostgreSQL 16 DBaaS • Cloudinary Media CDN</span>
              </div>
              <div className="flex items-center gap-2 px-3 py-2 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-color)]">
                <Cpu className="w-3.5 h-3.5 text-[var(--status-warning)] shrink-0" />
                <span>FastAPI + Faster-Whisper Speech Engine</span>
              </div>
            </div>
          </div>
        </div>

        <div className="mt-10 pt-6 border-t border-[var(--border-color)] flex flex-col sm:flex-row items-start sm:items-center justify-between gap-2 text-xs text-[var(--text-muted)]">
          <p>
            &copy; {new Date().getFullYear()} {t("header.brand")}. {t("footer.cloudNote")}
          </p>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
