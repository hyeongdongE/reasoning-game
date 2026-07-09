"use client";

import { AlertTriangle, Archive, Eye, Loader2, TimerReset } from "lucide-react";
import { useEffect, useMemo, useState } from "react";
import { api, type CaseListItem } from "@/src/lib/api";
import {
  CaseFileCard,
  EvidencePanel,
  MysteryButton,
  MysteryHeader,
  MysteryShell
} from "./MysteryUI";

export function CaseList() {
  const [cases, setCases] = useState<CaseListItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    api
      .getCases()
      .then(setCases)
      .catch((caught: unknown) =>
        setError(caught instanceof Error ? caught.message : "사건 목록을 불러오지 못했습니다.")
      )
      .finally(() => setLoading(false));
  }, []);

  const firstCase = cases[0];
  const firstCaseHref = firstCase ? `/cases/${firstCase.slug}` : "/";
  const firstRankingHref = firstCase ? `/cases/${firstCase.slug}/ranking` : "/cases/case-001/ranking";

  const steps = useMemo(
    () => [
      {
        title: "사건 확인",
        description: "사건 이미지와 개요를 열람하고 기록의 빈틈을 찾습니다.",
        icon: <Archive aria-hidden className="h-5 w-5" />
      },
      {
        title: "단서 분석",
        description: "용의자 진술과 공개 단서를 대조해 모순을 좁힙니다.",
        icon: <Eye aria-hidden className="h-5 w-5" />
      },
      {
        title: "정답 제출",
        description: "범인, 방법, 동기, 결정적 증거를 선택해 순위에 도전합니다.",
        icon: <TimerReset aria-hidden className="h-5 w-5" />
      }
    ],
    []
  );

  return (
    <MysteryShell>
      <MysteryHeader rankingHref={firstRankingHref} />

      <section className="home-hero-board relative overflow-hidden border border-casefile-line shadow-evidence">
        <div className="absolute inset-x-0 top-0 h-1 bg-casefile-blood" />
        <div className="grid min-h-[520px] items-end px-5 py-8 sm:min-h-[560px] sm:px-8 lg:px-10">
          <div className="max-w-3xl">
            <p className="inline-flex border border-casefile-blood/70 bg-black/55 px-3 py-1 text-[11px] font-black uppercase tracking-[0.26em] text-casefile-paper">
              MIDNIGHT INVESTIGATION FILE
            </p>
            <h1 className="mt-5 text-balance text-4xl font-black leading-tight text-casefile-text sm:text-6xl">
              AI가 만든 미스터리 사건을
              <br />
              가장 빨리 해결하세요.
            </h1>
            <p className="mt-5 max-w-2xl text-base leading-8 text-casefile-muted sm:text-lg">
              사건 이미지와 공개 단서를 분석하고, 범인 · 방법 · 동기 · 결정적 증거를
              맞혀 랭킹에 오르세요.
            </p>
            <div className="mt-7 flex flex-col gap-3 sm:flex-row">
              <MysteryButton href={firstCaseHref}>사건 시작하기</MysteryButton>
              <MysteryButton href={firstRankingHref} variant="secondary">
                현재 랭킹 보기
              </MysteryButton>
            </div>
          </div>
        </div>
      </section>

      {loading ? (
        <div className="mt-5 flex items-center gap-2 border border-casefile-line bg-black/35 p-4 text-sm text-casefile-muted">
          <Loader2 aria-hidden className="h-4 w-4 animate-spin text-casefile-paper" />
          사건 기록실을 확인하는 중입니다.
        </div>
      ) : null}

      {error ? (
        <div className="mt-5 flex gap-3 border border-casefile-blood bg-casefile-deep/20 p-4 text-sm leading-6 text-red-100">
          <AlertTriangle aria-hidden className="mt-0.5 h-4 w-4 shrink-0" />
          {error}
        </div>
      ) : null}

      <div className="mt-5 grid gap-5 lg:grid-cols-[minmax(0,1.35fr)_minmax(320px,0.65fr)]">
        <EvidencePanel
          title="사건 기록실"
          kicker="Open Case Archive"
          action={
            <span className="border border-casefile-blood/50 bg-casefile-deep/20 px-3 py-1.5 text-xs font-black text-casefile-paper">
              첫 제출만 랭킹에 기록됩니다
            </span>
          }
        >
          <p className="mb-4 text-sm leading-7 text-casefile-muted">
            공개된 사건 파일을 열고, 가장 빠르게 진실에 도달하세요.
          </p>
          <div className="grid gap-4 md:grid-cols-2">
            {cases.map((caseFile) => (
              <CaseFileCard key={caseFile.slug} caseFile={caseFile} />
            ))}
          </div>
        </EvidencePanel>

        <EvidencePanel title="진행 방식" kicker="How To Investigate">
          <div className="grid gap-3">
            {steps.map((step, index) => (
              <article
                key={step.title}
                className="border border-casefile-line bg-black/26 p-4 transition hover:border-casefile-blood/70"
              >
                <div className="flex items-start gap-3">
                  <span className="flex h-10 w-10 shrink-0 items-center justify-center border border-casefile-blood/60 bg-casefile-deep/25 text-casefile-paper">
                    {step.icon}
                  </span>
                  <div>
                    <p className="text-[11px] font-black uppercase tracking-[0.24em] text-casefile-amber">
                      STEP {String(index + 1).padStart(2, "0")}
                    </p>
                    <h3 className="mt-1 text-lg font-black text-casefile-text">{step.title}</h3>
                    <p className="mt-2 text-sm leading-6 text-casefile-muted">{step.description}</p>
                  </div>
                </div>
              </article>
            ))}
          </div>
          <div className="mt-4 border border-casefile-blood/50 bg-casefile-deep/20 p-4 text-sm leading-6 text-casefile-paper">
            닉네임만 입력하면 참여할 수 있습니다. 같은 사건에서는 같은 브라우저의 첫 정답
            제출만 순위에 반영됩니다.
          </div>
        </EvidencePanel>
      </div>
    </MysteryShell>
  );
}
