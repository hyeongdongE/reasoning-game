import { RankingBoard } from "@/components/RankingBoard";

type RankingPageProps = {
  params: Promise<{
    slug: string;
  }>;
};

export default async function RankingPage({ params }: RankingPageProps) {
  const { slug } = await params;
  return <RankingBoard slug={slug} />;
}
