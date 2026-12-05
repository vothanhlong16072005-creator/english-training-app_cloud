import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../auth/apiClient";
import {
  BookmarkPlus,
  Check,
  Database,
  Flame,
  Play,
  Volume2,
} from "lucide-react";

function speakWord(word) {
  if (!word || typeof window === "undefined" || !window.speechSynthesis) return;
  window.speechSynthesis.cancel();
  const utterance = new SpeechSynthesisUtterance(word);
  utterance.lang = "en-US";
  utterance.rate = 0.88;
  window.speechSynthesis.speak(utterance);
}

export default function WeakWordsHeatmap({ onWordsSaved, t }) {
  const navigate = useNavigate();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [savingAll, setSavingAll] = useState(false);
  const [saveFeedback, setSaveFeedback] = useState("");

  useEffect(() => {
    let active = true;
    api
      .get("/api/evaluate/weak-words")
      .then((res) => (res.ok ? res.json() : null))
      .then((json) => {
        if (active && json) setData(json);
      })
      .catch(() => {})
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const handleSaveAll = async () => {
    setSavingAll(true);
    setSaveFeedback("");
    try {
      const res = await api.post("/api/evaluate/smart-review/save-all", {});
      if (!res.ok) throw new Error();
      const result = await res.json();
      setSaveFeedback(
        t("account.smartReview.savedFeedback", {
          added: result.addedCount || 0,
          skipped: result.skippedCount || 0,
        })
      );
      onWordsSaved?.();
    } catch {
      setSaveFeedback(t("account.smartReview.saveError"));
    } finally {
      setSavingAll(false);
    }
  };

  const weakWords = data?.weakWords || [];
  const maxErrors = Math.max(1, ...weakWords.map((w) => Number(w.errorCount) || 1));

  return (
    <div className="mt-6 editorial-card rounded-2xl p-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-5 border-b border-[var(--border-color)]">
        <div className="space-y-1">
          <div className="flex flex-wrap items-center gap-2">
            <div className="w-8 h-8 rounded-lg bg-[var(--accent-soft)] border border-[var(--accent-border)] text-[var(--accent-primary)] flex items-center justify-center">
              <Flame className="w-4 h-4" />
            </div>
            <h3 className="text-base font-bold text-[var(--text-primary)]">
              {t("account.smartReview.title")}
            </h3>
            <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-md bg-[var(--surface-bg-muted)] border border-[var(--border-color)] text-[10px] font-mono-ipa font-bold text-[var(--text-muted)]">
              <Database className="w-3 h-3 text-[var(--accent-primary)]" />
              PostgreSQL 16 JSONB
            </span>
          </div>
          <p className="text-xs text-[var(--text-secondary)]">
            {t("account.smartReview.subtitle", {
              count: data?.totalEvaluationsAnalyzed || 0,
            })}
          </p>
        </div>

        {weakWords.length > 0 && (
          <button
            type="button"
            disabled={savingAll}
            onClick={handleSaveAll}
            className="inline-flex items-center justify-center gap-2 px-4 py-2 rounded-xl bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white text-xs font-bold shadow-xs transition-colors disabled:opacity-60 cursor-pointer shrink-0"
          >
            <BookmarkPlus className="w-4 h-4" />
            <span>
              {savingAll
                ? t("account.smartReview.savingBtn")
                : t("account.smartReview.saveAllBtn")}
            </span>
          </button>
        )}
      </div>

      {saveFeedback && (
        <div className="mt-4 px-4 py-2.5 rounded-xl bg-[var(--status-success-bg)] text-[var(--status-success)] text-xs font-semibold flex items-center gap-2">
          <Check className="w-4 h-4 shrink-0" />
          <span>{saveFeedback}</span>
        </div>
      )}

      {loading ? (
        <div className="py-10 text-center text-xs text-[var(--text-muted)]">
          {t("account.smartReview.loading")}
        </div>
      ) : weakWords.length === 0 ? (
        <div className="mt-5 py-10 px-4 text-center rounded-xl bg-[var(--surface-bg-muted)] border border-[var(--border-color)]">
          <p className="text-sm font-semibold text-[var(--text-primary)]">
            {t("account.smartReview.emptyTitle")}
          </p>
          <p className="text-xs text-[var(--text-muted)] mt-1">
            {t("account.smartReview.emptyDesc")}
          </p>
        </div>
      ) : (
        <div className="mt-5 grid grid-cols-1 md:grid-cols-2 gap-3.5">
          {weakWords.map((item) => {
            const pct = Math.max(14, Math.round(((item.errorCount || 1) / maxErrors) * 100));
            return (
              <div
                key={item.word}
                className="rounded-xl border border-[var(--border-color)] bg-[var(--surface-bg-muted)]/60 p-4 flex flex-col justify-between gap-3"
              >
                <div>
                  <div className="flex items-center justify-between gap-2 mb-2">
                    <div className="flex items-center gap-2 min-w-0">
                      <span className="text-base font-extrabold text-[var(--text-primary)] truncate">
                        {item.word}
                      </span>
                      {item.ipa && (
                        <span className="font-mono-ipa text-xs text-[var(--text-muted)] truncate">
                          {item.ipa}
                        </span>
                      )}
                    </div>
                    <span className="font-mono-ipa text-[11px] font-bold px-2 py-0.5 rounded-md bg-[var(--accent-soft)] text-[var(--accent-primary)] border border-[var(--accent-border)] shrink-0">
                      {t("account.smartReview.missedCount", { count: item.errorCount })}
                    </span>
                  </div>

                  {/* Intensity Heat Bar */}
                  <div className="w-full h-2 rounded-full bg-[var(--surface-bg)] overflow-hidden border border-[var(--border-color)] mb-2">
                    <div
                      className="h-full rounded-full transition-all duration-300"
                      style={{
                        width: `${pct}%`,
                        background: "linear-gradient(90deg, #FF85B3 0%, #D61F69 100%)",
                      }}
                    />
                  </div>

                  {(item.translation || item.sampleSentence) && (
                    <p className="text-xs text-[var(--text-secondary)] line-clamp-1">
                      {item.translation ? `${item.translation} · ` : ""}
                      {item.sampleSentence ? `"${item.sampleSentence}"` : ""}
                    </p>
                  )}
                </div>

                <div className="flex items-center justify-between gap-2 pt-2 border-t border-[var(--border-color)]">
                  <button
                    type="button"
                    onClick={() => speakWord(item.word)}
                    className="inline-flex items-center gap-1.5 text-xs font-semibold text-[var(--text-secondary)] hover:text-[var(--accent-primary)] cursor-pointer"
                  >
                    <Volume2 className="w-3.5 h-3.5" />
                    <span>{t("account.smartReview.listenWord")}</span>
                  </button>

                  {item.lessonId && (
                    <button
                      type="button"
                      onClick={() => navigate(`/lesson/${item.lessonId}`)}
                      className="inline-flex items-center gap-1 text-xs font-bold text-[var(--accent-primary)] hover:underline cursor-pointer"
                    >
                      <Play className="w-3 h-3 fill-current" />
                      <span>{t("account.smartReview.practiceLesson")}</span>
                    </button>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}

