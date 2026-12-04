import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../auth/apiClient";
import { getUser } from "../auth/authUtils";
import { useTranslation } from "react-i18next";
import {
  ArrowLeft,
  Play,
  ChevronDown,
  ChevronUp,
  CheckCircle2,
  Mic,
  AlertCircle,
} from "lucide-react";

function ScoreCircle({ score }) {
  const cls =
    score >= 85
      ? "bg-[var(--status-success-bg)] text-[var(--status-success)]"
      : score >= 60
        ? "bg-[var(--status-warning-bg)] text-[var(--status-warning)]"
        : "bg-[var(--status-danger-bg)] text-[var(--status-danger)]";
  return (
    <div
      className={`font-mono-ipa w-10 h-10 rounded-xl flex items-center justify-center text-sm font-bold ${cls}`}
    >
      {Math.round(score)}
    </div>
  );
}

function parseMistakes(raw) {
  if (!raw) return { missing_words: [], wrong_words: [] };

  try {
    const parsed = typeof raw === "string" ? JSON.parse(raw) : raw;
    const wordAnalysis = parsed.word_analysis || [];
    const extraWords = parsed.extra_words || [];
    return {
      missing_words: wordAnalysis.filter((w) => w.status === "wrong").map((w) => w.word),
      wrong_words: extraWords,
    };
  } catch {
    const wrongWords = [];
    const extraWords = [];
    const wordRegex = /\{word=([^,}]+(?:,(?!\s*status))*)\s*,\s*status=wrong\}/g;
    let m;
    while ((m = wordRegex.exec(raw)) !== null) {
      wrongWords.push(m[1].trim());
    }
    const extraMatch = raw.match(/extra_words=\[([^\]]*)\]/);
    if (extraMatch?.[1]) {
      extraMatch[1]
        .split(",")
        .map((w) => w.trim())
        .filter(Boolean)
        .forEach((w) => extraWords.push(w));
    }
    return { missing_words: wrongWords, wrong_words: extraWords };
  }
}

