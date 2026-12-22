import Link from 'next/link';
import type { FC } from 'react';
import { PiGithubLogo } from 'react-icons/pi';
import ThemeToggle from './ThemeToggle';

interface NavLink {
  label: string;
  href: string;
}

interface NavbarProps {
  name: string;
  logoSrc: string;
  links: NavLink[];
  githubUrl: string;
}

const Navbar: FC<NavbarProps> = ({ name, logoSrc, links, githubUrl }) => (
  <div className="navbar sticky top-0 z-50 border-b border-base-300 bg-base-100/80 backdrop-blur">
    <div className="navbar-start">
      <Link href="/" className="btn btn-ghost gap-2 text-lg font-semibold">
        {/* eslint-disable-next-line @next/next/no-img-element */}
        <img src={logoSrc} alt="" className="h-7 w-7 rounded-md" />
        {name}
      </Link>
    </div>
    <div className="navbar-center hidden md:flex">
      <ul className="menu menu-horizontal gap-1 px-1">
        {links.map((link) => (
          <li key={link.href}>
            <Link href={link.href} className="font-medium">
              {link.label}
            </Link>
          </li>
        ))}
      </ul>
    </div>
    <div className="navbar-end gap-1">
      <ThemeToggle />
      <a
        href={githubUrl}
        target="_blank"
        rel="noopener noreferrer"
        className="btn btn-ghost btn-circle btn-sm"
        aria-label={`${name} on GitHub`}>
        <PiGithubLogo className="h-5 w-5" />
      </a>
    </div>
  </div>
);

export default Navbar;
