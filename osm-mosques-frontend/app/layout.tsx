import type { ReactNode } from "react";
import { MessagesProvider } from "@/lib/i18n";
import "./globals.css";

// English as served; the provider sets language, direction and title in the browser.
export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="en" dir="ltr" suppressHydrationWarning>
      <body>
        <MessagesProvider>{children}</MessagesProvider>
      </body>
    </html>
  );
}
