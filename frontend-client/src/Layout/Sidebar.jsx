import React from "react";
import { useNavigate } from "react-router-dom";
import { useTranslation } from "react-i18next";
import {
  Settings,
  History as HistoryIcon,
  ArrowLeft,
  LogOut,
  Plus,
  BookOpen,
} from "lucide-react";

export default function Sidebar({
  user,
  lessonCount,
  onNavigateHome,
  onLogout,
  onAddLesson,
}) {
  const navigate = useNavigate();
  const { t } = useTranslation();

  return (
    <aside className="w-full lg:w-72 shrink-0 flex flex-col gap-5">
      {/* Admin Profile Card */}
      <div className="editorial-card rounded-2xl p-6 flex flex-col items-center text-center">
        <div className="w-16 h-16 mb-3">
          {user?.avatarUrl ? (
            <img
              src={user.avatarUrl}
              alt={user?.username || "Admin"}
              className="w-full h-full rounded-full object-cover border border-[var(--border-strong)]"
              onError={(e) => {
                e.target.onerror = null;
                e.target.src = `https://ui-avatars.com/api/?name=${encodeURIComponent(
                  user?.username || "A"
                )}&background=2563eb&color=ffffff`;
              }}
            />
          ) : (
            <div className="w-full h-full bg-[var(--accent-soft)] text-[var(--accent-primary)] rounded-full flex items-center justify-center text-2xl font-extrabold">
              {user?.username?.charAt(0).toUpperCase() || "A"}
            </div>
          )}
        </div>

        <h2 className="text-lg font-bold text-[var(--text-primary)]">
          {user?.username || t("sidebar.anonymous")}
        </h2>
        <span className="text-[11px] font-bold text-[var(--accent-primary)] bg-[var(--accent-soft)] px-3 py-1 rounded-md mt-2 tracking-wider uppercase">
          {user?.role || t("sidebar.role")}
        </span>

        <div className="w-full h-px bg-[var(--border-color)] my-5" />

        <div className="w-full flex flex-col gap-2 mb-4">
          <button
            type="button"
            onClick={() => navigate("/account")}
            className="w-full py-2 px-3 bg-[var(--surface-bg-muted)] hover:bg-[var(--surface-hover)] text-[var(--text-primary)] text-sm font-semibold rounded-lg inline-flex items-center justify-center gap-2"
          >
            <Settings className="w-4 h-4" />
            <span>{t("sidebar.editInfo")}</span>
          </button>
          <button
            type="button"
            onClick={() => navigate("/history")}
            className="w-full py-2 px-3 bg-[var(--surface-bg-muted)] hover:bg-[var(--surface-hover)] text-[var(--text-primary)] text-sm font-semibold rounded-lg inline-flex items-center justify-center gap-2"
          >
            <HistoryIcon className="w-4 h-4" />
            <span>{t("sidebar.history")}</span>
          </button>
        </div>

        <div className="w-full h-px bg-[var(--border-color)] mb-4" />

        <button
          type="button"
          onClick={onNavigateHome}
          className="w-full py-2 text-[var(--text-secondary)] hover:text-[var(--text-primary)] text-sm font-semibold inline-flex items-center justify-center gap-1.5"
        >
          <ArrowLeft className="w-4 h-4" />
          <span>{t("sidebar.goHome")}</span>
        </button>
        <button
          type="button"
          onClick={onLogout}
          className="w-full py-2 text-[var(--status-danger)] hover:opacity-80 text-sm font-semibold inline-flex items-center justify-center gap-1.5"
        >
          <LogOut className="w-4 h-4" />
          <span>{t("sidebar.logoutLabel")}</span>
        </button>
      </div>

      {/* Operations Card */}
      <div className="editorial-card rounded-2xl p-6 flex-1 flex flex-col">
        <h3 className="text-xs font-bold text-[var(--text-muted)] uppercase tracking-wider mb-4">
          {t("sidebar.operations")}
        </h3>

        <button
          type="button"
          onClick={onAddLesson}
          className="w-full py-3 px-4 bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white rounded-xl font-bold text-sm inline-flex justify-center items-center gap-2"
        >
          <Plus className="w-4 h-4" />
          <span>{t("sidebar.addLesson")}</span>
        </button>

        <button
          type="button"
          onClick={() => navigate("/admin/vocabulary")}
          className="w-full mt-3 py-2.5 px-4 bg-[var(--surface-bg-muted)] hover:bg-[var(--surface-hover)] text-[var(--text-primary)] border border-[var(--border-color)] rounded-xl font-semibold inline-flex justify-center items-center gap-2 text-sm"
        >
          <BookOpen className="w-4 h-4 text-[var(--accent-primary)]" />
          <span>{t("sidebar.manageVocab")}</span>
        </button>

        <div className="mt-auto pt-6 text-center text-xs text-[var(--text-muted)] font-medium">
          {t("sidebar.totalLessons", { count: lessonCount })}
        </div>
      </div>
    </aside>
  );
}
