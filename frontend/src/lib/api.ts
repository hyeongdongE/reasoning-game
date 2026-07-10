export type CaseListItem = {
  slug: string;
  title: string;
  summary: string;
  difficulty: string;
  suspectCount: number;
  clueCount: number;
  status: string;
  thumbnailImageUrl: string | null;
};

export type CaseInfo = {
  id: number;
  slug: string;
  title: string;
  summary: string;
  difficulty: string;
  suspectCount: number;
  clueCount: number;
  status: string;
  openedAt: string;
  revealedAt: string | null;
  createdAt: string;
  updatedAt: string;
};

export type CaseImage = {
  id: number;
  imageUrl: string;
  title: string;
  sortOrder: number;
};

export type Suspect = {
  id: number;
  name: string;
  role: string;
  description: string;
  firstStatement: string;
  sortOrder: number;
};

export type AnswerCategory = "culprit" | "method" | "motive" | "evidence";

export type CaseDetail = {
  caseInfo: CaseInfo;
  images: CaseImage[];
  suspects: Suspect[];
};

export type StartCaseRequest = {
  playerToken: string;
  nickname: string;
};

export type StartCaseResponse = {
  slug: string;
  playerToken: string;
  nickname: string;
  startedAt: string;
  usedQuestionCount: number;
  questionLimit: number;
};

export type SubmitRequest = {
  playerToken: string;
  nickname: string;
  culpritText: string;
  motiveText: string;
};

export type SubmitResponse = {
  isCorrect: boolean;
  culpritCorrect: boolean;
  motiveCorrect: boolean;
  elapsedSeconds: number;
  usedQuestionCount: number;
  isRanked: boolean;
  message: string;
};

export type InvestigationQuestionRequest = {
  playerToken: string;
  nickname?: string;
  question: string;
};

export type InvestigationItem = {
  category: string;
  target: string;
  title: string;
  answer: string;
  importance: "LOW" | "MEDIUM" | "HIGH" | "CORE" | string;
  spoilerLevel: number;
  judgementRisk: "LOW" | "MEDIUM" | "HIGH" | string;
};

export type InvestigationAnswerResponse = {
  questionType:
    | "MATERIAL_REQUEST"
    | "COMPARISON_REQUEST"
    | "JUDGEMENT_REQUEST"
    | "DIRECT_ANSWER_REQUEST"
    | "UNKNOWN";
  blocked: boolean;
  message: string;
  items: InvestigationItem[];
  usedQuestionCount: number;
};

export type AskMatchedItem = {
  id: number;
  title: string;
  category: string;
  target: string;
};

export type AskQuestionResponse = {
  answer: string;
  questionType:
    | "MATERIAL_REQUEST"
    | "COMPARISON_REQUEST"
    | "JUDGEMENT_REQUEST"
    | "DIRECT_ANSWER_REQUEST"
    | "UNKNOWN";
  consumedQuestion: boolean;
  usedQuestionCount: number;
  questionLimit: number;
  matchedItems: AskMatchedItem[];
};

export type RankingEntry = {
  rank: number;
  nickname: string;
  elapsedSeconds: number;
  usedQuestionCount: number;
  usedHintCount: number;
  wrongAttemptCount: number;
  submittedAt: string;
};

export type RankingResponse = {
  rankings: RankingEntry[];
};

const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL?.replace(/\/$/, "") ??
  "http://localhost:8080";

type ApiErrorPayload = {
  error?: string;
  message?: string;
};

export class ApiError extends Error {
  constructor(
    message: string,
    public readonly status: number
  ) {
    super(message);
    this.name = "ApiError";
  }
}

async function apiFetch<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(init?.headers ?? {})
    }
  });
  const payload = (await response.json().catch(() => null)) as ApiErrorPayload | T | null;

  if (!response.ok) {
    const errorPayload = payload as ApiErrorPayload | null;
    throw new ApiError(
      errorPayload?.error ?? errorPayload?.message ?? "수사 기록을 불러오지 못했습니다.",
      response.status
    );
  }

  return payload as T;
}

export const api = {
  getCases() {
    return apiFetch<CaseListItem[]>("/api/cases");
  },

  getCase(slug: string) {
    return apiFetch<CaseDetail>(`/api/cases/${slug}`);
  },

  startCase(slug: string, body: StartCaseRequest) {
    return apiFetch<StartCaseResponse>(`/api/cases/${slug}/start`, {
      method: "POST",
      body: JSON.stringify(body)
    });
  },

  submitCase(slug: string, body: SubmitRequest) {
    return apiFetch<SubmitResponse>(`/api/cases/${slug}/submit`, {
      method: "POST",
      body: JSON.stringify(body)
    });
  },

  askInvestigationQuestion(slug: string, body: InvestigationQuestionRequest) {
    return apiFetch<InvestigationAnswerResponse>(`/api/cases/${slug}/investigation/questions`, {
      method: "POST",
      body: JSON.stringify(body)
    });
  },

  askCaseQuestion(slug: string, body: InvestigationQuestionRequest) {
    return apiFetch<AskQuestionResponse>(`/api/cases/${slug}/ask`, {
      method: "POST",
      body: JSON.stringify(body)
    });
  },

  getRanking(slug: string) {
    return apiFetch<RankingResponse>(`/api/cases/${slug}/ranking`);
  }
};
