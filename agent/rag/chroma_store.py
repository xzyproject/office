"""Chroma vector store setup with persistent storage."""

import os

import chromadb

from .embeddings import SentenceTransformerEmbeddingFunction

_DEFAULT_CHROMA_DIR = "./chroma_db"
_DEFAULT_COLLECTION = "office_knowledge"

_client: chromadb.ClientAPI | None = None
_collection: chromadb.Collection | None = None


def get_client() -> chromadb.ClientAPI:
    global _client
    if _client is None:
        persist_dir = os.getenv("RAG_CHROMA_DIR", _DEFAULT_CHROMA_DIR)
        _client = chromadb.PersistentClient(path=persist_dir)
    return _client


def get_collection() -> chromadb.Collection:
    global _collection
    if _collection is None:
        collection_name = os.getenv("RAG_COLLECTION_NAME", _DEFAULT_COLLECTION)
        _collection = get_client().get_or_create_collection(
            name=collection_name,
            embedding_function=SentenceTransformerEmbeddingFunction(),
        )
    return _collection
