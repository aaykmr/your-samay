"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement,
} from "chart.js";
import { Bar, Doughnut } from "react-chartjs-2";
import {
  clearAuth,
  dateRange,
  formatDuration,
  getDailyAnalytics,
  getStoredUser,
  getWeeklyAnalytics,
  isAuthenticated,
  type DailyRollup,
  type WeeklyRollup,
} from "@/lib/api";
import styles from "./dashboard.module.scss";

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend, ArcElement);

export default function DashboardPage() {
  const router = useRouter();
  const [daily, setDaily] = useState<DailyRollup[]>([]);
  const [weekly, setWeekly] = useState<WeeklyRollup[]>([]);
  const [dailyTotal, setDailyTotal] = useState(0);
  const [weeklyTotal, setWeeklyTotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const user = getStoredUser();

  useEffect(() => {
    if (!isAuthenticated()) {
      router.replace("/login");
      return;
    }
    loadData();
  }, [router]);

  async function loadData() {
    setLoading(true);
    setError(null);
    try {
      const weekRange = dateRange(7);
      const monthRange = dateRange(30);
      const [dailyRes, weeklyRes] = await Promise.all([
        getDailyAnalytics(weekRange.from, weekRange.to),
        getWeeklyAnalytics(monthRange.from, monthRange.to),
      ]);
      setDaily(dailyRes.rollups);
      setDailyTotal(dailyRes.totalSeconds);
      setWeekly(weeklyRes.rollups);
      setWeeklyTotal(weeklyRes.totalSeconds);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to load analytics");
    } finally {
      setLoading(false);
    }
  }

  function handleLogout() {
    clearAuth();
    router.push("/login");
  }

  const dailyByApp = aggregateByApp(daily);
  const weeklyByApp = aggregateByAppWeekly(weekly);

  const barData = {
    labels: dailyByApp.map((d) => d.appName),
    datasets: [
      {
        label: "Minutes",
        data: dailyByApp.map((d) => Math.round(d.totalSeconds / 60)),
        backgroundColor: "#6c63ff",
        borderRadius: 6,
      },
    ],
  };

  const doughnutData = {
    labels: weeklyByApp.map((d) => d.appName),
    datasets: [
      {
        data: weeklyByApp.map((d) => d.totalSeconds),
        backgroundColor: ["#6c63ff", "#a29bfe", "#74b9ff", "#fd79a8", "#ffeaa7", "#55efc4"],
      },
    ],
  };

  if (loading) {
    return <p className={styles.loading}>Loading analytics…</p>;
  }

  return (
    <div className={styles.dashboard}>
      <div className={styles.topBar}>
        <div>
          <h1>Dashboard</h1>
          {user && <p className={styles.email}>{user.email}</p>}
        </div>
        <button onClick={handleLogout} className={styles.logoutBtn}>Logout</button>
      </div>

      {error && <p className={styles.error}>{error}</p>}

      <div className={styles.stats}>
        <div className={styles.statCard}>
          <span className={styles.statLabel}>Last 7 days</span>
          <span className={styles.statValue}>{formatDuration(dailyTotal)}</span>
        </div>
        <div className={styles.statCard}>
          <span className={styles.statLabel}>Last 30 days</span>
          <span className={styles.statValue}>{formatDuration(weeklyTotal)}</span>
        </div>
      </div>

      <div className={styles.charts}>
        <div className={styles.chartCard}>
          <h2>Daily usage by app</h2>
          {dailyByApp.length > 0 ? (
            <Bar data={barData} options={{ responsive: true, plugins: { legend: { display: false } } }} />
          ) : (
            <p className={styles.empty}>No usage data yet. Sync from the mobile app after logging in.</p>
          )}
        </div>
        <div className={styles.chartCard}>
          <h2>Weekly breakdown</h2>
          {weeklyByApp.length > 0 ? (
            <Doughnut data={doughnutData} options={{ responsive: true }} />
          ) : (
            <p className={styles.empty}>No weekly data available.</p>
          )}
        </div>
      </div>

      <div className={styles.tableCard}>
        <h2>Per-app totals (7 days)</h2>
        <table className={styles.table}>
          <thead>
            <tr>
              <th>App</th>
              <th>Time</th>
            </tr>
          </thead>
          <tbody>
            {dailyByApp.map((row) => (
              <tr key={row.appName}>
                <td>{row.appName}</td>
                <td>{formatDuration(row.totalSeconds)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

function aggregateByApp(rollups: DailyRollup[]) {
  const map = new Map<string, { appName: string; totalSeconds: number }>();
  for (const r of rollups) {
    const existing = map.get(r.appId);
    if (existing) existing.totalSeconds += r.totalSeconds;
    else map.set(r.appId, { appName: r.appName, totalSeconds: r.totalSeconds });
  }
  return Array.from(map.values()).sort((a, b) => b.totalSeconds - a.totalSeconds);
}

function aggregateByAppWeekly(rollups: WeeklyRollup[]) {
  const map = new Map<string, { appName: string; totalSeconds: number }>();
  for (const r of rollups) {
    const existing = map.get(r.appId);
    if (existing) existing.totalSeconds += r.totalSeconds;
    else map.set(r.appId, { appName: r.appName, totalSeconds: r.totalSeconds });
  }
  return Array.from(map.values()).sort((a, b) => b.totalSeconds - a.totalSeconds);
}
