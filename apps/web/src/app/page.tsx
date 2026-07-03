import Link from "next/link";
import styles from "./page.module.scss";

export default function HomePage() {
  return (
    <div className={styles.hero}>
      <h1>Your Samay</h1>
      <p className={styles.subtitle}>
        Set app time limits on your phone. View weekly and daily usage analytics here when logged in.
      </p>
      <div className={styles.actions}>
        <Link href="/dashboard" className={styles.primaryBtn}>View dashboard</Link>
        <Link href="/login" className={styles.secondaryBtn}>Sign in</Link>
      </div>
    </div>
  );
}
