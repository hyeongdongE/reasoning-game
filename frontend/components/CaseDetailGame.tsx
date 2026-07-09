"use client";

import clsx from "clsx";
import Link from "next/link";
import { useEffect, useMemo, useState, type ReactNode } from "react";
import {
  AlertTriangle,
  BadgeCheck,
  ChevronLeft,
  Clock3,
  Fingerprint,
  Gavel,
  Loader2,
  ShieldAlert,
  UserRoundSearch,
  X
} from "lucide-react";
import {
  api,
  type AnswerCategory,
  type CaseDetail,
  type SubmitResponse
} from "@/src/lib/api";
import { formatElapsed } from "@/lib/format";
import {
  AnswerPanel,
  CaseImageCarousel,
  EvidencePanel,
  MysteryButton,
  MysteryHeader,
  MysteryShell
} from "./MysteryUI";

const STORAGE_TOKEN_KEY = "reasoning-game.playerToken";
const STORAGE_NAME_KEY = "reasoning-game.nickname";

const categoryLabels: Record<AnswerCategory, string> = {
  culprit: "범인",
  method: "범행 방법",
  motive: "동기",
  evidence: "결정적 증거"
};

const categoryIcons: Record<AnswerCategory, ReactNode> = {
  culprit: <Fingerprint aria-hidden className="h-4 w-4" />,
  method: <ShieldAlert aria-hidden className="h-4 w-4" />,
  motive: <Gavel aria-hidden className="h-4 w-4" />,
  evidence: <BadgeCheck aria-hidden className="h-4 w-4" />
};

const categories: AnswerCategory[] = ["culprit", "method", "motive", "evidence"];

function getOrCreatePlayerToken() {
  const saved = window.localStorage.getItem(STORAGE_TOKEN_KEY);
  if (saved) return saved;

  const token = crypto.randomUUID();
  window.localStorage.setItem(STORAGE_TOKEN_KEY, token);
  return token;
}

function cleanNickname(value: string) {
  return value.trim().replace(/\s+/g, " ").slice(0, 12);
}

function getCaseCode(slug: string) {
  const match = slug.match(/(\d+)/);
  return match ? `CASE ${match[1].padStart(3, "0")}` : slug.toUpperCase();
}

