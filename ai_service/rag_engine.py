"""
RAG Conversational Engine for AI Blood Guide
Uses Sentence Transformers + FAISS vector retrieval + Gemini API for grounded,
context-aware medical answers with source citations.
"""

import os
import re
from typing import List, Dict, Any, Optional
from dotenv import load_dotenv

from knowledge_base import MEDICAL_KNOWLEDGE_DOCS
from vector_store import FaissVectorStore

load_dotenv(os.path.join(os.path.dirname(__file__), ".env"))

SAFETY_DISCLAIMER = (
    "⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. "
    "It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. "
    "In a medical emergency, call 112 / 108 or proceed to the nearest emergency department."
)

ACUTE_EMERGENCY_KEYWORDS = [
    "bleeding heavily", "severe accident", "dying", "chest pain", "unconscious",
    "cardiac arrest", "massive hemorrhage", "loss of consciousness", "urgent transfusion now",
    "profuse bleeding", "emergency room immediately", "stab wound", "gunshot"
]

OUT_OF_DOMAIN_KEYWORDS = [
    "python", "javascript", "code", "programming", "cricket", "football",
    "recipe", "cake", "weather forecast", "bitcoin", "crypto", "stock price",
    "movie", "song", "actor", "homework", "math equation", "write an essay",
    "capital of", "who is the president", "joke", "funny story"
]


