import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../auth/apiClient";
import { useTranslation } from "react-i18next";
import {
  AlertCircle,
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  CloudUpload,
  FileText,
  Globe,
  Loader2,
  Lock,
  Sparkles,
  X,
  Zap,
} from "lucide-react";

export default function CloudStudioModal({ isOpen, onClose, onLessonCreated }) {
  const { t } = useTranslation();
  const navigate = useNavigate();

  const [youtubeUrl, setYoutubeUrl] = useState("");
  const [title, setTitle] = useState("");
  const [level, setLevel] = useState("B1");
  const [visibility, setVisibility] = useState("PRIVATE");
  const [transcriptText, setTranscriptText] = useState("");
  const [showTranscriptBox, setShowTranscriptBox] = useState(false);
  const [quota, setQuota] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [job, setJob] = useState(null);
  const [error, setError] = useState("");

  const fetchQuota = useCallback(() => {
    api
      .get("/api/studio/quota")
      .then((res) => (res?.ok ? res.json() : null))
      .then((data) => {
        if (data) setQuota(data);
      })
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (!isOpen) return;
    setError("");
    fetchQuota();
  }, [isOpen, fetchQuota]);

  const activeJobId = job?.id;
  const activeJobStatus = job?.status;

  // Poll active async job until COMPLETED or FAILED
  useEffect(() => {
    if (!isOpen || !activeJobId || activeJobStatus === "COMPLETED" || activeJobStatus === "FAILED") {
      return;
    }
    const timer = setInterval(async () => {
      try {
        const res = await api.get(`/api/studio/jobs/${activeJobId}`);
        if (!res?.ok) return;
        const updated = await res.json();
        setJob(updated);
        if (updated.status === "COMPLETED") {
          fetchQuota();
          onLessonCreated?.();
        } else if (
          updated.status === "FAILED" &&
          updated.errorMessage &&
          (updated.errorMessage.includes("YOUTUBE_CLOUD_IP_BLOCKED") ||
            updated.errorMessage.toLowerCase().includes("transcript"))
        ) {
          setShowTranscriptBox(true);
        }
      } catch {
        // transient polling error ignored
      }
    }, 2000);
    return () => clearInterval(timer);
  }, [isOpen, activeJobId, activeJobStatus, onLessonCreated, fetchQuota]);

  if (!isOpen) return null;

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!youtubeUrl.trim()) return;
    setError("");
    setSubmitting(true);
    setJob(null);

    try {
      const res = await api.post("/api/studio/lessons/import", {
        youtubeUrl: youtubeUrl.trim(),
        title: title.trim(),
        level,
        visibility,
        category: "Cloud Studio",
        transcriptText: transcriptText.trim(),
      });
      const payload = await res.json().catch(() => ({}));
      if (!res.ok) {
        throw new Error(payload.error || t("cloudStudio.importError"));
      }
      setJob(payload);
      fetchQuota();
      if (payload.status === "COMPLETED") {
        onLessonCreated?.();
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  const resetAndClose = () => {
    setYoutubeUrl("");
    setTitle("");
    setTranscriptText("");
    setShowTranscriptBox(false);
    setJob(null);
    setError("");
    onClose();
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm"
      onClick={resetAndClose}
    >
      <div
        className="relative w-full max-w-xl rounded-2xl bg-[var(--surface-bg)] border border-[var(--border-color)] shadow-2xl overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="px-6 py-4 bg-[var(--banner-surface)] text-[var(--banner-text)] border-b border-[var(--banner-border)] flex items-center justify-between gap-3">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-xl bg-[var(--cta-ink)] text-[var(--cta-ink-text)] flex items-center justify-center">
              <CloudUpload className="w-4 h-4" />
            </div>
            <div>
              <h3 className="text-base font-extrabold tracking-tight">
                {t("cloudStudio.modalTitle")}
              </h3>
              <p className="text-xs font-medium text-[var(--banner-text-muted)]">
                {t("cloudStudio.modalSubtitle")}
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={resetAndClose}
            className="p-1.5 rounded-lg bg-[var(--cta-ink)]/10 hover:bg-[var(--cta-ink)]/20 cursor-pointer"
            aria-label="Close"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="p-6 space-y-5">
          {/* Quota Pill */}
          {quota && (
            <div className="flex items-center justify-between px-3.5 py-2 rounded-xl bg-[var(--surface-bg-muted)] border border-[var(--border-color)] text-xs">
              <span className="font-semibold text-[var(--text-secondary)]">
                {t("cloudStudio.quotaLabel")}
              </span>
              <span className="font-mono-ipa font-bold text-[var(--accent-primary)]">
                {quota.remainingToday} / {quota.dailyLimit}
              </span>
            </div>
          )}

          {error && (
            <div className="p-3.5 rounded-xl bg-[var(--status-danger-bg)] border border-[var(--status-danger)]/25 text-[var(--status-danger)] text-xs font-semibold flex items-start gap-2">
              <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
              <span>{error}</span>
            </div>
          )}

          {/* Active / Completed Job Progress Card */}
          {job && (
            <div className="p-4 rounded-xl bg-[var(--surface-bg-muted)] border border-[var(--border-color)] space-y-3">
              <div className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-2 text-xs font-bold text-[var(--text-primary)]">
                  {job.status === "COMPLETED" ? (
                    <CheckCircle2 className="w-4 h-4 text-[var(--status-success)]" />
                  ) : job.status === "FAILED" ? (
                    <AlertCircle className="w-4 h-4 text-[var(--status-danger)]" />
                  ) : (
                    <Loader2 className="w-4 h-4 text-[var(--accent-primary)] animate-spin" />
                  )}
                  <span>{t(`cloudStudio.status_${job.status}`, job.status)}</span>
                </div>

                {job.cacheHit && (
                  <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-md bg-emerald-500/15 text-emerald-600 dark:text-emerald-400 text-[11px] font-bold">
                    <Zap className="w-3 h-3" />
                    {t("cloudStudio.cacheHitBadge")}
                  </span>
                )}
              </div>

              <div className="w-full h-2 rounded-full bg-[var(--surface-bg)] overflow-hidden border border-[var(--border-color)]">
                <div
                  className="h-full transition-all duration-300"
                  style={{
                    width: `${job.progressPercent || 10}%`,
                    background: "linear-gradient(90deg, #FF85B3 0%, #D61F69 100%)",
                  }}
                />
              </div>

              {job.status === "FAILED" && job.errorMessage && (
                <p className="text-xs text-[var(--status-danger)]">{job.errorMessage}</p>
              )}

              {job.status === "COMPLETED" && job.lessonId && (
                <div className="flex items-center justify-between pt-1">
                  <span className="text-xs text-[var(--text-secondary)]">
                    {t("cloudStudio.sentencesReady", { count: job.totalSentences || 0 })}
                  </span>
                  <button
                    type="button"
                    onClick={() => {
                      const targetId = job.lessonId;
                      resetAndClose();
                      navigate(`/lesson/${targetId}`);
                    }}
                    className="px-4 py-1.5 rounded-lg bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white text-xs font-bold cursor-pointer"
                  >
                    {t("cloudStudio.openLessonBtn")}
                  </button>
                </div>
              )}
            </div>
          )}

          {/* Import Form */}
          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)] mb-1.5">
                {t("cloudStudio.urlLabel")}
              </label>
              <input
                type="url"
                required
                value={youtubeUrl}
                onChange={(e) => setYoutubeUrl(e.target.value)}
                placeholder="https://www.youtube.com/watch?v=..."
                className="w-full px-3.5 py-2.5 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] text-sm text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
              />
            </div>

            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)] mb-1.5">
                {t("cloudStudio.titleLabel")}
              </label>
              <input
                type="text"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder={t("cloudStudio.titlePlaceholder")}
                className="w-full px-3.5 py-2.5 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] text-sm text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
              />
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)] mb-1.5">
                  CEFR Level
                </label>
                <select
                  value={level}
                  onChange={(e) => setLevel(e.target.value)}
                  className="w-full px-3 py-2.5 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] text-sm text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
                >
                  <option value="A1">A1 · Beginner</option>
                  <option value="A2">A2 · Elementary</option>
                  <option value="B1">B1 · Intermediate</option>
                  <option value="B2">B2 · Upper-Intermediate</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-bold uppercase tracking-wider text-[var(--text-secondary)] mb-1.5">
                  {t("cloudStudio.visibilityLabel")}
                </label>
                <div className="grid grid-cols-2 gap-2">
                  <button
                    type="button"
                    onClick={() => setVisibility("PRIVATE")}
                    className={`flex items-center justify-center gap-1.5 py-2.5 rounded-lg border text-xs font-bold cursor-pointer ${
                      visibility === "PRIVATE"
                        ? "border-[var(--accent-primary)] bg-[var(--accent-soft)] text-[var(--accent-primary)]"
                        : "border-[var(--border-strong)] bg-[var(--surface-bg-muted)] text-[var(--text-secondary)]"
                    }`}
                  >
                    <Lock className="w-3.5 h-3.5" />
                    <span>{t("cloudStudio.private")}</span>
                  </button>
                  <button
                    type="button"
                    onClick={() => setVisibility("PUBLIC")}
                    className={`flex items-center justify-center gap-1.5 py-2.5 rounded-lg border text-xs font-bold cursor-pointer ${
                      visibility === "PUBLIC"
                        ? "border-[var(--accent-primary)] bg-[var(--accent-soft)] text-[var(--accent-primary)]"
                        : "border-[var(--border-strong)] bg-[var(--surface-bg-muted)] text-[var(--text-secondary)]"
                    }`}
                  >
                    <Globe className="w-3.5 h-3.5" />
                    <span>{t("cloudStudio.public")}</span>
                  </button>
                </div>
              </div>
            </div>

            {/* Optional / Fallback Pasted Transcript Box */}
            <div className="rounded-xl border border-[var(--border-color)] bg-[var(--surface-bg-muted)]/60 overflow-hidden">
              <button
                type="button"
                onClick={() => setShowTranscriptBox((prev) => !prev)}
                className="w-full px-3.5 py-2.5 flex items-center justify-between text-xs font-bold text-[var(--text-secondary)] hover:text-[var(--text-primary)] cursor-pointer"
              >
                <span className="inline-flex items-center gap-2">
                  <FileText className="w-3.5 h-3.5 text-[var(--accent-primary)]" />
                  <span>{t("cloudStudio.transcriptToggle")}</span>
                </span>
                {showTranscriptBox ? (
                  <ChevronUp className="w-4 h-4" />
                ) : (
                  <ChevronDown className="w-4 h-4" />
                )}
              </button>

              {showTranscriptBox && (
                <div className="px-3.5 pb-3.5 space-y-2 border-t border-[var(--border-color)] pt-2.5">
                  <p className="text-[11px] text-[var(--text-muted)] leading-relaxed">
                    {t("cloudStudio.transcriptHint")}
                  </p>
                  <textarea
                    rows={4}
                    value={transcriptText}
                    onChange={(e) => setTranscriptText(e.target.value)}
                    placeholder={t("cloudStudio.transcriptPlaceholder")}
                    className="w-full px-3 py-2 rounded-lg bg-[var(--surface-bg)] border border-[var(--border-strong)] text-xs font-mono-ipa text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)] resize-y"
                  />
                </div>
              )}
            </div>

            <div className="pt-2 flex justify-end gap-3">
              <button
                type="button"
                onClick={resetAndClose}
                className="px-4 py-2 rounded-xl border border-[var(--border-strong)] text-xs font-bold text-[var(--text-secondary)] cursor-pointer"
              >
                {t("vocabularyPage.btnCancel")}
              </button>
              <button
                type="submit"
                disabled={submitting || (job && job.status !== "COMPLETED" && job.status !== "FAILED")}
                className="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white text-xs font-bold shadow-xs disabled:opacity-60 cursor-pointer"
              >
                <Sparkles className="w-3.5 h-3.5" />
                <span>
                  {submitting ? t("cloudStudio.submitting") : t("cloudStudio.submitBtn")}
                </span>
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}

