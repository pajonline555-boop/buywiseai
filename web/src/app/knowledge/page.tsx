"use client";

import React, { useState, useEffect, Suspense } from 'react';
import Link from 'next/link';
import Image from 'next/image';
import { useSearchParams, useRouter } from 'next/navigation';
import {
  getKnowledgeArticles,
  getArticleBySlug,
  getDynamicKnowledgeArticles,
  saveDynamicKnowledgeArticle,
  KNOWLEDGE_CATEGORIES,
  KnowledgeArticle,
  KnowledgeCategory,
  generateDailyAIKnowledgeArticle,
} from '@/lib/knowledge/store';
import { collection, doc, getDocs, limit, orderBy, query, setDoc } from 'firebase/firestore';
import { db } from '@/lib/firebase';
import { useTranslation } from '@/lib/i18n/i18nContext';

function KnowledgeHubContent() {
  const [selectedCategory, setSelectedCategory] = useState<string>('ALL');
  const [searchQuery, setSearchQuery] = useState('');
  const [extraArticles, setExtraArticles] = useState<KnowledgeArticle[]>([]);
  const [generating, setGenerating] = useState(false);
  
  const { t } = useTranslation();
  const searchParams = useSearchParams();
  const router = useRouter();

  const baseArticles = getKnowledgeArticles(selectedCategory, searchQuery);
  
  // Combine base articles with dynamically generated daily articles
  const allArticles = [...extraArticles, ...baseArticles].filter((art, idx, self) => 
    self.findIndex(a => a.id === art.id) === idx
  );

  const articles = selectedCategory === 'ALL' 
    ? allArticles 
    : allArticles.filter(a => a.category.toLowerCase() === selectedCategory.toLowerCase());

  // Load dynamic/daily articles from localStorage and Firestore on mount
  useEffect(() => {
    const localDynamic = getDynamicKnowledgeArticles();
    if (localDynamic.length > 0) {
      setExtraArticles(localDynamic);
    }
    (async () => {
      try {
        if (!db) return;
        const q = query(collection(db, 'knowledge_articles'), orderBy('publishedAt', 'desc'), limit(15));
        const snap = await getDocs(q);
        const firestoreArticles: KnowledgeArticle[] = [];
        snap.forEach((d) => {
          const data = d.data() as KnowledgeArticle;
          if (data?.slug && data?.title) {
            firestoreArticles.push(data);
            saveDynamicKnowledgeArticle(data);
          }
        });
        if (firestoreArticles.length > 0) {
          setExtraArticles((prev) => {
            const merged = [...firestoreArticles, ...prev];
            return merged.filter((a, idx, self) => self.findIndex((x) => x.slug === a.slug) === idx);
          });
        }
      } catch {
        // Offline or rules fallback cleanly uses local articles
      }
    })();
  }, []);

  // Deep-link check on initial page load / URL search params change
  useEffect(() => {
    const slugParam = searchParams.get('slug') || searchParams.get('article');
    if (slugParam) {
      router.push(`/knowledge/${encodeURIComponent(slugParam)}`);
    }
  }, [searchParams, router]);

  const openArticle = (art: KnowledgeArticle) => {
    saveDynamicKnowledgeArticle(art);
    router.push(`/knowledge/${encodeURIComponent(art.slug)}`);
  };

  const handleGenerateDailyArticle = async () => {
    setGenerating(true);
    const catToUse: KnowledgeCategory = selectedCategory !== 'ALL' ? (selectedCategory as KnowledgeCategory) : 'Smart Shopping';
    const newDailyArticle = generateDailyAIKnowledgeArticle(catToUse);
    saveDynamicKnowledgeArticle(newDailyArticle);
    try {
      if (db) {
        await setDoc(doc(db, 'knowledge_articles', newDailyArticle.slug), newDailyArticle, { merge: true });
      }
    } catch {
      // localStorage already persisted so route opens immediately
    }
    setExtraArticles(prev => [newDailyArticle, ...prev.filter(a => a.slug !== newDailyArticle.slug)]);
    setGenerating(false);
    openArticle(newDailyArticle);
  };

  return (
    <main
      style={{
        width: '100%',
        maxWidth: '1200px',
        margin: '0 auto',
        padding: '32px 20px 100px 20px',
        color: 'white',
      }}
    >
      {/* Header */}
      <div style={{ marginBottom: '32px', textAlign: 'center' }}>
        <div style={{ fontSize: '12px', fontWeight: 900, color: '#00ff88', textTransform: 'uppercase', letterSpacing: '0.08em', marginBottom: '8px' }}>
          {t('BUYWISE AI SHOPPING EDUCATION')}
        </div>
        <h1 style={{ fontSize: '36px', fontWeight: 900, margin: 0, letterSpacing: '-0.02em' }}>
          {t('Knowledge Hub')}
        </h1>
        <p style={{ fontSize: '15px', color: 'rgba(255, 255, 255, 0.7)', maxWidth: '600px', margin: '10px auto 18px auto' }}>
          {t('Compare live prices across 14+ Indian stores, verify working coupons, shop safely online, and get daily E-E-A-T buying guides.')}
        </p>

        {/* Daily AI Article Generator Button */}
        <button
          onClick={handleGenerateDailyArticle}
          disabled={generating}
          style={{
            padding: '10px 22px',
            borderRadius: '20px',
            fontSize: '13px',
            fontWeight: 800,
            background: 'linear-gradient(135deg, #00d4ff, #8a2be2)',
            color: 'white',
            border: 'none',
            cursor: 'pointer',
            boxShadow: '0 4px 15px rgba(0, 212, 255, 0.4)',
            transition: 'all 0.2s ease',
          }}
        >
          {generating ? t('Loading AI Guide...') : t('⚡ Generate Today\'s Daily AI Shopping Guide')}
        </button>
      </div>

      {/* Search Input */}
      <div style={{ maxWidth: '600px', margin: '0 auto 28px auto' }}>
        <input
          type="text"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          placeholder={t('🔍 Search shopping guides, VTO privacy, consumer rights...')}
          style={{
            width: '100%',
            padding: '14px 20px',
            borderRadius: '16px',
            background: 'rgba(255, 255, 255, 0.05)',
            border: '1px solid rgba(255, 255, 255, 0.15)',
            color: 'white',
            fontSize: '15px',
            outline: 'none',
            backdropFilter: 'blur(12px)',
          }}
        />
      </div>

      {/* Category Pills */}
      <div style={{ display: 'flex', gap: '8px', overflowX: 'auto', paddingBottom: '12px', marginBottom: '32px' }}>
        <button
          onClick={() => setSelectedCategory('ALL')}
          style={{
            padding: '8px 16px',
            borderRadius: '20px',
            fontSize: '12px',
            fontWeight: 800,
            border: selectedCategory === 'ALL' ? '1px solid #00ff88' : '1px solid rgba(255, 255, 255, 0.12)',
            background: selectedCategory === 'ALL' ? 'rgba(0, 255, 136, 0.15)' : 'rgba(255, 255, 255, 0.04)',
            color: selectedCategory === 'ALL' ? '#00ff88' : 'rgba(255, 255, 255, 0.7)',
            cursor: 'pointer',
            whiteSpace: 'nowrap',
          }}
        >
          {t('All Categories')} ({allArticles.length})
        </button>

        {KNOWLEDGE_CATEGORIES.map((cat) => {
          const isSelected = selectedCategory === cat;
          return (
            <button
              key={cat}
              onClick={() => setSelectedCategory(cat)}
              style={{
                padding: '8px 16px',
                borderRadius: '20px',
                fontSize: '12px',
                fontWeight: 700,
                border: isSelected ? '1px solid #00d4ff' : '1px solid rgba(255, 255, 255, 0.12)',
                background: isSelected ? 'rgba(0, 212, 255, 0.15)' : 'rgba(255, 255, 255, 0.04)',
                color: isSelected ? '#00d4ff' : 'rgba(255, 255, 255, 0.7)',
                cursor: 'pointer',
                whiteSpace: 'nowrap',
              }}
            >
              {t(cat)}
            </button>
          );
        })}
      </div>

      {/* Articles Grid */}
      {articles.length === 0 ? (
        <div style={{ textAlign: 'center', padding: '60px 20px', color: 'rgba(255, 255, 255, 0.5)' }}>
          <span style={{ fontSize: '36px', display: 'block', marginBottom: '10px' }}>📚</span>
          <div style={{ fontSize: '16px', fontWeight: 700 }}>{t('No articles found for')} &quot;{searchQuery}&quot;</div>
          <div style={{ fontSize: '13px', marginTop: '4px' }}>{t('Try searching for "SmartCompare", "VTO", or "Consumer Rights".')}</div>
        </div>
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '24px' }}>
          {articles.map((art) => (
            <Link
              key={art.id}
              href={`/knowledge/${encodeURIComponent(art.slug)}`}
              style={{ textDecoration: 'none', color: 'inherit', display: 'flex' }}
            >
              <article
                style={{
                  width: '100%',
                  background: 'linear-gradient(135deg, rgba(20, 15, 38, 0.85), rgba(12, 10, 20, 0.95))',
                  border: '1px solid rgba(255, 255, 255, 0.12)',
                  borderRadius: '24px',
                  overflow: 'hidden',
                  display: 'flex',
                  flexDirection: 'column',
                  boxShadow: '0 12px 32px rgba(0, 0, 0, 0.4)',
                  cursor: 'pointer',
                  transition: 'transform 0.25s ease, border-color 0.25s ease',
                }}
              >
                {/* Featured Cover Image */}
                <div style={{ position: 'relative', width: '100%', height: '160px', overflow: 'hidden' }}>
                  <Image
                    src={art.coverImage || 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?auto=format&fit=crop&w=800&q=80'}
                    alt={art.title}
                    fill
                    unoptimized
                    style={{ objectFit: 'cover' }}
                  />
                  <div style={{ position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, background: 'linear-gradient(to bottom, transparent 30%, rgba(12, 10, 20, 0.95))' }} />
                  
                  <span
                    style={{
                      position: 'absolute',
                      top: '14px',
                      left: '14px',
                      fontSize: '11px',
                      fontWeight: 900,
                      padding: '4px 12px',
                      borderRadius: '12px',
                      background: 'rgba(0, 0, 0, 0.75)',
                      backdropFilter: 'blur(8px)',
                      color: '#00d4ff',
                      border: '1px solid rgba(0, 212, 255, 0.3)',
                      textTransform: 'uppercase',
                    }}
                  >
                    {t(art.category)}
                  </span>

                  <span style={{ position: 'absolute', top: '14px', right: '14px', fontSize: '11px', color: 'white', padding: '4px 10px', borderRadius: '10px', background: 'rgba(0, 0, 0, 0.65)' }}>
                    {t(art.readTime)}
                  </span>
                </div>

                {/* Card Body */}
                <div style={{ padding: '20px', flex: 1, display: 'flex', flexDirection: 'column', gap: '12px' }}>
                  <h2 style={{ fontSize: '17px', fontWeight: 900, color: 'white', margin: 0, lineHeight: 1.4 }}>
                    {t(art.title)}
                  </h2>

                  <p style={{ fontSize: '13px', color: 'rgba(255, 255, 255, 0.7)', margin: 0, lineHeight: 1.6, display: '-webkit-box', WebkitLineClamp: 3, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
                    {t(art.excerpt)}
                  </p>

                  {art.disclaimer && (
                    <div
                      style={{
                        fontSize: '11px',
                        color: 'rgba(255, 193, 7, 0.9)',
                        background: 'rgba(255, 193, 7, 0.08)',
                        padding: '6px 10px',
                        borderRadius: '8px',
                        border: '1px solid rgba(255, 193, 7, 0.2)',
                      }}
                    >
                      ℹ️ {t(art.disclaimer)}
                    </div>
                  )}

                  <div style={{ marginTop: 'auto', paddingTop: '14px', borderTop: '1px solid rgba(255, 255, 255, 0.06)', display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: '12px', color: 'rgba(255, 255, 255, 0.5)' }}>
                    <span>{t('Author:')} {t(art.author)}</span>
                    
                    {/* Interactive Button */}
                    <span
                      style={{
                        background: 'rgba(0, 255, 136, 0.12)',
                        border: '1px solid rgba(0, 255, 136, 0.4)',
                        color: '#00ff88',
                        fontWeight: 800,
                        fontSize: '12px',
                        padding: '6px 12px',
                        borderRadius: '12px',
                        display: 'inline-flex',
                        alignItems: 'center',
                        gap: '4px',
                      }}
                    >
                      {t('Read Full Guide')} ➔
                    </span>
                  </div>
                </div>
              </article>
            </Link>
          ))}
        </div>
      )}

      {/* End of Articles Grid */}
    </main>
  );
}

export default function KnowledgeHubPage() {
  return (
    <Suspense fallback={
      <div style={{ textAlign: 'center', padding: '100px 20px', color: 'white' }}>
        Loading Knowledge Hub...
      </div>
    }>
      <KnowledgeHubContent />
    </Suspense>
  );
}
