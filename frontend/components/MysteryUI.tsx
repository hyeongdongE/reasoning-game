"use client";

import clsx from "clsx";
import Image from "next/image";
import Link from "next/link";
import { ChevronLeft, ChevronRight, FileSearch, LockKeyhole, Trophy } from "lucide-react";
import { useState, type ButtonHTMLAttributes, type ReactNode } from "react";
import type { CaseImage, CaseListItem } from "@/src/lib/api";

type MysteryShellProps = {
  children: ReactNode;
  className?: string;
};

export function MysteryShell({ children, className }: MysteryShellProps) {
  return (
    <main className={clsx("mystery-shell min-h-screen border-t border-casefile-blood/50", className)}>
      <div className="mx-auto w-full max-w-7xl px-4 py-4 sm:px-6 lg:px-8">{children}</div>
    </main>
  );
}

export function MysteryHeader({ rankingHref = "/cases/case-001/ranking" }: { rankingHref?: string }) {
  return (
    <header className="mb-5 border border-casefile-line bg-black/42 shadow-evidence backdrop-blur-sm">
      <div className="evidence-tape h-1.5 w-full" />
      <div className="flex flex-col gap-4 px-4 py-4 sm:flex-row sm:items-center sm:justify-between sm:px-5">
        <Link href="/" className="mystery-focus group inline-flex items-center gap-3">
          <span className="flex h-11 w-11 items-center justify-center border border-casefile-blood/70 bg-casefile-deep/35 text-casefile-paper shadow-redglow">
            <LockKeyhole aria-hidden className="h-5 w-5" />
          </span>
          <span>
            <span className="block text-xs font-black uppercase tracking-[0.26em] text-casefile-muted">
              NICKNAME RANKING MYSTERY
            </span>
            <span className="mt-1 block text-2xl font-black tracking-tight text-casefile-text group-hover:text-casefile-paper">
              사건판
            </span>
          </span>
        </Link>
        <nav className="flex items-center gap-2 text-sm font-bold text-casefile-muted">
          <Link
            href="/"
            className="mystery-focus min-h-11 border border-casefile-line bg-casefile-panel/80 px-4 py-3 transition hover:border-casefile-blood hover:text-casefile-text"
          >
            사건 목록
          </Link>
          <Link
            href={rankingHref}
            className="mystery-focus min-h-11 border border-casefile-blood/70 bg-casefile-deep/25 px-4 py-3 text-casefile-paper transition hover:bg-casefile-blood/25"
          >
            랭킹
          </Link>
        </nav>
      </div>
    </header>
  );
}

type EvidencePanelProps = {
  title: string;
  kicker?: string;
  children: ReactNode;
  action?: ReactNode;
  className?: string;
};

export function EvidencePanel({ title, kicker, children, action, className }: EvidencePanelProps) {
  return (
    <section className={clsx("panel-texture relative overflow-hidden border border-casefile-line shadow-evidence", className)}>
      <div className="absolute left-0 top-0 h-full w-1 bg-casefile-blood" />
      <div className="flex flex-col gap-4 border-b border-casefile-line/80 bg-black/20 px-4 py-4 sm:flex-row sm:items-end sm:justify-between sm:px-5">
        <div>
          {kicker ? (
            <p className="text-[11px] font-black uppercase tracking-[0.26em] text-casefile-amber">
              {kicker}
            </p>
          ) : null}
          <h2 className="mt-1 text-2xl font-black leading-tight text-casefile-text">{title}</h2>
        </div>
        {action}
      </div>
      <div className="p-4 sm:p-5">{children}</div>
    </section>
  );
}

type MysteryButtonProps = {
  href?: string;
  children: ReactNode;
  variant?: "primary" | "secondary" | "ghost";
  className?: string;
} & ButtonHTMLAttributes<HTMLButtonElement>;

export function MysteryButton({
  href,
  children,
  variant = "primary",
  className,
  type = "button",
  ...buttonProps
}: MysteryButtonProps) {
  const classes = clsx(
    "mystery-focus inline-flex min-h-11 items-center justify-center gap-2 border px-4 py-3 text-sm font-black transition disabled:cursor-not-allowed disabled:opacity-55",
    variant === "primary" &&
      "border-casefile-blood bg-casefile-blood text-white shadow-redglow hover:bg-casefile-deep",
    variant === "secondary" &&
      "border-casefile-blood/70 bg-casefile-deep/20 text-casefile-paper hover:bg-casefile-blood/20",
    variant === "ghost" &&
      "border-casefile-line bg-black/24 text-casefile-muted hover:border-casefile-blood hover:text-casefile-text",
    className
  );

  if (href) {
    return (
      <Link href={href} className={classes}>
        {children}
      </Link>
    );
  }

  return (
    <button type={type} className={classes} {...buttonProps}>
      {children}
    </button>
  );
}

function caseNumber(slug: string) {
  const match = slug.match(/(\d+)/);
  return match ? `CASE ${match[1].padStart(3, "0")}` : slug.toUpperCase();
}

