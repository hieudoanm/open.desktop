'use client';

import Link from 'next/link';
import type { FC } from 'react';

const ErrorPage: FC<{ error: Error & { digest?: string }; reset: () => void }> = ({
  reset,
}) => (
  <main className="mx-auto flex max-w-xl flex-col items-center px-6 py-24 text-center">
    <h1 className="text-3xl font-bold tracking-tight">Something went wrong</h1>
    <p className="mt-3 text-base-content/60">
      An unexpected error occurred while rendering this page.
    </p>
    <div className="mt-6 flex gap-3">
      <button type="button" onClick={reset} className="btn btn-primary">
        Try again
      </button>
      <Link href="/" className="btn btn-outline">
        Back to home
      </Link>
    </div>
  </main>
);

export default ErrorPage;
