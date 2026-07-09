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
  suspiciousPoint: string;
  sortOrder: number;
};

export type Clue = {
  id: number;
  title: string;
  description: string;
  sortOrder: number;
};

export type AnswerCategory = "culprit" | "method" | "motive" | "evidence";

export type AnswerOption = {
  id: number;
  category: AnswerCategory;
  label: string;
  value: string;
  sortOrder: number;
};

export type CaseDetail = {
  caseInfo: CaseInfo;
  images: CaseImage[];
  suspects: Suspect[];
  clues: Clue[];
  answerOptions: Partial<Record<AnswerCategory, AnswerOption[]>>;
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
};

export type SubmitRequest = {
  playerToken: string;
  nickname: string;
  culpritOptionId: number;
  methodOptionId: number;
  motiveOptionId: number;
  evidenceOptionId: number;
  usedHintCount: number;
};

export type SubmitResponse = {
  isCorrect: boolean;
  elapsedSeconds: number;
  isRanked: boolean;
  message: string;
};

export type RankingEntry = {
  rank: number;
  nickname: string;
  elapsedSeconds: number;
  usedHintCount: number;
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

  getRanking(slug: string) {
    return apiFetch<RankingResponse>(`/api/cases/${slug}/ranking`);
  }
};
