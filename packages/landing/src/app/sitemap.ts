import type { MetadataRoute } from 'next';
import { getDocPages } from '@/lib/docs';

export const dynamic = 'force-static';

const SITE_URL = 'https://hieudoanm.github.io/open.desktop/';

const sitemap = (): MetadataRoute.Sitemap => {
  const docs = getDocPages().map((p) => ({
    url: p.slug ? `${SITE_URL}docs/${p.slug}/` : `${SITE_URL}docs/`,
    changeFrequency: 'monthly' as const,
    priority: 0.7,
  }));
  return [
    {
      url: SITE_URL,
      lastModified: new Date(),
      changeFrequency: 'monthly',
      priority: 1,
    },
    ...docs,
  ];
};

export default sitemap;
