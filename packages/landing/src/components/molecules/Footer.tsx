import type { FC } from 'react';
import { PiGithubLogo } from 'react-icons/pi';

interface FooterProps {
  name: string;
  tagline: string;
  githubUrl: string;
}

const Footer: FC<FooterProps> = ({ name, tagline, githubUrl }) => (
  <footer className="border-t border-base-300 bg-base-200">
    <div className="mx-auto flex max-w-5xl flex-col items-center gap-3 px-6 py-10 text-sm text-base-content/60 sm:flex-row sm:justify-between">
      <div className="flex items-center gap-2">
        <span className="font-semibold text-base-content">{name}</span>
        <span aria-hidden>·</span>
        <span>{tagline}</span>
      </div>
      <a
        href={githubUrl}
        target="_blank"
        rel="noopener noreferrer"
        className="link link-hover inline-flex items-center gap-1.5">
        <PiGithubLogo className="h-4 w-4" />
        Source on GitHub
      </a>
    </div>
  </footer>
);

export default Footer;
