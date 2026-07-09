import type { Metadata, Viewport } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "미제사건 랭킹 추리",
  description: "닉네임으로 참여하는 모바일 추리 랭킹 게임"
};

export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
  themeColor: "#08090b"
};

export default function RootLayout({
  children
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="ko">
      <body className="case-noise">{children}</body>
    </html>
  );
}
