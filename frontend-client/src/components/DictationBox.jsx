import { useState, useRef, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { Volume2, Check, Eye, RotateCcw, Lightbulb, CheckCircle2 } from "lucide-react";

function normalize(s) {
  return s.toLowerCase().replace(/[^\w\s]/g, "").replace(/\s+/g, " ").trim();
}

function checkAnswer(expected, userInput) {
  const expWords = normalize(expected).split(" ");
  const userWords = normalize(userInput).split(" ");
  const remaining = [...userWords];

  const wordAnalysis = expWords.map((word) => {
    const idx = remaining.indexOf(word);
    if (idx !== -1) {
      remaining.splice(idx, 1);
      return { word, status: "correct" };
    }
    return { word, status: "wrong" };
  });

  const correct = wordAnalysis.filter((w) => w.status === "correct").length;
  const score = Math.round((correct / expWords.length) * 100);
  return { wordAnalysis, score, extraWords: remaining };
}

export default function DictationBox({ sentence, playerRef, showTranslation }) {
  const [input, setInput] = useState("");
  const [result, setResult] = useState(null);
  const [showAnswerText, setShowAnswerText] = useState(false);
  const inputRef = useRef(null);
  const { t } = useTranslation();

  useEffect(() => {
    setInput("");
    setResult(null);
    setShowAnswerText(false);
  }, [sentence?.id]);

  const playSentence = (e) => {
    e?.stopPropagation();
    if (!playerRef?.current || !sentence) return;
    playerRef.current.seekTo(sentence.startTime, true);
    playerRef.current.playVideo();
    const ms = (sentence.endTime - sentence.startTime + 0.4) * 1000;
    setTimeout(() => playerRef.current?.pauseVideo?.(), ms);
    setTimeout(() => inputRef.current?.focus(), 300);
  };

  const handleCheck = (e) => {
    e?.stopPropagation();
    if (!input.trim()) return;
    setResult(checkAnswer(sentence.content, input));
    setShowAnswerText(false);
  };

  const handleShowAnswer = (e) => {
    e?.stopPropagation();
    setShowAnswerText(true);
    setResult(null);
  };

  const handleReset = (e) => {
    e?.stopPropagation();
    setInput("");
    setResult(null);
    setShowAnswerText(false);
    setTimeout(() => inputRef.current?.focus(), 50);
  };

  const handleKeyDown = (e) => {
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault();
      handleCheck();
    }
  };

  const orderLabel =
    sentence.orderIndex != null ? t("dictation.sentence", { index: sentence.orderIndex + 1 }) : "";

  return (
    <div onClick={(e) => e.stopPropagation()} className="space-y-2.5">
      <p className="text-xs font-bold uppercase tracking-wider text-[var(--text-muted)] select-none">
        {orderLabel}
        <span className="tracking-widest opacity-50">
          {showAnswerText || result ? "" : "••••••••••••"}
        </span>
      </p>

      {showAnswerText && (
        <div className="flex items-start gap-2 text-sm text-[var(--status-warning)] bg-[var(--status-warning-bg)] border border-[var(--status-warning)]/25 rounded-lg px-3 py-2 font-medium">
          <Lightbulb className="w-4 h-4 shrink-0 mt-0.5" />
          <span>{sentence.content}</span>
        </div>
      )}

      {result && (
        <div className="space-y-2">
          <div className="flex items-center gap-2">
            <span
              className={`font-mono-ipa text-xs font-bold px-2 py-0.5 rounded-md ${
                result.score >= 85
                  ? "bg-[var(--status-success-bg)] text-[var(--status-success)]"
                  : result.score >= 60
                    ? "bg-[var(--status-warning-bg)] text-[var(--status-warning)]"
                    : "bg-[var(--status-danger-bg)] text-[var(--status-danger)]"
              }`}
            >
              {result.score} {t("dictation.points")}
            </span>
            {result.score === 100 && (
              <span className="inline-flex items-center gap-1 text-xs font-semibold text-[var(--status-success)]">
                <CheckCircle2 className="w-3.5 h-3.5" />
                {t("dictation.perfect")}
              </span>
            )}
          </div>

          <div className="flex flex-wrap gap-1">
            {result.wordAnalysis.map((item, i) => (
              <span
                key={i}
                className={`text-xs px-1.5 py-0.5 rounded font-semibold ${
                  item.status === "correct"
                    ? "bg-[var(--status-success-bg)] text-[var(--status-success)]"
                    : "bg-[var(--status-danger-bg)] text-[var(--status-danger)] line-through"
                }`}
              >
                {item.word}
              </span>
            ))}
          </div>

          {result.extraWords.length > 0 && (
            <p className="text-xs text-[var(--status-warning)] font-medium">
              {t("dictation.extra")}
              {result.extraWords.join(", ")}
            </p>
          )}
        </div>
      )}

      <input
        ref={inputRef}
        type="text"
        value={input}
        onChange={(e) => setInput(e.target.value)}
        onKeyDown={handleKeyDown}
        onClick={(e) => e.stopPropagation()}
        placeholder={t("dictation.placeholder")}
        className="w-full bg-[var(--surface-bg-muted)] text-[var(--text-primary)] placeholder:text-[var(--text-muted)] text-sm rounded-lg px-3 py-2 border border-[var(--border-strong)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
      />

      {/* Action Row: Single Solid Primary CTA + Ghost Secondary Actions */}
      <div className="flex items-center gap-2 flex-wrap">
        <button
          type="button"
          onClick={handleCheck}
          disabled={!input.trim()}
          className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white text-xs font-bold rounded-lg disabled:opacity-40 disabled:cursor-not-allowed"
        >
          <Check className="w-3.5 h-3.5" />
          <span>{t("dictation.check")}</span>
        </button>

        <button
          type="button"
          onClick={playSentence}
          className="inline-flex items-center gap-1.5 px-2.5 py-1.5 bg-[var(--surface-bg-muted)] hover:bg-[var(--surface-hover)] border border-[var(--border-color)] text-[var(--text-primary)] text-xs font-semibold rounded-lg"
        >
          <Volume2 className="w-3.5 h-3.5" />
          <span>{t("dictation.listen")}</span>
        </button>

        <button
          type="button"
          onClick={handleShowAnswer}
          className="inline-flex items-center gap-1.5 px-2.5 py-1.5 text-[var(--text-secondary)] hover:text-[var(--text-primary)] hover:bg-[var(--surface-bg-muted)] text-xs font-semibold rounded-lg"
        >
          <Eye className="w-3.5 h-3.5" />
          <span>{t("dictation.answer")}</span>
        </button>

        <button
          type="button"
          onClick={handleReset}
          className="inline-flex items-center gap-1.5 px-2.5 py-1.5 text-[var(--text-secondary)] hover:text-[var(--status-danger)] hover:bg-[var(--status-danger-bg)] text-xs font-semibold rounded-lg"
        >
          <RotateCcw className="w-3.5 h-3.5" />
          <span>{t("dictation.reset")}</span>
        </button>
      </div>

      {showTranslation && sentence.translation && (
        <p className="text-xs text-[var(--text-muted)] italic">{sentence.translation}</p>
      )}
    </div>
  );
}
