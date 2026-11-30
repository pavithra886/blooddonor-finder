"""
FAISS + Sentence Transformers Vector Store for AI Blood Guide
Builds semantic embeddings over WHO, NBTC India & DGHS medical knowledge chunks.
"""

import os
import re
from typing import List, Dict, Any, Tuple, Optional
import numpy as np

from knowledge_base import MEDICAL_KNOWLEDGE_DOCS


def normalize_blood_tokens(text: str) -> str:
    """Normalizes blood group symbols so semantic and lexical matching handle O+, AB-, etc."""
    t = text
    t = re.sub(r'\b[oO]\+\b', 'O+ O positive', t)
    t = re.sub(r'\b[oO]\-\b', 'O- O negative', t)
    t = re.sub(r'\b[aA]\+\b', 'A+ A positive', t)
    t = re.sub(r'\b[aA]\-\b', 'A- A negative', t)
    t = re.sub(r'\b[bB]\+\b', 'B+ B positive', t)
    t = re.sub(r'\b[bB]\-\b', 'B- B negative', t)
    t = re.sub(r'\b[aA][bB]\+\b', 'AB+ AB positive', t)
    t = re.sub(r'\b[aA][bB]\-\b', 'AB- AB negative', t)
    return t


def _chunk_document(doc: Dict[str, Any], max_chars: int = 900) -> List[Dict[str, Any]]:
    """Splits long knowledge base entries by paragraph into retrieval-friendly chunks."""
    content = doc.get("content", "").strip()
    if len(content) <= max_chars:
        return [{
            "doc_id": doc["id"],
            "title": doc["title"],
            "category": doc.get("category", "general"),
            "sources": doc.get("sources", ["WHO Guidelines"]),
            "keywords": doc.get("keywords", []),
            "content": content,
            "search_text": normalize_blood_tokens(
                f"{doc['title']} {' '.join(doc.get('keywords', []))} {content}"
            )
        }]

    paragraphs = [p.strip() for p in content.split("\n\n") if p.strip()]
    chunks: List[Dict[str, Any]] = []
    current = ""
    for para in paragraphs:
        if current and len(current) + len(para) + 2 > max_chars:
            chunks.append({
                "doc_id": doc["id"],
                "title": doc["title"],
                "category": doc.get("category", "general"),
                "sources": doc.get("sources", ["WHO Guidelines"]),
                "keywords": doc.get("keywords", []),
                "content": current,
                "search_text": normalize_blood_tokens(
                    f"{doc['title']} {' '.join(doc.get('keywords', []))} {current}"
                )
            })
            current = para
        else:
            current = f"{current}\n\n{para}".strip() if current else para

    if current:
        chunks.append({
            "doc_id": doc["id"],
            "title": doc["title"],
            "category": doc.get("category", "general"),
            "sources": doc.get("sources", ["WHO Guidelines"]),
            "keywords": doc.get("keywords", []),
            "content": current,
            "search_text": normalize_blood_tokens(
                f"{doc['title']} {' '.join(doc.get('keywords', []))} {current}"
            )
        })
    return chunks


class FaissVectorStore:
    def __init__(self, model_name: Optional[str] = None):
        self.model_name = model_name or os.getenv("EMBEDDING_MODEL", "all-MiniLM-L6-v2")
        self.chunks: List[Dict[str, Any]] = []
        for doc in MEDICAL_KNOWLEDGE_DOCS:
            self.chunks.extend(_chunk_document(doc))

        self.embedder = None
        self.faiss_index = None
        self.use_dense = False

        try:
            import faiss
            from sentence_transformers import SentenceTransformer

            self.embedder = SentenceTransformer(self.model_name)
            texts = [c["search_text"] for c in self.chunks]
            embeddings = self.embedder.encode(texts, normalize_embeddings=True, show_progress_bar=False)
            embeddings = np.asarray(embeddings, dtype="float32")

            dim = embeddings.shape[1]
            self.faiss_index = faiss.IndexFlatIP(dim)
            self.faiss_index.add(embeddings)
            self.use_dense = True
            print(f"[AI VectorStore] Loaded SentenceTransformer '{self.model_name}' + FAISS ({len(self.chunks)} chunks, dim={dim})")
        except Exception as e:
            print(f"[AI VectorStore] Dense FAISS init skipped ({e}); falling back to TF-IDF")
            from sklearn.feature_extraction.text import TfidfVectorizer
            self.vectorizer = TfidfVectorizer(
                token_pattern=r"(?u)\b[a-zA-Z0-9_+\-]{1,}\b",
                ngram_range=(1, 2),
                sublinear_tf=True
            )
            self.tfidf_matrix = self.vectorizer.fit_transform([c["search_text"] for c in self.chunks])

    def search(self, query: str, top_k: int = 3) -> List[Tuple[Dict[str, Any], float]]:
        norm_query = normalize_blood_tokens(query)
        if self.use_dense and self.embedder is not None and self.faiss_index is not None:
            q_vec = self.embedder.encode([norm_query], normalize_embeddings=True, show_progress_bar=False)
            q_vec = np.asarray(q_vec, dtype="float32")
            scores, indices = self.faiss_index.search(q_vec, min(top_k, len(self.chunks)))
            results: List[Tuple[Dict[str, Any], float]] = []
            for idx, score in zip(indices[0], scores[0]):
                if 0 <= idx < len(self.chunks):
                    results.append((self.chunks[int(idx)], float(score)))
            return results

        from sklearn.metrics.pairwise import cosine_similarity
        q_vec = self.vectorizer.transform([norm_query])
        sims = cosine_similarity(q_vec, self.tfidf_matrix).flatten()
        ranked = np.argsort(sims)[::-1][:top_k]
        return [(self.chunks[int(i)], float(sims[int(i)])) for i in ranked]

