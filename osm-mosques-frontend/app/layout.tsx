import type { Metadata } from "next";
import type { ReactNode } from "react";
import { direction, locale, messages } from "@/lib/messages";
import "./globals.css";

export const metadata: Metadata = { title: messages.title };

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang={locale} dir={direction}>
      <body>{children}</body>
    </html>
  );
}
