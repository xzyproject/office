"""Retriever: query the Chroma collection and return relevant documents."""

import logging
import os

logger = logging.getLogger(__name__)

_DEFAULT_TOP_K = 5


def retrieve(query: str, top_k: int | None = None) -> list[dict]:
    """Retrieve the most relevant document chunks for *query*.

    Returns a list of dicts with keys: content, source, score.
    Returns an empty list on any failure (missing collection, empty DB, etc.).
    """
    if top_k is None:
        top_k = int(os.getenv("RAG_TOP_K", str(_DEFAULT_TOP_K)))

    try:
        from .chroma_store import get_collection

        collection = get_collection()
        if collection.count() == 0:
            return []

        results = collection.query(query_texts=[query], n_results=top_k)

        documents: list[dict] = []
        for idx in range(len(results["ids"][0])):
            doc: dict = {
                "content": results["documents"][0][idx],
                "source": (results["metadatas"][0][idx] or {}).get("source", ""),
            }
            if results.get("distances"):
                doc["distance"] = results["distances"][0][idx]
            documents.append(doc)
        return documents

    except Exception:
        logger.warning("RAG retrieval failed, returning empty list", exc_info=True)
        return []
