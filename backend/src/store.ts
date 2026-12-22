import { getFirestore } from "firebase-admin/firestore";
import { firebaseApp, hasServerCredentials } from "./firebase.ts";

/**
 * Atomic read-modify-write of one document. Every rule that must survive concurrent requests
 * (quota, rewards, purchase ownership) lives inside a single `update` callback.
 * The callback may run more than once, so it must be free of side effects.
 */
export interface Store {
  update<T extends object, R>(path: string, change: (current: T | null) => { next: T; result: R }): Promise<R>;
}

class FirestoreStore implements Store {
  private readonly db;

  constructor(app: NonNullable<ReturnType<typeof firebaseApp>>) {
    this.db = getFirestore(app);
  }

  update<T extends object, R>(path: string, change: (current: T | null) => { next: T; result: R }): Promise<R> {
    return this.db.runTransaction(async (transaction) => {
      const ref = this.db.doc(path);
      const snapshot = await transaction.get(ref);
      const { next, result } = change(snapshot.exists ? (snapshot.data() as T) : null);
      transaction.set(ref, next);
      return result;
    });
  }
}

/** Development only: state is lost on restart. JavaScript is single-threaded, so `change` is atomic. */
class MemoryStore implements Store {
  private readonly documents = new Map<string, string>();

  async update<T extends object, R>(path: string, change: (current: T | null) => { next: T; result: R }): Promise<R> {
    const current = this.documents.get(path);
    const { next, result } = change(current ? (JSON.parse(current) as T) : null);
    this.documents.set(path, JSON.stringify(next));
    return result;
  }
}

const app = firebaseApp();
export const storeName = app && hasServerCredentials ? "firestore" : "memory";
export const store: Store = app && hasServerCredentials ? new FirestoreStore(app) : new MemoryStore();
