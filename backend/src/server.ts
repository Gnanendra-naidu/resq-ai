import "dotenv/config";
import path from "node:path";
import { pathToFileURL } from "node:url";
import cors from "cors";
import express from "express";
import helmet from "helmet";
import { createDatabase } from "./db/schema.js";
import { createApiRouter } from "./routes/api.js";

export async function createApp(
  sqlitePath = process.env.SQLITE_PATH || "./resq_backend.db",
  databaseUrl = process.env.DATABASE_URL?.trim() || ""
) {
  const db = await createDatabase(sqlitePath, databaseUrl);
  const app = express();

  app.use(helmet());
  app.use(cors());
  app.use(express.json({ limit: "1mb" }));
  app.use("/api", createApiRouter(db));

  return { app, db };
}

const isMainModule = process.argv[1]
  ? import.meta.url === pathToFileURL(path.resolve(process.argv[1])).href
  : false;
if (isMainModule) {
  const port = Number(process.env.PORT || 4000);
  createApp().then(({ app, db }) => {
    app.listen(port, "0.0.0.0", () => {
      console.log(`RESQ AI Backend listening on http://0.0.0.0:${port}/api (db=${db.driverName})`);
    });
  });
}
