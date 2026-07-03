import { Router } from "express";
import { z } from "zod";
import { prisma } from "../lib/prisma.js";
import { AuthRequest, authMiddleware } from "../middleware/auth.js";

const router = Router();

const dateRangeSchema = z.object({
  from: z.string().date(),
  to: z.string().date(),
});

router.get("/daily", authMiddleware, async (req: AuthRequest, res) => {
  const parsed = dateRangeSchema.safeParse(req.query);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.flatten() });
    return;
  }

  const userId = req.user!.userId;
  const from = new Date(parsed.data.from);
  const to = new Date(parsed.data.to);
  to.setHours(23, 59, 59, 999);

  const sessions = await prisma.usageSession.findMany({
    where: {
      userId,
      startedAt: { gte: from, lte: to },
    },
    include: { appLimit: true },
  });

  const rollupMap = new Map<string, {
    date: string;
    appId: string;
    platformAppToken: string;
    appName: string;
    totalSeconds: number;
  }>();

  for (const session of sessions) {
    const date = session.startedAt.toISOString().slice(0, 10);
    const key = `${date}:${session.appId}`;
    const existing = rollupMap.get(key);
    if (existing) {
      existing.totalSeconds += session.durationSeconds;
    } else {
      rollupMap.set(key, {
        date,
        appId: session.appId,
        platformAppToken: session.platformAppToken ?? session.appLimit.platformAppToken,
        appName: session.appLimit.appName ?? "Unknown",
        totalSeconds: session.durationSeconds,
      });
    }
  }

  const rollups = Array.from(rollupMap.values());
  const totalSeconds = rollups.reduce((sum, r) => sum + r.totalSeconds, 0);

  res.json({ rollups, totalSeconds });
});

router.get("/weekly", authMiddleware, async (req: AuthRequest, res) => {
  const parsed = dateRangeSchema.safeParse(req.query);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.flatten() });
    return;
  }

  const userId = req.user!.userId;
  const from = new Date(parsed.data.from);
  const to = new Date(parsed.data.to);
  to.setHours(23, 59, 59, 999);

  const sessions = await prisma.usageSession.findMany({
    where: {
      userId,
      startedAt: { gte: from, lte: to },
    },
    include: { appLimit: true },
  });

  function weekStart(date: Date): string {
    const d = new Date(date);
    const day = d.getDay();
    const diff = d.getDate() - day + (day === 0 ? -6 : 1);
    d.setDate(diff);
    return d.toISOString().slice(0, 10);
  }

  const rollupMap = new Map<string, {
    weekStart: string;
    appId: string;
    platformAppToken: string;
    appName: string;
    totalSeconds: number;
  }>();

  for (const session of sessions) {
    const ws = weekStart(session.startedAt);
    const key = `${ws}:${session.appId}`;
    const existing = rollupMap.get(key);
    if (existing) {
      existing.totalSeconds += session.durationSeconds;
    } else {
      rollupMap.set(key, {
        weekStart: ws,
        appId: session.appId,
        platformAppToken: session.platformAppToken ?? session.appLimit.platformAppToken,
        appName: session.appLimit.appName ?? "Unknown",
        totalSeconds: session.durationSeconds,
      });
    }
  }

  const rollups = Array.from(rollupMap.values());
  const totalSeconds = rollups.reduce((sum, r) => sum + r.totalSeconds, 0);

  res.json({ rollups, totalSeconds });
});

export default router;