export function CaseFileCard({ caseFile }: { caseFile: CaseListItem }) {
  return (
    <Link
      href={`/cases/${caseFile.slug}`}
      className="case-card-frame mystery-focus group relative block overflow-hidden border border-casefile-line shadow-evidence transition hover:-translate-y-0.5 hover:border-casefile-blood hover:shadow-redglow"
    >
      <div className="absolute left-0 top-0 h-full w-1 bg-casefile-blood" />
      <div className="relative min-h-[210px] bg-black">
        {caseFile.thumbnailImageUrl ? (
          <Image
            src={caseFile.thumbnailImageUrl}
            alt={`${caseFile.title} 사건 이미지`}
            fill
            sizes="(min-width: 768px) 50vw, 100vw"
            className="object-cover opacity-78 grayscale-[25%] transition duration-300 group-hover:scale-[1.03] group-hover:opacity-92"
          />
        ) : (
          <div className="flex h-[210px] items-center justify-center bg-[radial-gradient(circle_at_center,rgba(163,29,29,0.22),transparent_65%)]">
            <FileSearch aria-hidden className="h-12 w-12 text-casefile-paper/70" />
          </div>
        )}
        <div className="absolute inset-0 bg-gradient-to-t from-casefile-bg via-casefile-bg/40 to-transparent" />
        <div className="absolute left-4 top-4 border border-casefile-blood/70 bg-black/70 px-3 py-1 text-xs font-black tracking-[0.2em] text-casefile-paper">
          {caseNumber(caseFile.slug)}
        </div>
      </div>
      <div className="relative p-4 sm:p-5">
        <div className="flex flex-wrap gap-2 text-[11px] font-bold text-casefile-muted">
          <span className="border border-casefile-line bg-black/25 px-2.5 py-1 text-casefile-paper">
            난이도 {caseFile.difficulty}
          </span>
          <span className="border border-casefile-line bg-black/25 px-2.5 py-1">
            용의자 {caseFile.suspectCount}명
          </span>
          <span className="border border-casefile-line bg-black/25 px-2.5 py-1">
            단서 {caseFile.clueCount}개
          </span>
          <span className="border border-casefile-blood/50 bg-casefile-deep/20 px-2.5 py-1 text-casefile-paper">
            {caseFile.status}
          </span>
        </div>
        <h3 className="mt-4 text-2xl font-black leading-tight text-casefile-text">{caseFile.title}</h3>
        <p className="mt-3 line-clamp-3 text-sm leading-6 text-casefile-muted">{caseFile.summary}</p>
        <div className="mt-5 flex items-center justify-between border-t border-casefile-line pt-4 text-xs font-black uppercase tracking-[0.22em] text-casefile-amber">
          <span>CONFIDENTIAL FILE</span>
          <span className="text-casefile-paper">OPEN</span>
        </div>
      </div>
    </Link>
  );
}

export function CaseImageCarousel({ images }: { images: CaseImage[] }) {
  const [imageIndex, setImageIndex] = useState(0);
  const currentImage = images[imageIndex];
  const total = Math.max(images.length, 1);

  return (
    <section className="overflow-hidden border border-casefile-line bg-black shadow-evidence">
      <div className="relative mx-auto aspect-[4/5] w-full max-w-[720px] bg-casefile-bg sm:max-h-[720px]">
        {currentImage ? (
          <Image
            src={currentImage.imageUrl}
            alt={currentImage.title}
            fill
            priority={imageIndex === 0}
            sizes="(min-width: 1024px) 720px, 100vw"
            className="object-contain"
          />
        ) : (
          <div className="flex h-full items-center justify-center text-sm text-casefile-muted">
            사건 이미지가 없습니다.
          </div>
        )}
        <div className="pointer-events-none absolute inset-0 border-[10px] border-black/35 shadow-[inset_0_0_80px_rgba(0,0,0,0.65)]" />
        <div className="absolute left-3 top-3 border border-casefile-blood/70 bg-black/75 px-3 py-1 text-xs font-black tracking-[0.2em] text-casefile-paper">
          FILE {String(imageIndex + 1).padStart(2, "0")} / {String(total).padStart(2, "0")}
        </div>
      </div>
      <div className="flex items-center justify-between gap-3 border-t border-casefile-line bg-casefile-panel px-3 py-3">
        <button
          type="button"
          onClick={() => setImageIndex((current) => (current === 0 ? images.length - 1 : current - 1))}
          disabled={images.length < 2}
          className="mystery-focus min-h-11 border border-casefile-line bg-black/30 px-3 text-casefile-muted transition hover:border-casefile-blood hover:text-casefile-paper disabled:opacity-40"
          aria-label="이전 사건 이미지"
        >
          <ChevronLeft aria-hidden className="h-5 w-5" />
        </button>
        <div className="min-w-0 text-center">
          <p className="truncate text-sm font-bold text-casefile-text">{currentImage?.title ?? "사건 이미지"}</p>
          <p className="mt-1 text-xs text-casefile-muted">이미지를 넘겨 사건을 살펴보세요</p>
        </div>
        <button
          type="button"
          onClick={() => setImageIndex((current) => (current + 1) % images.length)}
          disabled={images.length < 2}
          className="mystery-focus min-h-11 border border-casefile-line bg-black/30 px-3 text-casefile-muted transition hover:border-casefile-blood hover:text-casefile-paper disabled:opacity-40"
          aria-label="다음 사건 이미지"
        >
          <ChevronRight aria-hidden className="h-5 w-5" />
        </button>
      </div>
    </section>
  );
}

export function AnswerPanel({ children }: { children: ReactNode }) {
  return (
    <section className="answer-panel-bg relative overflow-hidden border border-casefile-blood/55 shadow-redglow">
      <div className="evidence-tape h-1.5 w-full" />
      <div className="p-4 sm:p-5">{children}</div>
    </section>
  );
}

export function EmptyFile({ message }: { message: string }) {
  return (
    <div className="empty-file-bg flex min-h-[260px] flex-col items-center justify-center border border-casefile-line bg-casefile-panel/80 px-5 py-10 text-center">
      <Trophy aria-hidden className="h-10 w-10 text-casefile-blood" />
      <p className="mt-4 text-lg font-black text-casefile-text">{message}</p>
      <p className="mt-2 max-w-sm text-sm leading-6 text-casefile-muted">
        첫 번째 정답 기록이 등록되면 이 수사 기록표에 표시됩니다.
      </p>
    </div>
  );
}
