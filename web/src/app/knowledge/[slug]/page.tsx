import { KNOWLEDGE_ARTICLES, getArticleBySlug } from '@/lib/knowledge/store';
import SingleKnowledgeArticleClientContainer from '@/components/knowledge/SingleKnowledgeArticleClientContainer';

interface PageProps {
  params: Promise<{ slug: string }> | { slug: string };
}

export async function generateStaticParams() {
  return KNOWLEDGE_ARTICLES.map((article) => ({
    slug: article.slug,
  }));
}

export async function generateMetadata({ params }: PageProps) {
  const resolvedParams = typeof (params as any)?.then === 'function' ? await params : (params as any);
  const article = getArticleBySlug(resolvedParams?.slug);
  if (!article) {
    return {
      title: 'Shopping Knowledge Hub — BuyWise AI',
    };
  }
  return {
    title: `${article.title} — BuyWise AI Shopping Education`,
    description: article.excerpt,
    alternates: {
      canonical: `https://buywiseai.pajonline.co.in/knowledge/${article.slug}`,
    },
    openGraph: {
      title: article.title,
      description: article.excerpt,
      url: `https://buywiseai.pajonline.co.in/knowledge/${article.slug}`,
      type: 'article',
      images: [
        {
          url: article.coverImage || 'https://buywiseai.pajonline.co.in/logo-icon.png',
          width: 800,
          height: 450,
          alt: article.title,
        },
      ],
    },
  };
}

export default async function SingleKnowledgeArticlePage({ params }: PageProps) {
  const resolvedParams = typeof (params as any)?.then === 'function' ? await params : (params as any);
  return <SingleKnowledgeArticleClientContainer slug={resolvedParams?.slug || ''} />;
}