export function CaseDetailGame({ slug }: { slug: string }) {
  const [caseFile, setCaseFile] = useState<CaseDetail | null>(null);
  const [playerToken, setPlayerToken] = useState("");
  const [nickname, setNickname] = useState("");
  const [startedAt, setStartedAt] = useState<string | null>(null);
  const [now, setNow] = useState(Date.now());
  const [answers, setAnswers] = useState<Partial<Record<AnswerCategory, number>>>({});
  const [submitResult, setSubmitResult] = useState<SubmitResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [starting, setStarting] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    setPlayerToken(getOrCreatePlayerToken());
    setNickname(window.localStorage.getItem(STORAGE_NAME_KEY) ?? "");
  }, []);

  useEffect(() => {
    const interval = window.setInterval(() => setNow(Date.now()), 1000);
    return () => window.clearInterval(interval);
  }, []);

  useEffect(() => {
    api
      .getCase(slug)
      .then(setCaseFile)
      .catch((caught: unknown) =>
        setError(caught instanceof Error ? caught.message : "사건 파일을 불러오지 못했습니다.")
      )
      .finally(() => setLoading(false));
  }, [slug]);

  const elapsedMs = useMemo(() => {
    if (!startedAt) return 0;
    return Math.max(0, now - new Date(startedAt).getTime());
  }, [now, startedAt]);

  const allSelected = categories.every((category) => answers[category]);

  async function startCase() {
    const cleanName = cleanNickname(nickname);
    setError("");

    if (cleanName.length < 2) {
      setError("닉네임은 2자 이상 12자 이하로 입력해 주세요.");
      return;
    }

    setStarting(true);
    try {
      const started = await api.startCase(slug, {
        playerToken,
        nickname: cleanName
      });
      window.localStorage.setItem(STORAGE_NAME_KEY, cleanName);
      setNickname(started.nickname);
      setStartedAt(started.startedAt);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "추리를 시작하지 못했습니다.");
    } finally {
      setStarting(false);
    }
  }

  async function submitCase() {
    const cleanName = cleanNickname(nickname);
    setError("");

    if (!startedAt) {
      setError("닉네임을 입력하고 추리를 시작해 주세요.");
      return;
    }

    if (!allSelected) {
      setError("범인, 방법, 동기, 증거를 모두 선택해 주세요.");
      return;
    }

    setSubmitting(true);
    try {
      const result = await api.submitCase(slug, {
        playerToken,
        nickname: cleanName,
        culpritOptionId: answers.culprit!,
        methodOptionId: answers.method!,
        motiveOptionId: answers.motive!,
        evidenceOptionId: answers.evidence!,
        usedHintCount: 0
      });
      setSubmitResult(result);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "제출에 실패했습니다.");
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) {
    return (
      <MysteryShell>
        <MysteryHeader rankingHref={`/cases/${slug}/ranking`} />
        <div className="flex min-h-[420px] items-center justify-center">
          <div className="flex items-center gap-2 border border-casefile-line bg-casefile-panel px-5 py-4 text-sm text-casefile-muted shadow-evidence">
            <Loader2 aria-hidden className="h-4 w-4 animate-spin text-casefile-paper" />
            사건 파일을 불러오는 중입니다.
          </div>
        </div>
      </MysteryShell>
    );
  }

  if (!caseFile) {
    return (
      <MysteryShell>
        <MysteryHeader rankingHref={`/cases/${slug}/ranking`} />
        <div className="flex min-h-[420px] items-center justify-center">
          <div className="max-w-sm border border-casefile-blood bg-casefile-deep/20 p-5 text-sm leading-6 text-red-100">
            {error || "사건 파일을 찾을 수 없습니다."}
          </div>
        </div>
      </MysteryShell>
    );
  }

  const caseInfo = caseFile.caseInfo;
  const progress = ["사건 확인", "단서 분석", "정답 제출", "랭킹 확인"];

  return (
    <MysteryShell>
      <MysteryHeader rankingHref={`/cases/${slug}/ranking`} />

      <Link
        href="/"
        className="mystery-focus mb-4 inline-flex min-h-11 items-center gap-2 border border-casefile-line bg-black/28 px-3 py-2 text-sm font-bold text-casefile-muted transition hover:border-casefile-blood hover:text-casefile-text"
      >
        <ChevronLeft aria-hidden className="h-4 w-4" />
        사건 기록실
      </Link>

      <section className="panel-texture overflow-hidden border border-casefile-line shadow-evidence">
        <div className="evidence-tape h-1.5 w-full" />
        <div className="p-5 sm:p-7">
          <p className="text-[11px] font-black uppercase tracking-[0.28em] text-casefile-amber">
            {getCaseCode(caseInfo.slug)}
          </p>
          <h1 className="mt-3 text-balance text-4xl font-black leading-tight text-casefile-text sm:text-6xl">
            {caseInfo.title}
          </h1>
          <div className="mt-5 flex flex-wrap gap-2 text-sm font-bold text-casefile-muted">
            <span className="border border-casefile-line bg-black/30 px-3 py-2">
              난이도 {caseInfo.difficulty}
            </span>
            <span className="border border-casefile-line bg-black/30 px-3 py-2">
              용의자 {caseInfo.suspectCount}명
            </span>
            <span className="border border-casefile-line bg-black/30 px-3 py-2">
              공개 단서 {caseInfo.clueCount}개
            </span>
            <span className="border border-casefile-blood/60 bg-casefile-deep/20 px-3 py-2 text-casefile-paper">
              {caseInfo.status}
            </span>
          </div>
        </div>
      </section>

      <div className="mt-5">
        <CaseImageCarousel images={caseFile.images} />
      </div>

      <div className="mt-5 grid gap-2 sm:grid-cols-4">
        {progress.map((step, index) => (
          <div
            key={step}
            className="border border-casefile-line bg-casefile-panel/80 px-3 py-3 text-sm font-black text-casefile-text"
          >
            <span className="mr-2 text-casefile-blood">{String(index + 1).padStart(2, "0")}</span>
            {step}
          </div>
        ))}
      </div>

      <div className="mt-5 grid gap-5 lg:grid-cols-[minmax(0,1fr)_360px]">
        <div className="grid gap-5">
          <EvidencePanel title="사건 개요" kicker="Case Summary">
            <p className="text-base leading-8 text-casefile-muted">{caseInfo.summary}</p>
          </EvidencePanel>

          <EvidencePanel
            title="용의자 진술"
            kicker="Suspect Dossier"
            action={<UserRoundSearch aria-hidden className="h-7 w-7 text-casefile-blood" />}
          >
            <div className="grid gap-3 md:grid-cols-2">
              {caseFile.suspects.map((suspect, index) => (
                <article
                  key={suspect.id}
                  className="relative border border-casefile-line bg-black/24 p-4 transition hover:border-casefile-blood/70"
                >
                  <span className="absolute left-0 top-4 bg-casefile-blood px-2 py-1 text-[11px] font-black text-white">
                    S-{String(index + 1).padStart(2, "0")}
                  </span>
                  <div className="pl-12">
                    <h3 className="text-xl font-black text-casefile-text">{suspect.name}</h3>
                    <p className="mt-1 text-xs font-bold text-casefile-amber">{suspect.role}</p>
                  </div>
                  <p className="mt-4 text-sm leading-7 text-casefile-muted">{suspect.description}</p>
                  <p className="mt-4 border-l-2 border-casefile-blood bg-casefile-deep/12 pl-3 text-sm leading-7 text-casefile-paper">
                    {suspect.firstStatement}
                  </p>
                  <p className="mt-3 text-xs leading-6 text-casefile-muted">
                    의심 지점: {suspect.suspiciousPoint}
                  </p>
                </article>
              ))}
            </div>
          </EvidencePanel>

          <EvidencePanel title="공개 단서" kicker="Public Evidence">
            <ul className="grid gap-3">
              {caseFile.clues.map((clue) => (
                <li
                  key={clue.id}
                  className="border border-casefile-line bg-black/24 p-4 text-sm leading-7 text-casefile-muted transition hover:border-casefile-blood/70"
                >
                  <div className="flex items-start gap-3">
                    <span className="mt-0.5 border border-casefile-blood/60 bg-casefile-deep/20 px-2 py-1 text-xs font-black text-casefile-paper">
                      CLUE {String(clue.sortOrder).padStart(2, "0")}
                    </span>
                    <div>
                      <strong className="text-base text-casefile-text">{clue.title}</strong>
                      <span className="mt-1 block">{clue.description}</span>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          </EvidencePanel>
        </div>

        <aside className="lg:sticky lg:top-5 lg:self-start">
          <AnswerPanel>
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className="text-[11px] font-black uppercase tracking-[0.26em] text-casefile-amber">
                  Detective Entry
                </p>
                <h2 className="mt-1 text-2xl font-black text-casefile-text">정답 제출</h2>
              </div>
              <div className="flex items-center gap-2 border border-casefile-line bg-black/35 px-3 py-2 text-sm font-black text-casefile-paper">
                <Clock3 aria-hidden className="h-4 w-4 text-casefile-blood" />
                {formatElapsed(elapsedMs)}
              </div>
            </div>

            <label className="mt-5 block text-sm font-bold text-casefile-text">
              닉네임
              <input
                value={nickname}
                onChange={(event) => setNickname(event.target.value)}
                maxLength={12}
                placeholder="예: 밤의탐정"
                className="mystery-input mt-2 w-full px-3 py-3"
              />
            </label>

            <MysteryButton
              onClick={startCase}
              disabled={starting || !playerToken}
              variant="secondary"
              className="mt-3 w-full"
            >
              {starting ? <Loader2 aria-hidden className="h-4 w-4 animate-spin" /> : null}
              추리 시작
            </MysteryButton>

            <p className="mt-3 border border-casefile-blood/40 bg-casefile-deep/18 p-3 text-xs leading-6 text-casefile-paper">
              첫 제출만 랭킹에 반영됩니다. 오답일 경우 정답은 공개되지 않습니다.
            </p>

            {startedAt ? (
              <p className="mt-3 text-xs leading-5 text-casefile-muted">
                서버에 시작 시간이 기록되었습니다. 이 시간 기준으로 풀이 시간이 계산됩니다.
              </p>
            ) : null}

            {error ? (
              <div className="mt-4 flex gap-2 border border-casefile-blood bg-casefile-deep/28 p-3 text-sm leading-6 text-red-100">
                <AlertTriangle aria-hidden className="mt-0.5 h-4 w-4 shrink-0" />
                {error}
              </div>
            ) : null}

            <div className="mt-5 grid gap-4">
              {categories.map((category) => (
                <fieldset key={category} className="border border-casefile-line bg-black/22 p-3">
                  <legend className="flex items-center gap-2 px-1 text-sm font-black text-casefile-paper">
                    <span className="text-casefile-blood">{categoryIcons[category]}</span>
                    {categoryLabels[category]}
                  </legend>
                  <div className="mt-3 grid gap-2">
                    {(caseFile.answerOptions[category] ?? []).map((option) => {
                      const selected = answers[category] === option.id;

                      return (
                        <button
                          key={option.id}
                          type="button"
                          onClick={() =>
                            setAnswers((current) => ({
                              ...current,
                              [category]: option.id
                            }))
                          }
                          className={clsx(
                            "mystery-focus min-h-11 border p-3 text-left text-sm leading-6 transition",
                            selected
                              ? "border-casefile-blood bg-casefile-deep/45 text-casefile-text shadow-redglow"
                              : "border-casefile-line bg-casefile-panel/55 text-casefile-muted hover:border-casefile-blood/70 hover:text-casefile-text"
                          )}
                        >
                          {option.label}
                        </button>
                      );
                    })}
                  </div>
                </fieldset>
              ))}
            </div>

            <MysteryButton
              onClick={submitCase}
              disabled={submitting || !startedAt}
              className="mt-5 w-full"
            >
              {submitting ? <Loader2 aria-hidden className="h-5 w-5 animate-spin" /> : null}
              정답 제출
            </MysteryButton>
          </AnswerPanel>
        </aside>
      </div>

      {submitResult ? (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/82 px-4 backdrop-blur-sm">
          <div className="answer-panel-bg w-full max-w-md border border-casefile-blood/60 p-5 shadow-redglow">
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className="text-[11px] font-black uppercase tracking-[0.26em] text-casefile-amber">
                  Investigation Report
                </p>
                <h2 className="mt-2 text-3xl font-black text-casefile-text">
                  {submitResult.isCorrect ? "정답" : "오답"}
                </h2>
              </div>
              <button
                type="button"
                onClick={() => setSubmitResult(null)}
                className="mystery-focus border border-casefile-line bg-black/28 p-2 text-casefile-muted hover:border-casefile-blood hover:text-casefile-text"
                aria-label="결과 닫기"
              >
                <X aria-hidden className="h-5 w-5" />
              </button>
            </div>
            <p className="mt-4 text-sm leading-7 text-casefile-muted">{submitResult.message}</p>
            <div className="mt-4 grid gap-2 border border-casefile-line bg-black/25 p-3 text-sm text-casefile-muted">
              <span>풀이 시간: {formatElapsed(submitResult.elapsedSeconds * 1000)}</span>
              <span>랭킹 반영: {submitResult.isRanked ? "반영됨" : "이미 기록된 제출이 있어 제외됨"}</span>
            </div>
            <div className="mt-5 flex flex-col gap-2 sm:flex-row">
              {submitResult.isCorrect ? (
                <MysteryButton href={`/cases/${slug}/ranking`} className="flex-1">
                  랭킹 보기
                </MysteryButton>
              ) : null}
              <MysteryButton
                onClick={() => setSubmitResult(null)}
                variant="ghost"
                className="flex-1"
              >
                계속 조사
              </MysteryButton>
            </div>
          </div>
        </div>
      ) : null}
    </MysteryShell>
  );
}