function formatDate(str) {
  if (!str) return "";
  return new Date(str).toLocaleString("vi-VN", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

export default function History() {
  const navigate = useNavigate();
  const user = getUser();
  const { t } = useTranslation();

  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [openId, setOpenId] = useState(null);

  useEffect(() => {
    const currentUser = getUser();
    if (!currentUser) {
      navigate("/login");
      return;
    }
    api
      .get("/api/evaluate/history")
      .then((res) => {
        if (!res.ok) throw new Error(t("account.errorLoadHistory"));
        return res.json();
      })
      .then(setHistory)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [navigate, t]);

  const avgScore = history.length
    ? Math.round(history.reduce((s, h) => s + h.score, 0) / history.length)
    : 0;
  const bestScore = history.length
    ? Math.round(Math.max(...history.map((h) => h.score)))
    : 0;

  const statCls = (score) =>
    score >= 85
      ? "text-[var(--status-success)]"
      : score >= 60
        ? "text-[var(--status-warning)]"
        : "text-[var(--text-primary)]";

  return (
    <div className="min-h-screen bg-[var(--page-bg)] text-[var(--text-primary)] py-8 px-4 sm:px-6">
      <div className="max-w-4xl mx-auto">
        {/* Top Bar */}
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => navigate("/")}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[var(--surface-bg)] border border-[var(--border-color)] text-sm font-semibold text-[var(--text-secondary)] hover:text-[var(--text-primary)]"
            >
              <ArrowLeft className="w-4 h-4" />
              <span>{t("historyPage.backHome")}</span>
            </button>
            <h1 className="text-xl sm:text-2xl font-extrabold tracking-tight">
              {t("historyPage.title")}
            </h1>
          </div>

          <div className="flex items-center gap-2 text-xs font-semibold">
            <span className="text-[var(--text-secondary)]">{user?.username}</span>
            <span className="px-2.5 py-0.5 rounded-md bg-[var(--accent-soft)] text-[var(--accent-primary)] font-bold">
              {user?.role || "USER"}
            </span>
          </div>
        </div>

        {/* Summary Metrics */}
        {!loading && history.length > 0 && (
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 mb-8">
            <div className="editorial-card rounded-2xl p-5">
              <p className="text-xs font-bold uppercase tracking-wider text-[var(--text-muted)] mb-1">
                {t("historyPage.totalSessions")}
              </p>
              <p className="font-mono-ipa text-2xl font-extrabold text-[var(--text-primary)]">
                {history.length}
              </p>
            </div>
            <div className="editorial-card rounded-2xl p-5">
              <p className="text-xs font-bold uppercase tracking-wider text-[var(--text-muted)] mb-1">
                {t("account.stats.avgScore")}
              </p>
              <p className={`font-mono-ipa text-2xl font-extrabold ${statCls(avgScore)}`}>
                {avgScore}/100
              </p>
            </div>
            <div className="editorial-card rounded-2xl p-5">
              <p className="text-xs font-bold uppercase tracking-wider text-[var(--text-muted)] mb-1">
                {t("account.stats.bestScore")}
              </p>
              <p className={`font-mono-ipa text-2xl font-extrabold ${statCls(bestScore)}`}>
                {bestScore}/100
              </p>
            </div>
          </div>
        )}

        {/* Loading / Error / Empty */}
        {loading && (
          <div className="space-y-3">
            {[1, 2, 3].map((i) => (
              <div key={i} className="h-24 rounded-2xl skeleton-shimmer" />
            ))}
          </div>
        )}

        {error && (
          <div className="editorial-card rounded-2xl p-8 text-center flex flex-col items-center gap-2 text-[var(--status-danger)]">
            <AlertCircle className="w-6 h-6" />
            <p className="text-sm font-semibold">{error}</p>
          </div>
        )}

        {!loading && !error && history.length === 0 && (
          <div className="editorial-card rounded-2xl p-12 text-center space-y-3">
            <div className="w-12 h-12 rounded-xl bg-[var(--surface-bg-muted)] text-[var(--text-muted)] flex items-center justify-center mx-auto">
              <Mic className="w-6 h-6" />
            </div>
            <h2 className="text-base font-bold text-[var(--text-primary)]">
              {t("historyPage.emptyTitle")}
            </h2>
            <p className="text-sm text-[var(--text-secondary)] max-w-md mx-auto">
              {t("historyPage.emptyDesc")}
            </p>
            <button
              type="button"
              onClick={() => navigate("/")}
              className="mt-2 inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white text-sm font-bold"
            >
              {t("account.startPractice")}
            </button>
          </div>
        )}

        {/* History Items */}
        <div className="space-y-3">
          {history.map((item) => {
            const mistakes = parseMistakes(item.mistakes);
            const missing = mistakes.missing_words || [];
            const wrong = mistakes.wrong_words || [];
            const isOpen = openId === item.id;
            const lessonId = item.sentence?.lesson?.id;
            const lessonTitle = item.sentence?.lesson?.title || t("account.lessonLabel");

            const show2m = missing.slice(0, 2);
            const show2w = wrong.slice(0, 2);
            const extra = missing.length + wrong.length - show2m.length - show2w.length;

            return (
              <div key={item.id} className="editorial-card rounded-2xl overflow-hidden">
                <div className="flex flex-col sm:flex-row sm:items-stretch">
                  <div className="flex items-center justify-center px-4 py-4 border-b sm:border-b-0 sm:border-r border-[var(--border-color)]">
                    <ScoreCircle score={item.score} />
                  </div>

                  <div
                    className="flex-1 min-w-0 px-5 py-4 cursor-pointer hover:bg-[var(--surface-bg-muted)]/60 transition-colors"
                    onClick={() => setOpenId(isOpen ? null : item.id)}
                  >
                    <div className="flex items-center gap-2 mb-1.5 flex-wrap">
                      <span className="text-xs px-2.5 py-0.5 bg-[var(--accent-soft)] text-[var(--accent-primary)] rounded-md font-bold">
                        {lessonTitle}
                      </span>
                      <span className="font-mono-ipa text-xs text-[var(--text-muted)]">
                        {formatDate(item.createdAt)}
                      </span>
                    </div>

                    <p className="text-sm font-bold text-[var(--text-primary)] truncate mb-1">
                      {item.expectedTextSnapshot}
                    </p>
                    <p className="text-xs text-[var(--text-secondary)] italic truncate mb-2.5">
                      "{item.transcript}"
                    </p>

                    <div className="flex flex-wrap items-center gap-1.5">
                      {!missing.length && !wrong.length ? (
                        <span className="inline-flex items-center gap-1 text-xs font-semibold text-[var(--status-success)]">
                          <CheckCircle2 className="w-3.5 h-3.5" />
                          {t("account.noErrors")}
                        </span>
                      ) : (
                        <>
                          {show2m.map((w, idx) => (
                            <span
                              key={`m-${idx}`}
                              className="text-xs px-2 py-0.5 bg-[var(--status-danger-bg)] text-[var(--status-danger)] rounded-md font-semibold"
                            >
                              {w} — {t("account.missing")}
                            </span>
                          ))}
                          {show2w.map((w, idx) => (
                            <span
                              key={`w-${idx}`}
                              className="text-xs px-2 py-0.5 bg-[var(--status-warning-bg)] text-[var(--status-warning)] rounded-md font-semibold"
                            >
                              {w} — {t("account.wrong")}
                            </span>
                          ))}
                          {extra > 0 && (
                            <span className="text-xs text-[var(--text-muted)] font-medium">
                              +{extra} {t("account.moreWords")}
                            </span>
                          )}
                        </>
                      )}
                    </div>
                  </div>

                  <div className="flex sm:flex-col border-t sm:border-t-0 sm:border-l border-[var(--border-color)] sm:w-32 shrink-0">
                    <button
                      type="button"
                      onClick={() => lessonId && navigate(`/lesson/${lessonId}`)}
                      className="flex-1 inline-flex items-center justify-center gap-1.5 px-3 py-2.5 border-r sm:border-r-0 sm:border-b border-[var(--border-color)] text-xs font-semibold text-[var(--accent-primary)] hover:bg-[var(--accent-soft)]"
                    >
                      <Play className="w-3.5 h-3.5 fill-current" />
                      <span>{t("account.retry")}</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => setOpenId(isOpen ? null : item.id)}
                      className="flex-1 inline-flex items-center justify-center gap-1 px-3 py-2.5 text-xs font-semibold text-[var(--text-secondary)] hover:bg-[var(--surface-bg-muted)]"
                    >
                      <span>{t("account.details")}</span>
                      {isOpen ? (
                        <ChevronUp className="w-3.5 h-3.5" />
                      ) : (
                        <ChevronDown className="w-3.5 h-3.5" />
                      )}
                    </button>
                  </div>
                </div>

                {isOpen && (
                  <div className="border-t border-[var(--border-color)] bg-[var(--surface-bg-muted)] px-5 py-4 grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="space-y-2.5">
                      <div>
                        <p className="text-[11px] font-bold uppercase tracking-wider text-[var(--text-muted)]">
                          {t("account.original")}
                        </p>
                        <p className="text-sm font-medium text-[var(--text-primary)] mt-0.5">
                          {item.expectedTextSnapshot}
                        </p>
                      </div>
                      <div>
                        <p className="text-[11px] font-bold uppercase tracking-wider text-[var(--text-muted)]">
                          {t("account.youSaid")}
                        </p>
                        <p className="text-sm text-[var(--text-secondary)] italic mt-0.5">
                          "{item.transcript}"
                        </p>
                      </div>
                      {item.audioUrl && (
                        <div>
                          <p className="text-[11px] font-bold uppercase tracking-wider text-[var(--text-muted)] mb-1">
                            {t("account.playbackAudio")}
                          </p>
                          <audio controls preload="none" src={item.audioUrl} className="w-full h-9" />
                        </div>
                      )}
                    </div>

                    <div className="md:border-l md:border-[var(--border-color)] md:pl-4">
                      <p className="text-[11px] font-bold uppercase tracking-wider text-[var(--text-muted)] mb-2">
                        {t("account.feedback")}
                      </p>
                      {!missing.length && !wrong.length ? (
                        <span className="inline-flex items-center gap-1.5 text-sm font-semibold text-[var(--status-success)]">
                          <CheckCircle2 className="w-4 h-4" />
                          {t("account.perfectPron")}
                        </span>
                      ) : (
                        <div className="flex flex-wrap gap-1.5">
                          {missing.map((w, idx) => (
                            <span
                              key={`dm-${idx}`}
                              className="text-xs px-2.5 py-1 bg-[var(--status-danger-bg)] text-[var(--status-danger)] rounded-md font-semibold"
                            >
                              {w} — {t("account.missing")}
                            </span>
                          ))}
                          {wrong.map((w, idx) => (
                            <span
                              key={`dw-${idx}`}
                              className="text-xs px-2.5 py-1 bg-[var(--status-warning-bg)] text-[var(--status-warning)] rounded-md font-semibold"
                            >
                              {w} — {t("account.wrong")}
                            </span>
                          ))}
                        </div>
                      )}
                    </div>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
