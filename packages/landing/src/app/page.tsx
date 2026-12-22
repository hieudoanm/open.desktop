import type { Metadata } from 'next';
import Link from 'next/link';
import type { FC } from 'react';
import {
  PiBell,
  PiDesktopTower,
  PiFolderOpen,
  PiGridNine,
  PiMagnifyingGlass,
  PiShieldCheck,
} from 'react-icons/pi';

import CTA from '@/components/molecules/CTA';
import Features, { type Feature } from '@/components/molecules/Features';
import Hero from '@/components/molecules/Hero';

export const metadata: Metadata = {
  alternates: { canonical: '/' },
};

const GITHUB = 'https://github.com/hieudoanm/open.desktop';
const RELEASES = `${GITHUB}/releases`;

const FEATURES: Feature[] = [
  {
    title: 'A real desktop shell',
    body: 'Draggable desktop icons, workspaces, a minimal taskbar and a full application launcher with categories and search.',
    icon: PiGridNine,
  },
  {
    title: 'Global search',
    body: 'One keystroke away — search applications, settings and explicitly shared files from a single box.',
    icon: PiMagnifyingGlass,
  },
  {
    title: 'Files, notifications, clipboard',
    body: 'A scoped-storage file manager, a notification centre using Android\u2019s listener permission and optional clipboard history.',
    icon: PiBell,
  },
  {
    title: 'External display aware',
    body: 'Detects displays exposed by Android and presents the desktop shell on them where the hardware allows it.',
    icon: PiDesktopTower,
  },
  {
    title: 'Keyboard and mouse',
    body: 'Escape, Meta and Ctrl+K shortcuts, secondary-click context menus and pointer dragging — built for desktop input.',
    icon: PiFolderOpen,
  },
  {
    title: 'No root, no accounts',
    body: 'A normal Android application using documented APIs only. Nothing leaves your device — no cloud, no telemetry.',
    icon: PiShieldCheck,
  },
];

const STEPS = [
  {
    title: 'Install the APK',
    body: 'Build from source with Gradle or grab a release APK, then install on any Android 8.0+ device.',
    code: './scripts/install.sh --launch',
  },
  {
    title: 'Set as home app',
    body: 'Press Home and choose OpenDesktop — the launcher becomes your desktop: wallpaper, icons, taskbar.',
    code: 'Settings → Apps → Default apps → Home app',
  },
  {
    title: 'Add a screen and keyboard',
    body: 'Where the hardware exposes an external display, OpenDesktop presents the desktop on it automatically.',
    code: 'Ctrl+K — search · Meta — launcher · Esc — close',
  },
];

const DesktopMockup: FC = () => (
  <div className="mx-auto w-72">
    <div className="border-base-300 rounded-xl border-8 bg-black p-1.5 shadow-xl">
      <div className="overflow-hidden rounded-md">
        {/* wallpaper + icons */}
        <div className="relative h-44 bg-gradient-to-br from-neutral-950 via-neutral-900 to-black p-3">
          <div className="flex items-center justify-between">
            <div className="text-[9px] font-semibold text-white">11:46</div>
            <div className="rounded-full bg-red-600/80 px-2 py-0.5 text-[8px] font-semibold text-white">
              Workspace 1
            </div>
          </div>
          <div className="mt-4 grid grid-cols-4 gap-2">
            {['Files', 'Web', 'Mail', 'Chat', 'Maps', 'Notes', 'Music', 'Calc'].map(
              (app) => (
                <div key={app} className="flex flex-col items-center gap-1">
                  <div className="h-7 w-7 rounded-lg bg-white/10" />
                  <div className="text-[7px] text-white/60">{app}</div>
                </div>
              )
            )}
          </div>
          {/* taskbar */}
          <div className="absolute right-2 bottom-2 left-2 flex items-center justify-between rounded-md bg-white/10 px-2 py-1.5 backdrop-blur">
            {[0, 1, 2, 3, 4].map((i) => (
              <div
                key={i}
                className={`h-2.5 w-2.5 rounded-sm ${i === 0 ? 'bg-red-500' : 'bg-white/70'}`}
              />
            ))}
            <div className="text-[7px] font-semibold text-white">11:46</div>
          </div>
        </div>
      </div>
    </div>
    <div className="bg-base-300 mx-auto h-1.5 w-24 rounded-b-xl" />
  </div>
);

