"use client";

import clsx from "clsx";
import Link from "next/link";
import { AlertTriangle, ChevronLeft, Clock3, Loader2, Medal, Trophy } from "lucide-react";
import { useEffect, useState } from "react";
import { api, type RankingEntry } from "@/src/lib/api";
import { EmptyFile, MysteryHeader, MysteryShell } from "./MysteryUI";

function formatClock(totalSeconds: number) {
  const safeSeconds = Math.max(0, Math.floor(totalSeconds));
  const hours = Math.floor(safeSeconds / 3600);
  const minutes = Math.floor((safeSeconds % 3600) / 60);
  const seconds = safeSeconds % 60;

  return [hours, minutes, seconds].map((value) => String(value).padStart(2, "0")).join(":");
}

function formatSubmittedAt(value: string) {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;

  return new Intl.DateTimeFormat("ko-KR", {
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit"
  }).format(date);
}

export function RankingBoard({ slug }: { slug: string }) {
  const [rankings, setRankings] = useState<RankingEntry[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    api
      .getRanking(slug)
      .then((response) => setRankings(response.rankings ?? []))
      .catch((caught: unknown) =>
        setError(caught instanceof Error ? caught.message : "랭킹을 불러오지 못했습니다.")
      )
      .finally(() => setLoading(false));
  }, [slug]);

  return (
    <MysteryShell>
      <MysteryHeader rankingHref={`/cases/${slug}/ranking`} />

      <Link
        href={`/cases/${slug}`}
        className="mystery-focus mb-4 inline-flex min-h-11 items-center gap-2 border border-casefile-line bg-black/28 px-3 py-2 text-sm font-bold text-casefile-muted transition hover:border-casefile-blood hover:text-casefile-text"
      >
        <ChevronLeft aria-hidden className="h-4 w-4" />
        사건으로 돌아가기
      </Link>

      <section className="ranking-hero-board overflow-hidden border border-casefile-line shadow-evidence">
        <div className="evidence-tape h-1.5 w-full" />
        <div className="px-5 py-10 sm:px-8 sm:py-14">
          <p className="inline-flex border border-casefile-blood/70 bg-black/58 px-3 py-1 text-[11px] font-black uppercase tracking-[0.26em] text-casefile-paper">
            Detective Leaderboard
          </p>
          <h1 className="mt-4 text-balance text-4xl font-black leading-tight text-casefile-text sm:text-6xl">
            실시간 추리 랭킹
          </h1>
          <p className="mt-4 max-w-2xl text-base leading-8 text-casefile-muted">
            가장 빠르게 진실에 도달한 탐정들
          </p>
        </div>
      </section>

      {loading ? (
        <div className="mt-5 flex items-center gap-2 border border-casefile-line bg-black/35 p-4 text-sm text-casefile-muted">
          <Loader2 aria-hidden className="h-4 w-4 animate-spin text-casefile-paper" />
          랭킹 기록을 확인하는 중입니다.
        </div>
      ) : null}

      {error ? (
        <div className="mt-5 flex gap-3 border border-casefile-blood bg-casefile-deep/20 p-4 text-sm leading-6 text-red-100">
          <AlertTriangle aria-hidden className="mt-0.5 h-4 w-4 shrink-0" />
          {error}
        </div>
      ) : null}

      <section className="mt-5 border border-casefile-line bg-casefile-panel/88 shadow-evidence">
        <div className="flex flex-col gap-2 border-b border-casefile-line bg-black/24 px-4 py-4 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <p className="text-[11px] font-black uppercase tracking-[0.26em] text-casefile-amber">
              Correct Submissions Only
            </p>
            <h2 className="mt-1 text-2xl font-black text-casefile-text">수사 기록표</h2>
          </div>
          <span className="text-sm text-casefile-muted">정답 · 첫 제출 · 빠른 시간순</span>
        </div>

        {rankings.length > 0 ? (
          <ol className="divide-y divide-casefile-line">
            {rankings.map((entry) => {
              const topThree = entry.rank <= 3;

              return (
                <li
                  key={`${entry.rank}-${entry.nickname}-${entry.submittedAt}`}
                  className={clsx(
                    "grid grid-cols-[52px_minmax(0,1fr)] gap-3 px-4 py-4 sm:grid-cols-[64px_minmax(0,1fr)_160px_120px] sm:items-center",
                    entry.rank === 1
                      ? "bg-casefile-deep/32"
                      : topThree
                        ? "bg-casefile-blood/10"
                        : "bg-black/16"
                  )}
                >
                  <div
                    className={clsx(
                      "flex h-12 w-12 items-center justify-center border text-sm font-black",
                      topThree
                        ? "border-casefile-blood bg-casefile-deep/45 text-casefile-paper shadow-redglow"
                        : "border-casefile-line bg-black/36 text-casefile-muted"
                    )}
                  >
                    {entry.rank <= 3 ? <Medal aria-hidden className="h-5 w-5" /> : entry.rank}
                  </div>

                  <div className="min-w-0">
                    <div className="flex items-center gap-2">
                      {entry.rank === 1 ? (
                        <Trophy aria-hidden className="h-4 w-4 shrink-0 text-casefile-paper" />
                      ) : null}
                      <p className="truncate text-lg font-black text-casefile-text">{entry.nickname}</p>
                    </div>
                    <p className="mt-1 text-xs text-casefile-muted">
                      제출 시각 {formatSubmittedAt(entry.submittedAt)}
                    </p>
                  </div>

                  <div className="col-start-2 flex items-center gap-2 text-lg font-black text-casefile-paper sm:col-start-auto">
                    <Clock3 aria-hidden className="h-4 w-4 text-casefile-blood" />
                    {formatClock(entry.elapsedSeconds)}
                  </div>

                  <div className="col-start-2 text-sm font-bold text-casefile-muted sm:col-start-auto sm:text-right">
                    힌트 {entry.usedHintCount}회
                  </div>
                </li>
              );
            })}
          </ol>
        ) : (
          !loading && <EmptyFile message="아직 정답자가 없습니다" />
        )}
      </section>
    </MysteryShell>
  );
}
