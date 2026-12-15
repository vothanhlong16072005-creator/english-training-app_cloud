import { useState, useRef, useEffect } from "react";
import { getToken } from "../auth/authUtils";
import { BASE_URL } from "../auth/apiClient";
import { useTranslation } from "react-i18next";
import { Mic, Square, Loader2, CheckCircle2, AlertTriangle, Zap, Server } from "lucide-react";

export default function Recorder({ sentenceId, onResult }) {
  const [recording, setRecording] = useState(false);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [elapsedSec, setElapsedSec] = useState(0);
  const [errorMsg, setErrorMsg] = useState("");
  const [engineMode, setEngineMode] = useState("auto"); // auto | groq_turbo
  const { t } = useTranslation();

  const mediaRecorderRef = useRef(null);
  const chunksRef = useRef([]);
  const streamRef = useRef(null);
  const timerRef = useRef(null);

  useEffect(() => {
    setResult(null);
    setErrorMsg("");
  }, [sentenceId]);

  useEffect(() => {
    return () => {
      if (timerRef.current) clearInterval(timerRef.current);
      if (streamRef.current) {
        streamRef.current.getTracks().forEach((track) => track.stop());
      }
    };
  }, []);

  const getSupportedMimeType = () => {
    const candidates = [
      "audio/webm;codecs=opus",
      "audio/webm",
      "audio/mp4",
      "audio/ogg;codecs=opus",
    ];
    for (const mime of candidates) {
      if (typeof MediaRecorder !== "undefined" && MediaRecorder.isTypeSupported?.(mime)) {
        return mime;
      }
    }
    return "";
  };

  const startRecording = async () => {
    if (loading) return;
    try {
      setResult(null);
      setErrorMsg("");
      setElapsedSec(0);

      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      streamRef.current = stream;

      const mimeType = getSupportedMimeType();
      const recorder = mimeType ? new MediaRecorder(stream, { mimeType }) : new MediaRecorder(stream);
      chunksRef.current = [];

      recorder.ondataavailable = (e) => {
        if (e.data.size > 0) chunksRef.current.push(e.data);
      };

      recorder.onstop = async () => {
        if (timerRef.current) clearInterval(timerRef.current);
        stream.getTracks().forEach((track) => track.stop());

        const blobType = recorder.mimeType || mimeType || "audio/webm";
        const blob = new Blob(chunksRef.current, { type: blobType });
        if (!blob || blob.size < 100) {
          setLoading(false);
          setErrorMsg(t("recorder.emptyAudio"));
          return;
        }
        await uploadAudio(blob, blobType);
      };

      mediaRecorderRef.current = recorder;
      recorder.start();
      setRecording(true);
      timerRef.current = setInterval(() => {
        setElapsedSec((prev) => prev + 1);
      }, 1000);
    } catch {
      setErrorMsg(t("recorder.micError"));
    }
  };

  const stopRecording = () => {
    if (mediaRecorderRef.current && recording) {
      mediaRecorderRef.current.stop();
      setRecording(false);
      setLoading(true);
    }
  };

  const sendEvaluationRequest = async (blob, blobType, modeToUse, token) => {
    const ext = blobType.includes("mp4") ? "mp4" : blobType.includes("ogg") ? "ogg" : "webm";
    const formData = new FormData();
    formData.append("audio", blob, `recording.${ext}`);
    formData.append("sentenceId", sentenceId);
    formData.append("mode", modeToUse);

    return fetch(`${BASE_URL}/api/evaluate`, {
      method: "POST",
      headers: {
        Authorization: `Bearer ${token}`,
      },
      body: formData,
    });
  };

  const uploadAudio = async (blob, blobType) => {
    try {
      const token = getToken();
      if (!token) {
        throw new Error("Bạn chưa đăng nhập. Vui lòng đăng nhập tài khoản trước khi nộp bài.");
      }

      let res;
      try {
        res = await sendEvaluationRequest(blob, blobType, engineMode, token);
      } catch (networkErr) {
        if (engineMode === "auto") {
          await new Promise((r) => setTimeout(r, 1500));
          res = await sendEvaluationRequest(blob, blobType, "groq_turbo", token);
        } else {
          throw networkErr;
        }
      }

      if (!res.ok && engineMode === "auto" && (res.status === 502 || res.status === 503 || res.status === 504)) {
        await new Promise((r) => setTimeout(r, 1500));
        res = await sendEvaluationRequest(blob, blobType, "groq_turbo", token);
      }

      if (!res.ok) {
        let serverMsg = "";
        try {
          const errData = await res.json();
          serverMsg = errData.error || errData.message || "";
        } catch {
          /* ignore non-json */
        }

        if (res.status === 401) {
          throw new Error("Phiên đăng nhập đã hết hạn. Vui lòng đăng xuất và đăng nhập lại.");
        }
        if (res.status === 403) {
          throw new Error(
            serverMsg || "Truy cập bị từ chối (403). Vui lòng đăng xuất và đăng nhập lại."
          );
        }
        if (res.status === 500 || res.status === 502) {
          throw new Error(serverMsg || t("recorder.serverError"));
        }
        throw new Error(serverMsg || t("recorder.serverError"));
      }

      const data = await res.json();
      setResult(data);
      onResult?.(data);
    } catch (err) {
      setErrorMsg(t("recorder.uploadError") + err.message);
    } finally {
      setLoading(false);
    }
  };

  const formatTimer = (sec) => {
    const m = Math.floor(sec / 60);
    const s = sec % 60;
    return `${m}:${s < 10 ? "0" : ""}${s}`;
  };

  return (
    <div className="w-full flex flex-col items-center">
      {/* Hybrid Cloud AI Engine Selector */}
      <div className="mb-3 inline-flex items-center gap-1 p-1 rounded-xl bg-[var(--surface-bg-muted)] border border-[var(--border-color)]">
        <button
          type="button"
          disabled={recording || loading}
          onClick={() => setEngineMode("auto")}
          className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-[11px] font-bold transition-colors cursor-pointer ${
            engineMode === "auto"
              ? "bg-[var(--surface-bg)] text-[var(--text-primary)] shadow-xs"
              : "text-[var(--text-muted)] hover:text-[var(--text-primary)]"
          }`}
        >
          <Server className="w-3 h-3 text-[var(--accent-primary)]" />
          <span>{t("recorder.modeAuto")}</span>
        </button>
        <button
          type="button"
          disabled={recording || loading}
          onClick={() => setEngineMode("groq_turbo")}
          className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg text-[11px] font-bold transition-colors cursor-pointer ${
            engineMode === "groq_turbo"
              ? "bg-[var(--surface-bg)] text-[var(--text-primary)] shadow-xs"
              : "text-[var(--text-muted)] hover:text-[var(--text-primary)]"
          }`}
        >
          <Zap className="w-3 h-3 text-amber-500" />
          <span>{t("recorder.modeGroq")}</span>
        </button>
      </div>

      {/* Studio Record Action */}
      <button
        type="button"
        disabled={loading}
        onClick={recording ? stopRecording : startRecording}
        className={`inline-flex items-center justify-center gap-2.5 px-6 py-3 rounded-xl font-bold text-sm transition-all active:scale-[0.98] disabled:opacity-60 disabled:cursor-not-allowed ${
          recording
            ? "bg-[var(--status-danger)] text-white shadow-sm"
            : "bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white shadow-sm"
        }`}
      >
        {recording ? (
          <>
            <Square className="w-4 h-4 fill-current" />
            <span>{t("recorder.recording")}</span>
            <span className="font-mono-ipa text-xs px-2 py-0.5 rounded bg-black/20">
              {formatTimer(elapsedSec)}
            </span>
          </>
        ) : (
          <>
            <Mic className="w-4 h-4" />
            <span>{t("recorder.start")}</span>
          </>
        )}
      </button>

      {/* Inline Loading */}
      {loading && (
        <div className="mt-4 inline-flex items-center gap-2 text-sm font-medium text-[var(--accent-primary)]">
          <Loader2 className="w-4 h-4 animate-spin" />
          <span>{t("recorder.aiLoading")}</span>
        </div>
      )}

      {/* Inline Error Banner (no jarring browser alert) */}
      {errorMsg && (
        <div className="mt-4 w-full max-w-xl rounded-xl p-3.5 bg-[var(--status-danger-bg)] border border-[var(--status-danger)]/25 text-[var(--status-danger)] text-xs sm:text-sm font-medium flex items-start gap-2.5">
          <AlertTriangle className="w-4 h-4 shrink-0 mt-0.5" />
          <span>{errorMsg}</span>
        </div>
      )}

      {/* Evaluation Result Card */}
      {result && (
        <div className="mt-5 w-full rounded-xl bg-[var(--surface-bg-muted)] border border-[var(--border-color)] p-5 space-y-4">
          {/* Score Header + Cloud Provider Telemetry Badge */}
          <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-[var(--border-color)]">
            <div className="flex items-center gap-2">
              {result.score >= 80 ? (
                <CheckCircle2 className="w-5 h-5 text-[var(--status-success)]" />
              ) : (
                <AlertTriangle className="w-5 h-5 text-[var(--status-warning)]" />
              )}
              <span className="text-xs sm:text-sm font-bold text-[var(--text-primary)]">
                {result.score >= 80 ? t("recorder.excellent") : t("recorder.needPractice")}
              </span>
            </div>

            <div className="flex items-center gap-2.5">
              {result.providerUsed && (
                <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-md bg-[var(--surface-bg)] border border-[var(--border-color)] text-[11px] font-mono-ipa font-semibold text-[var(--text-secondary)]">
                  {result.providerUsed === "groq-cloud-whisper" ? (
                    <Zap className="w-3 h-3 text-amber-500" />
                  ) : (
                    <Server className="w-3 h-3 text-[var(--accent-primary)]" />
                  )}
                  <span>
                    {result.failoverTriggered
                      ? t("recorder.providerFailover")
                      : result.providerUsed === "groq-cloud-whisper"
                        ? "Groq Cloud"
                        : "Render Whisper"}
                    {result.latencyMs ? ` · ${(result.latencyMs / 1000).toFixed(1)}s` : ""}
                  </span>
                </span>
              )}

              <div
                className={`font-mono-ipa text-2xl font-extrabold ${
                  result.score >= 80
                    ? "text-[var(--status-success)]"
                    : result.score >= 60
                      ? "text-[var(--status-warning)]"
                      : "text-[var(--status-danger)]"
                }`}
              >
                {result.score}/100
              </div>
            </div>
          </div>

          {/* Word-by-word Analysis */}
          <div>
            <p className="text-xs font-semibold uppercase tracking-wider text-[var(--text-muted)] mb-2">
              {t("recorder.detailLabel")}
            </p>
            <div className="flex flex-wrap gap-1.5">
              {result.mistakes?.word_analysis?.map((item, index) => (
                <span
                  key={index}
                  className={`px-2.5 py-1 rounded-lg text-sm font-bold ${
                    item.status === "correct"
                      ? "bg-[var(--status-success-bg)] text-[var(--status-success)]"
                      : "bg-[var(--status-danger-bg)] text-[var(--status-danger)] underline decoration-2 underline-offset-4"
                  }`}
                >
                  {item.word}
                </span>
              ))}
            </div>
          </div>

          {/* Recognized Transcript */}
          <div className="rounded-lg bg-[var(--surface-bg)] border border-[var(--border-color)] px-3.5 py-2.5">
            <p className="text-[11px] font-bold uppercase tracking-wider text-[var(--text-muted)] mb-1">
              {t("recorder.userSaid")}
            </p>
            <p className="text-sm text-[var(--text-primary)] italic">
              "{result.transcript || t("recorder.noAudio")}"
            </p>
          </div>

          {/* Audio Playback if returned by Cloudinary Voice Journal */}
          {result.audioUrl && (
            <div className="pt-1 space-y-1.5">
              <p className="text-[11px] font-bold uppercase tracking-wider text-[var(--text-muted)]">
                {t("recorder.playbackAudio")}
              </p>
              <audio controls src={result.audioUrl} className="w-full h-9" />
            </div>
          )}
        </div>
      )}
    </div>
  );
}
