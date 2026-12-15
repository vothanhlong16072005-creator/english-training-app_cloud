import { useEffect, useMemo, useState, useCallback } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../auth/apiClient";
import { getUser } from "../auth/authUtils";
import { useTranslation } from "react-i18next";
import CloudStudioModal from "./CloudStudioModal";
import {
  ArrowRight,
  ArrowRightLeft,
  AlertCircle,
  CheckCircle2,
  Clock,
  CloudUpload,
  Headphones,
  Lock,
  Mic,
  Play,
  RefreshCw,
  Search,
  Sparkles,
  Video,
  BookOpen,
} from "lucide-react";

export default function LessonList() {
  const [lessons, setLessons] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState("");
  const [searchQuery, setSearchQuery] = useState("");
  const [filterMode, setFilterMode] = useState("all"); // all | myCloud | inProgress | completed
  const [levelFilter, setLevelFilter] = useState("all"); // all | A1 | A2 | B1 | B2
  const [studioOpen, setStudioOpen] = useState(false);
  const navigate = useNavigate();
  const { t } = useTranslation();
  const currentUser = getUser();
  const currentUserId = currentUser?.userId || currentUser?.id;

  const fetchLessons = useCallback(() => {
    api.get("/api/lessons")
      .then((res) => {
        if (!res.ok) throw new Error(t("lessonList.errorLoad"));
        return res.json();
      })
      .then((data) => setLessons(Array.isArray(data) ? data : []))
      .catch((err) => setError(err.message))
      .finally(() => setIsLoading(false));
  }, [t]);

  useEffect(() => {
    fetchLessons();
  }, [fetchLessons]);

  const progressMap = useMemo(() => {
    try {
      const list = JSON.parse(localStorage.getItem("in_progress_lessons") || "[]");
      const map = new Map();
      list.forEach((item) => map.set(String(item.id), item));
      return map;
    } catch {
      return new Map();
    }
  }, []);

  const filteredLessons = useMemo(() => {
    return lessons.filter((lesson) => {
      const matchesSearch =
        !searchQuery.trim() ||
        lesson.title?.toLowerCase().includes(searchQuery.toLowerCase()) ||
        lesson.description?.toLowerCase().includes(searchQuery.toLowerCase()) ||
        lesson.category?.toLowerCase().includes(searchQuery.toLowerCase());

      if (!matchesSearch) return false;

      if (levelFilter !== "all") {
        const lessonLevel = (lesson.level || "A2").toUpperCase();
        if (lessonLevel !== levelFilter) return false;
      }

      const prog = progressMap.get(String(lesson.id));
      if (filterMode === "myCloud") {
        return lesson.sourceType === "USER_CLOUD" || (currentUserId && lesson.ownerId === currentUserId);
      }
      if (filterMode === "inProgress") return prog && !prog.completed;
      if (filterMode === "completed") return prog && prog.completed;
      return true;
    });
  }, [lessons, searchQuery, filterMode, levelFilter, progressMap, currentUserId]);

  const getYouTubeId = (lesson) => {
    if (lesson.videoId) return lesson.videoId;
    const url = lesson.youtubeUrl;
    const regExp = /^.*(youtu.be\/|v\/|u\/\w\/|embed\/|watch\?v=|\\&v=)([^#\\&\\?]*).*/;
    const match = url?.match(regExp);
    return match && match[2].length === 11 ? match[2] : null;
  };

  const scrollToCatalog = () => {
    const el = document.getElementById("lesson-catalog");
    if (el) el.scrollIntoView({ behavior: "smooth" });
  };

  return (
    <div className="min-h-screen">
      {/* =====================================================================
          1. PREPLY-INSPIRED EDITORIAL CORAL-PINK HERO BANNER
         ===================================================================== */}
      <section className="w-full bg-[var(--banner-surface)] text-[var(--banner-text)] border-b border-[var(--banner-border)]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 py-12 md:py-16 lg:py-20">
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-10 lg:gap-12 items-center">
            {/* Left: Framed Eyebrow, Bold Editorial Headline, Single Solid CTA */}
            <div className="lg:col-span-6 space-y-6">
              <div className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-lg border-[1.5px] border-[var(--banner-border)] text-xs sm:text-sm font-bold tracking-tight">
                <ArrowRightLeft className="w-3.5 h-3.5" strokeWidth={2.2} />
                <span>{t("hero.eyebrow")}</span>
              </div>

              <h1
                className="font-extrabold tracking-tight text-[var(--banner-text)]"
                style={{
                  fontSize: "clamp(2rem, 3.8vw + 0.4rem, 3.25rem)",
                  lineHeight: 1.1,
                }}
              >
                {t("hero.headline")}
              </h1>

              <p className="text-base sm:text-lg font-medium text-[var(--banner-text-muted)] max-w-xl leading-relaxed">
                {t("hero.subheadline")}
              </p>

              <div className="flex flex-wrap items-center gap-4 pt-1">
                <button
                  type="button"
                  onClick={scrollToCatalog}
                  className="inline-flex items-center gap-2.5 px-6 py-3.5 rounded-xl bg-[var(--cta-ink)] hover:bg-[var(--cta-ink-hover)] text-[var(--cta-ink-text)] font-bold text-sm sm:text-base shadow-sm active:scale-[0.98]"
                >
                  <span>{t("hero.ctaPrimary")}</span>
                  <ArrowRight className="w-4 h-4" strokeWidth={2.2} />
                </button>

                <Link
                  to="/vocabulary"
                  className="inline-flex items-center gap-2 px-4 py-3 text-sm font-bold text-[var(--banner-text)] hover:underline underline-offset-4"
                >
                  <BookOpen className="w-4 h-4" strokeWidth={2} />
                  <span>{t("hero.ctaSecondary")}</span>
                </Link>
              </div>
            </div>

            {/* Right: Live Product UI Preview Cards (Inspired by Preply Progress Showcase) */}
            <div className="lg:col-span-6">
              <div className="relative max-w-lg mx-auto">
                {/* Main Studio Preview Window */}
                <div className="rounded-2xl bg-[var(--surface-bg)] text-[var(--text-primary)] border border-[var(--border-strong)] p-5 sm:p-6 shadow-xl">
                  <div className="flex items-center justify-between gap-3 pb-4 border-b border-[var(--border-color)]">
                    <div className="flex items-center gap-2">
                      <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-md bg-[var(--surface-bg-muted)] text-xs font-bold text-[var(--text-secondary)]">
                        <Sparkles className="w-3.5 h-3.5 text-[var(--accent-primary)]" />
                        {t("hero.previewBadge")}
                      </span>
                    </div>
                    <span className="font-mono-ipa text-xs font-semibold text-[var(--text-muted)]">
                      00:42 / 05:40
                    </span>
                  </div>

                  {/* Active Sentence Showcase */}
                  <div className="py-5 space-y-2.5">
                    <p className="text-lg sm:text-xl font-bold leading-snug text-[var(--text-primary)]">
                      "How would you describe her{" "}
                      <span className="px-1.5 py-0.5 rounded bg-[var(--status-success-bg)] text-[var(--status-success)]">
                        personality
                      </span>
                      ?"
                    </p>
                    <p className="font-mono-ipa text-xs sm:text-sm text-[var(--status-warning)] font-medium">
                      /haʊ wʊd juː dɪˈskraɪb hɜːr ˌpɜːr.sənˈæl.ə.t̬i/
                    </p>
                    <div className="flex flex-wrap gap-1.5 pt-2">
                      {[
                        { w: "How", ok: true },
                        { w: "would", ok: true },
                        { w: "you", ok: true },
                        { w: "describe", ok: false },
                        { w: "her", ok: true },
                        { w: "personality", ok: true },
                      ].map((item, idx) => (
                        <span
                          key={idx}
                          className={`px-2 py-0.5 rounded-md text-xs font-semibold border ${
                            item.ok
                              ? "bg-[var(--status-success-bg)] text-[var(--status-success)] border-transparent"
                              : "bg-[var(--status-danger-bg)] text-[var(--status-danger)] border-transparent"
                          }`}
                        >
                          {item.w}
                        </span>
                      ))}
                    </div>
                  </div>

                  {/* Embedded Two-Column Analytics Row */}
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2">
                    {/* Gauge Card */}
                    <div className="rounded-xl bg-[var(--surface-bg-muted)] border border-[var(--border-color)] p-3.5">
                      <div className="flex items-center gap-1.5 text-xs font-semibold text-[var(--text-secondary)] mb-2">
                        <Mic className="w-3.5 h-3.5 text-[var(--accent-primary)]" />
                        <span>{t("hero.previewScoreLabel")}</span>
                      </div>
                      <div className="flex items-end justify-between">
                        <span className="font-mono-ipa text-3xl font-extrabold text-[var(--text-primary)]">
                          {t("hero.previewScoreValue")}
                        </span>
                        {/* Clean SVG Semi-circle Gauge */}
                        <svg className="w-20 h-11" viewBox="0 0 100 55" aria-hidden="true">
                          <path
                            d="M 10 50 A 40 40 0 0 1 90 50"
                            fill="none"
                            stroke="var(--border-strong)"
                            strokeWidth="10"
                            strokeLinecap="round"
                          />
                          <path
                            d="M 10 50 A 40 40 0 0 1 82 26"
                            fill="none"
                            stroke="#FF85B3"
                            strokeWidth="10"
                            strokeLinecap="round"
                          />
                        </svg>
                      </div>
                    </div>

                    {/* Speaking Breakdown Card */}
                    <div className="rounded-xl bg-[var(--surface-bg-muted)] border border-[var(--border-color)] p-3.5 space-y-2.5">
                      <p className="text-xs font-semibold text-[var(--text-secondary)]">
                        {t("hero.previewSpeakingLabel")}
                      </p>
                      <div className="space-y-1.5">
                        <div className="flex items-center justify-between text-xs font-semibold">
                          <span className="text-[var(--text-primary)]">{t("hero.previewClarity")}</span>
                          <span className="font-mono-ipa text-[var(--text-muted)]">91%</span>
                        </div>
                        <div className="h-2 rounded-full bg-[var(--border-color)] overflow-hidden">
                          <div className="h-full w-[91%] rounded-full bg-[#FF85B3]" />
                        </div>
                      </div>
                      <div className="space-y-1.5">
                        <div className="flex items-center justify-between text-xs font-semibold">
                          <span className="text-[var(--text-primary)]">{t("hero.previewPace")}</span>
                          <span className="font-mono-ipa text-[var(--text-muted)]">84%</span>
                        </div>
                        <div className="h-2 rounded-full bg-[var(--border-color)] overflow-hidden">
                          <div className="h-full w-[84%] rounded-full bg-[var(--accent-primary)]" />
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* =====================================================================
          2. METRICS PROOF STRIP (Directly below Banner, Preply Style)
         ===================================================================== */}
      <section className="w-full bg-[var(--surface-bg)] border-b border-[var(--border-color)]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 py-7">
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-6 text-center sm:text-left">
            <div>
              <div className="font-mono-ipa text-2xl sm:text-3xl font-extrabold text-[var(--text-primary)]">
                {lessons.length > 0 ? `${lessons.length}+` : "9+"}
              </div>
              <div className="text-xs sm:text-sm font-medium text-[var(--text-secondary)] mt-0.5">
                {t("metrics.lessonsCount")}
              </div>
            </div>
            <div>
              <div className="font-mono-ipa text-2xl sm:text-3xl font-extrabold text-[var(--text-primary)]">
                890+
              </div>
              <div className="text-xs sm:text-sm font-medium text-[var(--text-secondary)] mt-0.5">
                {t("metrics.sentencesCount")}
              </div>
            </div>
            <div>
              <div className="text-xl sm:text-2xl font-extrabold text-[var(--text-primary)]">
                {t("metrics.aiEngine")}
              </div>
              <div className="text-xs sm:text-sm font-medium text-[var(--text-secondary)] mt-0.5">
                {t("metrics.aiDesc")}
              </div>
            </div>
            <div>
              <div className="text-xl sm:text-2xl font-extrabold text-[var(--text-primary)]">
                {t("metrics.bilingual")}
              </div>
              <div className="text-xs sm:text-sm font-medium text-[var(--text-secondary)] mt-0.5">
                {t("metrics.bilingualDesc")}
              </div>
            </div>
            <div className="col-span-2 sm:col-span-1">
              <div className="font-mono-ipa text-2xl sm:text-3xl font-extrabold text-[var(--status-success)]">
                {t("metrics.uptime")}
              </div>
              <div className="text-xs sm:text-sm font-medium text-[var(--text-secondary)] mt-0.5">
                {t("metrics.uptimeDesc")}
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* =====================================================================
          3. LESSON CATALOG SECTION
         ===================================================================== */}
      <main id="lesson-catalog" className="max-w-7xl mx-auto px-4 sm:px-6 py-12">
        {/* Prominent AI Personal Cloud Studio Callout Banner */}
        <div className="mb-8 rounded-2xl border border-[var(--banner-border)] bg-gradient-to-r from-[#FFF0F6] via-white to-[#FFE4F0] dark:from-[#2A1121] dark:via-[#171222] dark:to-[#121826] p-5 sm:p-6 shadow-sm flex flex-col lg:flex-row lg:items-center justify-between gap-5">
          <div className="flex items-start gap-4 min-w-0">
            <div className="w-12 h-12 rounded-2xl bg-[var(--banner-surface)] text-[var(--banner-text)] border border-[var(--banner-border)] flex items-center justify-center shrink-0 shadow-xs">
              <CloudUpload className="w-6 h-6" />
            </div>
            <div className="space-y-1 min-w-0">
              <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-[var(--accent-soft)] text-[var(--accent-primary)] border border-[var(--accent-border)] text-[11px] font-bold">
                <Sparkles className="w-3 h-3" />
                {t("cloudStudio.bannerBadge")}
              </span>
              <h3 className="text-lg sm:text-xl font-extrabold tracking-tight text-[var(--text-primary)]">
                {t("cloudStudio.bannerTitle")}
              </h3>
              <p className="text-xs sm:text-sm text-[var(--text-secondary)] max-w-2xl leading-relaxed">
                {t("cloudStudio.bannerDesc")}
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => (currentUserId ? setStudioOpen(true) : navigate("/login"))}
            className="inline-flex items-center justify-center gap-2.5 px-6 py-3.5 rounded-xl bg-[var(--accent-primary)] hover:bg-[var(--accent-primary-hover)] text-white text-sm font-extrabold shadow-md hover:shadow-lg transition-all active:scale-[0.99] cursor-pointer shrink-0"
          >
            <CloudUpload className="w-5 h-5" />
            <span>{t("cloudStudio.bannerCta")}</span>
          </button>
        </div>

        {/* Header + Search + Filters */}
        <div className="flex flex-col md:flex-row md:items-end justify-between gap-6 mb-8">
          <div>
            <h2 className="text-2xl sm:text-3xl font-extrabold tracking-tight text-[var(--text-primary)]">
              {t("lessonList.sectionTitle")}
            </h2>
            <p className="text-sm sm:text-base text-[var(--text-secondary)] mt-1">
              {t("lessonList.sectionSubtitle")}
            </p>
          </div>

          <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-3">
            {/* Search Input */}
            <div className="relative">
              <Search className="w-4 h-4 text-[var(--text-muted)] absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder={t("lessonList.searchPlaceholder")}
                className="w-full sm:w-64 pl-9 pr-3 py-2 rounded-lg bg-[var(--surface-bg)] border border-[var(--border-strong)] text-sm text-[var(--text-primary)] placeholder:text-[var(--text-muted)] focus:outline-none focus:ring-2 focus:ring-[var(--accent-primary)]"
              />
            </div>

            {/* Status Filter Pills */}
            <div className="inline-flex flex-wrap bg-[var(--surface-bg-muted)] p-1 rounded-lg border border-[var(--border-color)]">
              {[
                { key: "all", label: t("lessonList.filterAll") },
                { key: "myCloud", label: t("cloudStudio.myCloudFilter") },
                { key: "inProgress", label: t("lessonList.filterInProgress") },
                { key: "completed", label: t("lessonList.filterCompleted") },
              ].map((tab) => (
                <button
                  key={tab.key}
                  type="button"
                  onClick={() => setFilterMode(tab.key)}
                  className={`px-3 py-1.5 rounded-md text-xs font-semibold transition-colors ${
                    filterMode === tab.key
                      ? "bg-[var(--surface-bg)] text-[var(--text-primary)] shadow-xs"
                      : "text-[var(--text-secondary)] hover:text-[var(--text-primary)]"
                  }`}
                >
                  {tab.label}
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* CEFR Level Filter Strip */}
        <div className="flex flex-wrap items-center gap-2 mb-7">
          <span className="text-xs font-bold uppercase tracking-wider text-[var(--text-muted)] mr-1">
            {t("lessonList.levelFilterLabel")}
          </span>
          {[
            { key: "all", label: t("lessonList.levelAll") },
            { key: "A1", label: "A1 · Beginner" },
            { key: "A2", label: "A2 · Elementary" },
            { key: "B1", label: "B1 · Intermediate" },
            { key: "B2", label: "B2 · Upper-Int" },
          ].map((lvl) => (
            <button
              key={lvl.key}
              type="button"
              onClick={() => setLevelFilter(lvl.key)}
              className={`px-3 py-1.5 rounded-lg text-xs font-bold border transition-all cursor-pointer ${
                levelFilter === lvl.key
                  ? "bg-[var(--banner-surface)] text-[var(--banner-text)] border-[var(--banner-border)] shadow-xs"
                  : "bg-[var(--surface-bg)] text-[var(--text-secondary)] border-[var(--border-color)] hover:border-[var(--accent-border)] hover:text-[var(--text-primary)]"
              }`}
            >
              {lvl.label}
            </button>
          ))}
        </div>

        {/* Loading State (Skeleton Cards matching real geometry) */}
        {isLoading && (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
            {[1, 2, 3, 4, 5, 6].map((idx) => (
              <div key={idx} className="editorial-card rounded-2xl overflow-hidden">
                <div className="aspect-video skeleton-shimmer" />
                <div className="p-5 space-y-3">
                  <div className="h-4 w-24 rounded skeleton-shimmer" />
                  <div className="h-6 w-4/5 rounded skeleton-shimmer" />
                  <div className="h-4 w-full rounded skeleton-shimmer" />
                </div>
              </div>
            ))}
          </div>
        )}

        {/* Error State */}
        {!isLoading && error && (
          <div className="editorial-card rounded-2xl p-8 text-center max-w-md mx-auto my-8">
            <div className="w-12 h-12 rounded-xl bg-[var(--status-danger-bg)] text-[var(--status-danger)] flex items-center justify-center mx-auto mb-4">
              <AlertCircle className="w-6 h-6" />
            </div>
            <p className="text-base font-bold text-[var(--text-primary)] mb-2">{error}</p>
            <button
              type="button"
              onClick={() => window.location.reload()}
              className="mt-3 inline-flex items-center gap-2 px-4 py-2 rounded-lg bg-[var(--surface-bg-muted)] border border-[var(--border-strong)] text-sm font-semibold text-[var(--text-primary)] hover:bg-[var(--surface-hover)]"
            >
              <RefreshCw className="w-4 h-4" />
              {t("lessonList.retry")}
            </button>
          </div>
        )}

        {/* Empty Filtered State */}
        {!isLoading && !error && filteredLessons.length === 0 && (
          <div className="editorial-card rounded-2xl p-10 text-center">
            <p className="text-sm font-semibold text-[var(--text-secondary)]">
              {t("lessonList.emptyFiltered")}
            </p>
          </div>
        )}

        {/* Lesson Cards Grid */}
        {!isLoading && !error && filteredLessons.length > 0 && (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
            {filteredLessons.map((lesson) => {
              const vId = getYouTubeId(lesson);
              const isCloudAudio = lesson.mediaType === "CLOUDINARY_AUDIO";
              const isCloudVideo = lesson.mediaType === "CLOUDINARY_VIDEO";
              const thumbUrl = isCloudVideo
                ? lesson.thumbnailUrl || ""
                : `https://img.youtube.com/vi/${vId}/maxresdefault.jpg`;
              const prog = progressMap.get(String(lesson.id));

              return (
                <article
                  key={lesson.id}
                  onClick={() => navigate(`/lesson/${lesson.id}`)}
                  className="group editorial-card editorial-card-interactive rounded-2xl overflow-hidden cursor-pointer flex flex-col h-full"
                >
                  {/* Video / Audio Thumbnail */}
                  <div className="relative aspect-video overflow-hidden bg-slate-900">
                    {isCloudAudio || (isCloudVideo && !thumbUrl) ? (
                      <div className="w-full h-full bg-gradient-to-br from-[#FFF0F6] via-[#FFE0EE] to-[#FFD1E6] dark:from-[#261220] dark:via-[#3B182E] dark:to-[#181020] flex flex-col items-center justify-center gap-2 p-4">
                        <div className="w-12 h-12 rounded-2xl bg-[var(--banner-surface)] text-[var(--banner-text)] border border-[var(--banner-border)] flex items-center justify-center shadow-sm group-hover:scale-105 transition-transform">
                          {isCloudAudio ? <Headphones className="w-6 h-6" /> : <Video className="w-6 h-6" />}
                        </div>
                        <span className="text-xs font-bold text-[var(--accent-primary)]">
                          {isCloudAudio ? t("lessonList.badgeCloudAudio") : t("lessonList.badgeCloudVideo")}
                        </span>
                      </div>
                    ) : (
                      <>
                        <img
                          src={thumbUrl}
                          alt={lesson.title}
                          className="w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-300"
                          onError={(e) => {
                            if (!isCloudVideo && vId) {
                              e.target.src = `https://img.youtube.com/vi/${vId}/hqdefault.jpg`;
                            }
                          }}
                        />
                        <div className="absolute inset-0 bg-black/20 group-hover:bg-black/30 transition-colors flex items-center justify-center">
                          <div className="w-12 h-12 rounded-full bg-white/95 text-[#121117] flex items-center justify-center shadow-lg opacity-90 group-hover:scale-110 transition-transform">
                            <Play className="w-5 h-5 fill-current ml-0.5" />
                          </div>
                        </div>
                      </>
                    )}

                    {/* Source Pill for Uploaded Cloud Media */}
                    {(isCloudAudio || isCloudVideo) && (
                      <div className="absolute top-3 left-3">
                        <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-[#121117]/80 text-white text-[11px] font-bold backdrop-blur-sm">
                          {isCloudAudio ? (
                            <Headphones className="w-3 h-3 text-[#FF85B3]" />
                          ) : (
                            <Video className="w-3 h-3 text-[#FF85B3]" />
                          )}
                          <span>
                            {isCloudAudio ? t("lessonList.badgeCloudAudio") : t("lessonList.badgeCloudVideo")}
                          </span>
                        </span>
                      </div>
                    )}

                    {/* Progress Badge on Thumbnail */}
                    {prog && (
                      <div className="absolute top-3 right-3">
                        {prog.completed ? (
                          <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-[#059669] text-white text-xs font-bold shadow-sm">
                            <CheckCircle2 className="w-3.5 h-3.5" />
                            {t("lessonList.badgeCompleted")}
                          </span>
                        ) : (
                          <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-[#121117]/85 text-white text-xs font-bold backdrop-blur-sm">
                            <Clock className="w-3.5 h-3.5 text-[#FF85B3]" />
                            {t("lessonList.badgeInProgress")}
                          </span>
                        )}
                      </div>
                    )}
                  </div>

                  {/* Card Body */}
                  <div className="p-5 flex flex-col flex-1">
                    <div className="flex items-center justify-between gap-2 mb-2.5">
                      <div className="flex items-center gap-1.5 min-w-0">
                        <span className="inline-flex items-center px-2.5 py-0.5 rounded-md bg-[var(--accent-soft)] text-[var(--accent-primary)] text-xs font-bold truncate">
                          {lesson.category || t("lessonList.badgeVideo")}
                        </span>
                        {lesson.visibility === "PRIVATE" && (
                          <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-md bg-[var(--surface-bg-muted)] border border-[var(--border-color)] text-[var(--text-muted)] text-[10px] font-bold">
                            <Lock className="w-2.5 h-2.5" />
                            Private
                          </span>
                        )}
                      </div>
                      <span className="inline-flex items-center px-2 py-0.5 rounded-md bg-[var(--surface-bg-muted)] border border-[var(--border-color)] text-[var(--text-primary)] font-mono-ipa text-[11px] font-bold shrink-0">
                        {lesson.level || "A2"}
                      </span>
                    </div>

                    <h3 className="text-lg font-bold text-[var(--text-primary)] mb-1.5 line-clamp-2 group-hover:text-[var(--accent-primary)] transition-colors">
                      {lesson.title}
                    </h3>

                    <p className="text-sm text-[var(--text-secondary)] line-clamp-2 mb-4 flex-1">
                      {lesson.description || t("lessonList.noDescription")}
                    </p>

                    <div className="pt-3.5 border-t border-[var(--border-color)] flex items-center justify-between text-xs font-bold text-[var(--text-primary)] group-hover:text-[var(--accent-primary)]">
                      <span>{t("lessonList.watchAction")}</span>
                      <ArrowRight className="w-4 h-4 group-hover:translate-x-0.5 transition-transform" />
                    </div>
                  </div>
                </article>
              );
            })}
          </div>
        )}
      </main>

      <CloudStudioModal
        isOpen={studioOpen}
        onClose={() => setStudioOpen(false)}
        onLessonCreated={fetchLessons}
      />
    </div>
  );
}
