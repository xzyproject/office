import logging
import os

from dotenv import load_dotenv
from fastapi import FastAPI
from fastapi.responses import JSONResponse
from openai import OpenAI
from pydantic import BaseModel

from prompts import FRIENDLY_ERROR, build_user_prompt
from rag.retriever import retrieve

load_dotenv()

logger = logging.getLogger(__name__)


class ChatRequest(BaseModel):
    userId: int
    username: str
    role: str
    message: str


class ChatResponse(BaseModel):
    reply: str


app = FastAPI(title="Office Supply Agent", version="1.0.0")


def _rag_enabled() -> bool:
    return os.getenv("RAG_ENABLED", "true").strip().lower() not in ("false", "0", "no")


def create_client() -> OpenAI:
    api_key = os.getenv("DEEPSEEK_API_KEY")
    if not api_key:
        raise RuntimeError("DEEPSEEK_API_KEY is not configured")
    return OpenAI(api_key=api_key, base_url="https://api.deepseek.com", timeout=30.0)


def reply_response(reply: str) -> JSONResponse:
    return JSONResponse(
        content=ChatResponse(reply=reply).model_dump(),
        media_type="application/json; charset=utf-8",
    )


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok"}


@app.post("/chat")
def chat(body: ChatRequest) -> JSONResponse:
    try:
        client = create_client()
        model = os.getenv("DEEPSEEK_MODEL", "deepseek-chat")

        retrieved_docs: list[dict] = []
        if _rag_enabled():
            try:
                retrieved_docs = retrieve(body.message)
            except Exception:
                logger.warning("RAG retrieval error, proceeding without context", exc_info=True)

        messages = build_user_prompt(
            user_id=body.userId,
            username=body.username,
            role=body.role,
            question=body.message,
            retrieved_docs=retrieved_docs,
        )

        completion = client.chat.completions.create(
            model=model,
            messages=messages,
            temperature=0.3,
            max_tokens=800,
        )
        reply = completion.choices[0].message.content or FRIENDLY_ERROR
        return reply_response(reply.strip())
    except Exception:
        return reply_response(FRIENDLY_ERROR)
