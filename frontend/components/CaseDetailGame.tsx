"use client";

import clsx from "clsx";
import Link from "next/link";
import { useEffect, useMemo, useState } from "react";
import {
  AlertTriangle,
  ChevronLeft,
  Clock3,
  Database,
  FileSearch,
  FileText,
  Loader2,
  Search,
  Send,
  UserRoundSearch,
  X
} from "lucide-react";
import {
  ApiError,
  api,
  type AskMatchedItem,
  type AskQuestionResponse,
  type CaseDetail,
  type RankingEntry,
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
const DEFAULT_QUESTION_LIMIT = 10;

const answerFields: Array<{
  key: "culpritText" | "motiveText";
  label: string;
  placeholder: string;
  help: string;
  maxLength: number;
}> = [
  {
    key: "culpritText",
    label: "범인명",
    placeholder: "예: 인물 이름",
    help: "범인명은 정확히 입력해야 합니다.",
    maxLength: 100
  },
  {
    key: "motiveText",
    label: "범행 동기",
    placeholder: "수사 자료를 바탕으로 범행 동기를 구체적으로 작성",
    help: "수사 자료를 바탕으로 범행 동기를 구체적으로 작성하세요.",
    maxLength: 1000
  }
];

const recommendedQuestions = [
  { label: "현장 조사", question: "C-17 좌석 주변 현장 자료 보여줘" },
  { label: "피해자 정보", question: "피해자 기본 정보와 소지품 조사해줘" },
  { label: "용의자 진술", question: "용의자 진술 목록 보여줘" },
  { label: "출입 기록", question: "직원카드와 출입 기록 확인해줘" },
  { label: "CCTV 기록", question: "21시 10분 전후 CCTV 기록 보여줘" },
  { label: "알리바이 자료", question: "용의자 알리바이 자료 보여줘" }
];

type InvestigationLog = {
  id: string;
  question: string;
  response: AskQuestionResponse;
};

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

function formatClock(totalSeconds: number) {
  const safeSeconds = Math.max(0, Math.floor(totalSeconds));
  const minutes = Math.floor(safeSeconds / 60);
  const seconds = safeSeconds % 60;
  return `${String(minutes).padStart(2, "0")}분 ${String(seconds).padStart(2, "0")}초`;
}

function getQuestionErrorMessage(caught: unknown) {
  if (caught instanceof ApiError) {
    if (caught.status === 404) {
      return "세션을 찾을 수 없습니다. 닉네임을 확인하고 수사를 다시 시작해 주세요.";
    }

    if (caught.status === 429) {
      return "질문 기회를 모두 사용했습니다. 확보한 자료를 바탕으로 정답을 제출하세요.";
    }

    if (caught.status >= 500) {
      return "서버에서 조사 요청을 처리하지 못했습니다. 잠시 후 다시 시도해 주세요.";
    }

    return caught.message;
  }

  if (caught instanceof TypeError) {
    return "서버에 연결하지 못했습니다. Spring Boot API가 실행 중인지 확인해 주세요.";
  }

  return caught instanceof Error ? caught.message : "조사 요청을 처리하지 못했습니다.";
}

export function CaseDetailGame({ slug }: { slug: string }) {
  const [caseFile, setCaseFile] = useState<CaseDetail | null>(null);
  const [rankings, setRankings] = useState<RankingEntry[]>([]);
  const [playerToken, setPlayerToken] = useState("");
  const [nickname, setNickname] = useState("");
  const [startedAt, setStartedAt] = useState<string | null>(null);
  const [now, setNow] = useState(Date.now());
  const [question, setQuestion] = useState("");
  const [usedQuestionCount, setUsedQuestionCount] = useState(0);
  const [questionLimit, setQuestionLimit] = useState(DEFAULT_QUESTION_LIMIT);
  const [investigationLog, setInvestigationLog] = useState<InvestigationLog[]>([]);
  const [collectedItems, setCollectedItems] = useState<AskMatchedItem[]>([]);
  const [answers, setAnswers] = useState<Record<"culpritText" | "motiveText", string>>({
    culpritText: "",
    motiveText: ""
  });
  const [submitResult, setSubmitResult] = useState<SubmitResponse | null>(null);
  const [confirmingSubmit, setConfirmingSubmit] = useState(false);
  const [loading, setLoading] = useState(true);
  const [starting, setStarting] = useState(false);
  const [asking, setAsking] = useState(false);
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

    api
      .getRanking(slug)
      .then((response) => setRankings(response.rankings ?? []))
      .catch(() => setRankings([]));
  }, [slug]);

  const elapsedMs = useMemo(() => {
    if (!startedAt) return 0;
    return Math.max(0, now - new Date(startedAt).getTime());
  }, [now, startedAt]);

  const remainingQuestions = Math.max(0, questionLimit - usedQuestionCount);
  const questionLimitReached = Boolean(startedAt) && remainingQuestions <= 0;
  const allAnswered = answerFields.every((field) => answers[field.key].trim().length > 0);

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
      setUsedQuestionCount(started.usedQuestionCount);
      setQuestionLimit(started.questionLimit);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "수사를 시작하지 못했습니다.");
    } finally {
      setStarting(false);
    }
  }

  function mergeCollectedItems(items: AskMatchedItem[]) {
    if (items.length === 0) return;
    setCollectedItems((current) => {
      const byId = new Map(current.map((item) => [item.id, item]));
      for (const item of items) {
        byId.set(item.id, item);
      }
      return Array.from(byId.values());
    });
  }

  async function askQuestion(questionOverride?: string) {
    const cleanQuestion = (questionOverride ?? question).trim().replace(/\s+/g, " ");
    setError("");

    if (!startedAt) {
      setError("닉네임을 입력하고 수사를 시작해 주세요.");
      return;
    }

    if (cleanQuestion.length === 0) {
      setError("질문을 입력해 주세요.");
      return;
    }

    if (cleanQuestion.length > 200) {
      setError("질문은 200자 이하로 입력해 주세요.");
      return;
    }

    if (questionLimitReached) {
      setError("질문 기회를 모두 사용했습니다. 확보한 자료를 바탕으로 정답을 제출하세요.");
      return;
    }

    setAsking(true);
    try {
      const response = await api.askCaseQuestion(slug, {
        playerToken,
        nickname,
        question: cleanQuestion
      });
      setInvestigationLog((current) => [
        {
          id: `${Date.now()}-${current.length}`,
          question: cleanQuestion,
          response
        },
        ...current
      ]);
      setUsedQuestionCount(response.usedQuestionCount);
      setQuestionLimit(response.questionLimit);
      mergeCollectedItems(response.matchedItems);
      setQuestion("");
    } catch (caught) {
      setError(getQuestionErrorMessage(caught));
    } finally {
      setAsking(false);
    }
  }

  function requestSubmitCase() {
    setError("");

    if (!startedAt) {
      setError("닉네임을 입력하고 수사를 시작해 주세요.");
      return;
    }

    if (!allAnswered) {
      setError("범인명과 범행 동기를 모두 입력해 주세요.");
      return;
    }

    setConfirmingSubmit(true);
  }

  async function submitCase() {
    const cleanName = cleanNickname(nickname);
    setError("");
    setConfirmingSubmit(false);

    if (!startedAt) {
      setError("닉네임을 입력하고 수사를 시작해 주세요.");
      return;
    }

    if (!allAnswered) {
      setError("범인명과 범행 동기를 모두 입력해 주세요.");
      return;
    }

    setSubmitting(true);
    try {
      const result = await api.submitCase(slug, {
        playerToken,
        nickname: cleanName,
        culpritText: answers.culpritText,
        motiveText: answers.motiveText
      });
      setSubmitResult(result);
      setUsedQuestionCount(result.usedQuestionCount);
      api
        .getRanking(slug)
        .then((response) => setRankings(response.rankings ?? []))
        .catch(() => undefined);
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

  return (
    <MysteryShell>
      <MysteryHeader rankingHref={`/cases/${slug}/ranking`} />

      <Link
        href="/"
        className="mystery-focus mb-4 inline-flex min-h-11 items-center gap-2 border border-casefile-line bg-black/28 px-3 py-2 text-sm font-bold text-casefile-muted transition hover:border-casefile-blood hover:text-casefile-text"
      >
        <ChevronLeft aria-hidden className="h-4 w-4" />
        사건 목록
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
              조사 DB {caseInfo.clueCount}건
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

      <div className="mt-5 grid gap-5 lg:grid-cols-[minmax(0,1fr)_390px]">
        <div className="grid gap-5">
          <EvidencePanel title="사건 개요" kicker="Case Summary">
            <p className="text-base leading-8 text-casefile-muted">{caseInfo.summary}</p>
          </EvidencePanel>

          <EvidencePanel
            title="용의자 목록"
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
                </article>
              ))}
            </div>
          </EvidencePanel>

          <EvidencePanel
            title="수사 기록관에게 질문하세요"
            kicker="Investigation Desk"
            action={<Database aria-hidden className="h-7 w-7 text-casefile-blood" />}
          >
            <div className="grid gap-4">
              <div className="flex flex-col gap-3 border border-casefile-line bg-black/20 p-4">
                <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
                  <p className="text-sm leading-6 text-casefile-muted">
                    기록관은 판단하지 않습니다. 현장 자료, 진술, 기록만 확인할 수 있습니다.
                  </p>
                  <span className="shrink-0 border border-casefile-blood/60 bg-casefile-deep/24 px-3 py-2 text-sm font-black text-casefile-paper">
                    남은 질문 {remainingQuestions} / {questionLimit}
                  </span>
                </div>

                <div className="flex flex-col gap-2 sm:flex-row">
                  <textarea
                    value={question}
                    onChange={(event) => setQuestion(event.target.value)}
                    onKeyDown={(event) => {
                      if ((event.metaKey || event.ctrlKey) && event.key === "Enter") {
                        void askQuestion();
                      }
                    }}
                    disabled={!startedAt || asking || questionLimitReached}
                    maxLength={200}
                    placeholder="예: 커피머신 기록 보여줘 / 김서윤 진술 알려줘 / 21시 10분 CCTV 확인해줘"
                    className="mystery-input min-h-[94px] flex-1 px-3 py-3 text-sm leading-6"
                  />
                  <MysteryButton
                    onClick={() => askQuestion()}
                    disabled={!startedAt || asking || questionLimitReached}
                    variant="secondary"
                    className="sm:w-32"
                  >
                    {asking ? <Loader2 aria-hidden className="h-4 w-4 animate-spin" /> : <Send aria-hidden className="h-4 w-4" />}
                    질문하기
                  </MysteryButton>
                </div>

                <div className="flex flex-wrap gap-2">
                  {recommendedQuestions.map((item) => (
                    <button
                      key={item.label}
                      type="button"
                      onClick={() => setQuestion(item.question)}
                      disabled={!startedAt || asking || questionLimitReached}
                      className="mystery-focus border border-casefile-line bg-casefile-panel/70 px-3 py-2 text-xs font-bold text-casefile-muted transition hover:border-casefile-blood hover:text-casefile-text"
                    >
                      {item.label}
                    </button>
                  ))}
                </div>

                {questionLimitReached ? (
                  <p className="border border-casefile-line bg-casefile-panel/55 px-3 py-2 text-sm leading-6 text-casefile-muted">
                    질문 기회를 모두 사용했습니다. 확보한 자료를 바탕으로 정답을 제출하세요.
                  </p>
                ) : null}
              </div>

              <div className="grid gap-4 xl:grid-cols-[minmax(0,1fr)_280px]">
                <section className="border border-casefile-line bg-black/18">
                  <div className="border-b border-casefile-line px-4 py-3">
                    <p className="text-[11px] font-black uppercase tracking-[0.22em] text-casefile-amber">
                      Investigation Log
                    </p>
                    <h3 className="mt-1 text-lg font-black text-casefile-text">수사 기록 로그</h3>
                  </div>
                  <div className="grid max-h-[560px] gap-3 overflow-y-auto p-3">
                    {investigationLog.length === 0 ? (
                      <div className="flex min-h-[180px] flex-col items-center justify-center px-4 py-6 text-center">
                        <Search aria-hidden className="h-8 w-8 text-casefile-blood" />
                        <p className="mt-3 text-sm font-bold text-casefile-text">아직 질문 기록이 없습니다.</p>
                        <p className="mt-2 max-w-md text-xs leading-6 text-casefile-muted">
                          질문을 입력하면 수사 기록관의 답변이 시간순 로그로 남습니다.
                        </p>
                      </div>
                    ) : (
                      investigationLog.map((entry) => {
                        const blocked = !entry.response.consumedQuestion && entry.response.matchedItems.length === 0;

                        return (
                          <article
                            key={entry.id}
                            className={clsx(
                              "border bg-casefile-panel/45 p-4",
                              blocked ? "border-casefile-line" : "border-casefile-line"
                            )}
                          >
                            <div className="flex flex-wrap items-center justify-between gap-2">
                              <p className="text-xs font-black uppercase tracking-[0.2em] text-casefile-amber">
                                {entry.response.questionType}
                              </p>
                              <span className="text-xs font-bold text-casefile-muted">
                                {entry.response.consumedQuestion ? "질문 차감" : "질문 미차감"}
                              </span>
                            </div>
                            <p className="mt-3 border-l-2 border-casefile-blood bg-black/22 pl-3 text-sm leading-6 text-casefile-text">
                              {entry.question}
                            </p>
                            <p className="mt-3 whitespace-pre-line text-sm leading-7 text-casefile-muted">
                              {entry.response.answer}
                            </p>
                          </article>
                        );
                      })
                    )}
                  </div>
                </section>

                <section className="border border-casefile-line bg-black/18">
                  <div className="border-b border-casefile-line px-4 py-3">
                    <p className="text-[11px] font-black uppercase tracking-[0.22em] text-casefile-amber">
                      Acquired Files
                    </p>
                    <h3 className="mt-1 text-lg font-black text-casefile-text">확보한 자료 목록</h3>
                  </div>
                  <div className="flex min-h-[180px] flex-wrap content-start gap-2 p-3">
                    {collectedItems.length > 0 ? (
                      collectedItems.map((item) => (
                        <span
                          key={item.id}
                          className="inline-flex items-center gap-2 border border-casefile-line bg-casefile-panel/70 px-3 py-2 text-xs font-bold text-casefile-muted"
                        >
                          <FileText aria-hidden className="h-3.5 w-3.5 text-casefile-blood" />
                          {item.title}
                        </span>
                      ))
                    ) : (
                      <div className="flex w-full flex-col items-center justify-center py-8 text-center">
                        <FileSearch aria-hidden className="h-7 w-7 text-casefile-blood" />
                        <p className="mt-3 text-xs leading-6 text-casefile-muted">
                          조회된 조사 자료가 여기에 누적됩니다.
                        </p>
                      </div>
                    )}
                  </div>
                </section>
              </div>
            </div>
          </EvidencePanel>
        </div>

        <aside className="grid gap-5 lg:sticky lg:top-5 lg:self-start">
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
                placeholder="두 글자 이상"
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
              수사 시작
            </MysteryButton>

            <div className="mt-3 grid grid-cols-2 gap-2 text-xs font-bold text-casefile-muted">
              <span className="border border-casefile-line bg-black/24 px-3 py-2">
                질문 {usedQuestionCount}회
              </span>
              <span className="border border-casefile-line bg-black/24 px-3 py-2">
                힌트 0회
              </span>
            </div>

            {startedAt ? (
              <p className="mt-3 text-xs leading-5 text-casefile-muted">
                랭킹은 시간, 질문 수, 힌트 수, 오답 수를 기준으로 정렬됩니다.
              </p>
            ) : null}

            {error ? (
              <div className="mt-4 flex gap-2 border border-casefile-blood bg-casefile-deep/28 p-3 text-sm leading-6 text-red-100">
                <AlertTriangle aria-hidden className="mt-0.5 h-4 w-4 shrink-0" />
                {error}
              </div>
            ) : null}

            <div className="mt-5 grid gap-4">
              {answerFields.map((field) => (
                <label key={field.key} className="block text-sm font-bold text-casefile-text">
                  {field.label}
                  <span className="mt-1 block text-xs font-medium leading-5 text-casefile-muted">
                    {field.help}
                  </span>
                  <textarea
                    value={answers[field.key]}
                    onChange={(event) =>
                      setAnswers((current) => ({
                        ...current,
                        [field.key]: event.target.value
                      }))
                    }
                    maxLength={field.maxLength}
                    placeholder={field.placeholder}
                    className="mystery-input mt-2 min-h-[76px] w-full px-3 py-3 text-sm leading-6"
                  />
                </label>
              ))}
            </div>

            <MysteryButton
              onClick={requestSubmitCase}
              disabled={submitting || !startedAt}
              className="mt-5 w-full"
            >
              {submitting ? <Loader2 aria-hidden className="h-5 w-5 animate-spin" /> : null}
              제출
            </MysteryButton>
          </AnswerPanel>

          <section className="border border-casefile-line bg-casefile-panel/88 shadow-evidence">
            <div className="border-b border-casefile-line bg-black/24 px-4 py-3">
              <p className="text-[11px] font-black uppercase tracking-[0.22em] text-casefile-amber">
                Ranking Preview
              </p>
              <h2 className="mt-1 text-xl font-black text-casefile-text">랭킹 미리보기</h2>
            </div>
            <div className="grid gap-2 p-3">
              {rankings.slice(0, 3).length > 0 ? (
                rankings.slice(0, 3).map((entry) => (
                  <div
                    key={`${entry.rank}-${entry.nickname}-${entry.submittedAt}`}
                    className="grid grid-cols-[32px_minmax(0,1fr)] gap-2 border border-casefile-line bg-black/22 p-3 text-sm"
                  >
                    <span className="font-black text-casefile-paper">{entry.rank}</span>
                    <div className="min-w-0">
                      <p className="truncate font-black text-casefile-text">{entry.nickname}</p>
                      <p className="mt-1 text-xs text-casefile-muted">
                        {formatClock(entry.elapsedSeconds)} / 질문 {entry.usedQuestionCount}회 / 힌트 {entry.usedHintCount}회
                      </p>
                    </div>
                  </div>
                ))
              ) : (
                <p className="px-2 py-5 text-center text-sm leading-6 text-casefile-muted">
                  아직 랭킹 기록이 없습니다.
                </p>
              )}
              <MysteryButton href={`/cases/${slug}/ranking`} variant="ghost" className="mt-1 w-full">
                전체 랭킹 보기
              </MysteryButton>
            </div>
          </section>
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
                <h2 className="mt-2 text-3xl font-black text-casefile-text">제출 결과</h2>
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
              <span>소요 시간: {formatElapsed(submitResult.elapsedSeconds * 1000)}</span>
              <span>질문 수: {submitResult.usedQuestionCount}회</span>
              <span>범인명 판정: {submitResult.culpritCorrect ? "일치" : "불일치"}</span>
              <span>범행 동기 판정: {submitResult.motiveCorrect ? "일치" : "불일치"}</span>
              <span>랭킹 반영: {submitResult.isRanked ? "반영됨" : "반영되지 않음"}</span>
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

      {confirmingSubmit ? (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/82 px-4 backdrop-blur-sm">
          <div className="answer-panel-bg w-full max-w-sm border border-casefile-blood/60 p-5 shadow-redglow">
            <p className="text-[11px] font-black uppercase tracking-[0.26em] text-casefile-amber">
              Submit Confirmation
            </p>
            <h2 className="mt-2 text-2xl font-black text-casefile-text">제출 확인</h2>
            <p className="mt-4 text-sm leading-7 text-casefile-muted">
              첫 제출만 랭킹에 반영됩니다. 제출하시겠습니까?
            </p>
            <div className="mt-5 flex flex-col gap-2 sm:flex-row">
              <MysteryButton
                onClick={submitCase}
                disabled={submitting}
                className="flex-1"
              >
                {submitting ? <Loader2 aria-hidden className="h-4 w-4 animate-spin" /> : null}
                제출
              </MysteryButton>
              <MysteryButton
                onClick={() => setConfirmingSubmit(false)}
                disabled={submitting}
                variant="ghost"
                className="flex-1"
              >
                취소
              </MysteryButton>
            </div>
          </div>
        </div>
      ) : null}
    </MysteryShell>
  );
}
