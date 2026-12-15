import React, { useEffect, useState, useRef, useCallback } from "react";
import { useParams, useNavigate } from "react-router-dom";
import Recorder from "./Recorder";
import { api } from "../auth/apiClient";
import ClickableSentence from "../components/ClickableSentence";
import WordDictionaryPopup from "../components/WordDictionaryPopup";
import DictationBox from "../components/DictationBox";
import { useTranslation } from "react-i18next";
import {
  ArrowLeft,
  Clock,
  Cloud,
  ExternalLink,
  Headphones,
  SlidersHorizontal,
  ChevronUp,
  ChevronDown,
  Play,
  Volume2,
  MousePointerClick,
} from "lucide-react";

export default function LessonDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { t } = useTranslation();
  const [sentences, setSentences] = useState([]);
  const [videoId, setVideoId] = useState("");
  const [mediaType, setMediaType] = useState("YOUTUBE");
  const [mediaUrl, setMediaUrl] = useState("");
  const [thumbnailUrl, setThumbnailUrl] = useState("");
  const [lessonTitle, setLessonTitle] = useState("");
  const [currentTime, setCurrentTime] = useState(0);
  const [activeSentenceId, setActiveSentenceId] = useState(null);
  const [duration, setDuration] = useState(0);
  const [youtubePlayer, setYoutubePlayer] = useState(null);
  const [activeTab, setActiveTab] = useState("shadowing");
  const [autoStop, setAutoStop] = useState(false);
  const [autoLoopSentence, setAutoLoopSentence] = useState(false);
  const [showTranslation, setShowTranslation] = useState(true);
  const [isLooping] = useState(false);
  const [showSettings, setShowSettings] = useState(true);
  const playerRef = useRef(null);
  const htmlMediaRef = useRef(null);
  const intervalRef = useRef(null);
  const transcriptListRef = useRef(null);
  const activeSentenceRef = useRef(null);
  const lastStoppedId = useRef(null);

  const isCloudMedia =
    (mediaType === "CLOUDINARY_VIDEO" || mediaType === "CLOUDINARY_AUDIO") && Boolean(mediaUrl);

  const markLessonCompleted = useCallback(() => {
    try {
      const key = "in_progress_lessons";
      const list = JSON.parse(localStorage.getItem(key) || "[]");
      const updated = list.map((item) =>
        String(item.id) === String(id) ? { ...item, completed: true } : item
      );
      localStorage.setItem(key, JSON.stringify(updated));
    } catch {
      // ignore localStorage error
    }
  }, [id]);

  const seekAndPlay = useCallback(
    (timeSec) => {
      if (isCloudMedia) {
        const mediaEl = htmlMediaRef.current;
        if (mediaEl) {
          mediaEl.currentTime = timeSec;
          mediaEl.play().catch(() => {});
        }
        return;
      }
      if (playerRef.current?.seekTo) {
        playerRef.current.seekTo(timeSec, true);
        playerRef.current.playVideo();
      }
    },
    [isCloudMedia]
  );

  const pauseActivePlayer = useCallback(() => {
    if (isCloudMedia) {
      htmlMediaRef.current?.pause();
    } else if (playerRef.current?.pauseVideo) {
      playerRef.current.pauseVideo();
    }
  }, [isCloudMedia]);

  // Dictionary popup state
  const [activeWord, setActiveWord] = useState("");
  const [popupPosition, setPopupPosition] = useState(null);

  const handleWordClick = useCallback((word, event) => {
    setActiveWord(word);
    setPopupPosition({ top: event.clientY, left: event.clientX });
  }, []);

  // Load YouTube IFrame API
  useEffect(() => {
    if (!window.YT) {
      const tag = document.createElement("script");
      tag.src = "https://www.youtube.com/iframe_api";
      document.body.appendChild(tag);
    }
  }, []);

  // Fetch lesson & sentences
  useEffect(() => {
    api.get(`/api/lessons/${id}`)
      .then((res) => { if (!res.ok) throw new Error(); return res.json(); })
      .then((data) => {
        setLessonTitle(data.title);
        setMediaType(data.mediaType || "YOUTUBE");
        setMediaUrl(data.mediaUrl || "");
        setThumbnailUrl(data.thumbnailUrl || "");
        setYoutubePlayer(data.youtubeUrl);
        const vid = data.youtubeUrl?.split("v=")[1]?.split("&")[0] || data.videoId;
        setVideoId(vid);

        // Save in-progress lesson state
        try {
          const key = "in_progress_lessons";
          const list = JSON.parse(localStorage.getItem(key) || "[]");
          const existing = list.find((item) => String(item.id) === String(id));
          const updated = [
            {
              id: Number(id),
              title: data.title,
              videoId: vid,
              lastStudiedAt: new Date().toISOString(),
              completed: existing?.completed || false,
            },
            ...list.filter((item) => String(item.id) !== String(id)),
          ].slice(0, 15);
          localStorage.setItem(key, JSON.stringify(updated));
        } catch {
          // ignore localStorage error
        }
      })
      .catch(console.error);

    api.get(`/api/sentences/lesson/${id}`)
      .then((res) => { if (!res.ok) throw new Error(); return res.json(); })
      .then((data) => setSentences(data.sort((a, b) => a.startTime - b.startTime)))
      .catch(console.error);
  }, [id]);

  // Initialize YouTube Player only for YouTube lessons
  useEffect(() => {
    if (!videoId || isCloudMedia) return;
    const initPlayer = () => {
      playerRef.current = new window.YT.Player("yt-player", {
        videoId,
        playerVars: { rel: 0, modestbranding: 1, controls: 1 },
        events: {
          onReady: (event) => {
            setDuration(event.target.getDuration());
            intervalRef.current = setInterval(() => {
              if (playerRef.current?.getCurrentTime) {
                setCurrentTime(playerRef.current.getCurrentTime());
              }
            }, 200);
          },
          onStateChange: (event) => {
            if (window.YT && event.data === window.YT.PlayerState.ENDED) {
              markLessonCompleted();
            }
          },
        },
      });
    };
    if (window.YT && window.YT.Player) initPlayer();
    else window.onYouTubeIframeAPIReady = initPlayer;
    return () => {
      if (intervalRef.current) clearInterval(intervalRef.current);
      if (playerRef.current?.destroy) playerRef.current.destroy();
    };
  }, [videoId, isCloudMedia, markLessonCompleted]);

  // Highlight active sentence
  useEffect(() => {
    if (!sentences.length || isLooping) return;
    if (!isCloudMedia && !playerRef.current) return;
    if (isCloudMedia && !htmlMediaRef.current) return;
    const currentSentence = sentences.find((s) => s.id === activeSentenceId);
    if (currentSentence && currentTime >= currentSentence.endTime - 0.15) {
      if (autoLoopSentence) {
        seekAndPlay(currentSentence.startTime);
        return;
      } else if (autoStop && lastStoppedId.current !== currentSentence.id) {
        pauseActivePlayer();
        lastStoppedId.current = currentSentence.id;
      }
    }
    const active = sentences.find((s) => currentTime >= s.startTime && currentTime <= s.endTime);
    if (active && active.id !== activeSentenceId) {
      setActiveSentenceId(active.id);
      lastStoppedId.current = null;
    }
  }, [currentTime, sentences, isLooping, activeSentenceId, autoLoopSentence, autoStop, isCloudMedia, seekAndPlay, pauseActivePlayer]);

  useEffect(() => {
    if (isLooping && activeSentenceId) {
      const active = sentences.find((s) => s.id === activeSentenceId);
      if (active && currentTime >= active.endTime) {
        seekAndPlay(active.startTime);
      }
    }
  }, [currentTime, isLooping, activeSentenceId, sentences, seekAndPlay]);

  // Scroll only inside the transcript container so the outer page never jumps
  useEffect(() => {
    const container = transcriptListRef.current;
    const item = activeSentenceRef.current;
    if (!container || !item) return;
    const containerRect = container.getBoundingClientRect();
    const itemRect = item.getBoundingClientRect();
    const targetTop =
      container.scrollTop +
      (itemRect.top - containerRect.top) -
      containerRect.height / 2 +
      itemRect.height / 2;
    container.scrollTo({
      top: Math.max(0, targetTop),
      behavior: "smooth",
    });
  }, [activeSentenceId]);

  const activeSentenceData = sentences.find((s) => s.id === activeSentenceId) || sentences[0];

  const handleSentenceClick = useCallback((sentence) => {
    seekAndPlay(sentence.startTime);
    setActiveSentenceId(sentence.id);
  }, [seekAndPlay]);

  const formatTime = (timeSec) => {
    if (!timeSec || isNaN(timeSec)) return "0:00";
    const m = Math.floor(timeSec / 60);
    const s = Math.floor(timeSec % 60);
    return `${m}:${s < 10 ? "0" : ""}${s}`;
  };

  return (
    <div className="min-h-screen bg-[var(--page-bg)] text-[var(--text-primary)] py-6 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto">
        {/* Top Bar: Back + Editorial Coral-Pink Lesson Strip */}
        <div className="mb-6 editorial-card rounded-2xl overflow-hidden">
          <div className="h-1.5 w-full bg-[var(--banner-surface)]" />
          <div className="p-4 sm:px-6 flex flex-col gap-3">
            <div className="flex items-center justify-between gap-3 flex-wrap">
              <button
                type="button"
                onClick={() => navigate("/")}
                className="inline-flex items-center gap-2 text-xs sm:text-sm font-semibold text-[var(--text-secondary)] hover:text-[var(--accent-primary)] py-1.5 px-3 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-color)]"
              >
                <ArrowLeft className="w-4 h-4" />
                <span>{t("lesson.back")}</span>
              </button>

              <div className="flex items-center gap-4 text-xs sm:text-sm text-[var(--text-secondary)]">
                <span className="inline-flex items-center gap-1.5 font-mono-ipa font-semibold px-2.5 py-1 rounded-md bg-[var(--accent-soft)] text-[var(--accent-primary)]">
                  <Clock className="w-3.5 h-3.5" />
                  {formatTime(currentTime)} / {formatTime(duration)}
                </span>

                {isCloudMedia ? (
                  <span className="inline-flex items-center gap-1.5 font-semibold px-2.5 py-1 rounded-md bg-[var(--surface-bg-muted)] border border-[var(--border-color)] text-[var(--text-primary)]">
                    <Cloud className="w-3.5 h-3.5 text-[var(--accent-primary)]" />
                    <span>{t("lesson.cloudinaryBadge")}</span>
                  </span>
                ) : youtubePlayer && (
                  <a
                    href={youtubePlayer}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="inline-flex items-center gap-1.5 font-semibold text-[var(--accent-primary)] hover:underline"
                  >
                    <ExternalLink className="w-3.5 h-3.5" />
                    <span>{t("lesson.watchOnYT")}</span>
                  </a>
                )}
              </div>
            </div>

            <h1 className="text-xl sm:text-2xl font-extrabold tracking-tight text-[var(--text-primary)]">
              {lessonTitle || t("lesson.loading")}
            </h1>
          </div>
        </div>

        {/* Main 2-Column Studio Grid */}
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
          {/* LEFT COLUMN (7/12): Video + Active Sentence + AI Recorder */}
          <div className="lg:col-span-7 flex flex-col gap-5">
            {/* 16:9 Media Player (YouTube / Cloudinary Video / Cloudinary Audio) */}
            {mediaType === "CLOUDINARY_VIDEO" && mediaUrl ? (
              <div className="relative w-full rounded-2xl overflow-hidden bg-black aspect-video border border-[var(--border-color)] shadow-sm">
                <video
                  ref={htmlMediaRef}
                  src={mediaUrl}
                  poster={thumbnailUrl || undefined}
                  controls
                  playsInline
                  onLoadedMetadata={(e) => setDuration(e.currentTarget.duration || 0)}
                  onTimeUpdate={(e) => setCurrentTime(e.currentTarget.currentTime)}
                  onEnded={markLessonCompleted}
                  className="w-full h-full object-contain"
                />
              </div>
            ) : mediaType === "CLOUDINARY_AUDIO" && mediaUrl ? (
              <div className="relative w-full rounded-2xl overflow-hidden border border-[var(--border-color)] shadow-sm bg-gradient-to-br from-[#FFF0F6] via-white to-[#FFE4F0] dark:from-[#261220] dark:via-[#121826] dark:to-[#1C101B] p-6 sm:p-8 flex flex-col justify-between gap-5">
                <div className="flex items-center gap-4">
                  <div className="w-14 h-14 rounded-2xl bg-[var(--banner-surface)] text-[var(--banner-text)] border border-[var(--banner-border)] flex items-center justify-center shrink-0 shadow-xs">
                    <Headphones className="w-7 h-7" />
                  </div>
                  <div className="min-w-0">
                    <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-[var(--accent-soft)] text-[var(--accent-primary)] text-[11px] font-bold mb-1">
                      <Cloud className="w-3 h-3" />
                      Cloudinary Audio Studio
                    </span>
                    <h2 className="text-base sm:text-lg font-extrabold text-[var(--text-primary)] truncate">
                      {lessonTitle}
                    </h2>
                  </div>
                </div>
                <audio
                  ref={htmlMediaRef}
                  src={mediaUrl}
                  controls
                  onLoadedMetadata={(e) => setDuration(e.currentTarget.duration || 0)}
                  onTimeUpdate={(e) => setCurrentTime(e.currentTarget.currentTime)}
                  onEnded={markLessonCompleted}
                  className="w-full"
                />
              </div>
            ) : (
              <div className="relative w-full rounded-2xl overflow-hidden bg-black aspect-video border border-[var(--border-color)] shadow-sm">
                <div id="yt-player" className="absolute inset-0 w-full h-full" />
              </div>
            )}

            {/* Active Sentence Focus Card */}
            <div className="editorial-card rounded-2xl p-6">
              {activeSentenceData ? (
                <div className="space-y-4">
                  <div className="flex items-center justify-between text-xs text-[var(--text-muted)]">
                    <span className="inline-flex items-center gap-1.5 font-medium">
                      <MousePointerClick className="w-3.5 h-3.5" />
                      {t("lesson.clickWordHint")}
                    </span>
                    <span className="font-mono-ipa">
                      {formatTime(activeSentenceData.startTime)}
                    </span>
                  </div>

                  <div className="space-y-2 text-center py-2">
                    <p className="text-xl sm:text-2xl font-bold leading-snug text-[var(--text-primary)]">
                      <ClickableSentence text={activeSentenceData.content} onWordClick={handleWordClick} />
                    </p>
                    {showTranslation && activeSentenceData.ipa && (
                      <p className="font-mono-ipa text-sm sm:text-base text-[var(--status-warning)] font-medium">
                        {activeSentenceData.ipa}
                      </p>
                    )}
                    {showTranslation && activeSentenceData.translation && (
                      <p className="text-sm sm:text-base text-[var(--text-secondary)] font-medium">
                        {activeSentenceData.translation}
                      </p>
                    )}
                  </div>

                  {activeTab === "shadowing" && (
                    <div className="pt-5 border-t border-[var(--border-color)]">
                      <Recorder sentenceId={activeSentenceData.id} />
                    </div>
                  )}
                </div>
              ) : (
                <div className="py-8 text-center text-sm text-[var(--text-muted)]">
                  {t("lesson.waitingSub")}
                </div>
              )}
            </div>
          </div>

          {/* RIGHT COLUMN (5/12): Mode Tabs + Settings + Transcript List */}
          <div className="lg:col-span-5 flex flex-col lg:h-[calc(100vh-140px)] lg:sticky lg:top-20">
            {/* Segmented Mode Tabs */}
            <div className="flex bg-[var(--surface-bg-muted)] border border-[var(--border-color)] rounded-xl p-1 gap-1 mb-3">
              {[
                { key: "shadowing", label: "Shadowing" },
                { key: "dictation", label: "Dictation" },
                { key: "teleprompter", label: "Teleprompter" },
              ].map(({ key, label }) => (
                <button
                  key={key}
                  type="button"
                  onClick={() => setActiveTab(key)}
                  className={`flex-1 py-2 text-xs sm:text-sm font-bold rounded-lg transition-colors ${
                    activeTab === key
                      ? "bg-[var(--banner-surface)] text-[var(--banner-text)] shadow-xs"
                      : "text-[var(--text-secondary)] hover:text-[var(--text-primary)]"
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>

            {/* Collapsible Settings Card */}
            <div className="editorial-card rounded-xl p-3.5 mb-3">
              <button
                type="button"
                className="w-full flex items-center justify-between text-xs sm:text-sm font-semibold text-[var(--text-primary)]"
                onClick={() => setShowSettings(!showSettings)}
                aria-expanded={showSettings}
              >
                <span className="inline-flex items-center gap-2">
                  <SlidersHorizontal className="w-4 h-4 text-[var(--accent-primary)]" />
                  {t("lesson.settings")}
                </span>
                <span className="inline-flex items-center gap-1 text-xs text-[var(--text-muted)]">
                  {showSettings ? t("lesson.hide") : t("lesson.show")}
                  {showSettings ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
                </span>
              </button>

              {showSettings && (
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 mt-3 pt-3 border-t border-[var(--border-color)] text-xs sm:text-sm text-[var(--text-secondary)]">
                  <label className="flex justify-between items-center gap-2 cursor-pointer">
                    <span>{t("lesson.autoStop")}</span>
                    <input
                      type="checkbox"
                      checked={autoStop}
                      onChange={() => setAutoStop(!autoStop)}
                      className="w-4 h-4 accent-[var(--accent-primary)] rounded cursor-pointer"
                    />
                  </label>
                  <label className="flex justify-between items-center gap-2 cursor-pointer">
                    <span>{t("lesson.autoLoop")}</span>
                    <input
                      type="checkbox"
                      checked={autoLoopSentence}
                      onChange={() => setAutoLoopSentence(!autoLoopSentence)}
                      className="w-4 h-4 accent-[var(--accent-primary)] rounded cursor-pointer"
                    />
                  </label>
                  <div className="sm:col-span-2 flex justify-between items-center pt-2 border-t border-[var(--border-color)]">
                    <span>{t("lesson.showTranslation")}</span>
                    <button
                      type="button"
                      role="switch"
                      aria-checked={showTranslation}
                      aria-label={t("lesson.showTranslation")}
                      onClick={() => setShowTranslation(!showTranslation)}
                      className={`w-10 h-5 flex items-center rounded-full p-0.5 transition-colors ${
                        showTranslation ? "bg-[var(--accent-primary)]" : "bg-[var(--border-strong)]"
                      }`}
                    >
                      <span
                        className={`bg-white w-4 h-4 rounded-full shadow-xs transition-transform ${
                          showTranslation ? "translate-x-5" : "translate-x-0"
                        }`}
                      />
                    </button>
                  </div>
                </div>
              )}
            </div>

            {/* Sentences Scroll Stream */}
            <div ref={transcriptListRef} className="flex-1 overflow-y-auto pr-1 space-y-2.5 max-h-[600px] lg:max-h-none">
              {sentences.length === 0 ? (
                <div className="editorial-card rounded-xl p-8 text-center text-sm text-[var(--text-muted)]">
                  {t("lesson.loadingData")}
                </div>
              ) : (
                sentences.map((sentence, index) => {
                  const isActive = sentence.id === activeSentenceId;

                  if (activeTab === "dictation") {
                    return (
                      <div
                        key={sentence.id}
                        ref={isActive ? activeSentenceRef : null}
                        className={`p-4 rounded-xl border transition-colors ${
                          isActive
                            ? "bg-[var(--surface-bg)] border-[var(--accent-primary)]"
                            : "bg-[var(--surface-bg)] border-[var(--border-color)] hover:border-[var(--border-strong)]"
                        }`}
                      >
                        <DictationBox
                          sentence={{ ...sentence, orderIndex: index }}
                          playerRef={playerRef}
                          showTranslation={showTranslation}
                        />
                      </div>
                    );
                  }

                  return (
                    <div
                      key={sentence.id}
                      ref={isActive ? activeSentenceRef : null}
                      onClick={() => handleSentenceClick(sentence)}
                      className={`p-4 rounded-xl border cursor-pointer transition-colors ${
                        isActive
                          ? "bg-[var(--accent-soft)] border-[var(--accent-primary)]/40 border-l-4 border-l-[var(--accent-primary)]"
                          : "bg-[var(--surface-bg)] border-[var(--border-color)] hover:border-[var(--border-strong)]"
                      }`}
                    >
                      <p className="text-sm sm:text-base font-semibold text-[var(--text-primary)] mb-1.5 leading-snug">
                        <ClickableSentence text={sentence.content} onWordClick={handleWordClick} />
                      </p>

                      {showTranslation && (
                        <div className="space-y-0.5 mb-3">
                          {sentence.ipa && (
                            <p className="font-mono-ipa text-xs text-[var(--status-warning)]">
                              {sentence.ipa}
                            </p>
                          )}
                          {sentence.translation && (
                            <p className="text-xs sm:text-sm text-[var(--text-secondary)]">
                              {sentence.translation}
                            </p>
                          )}
                        </div>
                      )}

                      <div className="flex items-center justify-between">
                        <button
                          type="button"
                          onClick={(e) => {
                            e.stopPropagation();
                            handleSentenceClick(sentence);
                          }}
                          className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg bg-[var(--surface-bg-muted)] hover:bg-[var(--surface-hover)] border border-[var(--border-color)] text-xs font-semibold text-[var(--text-primary)]"
                        >
                          <Play className="w-3 h-3 fill-current" />
                          <span>{t("lesson.listen")}</span>
                        </button>

                        {isActive && (
                          <span className="inline-flex items-center gap-1 text-xs font-bold text-[var(--accent-primary)]">
                            <Volume2 className="w-3.5 h-3.5" />
                            <span>{t("lesson.playing")}</span>
                          </span>
                        )}
                      </div>
                    </div>
                  );
                })
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Dictionary Popup */}
      {activeWord && popupPosition && (
        <WordDictionaryPopup
          word={activeWord}
          position={popupPosition}
          onClose={() => setActiveWord("")}
        />
      )}
    </div>
  );
}
