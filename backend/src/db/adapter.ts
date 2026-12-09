import { DatabaseSync, type SQLInputValue } from "node:sqlite";
import { Pool } from "pg";

export interface DbRunResult {
  changes: number;
}

export interface DbAdapter {
  readonly driverName: "supabase-postgres" | "sqlite";
  exec(sql: string): Promise<void>;
  queryAll<T = Record<string, unknown>>(sql: string, params?: unknown[]): Promise<T[]>;
  queryOne<T = Record<string, unknown>>(sql: string, params?: unknown[]): Promise<T | undefined>;
  execute(sql: string, params?: unknown[]): Promise<DbRunResult>;
  close(): Promise<void>;
}

export class SqliteDbAdapter implements DbAdapter {
  readonly driverName = "sqlite" as const;
  private readonly db: DatabaseSync;

  constructor(dbPath: string) {
    this.db = new DatabaseSync(dbPath);
    this.db.exec("PRAGMA foreign_keys = ON;");
  }

  private toSqliteSql(sql: string): string {
    return sql.replace(/\$\d+/g, "?");
  }

  private toSqliteParams(params: unknown[]): SQLInputValue[] {
    return params.map((v) => {
      if (typeof v === "boolean") return v ? 1 : 0;
      if (v === undefined) return null;
      return v as SQLInputValue;
    });
  }

  async exec(sql: string): Promise<void> {
    this.db.exec(sql);
  }

  async queryAll<T = Record<string, unknown>>(sql: string, params: unknown[] = []): Promise<T[]> {
    const stmt = this.db.prepare(this.toSqliteSql(sql));
    return stmt.all(...this.toSqliteParams(params)) as T[];
  }

  async queryOne<T = Record<string, unknown>>(sql: string, params: unknown[] = []): Promise<T | undefined> {
    const stmt = this.db.prepare(this.toSqliteSql(sql));
    return stmt.get(...this.toSqliteParams(params)) as T | undefined;
  }

  async execute(sql: string, params: unknown[] = []): Promise<DbRunResult> {
    const stmt = this.db.prepare(this.toSqliteSql(sql));
    const res = stmt.run(...this.toSqliteParams(params));
    return { changes: Number(res.changes) };
  }

  async close(): Promise<void> {
    this.db.close();
  }
}

export class PostgresDbAdapter implements DbAdapter {
  readonly driverName = "supabase-postgres" as const;
  private readonly pool: Pool;

  constructor(connectionString: string) {
    this.pool = new Pool({
      connectionString,
      ssl: connectionString.includes("localhost") || connectionString.includes("127.0.0.1")
        ? false
        : { rejectUnauthorized: false }
    });
  }

  async exec(sql: string): Promise<void> {
    await this.pool.query(sql);
  }

  async queryAll<T = Record<string, unknown>>(sql: string, params: unknown[] = []): Promise<T[]> {
    const res = await this.pool.query(sql, params);
    return res.rows as T[];
  }

  async queryOne<T = Record<string, unknown>>(sql: string, params: unknown[] = []): Promise<T | undefined> {
    const res = await this.pool.query(sql, params);
    return res.rows[0] as T | undefined;
  }

  async execute(sql: string, params: unknown[] = []): Promise<DbRunResult> {
    const res = await this.pool.query(sql, params);
    return { changes: res.rowCount ?? 0 };
  }

  async close(): Promise<void> {
    await this.pool.end();
  }
}
