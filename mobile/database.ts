
import * as SQLite from "expo-sqlite";

export interface CachedProject {
  id: number;
  name: string;
  description: string | null;
  createdAt: string;
  githubOwner: string | null;
  githubRepo: string | null;
  githubUrl: string | null;
  githubDefaultBranch: string | null;
}

export interface CachedIssue {
  id: number;
  projectId: number;
  title: string;
  description: string | null;
  status: string;
  priority: string;
  assigneeId: number | null;
  assigneeName: string | null;
  createdAt: string;
}

let database: SQLite.SQLiteDatabase | null = null;

export async function getDatabase() {
  if (!database) {
    database = await SQLite.openDatabaseAsync("devtrack.db");
  }

  return database;
}

export async function initializeDatabase() {
  const db = await getDatabase();

  await db.execAsync(`
    CREATE TABLE IF NOT EXISTS projects (
      id INTEGER PRIMARY KEY NOT NULL,
      name TEXT NOT NULL,
      description TEXT,
      createdAt TEXT,
      githubOwner TEXT,
      githubRepo TEXT,
      githubUrl TEXT,
      githubDefaultBranch TEXT
    );

    CREATE TABLE IF NOT EXISTS issues (
      id INTEGER NOT NULL,
      projectId INTEGER NOT NULL,
      title TEXT NOT NULL,
      description TEXT,
      status TEXT,
      priority TEXT,
      assigneeId INTEGER,
      assigneeName TEXT,
      createdAt TEXT,
      PRIMARY KEY (id, projectId)
    );
  `);
}

export async function saveProjects(projects: CachedProject[]) {
  const db = await getDatabase();

  await db.withTransactionAsync(async () => {
    for (const project of projects) {
      await db.runAsync(
        `INSERT OR REPLACE INTO projects
        (id, name, description, createdAt, githubOwner,
         githubRepo, githubUrl, githubDefaultBranch)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
        [
          project.id,
          project.name,
          project.description ?? null,
          project.createdAt ?? "",
          project.githubOwner ?? null,
          project.githubRepo ?? null,
          project.githubUrl ?? null,
          project.githubDefaultBranch ?? null,
        ]
      );
    }
  });
}

export async function getProjects(): Promise<CachedProject[]> {
  const db = await getDatabase();

  return db.getAllAsync<CachedProject>(
    "SELECT * FROM projects ORDER BY id DESC"
  );
}

export async function saveIssues(
  projectId: number,
  issues: CachedIssue[]
) {
  const db = await getDatabase();

  await db.withTransactionAsync(async () => {
    // Replace the cached issue list for this project.
    await db.runAsync(
      "DELETE FROM issues WHERE projectId = ?",
      [projectId]
    );

    for (const issue of issues) {
      await db.runAsync(
        `INSERT OR REPLACE INTO issues
        (id, projectId, title, description, status, priority,
         assigneeId, assigneeName, createdAt)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
        [
          issue.id,
          projectId,
          issue.title,
          issue.description ?? null,
          issue.status,
          issue.priority,
          issue.assigneeId ?? null,
          issue.assigneeName ?? null,
          issue.createdAt ?? "",
        ]
      );
    }
  });
}

export async function getIssues(
  projectId: number
): Promise<CachedIssue[]> {
  const db = await getDatabase();

  return db.getAllAsync<CachedIssue>(
    "SELECT * FROM issues WHERE projectId = ? ORDER BY createdAt DESC",
    [projectId]
  );
}
