"""Embedding function wrapper for Chroma using sentence-transformers."""

import os

from chromadb import EmbeddingFunction, Documents, Embeddings
from sentence_transformers import SentenceTransformer

_DEFAULT_MODEL = "paraphrase-multilingual-MiniLM-L12-v2"

_model_instance: SentenceTransformer | None = None


def _get_model() -> SentenceTransformer:
    global _model_instance
    if _model_instance is None:
        if not os.getenv("HF_ENDPOINT"):
            os.environ.setdefault("HF_ENDPOINT", "https://hf-mirror.com")
        model_name = os.getenv("RAG_EMBEDDING_MODEL", _DEFAULT_MODEL)
        _model_instance = SentenceTransformer(model_name)
    return _model_instance


class SentenceTransformerEmbeddingFunction(EmbeddingFunction[Documents]):
    """Chroma-compatible embedding function backed by sentence-transformers."""

    def __call__(self, input: Documents) -> Embeddings:
        model = _get_model()
        embeddings = model.encode(input, show_progress_bar=False)
        return embeddings.tolist()
