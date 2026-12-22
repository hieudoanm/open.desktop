import Link from 'next/link';
import type { FC } from 'react';

const NotFound: FC = () => (
  <main className="mx-auto flex max-w-xl flex-col items-center px-6 py-24 text-center">
    <p className="text-6xl font-bold text-base-content/20">404</p>
    <h1 className="mt-2 text-2xl font-bold tracking-tight">Page not found</h1>
    <p className="mt-3 text-base-content/60">
      The page you are looking for does not exist or has moved.
    </p>
    <Link href="/" className="btn btn-primary mt-6">
      Back to home
    </Link>
  </main>
);

export default NotFound;
