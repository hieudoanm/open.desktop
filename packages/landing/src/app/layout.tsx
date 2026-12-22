import type { Metadata } from 'next';
import { Inter } from 'next/font/google';
import type { FC, ReactNode } from 'react';
import Footer from '@/components/molecules/Footer';
import Navbar from '@/components/molecules/Navbar';
import { BASE } from '@/lib/paths';
import './globals.css';

const THEME_INIT_SCRIPT = `(function(){try{var t=localStorage.getItem('opendesktop-theme');if(!t){t='opendesktop-light';}document.documentElement.setAttribute('data-theme',t);}catch(e){}})();`;

const inter = Inter({ subsets: ['latin'] });

const GITHUB = 'https://github.com/hieudoanm/open.desktop';
const LOGO = `${BASE}/logo.svg`;

const NAV_LINKS: { label: string; href: string }[] = [
  { label: 'Features', href: '/#features' },
  { label: 'Docs', href: '/docs/' },
  { label: 'Limitations', href: '/#limitations' },
  { label: 'Source', href: '/#source' },
];

const DESCRIPTION =
  'OpenDesktop — a free and open-source desktop environment for Android. Turn a compatible smartphone into a desktop computer with an external monitor, keyboard and mouse.';

export const metadata: Metadata = {
  metadataBase: new URL('https://hieudoanm.github.io/open.desktop/'),
  title: {
    default: 'OpenDesktop — a desktop environment for Android',
    template: '%s — OpenDesktop',
  },
  description: DESCRIPTION,
  keywords: [
    'Android desktop',
    'desktop environment',
    'DeX alternative',
    'external display',
    'Jetpack Compose',
    'Kotlin',
    'open source',
  ],
  authors: [{ name: 'Hieu Doan', url: 'https://hieudoanm.github.io' }],
  category: 'utilities',
  openGraph: {
    siteName: 'OpenDesktop',
    type: 'website',
    title: 'OpenDesktop — a desktop environment for Android',
    description: DESCRIPTION,
    url: 'https://hieudoanm.github.io/open.desktop/',
  },
  twitter: { card: 'summary' },
  icons: {
    icon: [{ url: `${BASE}/favicon.svg`, type: 'image/svg+xml' }],
  },
};

const JSON_LD = {
  '@context': 'https://schema.org',
  '@graph': [
    {
      '@type': 'WebSite',
      name: 'OpenDesktop',
      url: 'https://hieudoanm.github.io/open.desktop/',
      description: DESCRIPTION,
    },
    {
      '@type': 'SoftwareApplication',
      name: 'OpenDesktop',
      applicationCategory: 'UtilitiesApplication',
      operatingSystem: 'Android 8.0+',
      url: 'https://hieudoanm.github.io/open.desktop/',
      description: DESCRIPTION,
    },
    {
      '@type': 'SoftwareSourceCode',
      name: 'OpenDesktop',
      codeRepository: 'https://github.com/hieudoanm/open.desktop',
      programmingLanguage: ['Kotlin', 'Jetpack Compose'],
      license: 'https://opensource.org/licenses/MIT',
    },
  ],
};

interface RootLayoutProps {
  children: ReactNode;
}

const RootLayout: FC<RootLayoutProps> = ({ children }) => (
  <html
    lang="en"
    data-theme="opendesktop-light"
    className={inter.className}
    suppressHydrationWarning>
    <body
      suppressHydrationWarning
      className="bg-base-100 text-base-content m-0 leading-relaxed">
      <script dangerouslySetInnerHTML={{ __html: THEME_INIT_SCRIPT }} />
      <script
        type="application/ld+json"
        dangerouslySetInnerHTML={{ __html: JSON.stringify(JSON_LD) }}
      />
      <Navbar
        name="OpenDesktop"
        logoSrc={LOGO}
        links={NAV_LINKS}
        githubUrl={GITHUB}
      />
      {children}
      <Footer
        name="OpenDesktop"
        tagline="Desktop environment for Android · MIT"
        githubUrl={GITHUB}
      />
    </body>
  </html>
);

export default RootLayout;
