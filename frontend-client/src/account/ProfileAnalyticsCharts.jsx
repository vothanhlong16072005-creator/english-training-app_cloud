import { useMemo, useState } from "react";
import { TrendingUp, BarChart3, PieChart, BookMarked } from "lucide-react";

const CHART_COLORS = {
  rose: "#D61F69",
  coral: "#FF85B3",
  emerald: "#10B981",
  amber: "#F59E0B",
};

function getLocalDayKey(dateInput) {
  const d = new Date(dateInput);
  if (Number.isNaN(d.getTime())) return null;
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

function getShortDayLabel(date) {
  return date.toLocaleDateString(undefined, { weekday: "short" });
}

export default function ProfileAnalyticsCharts({
  history = [],
  savedWords = [],
  dailyGoal = 10,
  t,
}) {
  const [hoveredPointIdx, setHoveredPointIdx] = useState(null);

  // 1. Chronological pronunciation trend (up to 14 latest sessions)
  const trendData = useMemo(() => {
    const valid = history
      .filter((item) => typeof item.score === "number" || !Number.isNaN(Number(item.score)))
      .slice(0, 14)
      .reverse();
    return valid.map((item, idx) => ({
      idx,
      score: Math.max(0, Math.min(100, Number(item.score) || 0)),
      sentence: item.expectedTextSnapshot || item.sentence?.content || "",
      dateLabel: item.createdAt
        ? new Date(item.createdAt).toLocaleDateString(undefined, {
            month: "short",
            day: "numeric",
          })
        : `#${idx + 1}`,
    }));
  }, [history]);

  const avgScore = useMemo(() => {
    if (trendData.length === 0) return 0;
    const sum = trendData.reduce((acc, item) => acc + item.score, 0);
    return Math.round(sum / trendData.length);
  }, [trendData]);

  // 2. Last 7 days speaking frequency vs dailyGoal
  const weeklyBars = useMemo(() => {
    const countsByDay = new Map();
    history.forEach((item) => {
      const key = getLocalDayKey(item.createdAt);
      if (key) {
        countsByDay.set(key, (countsByDay.get(key) || 0) + 1);
      }
    });

    const days = [];
    const today = new Date();
    for (let offset = 6; offset >= 0; offset--) {
      const d = new Date(today);
      d.setDate(today.getDate() - offset);
      const key = getLocalDayKey(d);
      days.push({
        key,
        label: getShortDayLabel(d),
        count: countsByDay.get(key) || 0,
        isToday: offset === 0,
      });
    }
    return days;
  }, [history]);

  // 3. Accuracy distribution tiers
  const tierStats = useMemo(() => {
    let mastered = 0;
    let developing = 0;
    let retry = 0;

    history.forEach((item) => {
      const s = Number(item.score);
      if (Number.isNaN(s)) return;
      if (s >= 85) mastered += 1;
      else if (s >= 60) developing += 1;
      else retry += 1;
    });

    const total = mastered + developing + retry;
    return {
      total,
      overallAvg:
        total > 0
          ? Math.round(
              history.reduce((sum, item) => sum + (Number(item.score) || 0), 0) /
                history.length
            )
          : 0,
      tiers: [
        {
          key: "mastered",
          label: t("account.charts.tierMastered"),
          count: mastered,
          color: CHART_COLORS.emerald,
          pct: total ? Math.round((mastered / total) * 100) : 0,
        },
        {
          key: "developing",
          label: t("account.charts.tierDeveloping"),
          count: developing,
          color: CHART_COLORS.amber,
          pct: total ? Math.round((developing / total) * 100) : 0,
        },
        {
          key: "retry",
          label: t("account.charts.tierRetry"),
          count: retry,
          color: CHART_COLORS.rose,
          pct: total ? Math.round((retry / total) * 100) : 0,
        },
      ],
    };
  }, [history, t]);

  // Trend SVG geometry
  const trendW = 540;
  const trendH = 180;
  const padX = 28;
  const padY = 18;
  const innerW = trendW - padX * 2;
  const innerH = trendH - padY * 2;

  const trendPoints = useMemo(() => {
    if (trendData.length === 0) return [];
    return trendData.map((d, idx) => {
      const x =
        trendData.length === 1
          ? padX + innerW / 2
          : padX + (idx / (trendData.length - 1)) * innerW;
      const y = padY + innerH - (d.score / 100) * innerH;
      return { ...d, x, y };
    });
  }, [trendData, innerW, innerH]);

  const polylinePoints = trendPoints.map((p) => `${p.x.toFixed(1)},${p.y.toFixed(1)}`).join(" ");
  const areaPath =
    trendPoints.length > 1
      ? `M ${trendPoints[0].x.toFixed(1)} ${(padY + innerH).toFixed(1)} ` +
        trendPoints.map((p) => `L ${p.x.toFixed(1)} ${p.y.toFixed(1)}`).join(" ") +
        ` L ${trendPoints[trendPoints.length - 1].x.toFixed(1)} ${(padY + innerH).toFixed(1)} Z`
      : "";

  const activePoint =
    hoveredPointIdx !== null && trendPoints[hoveredPointIdx]
      ? trendPoints[hoveredPointIdx]
      : trendPoints[trendPoints.length - 1] || null;

  // Weekly bar chart max scale
  const maxWeeklyVal = Math.max(
    dailyGoal || 5,
    ...weeklyBars.map((b) => b.count),
    4
  );
  const todayCount = weeklyBars[weeklyBars.length - 1]?.count || 0;

  // Donut SVG geometry
  const radius = 42;
  const circumference = 2 * Math.PI * radius;
  const donutSegments = useMemo(() => {
    if (tierStats.total === 0) return [];
    let accumulated = 0;
    return tierStats.tiers
      .filter((tier) => tier.count > 0)
      .map((tier) => {
        const dashLength = (tier.count / tierStats.total) * circumference;
        const dashOffset = -accumulated;
        accumulated += dashLength;
        return {
          ...tier,
          dashArray: `${dashLength.toFixed(2)} ${(circumference - dashLength).toFixed(2)}`,
          dashOffset: dashOffset.toFixed(2),
        };
      });
  }, [tierStats, circumference]);

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 mb-6">
      {/* CHART 1: Pronunciation Score Trend (6 cols) */}
      <div className="lg:col-span-6 editorial-card rounded-2xl p-5 flex flex-col justify-between">
        <div className="flex items-start justify-between gap-3 mb-3">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-xl bg-[var(--accent-soft)] border border-[var(--accent-border)] text-[var(--accent-primary)] flex items-center justify-center shrink-0">
              <TrendingUp className="w-4 h-4" />
            </div>
            <div>
              <h3 className="text-sm font-bold text-[var(--text-primary)]">
                {t("account.charts.trendTitle")}
              </h3>
              <p className="text-xs text-[var(--text-muted)]">
                {t("account.charts.trendSubtitle", { count: trendData.length })}
              </p>
            </div>
          </div>

          {trendData.length > 0 && (
            <span className="font-mono-ipa text-xs font-bold px-2.5 py-1 rounded-lg bg-[var(--accent-soft)] text-[var(--accent-primary)] border border-[var(--accent-border)]">
              {t("account.charts.avgLine", { score: avgScore })}
            </span>
          )}
        </div>

        {trendData.length === 0 ? (
          <div className="h-44 flex items-center justify-center text-center rounded-xl bg-[var(--surface-bg-muted)] border border-[var(--border-color)] px-4">
            <p className="text-xs font-medium text-[var(--text-muted)]">
              {t("account.charts.noChartData")}
            </p>
          </div>
        ) : (
          <div>
            <div className="relative">
              <svg
                viewBox={`0 0 ${trendW} ${trendH}`}
                className="w-full h-44 overflow-visible"
                role="img"
                aria-label={t("account.charts.trendTitle")}
              >
                <defs>
                  <linearGradient id="scoreAreaGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stopColor={CHART_COLORS.coral} stopOpacity="0.38" />
                    <stop offset="100%" stopColor={CHART_COLORS.coral} stopOpacity="0.02" />
                  </linearGradient>
                </defs>

                {[0, 50, 75, 100].map((tick) => {
                  const y = padY + innerH - (tick / 100) * innerH;
                  return (
                    <g key={tick}>
                      <line
                        x1={padX}
                        y1={y}
                        x2={trendW - padX}
                        y2={y}
                        stroke="currentColor"
                        className="text-[var(--border-color)]"
                        strokeDasharray="4 4"
                      />
                      <text
                        x={padX - 6}
                        y={y + 3}
                        textAnchor="end"
                        className="fill-[var(--text-muted)] text-[10px] font-mono-ipa"
                      >
                        {tick}
                      </text>
                    </g>
                  );
                })}

                {areaPath && <path d={areaPath} fill="url(#scoreAreaGrad)" />}

                {trendPoints.length > 1 && (
                  <polyline
                    fill="none"
                    stroke={CHART_COLORS.rose}
                    strokeWidth="2.5"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    points={polylinePoints}
                  />
                )}

                {trendPoints.map((pt) => {
                  const isActive = activePoint?.idx === pt.idx;
                  return (
                    <g
                      key={pt.idx}
                      className="cursor-pointer"
                      onMouseEnter={() => setHoveredPointIdx(pt.idx)}
                      onMouseLeave={() => setHoveredPointIdx(null)}
                    >
                      <circle cx={pt.x} cy={pt.y} r="10" fill="transparent" />
                      <circle
                        cx={pt.x}
                        cy={pt.y}
                        r={isActive ? 5.5 : 3.5}
                        fill={isActive ? CHART_COLORS.rose : "#FFFFFF"}
                        stroke={CHART_COLORS.rose}
                        strokeWidth="2.2"
                      />
                    </g>
                  );
                })}
              </svg>
            </div>

            {activePoint && (
              <div className="mt-2 pt-2.5 border-t border-[var(--border-color)] flex items-center justify-between gap-3 text-xs">
                <span className="text-[var(--text-secondary)] truncate">
                  <strong className="text-[var(--text-primary)] mr-1.5">
                    {activePoint.dateLabel}:
                  </strong>
                  {activePoint.sentence || `#${activePoint.idx + 1}`}
                </span>
                <span className="font-mono-ipa font-extrabold text-[var(--accent-primary)] shrink-0">
                  {Math.round(activePoint.score)}%
                </span>
              </div>
            )}
          </div>
        )}
      </div>

      {/* CHART 2: 7-Day Speaking Activity vs Daily Goal (3 cols) */}
      <div className="lg:col-span-3 editorial-card rounded-2xl p-5 flex flex-col justify-between">
        <div className="mb-3">
          <div className="flex items-center justify-between gap-2 mb-1">
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 rounded-lg bg-[var(--accent-soft)] border border-[var(--accent-border)] text-[var(--accent-primary)] flex items-center justify-center shrink-0">
                <BarChart3 className="w-4 h-4" />
              </div>
              <h3 className="text-sm font-bold text-[var(--text-primary)]">
                {t("account.charts.weeklyTitle")}
              </h3>
            </div>
          </div>
          <p className="text-xs text-[var(--text-muted)]">
            {t("account.charts.weeklySubtitle", { goal: dailyGoal })}
          </p>
        </div>

        <div className="relative pt-2">
          {/* Daily Goal Dashed Indicator */}
          {(() => {
            const goalPct = Math.min(100, Math.round(((dailyGoal || 10) / maxWeeklyVal) * 100));
            return (
              <div className="relative h-36 flex items-end justify-between gap-2 px-1">
                <div
                  className="absolute left-0 right-0 border-t border-dashed border-[var(--banner-border)]/70 pointer-events-none"
                  style={{ bottom: `${goalPct * 0.8 + 16}%` }}
                />
                {weeklyBars.map((bar) => {
                  const barPct = bar.count > 0 ? Math.max(12, Math.round((bar.count / maxWeeklyVal) * 100)) : 6;
                  return (
                    <div
                      key={bar.key}
                      className="flex-1 flex flex-col items-center justify-end h-full group"
                      title={`${bar.label}: ${bar.count}`}
                    >
                      <span className="text-[10px] font-mono-ipa font-bold text-[var(--text-secondary)] mb-1">
                        {bar.count > 0 ? bar.count : ""}
                      </span>
                      <div className="w-full max-w-[24px] h-24 rounded-md bg-[var(--surface-bg-muted)] flex items-end overflow-hidden">
                        <div
                          className="w-full rounded-md transition-all duration-300"
                          style={{
                            height: `${barPct}%`,
                            backgroundColor: bar.isToday
                              ? CHART_COLORS.rose
                              : bar.count > 0
                              ? CHART_COLORS.coral
                              : "transparent",
                          }}
                        />
                      </div>
                      <span
                        className={`mt-1.5 text-[10px] font-semibold ${
                          bar.isToday
                            ? "text-[var(--accent-primary)] font-bold"
                            : "text-[var(--text-muted)]"
                        }`}
                      >
                        {bar.label}
                      </span>
                    </div>
                  );
                })}
              </div>
            );
          })()}
        </div>

        <div className="mt-3 pt-2.5 border-t border-[var(--border-color)] flex items-center justify-between text-xs">
          <span className="font-semibold text-[var(--text-secondary)]">
            {t("account.charts.todayTotal", { count: todayCount })}
          </span>
          <span className="font-mono-ipa font-bold text-[var(--accent-primary)]">
            {Math.min(100, Math.round((todayCount / Math.max(1, dailyGoal)) * 100))}%
          </span>
        </div>
      </div>

      {/* CHART 3: Accuracy Tier Donut & Deck Progress (3 cols) */}
      <div className="lg:col-span-3 editorial-card rounded-2xl p-5 flex flex-col justify-between">
        <div className="mb-3">
          <div className="flex items-center gap-2 mb-1">
            <div className="w-8 h-8 rounded-lg bg-[var(--accent-soft)] border border-[var(--accent-border)] text-[var(--accent-primary)] flex items-center justify-center shrink-0">
              <PieChart className="w-4 h-4" />
            </div>
            <h3 className="text-sm font-bold text-[var(--text-primary)]">
              {t("account.charts.accuracyTitle")}
            </h3>
          </div>
          <p className="text-xs text-[var(--text-muted)]">
            {t("account.charts.accuracySubtitle")}
          </p>
        </div>

        <div className="flex items-center gap-4 my-1">
          <div className="relative w-24 h-24 shrink-0">
            <svg viewBox="0 0 108 108" className="w-full h-full -rotate-90">
              <circle
                cx="54"
                cy="54"
                r={radius}
                fill="none"
                stroke="currentColor"
                strokeWidth="12"
                className="text-[var(--surface-bg-muted)]"
              />
              {donutSegments.map((seg) => (
                <circle
                  key={seg.key}
                  cx="54"
                  cy="54"
                  r={radius}
                  fill="none"
                  stroke={seg.color}
                  strokeWidth="12"
                  strokeDasharray={seg.dashArray}
                  strokeDashoffset={seg.dashOffset}
                  strokeLinecap="butt"
                />
              ))}
            </svg>
            <div className="absolute inset-0 flex flex-col items-center justify-center">
              <span className="font-mono-ipa text-base font-extrabold text-[var(--text-primary)]">
                {tierStats.overallAvg}%
              </span>
            </div>
          </div>

          <div className="flex-1 space-y-2 min-w-0">
            {tierStats.tiers.map((tier) => (
              <div key={tier.key} className="flex items-center justify-between gap-2 text-xs">
                <span className="flex items-center gap-1.5 text-[var(--text-secondary)] truncate">
                  <span
                    className="w-2.5 h-2.5 rounded-full shrink-0"
                    style={{ backgroundColor: tier.color }}
                  />
                  <span className="truncate">{tier.label}</span>
                </span>
                <span className="font-mono-ipa font-bold text-[var(--text-primary)] shrink-0">
                  {tier.count}
                </span>
              </div>
            ))}
          </div>
        </div>

        <div className="mt-3 pt-2.5 border-t border-[var(--border-color)] flex items-center justify-between gap-2 text-xs">
          <span className="inline-flex items-center gap-1.5 font-semibold text-[var(--text-secondary)]">
            <BookMarked className="w-3.5 h-3.5 text-[var(--accent-primary)]" />
            {t("account.charts.deckGoalTitle")}
          </span>
          <span className="font-mono-ipa font-bold text-[var(--text-primary)]">
            {t("account.charts.goalProgress", { count: savedWords.length })}
          </span>
        </div>
      </div>
    </div>
  );
}

