import type { Metadata } from 'next';
import type { FC } from 'react';

import { PiAndroidLogo, PiTerminal } from 'react-icons/pi';
import DownloadsTemplate from '@/components/templates/DownloadsTemplate';
import type { DownloadCell } from '@/components/templates/DownloadsTemplate';

export const metadata: Metadata = {
  title: 'Downloads',
  description:
    'Download OpenDesktop — the open-source desktop environment for Android. Sideload the APK or build from source with Gradle.',
  alternates: { canonical: '/downloads/' },
};

const GITHUB = 'https://github.com/hieudoanm/open.desktop';
const ASSET = `${GITHUB}/releases/latest/download`;

const MOBILE: DownloadCell[] = [
  {
    name: 'Android',
    icon: PiAndroidLogo,
    desc: 'OpenDesktop APK for Android 8.0+ — install, press Home and choose OpenDesktop as the default home app. No root required.',
    assets: [
      {
        label: 'Android APK',
        href: `${ASSET}/opendesktop-android.apk`,
      },
    ],
  },
];

const SOURCE_STEPS: { label: string; cmd: string }[] = [
  {
    label: 'Clone and build',
    cmd: 'git clone https://github.com/hieudoanm/open.desktop && cd open.desktop/packages/apps/native/mobile/android && ./gradlew :app:assembleDebug',
  },
  {
    label: 'Install on a connected device',
    cmd: 'cd open.desktop && ./scripts/install.sh --launch',
  },
  {
    label: 'Uninstall',
    cmd: 'cd open.desktop && ./scripts/uninstall.sh',
  },
];

const Downloads: FC = () => (
  <DownloadsTemplate
    title="Download OpenDesktop"
    tagline="One APK — the desktop shell, launcher, file manager and notification centre in a single Android app."
    releaseUrl={`${GITHUB}/releases/latest`}
    sections={[
      {
        icon: PiAndroidLogo,
        title: 'Mobile',
        cells: MOBILE,
      },
    ]}
    panels={[
      {
        icon: PiTerminal,
        title: 'Build from source',
        content: (
          <>
            <p className="text-base-content/60 mb-4 text-sm">
              OpenDesktop is MIT — the app is Kotlin and Jetpack
              Compose, built with the Gradle wrapper. JDK 21 and the Android
              SDK are the only requirements.
            </p>
            <div className="space-y-3">
              {SOURCE_STEPS.map((s) => (
                <div key={s.label}>
                  <div className="text-base-content/70 mb-1 text-xs font-semibold tracking-wide uppercase">
                    {s.label}
                  </div>
                  <pre className="bg-base-300 overflow-x-auto rounded-lg p-3 font-mono text-xs">
                    <code>{s.cmd}</code>
                  </pre>
                </div>
              ))}
            </div>
          </>
        ),
      },
    ]}
  />
);

export default Downloads;
