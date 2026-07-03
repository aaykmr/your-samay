import { Router } from "express";
import { z } from "zod";
import { prisma } from "../lib/prisma.js";
import { AuthRequest, authMiddleware } from "../middleware/auth.js";

const router = Router();

const limitSchema = z.object({
  id: z.string().uuid(),
  platformAppToken: z.string(),
  appName: z.string().optional(),
  dailyLimitSeconds: z.number().int().min(0),
  enabled: z.boolean(),
  updatedAt: z.string().datetime(),
});

const syncLimitsSchema = z.object({
  deviceId: z.string(),
  lastSyncAt: z.string().datetime().optional(),
  limits: z.array(limitSchema),
});

router.post("/limits", authMiddleware, async (req: AuthRequest, res) => {
  const parsed = syncLimitsSchema.safeParse(req.body);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.flatten() });
    return;
  }

  const userId = req.user!.userId;
  const { deviceId, limits } = parsed.data;

  await prisma.device.upsert({
    where: { userId_deviceId: { userId, deviceId } },
    create: { userId, deviceId },
    update: {},
  });

  const conflicts: z.infer<typeof limitSchema>[] = [];
  let synced = 0;

  for (const limit of limits) {
    const existing = await prisma.appLimit.findUnique({
      where: { userId_platformAppToken: { userId, platformAppToken: limit.platformAppToken } },
    });

    const clientUpdated = new Date(limit.updatedAt);
    if (existing && existing.updatedAt > clientUpdated) {
      conflicts.push({
        id: existing.id,
        platformAppToken: existing.platformAppToken,
        appName: existing.appName ?? undefined,
        dailyLimitSeconds: existing.dailyLimitSeconds,
        enabled: existing.enabled,
        updatedAt: existing.updatedAt.toISOString(),
      });
      continue;
    }

    await prisma.appLimit.upsert({
      where: { userId_platformAppToken: { userId, platformAppToken: limit.platformAppToken } },
      create: {
        id: limit.id,
        userId,
        platformAppToken: limit.platformAppToken,
        appName: limit.appName,
        dailyLimitSeconds: limit.dailyLimitSeconds,
        enabled: limit.enabled,
        updatedAt: clientUpdated,
      },
      update: {
        appName: limit.appName,
        dailyLimitSeconds: limit.dailyLimitSeconds,
        enabled: limit.enabled,
        updatedAt: clientUpdated,
      },
    });
    synced++;
  }

  res.json({ synced, conflicts });
});

const sessionSchema = z.object({
  eventId: z.string().uuid(),
  appId: z.string().uuid(),
  platformAppToken: z.string().optional(),
  startedAt: z.string().datetime(),
  endedAt: z.string().datetime(),
  durationSeconds: z.number().int().min(0),
});

const syncUsageSchema = z.object({
  deviceId: z.string(),
  sessions: z.array(sessionSchema),
});

router.post("/usage", authMiddleware, async (req: AuthRequest, res) => {
  const parsed = syncUsageSchema.safeParse(req.body);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.flatten() });
    return;
  }

  const userId = req.user!.userId;
  const { deviceId, sessions } = parsed.data;

  await prisma.device.upsert({
    where: { userId_deviceId: { userId, deviceId } },
    create: { userId, deviceId },
    update: {},
  });

  let accepted = 0;
  let duplicates = 0;

  for (const session of sessions) {
    const existing = await prisma.usageSession.findUnique({
      where: { eventId: session.eventId },
    });
    if (existing) {
      duplicates++;
      continue;
    }

    const appLimit = await prisma.appLimit.findFirst({
      where: { id: session.appId, userId },
    });
    if (!appLimit) continue;

    await prisma.usageSession.create({
      data: {
        eventId: session.eventId,
        userId,
        appId: session.appId,
        platformAppToken: session.platformAppToken,
        startedAt: new Date(session.startedAt),
        endedAt: new Date(session.endedAt),
        durationSeconds: session.durationSeconds,
      },
    });
    accepted++;
  }

  res.json({ accepted, duplicates });
});

export default router;
