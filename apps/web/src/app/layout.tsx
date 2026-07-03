import type { Metadata } from "next";
import "@/styles/globals.scss";
import styles from "./layout.module.scss";

export const metadata: Metadata = {
  title: "Your Samay",
  description: "Screen time analytics dashboard",
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en">
      <body className={styles.body}>
        <header className={styles.header}>
          <a href="/" className={styles.logo}>Your Samay</a>
          <nav className={styles.nav}>
            <a href="/dashboard">Dashboard</a>
            <a href="/login">Login</a>
          </nav>
        </header>
        <main className={styles.main}>{children}</main>
      </body>
    </html>
  );
}