class BloodRagEngine:
    def __init__(self):
        self.docs = MEDICAL_KNOWLEDGE_DOCS
        self.vector_store = FaissVectorStore()

    def _get_gemini_key(self) -> Optional[str]:
        load_dotenv(os.path.join(os.path.dirname(__file__), ".env"), override=True)
        key = (os.getenv("GEMINI_API_KEY") or "").strip().strip('"').strip("'")
        if not key or key in ("your_actual_api_key", "PASTE_YOUR_REAL_AIZA_KEY_HERE"):
            return None
        return key

    def is_acute_emergency(self, query: str) -> bool:
        q_lower = query.lower()
        return any(kw in q_lower for kw in ACUTE_EMERGENCY_KEYWORDS)

    def is_out_of_domain(self, query: str) -> bool:
        q_lower = query.lower()
        blood_terms = [
            "blood", "donor", "donate", "rh", "abo", "platelet", "plasma", "haemoglobin",
            "hemoglobin", "transfusion", "hospital", "patient", "tattoo", "vein", "antigen",
            "antibody", "circulation", "artery", "capillary", "heart", "ferritin", "anemia",
            "bombay", "deferral", "screening", "leukocyte", "erythrocyte", "thrombocyte",
            "recipient", "compatibility", "needle", "alcohol", "smoking", "diet", "piercing",
            "o+", "o-", "a+", "a-", "b+", "b-", "ab+", "ab-", "iron", "eligible", "eligibility"
        ]
        if any(bt in q_lower for bt in blood_terms):
            return False
        return any(kw in q_lower for kw in OUT_OF_DOMAIN_KEYWORDS)

    def is_unclear_or_too_short(self, query: str) -> bool:
        clean = re.sub(r'[^a-zA-Z0-9\+\-\s]', '', query).strip()
        tokens = clean.split()
        valid_singles = [
            "o+", "o-", "a+", "a-", "b+", "b-", "ab+", "ab-", "blood", "tattoo",
            "plasma", "platelet", "hb", "hemoglobin", "haemoglobin", "bombay", "rh"
        ]
        if len(tokens) <= 1 and clean.lower() not in valid_singles:
            return True
        vague_phrases = ["what", "tell me", "explain", "is that", "how", "why", "hello", "hi", "hey", "help", "please"]
        return clean.lower() in vague_phrases

    def resolve_coreference(self, query: str, history: List[Dict[str, str]]) -> str:
        """Resolves follow-up pronouns and ellipsis using recent conversation history."""
        if not history:
            return query

        q_lower = query.lower().strip()
        last_user = ""
        last_bot = ""
        for item in reversed(history):
            role = item.get("role", "")
            content = item.get("content", "").lower()
            if role in ["user", "human"] and not last_user:
                last_user = content
            elif role in ["model", "assistant"] and not last_bot:
                last_bot = content
            if last_user and last_bot:
                break

        combined_context = f"{last_user} {last_bot}"

        active_group = None
        for grp in ["o+", "o-", "a+", "a-", "b+", "b-", "ab+", "ab-", "o positive", "o negative", "a positive", "a negative", "b positive", "b negative", "ab positive", "ab negative", "bombay"]:
            if grp in combined_context:
                active_group = grp.upper().replace(" POSITIVE", "+").replace(" NEGATIVE", "-")
                break

        if re.search(r'\b(they|them|their)\b', q_lower) and active_group:
            resolved = re.sub(r'\bthey\b', f"{active_group} donors", q_lower)
            resolved = re.sub(r'\bthem\b', f"{active_group} donors", resolved)
            resolved = re.sub(r'\btheir\b', f"{active_group} donor's", resolved)
            return resolved

        match_group = re.search(r'\b(o\+|o\-|a\+|a\-|b\+|b\-|ab\+|ab\-)\b', q_lower)
        if ("what about" in q_lower or "how about" in q_lower or q_lower.startswith("and ")) and match_group:
            target_grp = match_group.group(1).upper()
            return f"What is {target_grp} blood group compatibility and difference with other types?"

        if q_lower in ["is it safe?", "is it safe", "does it hurt?", "does it hurt", "is it painful?", "is it painful"]:
            if "tattoo" in combined_context:
                return "Is it safe to donate blood after getting a tattoo?"
            return "Is blood donation safe and does donating blood hurt?"

        if q_lower in ["how often?", "how often", "how many times?"]:
            return "How often can a person safely donate blood?"

        # Append last user topic for general short follow-ups (e.g., "what about ibuprofen?")
        if len(query.split()) <= 5 and last_user:
            return f"{query} (context: {last_user[:120]})"

        return query

    def query_gemini(self, prompt: str, history: List[Dict[str, str]], context: str) -> tuple[Optional[str], Optional[str], Optional[str]]:
        gemini_key = self._get_gemini_key()
        if not gemini_key:
            return None, "AI_CONFIGURATION_ERROR", "GEMINI_API_KEY is not configured. Please set a valid GEMINI_API_KEY in ai_service/.env."

        primary_model = (os.getenv("GEMINI_MODEL") or "gemini-flash-lite-latest").strip() or "gemini-flash-lite-latest"
        candidate_models = []
        for m in [
            primary_model,
            "gemini-flash-lite-latest",
            "gemini-flash-latest",
            "gemini-3.5-flash",
        ]:
            if m and m not in candidate_models:
                candidate_models.append(m)

        import httpx
        system_instruction = (
            "You are AI Blood Guide, a medical educational assistant for a Blood Donor Finder mobile app. "
            "Answer using the retrieved WHO / NBTC India / DGHS medical context below and the conversation history. "
            "Be concise, structured with bullet points, and medically accurate. "
            "Never diagnose diseases, never approve transfusions independently, and always remind users that "
            "final donor eligibility and compatibility require clinical screening and hospital cross-matching."
        )
        contents = []
        for h in history[-6:]:
            contents.append({
                "role": "user" if h.get("role") in ["user", "human"] else "model",
                "parts": [{"text": h.get("content", "")}]
            })
        contents.append({
            "role": "user",
            "parts": [{"text": f"Retrieved Medical Knowledge Context:\n{context}\n\nUser Question: {prompt}"}]
        })
        payload = {
            "contents": contents,
            "systemInstruction": {"parts": [{"text": system_instruction}]},
            "generationConfig": {
                "temperature": 0.2,
                "maxOutputTokens": 800,
            },
        }

        last_err = ("AI_GENERATION_ERROR", "Gemini API request failed.")
        for model_name in candidate_models:
            url = f"https://generativelanguage.googleapis.com/v1beta/models/{model_name}:generateContent?key={gemini_key}"
            req_timeout = 15.0
            try:
                with httpx.Client(timeout=req_timeout) as client:
                    resp = client.post(url, json=payload)
                    if resp.status_code == 200:
                        data = resp.json()
                        candidates = data.get("candidates", [])
                        if candidates:
                            parts = candidates[0].get("content", {}).get("parts", [])
                            if parts:
                                text = parts[0].get("text", "").strip()
                                if text:
                                    return text, None, None
                        last_err = ("AI_GENERATION_ERROR", "Gemini API returned an empty response.")
                        continue
                    if resp.status_code in (401, 403) or (resp.status_code == 400 and "API_KEY_INVALID" in resp.text):
                        return None, "AI_INVALID_API_KEY", "The configured GEMINI_API_KEY is invalid or lacks permission. Please verify ai_service/.env."
                    if resp.status_code == 400:
                        print(f"[AI RagEngine] Gemini API HTTP 400 on {model_name}: {resp.text[:200]}")
                        last_err = ("AI_GENERATION_ERROR", f"Gemini API rejected request on {model_name}.")
                        continue
                    if resp.status_code == 429:
                        last_err = ("AI_QUOTA_EXCEEDED", "Gemini API rate limit or quota exceeded. Please wait and try again.")
                        continue
                    if resp.status_code == 404:
                        last_err = ("AI_MODEL_ERROR", f"Gemini model '{model_name}' was not found. Check GEMINI_MODEL in ai_service/.env.")
                        continue
                    if resp.status_code == 503:
                        last_err = ("AI_OVERLOADED", "Gemini AI is temporarily experiencing high demand. Please try again shortly.")
                        continue
                    print(f"[AI RagEngine] Gemini API HTTP {resp.status_code} on {model_name}")
                    last_err = ("AI_GENERATION_ERROR", f"Gemini API returned HTTP {resp.status_code}.")
            except Exception as e:
                err_type = type(e).__name__
                if "Timeout" in err_type:
                    last_err = ("AI_TIMEOUT", "Gemini API request timed out. Please try again.")
                    continue
                print(f"[AI RagEngine] Gemini API call failed on {model_name}: {err_type}")
                last_err = ("AI_GENERATION_ERROR", "Gemini API request failed due to a network or service error.")
        return None, last_err[0], last_err[1]

    def generate_chat_response(self, user_message: str, history: Optional[List[Dict[str, str]]] = None) -> Dict[str, Any]:
        if history is None:
            history = []

        raw_query = user_message.strip()

        # 1. Acute Emergency Check
        if self.is_acute_emergency(raw_query):
            emergency_doc = next((d for d in self.docs if d["id"] == "emergency_guidelines"), None)
            return {
                "reply": emergency_doc["content"] if emergency_doc else "🚨 **IMMEDIATE EMERGENCY ALERT**: Call 112 / 108 immediately.",
                "disclaimer": SAFETY_DISCLAIMER,
                "is_emergency": True,
                "sources": ["National Trauma Guidelines", "WHO Emergency Protocols"],
                "suggested_followups": [
                    "How to request emergency blood donors nearby?",
                    "What are the 8 blood groups?",
                    "Who is eligible to donate blood?"
                ]
            }

        # 2. Out-of-Domain Guardrail
        if self.is_out_of_domain(raw_query):
            return {
                "reply": (
                    "👋 **Hello! I am your AI Blood Guide.**\n\n"
                    "I specialize in **blood groups, compatibility, donor eligibility, donation procedures, and transfusion safety**.\n\n"
                    "Please ask any question about blood donation or blood types!"
                ),
                "disclaimer": SAFETY_DISCLAIMER,
                "is_emergency": False,
                "sources": ["WHO Blood Education"],
                "suggested_followups": [
                    "What are the 8 blood groups?",
                    "What is O+ blood?",
                    "Can I donate blood if I have a tattoo?"
                ]
            }

        # 3. Unclear/Vague Query Check
        if self.is_unclear_or_too_short(raw_query):
            return {
                "reply": (
                    "❓ **Could you please clarify your question?**\n\n"
                    "For example:\n"
                    "• *'What is O+ blood and who can receive it?'*\n"
                    "• *'How long after getting a tattoo can I donate blood?'*\n"
                    "• *'What should I eat before donating blood?'*"
                ),
                "disclaimer": SAFETY_DISCLAIMER,
                "is_emergency": False,
                "sources": ["AI Blood Guide"],
                "suggested_followups": [
                    "What are the 8 blood groups?",
                    "Who is eligible to donate blood?",
                    "How often can I donate blood?"
                ]
            }

        # 4. Coreference Resolution & FAISS Semantic Retrieval
        reformulated_query = self.resolve_coreference(raw_query, history)
        retrieved = self.vector_store.search(reformulated_query, top_k=3)
        top_chunk, top_score = retrieved[0] if retrieved else (None, 0.0)

        min_score = 0.22 if self.vector_store.use_dense else 0.05
        if not top_chunk or top_score < min_score:
            return {
                "reply": (
                    "🔬 **Blood System Inquiry**\n\n"
                    "Based on verified WHO and NBTC blood transfusion guidelines in my knowledge base, "
                    "I do not have specific clinical data for that exact question.\n\n"
                    "Please consult a qualified physician or medical officer at your nearest licensed blood bank."
                ),
                "disclaimer": SAFETY_DISCLAIMER,
                "is_emergency": False,
                "sources": ["WHO & NBTC Standards"],
                "suggested_followups": [
                    "What are the 8 blood groups?",
                    "Who is eligible to donate blood?",
                    "What should I eat before blood donation?"
                ]
            }

        # Deduplicate sources across top retrieved chunks
        merged_sources: List[str] = []
        context_blocks: List[str] = []
        for chunk, score in retrieved:
            if score >= min_score * 0.7:
                context_blocks.append(f"[{chunk['title']}]\n{chunk['content']}")
                for s in chunk.get("sources", []):
                    if s not in merged_sources:
                        merged_sources.append(s)

        context_text = "\n\n".join(context_blocks)

        # 5. Gemini API Grounded Synthesis (required for RAG generation)
        if not self._get_gemini_key():
            return {
                "error": "AI_CONFIGURATION_ERROR",
                "error_detail": "GEMINI_API_KEY is not configured. Please set a valid GEMINI_API_KEY in ai_service/.env.",
                "reply": "",
                "disclaimer": SAFETY_DISCLAIMER,
                "is_emergency": False,
                "sources": merged_sources or ["WHO Guidelines", "NBTC India"],
                "suggested_followups": []
            }

        llm_reply, err_code, err_detail = self.query_gemini(raw_query, history, context_text)
        if llm_reply:
            return {
                "reply": llm_reply,
                "disclaimer": SAFETY_DISCLAIMER,
                "is_emergency": False,
                "sources": merged_sources or ["WHO Guidelines", "NBTC India"],
                "suggested_followups": self.derive_dynamic_followups(reformulated_query, top_chunk)
            }

        # Resilient RAG Fallback: When Gemini API is temporarily overloaded/rate-limited/timed out,
        # serve a structured educational answer grounded in the retrieved WHO / NBTC knowledge chunks.
        if err_code != "AI_INVALID_API_KEY" and context_blocks:
            fallback_sections = []
            for chunk, score in retrieved:
                if score >= min_score * 0.7:
                    fallback_sections.append(f"**{chunk['title']}**\n{chunk['content']}")
            if fallback_sections:
                grounded_reply = (
                    "Based on verified **WHO & NBTC Blood Transfusion Guidelines**:\n\n"
                    + "\n\n".join(fallback_sections[:2])
                    + "\n\n*Note: Final donor eligibility and compatibility always require clinical screening and hospital cross-matching.*"
                )
                return {
                    "reply": grounded_reply,
                    "disclaimer": SAFETY_DISCLAIMER,
                    "is_emergency": False,
                    "sources": merged_sources or ["WHO Guidelines", "NBTC India"],
                    "suggested_followups": self.derive_dynamic_followups(reformulated_query, top_chunk)
                }

        return {
            "error": err_code or "AI_GENERATION_ERROR",
            "error_detail": err_detail or "Gemini API request failed or returned an empty response. Please check your GEMINI_API_KEY and network connectivity.",
            "reply": "",
            "disclaimer": SAFETY_DISCLAIMER,
            "is_emergency": False,
            "sources": merged_sources or ["WHO Guidelines", "NBTC India"],
            "suggested_followups": []
        }

    def derive_dynamic_followups(self, query: str, top_chunk: Dict[str, Any]) -> List[str]:
        category = top_chunk.get("category", "")
        q_lower = query.lower()

        if "o+" in q_lower or "o positive" in q_lower:
            return ["What about O- negative blood?", "Can O+ donate to everyone?", "What is the Rh factor?"]
        if "o-" in q_lower or "o negative" in q_lower:
            return ["Why is O- called the universal donor?", "What are the 8 blood groups?", "Who can receive AB+ blood?"]
        if "ab" in q_lower:
            return ["Why is AB+ called the universal recipient?", "Why is AB plasma universal?", "What is the rarest blood group?"]
        if "tattoo" in q_lower or "piercing" in q_lower:
            return ["Can I donate if I have a body piercing?", "How often can I donate blood?", "What is the minimum weight to donate blood?"]
        if "haemoglobin" in q_lower or "hemoglobin" in q_lower or "hb" in q_lower:
            return ["What foods increase haemoglobin quickly?", "What is the minimum Hb level to donate?", "What happens after donating blood?"]
        if "eat" in q_lower or "diet" in q_lower or "drink" in q_lower:
            return ["What should I do right after donating blood?", "Can I donate on an empty stomach?", "How much water should I drink before donating?"]
        if category == "eligibility":
            return ["What is the minimum age and weight to donate?", "Can I donate blood if I take medications?", "How often can I donate blood?"]
        if category == "care":
            return ["What should I eat before blood donation?", "How much water should I drink after donating?", "What are the health benefits of donating blood?"]

        return [
            "What are the 8 blood groups?",
            "What is the Rh factor?",
            "Who can donate O+ blood?",
            "Can I donate blood if I have a tattoo?"
        ]


rag_engine = BloodRagEngine()
