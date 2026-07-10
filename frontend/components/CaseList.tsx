"use client";

import { AlertTriangle, Archive, Database, Loader2, TimerReset } from "lucide-react";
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
        description: "사건 개요와 용의자 목록을 확인하고 수사 방향을 정합니다.",
        icon: <Archive aria-hidden className="h-5 w-5" />
      },
      {
        title: "기록 조회",
        description: "수사 기록관에게 직접 질문해 진술, CCTV, 출입 기록을 확보합니다.",
        icon: <Database aria-hidden className="h-5 w-5" />
      },
      {
        title: "정답 제출",
        description: "확보한 자료를 바탕으로 범인명과 범행 동기를 제출합니다.",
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
              수사 기록을 직접 조회해
              <br />
              사건의 답에 도달하세요.
            </h1>
            <p className="mt-5 max-w-2xl text-base leading-8 text-casefile-muted sm:text-lg">
              사건 개요와 용의자만 먼저 공개됩니다. 필요한 자료는 기록관에게 질문해 확보하고,
              범인명과 범행 동기를 추리해 랭킹에 도전하세요.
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
            사건 파일을 열고 질문 조사형 수사를 시작하세요.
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
            기록관은 판단하지 않습니다. 유저가 직접 자료를 모으고 해석해야 하며, 같은 사건에서는
            첫 정답 제출만 순위에 반영됩니다.
          </div>
        </EvidencePanel>
      </div>
    </MysteryShell>
  );
}
