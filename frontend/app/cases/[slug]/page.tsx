import { CaseDetailGame } from "@/components/CaseDetailGame";

type CasePageProps = {
  params: Promise<{
    slug: string;
  }>;
};

export default async function CasePage({ params }: CasePageProps) {
  const { slug } = await params;
  return <CaseDetailGame slug={slug} />;
}
