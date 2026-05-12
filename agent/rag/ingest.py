"""Ingest markdown / text knowledge files into Chroma.

Usage:
    cd agent
    python -m rag.ingest
"""

import hashlib
import os
import pathlib
import sys

from langchain_text_splitters import RecursiveCharacterTextSplitter

from .chroma_store import get_collection

KNOWLEDGE_DIR = os.path.join(os.path.dirname(__file__), "..", "knowledge", "docs")
SUPPORTED_EXTS = {".md", ".txt"}
CHUNK_SIZE = 600
CHUNK_OVERLAP = 100


def _read_files(directory: str) -> list[tuple[str, str]]:
    """Return (filename, content) pairs for supported files."""
    result: list[tuple[str, str]] = []
    base = pathlib.Path(directory)
    if not base.is_dir():
        print(f"[ingest] Knowledge directory not found: {directory}")
        return result
    for path in sorted(base.iterdir()):
        if path.suffix.lower() in SUPPORTED_EXTS and path.is_file():
            text = path.read_text(encoding="utf-8")
            if text.strip():
                result.append((path.name, text))
    return result


def _chunk_id(source: str, chunk_index: int) -> str:
    """Deterministic id so re-running ingest won't duplicate chunks."""
    raw = f"{source}::chunk::{chunk_index}"
    return hashlib.sha256(raw.encode()).hexdigest()[:24]


def ingest() -> None:
    files = _read_files(KNOWLEDGE_DIR)
    if not files:
        print("[ingest] No knowledge files found. Nothing to do.")
        return

    splitter = RecursiveCharacterTextSplitter(
        chunk_size=CHUNK_SIZE,
        chunk_overlap=CHUNK_OVERLAP,
        separators=["\n## ", "\n### ", "\n#### ", "\n\n", "\n", "。", "；", " "],
    )

    collection = get_collection()
    total_chunks = 0

    for filename, content in files:
        doc_type = "markdown" if filename.endswith(".md") else "text"
        chunks = splitter.split_text(content)

        ids: list[str] = []
        documents: list[str] = []
        metadatas: list[dict] = []

        for idx, chunk in enumerate(chunks):
            chunk_text = chunk.strip()
            if not chunk_text:
                continue
            cid = _chunk_id(filename, idx)
            ids.append(cid)
            documents.append(chunk_text)
            metadatas.append({
                "source": filename,
                "chunk_index": idx,
                "doc_type": doc_type,
            })

        if ids:
            collection.upsert(ids=ids, documents=documents, metadatas=metadatas)
            total_chunks += len(ids)
            print(f"  [ingest] {filename}: {len(ids)} chunks")

    print(f"[ingest] Done. Files: {len(files)}, Total chunks: {total_chunks}")


if __name__ == "__main__":
    ingest()
