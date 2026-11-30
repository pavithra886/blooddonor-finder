"""
Persistent MySQL Conversation Manager for AI Blood Guide
Stores per-user chat sessions and messages in MySQL (ai_conversations, ai_messages),
strictly enforcing user_id ownership on every operation and using parameterized SQL.
"""

import os
import json
import time
import uuid
from datetime import datetime
from typing import Dict, List, Optional, Any
import pymysql
from dotenv import load_dotenv

load_dotenv(os.path.join(os.path.dirname(__file__), ".env"))


class ConversationManager:
    def __init__(self):
        self._memory_fallback: Dict[str, Dict[str, Any]] = {}
        self._ensure_tables()

    def _get_conn(self):
        return pymysql.connect(
            host=os.getenv("DB_HOST", "127.0.0.1"),
            port=int(os.getenv("DB_PORT", "3306")),
            user=os.getenv("DB_USER", "root"),
            password=os.getenv("DB_PASS", ""),
            database=os.getenv("DB_NAME", "blood_donor_finder"),
            charset="utf8mb4",
            cursorclass=pymysql.cursors.DictCursor,
            autocommit=True
        )

    def _require_user_id(self, user_id: Optional[int]) -> int:
        if user_id is None or int(user_id) <= 0:
            raise PermissionError("Valid authenticated user_id (> 0) is required.")
        return int(user_id)

    def _ensure_tables(self):
        try:
            conn = self._get_conn()
            with conn.cursor() as cur:
                cur.execute("""
                    CREATE TABLE IF NOT EXISTS `ai_conversations` (
                        `id` VARCHAR(64) PRIMARY KEY,
                        `user_id` INT NOT NULL,
                        `title` VARCHAR(200) NOT NULL DEFAULT 'New Blood Guide Chat',
                        `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        INDEX `idx_ai_conv_user` (`user_id`, `updated_at`)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """)
                cur.execute("""
                    CREATE TABLE IF NOT EXISTS `ai_messages` (
                        `id` VARCHAR(64) PRIMARY KEY,
                        `conversation_id` VARCHAR(64) NOT NULL,
                        `role` ENUM('user', 'model') NOT NULL,
                        `content` TEXT NOT NULL,
                        `disclaimer` TEXT NULL,
                        `is_emergency` TINYINT(1) NOT NULL DEFAULT 0,
                        `sources_json` JSON NULL,
                        `followups_json` JSON NULL,
                        `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        INDEX `idx_ai_msg_conv` (`conversation_id`, `created_at`)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """)
            conn.close()
        except Exception as e:
            print(f"[AI ConversationManager] MySQL table init skipped ({e}); using memory fallback")

    def create_conversation(self, user_id: int, title: str = "New Blood Guide Chat", conv_id: Optional[str] = None) -> str:
        uid = self._require_user_id(user_id)
        cid = conv_id or f"chat_{uuid.uuid4().hex[:12]}"
        try:
            conn = self._get_conn()
            with conn.cursor() as cur:
                cur.execute("SELECT user_id FROM ai_conversations WHERE id = %s LIMIT 1", (cid,))
                existing = cur.fetchone()
                if existing:
                    if int(existing["user_id"]) != uid:
                        conn.close()
                        raise PermissionError("Unauthorized access to conversation.")
                    conn.close()
                    return cid

                cur.execute(
                    "INSERT INTO ai_conversations (id, user_id, title) VALUES (%s, %s, %s)",
                    (cid, uid, title[:200])
                )
            conn.close()
            return cid
        except PermissionError:
            raise
        except Exception:
            if cid in self._memory_fallback and int(self._memory_fallback[cid]["user_id"]) != uid:
                raise PermissionError("Unauthorized access to conversation.")
            now = datetime.utcnow().isoformat() + "Z"
            self._memory_fallback[cid] = {
                "id": cid, "user_id": uid, "title": title,
                "created_at": now, "updated_at": now, "messages": []
            }
            return cid

    def get_conversation(self, conv_id: str, user_id: int) -> Optional[Dict[str, Any]]:
        uid = self._require_user_id(user_id)
        try:
            conn = self._get_conn()
            with conn.cursor() as cur:
                cur.execute(
                    "SELECT * FROM ai_conversations WHERE id = %s AND user_id = %s LIMIT 1",
                    (conv_id, uid)
                )
                conv = cur.fetchone()
                if not conv:
                    conn.close()
                    return None
                cur.execute(
                    "SELECT * FROM ai_messages WHERE conversation_id = %s ORDER BY created_at ASC, id ASC",
                    (conv_id,)
                )
                rows = cur.fetchall()
            conn.close()
            messages = [
                {
                    "id": r["id"],
                    "role": r["role"],
                    "content": r["content"],
                    "disclaimer": r.get("disclaimer") or "",
                    "is_emergency": bool(r.get("is_emergency")),
                    "sources": json.loads(r["sources_json"]) if r.get("sources_json") else [],
                    "suggested_followups": json.loads(r["followups_json"]) if r.get("followups_json") else [],
                    "timestamp": r["created_at"].isoformat() if hasattr(r["created_at"], "isoformat") else str(r["created_at"])
                }
                for r in rows
            ]
            return {
                "id": conv["id"],
                "user_id": conv["user_id"],
                "title": conv["title"],
                "messages": messages
            }
        except Exception:
            conv = self._memory_fallback.get(conv_id)
            if conv and int(conv.get("user_id", 0)) == uid:
                return conv
            return None

    def list_conversations(self, user_id: int) -> List[Dict[str, Any]]:
        uid = self._require_user_id(user_id)
        try:
            conn = self._get_conn()
            with conn.cursor() as cur:
                cur.execute(
                    """
                    SELECT c.id, c.title, c.updated_at,
                           COUNT(m.id) AS message_count,
                           (SELECT content FROM ai_messages m2 WHERE m2.conversation_id = c.id ORDER BY m2.created_at DESC LIMIT 1) AS last_message
                    FROM ai_conversations c
                    LEFT JOIN ai_messages m ON m.conversation_id = c.id
                    WHERE c.user_id = %s
                    GROUP BY c.id
                    ORDER BY c.updated_at DESC
                    LIMIT 30
                    """,
                    (uid,)
                )
                rows = cur.fetchall()
            conn.close()
            return [
                {
                    "id": r["id"],
                    "title": r["title"],
                    "message_count": int(r["message_count"] or 0),
                    "last_message": r.get("last_message") or "",
                    "updated_at": r["updated_at"].isoformat() if hasattr(r["updated_at"], "isoformat") else str(r["updated_at"])
                }
                for r in rows
            ]
        except Exception:
            return [
                {
                    "id": c["id"],
                    "title": c.get("title", "Blood Guide Chat"),
                    "message_count": len(c.get("messages", [])),
                    "last_message": c["messages"][-1]["content"] if c.get("messages") else "",
                    "updated_at": c.get("updated_at", "")
                }
                for c in self._memory_fallback.values()
                if int(c.get("user_id", 0)) == uid
            ]

    def add_message(
        self,
        conv_id: str,
        role: str,
        content: str,
        user_id: int,
        disclaimer: str = "",
        is_emergency: bool = False,
        sources: Optional[List[str]] = None,
        suggested_followups: Optional[List[str]] = None
    ) -> Dict[str, Any]:
        uid = self._require_user_id(user_id)
        ts_us = max(int(time.time() * 1_000_000), getattr(self, "_last_msg_ts", 0) + 1)
        self._last_msg_ts = ts_us
        msg_id = f"msg_{ts_us}_{uuid.uuid4().hex[:4]}"
        sources = sources or []
        suggested_followups = suggested_followups or []
        try:
            conn = self._get_conn()
            with conn.cursor() as cur:
                cur.execute("SELECT user_id, title FROM ai_conversations WHERE id = %s LIMIT 1", (conv_id,))
                conv = cur.fetchone()
                if not conv:
                    self.create_conversation(user_id=uid, conv_id=conv_id)
                    conv = {"user_id": uid, "title": "New Blood Guide Chat"}
                elif int(conv["user_id"]) != uid:
                    conn.close()
                    raise PermissionError("Unauthorized: conversation belongs to another user.")

                cur.execute(
                    """
                    INSERT INTO ai_messages (id, conversation_id, role, content, disclaimer, is_emergency, sources_json, followups_json)
                    VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
                    """,
                    (
                        msg_id, conv_id, role, content, disclaimer,
                        1 if is_emergency else 0,
                        json.dumps(sources),
                        json.dumps(suggested_followups)
                    )
                )

                if role == "user" and conv.get("title") in ["New Blood Guide Chat", "Untitled"]:
                    words = content.split()
                    new_title = (" ".join(words[:6]) + ("..." if len(words) > 6 else "")).capitalize()
                    cur.execute(
                        "UPDATE ai_conversations SET title = %s, updated_at = NOW() WHERE id = %s AND user_id = %s",
                        (new_title[:200], conv_id, uid)
                    )
                else:
                    cur.execute(
                        "UPDATE ai_conversations SET updated_at = NOW() WHERE id = %s AND user_id = %s",
                        (conv_id, uid)
                    )
            conn.close()
        except PermissionError:
            raise
        except Exception:
            if conv_id not in self._memory_fallback:
                self.create_conversation(user_id=uid, conv_id=conv_id)
            elif int(self._memory_fallback[conv_id].get("user_id", 0)) != uid:
                raise PermissionError("Unauthorized: conversation belongs to another user.")
            self._memory_fallback[conv_id]["messages"].append({
                "id": msg_id, "role": role, "content": content,
                "disclaimer": disclaimer, "is_emergency": is_emergency,
                "sources": sources, "suggested_followups": suggested_followups
            })
        return {"id": msg_id, "role": role, "content": content}

    def get_history_for_llm(self, conv_id: str, user_id: int, limit: int = 6) -> List[Dict[str, str]]:
        conv = self.get_conversation(conv_id, user_id=user_id)
        if not conv:
            return []
        return [
            {"role": m.get("role", "user"), "content": m.get("content", "")}
            for m in conv.get("messages", [])[-limit:]
        ]

    def pop_last_model_message(self, conv_id: str, user_id: int) -> bool:
        uid = self._require_user_id(user_id)
        try:
            conn = self._get_conn()
            with conn.cursor() as cur:
                cur.execute(
                    "SELECT id FROM ai_conversations WHERE id = %s AND user_id = %s LIMIT 1",
                    (conv_id, uid)
                )
                if not cur.fetchone():
                    conn.close()
                    return False
                cur.execute(
                    "SELECT id, role FROM ai_messages WHERE conversation_id = %s ORDER BY created_at DESC, id DESC LIMIT 1",
                    (conv_id,)
                )
                row = cur.fetchone()
                if row and row["role"] == "model":
                    cur.execute("DELETE FROM ai_messages WHERE id = %s", (row["id"],))
            conn.close()
            return True
        except Exception:
            conv = self._memory_fallback.get(conv_id)
            if conv and int(conv.get("user_id", 0)) == uid and conv["messages"] and conv["messages"][-1]["role"] == "model":
                conv["messages"].pop()
                return True
            return False

    def clear_conversation(self, conv_id: str, user_id: int) -> bool:
        uid = self._require_user_id(user_id)
        try:
            conn = self._get_conn()
            with conn.cursor() as cur:
                cur.execute(
                    "SELECT id FROM ai_conversations WHERE id = %s AND user_id = %s LIMIT 1",
                    (conv_id, uid)
                )
                if not cur.fetchone():
                    conn.close()
                    return False
                cur.execute(
                    """
                    DELETE m FROM ai_messages m
                    INNER JOIN ai_conversations c ON c.id = m.conversation_id
                    WHERE m.conversation_id = %s AND c.user_id = %s
                    """,
                    (conv_id, uid)
                )
                cur.execute(
                    "UPDATE ai_conversations SET updated_at = NOW() WHERE id = %s AND user_id = %s",
                    (conv_id, uid)
                )
            conn.close()
            return True
        except Exception:
            conv = self._memory_fallback.get(conv_id)
            if conv and int(conv.get("user_id", 0)) == uid:
                conv["messages"] = []
                return True
            return False

    def delete_conversation(self, conv_id: str, user_id: int) -> bool:
        uid = self._require_user_id(user_id)
        try:
            conn = self._get_conn()
            with conn.cursor() as cur:
                cur.execute(
                    "DELETE FROM ai_conversations WHERE id = %s AND user_id = %s",
                    (conv_id, uid)
                )
                deleted = cur.rowcount > 0
            conn.close()
            return deleted
        except Exception:
            conv = self._memory_fallback.get(conv_id)
            if conv and int(conv.get("user_id", 0)) == uid:
                del self._memory_fallback[conv_id]
                return True
            return False


conversation_manager = ConversationManager()