const Home: FC = () => (
  <main id="top">
    {/* hero */}
    <Hero
      title="Your Android phone is already a desktop computer."
      description="OpenDesktop is a free, open-source desktop environment for Android — a launcher, taskbar, workspaces, file manager and global search, designed for keyboards, mice and external displays. No root, no accounts, no cloud."
      primary={{
        label: 'Get started',
        href: '/docs/getting-started/quickstart/',
      }}
      secondary={{ label: 'Downloads', href: '/downloads/' }}
      stats={[
        { value: '8.0+', label: 'Android versions' },
        { value: '0', label: 'root or accounts' },
        { value: '100%', label: 'open source' },
      ]}>
      <DesktopMockup />
    </Hero>

    {/* how it works */}
    <section id="how" className="bg-base-200 py-20">
      <div className="mx-auto w-full max-w-6xl px-5">
        <div className="mx-auto mb-12 max-w-2xl text-center">
          <h2 className="text-base-content m-0 text-3xl leading-tight font-bold tracking-normal text-balance">
            A home app with desktop manners.
          </h2>
          <p className="text-base-content/60 mt-3 text-lg">
            OpenDesktop is a normal Android application registered as a home
            launcher — no root, no system privileges, nothing to unlock.
          </p>
        </div>
        <div className="grid grid-cols-1 gap-6 md:grid-cols-3">
          {STEPS.map((step, i) => (
            <div
              key={step.title}
              className="card border-base-300 bg-base-100 border p-6">
              <div className="bg-accent/10 text-accent mb-3.5 flex h-11 w-11 items-center justify-center rounded-lg font-bold">
                {i + 1}
              </div>
              <h3 className="text-base-content m-0 mb-2 text-lg leading-tight">
                {step.title}
              </h3>
              <p className="text-base-content/60 text-sm">{step.body}</p>
              <code className="bg-base-200 text-base-content/70 mt-4 block overflow-x-auto rounded-lg px-3 py-2 font-mono text-xs">
                {step.code}
              </code>
            </div>
          ))}
        </div>
      </div>
    </section>

    {/* features */}
    <Features
      title="Everything a desktop needs — nothing it doesn't."
      description="A monochrome, red-accented interface in the Nothing tradition: black, white and exactly one red."
      features={FEATURES}
    />

    {/* limitations */}
    <section id="limitations" className="bg-base-200 py-20">
      <div className="mx-auto w-full max-w-4xl px-5">
        <div className="mx-auto mb-12 max-w-2xl text-center">
          <h2 className="text-base-content m-0 text-3xl leading-tight font-bold tracking-normal text-balance">
            Honest about what an app can&rsquo;t do.
          </h2>
          <p className="text-base-content/60 mt-3 text-lg">
            OpenDesktop uses documented Android APIs only. Some things require
            platform or manufacturer support that no application can replace.
          </p>
        </div>
        <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
          <div className="card border-base-300 bg-base-100 border p-6">
            <h3 className="text-base-content m-0 mb-2 text-lg leading-tight">
              Wired video output is hardware
            </h3>
            <p className="text-base-content/60 text-sm">
              USB-C video requires DisplayPort Alt Mode in the phone itself.
              Devices without it — including all Nothing and CMF phones — can
              only use wireless displays, which Android exposes to apps as
              cast targets.
            </p>
          </div>
          <div className="card border-base-300 bg-base-100 border p-6">
            <h3 className="text-base-content m-0 mb-2 text-lg leading-tight">
              No arbitrary window control
            </h3>
            <p className="text-base-content/60 text-sm">
              Moving, resizing or embedding third-party application windows is
              a privileged platform capability. OpenDesktop renders its own
              shell everywhere it can and is explicit about the rest.
            </p>
          </div>
        </div>
      </div>
    </section>

    {/* quickstart */}
    <section id="source" className="py-20">
      <div className="mx-auto w-full max-w-6xl px-5">
        <div className="mx-auto mb-12 max-w-2xl text-center">
          <h2 className="text-base-content m-0 text-3xl leading-tight font-bold tracking-normal text-balance">
            Up and running in minutes.
          </h2>
          <p className="text-base-content/60 mt-3 text-lg">
            Clone, build with Gradle, install over USB. Full walkthrough in the{' '}
            <Link
              href="/docs/getting-started/quickstart/"
              className="text-primary">
              quickstart
            </Link>
            .
          </p>
        </div>
        <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
          <div className="mockup-code">
            <pre data-prefix="$">
              <code>git clone https://github.com/hieudoanm/open.desktop</code>
            </pre>
            <pre data-prefix="$">
              <code>cd open.desktop</code>
            </pre>
            <pre data-prefix="$">
              <code>./scripts/install.sh --launch</code>
            </pre>
            <pre data-prefix=" ">
              <code className="text-white/50">
                [install] target device: 00148154Q000443
              </code>
            </pre>
            <pre data-prefix=" ">
              <code className="text-white/50">
                [install] building debug APK
              </code>
            </pre>
            <pre data-prefix=" ">
              <code className="text-white/50">[install] APK installed</code>
            </pre>
            <pre data-prefix=" ">
              <code className="text-white/50">
                [install] launch intent sent
              </code>
            </pre>
          </div>
          <div className="mockup-code">
            <pre data-prefix=" ">
              <code className="text-white/50">
                1. Enable USB debugging on the phone
              </code>
            </pre>
            <pre data-prefix=" ">
              <code className="text-white/50">
                2. Connect by USB and approve the prompt
              </code>
            </pre>
            <pre data-prefix=" ">
              <code className="text-white/50">
                3. Press Home, choose OpenDesktop
              </code>
            </pre>
            <pre data-prefix=" ">
              <code className="text-red-400">
                ● Desktop ready — Meta for launcher, Ctrl+K to search
              </code>
            </pre>
          </div>
        </div>
        <p className="text-base-content/60 mt-8 text-center text-sm">
          Prefer binaries? Grab the{' '}
          <a
            href={RELEASES}
            target="_blank"
            rel="noreferrer"
            className="text-primary">
            latest release
          </a>{' '}
          or read the{' '}
          <Link href="/docs/" className="text-primary">
            documentation
          </Link>
          .
        </p>
      </div>
    </section>

    <CTA
      title="Give your phone a desktop mode."
      description="Free and open source — MIT. Runs on the phone you already own."
      primary={{ label: 'Downloads', href: '/downloads/' }}
      secondary={{ label: 'View Docs', href: '/docs/' }}
    />
  </main>
);

export default Home;
